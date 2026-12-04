# Advent of Code 2026 in Kotlin

## Daily workflow

```bash
./gradlew newDay -Pday=1       
```

`newDay` creates these and never overwrites anything that already exists:

| File | What it is |
| --- | --- |
| `src/main/kotlin/day01/Day01.kt` | `object Day01 : Day(1)` with `part1` / `part2` stubs, plus a `main` you can run from IntelliJ's gutter: `run(example = true, part = null)`, flip the flags to pick the input and part |
| `inputs/day01_example.txt` | empty, paste the example here (`day01_example2.txt` for a second one, read with `Input.example(1, 2)`) |
| `inputs/day01.txt` | empty, paste your puzzle input here |

Edit `templates/Day.kt.template` to change what new days look like. Real inputs are git-ignored because AoC asks people not to publish them; example inputs are committed.

## Helper library (`aoc.lib`)

| File | Highlights |
| --- | --- |
| `Parsing.kt` | `ints()`/`longs()` (negatives), `uints()` ("1-3" -> [1,3]), `digits()`, `words()`, `blocks()`, `match(regex)` destructuring, `splitPair`, `columns()`, `toBinary` |
| `Point.kt` | `Point` (y grows down) with `+ Direction`, `neighbors4/8`, `manhattan`, rotations; `LongPoint`, `Point3` (`neighbors6/26`, `distSq`); `bounds()`, `render()` for letter puzzles |
| `Direction.kt` | `Direction` (turnLeft/turnRight/opposite, parses `^>v<`, `UDLR`, `NESW`), `Direction8` |
| `Grid.kt` | `Grid<T>`: get/set by point, `getOrNull`, `find`/`findAll`, in-bounds neighbors, `ray`, rows/columns, rotate/flip/transpose, `render`; `toCharGrid`, `toDigitGrid` |
| `Graph.kt` | `bfs` (single/multi source), `bfsPath`, `reachable`, `connectedComponents`, `dijkstra` / `dijkstraInt` (with all-shortest-path nodes), `aStar`, `topologicalSort`, `countPaths`, `grid.walkable {}` |
| `MathUtils.kt` | `gcd`/`lcm` (lists too), `pmod`, `powMod`, `modInverse`, `crt`, `shoelaceArea`, `latticePointsInside` (Pick's), `isqrt`, `binarySearchFirst`, `solveLinear2` |
| `Collections.kt` | `product`, `transpose`, `pairs`, `combinations`, `permutations`, `cartesianProduct`, `powerSet`, `splitWhen`, `counts`, `rotate` |
| `Memo.kt` | `memoize { key -> ... this(other) ... }` for recursive memoization, `.memoized()` for plain functions |
| `Ranges.kt` | `size`, `overlaps`, `intersect`, range minus range, `merge()`, `"3-7".toLongRange()`, `towards` |
| `Cycles.kt` | `stateAfter(initial, 1_000_000_000) { next }` for "simulate a billion steps", `findCycle` |
| `Debug.kt` | `.debug("label")` prints and returns the value |

An interactive version of this list with examples and puzzle patterns is in `docs/helpers.html`.
