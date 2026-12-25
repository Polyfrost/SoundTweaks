package org.polyfrost.soundtweaks.mixins;

//? if 1.8.9 {
/*import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.polyfrost.soundtweaks.SoundPredictor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    @WrapWithCondition(
        method = "handleSoundEvent",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;playSound(DDDLjava/lang/String;FFZ)V")
    )
    private boolean soundtweaks$dropPredictedEcho(ClientLevel world, double x, double y, double z, String sound, float volume, float pitch, boolean ignoreDistance) {
        return !SoundPredictor.consumeEcho(sound, x, y, z, volume, pitch);
    }
}
*///?}
