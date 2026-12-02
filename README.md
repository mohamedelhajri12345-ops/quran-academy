# أكاديمية القرآن — Quran Learning Academy

A native Android app (Kotlin + Jetpack Compose + Material 3) for learning Quran reading,
Tajweed, memorisation, listening and interactive practice. The entire interface is Arabic and
right-to-left; all code, identifiers and documentation are English.

## What is real, not mocked

| Area | Implementation |
|---|---|
| Quran text | Full Uthmani text, 114 surahs, 6236 ayahs, bundled as `assets/quran/quran.json`, read-only |
| Reader | Surah list with search, verse-level reader, bookmark per ayah, verse audio |
| Audio | Media3 ExoPlayer, verse and range repeat, speed 0.5x–1.5x, background MediaSessionService, resume position |
| Academy | 10 reading lessons + 10 Tajweed lessons with explanations, examples, exercises, quiz and completion tracking |
| Memorisation | Range selection, repeat playback, mark memorised, revision list, per-surah progress |
| Lab | Handwriting canvas (3 modes, pen colour/width, PNG export), dictation with exact comparison, complete-the-verse, word ordering, voice recording with side-by-side listening |
| Quizzes | Built from lesson exercises, immediate feedback, score, saved result, retake |
| Progress | DataStore persistence: lessons, scores, memorisation, streak, playback position, theme |
| Backend | Supabase schema with row level security, profile trigger, admin table; optional content + auth client |
| Admin | Arabic web dashboard to add lessons, publish/hide content and view statistics |

## Build

Requirements: JDK 17, Android SDK 34, Gradle 8.7 (wrapper included).

```bash
# 1. point the build at your SDK
echo "sdk.dir=/path/to/Android/Sdk" > local.properties

# 2. optional backend
cat >> local.properties <<'CONF'
SUPABASE_URL=https://xxxx.supabase.co
SUPABASE_ANON_KEY=eyJhbGciOi...
CONF

# 3. build
./gradlew assembleDebug          # debug APK
./gradlew bundleRelease          # AAB (needs a signing config)
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

## Backend

See `supabase/README.md`. The SQL file creates every table, policy and trigger in one run.
Admin access is granted by a row in `admin_users`, never by a client-side flag.

## Admin dashboard

Open `admin/index.html` in any browser, enter the Supabase URL, anon key and an admin account.
It can create lessons, attach Quranic references (surah:ayah coordinates only), publish or hide
content and read basic statistics.

## Content accuracy rules enforced in code

1. Quranic text is never generated, edited or stored in the database.
2. Lessons reference verses by coordinates; the app resolves the text from the verified asset.
3. Every Quranic example in the shipped lessons was checked word by word against that asset.
4. The dictation tool compares against the same verified text and treats diacritics separately.
5. The app never claims to correct recitation or Tajweed. The recording tool is a listening exercise,
   and the UI says so in Arabic.

## Known limitations

- Recitation is not analysed. There is no automatic pronunciation or Tajweed scoring, by design.
- Handwriting is not recognised. The canvas is a tracing and practice tool with PNG export.
- Offline first: content edits made in Supabase are available once the Supabase client is configured;
  without it the app runs on the bundled lessons.
- A release AAB requires your own keystore; no signing keys are included.
- Audio streaming needs a network connection. Files are streamed from the free Islamic Network CDN.


## Fixed in 1.2.0 (startup crash)

The launcher showed a blank window and closed instantly on every device.

Cause: `android:name=".QuranAcademyApp"` was missing from `<application>`. Android therefore
created a plain `Application`, and `MainActivity` did `application as QuranAcademyApp`, which threw
`ClassCastException` before the first frame could be drawn. The earlier crash reporter could not help
because the crash happened before it was reached.

Fix and protection layers:
1. The manifest registers `QuranAcademyApp`.
2. The cast is now `as?` with a fallback container, so a missing or wrong Application can never crash startup.
3. Quran and lesson loaders return an empty state instead of throwing.
4. The home screen no longer indexes fixed positions in the surah list.
5. `last_crash.txt` keeps the trace of any future fatal error.

Verified with 8 JVM Android tests (Robolectric, no emulator): startup, Quran integrity
(114 surahs / 6236 ayahs), all lesson references and answers, home render, five navigation tabs,
lesson screen and reader screen. `./gradlew testDebugUnitTest`
