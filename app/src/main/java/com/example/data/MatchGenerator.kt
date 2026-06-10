package com.example.data

import kotlin.math.ceil

object MatchGenerator {

    data class CandidateMatch(
        val p1: String,
        val p2: String,
        val p3: String,
        val p4: String
    )

    fun generate(players: List<Player>, matchesPerPlayer: Int): List<Match> {
        val playerIds = players.map { it.id }
        val n = playerIds.size
        if (n < 4) return emptyList()

        // 1. Calculate target number of matches: (N * K) / 4
        val totalMatchesNeeded = ceil((n * matchesPerPlayer).toDouble() / 4.0).toInt()

        // 2. Pre-generate all unique match configurations to pick from
        // We ensure we don't treat A+B vs C+D differently than B+A vs D+C or C+D vs A+B
        val uniqueMatchups = mutableListOf<CandidateMatch>()
        for (i in 0 until n) {
            for (j in i + 1 until n) {
                for (k in j + 1 until n) {
                    for (l in k + 1 until n) {
                        val pI = playerIds[i]
                        val pJ = playerIds[j]
                        val pK = playerIds[k]
                        val pL = playerIds[l]

                        // i+j vs k+l
                        uniqueMatchups.add(CandidateMatch(pI, pJ, pK, pL))
                        // i+k vs j+l
                        uniqueMatchups.add(CandidateMatch(pI, pK, pJ, pL))
                        // i+l vs j+k
                        uniqueMatchups.add(CandidateMatch(pI, pL, pJ, pK))
                    }
                }
            }
        }

        // If uniqueMatchups is empty (should not happen for N >= 4), return empty
        if (uniqueMatchups.isEmpty()) return emptyList()

        // 3. Keep track of counters
        val playCount = playerIds.associateWith { 0 }.toMutableMap()
        
        // Let's initialize symmetrical maps for partner/opponent counts
        val partnerCount = playerIds.associateWith {
            playerIds.associateWith { 0 }.toMutableMap()
        }
        val opponentCount = playerIds.associateWith {
            playerIds.associateWith { 0 }.toMutableMap()
        }

        val generatedMatches = mutableListOf<Match>()
        var lastPlayed = emptySet<String>()

        // 4. Greedily generate matches one by one
        for (matchIndex in 1..totalMatchesNeeded) {
            var bestCandidate: CandidateMatch? = null
            var minCost = Double.MAX_VALUE

            // Enumerate over our unique matchups and select the one with the lowest cost
            // To add variety, we first shuffle the matchups
            val shuffledMatchups = uniqueMatchups.shuffled()

            for (cand in shuffledMatchups) {
                val pc1 = playCount[cand.p1] ?: 0
                val pc2 = playCount[cand.p2] ?: 0
                val pc3 = playCount[cand.p3] ?: 0
                val pc4 = playCount[cand.p4] ?: 0

                // 4a. Play count cost (quadratic penalizes unequal play counts)
                val playCost = (pc1 * pc1 + pc2 * pc2 + pc3 * pc3 + pc4 * pc4).toDouble()

                // 4b. Rest/consecutiveness penalty (water break!)
                var consecutivenessCost = 0.0
                if (cand.p1 in lastPlayed) consecutivenessCost += 1.0
                if (cand.p2 in lastPlayed) consecutivenessCost += 1.0
                if (cand.p3 in lastPlayed) consecutivenessCost += 1.0
                if (cand.p4 in lastPlayed) consecutivenessCost += 1.0

                // 4c. Partner count cost
                val partnerA = partnerCount[cand.p1]?.get(cand.p2) ?: 0
                val partnerB = partnerCount[cand.p3]?.get(cand.p4) ?: 0
                val partnerCost = (partnerA + partnerB).toDouble()

                // 4d. Opponent count cost
                val opp13 = opponentCount[cand.p1]?.get(cand.p3) ?: 0
                val opp14 = opponentCount[cand.p1]?.get(cand.p4) ?: 0
                val opp23 = opponentCount[cand.p2]?.get(cand.p3) ?: 0
                val opp24 = opponentCount[cand.p2]?.get(cand.p4) ?: 0
                val opponentCost = (opp13 + opp14 + opp23 + opp24).toDouble()

                // 4e. Calculate total cost
                // Priorities: Play balance (100k) > Rest if possible (15k) > Partner balance (1k) > Opponent balance (100)
                // Add a tiny random offset so tiebreakers are random
                val randomOffset = Math.random() * 5.0
                val totalCost = (playCost * 100000.0) + 
                                (consecutivenessCost * 15000.0) + 
                                (partnerCost * 1000.0) + 
                                (opponentCost * 100.0) + 
                                randomOffset

                if (totalCost < minCost) {
                    minCost = totalCost
                    bestCandidate = cand
                }
            }

            // Apply the best candidate and update our stats
            bestCandidate?.let { cand ->
                val p1 = cand.p1
                val p2 = cand.p2
                val p3 = cand.p3
                val p4 = cand.p4

                // Update play counts
                playCount[p1] = (playCount[p1] ?: 0) + 1
                playCount[p2] = (playCount[p2] ?: 0) + 1
                playCount[p3] = (playCount[p3] ?: 0) + 1
                playCount[p4] = (playCount[p4] ?: 0) + 1

                // Update partnerships (symmetric)
                partnerCount[p1]?.set(p2, (partnerCount[p1]?.get(p2) ?: 0) + 1)
                partnerCount[p2]?.set(p1, (partnerCount[p2]?.get(p1) ?: 0) + 1)
                partnerCount[p3]?.set(p4, (partnerCount[p3]?.get(p4) ?: 0) + 1)
                partnerCount[p4]?.set(p3, (partnerCount[p4]?.get(p3) ?: 0) + 1)

                // Update opponents
                val opps = listOf(
                    p1 to p3, p1 to p4,
                    p2 to p3, p2 to p4
                )
                for ((o1, o2) in opps) {
                    opponentCount[o1]?.set(o2, (opponentCount[o1]?.get(o2) ?: 0) + 1)
                    opponentCount[o2]?.set(o1, (opponentCount[o2]?.get(o1) ?: 0) + 1)
                }

                // Add to generated matches
                generatedMatches.add(
                    Match(
                        id = matchIndex,
                        playerA1 = p1,
                        playerA2 = p2,
                        playerB1 = p3,
                        playerB2 = p4,
                        scoreA = 0,
                        scoreB = 0,
                        status = MatchStatus.PENDING,
                        winnerTeam = null
                    )
                )

                // Track who played in this match to rest them in the next
                lastPlayed = setOf(p1, p2, p3, p4)
            }
        }

        return generatedMatches
    }
}
