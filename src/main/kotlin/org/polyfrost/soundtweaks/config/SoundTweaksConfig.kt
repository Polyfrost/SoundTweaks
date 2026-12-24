package org.polyfrost.soundtweaks.config

import net.fabricmc.loader.api.FabricLoader
import net.minecraft.resources.Identifier
import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.Properties
import org.polyfrost.oneconfig.api.config.v1.Tree
import org.polyfrost.oneconfig.api.config.v1.Visualizer
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import org.polyfrost.oneconfig.api.config.v1.dsl.category
import org.polyfrost.oneconfig.api.config.v1.dsl.subcategory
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
            val titleKeys = titleKeys(sounds)
            sounds.keys.sortedBy { it.namespace != "minecraft" }.forEach { location ->
                val pathParts = location.path.split('.')
                val groupName = pathParts.firstOrNull()?.toTitleCase() ?: "General"
                val groupKey = GROUP_KEYS[pathParts.first()]
                val titleKey = titleKeys[location]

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
                        subcategory = FabricLoader.getInstance().getModContainer(location.namespace).orElse(null)?.metadata?.name ?: location.namespace.toTitleCase()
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

    fun refreshTitleKeys() {
        val tree = tree ?: return
        val sounds = getSounds().filterKeys { tree.getProp(propertyId(it)) != null }
        val titleKeys = titleKeys(sounds)
        for (location in sounds.keys) {
            val node = tree.getProp(propertyId(location)) ?: continue
            val key = titleKeys[location]
            if (key != null) node.addMetadata("titleKey", key) else node.removeMetadata("titleKey")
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
