package com.vicoleagues.mechanomania;

import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.jar.JarFile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;

public final class RegressionMain {
    private static int assertions;
    private static final long D = 24_000L;

    public static void main(String[] args) throws Exception {
        storageTests();
        originalFoxdreamTests(Path.of(args[2]));
        abiTests(Path.of(args[0]), Path.of(args[1]));
        System.out.println("REGRESSION PASS: " + assertions + " assertions");
    }

    private static void check(boolean condition, String message) {
        assertions++;
        if (!condition) throw new AssertionError(message);
    }

    private static CompoundTag fixture(long day) {
        CompoundTag care = new CompoundTag();
        care.putInt("Version", 11);
        care.putInt("Stage", 1);
        care.putInt("Trust", 2);
        care.putBoolean("Ritual", true);
        care.putLong("Day", day);
        care.putLong("BornDay", day - 2);
        care.putLong("CompanionTicks", 1234);
        care.putLong("GoodTicks", 567);
        care.putLong("DecayTicks", 888);
        care.putDouble("Satisfaction", 62);
        care.putDouble("Mood", 73);
        care.putDouble("Sleep", 84);
        care.putIntArray("Meals", new int[]{1, 0, 0});
        care.putLong("WishRollDay", Long.MIN_VALUE);
        care.putLong("InteractionDay", -1);
        care.putLong("GoodDreamUntil", 101_000);
        care.putLong("ShyForceAt", 0);
        care.putLong("VaultPos", Long.MAX_VALUE - 100);
        CompoundTag life = new CompoundTag();
        life.putInt("Kind", 1);
        life.putInt("SickDay", 2);
        life.putInt("TotalTreatments", 1);
        life.putInt("Elapsed", 300);
        life.putLong("ObservedDay", day);
        life.putLong("RollDay", day);
        life.putLong("RewardUntil", 103_000);
        life.putLong("InsomniaReadyAt", -1);
        care.put("Life", life);
        CompoundTag notices = new CompoundTag();
        notices.putLong("Day", day);
        notices.putLong("LatestTime", day * D + 7000);
        notices.putInt("Observed", 2);
        notices.putInt("PendingMissed", 2);
        care.put("MealNotices", notices);
        CompoundTag diary = new CompoundTag();
        ListTag days = new ListTag();
        CompoundTag entry = new CompoundTag();
        entry.putLong("Day", day - 1);
        entry.putString("Text", "已经完成的喂食记录");
        days.add(entry);
        diary.put("Days", days);
        diary.putLong("LatestDay", day - 1);
        diary.putLong("LastWriteTick", 99_900);
        care.put("Diary", diary);
        CompoundTag wish = new CompoundTag();
        wish.putUUID("Maid", UUID.fromString("00000000-0000-0000-0000-000000000001"));
        wish.putUUID("Id", UUID.fromString("00000000-0000-0000-0000-000000000002"));
        wish.putLong("CreatedDay", day);
        wish.putLong("DueDay", day + 2);
        care.put("Wish", wish);
        CompoundTag entity = new CompoundTag();
        entity.put(MaidCarePause.CARE, care);
        CompoundTag persistent = new CompoundTag();
        persistent.putString("OtherModData", "keep");
        persistent.put(MaidCarePause.CARE, care.copy());
        entity.put("NeoForgeData", persistent);
        ListTag inventory = new ListTag();
        inventory.add(StringTag.valueOf("Keep all inventory items"));
        entity.put("Inventory", inventory);
        return entity;
    }

    private static void unchangedProgress(CompoundTag before, CompoundTag after) {
        for (String key : List.of("Stage", "Trust", "Ritual", "CompanionTicks", "GoodTicks",
                "DecayTicks", "Satisfaction", "Mood", "Sleep", "Meals", "VaultPos")) {
            check(before.get(key).equals(after.get(key)), "progress preserved: " + key);
        }
        for (String key : List.of("Kind", "SickDay", "TotalTreatments", "Elapsed")) {
            check(before.getCompound("Life").get(key).equals(after.getCompound("Life").get(key)),
                "life progress preserved: " + key);
        }
        check(before.getCompound("Diary").get("Days").equals(after.getCompound("Diary").get("Days")),
            "historical diary dates and text preserved");
    }

