package com.vicoleagues.mechanomania.mixin;

import com.vicoleagues.mechanomania.client.HostClientAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.seibel.distanthorizons.core.api.internal.ClientApi", remap = false)
public abstract class DhDebugKeyMixin {
    @Inject(method = "keyPressedEvent(I)V", at = @At("HEAD"), cancellable = true)
    private void mechanomania$hostOnlyDebugKeys(int key, CallbackInfo ci) {
        if (!HostClientAccess.canEdit()) ci.cancel();
    }
}
