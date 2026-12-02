package com.hajr.quranacademy

import androidx.test.core.app.ApplicationProvider
import com.hajr.quranacademy.data.local.LessonRepository
import com.hajr.quranacademy.data.local.QuranRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class DataIntegrityTest {

    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    @Test
    fun quranAsset_isCompleteAndUnchanged() {
        val quran = QuranRepository(context).quran
        assertEquals("114 surahs expected", 114, quran.surahs.size)
        assertEquals("6236 ayahs expected", 6236, quran.ayahTotal)
        assertEquals("6236 ayahs in payload", 6236, quran.surahs.sumOf { it.ayahCount })
        // Compare the base letters only: diacritic ordering is a Unicode detail, not the text.
        val plain = { t: String -> QuranRepository.normalize(t, true) }
        assertEquals(
            "الفاتحة الآية الأولى",
            plain("بسم الله الرحمن الرحيم"),
            plain(quran.surahs[0].ayahs[0].text)
        )
        assertTrue(
            "آية الكرسي موجودة",
            plain(quran.surahs[1].ayahs[254].text).startsWith(plain("الله لا إله إلا هو"))
        )
        assertTrue("التوبة بلا بسملة", !plain(quran.surahs[8].ayahs[0].text).startsWith(plain("بسم الله")))
        assertEquals("عدد آيات الإخلاص", 4, quran.surahs[111].ayahCount)
    }

    @Test
    fun lessons_load_and_everyQuranReferenceResolves() {
        val repo = LessonRepository(context)
        val lessons = repo.readingLessons + repo.tajweedLessons
        assertEquals("20 lessons expected", 20, lessons.size)
        val quran = QuranRepository(context)
        lessons.forEach { lesson ->
            lesson.quranRefs.forEach { ref ->
                val ayah = quran.ayah(ref.surah, ref.ayah)
                assertNotNull("مرجع مفقود ${lesson.id}: ${ref.surah}:${ref.ayah}", ayah)
                assertTrue("نص فارغ ${lesson.id}", !ayah!!.text.isBlank())
            }
            lesson.exercises.forEach { ex ->
                assertTrue("سؤال بلا خيارات ${lesson.id}", ex.options.size >= 2)
                assertTrue("جواب خارج النطاق ${lesson.id}", ex.answer in ex.options.indices)
            }
        }
    }
}
