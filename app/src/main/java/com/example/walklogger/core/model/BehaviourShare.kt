package com.example.walklogger.core.model

/** How many of the walks [issue] was noted on. */
data class BehaviourShare(
    val issue: BehaviourIssue,
    val walkCount: Int,
    /** From 0 to 1. */
    val share: Float,
    /** The share among every walk these were picked from. */
    val shareOfAll: Float,
)

/**
 * The [limit] issues noted most often, on these walks first and then on [all] the walks they were picked from.
 * [excluding] is the issue that picked the walks out, if one did: it would only say it was noted on every one.
 */
fun List<Walk>.behaviourShares(
    all: List<Walk>,
    limit: Int,
    excluding: BehaviourIssue? = null,
): List<BehaviourShare> {
    if (isEmpty()) return emptyList()
    val counts = issueCounts()
    val countsOfAll = all.issueCounts()
    return countsOfAll.keys
        .filter { it != excluding }
        .sortedWith(
            compareByDescending<BehaviourIssue> { counts[it] ?: 0 }
                .thenByDescending { countsOfAll[it] }
                .thenBy { it.id },
        )
        .take(limit)
        .map { issue ->
            val count = counts[issue] ?: 0
            BehaviourShare(
                issue = issue,
                walkCount = count,
                share = count.toFloat() / size,
                shareOfAll = countsOfAll.getValue(issue).toFloat() / all.size,
            )
        }
}

private fun List<Walk>.issueCounts(): Map<BehaviourIssue, Int> =
    flatMap { it.behaviourIssues }.groupingBy { it }.eachCount()
