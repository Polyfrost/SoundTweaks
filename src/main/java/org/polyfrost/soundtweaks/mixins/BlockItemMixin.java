package org.polyfrost.soundtweaks.mixins;

//? if 1.8.9 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.BlockItem;
import net.minecraft.item.PlaceableItem;
import net.minecraft.item.SlabItem;
import net.minecraft.item.SnowLayerItem;
import net.minecraft.world.World;
import org.polyfrost.soundtweaks.SoundPredictor;
import org.polyfrost.soundtweaks.SoundTweaks;
import org.polyfrost.soundtweaks.config.SoundTweaksConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// The client runs the same placement as the server, but in 1.8.9 its place sound is a no-op and only the server's packet is heard.
@Mixin({BlockItem.class, SlabItem.class, PlaceableItem.class, SnowLayerItem.class})
public class BlockItemMixin {
    @WrapOperation(
        method = {"useOn", "combineSlabs"},
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;playSound(DDDLjava/lang/String;FF)V")
    )
    private void soundtweaks$playPlaceSound(World world, double x, double y, double z, String sound, float volume, float pitch, Operation<Void> original) {
        original.call(world, x, y, z, sound, volume, pitch);
        SoundTweaksConfig config = SoundTweaks.getConfig();
        if (world instanceof ClientWorld && config != null && config.getEnabled() && config.getInstantPlaceSounds()) {
            SoundPredictor.predict(sound, x, y, z);
            ((ClientWorld) world).playSound(x, y, z, sound, volume, pitch, false);
        }
    }
}
*///?}
