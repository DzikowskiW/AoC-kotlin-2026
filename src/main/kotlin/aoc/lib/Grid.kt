package aoc.lib

/**
 * A rectangular grid addressed by [Point] (x = column, y = row). Mutable via [set].
 * Build one from input with `input.grid` or `lines.toCharGrid()`.
 */
class Grid<T>(val width: Int, val height: Int, private val cells: MutableList<T>) {
    init { require(cells.size == width * height) { "cells size ${cells.size} != $width x $height" } }

    constructor(width: Int, height: Int, init: (Point) -> T) :
        this(width, height, MutableList(width * height) { init(Point(it % width, it / width)) })

    val size get() = width * height
    val points: List<Point> get() = List(size) { Point(it % width, it / width) }
    val rowIndices get() = 0 until height
    val colIndices get() = 0 until width
    val topLeft get() = Point(0, 0)
    val bottomRight get() = Point(width - 1, height - 1)

    operator fun contains(p: Point) = p.x in 0 until width && p.y in 0 until height
    operator fun get(p: Point): T = if (p in this) cells[p.y * width + p.x] else throw IndexOutOfBoundsException("$p outside ${width}x$height")
    operator fun get(x: Int, y: Int): T = get(Point(x, y))
    fun getOrNull(p: Point): T? = if (p in this) cells[p.y * width + p.x] else null
    fun getOrElse(p: Point, default: T): T = getOrNull(p) ?: default
    operator fun set(p: Point, value: T) { if (p in this) cells[p.y * width + p.x] = value else throw IndexOutOfBoundsException("$p outside ${width}x$height") }
    operator fun set(x: Int, y: Int, value: T) = set(Point(x, y), value)

    fun row(y: Int): List<T> = List(width) { this[it, y] }
    fun column(x: Int): List<T> = List(height) { this[x, it] }
    fun rows(): List<List<T>> = rowIndices.map(::row)
    fun columns(): List<List<T>> = colIndices.map(::column)

    /** In-bounds orthogonal neighbors. */
    fun neighbors4(p: Point): List<Point> = p.neighbors4().filter { it in this }
    /** In-bounds neighbors including diagonals. */
    fun neighbors8(p: Point): List<Point> = p.neighbors8().filter { it in this }

    /** Points from [start] (exclusive) stepping by [delta] until leaving the grid. */
    fun ray(start: Point, delta: Point): Sequence<Point> =
        generateSequence(start + delta) { it + delta }.takeWhile { it in this }
    fun ray(start: Point, d: Direction) = ray(start, d.delta)

    fun find(value: T): Point = findOrNull(value) ?: error("$value not in grid")
    fun findOrNull(value: T): Point? = points.firstOrNull { this[it] == value }
    fun findAll(value: T): List<Point> = points.filter { this[it] == value }
    fun findAll(predicate: (T) -> Boolean): List<Point> = points.filter { predicate(this[it]) }
    fun count(predicate: (T) -> Boolean): Int = cells.count(predicate)

    fun entries(): List<Pair<Point, T>> = points.map { it to this[it] }
    fun values(): List<T> = cells.toList()

    fun <R> map(transform: (T) -> R): Grid<R> = Grid(width, height, cells.mapTo(ArrayList(size), transform))
    fun <R> mapIndexed(transform: (Point, T) -> R): Grid<R> = Grid(width, height) { transform(it, this[it]) }
    fun copy(): Grid<T> = Grid(width, height, cells.toMutableList())

    /** Clockwise rotation (new width = old height). */
    fun rotateRight(): Grid<T> = Grid(height, width) { (x, y) -> this[y, height - 1 - x] }
    fun rotateLeft(): Grid<T> = Grid(height, width) { (x, y) -> this[width - 1 - y, x] }
    fun transpose(): Grid<T> = Grid(height, width) { (x, y) -> this[y, x] }
    fun flipHorizontal(): Grid<T> = Grid(width, height) { (x, y) -> this[width - 1 - x, y] }
    fun flipVertical(): Grid<T> = Grid(width, height) { (x, y) -> this[x, height - 1 - y] }

    override fun equals(other: Any?) = other is Grid<*> && other.width == width && other.height == height && other.cells == cells
    override fun hashCode() = 31 * (31 * width + height) + cells.hashCode()

    fun render(cell: (T) -> String = { it.toString() }): String =
        rowIndices.joinToString("\n") { y -> row(y).joinToString("") { cell(it) } }

    override fun toString() = render()

    companion object {
        fun <T> of(rows: List<List<T>>): Grid<T> {
            val w = rows.firstOrNull()?.size ?: 0
            require(rows.all { it.size == w }) { "rows have different lengths" }
            return Grid(w, rows.size, rows.flatten().toMutableList())
        }

        fun <T> filled(width: Int, height: Int, value: T) = Grid(width, height, MutableList(width * height) { value })
    }
}

/** Lines into a char grid. Short lines are padded with [pad]. */
fun List<String>.toCharGrid(pad: Char = ' '): Grid<Char> {
    val w = maxOfOrNull { it.length } ?: 0
    return Grid(w, size) { (x, y) -> this[y].getOrElse(x) { pad } }
}

fun String.toCharGrid(): Grid<Char> = lines().toCharGrid()

/** Lines of digits into an int grid: "123\n456". */
fun List<String>.toDigitGrid(): Grid<Int> = toCharGrid().map { it.digitToInt() }
