package com.vicoleagues.mechanomania.mixin;

import com.vicoleagues.mechanomania.WishLetterSync;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "cn.blockforge.generated.winefox1801000525.CareWishes", remap = false)
public abstract class WishLetterMixin {
    @Inject(method = "letterData", at = @At("RETURN"), cancellable = true)
    private static void mechanomania$readResumedDeadline(CallbackInfoReturnable<CompoundTag> cir) {
        cir.setReturnValue(WishLetterSync.current(cir.getReturnValue()));
    }
}
