package com.example.util

import com.example.data.DrugIndexEntry
import com.example.data.DrugInteractionEntry
import com.example.data.EgyptianDrugIndex

/**
 * Typo-tolerant, phonetic Arabic & English drug matcher.
 * Understands misspelled Arabic/English generic names, Egyptian brand names, and colloquial spelling.
 */
object SmartDrugMatcher {

    private val ARABIC_DIACRITICS = Regex("[\\u064B-\\u065F\\u0670\\u0640]")
    private val SEPARATORS = Regex("[\\s+,،;/|()\\[\\]\\-_]+")

    fun normalizeArabic(raw: String): String {
        val noDiacritics = ARABIC_DIACRITICS.replace(raw, "")
        return buildString(noDiacritics.length) {
            for (ch in noDiacritics.lowercase()) {
                when (ch) {
                    'أ', 'إ', 'آ', 'ٱ' -> append('ا')
                    'ة' -> append('ه')
                    'ى', 'ئ' -> append('ي')
                    'ؤ' -> append('و')
                    else -> append(ch)
                }
            }
        }.trim()
    }

    /**
     * Normalizes phonetic English/Arabizi spelling so common pharmacist typing shortcuts match reliably
     * (e.g., "ogmantin" ~ "augmentin", "conkor" ~ "concor", "blavix" ~ "plavix", "marfan" ~ "marevan").
     */
    fun normalizePhonetic(raw: String): String {
        val base = normalizeArabic(raw)
        val phonetic = base
            .replace("ph", "f")
            .replace("gh", "g")
            .replace("kh", "k")
            .replace("ck", "k")
            .replace("c", "k")
            .replace("q", "k")
            .replace("p", "b")
            .replace("v", "f")
            .replace("z", "s")
            .replace("x", "ks")
            .replace("y", "i")
            .replace("ou", "o")
            .replace("oo", "o")
            .replace("ee", "i")
            .replace("ae", "e")
            .replace("ie", "i")

        // Collapse consecutive duplicate characters (e.g., "panadoll" -> "banadol")
        return buildString(phonetic.length) {
            var prev = '\u0000'
            for (ch in phonetic) {
                if (ch != prev) {
                    append(ch)
                    prev = ch
                }
            }
        }
    }

