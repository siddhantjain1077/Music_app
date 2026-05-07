package com.ldt.musicr.utils

import com.ldt.musicr.model.core.Entity
import java.util.*






object SearchUtils {
    private const val splitWordExtendTypeKeyEnabled = false
    private const val splitWordEnhancedTypeKeyEnabled = true
    private const val splitWordExtendTypeSearchEnabled = false
    private const val splitWordEnhancedTypeSearchEnabled = true

    private const val percentMatchingScoreEnabled: Boolean = false
    private const val fullMatchCommonBonusEnabled: Boolean = false

    private const val matchAccentBonusValue = 4000
    private const val matchAccentBonusEnabled = true




    @JvmStatic
    fun <T> filterTopHitEntities(srcList: List<T>, desList: MutableList<T>, keyword: String, @SearchConstant.MatchFlag flags: Int = 0) where T : Entity {
        srcList.forEach {
            val matchScore = retrieveMatchScore(keyword, it.displayName, null, null, it, it.spanPosList, flags)
            it.searchScore = matchScore
            if(matchScore > 0) {
                desList.add(it)
            }
        }
    }

    fun retrieveTopHitScore(): Float {
        return 0f
    }

    private fun hasFlags(flags: Int, flagsNeedToCheck: Int): Boolean {
        return Utils.hasFlags(flags, flagsNeedToCheck)
    }

