package org.polyfrost.soundtweaks.config

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.Minecraft
//~ if 1.8.9 'client.resources.sounds.Simple' -> 'client.sound.instance.Simple'
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.resources.Identifier
//? if > 1.8.9
import net.minecraft.sounds.SoundSource
import org.polyfrost.design.ui.ExperimentalDesignUiApi
import org.polyfrost.design.ui.components.TextButton
import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.Properties
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.config.v1.Tree
import org.polyfrost.oneconfig.api.config.v1.Visualizer
import org.polyfrost.oneconfig.api.config.v1.addDependency
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import org.polyfrost.oneconfig.api.config.v1.dsl.category
import org.polyfrost.oneconfig.api.config.v1.dsl.subcategory
import org.polyfrost.oneconfig.api.notifications.v1.Notifications
import org.polyfrost.oneconfig.api.platform.v1.Platform
import org.polyfrost.soundtweaks.SoundTweaks
import org.polyfrost.soundtweaks.SoundTweaks.getSounds
import org.polyfrost.soundtweaks.SoundTweaks.subtitleKey
import org.polyfrost.soundtweaks.SoundTweaks.volumes

class SoundTweaksConfig : Config("${SoundTweaks.ID}.json", "/assets/soundtweaks/soundtweaks_dark.svg", SoundTweaks.NAME, Category.QOL) {
    @Switch(
        title = "Enabled",
        subcategory = "General"
    )
    var enabled = true

    @Switch(
        title = "Remove Volume Cap",
        description = "Allows sounds to bypass Minecraft's 100% volume limit.\nAlready played sounds require a restart to become louder.",
        subcategory = "General"
    )
    @JvmField
    var removeVolumeCap: Boolean = false

    //? if 1.8.9 {
    /*@Switch(
        title = "Instant Block Place Sounds",
        description = "Removes the delay on block place sounds caused by high ping.",
        subcategory = "Latency"
    )
    var instantPlaceSounds = true
    *///?}

    private var preview: SoundInstance? = null

    init {
        disableAllUnless("enabled")
    }

    override fun makeTree(): Tree {
        // the options of another profile are built from these, and it may have no volume saved for every sound
        volumes.clear()
        return super.makeTree().apply {
            val sounds = getSounds()
            val titleKeys = titleKeys(sounds)
            sounds.sortedBy { it.namespace != "minecraft" }.forEach { put(volumeProperty(it, titleKeys[it])) }
        }
    }

    private fun volumeProperty(location: Identifier, titleKey: String?): Property<*> {
        val pathParts = location.path.split('.')
        val groupName = pathParts.firstOrNull()?.toTitleCase() ?: "General"
        val groupKey = GROUP_KEYS[pathParts.first()]

        val modName = FabricLoader.getInstance().getModContainer(location.namespace).orElse(null)?.metadata?.name ?: location.namespace.toTitleCase()

        val optionTitle = if (pathParts.size > 1) {
            pathParts.drop(1).joinToString(" ").toTitleCase()
        } else {
            location.path.toTitleCase()
        }

        return Properties.functional(
            { volumes[location] ?: DEFAULT_VOLUME },
            { volumes[location] = it },
            propertyId(location),
            optionTitle,
            description = "Internal ID: $location",
            type = Float::class.javaObjectType
        ).apply {
            addMetadata("visualizer", previewSlider(location))
            // thank you scope
            this.category = groupName
            subcategory = modName
            groupKey?.let { addMetadata("categoryKey", it) }
            titleKey?.let { addMetadata("titleKey", it) }
            // OneConfig only captures defaults for sounds that exist when the config is built
            addMetadata("default", DEFAULT_VOLUME)
            addMetadata("min", 0f)
            addMetadata("max", 200f)
            addMetadata("step", 0f)
        }
    }

    @OptIn(ExperimentalDesignUiApi::class)
    private fun previewSlider(location: Identifier) = Visualizer { prop ->
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.End),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Visualizer[Visualizer.SliderVisualizer::class.java]?.visualize(prop)
            TextButton("Preview", {
                runCatching { playPreview(location) }.onFailure {
                    Notifications.error("SoundTweaks", "Failed to play sound $location")
                    SoundTweaks.LOGGER.warn("Failed to play sound {}", location, it)
                }
            }, sound = null)
        }
    }

    private fun playPreview(location: Identifier) {
        stopPreview()
        //? if > 1.8.9 {
        val instance = SimpleSoundInstance(location, SoundSource.MASTER, 1f, 1f, SoundInstance.createUnseededRandom(), false, 0, SoundInstance.Attenuation.NONE, 0.0, 0.0, 0.0, true)
        //?} else {
        /*val instance = SimpleSoundInstance.of(location)
        *///?}
        preview = instance
        Minecraft.getInstance().soundManager.play(instance)
    }

    fun stopPreview() {
        preview?.let { Minecraft.getInstance().soundManager.stop(it) }
        preview = null
    }

    fun refreshSounds() {
        val tree = tree ?: return
        val sounds = getSounds()
        val titleKeys = titleKeys(sounds)
        for (location in sounds) {
            val key = titleKeys[location]
            val id = propertyId(location)
            val node: Property<*>? = tree.getProp(id)
            // an option without a slider only holds the saved volume of a sound that was missing until now
            if (node?.getMetadata<Any>("visualizer") == null) {
                // like OneConfig does at startup, drop a saved value that isn't a volume
                if (node?.get() !is Number) tree.remove(id)
                tree.put(volumeProperty(location, key))
                tree.addDependency(id, "enabled")
            } else if (key != null) {
                node.addMetadata("titleKey", key)
            } else {
                node.removeMetadata("titleKey")
            }
        }
    }

    private fun titleKeys(sounds: Collection<Identifier>): Map<Identifier, String> {
        val subtitleKeys = sounds.associateWith(::subtitleKey)
        fun label(location: Identifier, key: String) =
            location.path.substringBefore('.').let { GROUP_KEYS[it] ?: it } to Platform.i18n().translateString(key)
        val sharedLabels = subtitleKeys.mapNotNull { (location, key) -> key?.let { label(location, it) } }
            .groupingBy { it }.eachCount().filterValues { it > 1 }.keys
        return buildMap {
            for ((location, key) in subtitleKeys) if (key != null && label(location, key) !in sharedLabels) put(location, key)
        }
    }

    private fun propertyId(location: Identifier) = location.toString().replace(":", "_").replace(".", "_")

    private companion object {
        const val DEFAULT_VOLUME = 100f

        val GROUP_KEYS = mapOf(
            "ambient" to "soundCategory.ambient",
            "block" to "soundCategory.block",
            "music" to "soundCategory.music",
            "music_disc" to "soundCategory.record",
            "records" to "soundCategory.record",
            "ui" to "soundCategory.ui",
            "weather" to "soundCategory.weather",
        )
    }

    private fun String.toTitleCase() = replace("_", " ")
        .split(" ")
        .joinToString(" ") { word ->
            word.lowercase().replaceFirstChar { it.titlecase() }
        }
}
