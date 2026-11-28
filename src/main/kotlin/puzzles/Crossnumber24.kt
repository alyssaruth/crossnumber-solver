package puzzles

import solver.ClueId
import solver.Crossnumber
import solver.Grid
import solver.PendingSolution
import solver.Point
import solver.Word
import solver.clue.emptyClue
import solver.initialiseDigitMap
import solver.rangeTo

/**
 * https://chalkdustmagazine.com/regulars/crossnumber/prize-crossnumber-issue-24/
 */
fun main() {
    solveCrossnumber24()
}

fun solveCrossnumber24(): Crossnumber {
    throw RuntimeException("Not implemented yet")
}

private data class ClueMeta(val clue: String?, val squares: List<Point>)

private val clueMetadata = mapOf(
    "1A" to ClueMeta(null, Point(0, 0)..Point(3, 0)),
    "6A" to ClueMeta("149445", Point(5, 0)..Point(8, 0)),
    "9A" to ClueMeta("4422", Point(0, 1)..Point(1, 1)),
    "10A" to ClueMeta("9654457", Point(2, 1)..Point(7, 1)),
    "12A" to ClueMeta("4502135", Point(0, 2)..Point(2, 2)),
    "14A" to ClueMeta("9223249", Point(3, 2)..Point(6, 2)),
    "17A" to ClueMeta(null, Point(7, 2)..Point(8, 2)),
    "18A" to ClueMeta("636724", Point(0, 3)..Point(3, 3)),
    "20A" to ClueMeta("1321", Point(4, 3)..Point(5, 3)),
    "22A" to ClueMeta("83812", Point(6, 3)..Point(8, 3)),
    "23A" to ClueMeta("1792156", Point(0, 4)..Point(1, 4)),
    "24A" to ClueMeta("164847", Point(2, 4)..Point(6, 4)),
    "26A" to ClueMeta("548", Point(7, 4)..Point(8, 4)),
    "27A" to ClueMeta("13139", Point(0, 5)..Point(2, 5)),
    "28A" to ClueMeta(null, Point(3, 5)..Point(4, 5)),
    "29A" to ClueMeta("831412", Point(5, 5)..Point(8, 5)),
    "31A" to ClueMeta("2272132", Point(0, 6)..Point(1, 6)),
    "32A" to ClueMeta("9436269", Point(2, 6)..Point(5, 6)),
    "34A" to ClueMeta("723345", Point(6, 6)..Point(8, 6)),
    "35A" to ClueMeta("23324126", Point(1, 7)..Point(6, 7)),
    "38A" to ClueMeta("2432", Point(7, 7)..Point(8, 7)),
    "39A" to ClueMeta("144444", Point(0, 8)..Point(3, 8)),
    "40A" to ClueMeta("214122", Point(5, 8)..Point(8, 8)),

    "1D" to ClueMeta("11438281623", Point(0, 0)..Point(0, 3)),
    "27D" to ClueMeta("44444", Point(0, 5)..Point(0, 8)),
    "2D" to ClueMeta("3325", Point(1, 0)..Point(1, 1)),
    "13D" to ClueMeta("1348499", Point(1, 2)..Point(1, 7)),
    "3D" to ClueMeta("23415", Point(2, 0)..Point(2, 2)),
    "19D" to ClueMeta("434142", Point(2, 3)..Point(2, 6)),
    "36D" to ClueMeta("9322", Point(2, 7)..Point(2, 8)),
    "4D" to ClueMeta("234411", Point(3, 0)..Point(3, 3)),
    "25D" to ClueMeta("1437", Point(3, 4)..Point(3, 5)),
    "33D" to ClueMeta("33333", Point(3, 6)..Point(3, 8)),
    "5D" to ClueMeta("15313", Point(4, 0)..Point(4, 1)),
    "15D" to ClueMeta("164847", Point(4, 2)..Point(4, 6)),
    "37D" to ClueMeta("35214", Point(4, 7)..Point(4, 8)),
    "6D" to ClueMeta("703296", Point(5, 0)..Point(5, 2)),
    "21D" to ClueMeta(null, Point(5, 3)..Point(5, 4)),
    "29D" to ClueMeta("144443", Point(5, 5)..Point(5, 8)),
    "7D" to ClueMeta(null, Point(6, 0)..Point(6, 1)),
    "16D" to ClueMeta("142423", Point(6, 2)..Point(6, 5)),
    "34D" to ClueMeta("633388", Point(6, 6)..Point(6, 8)),
    "11D" to ClueMeta("13344447", Point(7, 1)..Point(7, 6)),
    "38D" to ClueMeta("6311", Point(7, 7)..Point(7, 8)),
    "8D" to ClueMeta("1149812", Point(8, 0)..Point(8, 3)),
    "30D" to ClueMeta(null, Point(8, 5)..Point(8, 8))
).mapKeys { ClueId.fromString(it.key) }

val CROSSNUMBER_24 = makeCrossnumber24()

private fun makeCrossnumber24(): Crossnumber {
    val points = (0..8).flatMap { x ->
        (0..8).map { y ->
            Point(x, y) to "."
        }
    }

    val grid = Grid(points.toMap())
    val words = clueMetadata.mapValues { (clueId, clueMetadata) -> Word(clueId, clueMetadata.squares) }.values
    val digitMap = initialiseDigitMap(words)
    val pendingSolutions = clueMetadata.mapValues { (_, clueMetadata) ->
        PendingSolution(
            clueMetadata.squares,
            emptyClue(),
            digitMap
        )
    }

    return Crossnumber(
        grid,
        digitMap,
        pendingSolutions,
        emptyList(),
        emptyList(),
        allowFallbackTactics = false,
    )
}