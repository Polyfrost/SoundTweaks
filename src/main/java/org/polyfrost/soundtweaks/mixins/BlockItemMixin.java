package org.polyfrost.soundtweaks.mixins;

//? if 1.8.9 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.item.PlaceableItem;
import net.minecraft.item.SlabItem;
import net.minecraft.item.SnowLayerItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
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
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;playSound(DDDLjava/lang/String;FF)V")
    )
    private void soundtweaks$playPlaceSound(Level world, double x, double y, double z, String sound, float volume, float pitch, Operation<Void> original) {
        original.call(world, x, y, z, sound, volume, pitch);
        SoundTweaksConfig config = SoundTweaks.getConfig();
        if (world instanceof ClientLevel level && config != null && config.getEnabled() && config.getInstantPlaceSounds()) {
            HitResult target = Minecraft.getInstance().hitResult;
            BlockPos clicked = target != null && target.getPos() != null ? target.getPos() : new BlockPos(x, y, z);
            SoundPredictor.predict(sound, x, y, z, clicked.getX() + 0.5, clicked.getY() + 0.5, clicked.getZ() + 0.5, volume, pitch);
            level.playSound(x, y, z, sound, volume, pitch, false);
        }
    }
}
*///?}
