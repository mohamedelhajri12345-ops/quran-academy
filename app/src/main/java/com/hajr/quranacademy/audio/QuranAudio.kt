package com.hajr.quranacademy.audio

import com.hajr.quranacademy.data.model.Quran
import com.hajr.quranacademy.data.model.Reciter

/**
 * Free, public Quran audio CDN (Islamic Network / AlQuran Cloud).
 * No API key, no paid service, no rate-limited endpoint. Files are served as static MP3.
 */
object QuranAudio {

    private const val AYAH_BASE = "https://cdn.islamic.network/quran/audio/128"
    private const val SURAH_BASE = "https://cdn.islamic.network/quran/audio-surah/128"

    val reciters = listOf(
        Reciter("ar.alafasy", "مشاري العفاسي", "ar.alafasy"),
        Reciter("ar.abdulbasitmurattal", "عبد الباسط عبد الصمد", "ar.abdulbasitmurattal"),
        Reciter("ar.husary", "محمود خليل الحصري", "ar.husary"),
        Reciter("ar.minshawi", "محمد صديق المنشاوي", "ar.minshawi"),
        Reciter("ar.mahermuaiqly", "ماهر المعيقلي", "ar.mahermuaiqly")
    )

    fun reciter(id: String): Reciter = reciters.firstOrNull { it.id == id } ?: reciters.first()

    /** Absolute ayah index (1..6236) required by the per-ayah CDN paths. */
    fun globalAyahNumber(quran: Quran, surah: Int, ayah: Int): Int {
        var offset = 0
        for (s in quran.surahs) {
            if (s.number == surah) return offset + ayah
            offset += s.ayahCount
        }
        return ayah
    }

    fun ayahUrl(quran: Quran, reciterId: String, surah: Int, ayah: Int): String {
        val r = reciter(reciterId)
        val n = globalAyahNumber(quran, surah, ayah)
        return "$AYAH_BASE/${r.folder}/$n.mp3"
    }

    fun surahUrl(reciterId: String, surah: Int): String {
        val r = reciter(reciterId)
        return "$SURAH_BASE/${r.folder}/${surah.toString().padStart(3, '0')}.mp3"
    }
}
