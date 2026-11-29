package com.vicoleagues.mechanomania.mixin;

import com.seibel.distanthorizons.core.config.types.AbstractConfigBase;
import com.seibel.distanthorizons.core.config.types.ConfigCategory;
import com.seibel.distanthorizons.core.config.types.ConfigUiLinkedEntry;
import com.vicoleagues.mechanomania.client.HostClientAccess;
import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.seibel.distanthorizons.common.wrappers.gui.classicConfig.ClassicConfigGUI$DhButtonEntry_neoforge", remap = false)
public abstract class DhButtonEntryMixin {
    @Unique private static final Tooltip mechanomania$reason =
        Tooltip.create(Component.literal("仅存档房主可修改超视距设置"));
    @Shadow @Final private List<AbstractWidget> children;
    @Shadow @Final public AbstractConfigBase<?> dhConfigType;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void mechanomania$lockCreatedRow(CallbackInfo ci) {
        mechanomania$lockRow();
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void mechanomania$keepRowLocked(CallbackInfo ci) {
        mechanomania$lockRow();
    }

    @Unique
    private void mechanomania$lockRow() {
        if (HostClientAccess.canEdit()) return;
        AbstractConfigBase<?> entry = dhConfigType;
        if (entry instanceof ConfigUiLinkedEntry link) entry = link.get();
        // Categories remain browsable; only setting/action/reset widgets lock.
        if (entry instanceof ConfigCategory) return;
        for (AbstractWidget widget : children) {
            widget.active = false;
            widget.setTooltip(mechanomania$reason);
            if (widget instanceof EditBox text) {
                text.setEditable(false);
                text.setTextColor(0xA0A0A0);
                text.setFocused(false);
            }
        }
    }
}
