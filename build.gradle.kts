import net.morthen.gradle.multiloader.api.Loader

plugins {
    id("net.morthen.gradle.multiloader") version "0.3.0"

    id("net.fabricmc.fabric-loom") version "1.19.3" apply false
    id("net.minecraftforge.gradle") version "7.0.40" apply false
    id("net.neoforged.moddev") version "2.0.148" apply false
}

val testmodId = "resourcelibrary_test"

// Shared settings for every subproject. Mod info and loader versions are read from gradle.properties.
multiloaderSettings {
    withTestmod {
        modId = testmodId
        serverRun = false
    }

    applyMetadataReplacements(
        listOf("pack.mcmeta", "*.mixins.json", "fabric.mod.json", "META-INF/mods.toml", "META-INF/neoforge.mods.toml"),
        mapOf(
            "mod_credits" to providers.gradleProperty("mod_credits"),
            "minecraft_version_range" to providers.gradleProperty("minecraft_version_range"),
            "fabric_api_version" to fabricApiVersion,
            "fabric_loader_version" to fabricLoaderVersion,
            "forge_version" to forgeVersion,
            "forge_version_range" to providers.gradleProperty("forge_version_range"),
            "forge_loader_version_range" to providers.gradleProperty("forge_loader_version_range"),
            "neoforge_version" to neoforgeVersion,
            "neoforge_loader_version_range" to providers.gradleProperty("neoforge_loader_version_range")
        )
    )

    runs {
        named("testmodClient") {
            programArgs("--username", "Dev")
            runDirectory("client")
        }

        // Data generation for the testmod. The data runs of the plugin always generate for mod_id,
        // so the id of the testmod has to be passed by hand.
        register("testmodDatagen") {
            onlyOn(Loader.FABRIC)
            client()
            displayName("Testmod Datagen")
            sourceSetName = "testmod"
            runDirectory("data")
            systemProperty("fabric-api.datagen", "")
            systemProperty("fabric-api.datagen.output-dir", file("fabric/src/testmod/generated").absolutePath)
            systemProperty("fabric-api.datagen.modid", testmodId)
        }
        register("testmodData") {
            onlyOn(Loader.NEOFORGE)
            clientData {
                outputDirectory = layout.projectDirectory.dir("neoforge/src/testmod/generated")
                existingResources.from(layout.projectDirectory.dir("neoforge/src/testmod/resources"))
            }
            displayName("Testmod Datagen")
            sourceSetName = "testmod"
            runDirectory("data")
            // --flat: no subdirectory per mod id in the output
            programArgs("--mod", testmodId, "--flat")
            loadedMods.addAll(modId.get(), testmodId)
        }
        register("forgeTestmodData") {
            onlyOn(Loader.FORGE)
            clientData {
                outputDirectory = layout.projectDirectory.dir("forge/src/testmod/generated")
                existingResources.from(layout.projectDirectory.dir("forge/src/testmod/resources"))
            }
            displayName("Testmod Datagen")
            sourceSetName = "testmod"
            runDirectory("data")
            programArgs("--mod", testmodId, "--flat")
        }
    }

    // Uploads to CurseForge (curseforge_id) and Modrinth (modrinth_id)
    withModPublish {
        dependencies {
            fabric {
                requires("fabric-api")
            }
        }
    }
}