    private static void storageTests() {
        CompoundTag entity = fixture(10);
        CompoundTag before = entity.getCompound(MaidCarePause.CARE).copy();
        MaidCarePause.store(entity, 10 * D + 7000, 100_000);
        check(before.equals(entity.getCompound(MaidCarePause.CARE)), "store does not change care state");
        // Three world days pass, while the same meal window closes in storage.
        MaidCarePause.release(entity, 13 * D + 9000, 174_000);
        CompoundTag after = entity.getCompound(MaidCarePause.CARE);
        unchangedProgress(before, after);
        check(after.getLong("Day") == 13, "no synthetic dawn on release");
        check(after.getLong("Day") - after.getLong("BornDay") == 2, "active age preserved");
        check(after.getLong("GoodDreamUntil") - 174_000 == 1000, "buff remaining time preserved");
        check(after.getCompound("Life").getLong("RewardUntil") - 174_000 == 3000, "life reward timer paused");
        check(after.getCompound("Life").getLong("ObservedDay") == 13, "no synthetic illness day");
        check(after.getCompound("Wish").getLong("DueDay") == 15, "pending wish deadline paused");
        CompoundTag letter = before.getCompound("Wish").copy();
        CompoundTag refreshed = WishLetterSync.refresh(letter, after.getCompound("Wish"));
        check(refreshed.getLong("DueDay") == 15, "old wish paper uses resumed deadline");
        check(letter.getLong("DueDay") == 12, "paper refresh does not mutate source data");
        CompoundTag unrelated = after.getCompound("Wish").copy();
        unrelated.putUUID("Id", UUID.randomUUID());
        check(WishLetterSync.refresh(letter, unrelated).equals(letter), "unrelated wish cannot overwrite paper");
        check(after.getLong("WishRollDay") == Long.MIN_VALUE, "unset day sentinel preserved");
        check(after.getLong("InteractionDay") == -1, "unset interaction sentinel preserved");
        check(after.getLong("ShyForceAt") == 0, "unset timer remains unset");
        check(after.getCompound("Life").getLong("InsomniaReadyAt") == -1, "unset insomnia timer preserved");
        check(after.getInt("ThunderProtectedMeals") == 2, "only meals not already closed before storing are protected");
        check(after.getCompound("MealNotices").getInt("PendingMissed") == 0, "no stored-time missed-meal notice");
        check(!after.getBoolean("SleepingLast"), "storage is not overnight sleep");
        check(after.equals(entity.getCompound("NeoForgeData").getCompound(MaidCarePause.CARE)), "both serialized care copies match");
        check(entity.getCompound("NeoForgeData").getString("OtherModData").equals("keep"), "other mod data preserved");
        check(entity.getList("Inventory", 8).getString(0).equals("Keep all inventory items"), "inventory preserved");
        check(!entity.contains(MaidCarePause.PAUSE), "pause marker consumed");
        CompoundTag once = entity.copy();
        MaidCarePause.release(entity, 13 * D + 10_000, 175_000);
        check(entity.equals(once), "duplicate release is idempotent");

        check(MaidCarePause.skippedMeals(1500, 2100) == 1, "same-day breakfast closure paused");
        check(MaidCarePause.skippedMeals(2100, 3000) == 0, "pre-store missed breakfast is not forgiven");
        check(MaidCarePause.skippedMeals(6500, 7999) == 0, "open lunch window remains available");
        check(MaidCarePause.skippedMeals(7999, 8000) == 2, "exact lunch end boundary");
        check(MaidCarePause.skippedMeals(23_000, 25_000) == 0, "next-day breakfast still open");
        check(MaidCarePause.skippedMeals(23_000, 27_000) == 0, "overnight storage preserves previously missed meals");
        check(MaidCarePause.skippedMeals(9000, 3 * D + 9000) == 0,
            "multi-day storage cannot forgive breakfast/lunch missed before capture");
        check(MaidCarePause.skippedMeals(0, 15_000) == 7, "full daytime stored");
        check(MaidCarePause.skippedMeals(9000, 9000) == 0, "zero-duration storage");
        check(MaidCarePause.skippedMeals(9000, 1000) == 0, "backward clock creates no meal events");

        for (long days : new long[]{0, 1, 3, 100, 10_000}) {
            for (long fromClock : new long[]{0, 1999, 2000, 7999, 14_000, 23_999}) {
                CompoundTag e = fixture(20);
                CompoundTag original = e.getCompound(MaidCarePause.CARE).copy();
                MaidCarePause.store(e, 20 * D + fromClock, 100_000);
                MaidCarePause.release(e, (20 + days) * D + fromClock, 100_000 + days * D);
                CompoundTag result = e.getCompound(MaidCarePause.CARE);
                unchangedProgress(original, result);
                check(result.getLong("Day") == 20 + days, "multi-day calendar rebase");
                check(result.getLong("GoodDreamUntil") - (100_000 + days * D) == 1000, "multi-day reward remainder");
            }
        }
        CompoundTag frozenDaylight = fixture(10);
        MaidCarePause.store(frozenDaylight, 10 * D + 5000, 100_000);
        MaidCarePause.release(frozenDaylight, 10 * D + 5000, 200_000);
        check(frozenDaylight.getCompound(MaidCarePause.CARE).getLong("Day") == 10, "doDaylightCycle false calendar unchanged");
        check(frozenDaylight.getCompound(MaidCarePause.CARE).getLong("GoodDreamUntil") == 201_000, "doDaylightCycle false timer paused");

        CompoundTag backward = fixture(20);
        MaidCarePause.store(backward, 20 * D + 9000, 100_000);
        MaidCarePause.release(backward, 5 * D + 9000, 101_000);
        check(backward.getCompound(MaidCarePause.CARE).getLong("Day") == 5, "/time set backwards rebase");
        check(backward.getCompound(MaidCarePause.CARE).getLong("BornDay") == 3, "backward clock keeps active age");

        CompoundTag legacy = fixture(10);
        MaidCarePause.release(legacy, 15 * D + 15_000, 900_000);
        check(legacy.getCompound(MaidCarePause.CARE).getLong("Day") == 15, "existing occupied spells avoid catch-up");
        check(legacy.getCompound(MaidCarePause.CARE).getLong("GoodDreamUntil") == 101_000, "legacy timer not guessed");

        CompoundTag nestedOnly = fixture(10);
        nestedOnly.remove(MaidCarePause.CARE);
        MaidCarePause.store(nestedOnly, 10 * D + 1000, 100_000);
        MaidCarePause.release(nestedOnly, 11 * D + 3000, 126_000);
        check(nestedOnly.getCompound(MaidCarePause.CARE).getLong("Day") == 11, "nested-only care is supported");

        CompoundTag regularMaid = new CompoundTag();
        regularMaid.putString("CustomName", "ordinary maid");
        CompoundTag regularBefore = regularMaid.copy();
        MaidCarePause.store(regularMaid, 0, 0);
        MaidCarePause.release(regularMaid, 100_000, 100_000);
        check(regularMaid.equals(regularBefore), "maids without Foxdream data untouched");

        CompoundTag cycles = fixture(10);
        for (int i = 0; i < 30; i++) {
            MaidCarePause.store(cycles, (10 + i) * D + 7000, 100_000 + i * D);
            MaidCarePause.release(cycles, (11 + i) * D + 7000, 100_000 + (i + 1) * D);
        }
        check(cycles.getCompound(MaidCarePause.CARE).getLong("Day") == 40, "repeated store/release cycles");
        check(cycles.getCompound(MaidCarePause.CARE).getLong("CompanionTicks") == 1234, "no companionship gained in spells");
        CompoundTag firstDay = fixture(0);
        firstDay.getCompound(MaidCarePause.CARE).getCompound("Life").putLong("LastStart", -1);
        MaidCarePause.store(firstDay, 1000, 100_000);
        MaidCarePause.release(firstDay, 3 * D + 1000, 172_000);
        check(firstDay.getCompound(MaidCarePause.CARE).getCompound("Life").getLong("LastStart") == 2,
            "valid previous-day index -1 rebased on world day zero");
        check(firstDay.getCompound(MaidCarePause.CARE).getLong("InteractionDay") == -1,
            "unset interaction -1 still preserved on world day zero");
    }

