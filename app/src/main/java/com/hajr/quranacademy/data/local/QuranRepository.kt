package com.hajr.quranacademy.data.local

import android.content.Context
import com.hajr.quranacademy.data.model.Ayah
import com.hajr.quranacademy.data.model.Quran
import com.hajr.quranacademy.data.model.Surah
import kotlinx.serialization.json.Json
import java.text.Normalizer

/**
 * Loads the verified Uthmani Quran text bundled in assets/quran/quran.json.
 * The text is never generated or edited at runtime; it is read-only reference data.
 */
class QuranRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    val quran: Quran by lazy {
        runCatching {
            context.assets.open("quran/quran.json").bufferedReader().use { reader ->
                json.decodeFromString<Quran>(reader.readText())
            }
        }.getOrElse { error ->
            // A data problem must never kill the app: log it and show an empty state.
            android.util.Log.e("QuranRepository", "Failed to load the Quran asset", error)
            Quran(source = "unavailable", ayahTotal = 0, surahs = emptyList())
        }
    }

    val surahs: List<Surah> get() = quran.surahs

    fun surah(number: Int): Surah? = surahs.firstOrNull { it.number == number }

    fun ayah(surah: Int, ayah: Int): Ayah? =
        surah(surah)?.ayahs?.firstOrNull { it.number == ayah }

    fun ayahText(surah: Int, ayah: Int): String = ayah(surah, ayah)?.text.orEmpty()

    /** Resolves a range, clamped to the surah bounds so a bad input can never crash the UI. */
    fun range(surah: Int, from: Int, to: Int): List<Ayah> {
        val s = surah(surah) ?: return emptyList()
        val start = from.coerceIn(1, s.ayahCount)
        val end = to.coerceIn(start, s.ayahCount)
        return s.ayahs.filter { it.number in start..end }
    }

    fun totalAyahs(): Int = quran.ayahTotal

    companion object {
        private val DIACRITICS = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")

        /**
         * Normalises Arabic text for comparison only (dictation check).
         * Diacritics are handled separately: the caller decides whether they matter.
         * The stored Quran text itself is never modified.
         */
        fun normalize(text: String, ignoreDiacritics: Boolean): String {
            var t = text.trim()
            if (ignoreDiacritics) t = DIACRITICS.replace(t, "")
            t = t.replace('\u0671', '\u0627')
            t = Normalizer.normalize(t, Normalizer.Form.NFC)
            return t.replace(Regex("\\s+"), " ")
        }

        /** Returns the number of words that differ between the answer and the reference. */
        fun wordDiff(answer: String, reference: String, ignoreDiacritics: Boolean): Int {
            val a = normalize(answer, ignoreDiacritics).split(" ").filter { it.isNotBlank() }
            val r = normalize(reference, ignoreDiacritics).split(" ").filter { it.isNotBlank() }
            if (r.isEmpty()) return 0
            var same = 0
            val pool = a.toMutableList()
            for (word in r) {
                val idx = pool.indexOf(word)
                if (idx >= 0) { pool.removeAt(idx); same++ }
            }
            return (r.size - same) + pool.size
        }
    }
}
