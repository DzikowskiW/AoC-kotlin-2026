package day08

import aoc.*
import aoc.lib.*
import kotlin.math.sqrt

object Day08 : Day(8) {

    override fun part1(input: Input): Any? {
        val lines = input.lines.map { l -> l.split(": ").get(1)}
        val seed = lines[0]
        val pstart = lines[1].toInt()
        val plen = lines[2].toInt()

        val target = pstart + plen
        val sb = StringBuilder(seed)
        var n = 1
        while (sb.length < target) {
            val from = n - 1
            val chunk = sb.substring(from, from + n).reversed()
            sb.append(chunk)
            n++
        }
        val passLong = sb.toString()
        return passLong.substring(pstart-1, (pstart + plen-1))
    }

    fun triRoot(x:Long) = ((1 + sqrt(1.0 + 8.0 * x)) / 2).toLong()
    fun triNum(x: Long)= x * (x + 1) / 2

    fun charAt(seed: String, index: Long): Char {
        val slen = seed.length.toLong()
        var i = index
        while (i >= slen) {
            val m = i - slen
            val chunk = triRoot(m)
            val offset = m - triNum(chunk - 1)
            i = 2*chunk - 2 - offset
        }
        return seed[i.toInt()]
    }

    override fun part2(input: Input): Any? {
        val lines = input.lines.map { l -> l.split(": ")[1] }
        val seed = lines[0]
        val pstart = lines[1].toLong() + 100000000000000L
        val plen = lines[2].toLong()

        return (pstart - 1 until pstart - 1 + plen)
            .map { charAt(seed, it) }
            .joinToString("")
    }


}

fun main() = Day08.run(example = false, part = 2)
