# Quran Academy 2.0 — Implementation Audit and Phased Plan

Status: specification received in full (Parts 1, 2 and 3). Audit completed before any code change,
as required. This document is the working contract for the upgrade.

Repository: https://github.com/mohamedelhajri12345-ops/quran-academy
Baseline commit at audit time: `ddd93e3`

---

## 1. Confirmation of received scope

| Part | Contents received | Status |
|---|---|---|
| 1 | Vision, audit requirement, personalised learner profile, 5 educational tracks, memorisation system, listening, understanding | Understood |
| 2 | Writing Lab (7 modes + templates), Dictation Lab, recording and recitation review, unified exercise engine, full personalisation, new home screen, new visual identity, dark mode | Understood |
| 3 | Backend entities, content targets, admin CMS, accessibility, QA matrix, phased strategy, final deliverables | Understood |

The three parts are treated as one specification. No new application is created. Nothing that works
today is removed without replacement.

---

## 2. Audit result (evidence, not impressions)

Measured on the baseline commit.

| Metric | Value |
|---|---|
| Kotlin files | 41 (4,866 lines) |
| Screens | 17 |
| Navigation routes | 13 |
| ViewModels | 0 |
| Unit test files | 5 (JVM only) |
| Reading lessons | 10 |
| Tajweed lessons | 10 |
| Quran dataset | 114 surahs / 6,236 ayahs, Uthmani, read-only asset |
| Backend schema | `supabase/schema.sql`, RLS enabled, no client wiring |
| Admin | `admin/index.html`, 228 lines, static, no backend calls |

### Feature classification

| Feature | Class | Evidence |
|---|---|---|
| Quran text + reader | Fully functional | 6,236 ayahs parsed at runtime, search and bookmark present |
| Audio playback | Fully functional | Media3 service, verse and range repeat, speed, resume |
| Reading/Tajweed lessons | Partially functional | 20 lessons total against a target of 160+ |
| Memorisation | Partially functional | Range selection and 2 states only; no scheduler |
| Writing Lab | Partially functional | 3 modes, free drawing, no templates or guides |
| Dictation | Partially functional | Verse comparison only, no modes or diacritic setting |
| Voice recording | Fully functional (after 1.2.1) | Permission fix, guarded lifecycle, cleanup |
| Quizzes | Partially functional | Built from lesson exercises only, no engine |
| Accounts / auth | UI only | Supabase client exists, no screen uses it |
| Admin dashboard | UI only | Static HTML, no persistence |
| Onboarding / personalisation | Missing | No age group, level, goals or plan |
| Learner profile | Missing | Only `dailyGoalAyahs` exists |
| Dark mode | Missing | Theme has light colours only |
| Design system | Missing | Colours inline per screen |
| Architecture | Partial | Manual container, no ViewModel layer |

---

## 3. Gap matrix against the specification

| Spec area | Current | Required | Phase |
|---|---|---|---|
| Design system + palette + dark mode | inline colours | tokens, components, both themes | 2 |
| Hero header asset | plain surface | generated premium Islamic geometry, no text | 2 |
| Bottom navigation | 5 tabs OK | 5 tabs incl. مختبر التعلم | 2 |
| Home screen sections | basic | 7 sections, real data | 2 |
| Onboarding + profile | none | age, level, goals, methods, schedule | 3 |
| Learning plan builder | none | rules-based plan, editable | 3 |
| Reading curriculum | 10 lessons | 10 modules / 100+ lessons | 4 |
| Tajweed curriculum | 10 lessons | 20 modules / 60+ lessons | 4 |
| Memorisation states | 2 | 6 states + revision scheduler | 4 |
| Vocabulary / understanding | minimal | sourced vocabulary + attributed tafsir | 4 |
| Writing Lab | 3 modes | 7 modes + 5 templates + age variants | 5 |
| Dictation | 1 mode | 6 modes, diacritic setting, diff view | 6 |
| Recording | basic | waveform, lifecycle, interruption, storage | 6 |
| Exercise engine | per-screen | 15 types, one schema, backend-managed | 6 |
| Backend | schema file only | 13 entities, RLS, server functions, cache | 7 |
| Admin CMS | static | 19 features, draft/review/publish workflow | 7 |
| Tests | 5 JVM files | functional + UI + security matrix | 8 |

