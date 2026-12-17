import net.morthen.gradle.multiloader.api.Loader

plugins {
    id("net.morthen.gradle.multiloader")
}

multiloader {
    loader = Loader.COMMON
}

dependencies {
    compileOnly("org.spongepowered:mixin:0.8.5")
}