    private static void originalFoxdreamTests(Path jar) throws Exception {
        try (URLClassLoader loader = new URLClassLoader(new URL[]{jar.toUri().toURL()}, RegressionMain.class.getClassLoader())) {
            Class<?> noticesClass = loader.loadClass("cn.blockforge.generated.winefox1801000525.MealNoticeData");
            Method fromTag = noticesClass.getMethod("fromTag", CompoundTag.class);
            Method observe = noticesClass.getMethod("observe", long.class, int[].class, int.class);
            Method toTag = noticesClass.getMethod("toTag");
            CompoundTag e = fixture(10);
            MaidCarePause.store(e, 10 * D + 7000, 100_000);
            MaidCarePause.release(e, 13 * D + 9000, 174_000);
            CompoundTag result = e.getCompound(MaidCarePause.CARE);
            Object notices = fromTag.invoke(null, result.getCompound("MealNotices"));
            observe.invoke(notices, 13 * D + 9000, result.getIntArray("Meals"), result.getInt("ThunderProtectedMeals"));
            CompoundTag actual = (CompoundTag) toTag.invoke(notices);
            check(actual.getInt("PendingMissed") == 0, "actual r76 notice code does not invent skipped meals");

            Class<?> careClass = loader.loadClass("cn.blockforge.generated.winefox1801000525.CareData");
            Object data = careClass.getMethod("fromTag", CompoundTag.class).invoke(null, result);
            check(careClass.getField("day").getLong(data) == 13, "actual r76 care deserializer reads rebased day");
            check(careClass.getField("stage").getInt(data) == 1, "actual r76 care deserializer preserves stage");
            check(careClass.getField("ritual").getBoolean(data), "actual r76 preserves pending growth ritual");
            check(careClass.getField("satisfaction").getDouble(data) == 62, "actual r76 preserves satisfaction");
            check(Arrays.equals((int[])careClass.getField("meals").get(data), new int[]{1, 0, 0}),
                "actual r76 preserves previous feeding records");
            check(careClass.getField("companionTicks").getLong(data) == 1234, "actual r76 preserves companion ticks");
            try (JarFile fox = new JarFile(jar.toFile())) {
                hasMethod(read(fox, "cn/blockforge/generated/winefox1801000525/CareWishes"),
                    "letterData", "(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/nbt/CompoundTag;");
            }
        }
    }