---

## 4. Phased execution

Each phase ends with: summary, incomplete items, known issues, tests run, and a successful APK build.

### Phase 1 — Stabilisation
- Keep the 1.2.1 recording fix; verify no regression in the 5 existing test files.
- Remove the remaining hardcoded strings that break RTL spacing; verify Arabic shaping on all screens.
- Fix `ProgressStore` schema so future states migrate instead of resetting.
- Add a CI job that runs `testDebugUnitTest` before packaging.

### Phase 2 — Visual redesign
- `ui/theme/`: tokens for the specified palette, spacing scale, radii, elevation, typography.
- Dark theme derived deliberately, not inverted.
- Generate the hero asset (geometry only, no text, no calligraphy, no figures) and ship it as a drawable.
- Rebuild Home into the 7 specified sections using real progress data.
- Unified icon set for the 8 track cards.
- Bottom navigation renamed to include مختبر التعلم.

### Phase 3 — Personalisation
- Onboarding flow (5 steps) writing to `ProgressStore` and later to `profiles`.
- Rules-based recommendation function, pure Kotlin, unit-tested.
- Learning plan builder with deterministic output.
- Profile edit screen; every preference editable later.

### Phase 4 — Content expansion
- Content pipeline: JSON schema for track → module → lesson → section → exercise.
- Author curriculum skeletons for all 10 reading modules and 20 tajweed topics.
- Every lesson carries objectives, sections, examples with Quranic references, exercises.
- Anything not reviewed stays `draft` and is listed in the admin content queue. No filler.

### Phase 5 — Writing Lab
- Canvas with baseline, upper and lower guides, template variants (5).
- 7 modes; guided tracing with directional hints; manual comparison for memory mode.
- Undo/redo stack, stroke persistence, rotation-safe state, PNG export.

### Phase 6 — Dictation, audio, exercises
- Dictation: 6 modes, normalisation of presentation forms, optional diacritics, diff highlighting.
- Recording: real amplitude waveform, interruption handling, storage and cleanup.
- Exercise engine: one composable renderer driven by a question schema, 15 types.

### Phase 7 — Backend and admin
- Apply migrations for the 13 entities with RLS and ownership policies.
- Server-side functions for privileged writes; service key never reaches the client.
- Content API with caching and offline fallback; unpublished lessons never render.
- Admin CMS with draft → review → approved → published → archived, validation before publish.

### Phase 8 — QA and delivery
- Run the functional matrix in Part 16 item by item and record results.
- Build a release APK; document limitations honestly.
- Deliver setup, environment variables, API docs, and screenshots.

---

## 5. Constraints that shape delivery

1. **No Android SDK in the agent sandbox.** Every build runs on GitHub Actions; the APK is published
   as a release asset. This is how 1.1.0 → 1.2.1 were delivered.
2. **Content cannot be fabricated.** Quranic text comes only from the bundled verified dataset.
   Lessons, exercises and tafsir need authorship and review; the admin queue exists so that unreviewed
   material is visibly pending rather than silently shown as complete.
3. **Audio licensing must be documented.** The current source is `cdn.islamic.network` (EveryAyah
   mirrors); its terms must be recorded in `reciters.license_information` before publication.
4. **Secrets stay server-side.** The Supabase project URL is public configuration. The service key is
   not; it must be rotated after exposure and stored only in the platform secret store.

---

## 6. Definition of done for the whole programme

A learner can start from zero, learn letters, connect them, read words and verses, study Tajweed,
listen to a reciter, memorise with a revision schedule, practise handwriting, take dictation, record
their recitation, and see honest progress — with every number traceable to recorded activity.
