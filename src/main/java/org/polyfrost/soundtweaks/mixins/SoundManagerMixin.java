package org.polyfrost.soundtweaks.mixins;

//? if 1.8.9 {
/*import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.sounds.SoundEngine;
import org.polyfrost.soundtweaks.SoundTweaks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// the shared Feather overrides name 1.8.9's SoundManager SoundEngine
@Mixin(SoundEngine.class)
public class SoundManagerMixin {
    @Inject(method = "reload", at = @At("RETURN"))
    private void soundtweaks$loadConfig(ResourceManager resourceManager, CallbackInfo ci) {
        SoundTweaks.INSTANCE.loadConfig();
    }
}
*///?}
