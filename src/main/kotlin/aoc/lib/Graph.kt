package aoc.lib

import java.util.PriorityQueue

/**
 * Graph search helpers. They all take a `neighbors` function instead of a graph structure,
 * so they work on grids, implicit state spaces and adjacency maps alike.
 */

/** BFS distances from [start] to everything reachable. */
fun <T> bfs(start: T, neighbors: (T) -> Iterable<T>): Map<T, Int> = bfs(listOf(start), neighbors)

/** Multi-source BFS. */
fun <T> bfs(starts: Iterable<T>, neighbors: (T) -> Iterable<T>): Map<T, Int> {
    val dist = HashMap<T, Int>()
    val queue = ArrayDeque<T>()
    for (s in starts) if (dist.putIfAbsent(s, 0) == null) queue.add(s)
    while (queue.isNotEmpty()) {
        val cur = queue.removeFirst()
        val d = dist.getValue(cur)
        for (n in neighbors(cur)) if (n !in dist) { dist[n] = d + 1; queue.add(n) }
    }
    return dist
}

/** Shortest path (list of nodes from start to goal, inclusive) by BFS, or null if unreachable. */
fun <T> bfsPath(start: T, isGoal: (T) -> Boolean, neighbors: (T) -> Iterable<T>): List<T>? {
    val parent = HashMap<T, T?>()
    parent[start] = null
    val queue = ArrayDeque(listOf(start))
    while (queue.isNotEmpty()) {
        val cur = queue.removeFirst()
        if (isGoal(cur)) return buildPath(cur, parent)
        for (n in neighbors(cur)) if (n !in parent) { parent[n] = cur; queue.add(n) }
    }
    return null
}

/** Every node reachable from [start] (flood fill). */
fun <T> reachable(start: T, neighbors: (T) -> Iterable<T>): Set<T> {
    val seen = hashSetOf(start)
    val stack = ArrayDeque(listOf(start))
    while (stack.isNotEmpty()) for (n in neighbors(stack.removeLast())) if (seen.add(n)) stack.add(n)
    return seen
}

/** Splits nodes into connected components. */
fun <T> connectedComponents(nodes: Iterable<T>, neighbors: (T) -> Iterable<T>): List<Set<T>> {
    val seen = HashSet<T>()
    val result = mutableListOf<Set<T>>()
    for (n in nodes) if (n !in seen) reachable(n, neighbors).also { seen += it; result += it }
    return result
}

/** Result of [dijkstra]: distances plus enough parent info to rebuild paths. */
class SearchResult<T>(val start: Collection<T>, val dist: Map<T, Long>, private val parents: Map<T, List<T>>, val end: T?) {
    /** Distance to the goal that stopped the search (null if none was hit). */
    val endDistance: Long? get() = end?.let { dist[it] }
    fun distanceTo(node: T): Long? = dist[node]

    /** One shortest path to [node]. */
    fun path(node: T = end ?: error("no end node")): List<T> {
        val path = mutableListOf(node)
        var cur = node
        while (true) cur = parents[cur]?.firstOrNull()?.also { path += it } ?: break
        return path.reversed()
    }

    /** Every node lying on ANY shortest path to [node] (classic "count tiles on best paths" part 2). */
    fun nodesOnAllShortestPaths(node: T = end ?: error("no end node")): Set<T> = reachable(node) { parents[it].orEmpty() }
}

/**
 * Dijkstra with non-negative Long costs. [neighbors] returns (next, edgeCost) pairs.
 * Stops early when [isGoal] matches (pass `{ false }` to explore everything).
 * Tracks every equally-short parent so [SearchResult.nodesOnAllShortestPaths] works.
 */
