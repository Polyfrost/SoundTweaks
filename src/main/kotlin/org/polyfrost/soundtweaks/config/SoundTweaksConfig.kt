package org.polyfrost.soundtweaks.config

import net.minecraft.resources.Identifier
import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.Properties
import org.polyfrost.oneconfig.api.config.v1.Tree
import org.polyfrost.oneconfig.api.config.v1.Visualizer
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import org.polyfrost.oneconfig.api.config.v1.dsl.category
import org.polyfrost.oneconfig.api.config.v1.dsl.visualizer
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

    @Suppress("UnstableApiUsage")
    override fun makeTree(): Tree {
        return super.makeTree().apply {
            val sounds = getSounds()
            val subtitleKeys = sounds.mapValues { (_, events) -> subtitleKey(events) }
            fun group(path: String) = path.substringBefore('.').let { GROUP_KEYS[it] ?: it }
            fun label(location: Identifier, key: String) = group(location.path) to Platform.i18n().translateString(key)
            val sharedLabels = subtitleKeys.mapNotNull { (location, key) -> key?.let { label(location, it) } }
                .groupingBy { it }.eachCount().filterValues { it > 1 }.keys
            sounds.forEach { (location, _) ->
                val pathParts = location.path.split('.')
                val groupName = pathParts.firstOrNull()?.toTitleCase() ?: "General"
                val groupKey = GROUP_KEYS[pathParts.first()]
                val titleKey = subtitleKeys[location]?.takeIf { label(location, it) !in sharedLabels }

                val optionTitle = if (pathParts.size > 1) {
                    pathParts.drop(1).joinToString(" ").toTitleCase()
                } else {
                    location.path.toTitleCase()
                }

                put(
                    Properties.functional(
                        { volumes[location] ?: 100.0f },
                        { volumes[location] = it },
                        location.toString().replace(":", "_").replace(".", "_"),
                        optionTitle,
                        description = "Internal ID: $location",
                        type = Float::class.javaObjectType
                    ).apply {
                        visualizer = Visualizer.SliderVisualizer::class.java
                        // thank you scope
                        this.category = groupName
                        groupKey?.let { addMetadata("categoryKey", it) }
                        titleKey?.let { addMetadata("titleKey", it) }
                        addMetadata("min", 0f)
                        addMetadata("max", 200f)
                        addMetadata("step", 0f)
                    }
                )
            }
        }
    }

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
