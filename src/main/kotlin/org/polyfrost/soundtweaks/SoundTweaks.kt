package org.polyfrost.soundtweaks

import net.fabricmc.api.ModInitializer
import net.minecraft.client.Minecraft
//? if > 1.8.9
import net.minecraft.network.chat.contents.TranslatableContents
import net.minecraft.resources.Identifier
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import org.polyfrost.oneconfig.api.event.v1.EventManager
import org.polyfrost.oneconfig.api.event.v1.events.ResourceFinishedLoading
import org.polyfrost.oneconfig.api.event.v1.events.ScreenOpenEvent
import org.polyfrost.soundtweaks.config.SoundTweaksConfig

object SoundTweaks : ModInitializer {
    val LOGGER: Logger = LogManager.getLogger("SoundTweaks")
    const val ID = "soundtweaks"
    const val NAME = "SoundTweaks"

    @JvmStatic
    var config: SoundTweaksConfig? = null
    val volumes = mutableMapOf<Identifier, Float>()

    override fun onInitialize() {
        EventManager.register(ScreenOpenEvent::class) { _ -> config?.stopPreview() }
        // on 1.8 this event loads config too early (before sounds are registered) so it's handled separately
        //? if > 1.8.9 {
        EventManager.register(ResourceFinishedLoading::class) { _ ->
            loadConfig()
        }
        //?}
    }

    fun loadConfig() {
        val existing = config
        if (existing != null) {
            existing.preload()
            existing.refreshTitleKeys()
            return
        }
        config = SoundTweaksConfig().also { it.preload() }
    }

    fun getSounds(): Collection<Identifier> {
        val soundManager = Minecraft.getInstance().soundManager
        //? if 1.8.9 {
        /*return soundManager.registry.keySet()
        *///?} else
        return soundManager.availableSounds
    }

    fun subtitleKey(location: Identifier): String? {
        //? if 1.8.9 {
        /*return null
        *///?} else {
        return (Minecraft.getInstance().soundManager.getSoundEvent(location)?.subtitle?.contents as? TranslatableContents)?.key
        //?}
    }
}