fun <T> dijkstra(
    starts: Collection<T>,
    isGoal: (T) -> Boolean = { false },
    neighbors: (T) -> Iterable<Pair<T, Long>>,
): SearchResult<T> {
    val dist = HashMap<T, Long>()
    val parents = HashMap<T, MutableList<T>>()
    val queue = PriorityQueue<Pair<T, Long>>(compareBy { it.second })
    for (s in starts) { dist[s] = 0; queue.add(s to 0L) }
    while (queue.isNotEmpty()) {
        val (cur, d) = queue.poll()
        if (d > dist.getValue(cur)) continue
        if (isGoal(cur)) return SearchResult(starts, dist, parents, cur)
        for ((next, cost) in neighbors(cur)) {
            val nd = d + cost
            val old = dist[next]
            when {
                old == null || nd < old -> { dist[next] = nd; parents[next] = mutableListOf(cur); queue.add(next to nd) }
                nd == old -> parents.getValue(next).add(cur)
            }
        }
    }
    return SearchResult(starts, dist, parents, null)
}

fun <T> dijkstra(start: T, isGoal: (T) -> Boolean = { false }, neighbors: (T) -> Iterable<Pair<T, Long>>) =
    dijkstra(listOf(start), isGoal, neighbors)

/** Int-cost convenience variant (separate name: Kotlin can't pick an overload by lambda return type here). */
fun <T> dijkstraInt(start: T, isGoal: (T) -> Boolean = { false }, neighbors: (T) -> Iterable<Pair<T, Int>>) =
    dijkstra(listOf(start), isGoal) { n -> neighbors(n).map { (a, c) -> a to c.toLong() } }

/** A* search. [heuristic] must never overestimate. Returns (cost, path) or null. */
fun <T> aStar(
    start: T,
    isGoal: (T) -> Boolean,
    heuristic: (T) -> Long,
    neighbors: (T) -> Iterable<Pair<T, Long>>,
): Pair<Long, List<T>>? {
    val g = hashMapOf(start to 0L)
    val parent = HashMap<T, T?>().apply { put(start, null) }
    val open = PriorityQueue<Pair<T, Long>>(compareBy { it.second })
    open.add(start to heuristic(start))
    while (open.isNotEmpty()) {
        val (cur, f) = open.poll()
        val gc = g.getValue(cur)
        if (f > gc + heuristic(cur)) continue
        if (isGoal(cur)) return gc to buildPath(cur, parent)
        for ((next, cost) in neighbors(cur)) {
            val ng = gc + cost
            if (ng < (g[next] ?: Long.MAX_VALUE)) {
                g[next] = ng; parent[next] = cur; open.add(next to ng + heuristic(next))
            }
        }
    }
    return null
}

/** Topological order of a DAG given as node -> successors. Throws on cycles. */
fun <T> topologicalSort(edges: Map<T, Iterable<T>>): List<T> {
    val nodes = LinkedHashSet<T>().apply { edges.forEach { (k, v) -> add(k); addAll(v) } }
    val inDegree = nodes.associateWithTo(HashMap()) { 0 }
    edges.values.forEach { succ -> succ.forEach { inDegree[it] = inDegree.getValue(it) + 1 } }
    val queue = ArrayDeque(nodes.filter { inDegree[it] == 0 })
    val out = mutableListOf<T>()
    while (queue.isNotEmpty()) {
        val n = queue.removeFirst().also(out::add)
        edges[n]?.forEach { s -> inDegree[s] = inDegree.getValue(s) - 1; if (inDegree[s] == 0) queue.add(s) }
    }
    check(out.size == nodes.size) { "graph has a cycle" }
    return out
}

/** Number of distinct paths from [start] to [goal] in a DAG (memoized DFS). */
fun <T> countPaths(start: T, goal: T, neighbors: (T) -> Iterable<T>): Long {
    val memo = HashMap<T, Long>()
    fun go(n: T): Long = if (n == goal) 1 else memo[n] ?: neighbors(n).sumOf { go(it) }.also { memo[n] = it }
    return go(start)
}

/** Grid-walking neighbor function: in-bounds orthogonal moves onto cells that pass [canEnter]. */
fun <T> Grid<T>.walkable(canEnter: (from: Point, to: Point) -> Boolean): (Point) -> List<Point> =
    { p -> neighbors4(p).filter { canEnter(p, it) } }

private fun <T> buildPath(end: T, parent: Map<T, T?>): List<T> =
    generateSequence(end) { parent[it] }.toList().reversed()