    private fun levenshteinDistance(a: String, b: String, maxLimit: Int = 3): Int {
        if (a == b) return 0
        if (kotlin.math.abs(a.length - b.length) > maxLimit) return maxLimit + 1
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length

        val prev = IntArray(b.length + 1) { it }
        val curr = IntArray(b.length + 1)

        for (i in 1..a.length) {
            curr[0] = i
            var rowMin = curr[0]
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = minOf(
                    curr[j - 1] + 1,
                    prev[j] + 1,
                    prev[j - 1] + cost
                )
                if (curr[j] < rowMin) rowMin = curr[j]
            }
            if (rowMin > maxLimit) return maxLimit + 1
            System.arraycopy(curr, 0, prev, 0, b.length + 1)
        }
        return prev[b.length]
    }

    private fun scoreCandidateAgainstToken(queryToken: String, candidate: String): Int {
        if (queryToken.length < 2 || candidate.isEmpty()) return 0
        val normQ = normalizePhonetic(queryToken)
        val normC = normalizePhonetic(candidate)
        if (normQ.length < 2 || normC.isEmpty()) return 0

        if (normC == normQ) return 100
        if (normC.startsWith(normQ)) return 88
        if (normC.contains(normQ)) return 76
        if (normQ.length >= 4 && normQ.contains(normC) && normC.length >= 3) return 72

        // Check word-level fuzzy match inside multi-word candidate
        val candWords = normC.split(SEPARATORS).filter { it.length >= 3 }
        var best = 0
        val maxErrors = if (normQ.length >= 6) 2 else 1
        for (word in candWords) {
            if (word.startsWith(normQ)) {
                best = maxOf(best, 85)
                continue
            }
            // Compare prefix of similar length to allow typing-in-progress with 1 typo
            val prefixLen = minOf(word.length, normQ.length + 1)
            val prefix = word.substring(0, prefixLen)
            val distPrefix = levenshteinDistance(normQ, prefix, maxErrors)
            if (distPrefix <= maxErrors) {
                best = maxOf(best, 70 - distPrefix * 12)
            }
            val distFull = levenshteinDistance(normQ, word, maxErrors)
            if (distFull <= maxErrors) {
                best = maxOf(best, 78 - distFull * 12)
            }
        }
        return best
    }

    private fun allSearchTerms(drug: DrugIndexEntry): List<String> = buildList {
        add(drug.genericAr)
        add(drug.genericEn)
        addAll(drug.egyptianBrandsAr)
        addAll(drug.egyptianBrandsEn)
        addAll(drug.aliases)
    }

    /**
     * Returns top matching drugs from EgyptianDrugIndex for the last typed token (or full query).
     */
    fun suggestDrugs(rawInput: String, limit: Int = 6): List<DrugIndexEntry> {
        val trimmed = rawInput.trim()
        if (trimmed.length < 2) return emptyList()

        // Focus on the active segment after the last '+' or ',' or 'و '
        val activeSegment = trimmed
            .substringAfterLast('+')
            .substringAfterLast(',')
            .substringAfterLast('،')
            .trim()

        val tokens = activeSegment.split(SEPARATORS).filter { it.length >= 2 }
        if (tokens.isEmpty()) return emptyList()
        val lastToken = tokens.last()

        return EgyptianDrugIndex.drugs
            .mapNotNull { drug ->
                val terms = allSearchTerms(drug)
                val fullScore = terms.maxOfOrNull { scoreCandidateAgainstToken(activeSegment, it) } ?: 0
                val tokenScore = terms.maxOfOrNull { scoreCandidateAgainstToken(lastToken, it) } ?: 0
                val best = maxOf(fullScore, tokenScore)
                if (best >= 52) drug to best else null
            }
            .sortedByDescending { it.second }
            .take(limit)
            .map { it.first }
    }

    /**
     * Replaces the current active drug fragment (after last '+') with the chosen canonical drug name.
     */
    fun applySuggestionToInput(currentInput: String, drug: DrugIndexEntry): String {
        val insert = drug.counselingInsertText()
        val lastPlus = currentInput.lastIndexOf('+')
        return if (lastPlus >= 0) {
            val prefix = currentInput.substring(0, lastPlus + 1).trimEnd()
            "$prefix $insert + "
        } else {
            "$insert + "
        }
    }

    /**
     * Resolves any recognizable misspelled/Egyptian brand drugs inside a free-text prescription
     * to enrich Gemini AI prompts with official Generic (INN) names.
     */
    fun resolveRecognizedDrugsHint(rawInput: String): List<DrugIndexEntry> {
        val tokens = rawInput.split(SEPARATORS).filter { it.length >= 3 }
        if (tokens.isEmpty()) return emptyList()
        val matched = linkedMapOf<String, DrugIndexEntry>()
        for (token in tokens) {
            val best = EgyptianDrugIndex.drugs
                .map { it to (allSearchTerms(it).maxOfOrNull { term -> scoreCandidateAgainstToken(token, term) } ?: 0) }
                .maxByOrNull { it.second }
            if (best != null && best.second >= 66) {
                matched[best.first.id] = best.first
            }
        }
        return matched.values.toList()
    }

    /**
     * Typo-tolerant search across BNF DrugInteractionEntry catalog, also leveraging EgyptianDrugIndex synonyms!
     */
    fun matchesInteraction(entry: DrugInteractionEntry, rawQuery: String): Boolean {
        val q = rawQuery.trim()
        if (q.isEmpty()) return true

        val queryTokens = q.split(SEPARATORS).filter { it.length >= 2 }
        if (queryTokens.isEmpty()) return true

        // Collect all searchable strings for this interaction + any linked drugs from EgyptianDrugIndex
        val haystack = buildString {
            append(entry.drugAArabic).append(' ')
            append(entry.drugAEnglish).append(' ')
            append(entry.drugBArabic).append(' ')
            append(entry.drugBEnglish).append(' ')
            append(entry.summary).append(' ')
            append(entry.searchKeywords)
        }
        val normHaystack = normalizePhonetic(haystack)

        // Also match if any fuzzy-resolved EgyptianDrugIndex drug appears in this interaction
        val resolvedDrugs = resolveRecognizedDrugsHint(q)
        if (resolvedDrugs.isNotEmpty()) {
            val anyDrugMatches = resolvedDrugs.any { drug ->
                val genEn = normalizePhonetic(drug.genericEn.substringBefore(" "))
                val genAr = normalizePhonetic(drug.genericAr)
                normHaystack.contains(genEn) || normHaystack.contains(genAr)
            }
            if (anyDrugMatches) return true
        }

        // Fallback: token-by-token phonetic + fuzzy match directly on interaction text
        return queryTokens.any { token ->
            val normToken = normalizePhonetic(token)
            if (normHaystack.contains(normToken)) return true
            scoreCandidateAgainstToken(token, haystack) >= 58
        }
    }
}
