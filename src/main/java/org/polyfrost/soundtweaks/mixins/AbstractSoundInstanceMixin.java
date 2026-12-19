package org.polyfrost.soundtweaks.mixins;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
//? if 1.8.9 {
/*import net.minecraft.client.sound.instance.AbstractSoundInstance;
*///?} else
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.resources.Identifier;
import org.polyfrost.soundtweaks.SoundTweaks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractSoundInstance.class)
public abstract class AbstractSoundInstanceMixin {

    //~ if >= 1.21.11 'getLocation' -> 'getIdentifier' {
    @Shadow
    public abstract Identifier getIdentifier();
    //~}

    @ModifyReturnValue(method = "getVolume", at = @At("RETURN"))
    private float soundtweaks$modifyVolume(float volume) {
        if (SoundTweaks.getConfig() == null || !SoundTweaks.getConfig().getEnabled()) {
            return volume;
        }
        //~ if >=1.21.11 'getLocation' -> 'getIdentifier'
        Float modifier = SoundTweaks.INSTANCE.getVolumes().get(getIdentifier());
        if (modifier == null || modifier == 100.0f) {
            return volume;
        }
        return volume * (modifier / 100);
    }
}
