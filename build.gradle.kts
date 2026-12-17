plugins {
    id("net.morthen.gradle.multiloader") version "0.3.0"

    id("net.fabricmc.fabric-loom") version "1.19.3" apply false
    id("net.minecraftforge.gradle") version "7.0.40" apply false
    id("net.neoforged.moddev") version "2.0.148" apply false
}

val supportedVersions = providers.gradleProperty("supported_minecraft_versions")
    .map { versions -> versions.split(",").map { it.trim() } }

// Shared settings for every subproject. Mod info and loader versions are read from gradle.properties.
multiloaderSettings {
    withGametest()

    // Game directories of all runs live in common/runs
    commonRunDirectory = true

    applyMetadataReplacements(
        listOf("pack.mcmeta", "*.mixins.json", "fabric.mod.json", "META-INF/mods.toml", "META-INF/neoforge.mods.toml"),
        mapOf(
            "fabric_api" to fabricApiVersion,
            "fabric_loader" to fabricLoaderVersion,
            "forge_version" to forgeVersion,
            "neoforge_version" to neoforgeVersion,
            "minecraft_version_max" to supportedVersions.map { it.last() },
            "sources_url" to providers.gradleProperty("sources_url"),
            "issues_url" to providers.gradleProperty("issues_url")
        )
    )

    runs {
        register("client") {
            client()
            programArgs("--username", modAuthor.get())
            loadedMods.add(modId)
        }
        register("server") {
            server()
            loadedMods.add(modId)
        }
    }

    // Uploads to CurseForge (curseforge_id) and Modrinth (modrinth_id)
    withModPublish {
        // The jars also run on the other supported versions, not only on minecraft_version
        additionalMinecraftVersions.addAll(supportedVersions)

        dependencies {
            fabric {
                requires("fabric-api")
            }
        }
    }
}