    private static ClassNode read(JarFile jar, String name) throws Exception {
        ClassNode node = new ClassNode();
        new ClassReader(jar.getInputStream(jar.getJarEntry(name + ".class"))).accept(node, 0);
        return node;
    }

    private static void hasMethod(ClassNode node, String name, String descriptor) {
        check(node.methods.stream().filter(m -> m.name.equals(name) && m.desc.equals(descriptor)).count() == 1,
            "exact method ABI: " + node.name + "." + name + descriptor);
    }

    private static void abiTests(Path dh, Path maid) throws Exception {
        try (JarFile jar = new JarFile(dh.toFile())) {
            ClassNode row = read(jar, "com/seibel/distanthorizons/common/wrappers/gui/classicConfig/ClassicConfigGUI$DhButtonEntry_neoforge");
            hasMethod(row, "render", "(Lnet/minecraft/client/gui/GuiGraphics;IIIIIIIZF)V");
            check(row.fields.stream().anyMatch(f -> f.name.equals("children") && f.desc.equals("Ljava/util/List;")), "DH widget children ABI");
            check(row.fields.stream().anyMatch(f -> f.name.equals("dhConfigType")
                && f.desc.equals("Lcom/seibel/distanthorizons/core/config/types/AbstractConfigBase;")), "DH entry field ABI");
            ClassNode entry = read(jar, "com/seibel/distanthorizons/core/config/types/ConfigEntry");
            hasMethod(entry, "uiSet", "(Ljava/lang/Object;)V");
            hasMethod(entry, "uiSetWithoutSaving", "(Ljava/lang/Object;)V");
            ClassNode client = read(jar, "com/seibel/distanthorizons/core/api/internal/ClientApi");
            hasMethod(client, "keyPressedEvent", "(I)V");
            ClassNode command = read(jar, "com/seibel/distanthorizons/common/commands/CommandInitializer_neoforge");
            hasMethod(command, "initCommands", "(Lcom/mojang/brigadier/CommandDispatcher;)V");
            long registerCalls = command.methods.stream().filter(m -> m.name.equals("initCommands"))
                .flatMap(m -> Arrays.stream(m.instructions.toArray()))
                .filter(i -> i instanceof MethodInsnNode call && call.owner.equals("com/mojang/brigadier/CommandDispatcher")
                    && call.name.equals("register")
                    && call.desc.equals("(Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;)Lcom/mojang/brigadier/tree/LiteralCommandNode;"))
                .count();
            check(registerCalls == 1, "DH ModifyArg injection point matches exactly once");
        }
        try (JarFile jar = new JarFile(maid.toFile())) {
            String base = "com/github/tartaricacid/touhoulittlemaid/";
            ClassNode event = read(jar, base + "api/event/MaidAndItemTransformEvent");
            hasMethod(event, "getItem", "()Lnet/minecraft/world/item/ItemStack;");
            hasMethod(event, "getData", "()Lnet/minecraft/nbt/CompoundTag;");
            hasMethod(event, "getMaid", "()L" + base + "entity/passive/EntityMaid;");
            check(jar.getJarEntry("assets/touhou_little_maid/models/item/smart_slab_has_maid.json") != null,
                "exact occupied soul spell item identity");
        }
    }
}
