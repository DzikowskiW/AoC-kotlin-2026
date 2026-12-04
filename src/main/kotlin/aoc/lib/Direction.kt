package aoc.lib

/** The four orthogonal directions, in clockwise order starting from UP. y grows downwards. */
enum class Direction(val dx: Int, val dy: Int) {
    UP(0, -1), RIGHT(1, 0), DOWN(0, 1), LEFT(-1, 0);

    val delta get() = Point(dx, dy)
    val turnRight get() = entries[(ordinal + 1) % 4]
    val turnLeft get() = entries[(ordinal + 3) % 4]
    val opposite get() = entries[(ordinal + 2) % 4]
    val isVertical get() = dx == 0
    val isHorizontal get() = dy == 0

    companion object {
        val N = UP; val E = RIGHT; val S = DOWN; val W = LEFT

        /** Accepts ^>v<, UDLR, NESW (any case). */
        fun of(c: Char): Direction = when (c.uppercaseChar()) {
            '^', 'U', 'N' -> UP
            '>', 'R', 'E' -> RIGHT
            'V', 'D', 'S' -> DOWN
            '<', 'L', 'W' -> LEFT
            else -> error("Unknown direction '$c'")
        }

        fun of(s: String): Direction = of(s.trim().first())
    }
}

/** Eight directions, clockwise from UP. */
enum class Direction8(val dx: Int, val dy: Int) {
    UP(0, -1), UP_RIGHT(1, -1), RIGHT(1, 0), DOWN_RIGHT(1, 1),
    DOWN(0, 1), DOWN_LEFT(-1, 1), LEFT(-1, 0), UP_LEFT(-1, -1);

    val delta get() = Point(dx, dy)
    val turnRight45 get() = entries[(ordinal + 1) % 8]
    val turnLeft45 get() = entries[(ordinal + 7) % 8]
    val opposite get() = entries[(ordinal + 4) % 8]
    val isDiagonal get() = dx != 0 && dy != 0
}
