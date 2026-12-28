// This mod's own build logic, applied to every target after its build.<toolchain>.gradle.kts. The other build files
// (build.*.gradle.kts, buildSrc/, settings.gradle.kts, stonecutter.gradle.kts) belong to the template and are replaced
// by a template sync (dev/template.json), so anything only this mod needs goes here or in the gradle.properties files.
//
// Most dependencies on other mods need no code: list maven coordinates in versions/<target>/gradle.properties as
// deps.compile_mods (compile against), deps.dev_mods (present in runClient / runServer and the playtests) and
// deps.dev_mods_client (runClient only: client-only mods such as Sodium).
//
// Loader plugins have no typed accessors in this file, so name configurations as strings; `t` knows the right ones.

val t = extra["target"] as ModTarget

// Examples:
//
// repositories {
//     maven("https://maven.sample.org/releases") { name = "Sample" }
// }
//
// dependencies {
//     // a library shipped inside the jar (jar-in-jar) on every target
//     "implementation"("org.sample:library:1.0")
//     t.includeConfiguration("org.sample:library:1.0")
//
//     // only some targets: t.loader ("fabric", "neoforge", "forge"), t.mc, t.matches(">=1.21 <26.1"), t.optional("deps.x")
//     // Fabric API (the template does everything with mixins): add deps.fabric_api to every Fabric target's
//     // versions/<target>/gradle.properties and "fabric-api": "*" to fabric.mod.json "depends"
//     if (t.loader == "fabric") {
//         t.modConfiguration("implementation")("net.fabricmc.fabric-api:fabric-api:${t.prop("deps.fabric_api")}")
//     }
// }

repositories {
    // TxniLib's builds for these versions, from the clone beside this one (../txnilib, `gradlew dist`)
    flatDir { dirs(rootProject.file("../txnilib/dist")) }
}

if (t.loader == "fabric") {
    // Dev runs only: ModernFix (it comes with Comparator) can't handle a mod whose files lie in several folders and
    // reports them as missing, so its sounds would not load. A jar has one root and is not affected.
    val option = "mixin.perf.resourcepacks=false"
    val config = file("run/config/modernfix-mixins.properties")
    if (!config.exists() || option !in config.readLines()) {
        config.parentFile.mkdirs()
        config.appendText("$option\n")
    }
}

if (t.loader == "fabric" && t.matches("<1.17")) {
    // Playtests only: this Fabric API reads one folder per mod (the classes), so the sounds would be missing.
    // Starts the game from one folder that holds everything, build/playtest/root, by rewriting the launch file
    // playtest.py reads.
    for (mode in listOf("client", "server")) {
        val oneFolder = tasks.register("playtest${mode.replaceFirstChar { it.uppercase() }}OneFolder") {
            val file = layout.buildDirectory.file("playtest/$mode.launch.json").get().asFile
            val root = layout.buildDirectory.dir("playtest/root-$mode").get().asFile
            doLast {
                if (!file.exists()) return@doLast
                @Suppress("UNCHECKED_CAST")
                val launch = groovy.json.JsonSlurper().parse(file) as MutableMap<String, Any?>
                val folders = (launch["outputs"] as List<*>).map { it.toString() }
                project.sync {
                    from(folders)
                    into(root)
                    duplicatesStrategy = DuplicatesStrategy.INCLUDE
                }
                launch["classpath"] = listOf(root.absolutePath) + (launch["classpath"] as List<*>).filter { it !in folders }
                file.writeText(groovy.json.JsonOutput.prettyPrint(groovy.json.JsonOutput.toJson(launch)))
            }
        }
        tasks.matching { it.name == "playtest${mode.replaceFirstChar { it.uppercase() }}Launch" }.configureEach { finalizedBy(oneFolder) }
    }
}

// Dev runs only: FancyMenu 3 shows its welcome screen in place of the title screen, which the playtests wait for. Its
// options file only exists after a first start, so that one still has to be closed by hand (or timed out).
file("run/config/fancymenu/options.txt").takeIf { it.exists() }?.let {
    val text = it.readText()
    if ("show_welcome_screen = 'true'" in text) it.writeText(text.replace("show_welcome_screen = 'true'", "show_welcome_screen = 'false'"))
}
