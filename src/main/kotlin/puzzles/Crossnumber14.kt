package puzzles

import maths.areAnagrams
import maths.isCube
import maths.isEven
import maths.isMultipleOf
import maths.isOdd
import maths.isPalindrome
import maths.isPowerOf
import maths.isPrime
import maths.isSquare
import maths.longDigits
import solver.ClueConstructor
import solver.ClueId
import solver.Crossnumber
import solver.IMetaSolveState
import solver.Orientation
import solver.clue.isAnagramOf
import solver.clue.isEqualTo
import solver.clue.isLessThan
import solver.clue.isNTimes
import solver.clue.makeCalculationWithReference
import solver.clue.makeSingleReference
import solver.clue.plus
import solver.clue.simpleClue
import solver.clue.singleReference
import solver.clueMap
import solver.factoryCrossnumber
import solver.solveMetaCrossnumber

/**
 * https://chalkdustmagazine.com/regulars/crossnumber/prize-crossnumber-issue-12/
 */
fun main() {
    solveCrossnumber14()
}

private val grid = """
    ..###...###..
    #.#.#.#.#.#.#
    ###...###...#
    ##...###...##
    .#.#.#.#.#.#.
    ...###...###.
    ..###...###..
    #.#.#.#.#.#.#
    ###...###...#
    ##...###...##
    .#.#.#.#.#.#.
    ...###...###.
    ..###...###..
""".trimIndent()

private val isSquareClue = simpleClue(::isSquare)

private val acrossClues: List<ClueConstructor> = listOf(
    isEqualTo(217),
    isEqualTo(394),
    isEqualTo(555),
    isEqualTo(777),
    isEqualTo(790),
    isEqualTo(935),
    makeCalculationWithReference("2D") { value, other -> isMultipleOf(value)(other) },
    simpleClue(isMultipleOf(51)),
    simpleClue(isPowerOf(2)),
    isSquareClue,
    isSquareClue,
    makeCalculationWithReference("25D") { x, y -> x != y && areAnagrams(x, y) },
    makeSingleReference("18D") { it },
    makeSingleReference("34D") { it },
    makeSingleReference("1A") { it - 5 },
    makeSingleReference("1A") { it - 4 },
    makeSingleReference("1A") { it - 3 },
    makeSingleReference("1A") { it - 2 },
    makeSingleReference("1A") { it - 1 },
    makeSingleReference("6D") { it / 3 },
    makeSingleReference("4D") { it * 2 }
)

private val clueMap = clueMap(
    "1A" to simpleClue { it >= 15 },
    "2D" to simpleClue(::isSquare),
    *"3D".isAnagramOf("16D"),
    *"4D".isLessThan("38D"),
    "5D" to simpleClue(isEven),
    "6D" to simpleClue(isMultipleOf(3)),
    *"6D".isNTimes(2, "12D"),
    *"7D".isEqualTo("5D"),
    "9D" to simpleClue(::isSquare),
    "11D" to simpleClue(::isSquare),
    *"12D".isNTimes(2, "18D"),
    *"13D".isEqualTo("5D"),
    *"14D".isLessThan("18D"),
    "15D" to simpleClue(isMultipleOf(23)) + simpleClue { it.longDigits().all(isOdd) },
    *"16D".singleReference("17A") { it - 1 },
    *"18D".isNTimes(2, "14D"),
    "20D" to simpleClue(::isPalindrome) + simpleClue(::isPrime),
    "22D" to simpleClue(isMultipleOf(23)) + simpleClue { it.longDigits().all(isOdd) },
    "23D" to simpleClue(isMultipleOf(23)) + simpleClue { it.longDigits().all(isOdd) },
    *"24D".isNTimes(3, "30D"),
    "25D" to simpleClue(isMultipleOf(23)) + simpleClue { it.longDigits().all(isOdd) },
    *"27D".singleReference("21A") { it * it },
    "29D" to simpleClue(isMultipleOf(25)) + simpleClue { it.longDigits().all(isOdd) },
    *"30D".isNTimes(3, "32D"),
    *"31D".singleReference("3A") { it + 1 },
    *"32D".isLessThan("30D"),
    "33D" to simpleClue(isMultipleOf(23)) + simpleClue { it.longDigits().all(isOdd) },
    "34D" to simpleClue(::isCube),
    *"36D".singleReference("2D") { it - 10 },
    "38D" to simpleClue(isMultipleOf(5))
)

val CROSSNUMBER_14 = factoryCrossnumber(grid, clueMap, skipSymmetryCheck = true)

private data class Crossnumber14State(val unplacedAcrossClues: List<ClueConstructor>, val matchedSolutions: List<ClueId>): IMetaSolveState<Crossnumber14State> {
    override fun refine(crossnumber: Crossnumber): Pair<Crossnumber14State, List<Pair<ClueId, ClueConstructor>>> {
        val cluesWithOneSolution = placeCluesWithOnlyOneSolution(crossnumber)
        val updatedState = update(cluesWithOneSolution)
        val solutionsWithOneClue = updatedState.placeSolutionsWithOnlyOneClue(crossnumber)

        return updatedState.update(solutionsWithOneClue) to (cluesWithOneSolution + solutionsWithOneClue).toList()
    }

    private fun update(matched: Map<ClueId, ClueConstructor>) = copy(
        unplacedAcrossClues = unplacedAcrossClues - matched.values,
        matchedSolutions = matchedSolutions + matched.keys
    )

    override fun dumpFailureInfo() {
        unplacedAcrossClues.forEach(::println)
    }

    override fun unsolvedCount() = unplacedAcrossClues.size
}

fun solveCrossnumber14() = solveMetaCrossnumber(CROSSNUMBER_14, Crossnumber14State(acrossClues, emptyList())).first

private fun Crossnumber14State.placeCluesWithOnlyOneSolution(crossnumber: Crossnumber): Map<ClueId, ClueConstructor> =
    unplacedAcrossClues.mapNotNull { clueConstructor ->
        val clue = clueConstructor(crossnumber)
        val viableSolutions =
            crossnumber.getAcrossSolutionsWithNoClues(this).filter { it.value.possibilities.any(clue::check) }
        if (viableSolutions.size > 1) {
            null
        } else {
            val (clueId, _) = viableSolutions.entries.first()
            println("Assigned $clueId")
            clueId to clueConstructor
        }
    }.toMap()

private fun Crossnumber14State.placeSolutionsWithOnlyOneClue(crossnumber: Crossnumber): Map<ClueId, ClueConstructor> =
    crossnumber.getAcrossSolutionsWithNoClues(this).entries.mapNotNull { (clueId, soln) ->
        val viableClues =
            unplacedAcrossClues.filter { soln.possibilities.any(it(crossnumber)::check) }
                .distinct()
        if (viableClues.size > 1) {
            null
        } else {
            println("Assigned $clueId")
            clueId to viableClues.first()
        }
    }.toMap()

private fun Crossnumber.getAcrossSolutionsWithNoClues(state: Crossnumber14State) =
    partialSolutions()
        .filterKeys { it.orientation == Orientation.ACROSS && !state.matchedSolutions.contains(it) }


