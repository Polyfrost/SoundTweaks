package org.polyfrost.soundtweaks.config

import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.Minecraft
//? if > 1.8.9 {
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.client.resources.sounds.SoundInstance
//?} else {
/*import net.minecraft.client.sound.instance.SimpleSoundInstance
import net.minecraft.client.sound.instance.SoundInstance
*///?}
import net.minecraft.resources.Identifier
//? if > 1.8.9
import net.minecraft.sounds.SoundSource
import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.Properties
import org.polyfrost.oneconfig.api.config.v1.Tree
import org.polyfrost.oneconfig.api.config.v1.Visualizer
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import org.polyfrost.oneconfig.api.config.v1.dsl.category
import org.polyfrost.oneconfig.api.config.v1.dsl.subcategory
import org.polyfrost.oneconfig.api.config.v1.dsl.visualizer
import org.polyfrost.oneconfig.api.notifications.v1.Notifications
import org.polyfrost.oneconfig.api.platform.v1.Platform
import org.polyfrost.soundtweaks.SoundTweaks
import org.polyfrost.soundtweaks.SoundTweaks.getSounds
import org.polyfrost.soundtweaks.SoundTweaks.subtitleKey
import org.polyfrost.soundtweaks.SoundTweaks.volumes

class SoundTweaksConfig : Config("${SoundTweaks.ID}.json", SoundTweaks.NAME, Category.QOL) {
    @Switch(
        title = "Enabled",
        subcategory = "General"
    )
    var enabled = true

    // TODO: Debug the below (does it still happen?)
    // This shit does not safe/load correctly and idfk how
    // might have something to do with @JvmField
    @Switch(
        title = "Remove Volume Cap",
        description = "Allows sounds to bypass Minecraft's 100% volume limit.\nAlready played sounds require a restart to become louder.",
        subcategory = "General"
    )
    @JvmField
    var removeVolumeCap: Boolean = false

    private var preview: SoundInstance? = null

    @Suppress("UnstableApiUsage")
    override fun makeTree(): Tree {
        return super.makeTree().apply {
            val sounds = getSounds()
            val titleKeys = titleKeys(sounds)
            sounds.keys.sortedBy { it.namespace != "minecraft" }.forEach { location ->
                val pathParts = location.path.split('.')
                val groupName = pathParts.firstOrNull()?.toTitleCase() ?: "General"
                val groupKey = GROUP_KEYS[pathParts.first()]
                val titleKey = titleKeys[location]

                val modName = FabricLoader.getInstance().getModContainer(location.namespace).orElse(null)?.metadata?.name ?: location.namespace.toTitleCase()

                val optionTitle = if (pathParts.size > 1) {
                    pathParts.drop(1).joinToString(" ").toTitleCase()
                } else {
                    location.path.toTitleCase()
                }

                put(
                    Properties.functional(
                        { volumes[location] ?: 100.0f },
                        { volumes[location] = it },
                        propertyId(location),
                        optionTitle,
                        description = "Internal ID: $location",
                        type = Float::class.javaObjectType
                    ).apply {
                        visualizer = Visualizer.SliderVisualizer::class.java
                        // thank you scope
                        this.category = groupName
                        subcategory = modName
                        groupKey?.let { addMetadata("categoryKey", it) }
                        titleKey?.let { addMetadata("titleKey", it) }
                        addMetadata("min", 0f)
                        addMetadata("max", 200f)
                        addMetadata("step", 0f)
                    }
                )
                put(
                    Properties.dummy(
                        previewId(location),
                        optionTitle,
                        description = "Plays $location at the given volume and default pitch.",
                    ).apply {
                        visualizer = Visualizer.ButtonVisualizer::class.java
                        this.category = groupName
                        subcategory = modName
                        groupKey?.let { addMetadata("categoryKey", it) }
                        titleKey?.let { addMetadata("titleKey", it) }
                        addMetadata("text", "Preview")
                        addMetadata("runnable", Runnable {
                            runCatching { playPreview(location) }.onFailure {
                                Notifications.error("SoundTweaks", "Failed to play sound $location")
                                SoundTweaks.LOGGER.warn("Failed to play sound {}", location, it)
                            }
                        })
                    }
                )
            }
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

    fun refreshTitleKeys() {
        val tree = tree ?: return
        val sounds = getSounds().filterKeys { tree.getProp(propertyId(it)) != null }
        val titleKeys = titleKeys(sounds)
        for (location in sounds.keys) {
            val key = titleKeys[location]
            for (id in listOf(propertyId(location), previewId(location))) {
                val node = tree.getProp(id) ?: continue
                if (key != null) node.addMetadata("titleKey", key) else node.removeMetadata("titleKey")
            }
        }
    }

    private fun titleKeys(sounds: Map<Identifier, Any>): Map<Identifier, String> {
        val subtitleKeys = sounds.mapValues { (_, events) -> subtitleKey(events) }
        fun label(location: Identifier, key: String) =
            location.path.substringBefore('.').let { GROUP_KEYS[it] ?: it } to Platform.i18n().translateString(key)
        val sharedLabels = subtitleKeys.mapNotNull { (location, key) -> key?.let { label(location, it) } }
            .groupingBy { it }.eachCount().filterValues { it > 1 }.keys
        return buildMap {
            for ((location, key) in subtitleKeys) if (key != null && label(location, key) !in sharedLabels) put(location, key)
        }
    }

    private fun propertyId(location: Identifier) = location.toString().replace(":", "_").replace(".", "_")

    private fun previewId(location: Identifier) = "preview:${propertyId(location)}"

    private companion object {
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
