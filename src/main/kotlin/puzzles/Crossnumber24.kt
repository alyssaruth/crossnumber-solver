package puzzles

import logging.completionString
import logging.dumpFailureInfo
import maths.Operation
import solver.ClueId
import solver.Crossnumber
import solver.Grid
import solver.PendingSolution
import solver.Point
import solver.Word
import solver.clue.emptyClue
import solver.clue.isEqualTo
import solver.clue.simpleClue
import solver.initialiseDigitMap
import solver.rangeTo
import kotlin.collections.component1
import kotlin.collections.component2

/**
 * https://chalkdustmagazine.com/regulars/crossnumber/prize-crossnumber-issue-24/
 */
fun main() {
    solveCrossnumber24()
}

private val potentialOperations = listOf('1', '2', '3', '4')

fun solveCrossnumber24(): Long? {
    val (opAssignments, crossnumber) = CROSSNUMBER_24.iterateCrossnumber24()
    val finalColumn = crossnumber.digitsFromColumn(8)!!.joinToString("")

    val possibilities = finalColumn
        .forEachPotentialOperation()
        .filter { opAssignments.getValue(it.digitReplaced) == it.op }
        .map { it.result }
        .distinct()

    if (possibilities.size > 1) {
        println("Multiple answers: $possibilities")
        return null
    } else {
        println(possibilities.first())
        return possibilities.first()
    }
}

private tailrec fun Crossnumber.iterateCrossnumber24(
    candidates: Map<ClueId, List<ClueCandidate24>> = initialCandidates(),
    opAssignments: Map<Char, List<Operation>> = initialOpAssignments(),
): Pair<Map<Char, Operation>, Crossnumber> {
    val crossnumber = this.solve(log = false)
    println(crossnumber.completionString())

    val filteredAssignments = restrictAssignments(candidates, opAssignments)
    val filteredCandidates = filterCandidates(crossnumber, candidates, filteredAssignments)

    val solvedKeys = filteredCandidates.filter { (_, candidates) -> candidates.size == 1 }.keys

    return if (crossnumber.isSolved()) {
        filteredAssignments.mapValues { it.value.first() } to crossnumber
    } else if (solvedKeys.isEmpty()) {
        println("*****************************")
        println("Failed, left with:")
        println(filteredCandidates.forEach(::println))
        println(filteredAssignments)
        crossnumber.dumpFailureInfo()
        filteredAssignments.mapValues { it.value.first() } to crossnumber
    } else {
        val newCrossnumber =
            filteredCandidates.entries.fold(crossnumber) { currentCrossnumber, (clueId, clueCandidates) ->
                val options = clueCandidates.map { it.result!! }
                currentCrossnumber.addClue(clueId, simpleClue { options.contains(it) } )
            }

        val newClues = filteredCandidates - solvedKeys
        println("--------------------------------------------")
        println("Substituted ${solvedKeys.size} clues, ${newClues.size} remaining")
        newCrossnumber.iterateCrossnumber24( newClues, filteredAssignments)
    }
}

private fun initialCandidates() = clueMetadata
    .filter { it.value.clue != null }
    .mapValues { (_, meta) -> initialOptions(meta.clue!!, meta.squares.size) }

private fun initialOpAssignments() = potentialOperations.associateWith { Operation.entries }

private fun filterCandidates(crossnumber: Crossnumber, clueCandidates: Map<ClueId, List<ClueCandidate24>>, possibleAssignments: Map<Char, List<Operation>>): Map<ClueId, List<ClueCandidate24>> =
    clueCandidates.mapValues { (clueId, candidates) ->
        val gridOptions = crossnumber.partialSolutions().getValue(clueId).possibilities
        val filtered = candidates.filter { possibleAssignments.getValue(it.digitReplaced).contains(it.op) &&
                gridOptions.contains(it.result)
        }

        if (filtered.size < candidates.size) {
            println("$clueId: Filtered from ${candidates.size} -> ${filtered.size}")
        }
        filtered
    }

private fun initialOptions(clue: String, length: Int): List<ClueCandidate24> {
    val raw = clue.forEachPotentialOperation()

    return raw.filter { it.result != null && it.result > 0 && it.result.toString().length == length }
}

private fun String.forEachPotentialOperation() =
    flatMapIndexed { ix, c ->
        if (potentialOperations.contains(c) && ix > 0 && ix < length - 1) {
            Operation.entries.map { op ->
                ClueCandidate24(c, op, substring(0, ix).toLong() to substring(ix + 1, length).toLong())
            }
        } else {
            emptyList()
        }
    }

private fun restrictAssignments(clueCandidates: Map<ClueId, List<ClueCandidate24>>, possibleAssignments: Map<Char, List<Operation>>): Map<Char, List<Operation>> {
    val fixedDigitClues = clueCandidates.filter { (_, candidates) -> candidates.map { it.digitReplaced }.distinct().size == 1 }

    val filtered = fixedDigitClues.values.fold(possibleAssignments) { filteredAssignments, clueCandidates ->
        val digit = clueCandidates.first().digitReplaced
        val possibleOperations = clueCandidates.map { it.op }.distinct()
        val current = filteredAssignments.getValue(digit)

        filteredAssignments + (digit to current.filter(possibleOperations::contains))
    }

    val solvedOperations = filtered.values.filter { it.size == 1 }.flatten()
    return filtered.mapValues { if (it.value.size == 1) it.value else it.value.filterNot(solvedOperations::contains) }
}

private data class ClueCandidate24(val digitReplaced: Char, val op: Operation, val parts: Pair<Long, Long>) {
    val result = op.fn(parts.first, parts.second)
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