package aoc.lib

/** Prints the value (with an optional label) and returns it, so you can drop it into any chain. */
fun <T> T.debug(label: String = ""): T = also { println(if (label.isEmpty()) "$it" else "$label: $it") }

