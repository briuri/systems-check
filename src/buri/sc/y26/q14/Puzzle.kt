package buri.sc.y26.q14

import buri.sc.common.BasePuzzle
import buri.sc.common.Part
import buri.sc.common.Pathfinder
import buri.sc.common.extractInts
import buri.sc.common.position.Grid
import buri.sc.common.position.Point2D
import buri.sc.common.position.getNeighbors
import org.junit.Test

/**
 * Entry point for a daily puzzle
 *
 * @author Brian Uri!
 */
class Puzzle : BasePuzzle() {

    @Test
    fun runPart1() {
        assertRun(58, 1)
        assertRun(318, 0, true)
    }

    @Test
    fun runPart2() {
        assertRun(21, 1)
        assertRun(164, 0, true)
    }

    /**
     * Executes a part of the puzzle using the specified input.
     */
    override fun run(part: Part, input: List<String>): Number {
        val grid = Grid.fromIntInput(input)
        if (part.isOne()) {
            val binGrid = grid.flatten(0)
            var segments = 0
            for (y in binGrid.yRange.first..<binGrid.yRange.last) {
                for (x in binGrid.xRange.first..<binGrid.xRange.last) {
                    val nwPoint = Point2D(x, y)
                    segments += binGrid.getSegments(nwPoint)
                }
            }
            return segments
        }

        // Part 2
        val maxNumber = input.flatMap { it.extractInts(allowNegative = true) }.max()
        val thresholds = 0..maxNumber
        val contours = mutableSetOf<List<Point2D<Int>>>()
        for (threshold in thresholds) {
            val binGrid = grid.flatten(threshold)
            contours.addAll(binGrid.getContours(true))
            contours.addAll(binGrid.getContours(false))
        }
        return contours.size
    }

    // Gets the external or internal contours at this level of the map.
    fun Grid<Int>.getContours(isExternal: Boolean): Set<List<Point2D<Int>>> {
        val value = if (isExternal) {
            1
        } else {
            0
        }

        val points = this.filter { it == value }.toMutableList()
        val visited = mutableSetOf<Point2D<Int>>()
        val pathfinder = Pathfinder<Point2D<Int>> { current ->
            current.getNeighbors(isExternal).filter { it in points }
        }

        // Remove outside ocean (upper left corner is always ocean in our data).
        if (!isExternal) {
            val cameFrom = pathfinder.exploreFrom(Point2D(0, 0))
            points.removeAll(cameFrom.keys)
        }

        val contours = mutableSetOf<List<Point2D<Int>>>()
        for (point in points) {
            if (point !in visited) {
                val cameFrom = pathfinder.exploreFrom(point)
                contours.add(cameFrom.keys.sorted())
                visited.addAll(cameFrom.keys)
            }
        }
        return contours
    }

    // Converts the height map to 0/1 based on threshold.
    fun Grid<Int>.flatten(threshold: Int): Grid<Int> {
        val binGrid = Grid(width, height, 0)
        for (y in yRange) {
            for (x in xRange) {
                binGrid[x, y] = if (this[x, y] < threshold) {
                    0
                } else {
                    1
                }
            }
        }
        return binGrid
    }

    // Counts segments at a given point using marching squares.
    fun Grid<Int>.getSegments(nwPoint: Point2D<Int>): Int {
        val nwCorner = this[nwPoint] * 8
        val neCorner = this[Point2D(nwPoint.x + 1, nwPoint.y)] * 4
        val seCorner = this[Point2D(nwPoint.x + 1, nwPoint.y + 1)] * 2
        val swCorner = this[Point2D(nwPoint.x, nwPoint.y + 1)]
        val segments = when (nwCorner + neCorner + seCorner + swCorner) {
            5, 10 -> {
                2
            }
            0, 15 -> 0
            else -> 1
        }
        return segments
    }
}