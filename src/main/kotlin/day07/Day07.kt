package day07

import aoc.*
import aoc.lib.*

enum class NodeType {
    AT, FROM, BETWEEN
}

object Day07 : Day(7) {


    data class Node(val sequence:String) {
        val name: String
        val type: NodeType
        var coords: Pair<Long, Long>?
        val offset: Pair<Long, Long>?
        val dependsOn:List<String>

        init {
            val at= Regex("""(\w+) is at ([+-]?\d+),\s*([+-]?\d+)""").matchEntire(sequence)
            val from = Regex("""(\w+) is ([+-]?\d+),\s*([+-]?\d+) from (\w+)""").matchEntire(sequence)
            val between = Regex("""(\w+) is between (\w+) and (\w+)""").matchEntire(sequence)

            when {
                at != null -> {
                    val (n, x, y) = at.destructured
                    type = NodeType.AT
                    name = n
                    coords = Pair (x.toLong(), y.toLong())
                    offset = null
                    dependsOn = emptyList()
                }
                from != null -> {
                    val (n, dx, dy, ref) = from.destructured
                    name = n
                    type = NodeType.FROM
                    coords = null
                    offset = Pair(dx.toLong(), dy.toLong())
                    dependsOn = listOf(ref)
                }
                between != null -> {
                    val (n, a, b) = between.destructured
                    name = n
                    type = NodeType.BETWEEN
                    coords = null
                    offset = null
                    dependsOn = listOf(a, b)
                }
                else -> error("invalid sequence")
            }
        }

        fun resolve(nodes: Map<String, Node>):Pair<Long, Long> {
            if (coords == null) {
                when (type) {
                    NodeType.AT -> {}
                    NodeType.FROM -> {
                        val c = nodes[dependsOn[0]]!!.resolve(nodes)
                        coords = Pair(c.first + offset!!.first, c.second + offset.second)
                    }
                    NodeType.BETWEEN -> {
                        val n1 = nodes[dependsOn[0]]!!.resolve(nodes)
                        val n2 = nodes[dependsOn[1]]!!.resolve(nodes)
                        coords = Pair( (n1.first + n2.first) / 2L, (n1.second + n2.second) / 2L)
                    }
                }
            }
            return coords!!
        }

        override fun toString() =
            "Node(name=$name, coords=$coords, offset=$offset, dependsOn=$dependsOn)"
    }

    override fun part1(input: Input): Any? {
        val nodes: MutableMap<String, Node> = mutableMapOf()
        input.lines.forEach { line ->
            val n = Node(line)
            nodes[n.name] = n
            n
        }
        return  nodes["WVQVFB"]?.resolve(nodes)
    }

    override fun part2(input: Input): Any? {
        val nodes: MutableMap<String, Node> = mutableMapOf()
        input.lines.forEach { line ->
            val n = Node(line)
            if (nodes[n.name] != null) {
                println("Duplicate node ${n.name}")
            }
            nodes[n.name] = n
            n
        }
        return  nodes["HNJ"]?.resolve(nodes)
    }
}

fun main() = Day07.run(example = false, part = 1)
