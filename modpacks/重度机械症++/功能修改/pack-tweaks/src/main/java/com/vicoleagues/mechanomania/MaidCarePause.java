package com.vicoleagues.mechanomania;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/** Foxdream r76's serialized calendar/deadline fields, not arbitrary NBT longs. */
public final class MaidCarePause {
    public static final String CARE = "FoxdreamCare";
    public static final String PAUSE = "mechanomania_tweaks:foxdream_pause";
    private static final String RESUMED = "mechanomania_tweaks:foxdream_resumed";
    private static final String PERSISTENT = "NeoForgeData";
    private static final long DAY = 24_000L;

    private MaidCarePause() {}

    public static void store(CompoundTag entity, long dayTime, long gameTime) {
        if (care(entity) == null) return;
        entity.remove(RESUMED);
        CompoundTag pause = new CompoundTag();
        pause.putLong("DayTime", dayTime);
        pause.putLong("GameTime", gameTime);
        entity.put(PAUSE, pause);
    }

    public static void release(CompoundTag entity, long dayTime, long gameTime) {
        if (entity.getBoolean(RESUMED)) return;
        CompoundTag original = care(entity);
        if (original == null) {
            entity.remove(PAUSE);
            return;
        }
        CompoundTag pause = entity.getCompound(PAUSE);
        boolean recorded = pause.contains("DayTime", Tag.TAG_LONG)
            && pause.contains("GameTime", Tag.TAG_LONG);
        // Existing occupied soul spells predate this patch. Their precise store
        // time is unknown: align their calendar once, without guessing timers.
        long fromDayTime = recorded ? pause.getLong("DayTime") : original.getLong("Day") * DAY;
        long fromGameTime = recorded ? pause.getLong("GameTime") : gameTime;
        long dayDelta = Math.floorDiv(dayTime, DAY) - Math.floorDiv(fromDayTime, DAY);
        long gameDelta = gameTime >= fromGameTime ? gameTime - fromGameTime : 0L;
        CompoundTag updated = original.copy();

        shiftDays(updated, dayDelta, "Day", "BornDay", "SleepNight", "WishRollDay", "VaultGiftDay", "VaultCombDay");
        // These three fields use -1 as an unset marker. Life.LastStart can
        // legitimately be -1 on world day zero, so do not treat it globally.
        for (String key : new String[]{"InteractionDay", "SleepDay", "NapDay"}) {
            if (updated.getLong(key) != -1L) shiftDays(updated, dayDelta, key);
        }
        shiftTicks(updated, gameDelta, "NightmareTick", "GoodDreamUntil", "ShyUntil",
            "ShyNextCheck", "ShyForceAt", "VaultOfferAfter");

        CompoundTag life = updated.getCompound("Life");
        shiftDays(life, dayDelta, "ObservedDay", "RollDay", "LastStart", "ThunderRollDay",
            "LastSleepDay", "NoSleepRewardDay", "InsomniaRollDay", "InsomniaNight",
            "HuntRollDay", "SnackRollDay");
        shiftTicks(life, gameDelta, "RewardUntil", "PrankUntil");
        shiftNonnegativeTick(life, gameDelta, "InsomniaReadyAt");

        CompoundTag personality = updated.getCompound("Personality");
        shiftDays(personality, dayDelta, "RequestDay", "InteractionCountDay");
        CompoundTag request = personality.getCompound("Request");
        shiftDays(request, dayDelta, "ScheduledDay");
        shiftTicks(request, gameDelta, "Started", "Expires");
        shiftNonnegativeTick(request, gameDelta, "CombFetchStart");
        shiftDays(updated.getCompound("Work"), dayDelta, "ObservedDay", "BreakDay");
        shiftDays(updated.getCompound("Wardrobe"), dayDelta, "RollDay", "ChangeDay", "SleepwearDay");
        shiftDays(updated.getCompound("SharedSleep"), dayDelta, "RollDay", "RewardDay", "SessionDay");
        shiftDays(updated.getCompound("Wish"), dayDelta, "CreatedDay", "DueDay");

        // Historical diary entries retain their actual dates and text. Only
        // the writing cooldown is paused; no entries are invented for storage.
        shiftTicks(updated.getCompound("Diary"), gameDelta, "LastWriteTick");

        int protectedMeals = skippedMeals(fromDayTime, dayTime);
        updated.putInt("ThunderProtectedMeals", updated.getInt("ThunderProtectedMeals") | protectedMeals);
        CompoundTag notices = updated.getCompound("MealNotices");
        if (!notices.isEmpty()) {
            shiftDays(notices, dayDelta, "Day");
            notices.putLong("LatestTime", dayTime);
            notices.putInt("PendingMissed", notices.getInt("PendingMissed") & ~protectedMeals);
            notices.putInt("PendingStart", notices.getInt("PendingStart") & ~protectedMeals);
        }
        // A soul spell is not a bed. Storage must not grant overnight sleep.
        updated.putBoolean("SleepingLast", false);
        updated.putLong("SleepNight", Long.MIN_VALUE);

        entity.put(CARE, updated.copy());
        CompoundTag persistent = entity.getCompound(PERSISTENT);
        persistent.put(CARE, updated.copy());
        entity.put(PERSISTENT, persistent);
        entity.remove(PAUSE);
        entity.putBoolean(RESUMED, true);
    }

    private static CompoundTag care(CompoundTag entity) {
        if (entity.contains(CARE, Tag.TAG_COMPOUND)) return entity.getCompound(CARE);
        CompoundTag persistent = entity.getCompound(PERSISTENT);
        return persistent.contains(CARE, Tag.TAG_COMPOUND) ? persistent.getCompound(CARE) : null;
    }

    /** Cover only meal windows that ended while inside the spell. */
    public static int skippedMeals(long from, long to) {
        if (to <= from) return 0;
        long fromClock = Math.floorMod(from, DAY);
        long toClock = Math.floorMod(to, DAY);
        int mask = 0;
        for (int slot = 0; slot < 3; slot++) {
            long end = slot * 6000L + 2000L;
            // Calendar dates were rebased above, while the feeding record is
            // the same paused care day. A meal already missed before storing
            // must not become forgiven merely because many world days passed.
            if (toClock >= end && fromClock < end) mask |= 1 << slot;
        }
        return mask;
    }

    private static void shiftDays(CompoundTag tag, long delta, String... keys) {
        for (String key : keys) {
            if (!tag.contains(key, Tag.TAG_LONG)) continue;
            long value = tag.getLong(key);
            if (value != Long.MIN_VALUE) tag.putLong(key, add(value, delta));
        }
    }

    private static void shiftTicks(CompoundTag tag, long delta, String... keys) {
        for (String key : keys) {
            if (tag.contains(key, Tag.TAG_LONG) && tag.getLong(key) > 0L) {
                tag.putLong(key, add(tag.getLong(key), delta));
            }
        }
    }

    private static void shiftNonnegativeTick(CompoundTag tag, long delta, String key) {
        if (tag.contains(key, Tag.TAG_LONG) && tag.getLong(key) >= 0L) {
            tag.putLong(key, add(tag.getLong(key), delta));
        }
    }

    private static long add(long value, long delta) {
        try {
            return Math.addExact(value, delta);
        } catch (ArithmeticException overflow) {
            return delta > 0L ? Long.MAX_VALUE : Long.MIN_VALUE + 1L;
        }
    }
}
