package puzzles

import logging.completionString
import logging.dumpFailureInfo
import maths.isMultipleOf
import maths.wholeDiv
import solver.ClueConstructor
import solver.ClueId
import solver.Crossnumber
import solver.Grid
import solver.Orientation
import solver.Point
import solver.clue.plus
import solver.clue.singleReference
import solver.factoryCrossnumber

/**
 * https://chalkdustmagazine.com/regulars/crossnumber/prize-crossnumber-issue-24/
 */
fun solveCrossnumber24(): Crossnumber {
    throw RuntimeException("Not implemented yet")
}

private data class ClueMeta(val start: Point, val length: Int)

private val clueMetadata = mapOf(
    "1A" to ClueMeta(Point(0, 0), 4),
    "6A" to ClueMeta(Point(5, 0), 4),
    "9A" to ClueMeta(Point(0, 1), 2),
    "10A" to ClueMeta(Point(2, 1), 5),
    "12A" to ClueMeta(Point(0, 2), 3),
    "14A" to ClueMeta(Point(3, 2), 4),
    "17A" to ClueMeta(Point(7, 2), 2),
    "18A" to ClueMeta(Point(0, 3), 4),
    "20A" to ClueMeta(Point(4, 3), 2),
    "22A" to ClueMeta(Point(6, 3), 3),
    "23A" to ClueMeta(Point(0, 4), 2),
    "24A" to ClueMeta(Point(2, 4), 5),
    "26A" to ClueMeta(Point(7, 4), 2),
    "27A" to ClueMeta(Point(0, 5), 3),
    "28A" to ClueMeta(Point(3, 5), 2),
    "29A" to ClueMeta(Point(5, 5), 4),
    "31A" to ClueMeta(Point(0, 6), 2),
    "32A" to ClueMeta(Point(2, 6), 4),
    "34A" to ClueMeta(Point(6, 6), 3),
    "35A" to ClueMeta(Point(1, 7), 6),
    "38A" to ClueMeta(Point(7, 7), 2),
    "39A" to ClueMeta(Point(0, 8), 4),
    "40A" to ClueMeta(Point(5, 8), 4),

    "1D" to ClueMeta(Point(0, 0), 4),
    "27D" to ClueMeta(Point(0, 5), 4),
    "2D" to ClueMeta(Point(1, 0), 2),
    "13D" to ClueMeta(Point(1, 2), 6),
    "3D" to ClueMeta(Point(2, 0), 3),
    "19D" to ClueMeta(Point(2, 3), 4),
    "36D" to ClueMeta(Point(2, 3), 4),
)

private val mangledClues = mapOf(
    "6A" to "149445",
    "9A" to "4422",
    "10A" to "9654457",
    "12A" to "4502135",
    "14A" to "9223249",
    "18A" to "636724",
    "20A" to "1321",
    "22A" to "83812",
    "23A" to "1792156",
    "24A" to "164847",
    "26A" to "548",
    "27A" to "13139",
    "29A" to "831412",
    "31A" to "2272132",
    "32A" to "9436269",
    "34A" to "723345",
    "35A" to "23324126",
    "38A" to "2432",
    "39A" to "144444",
    "40A" to "214122",

    "1D" to "11438281623",
    "2D" to "3325",
    "3D" to "23415",
    "4D" to "234411",
    "5D" to "15313",
    "6D" to "703296",
    "8D" to "1149812",
    "11D" to "13344447,",
    "13D" to "1348499",
    "15D" to "164847",
    "16D" to "142423",
    "19D" to "434142",
    "25D" to "1437",
    "27D" to "44444",
    "29D" to "144443",
    "33D" to "33333",
    "34D" to "633388",
    "36D" to "9322",
    "37D" to "35214",
    "38D" to "6311",
).mapKeys { ClueId.fromString(it.key) }


val CROSSNUMBER_24 = makeCrossnumber24()

private fun makeCrossnumber24() {
    val points = (0..9).flatMap { x ->
        (0..9).map { y ->
            Point(x, y) to "."
        }
    }

    val grid = Grid(points.toMap())
}