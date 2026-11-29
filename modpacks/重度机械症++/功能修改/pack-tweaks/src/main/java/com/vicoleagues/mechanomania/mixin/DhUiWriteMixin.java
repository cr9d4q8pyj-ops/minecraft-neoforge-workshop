package com.vicoleagues.mechanomania.mixin;

import com.vicoleagues.mechanomania.client.HostClientAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.seibel.distanthorizons.core.config.types.ConfigEntry", remap = false)
public abstract class DhUiWriteMixin {
    @Inject(method = {"uiSet(Ljava/lang/Object;)V", "uiSetWithoutSaving(Ljava/lang/Object;)V"},
        at = @At("HEAD"), cancellable = true)
    private void mechanomania$hostOnlyUiWrite(Object value, CallbackInfo ci) {
        if (!HostClientAccess.canEdit()) ci.cancel();
    }
}