    @JvmStatic
    private fun retrieveMatchScore(
        key: String?,
        search: String?,
        paramArrayKeyWord: Array<String>?,
        paramArrayItemWord: Array<String>?,
        entity: Entity,
        spanPosArray: MutableList<Int>,
        @SearchConstant.MatchFlag flags: Int = 0
    ): Float {
        var matchScore = 0f

        val arrayItemWordLowercase: Array<String>
        var arrayItemWordOffsets: IntArray? = null


        val fullMatchAccentsBonusEnabled: Boolean


        var fullMatchAccentsBonusChecking = matchAccentBonusEnabled
        fullMatchAccentsBonusEnabled = fullMatchAccentsBonusChecking
        val lowerDpn = ""
        val arrListPostStartEndMatch: MutableMap<Int, ArrayList<Int>?> = HashMap()

        val arrayItemWordKeepAccents: Array<String>
        val arrayItemWordOrg: Array<String> = when {
            paramArrayItemWord != null -> {

                if (hasFlags(flags, SearchConstant.SEARCH_FLAG_TO_LOW_CASE)) {
                    arrayItemWordLowercase = paramArrayItemWord
                } else {
                    arrayItemWordLowercase = Array(paramArrayItemWord.size) { paramArrayItemWord[it].lowercase() }
                    for (i in paramArrayItemWord.indices) {
                        arrayItemWordLowercase[i] = paramArrayItemWord[i].lowercase()
                    }
                }
                fullMatchAccentsBonusChecking = false
                arrayItemWordKeepAccents = emptyArray()
                paramArrayItemWord
            }
            search != null -> {

                val searchOutputOrg = SearchPreProcessingProvider.get(
                    search,
                    SearchConstant.SEARCH_FLAG_PREPROCESS_TYPE_SEARCH or (if (hasFlags(
                            flags,
                            SearchConstant.SEARCH_FLAG_TO_LOW_CASE
                        )
                    ) SearchConstant.SEARCH_FLAG_TO_LOW_CASE else 0)
                            or (if (splitWordExtendTypeSearchEnabled) SearchConstant.SEARCH_FLAG_PREPROCESS_SPLIT_WORD_EXTEND else 0)
                            or if (splitWordEnhancedTypeSearchEnabled) SearchConstant.SEARCH_FLAG_PREPROCESS_SPLIT_WORD_ENHANCED else 0
                )
                if (searchOutputOrg is PreProcessingOffsetOutput) {
                    arrayItemWordOffsets = searchOutputOrg.arrayWordOffsets
                }


                arrayItemWordLowercase =
                    if (hasFlags(flags, SearchConstant.SEARCH_FLAG_TO_LOW_CASE)) searchOutputOrg.arrayWords else SearchPreProcessingProvider.get(
                        search,
                        SearchConstant.SEARCH_FLAG_PREPROCESS_TYPE_SEARCH or SearchConstant.SEARCH_FLAG_TO_LOW_CASE
                                or (if (splitWordExtendTypeSearchEnabled) SearchConstant.SEARCH_FLAG_PREPROCESS_SPLIT_WORD_EXTEND else 0)
                                or if (splitWordEnhancedTypeSearchEnabled) SearchConstant.SEARCH_FLAG_PREPROCESS_SPLIT_WORD_ENHANCED else 0
                    ).arrayWords
                arrayItemWordKeepAccents = SearchPreProcessingProvider.get(
                    search,
                    (SearchConstant.SEARCH_FLAG_PREPROCESS_TYPE_SEARCH or SearchConstant.SEARCH_FLAG_TO_LOW_CASE
                            or (if (splitWordExtendTypeSearchEnabled) SearchConstant.SEARCH_FLAG_PREPROCESS_SPLIT_WORD_EXTEND else 0)
                            or (if (splitWordEnhancedTypeSearchEnabled) SearchConstant.SEARCH_FLAG_PREPROCESS_SPLIT_WORD_ENHANCED else 0)
                            or SearchConstant.SEARCH_FLAG_PREPROCESS_KEEP_ACCENTS)
                ).arrayWords
                if (arrayItemWordKeepAccents.size != arrayItemWordLowercase.size) {

                    fullMatchAccentsBonusChecking = false
                }
                searchOutputOrg.arrayWords
            }
            else -> {

                return matchScore
            }
        }
        val arrayKeyWordKeepAccents: Array<String>
        val arrayKeyWord: Array<String> = when {
            paramArrayKeyWord != null -> {

                fullMatchAccentsBonusChecking = false
                arrayKeyWordKeepAccents = emptyArray()
                paramArrayKeyWord
            }
            key != null -> {

                val arrayKeyWord = if (hasFlags(flags, SearchConstant.SEARCH_FLAG_SEARCH_NBS)) SearchPreProcessingProvider.get(
                    key,
                    (SearchConstant.SEARCH_FLAG_PREPROCESS_TYPE_KEY_NBS or SearchConstant.SEARCH_FLAG_TO_LOW_CASE
                            or (if (splitWordExtendTypeKeyEnabled) SearchConstant.SEARCH_FLAG_PREPROCESS_SPLIT_WORD_EXTEND else 0)
                            or (if (splitWordEnhancedTypeKeyEnabled) SearchConstant.SEARCH_FLAG_PREPROCESS_SPLIT_WORD_ENHANCED else 0))
                ).arrayWords else SearchPreProcessingProvider.get(
                    key,
                    (SearchConstant.SEARCH_FLAG_PREPROCESS_TYPE_KEY or SearchConstant.SEARCH_FLAG_TO_LOW_CASE
                            or (if (splitWordExtendTypeKeyEnabled) SearchConstant.SEARCH_FLAG_PREPROCESS_SPLIT_WORD_EXTEND else 0)
                            or (if (splitWordEnhancedTypeKeyEnabled) SearchConstant.SEARCH_FLAG_PREPROCESS_SPLIT_WORD_ENHANCED else 0))
                ).arrayWords
                arrayKeyWordKeepAccents = if (hasFlags(flags, SearchConstant.SEARCH_FLAG_SEARCH_NBS)) SearchPreProcessingProvider.get(
                    key, (SearchConstant.SEARCH_FLAG_PREPROCESS_TYPE_KEY_NBS or SearchConstant.SEARCH_FLAG_TO_LOW_CASE
                            or (if (splitWordExtendTypeKeyEnabled) SearchConstant.SEARCH_FLAG_PREPROCESS_SPLIT_WORD_EXTEND else 0)
                            or (if (splitWordEnhancedTypeKeyEnabled) SearchConstant.SEARCH_FLAG_PREPROCESS_SPLIT_WORD_ENHANCED else 0)
                            or SearchConstant.SEARCH_FLAG_PREPROCESS_KEEP_ACCENTS)
                ).arrayWords else SearchPreProcessingProvider.get(
                    key,
                    (SearchConstant.SEARCH_FLAG_PREPROCESS_KEEP_ACCENTS or SearchConstant.SEARCH_FLAG_TO_LOW_CASE
                            or (if (splitWordExtendTypeKeyEnabled) SearchConstant.SEARCH_FLAG_PREPROCESS_SPLIT_WORD_EXTEND else 0)
                            or (if (splitWordEnhancedTypeKeyEnabled) SearchConstant.SEARCH_FLAG_PREPROCESS_SPLIT_WORD_ENHANCED else 0)
                            or SearchConstant.SEARCH_FLAG_PREPROCESS_KEEP_ACCENTS)
                ).arrayWords
                if (arrayKeyWordKeepAccents.size != arrayKeyWord.size) {

                    fullMatchAccentsBonusChecking = false
                }



                arrayKeyWord
            }
            else -> {

                return matchScore
            }
        }
        val sizeDpnElement = arrayItemWordLowercase.size
        val dpnAlreadyMatch = IntArray(sizeDpnElement)
        Arrays.fill(dpnAlreadyMatch, -2)
        var matchCount = 0

        spanPosArray.clear()
        var index: Int
        var indexBestScoreLength = 0
        if (arrayKeyWord.size > 1) {
            arrayKeyWord.sortedBy { it.length }
        }
        if (!arrayKeyWordKeepAccents.isNullOrEmpty()) {
            arrayKeyWordKeepAccents.sortBy { it.length }
        }
        var hasContainFullMatch = false
        var hasStartWithMatch = false
        var hasContainAccentsInKey = false
        var numberFullMatchKeepAccents = 0
        for (i in arrayKeyWord.indices)
        {
            var preCalStartPos = 0
            var startPosSearch = 0
            var bestPos = -1
            var bestPosLength = 0
            var findTheBestMatch = false
            var startMatchPos = -1
            var findTheBestMatchCaseKeepAccents = false


            var bestHighPosCaseFullMatchCommon = bestPos
            var startPosSearchCaseFullMatchCommon = startPosSearch
            var findTheBestMatchCaseFullMatchCommon = findTheBestMatch
            var startMatchPosCaseFullMatchCommon = startMatchPos
            for (t in 0 until sizeDpnElement)
            {
                index = -1
                if (t == 0) findTheBestMatch = false
                indexBestScoreLength += arrayItemWordLowercase[t].length
                if (t == 0) preCalStartPos = 0 else preCalStartPos += (arrayItemWordLowercase[t - 1].length + 1)
                if (dpnAlreadyMatch[t] == -1) continue
                var countLoopToFind = 0
                index = arrayItemWordLowercase[t].indexOf((arrayKeyWord[i]) )
                while (index >= 0 && countLoopToFind <= 10) {
                    if (index >= 0) {
                        var match = false
                        if (hasFlags(flags, SearchConstant.SEARCH_FLAG_ALLOW_MATCH_CASE_CONTAIN)) {

                            match = true
                        } else if (index == 0) {
                            match = true
                        } else {

                            val c1 = arrayItemWordOrg[t][index]
                            val c2 = arrayItemWordOrg[t][index - 1]
                            match = (Character.isUpperCase(c1) && (Character.isLowerCase(c2) || (c2 > 'z') || (c2 < 'A')))
                        }
                        if (match) {
                            try {
                                if (arrListPostStartEndMatch[t] != null && arrListPostStartEndMatch[t]!!.size > 0) {
                                    var needToBreak = false
                                    var l = 0
                                    while (l < arrListPostStartEndMatch[t]!!.size - 1) {
                                        if (index >= arrListPostStartEndMatch[t]!![l] && index < arrListPostStartEndMatch[t]!![l + 1]) {
                                            needToBreak = true
                                            countLoopToFind++
                                            index = arrayItemWordLowercase[t].indexOf((arrayKeyWord[i]), index + (arrayKeyWord[i].length) )
                                            break
                                        }
                                        l += 2
                                    }
                                    if (needToBreak) continue
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                            if (fullMatchAccentsBonusEnabled && (arrayItemWordKeepAccents!![t] == arrayKeyWordKeepAccents[i])) {

                                bestPos = t
                                startPosSearch = preCalStartPos
                                findTheBestMatch = true
                                startMatchPos = index
                                findTheBestMatchCaseKeepAccents = true



                                break
                            }
                            if (!findTheBestMatch && !findTheBestMatchCaseFullMatchCommon && (arrayItemWordLowercase[t] == arrayKeyWord[i])) {

                                if (!fullMatchAccentsBonusChecking) {


                                    bestPos = t
                                    startPosSearch = preCalStartPos
                                    findTheBestMatch = true
                                    startMatchPos = index
                                    break
                                }




                                bestHighPosCaseFullMatchCommon = t
                                startPosSearchCaseFullMatchCommon = preCalStartPos
                                findTheBestMatchCaseFullMatchCommon = true
                                startMatchPosCaseFullMatchCommon = index
                            }
                            if (!findTheBestMatchCaseFullMatchCommon && !findTheBestMatch && (bestPos == -1 || (arrayItemWordLowercase[t].length < bestPosLength))) {
                                bestPos = t
                                bestPosLength = arrayItemWordLowercase[t].length
                                startPosSearch = preCalStartPos
                                startMatchPos = index
                                break
                            }
                            countLoopToFind++
                            index = arrayItemWordLowercase[t].indexOf((arrayKeyWord[i]), index + (arrayKeyWord[i].length) )
                        } else {
                            countLoopToFind++
                            index = arrayItemWordLowercase[t].indexOf((arrayKeyWord[i]), index + (arrayKeyWord[i].length) )
                        }
                    } else {
                        countLoopToFind++
                    }
                }
                if (findTheBestMatch) break
            }


            if (!findTheBestMatch && findTheBestMatchCaseFullMatchCommon) {
                bestPos = bestHighPosCaseFullMatchCommon
                startPosSearch = startPosSearchCaseFullMatchCommon
                findTheBestMatch = findTheBestMatchCaseFullMatchCommon
                startMatchPos = startMatchPosCaseFullMatchCommon
                index = startMatchPosCaseFullMatchCommon
            }


            try {
                if (bestPos >= 0) {
                    val percent = (arrayKeyWord[i].length.toFloat() / arrayItemWordLowercase[bestPos].length)
                    var indexStartMatch = 0
                    var indexEndMatch = 0
                    if (arrayKeyWord[i].length != arrayItemWordLowercase[bestPos].length) {
                        indexStartMatch = arrayItemWordLowercase[bestPos].indexOf((arrayKeyWord[i]), startMatchPos)
                        indexEndMatch = indexStartMatch + arrayKeyWord[i].length
                        if (arrListPostStartEndMatch.containsKey(bestPos) && arrListPostStartEndMatch[bestPos] != null) {
                            arrListPostStartEndMatch[bestPos]!!.add(indexStartMatch)
                            arrListPostStartEndMatch[bestPos]!!.add(indexEndMatch)
                        } else arrListPostStartEndMatch[bestPos] = ArrayList(Arrays.asList(indexStartMatch, indexEndMatch))
                    }
                    if (percent == 1f) {
                        hasContainFullMatch = true
                    } else {
                        index = arrayItemWordLowercase[bestPos].indexOf((arrayKeyWord[i]))
                        if (index == 0 && !hasStartWithMatch) {
                            hasStartWithMatch = true
                        }
                    }
                    val fullMatchKeepAccentsCase = findTheBestMatchCaseKeepAccents


                    if (fullMatchAccentsBonusChecking && (percent == 1f) && fullMatchKeepAccentsCase) {
                        numberFullMatchKeepAccents++
                        if (!hasContainAccentsInKey) {
                            hasContainAccentsInKey = arrayKeyWord[i] == arrayKeyWordKeepAccents[i]
                        }
                    } else {


                        fullMatchAccentsBonusChecking = false
                    }
                    if (percentMatchingScoreEnabled) {

                        matchScore += (percent * 100)
                    } else {

                        matchScore += 1f
                    }
                    matchCount++
                    val startPos: Int
                    val endPos: Int
                    if (arrayItemWordOffsets == null) {
                        val lenghtToFind = 0
                        var currentPosToFind = -1
                        for (l in 0 until bestPos) {
                            currentPosToFind += arrayItemWordLowercase[l].length
                            currentPosToFind++
                        }
                        if (bestPos == 0) currentPosToFind = 0
                        startPos = lowerDpn.indexOf((arrayKeyWord[i]), if (currentPosToFind >= 0) (currentPosToFind + startMatchPos) else 0)
                        endPos = startPos + arrayKeyWord[i].length
                    } else {

                        startPos = arrayItemWordOffsets[bestPos] + startMatchPos
                        endPos = startPos + arrayKeyWord[i].length
                    }
                    if (arrayKeyWord[i].length == arrayItemWordLowercase[bestPos].length) dpnAlreadyMatch[bestPos] = -1
                    if (startPos != -1) {
                        spanPosArray.add(startPos)
                        spanPosArray.add(endPos)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        if (matchCount == 0 || matchCount != arrayKeyWord.size) {
            matchScore = 0f
        } else if (arrayKeyWord.size > 0) {
            if (matchCount > 0) {
                matchScore /= matchCount
















                val hasContainAccentsAndFullMatchKeepAccents = fullMatchAccentsBonusChecking && hasContainAccentsInKey && (numberFullMatchKeepAccents == arrayKeyWord.size)
                if (hasContainAccentsAndFullMatchKeepAccents) {
                    matchScore += matchAccentBonusValue
                }
            }
        }
        return matchScore
    }

    @JvmStatic
    private fun filterTopHitSample() {
        val srcList = mutableListOf<Entity>()
        val desList = mutableListOf<Entity>()
        srcList.forEach {
            val matchScore = retrieveMatchScore(null, null, emptyArray(), emptyArray(), it, it.spanPosList, SearchConstant.SEARCH_FLAG_TO_LOW_CASE)
        }
    }

}