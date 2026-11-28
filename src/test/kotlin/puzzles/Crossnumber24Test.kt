package puzzles

import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import solver.Orientation
import kotlin.test.Test

class Crossnumber24Test {
    @Test
    fun `Grid points should be identical to all squares used in some solution`() {
        val points = CROSSNUMBER_24.originalGrid.pointMap.keys

        val pointsInSolutions = CROSSNUMBER_24.solutions.values.flatMap { it.squares }.distinct()
        points.shouldContainExactlyInAnyOrder(pointsInSolutions)
    }

    @Test
    fun `Across and down clue squares should be distinct`() {
        Orientation.entries.forEach { orientation ->
            val clues = CROSSNUMBER_24.solutions.filter { it.key.orientation == orientation }.values
            val squares = clues.flatMap { it.squares }

            squares.distinct() shouldBe squares
        }
    }
}