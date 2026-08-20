package com.diversterminal.superearth.model

object StratagemMatcher {
    fun matchesPrefix(stratagem: Stratagem, input: List<Direction>): Boolean {
        if (input.size > stratagem.sequence.size) return false
        return input.indices.all { stratagem.sequence[it] == input[it] }
    }

    fun candidates(items: List<Stratagem>, input: List<Direction>): List<Stratagem> =
        items.filter { matchesPrefix(it, input) }

    fun exact(items: List<Stratagem>, input: List<Direction>): Stratagem? =
        items.firstOrNull { it.sequence == input }
}
