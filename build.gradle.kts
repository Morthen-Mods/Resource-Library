import net.morthen.gradle.multiloader.api.Loader

plugins {
    id("net.morthen.gradle.multiloader") version "0.3.0"

    id("net.fabricmc.fabric-loom") version "1.19.3" apply false
    id("net.minecraftforge.gradle") version "7.0.40" apply false
    id("net.neoforged.moddev") version "2.0.148" apply false
}

// Shared settings for every subproject. Mod info and loader versions are read from gradle.properties.
multiloaderSettings {
    // Only Fabric has a testmod
    withTestmod {
        modId = "testmod"
        serverRun = false
    }

    applyMetadataReplacements(
        listOf("pack.mcmeta", "*.mixins.json", "fabric.mod.json", "META-INF/mods.toml"),
        mapOf(
            "mod_credits" to providers.gradleProperty("mod_credits"),
            "minecraft_version_range" to providers.gradleProperty("minecraft_version_range"),
            "fabric_api_version" to fabricApiVersion,
            "fabric_loader_version" to fabricLoaderVersion,
            "forge_version" to forgeVersion,
            "forge_version_range" to providers.gradleProperty("forge_version_range"),
            "forge_loader_version_range" to providers.gradleProperty("forge_loader_version_range")
        )
    )

    runs {
        register("client") {
            client()
            programArgs("--username", "Dev")
            loadedMods.add(modId)
        }
        named("testmodClient") {
            onlyOn(Loader.FABRIC)
            programArgs("--username", "Dev")
            runDirectory("client")
        }
    }

    // Uploads to CurseForge (curseforge_id) and Modrinth (modrinth_id)
    withModPublish { }
}
