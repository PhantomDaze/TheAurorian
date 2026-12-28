plugins {
    id("dev.kikugie.stonecutter")
}

val activeNode = providers.gradleProperty("stonecutter.active").orNull ?: "1.21.1"
stonecutter active activeNode

stonecutter.registerChiseled(tasks.register("chiseledBuild", stonecutter.chiseled) {
    group = "verification"
    ofTask("build")
})
