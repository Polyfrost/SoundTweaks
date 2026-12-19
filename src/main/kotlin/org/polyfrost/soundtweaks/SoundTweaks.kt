package org.polyfrost.soundtweaks

import net.fabricmc.api.ModInitializer
import net.minecraft.client.Minecraft
import net.minecraft.resources.Identifier
import org.polyfrost.oneconfig.api.event.v1.EventManager
import org.polyfrost.oneconfig.api.event.v1.events.ResourceFinishedLoading
import org.polyfrost.soundtweaks.config.SoundTweaksConfig

object SoundTweaks : ModInitializer {
    const val ID = "soundtweaks"
    const val NAME = "SoundTweaks"

    @JvmStatic
    var config: SoundTweaksConfig? = null
    val volumes = mutableMapOf<Identifier, Float>()

    override fun onInitialize() {
        // on 1.8 this event loads config too early (before sounds are registered) so it's handled separately
        //? if > 1.8.9 {
        EventManager.register(ResourceFinishedLoading::class) { _ ->
            loadConfig()
        }
        //?}
    }

    fun loadConfig() {
        if (config == null) {
            config = SoundTweaksConfig()
        }
        config?.preload()
    }

    fun getSounds(): Collection<Identifier> {
        val soundManager = Minecraft.getInstance().soundManager
        //? if 1.8.9 {
        /*return soundManager.registry.keySet()
        *///?} else
        return soundManager.availableSounds
    }
}
