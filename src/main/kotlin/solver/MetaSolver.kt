package solver

import logging.completionString
import logging.dumpFailureInfo

/**
 * For types where not all clues are known up front producing a "meta" loop like:
 *
 *  1. Create initial grid, solve what's possible
 *  2. Use the resulting partial grid to refine / assign new clues
 *  3. Run standard solver again, grid gets further narrowed down
 *  4. Repeat 2 & 3 until grid is solved or no progress is being made
 */

interface IMetaSolveState<S: IMetaSolveState<S>> {
    fun refine(crossnumber: Crossnumber): Pair<S, List<Pair<ClueId, ClueConstructor>>>

    fun dumpFailureInfo()

    fun unsolvedCount(): Int
}

fun <S: IMetaSolveState<S>> solveMetaCrossnumber(initial: Crossnumber, startState: S): Pair<Crossnumber, S> {
    return initial.solve(startState)
}

private tailrec fun <S: IMetaSolveState<S>> Crossnumber.solve(state: S): Pair<Crossnumber, S> {
    val crossnumber = this.solve(log = false)
    println(crossnumber.completionString())
    val (refinedState, cluesToSubstitute) = state.refine(crossnumber)

    return if (crossnumber.isSolved()) {
        crossnumber.printGridState()
        crossnumber to refinedState
    } else if (cluesToSubstitute.isEmpty()) {
        println("*****************************")
        println("Failed, left with:")
        refinedState.dumpFailureInfo()
        crossnumber.dumpFailureInfo()
        crossnumber to refinedState
    } else {
        val newCrossnumber =
            cluesToSubstitute.fold(crossnumber) { currentCrossnumber, (clueId, clueConstructor) ->
                currentCrossnumber.addClue(clueId, clueConstructor)
            }

        println("--------------------------------------------")
        println("Substituted ${cluesToSubstitute.size} clues, ${refinedState.unsolvedCount()} remaining")
        newCrossnumber.solve(refinedState)
    }
}