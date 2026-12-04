import java.time.ZoneId
import java.time.ZonedDateTime

plugins {
    kotlin("jvm") version "2.2.21"
    application
}

repositories { mavenCentral() }

// Compile to Java 21 bytecode so the build works on any JDK >= 21 (Kotlin 2.2 can't target 25 yet).
java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21) } }

application { mainClass.set("aoc.runner.MainKt") }

// ---------------------------------------------------------------------------
// Advent of Code helpers
// ---------------------------------------------------------------------------

val aocYear = providers.gradleProperty("aoc.year").getOrElse("2026").toInt()
val requestedDay: Int? = providers.gradleProperty("day").orNull?.toInt()
val rootDirFile = layout.projectDirectory.asFile

/** Day from -Pday, otherwise today's day in December (AoC unlocks at midnight US Eastern). */
fun resolveDay(): Int {
    requestedDay?.let { return it }
    val now = ZonedDateTime.now(ZoneId.of("America/New_York"))
    require(now.monthValue == 12 && now.dayOfMonth <= 25) {
        "It's not December 1-25 in US Eastern time, so pass a day: -Pday=N"
    }
    return now.dayOfMonth
}

fun renderTemplate(name: String, day: Int): String =
    rootDirFile.resolve("templates/$name").readText()
        .replace("{{DAY2}}", "%02d".format(day))
        .replace("{{DAY}}", day.toString())
        .replace("{{YEAR}}", aocYear.toString())

fun createIfMissing(path: String, content: () -> String) {
    val file = rootDirFile.resolve(path)
    if (file.exists()) {
        println("  exists   $path")
    } else {
        file.parentFile.mkdirs()
        file.writeText(content())
        println("  created  $path")
    }
}

tasks.register("newDay") {
    group = "aoc"
    description = "Scaffold a day: ./gradlew newDay -Pday=5 (defaults to today in December). Never overwrites."
    notCompatibleWithConfigurationCache("writes into the source tree")
    doLast {
        val day = resolveDay()
        require(day in 1..25) { "Day must be between 1 and 25, got $day" }
        val d2 = "%02d".format(day)
        println("Scaffolding day $day of $aocYear")
        createIfMissing("src/main/kotlin/day$d2/Day$d2.kt") { renderTemplate("Day.kt.template", day) }
        createIfMissing("inputs/day${d2}_example.txt") { "" }
        createIfMissing("inputs/day$d2.txt") { "" }
        println("Puzzle: https://adventofcode.com/$aocYear/day/$day")
    }
}

// ./gradlew run -Pday=5   |   ./gradlew run -Pall   |   ./gradlew run -Pday=5 -Pexample   |   ./gradlew run -Pday=5 -Ppart=1
tasks.named<JavaExec>("run") {
    group = "aoc"
    standardInput = System.`in`
    val all = providers.gradleProperty("all").isPresent
    val example = providers.gradleProperty("example").isPresent
    val part = providers.gradleProperty("part").orNull
    val day = requestedDay
    argumentProviders.add(CommandLineArgumentProvider {
        buildList {
            when {
                all -> add("all")
                day != null -> add(day.toString())
            }
            if (example) add("--example")
            if (part != null) add("--part=$part")
        }
    })
}
