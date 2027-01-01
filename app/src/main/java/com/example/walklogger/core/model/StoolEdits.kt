package com.example.walklogger.core.model

/** Yes keeps the stools already given, or starts with an undescribed one; No drops them. */
fun StoolAnswer?.withPassed(passed: Boolean): StoolAnswer = when {
    !passed -> StoolAnswer(emptyList())
    this?.passed == true -> this
    else -> StoolAnswer(listOf(Stool()))
}

fun StoolAnswer.addStool(): StoolAnswer = copy(stools = stools + Stool())

/** Removing the last stool leaves the question unanswered, since an empty answer would mean No. */
fun StoolAnswer.removeStool(index: Int): StoolAnswer? =
    copy(stools = stools.filterIndexed { i, _ -> i != index }).takeIf(StoolAnswer::passed)

fun StoolAnswer.updateStoolAt(index: Int, edit: (Stool) -> Stool): StoolAnswer =
    copy(stools = stools.mapIndexed { i, stool -> if (i == index) edit(stool) else stool })

fun Stool.toggleTexture(value: StoolTexture): Stool = copy(textures = textures.toggle(value))

fun Stool.toggleColour(value: StoolColour): Stool = copy(colours = colours.toggle(value))

fun Stool.toggleSpecialCase(value: StoolSpecialCase): Stool =
    copy(specialCases = specialCases.toggle(value))

/** Kept in enum order, so the same selection always compares equal. */
private fun <T : Comparable<T>> List<T>.toggle(value: T): List<T> =
    (if (value in this) this - value else this + value).sorted()
