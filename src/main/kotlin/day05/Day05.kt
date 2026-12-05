package day05

import aoc.*

object Day05 : Day(5) {

    enum class ButtonType {
        DIGIT, MUL, TRANSFORM, BKSP, OCT, DIV
    }

    data class Button(val type: ButtonType, val left: Long? = null, val right: Long? = null) {
        companion object {

            fun parse(str: String): Button {
                Regex("""(\d+)->(\d+)""").matchEntire(str)?.let { m ->
                    return Button(ButtonType.TRANSFORM, m.groupValues[1].toLong(), m.groupValues[2].toLong())
                }
                return when {
                    str == "bksp" -> Button(ButtonType.BKSP)
                    str == "oct" -> Button(ButtonType.OCT)
                    str.startsWith("*") -> Button(ButtonType.MUL, right = str.drop(1).toLong())
                    str.startsWith("/") -> Button(ButtonType.DIV, right = str.drop(1).toLong())
                    str.all { it.isDigit() } -> Button(ButtonType.DIGIT, left = str.toLong())
                    else -> error("huh [$str]")
                }
            }
        }

        fun press(value: Long): Long {
            return when (type) {
                ButtonType.DIGIT     -> value*10L + left!!
                ButtonType.MUL       -> value * right!!
                ButtonType.DIV       -> value / right!!
                ButtonType.TRANSFORM -> value.toString().replace(left!!.toString(), right!!.toString()).toLong()
                ButtonType.BKSP      -> value/10L
                ButtonType.OCT       -> value.toString(8).toLong()
            }
        }
    }


    override fun part1(input: Input): Any? {
        val parts = Regex("""\[([^]]*)]""")
            .findAll(input.text)
            .map { Button.parse(it.groupValues[1]) }
            .toList()

        val maxDepth = 3
        fun calcPossibilities(num: Long, depth: Int): Set<Long> {
            if (depth == maxDepth) return setOf(num)
            return parts.flatMap { calcPossibilities(it.press(num), depth + 1) }.toSet()
        }

        return calcPossibilities(0L, 0).sum()
    }

    override fun part2(input: Input): Any? {
        val parts = Regex("""\[([^]]*)]""")
            .findAll(input.text)
            .map { Button.parse(it.groupValues[1]) }
            .toList()

        val maxValue = 9999L
        fun calcPossibilities(start: Long): Set<Long> {
            val nums = hashSetOf(start)
            val q = ArrayDeque(listOf(start))
            while (q.isNotEmpty()) {
                val num = q.removeFirst()
                for (button in parts) {
                    val next = button.press(num)
                    if (next <= maxValue && nums.add(next)) {
                        q.addLast(next)
                    }
                }
            }
            return nums
        }

        return calcPossibilities(0L).sum()
    }
}

fun main() = Day05.run(example = true, part = null)
