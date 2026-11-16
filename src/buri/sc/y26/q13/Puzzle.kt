package buri.sc.y26.q13

import buri.sc.common.BasePuzzle
import buri.sc.common.Part
import buri.sc.common.Pathfinder
import buri.sc.common.extractInts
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
        assertRun(7, 1)
        assertRun(1983, 0, true)
    }

    @Test
    fun runPart2() {
        assertRun(202, 1)
        assertRun(101532, 0, true)
    }

    /**
     * Executes a part of the puzzle using the specified input.
     */
    override fun run(part: Part, input: List<String>): Number {
        val points = mutableSetOf<Point2D<Int>>()
        val islands = mutableSetOf<Set<Point2D<Int>>>()
        for (token in input[0].split(":")) {
            val numbers = token.extractInts(true)
            points.add(Point2D(numbers[0], numbers[1]))
        }
        val pathfinder = Pathfinder<Point2D<Int>> { current ->
            current.getNeighbors(true).filter { it in points }
        }
        
        val visited = mutableSetOf<Point2D<Int>>()
        for (point in points) {
            if (point !in visited) {
                val cameFrom = pathfinder.exploreFrom(point)
                visited.addAll(cameFrom.keys)
                islands.add(cameFrom.keys)
            }
        }
        
        if (part.isOne()) {
            return islands.size
        } 
        // Part 2
        return points.sumOf { getCoast(points, it) }
    }
    
    fun getCoast(points: Set<Point2D<Int>>, point: Point2D<Int>): Int {
        return point.getNeighbors(false).filter { it !in points }.size
    }
}