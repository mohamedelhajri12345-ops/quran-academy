# Quran Academy — Audit & Implementation Inventory

**Date:** 2 December 2026
**Commit audited:** `ddd93e3`
**Scope:** full repository inspection before starting the 2.0 upgrade.

---

## 1. Codebase at a glance

| Item | Value |
|---|---|
| Kotlin files | 41 (4,866 lines) |
| Screens | 17 Compose screens |
| Navigation routes | 13 (5 bottom tabs + 8 pushed routes) |
| ViewModels | **0** — screens call repositories directly through `AppContainer` |
| Local storage | DataStore Preferences (`quran_academy`) |
| Backend code | `supabase/schema.sql` (tables + RLS), `data/remote/SupabaseClient.kt` |
| Admin | `admin/index.html` (static, 228 lines, no API calls) |
| Tests | 5 JVM test files (data integrity, navigation, screen flow, startup, UI render) |
| Build | GitHub Actions → debug + unsigned release APK |
| Quran text | `assets/quran/quran.json` — 114 surahs, 6,236 ayahs, Uthmani, read-only |
| Lesson content | `reading_lessons.json` (10), `tajweed_lessons.json` (10) |

---

## 2. Feature classification

Legend: **F** = fully functional · **P** = partially functional · **U** = UI only · **B** = broken · **M** = missing

| Feature | Class | Evidence / note |
|---|---|---|
| Quran text data | F | 114 surahs / 6,236 ayahs validated; `Ayah` maps `n`,`text` correctly |
| Mushaf screen (surah list + search) | F | `MushafScreen.kt` |
| Reader screen (verse list, audio, bookmark) | F | `ReaderScreen.kt` |
| Audio playback (verse + surah) | F | Media3, 4 reciters, `cdn.islamic.network` (128 kbps) |
| Repeat verse / range, speed, background | F | `QuranPlayer.kt` + `QuranPlaybackService` |
| Resume last position | F | persisted in DataStore |
| Reading lessons (10) | P | content exists but one lesson per topic; no modules/units, no per-letter lessons |
| Tajweed lessons (10) | P | same limitation; 24-module curriculum requested is M |
| Lesson exercises + quiz | F | `LessonScreen`, `QuizScreen`, score saved |
| Memorization: range select, repeat, mark memorised | P | only two states (memorised / revision); 6 states requested is M |
| Revision scheduler (rule-based) | M | `revisionList()` only returns flagged ayahs; no dates, no due queue |
| Memorization statistics | P | counts only; no weekly series, no weak areas |
| Writing lab (3 modes, pen colour/width, PNG export) | F | `WritingLabScreen.kt` |
| Dictation (exact comparison) | P | comparison works but no diacritic-vs-base separation report; no per-word diff UI |
| Complete the verse | F | `CompleteVerseScreen.kt` |
| Word ordering | F | `WordOrderScreen.kt` |
| Voice recording + side-by-side listening | F (fixed in 1.2.1) | runtime mic permission was never requested → crash; now fixed |
| Understanding / vocabulary | P | hardcoded short meanings; **no per-item source attribution**, no roots, no exercises |
| Progress dashboard | P | level, streak, counts; no weak areas, no recommendation engine |
| Personalisation / onboarding | M | no age group, no reading level, no goals, no learning-style prefs, no schedule |
| Accounts / auth | U | `SupabaseClient` exists, schema exists, **no screen uses it**; app is effectively offline |
| Backend content delivery | M | lessons are bundled assets; publishing a lesson requires a new APK |
| Admin dashboard | U | static HTML, no calls to Supabase |
| Arabic RTL / Tajawal / Amiri Quran | F | `Type.kt`, `supportsRtl=true` |
| Crash diagnostics | F | `CrashReporter` + `CrashActivity` (added 1.1.1) |
| Automated tests | P | JVM-only; no Compose UI tests, no repository tests with fakes |

---

## 3. Defects found and fixed during the audit

1. **Startup white screen / crash** — fixed in 1.2.0 (Application class registration, safe container cast, resilient loaders).
2. **Recitation crash** — `RECORD_AUDIO` declared but never requested at runtime; `MediaRecorder.start()` threw. Fixed in 1.2.1 with a permission launcher, guarded start/stop, async playback and disposal cleanup.
3. **CI** — `android-actions/setup-android@v3` failed; replaced with the runner's preinstalled SDK.

---

## 4. Architecture gaps against the 2.0 target

| Gap | Impact | Proposed change |
|---|---|---|
| No ViewModel layer | state lives in composables; hard to test, easy to regress | introduce `ViewModel` + `UiState` per screen, keep `AppContainer` as the DI root |
| No repository interfaces | data sources are concrete classes | extract `QuranRepository` / `ProgressRepository` / `ContentRepository` interfaces |
| No remote content sync | new lessons need an APK | content tables already exist in schema; add a `ContentRepository` that prefers remote, falls back to bundled assets |
| No learner profile model | personalisation impossible | add `LearnerProfile` (age group, reading level, goals, styles, schedule) persisted locally and mirrored to Supabase |
| Progress not synced | data lost on reinstall | sync progress rows to Supabase when a session exists; keep local-first |
| No revision scheduling | memorisation has no maintenance loop | rule-based scheduler (intervals per state), stored per ayah |

---

## 5. Content inventory vs 2.0 curriculum

| Track | Requested | Present | Gap |
|---|---|---|---|
| 1. Letters & reading | 10 modules, multiple lessons each | 10 single lessons | ~30–40 lessons to author |
| 2. Tajweed | 24 modules | 10 lessons | ~14 modules |
| 3. Memorisation | full system | range select + 2 states | states, scheduler, stats |
| 4. Listening | full player | present and working | reciter browser, repetition counts |
| 5. Understanding | vocabulary + tafsir with attribution | 1 screen, no attribution | vocabulary data, sources, exercises |

**Rule for all content work:** Quranic text is never authored, only resolved from the bundled verified text by `(surah, ayah)`. Every explanatory item carries an explicit source field.

---

## 6. Recommended implementation order (2.0)

1. Learner profile + onboarding + personalised home (no content dependency).
2. Architecture refactor: ViewModels, repository interfaces, UiState.
3. Content pipeline: remote-first with bundled fallback; admin writes to Supabase.
4. Curriculum expansion: Track 1 modules, then Track 2 modules.
5. Memorisation system: 6 states, scheduler, statistics.
6. Listening upgrades.
7. Understanding with attribution.
8. Auth + progress sync.
9. Tests: repository + Compose UI + instrumented smoke.
