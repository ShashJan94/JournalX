# JournalX — Project Report

**Course:** DLBCSEMSE02 – Mobile Software Engineering II
**Task:** Task 3 – Collecting memories: Develop a journal app
**App name:** JournalX (`com.example.journalx`)
**Platform:** Android (minSdk 26, targetSdk 37), Kotlin 2.2, Jetpack Compose, Material 3, Room
**Repository:** _add your GitHub link here after pushing_ (see §11)

---

## 1. Concept

**Application domain.** JournalX is a private, offline-first *memory journal*: a place to
capture everyday moments — a thought, a small win, a sunset, a book quote — and revisit them
later. It targets the same use cases named in the task brief: recording highlights of travel,
keeping notes on books and quotes, and noticing the small good things in a day.

**Core functions.**

| Function | Description |
|---|---|
| Add entry | Title, free-text body, mood, comma-separated tags, up to 4 photos |
| Overview | All entries, newest first, with date tile, two-line preview, mood badge, tags, photo count |
| Detail view | Full body, date/time, mood, tags, photos, created/edited timestamps |
| Update entry | Same editor screen pre-filled with the stored values |
| Delete entry | Explicit confirmation dialog before removal |
| Search & filter | Case-insensitive text search over title/body/tags + mood filter pills |
| Insights | Totals, current/longest writing streak, mood mix bars, top tags, "On this day" |
| Share | Sends the entry text to any other app via an implicit `ACTION_SEND` intent |

**Media types.** Text (title, body), structured metadata (mood, tags, timestamps) and photos.
Photos are chosen through the Android **system photo picker** (`ActivityResultContracts.PickVisualMedia`),
which grants access only to the picked items — no storage permission is declared. The picked
image is copied into app-private storage (`filesDir/photos`) so the journal does not depend on
external content permissions later.

**Design brief for the UI.** The brief for this build asked for a modern Android look with vivid
colours and **no icon resources**: every affordance is text- or shape-based. The palette
(violet `#5B2EFF`, pink `#FF3D7F`, coral `#FF5A36`, amber, sky, teal, indigo) is kept constant in
light and dark themes; each mood owns an accent colour used on date tiles, badges and bars.

---

## 2. Research of reference open-source journal apps

Before designing, current popular open-source Android journaling apps were reviewed for feature
parity. None of them is a dependency of this project — they informed the feature list only.

| Repository | Stars at review | Notable features adopted as inspiration |
|---|---|---|
| `hanjoongcho/aaf-easydiary` | ~566 | Offline-first Room storage, mood/symbol tagging, search, writing-streak dashboard, "On this day" |
| `DenserMeerkat/June` | ~365 | Multimedia entries (photos), mood tracking, Material 3 expressive styling, 100 % data ownership |
| `Vinald/dairy` | new (2026) | Jetpack Compose + Room + MVVM, search, mood-tagged dated entries, photo picker without permissions |

Deliberately **out of scope** for a one-module student project: cloud/WebDAV sync, biometric
app lock, voice recordings, maps, music attachments. These are listed as future work in §8.

**Platform question.** The brief for Task 3 explicitly requires "several Android activities",
"material design and Android app quality guidelines", unit tests, and a GitHub repository
containing buildable Android sources — i.e. the deliverable must be a native Android app, not a
web or cross-platform mock-up. JournalX is therefore a native Kotlin/Compose Android project.

---

## 3. App design

### 3.1 Wireframes

Wireframes for the four screens (initial design, before visual polish):

```
+------------------------------+   +------------------------------+   +------------------------------+   +------------------------------+
|  JOURNALX          [Insights]|   |  < Back        Share   Edit  |   |  Cancel  Edit entry   [Save] |   |  < Back        Insights      |
|  Collect today's memory      |   |                              |   |                              |   |                              |
|  [ 3 ]   [ 1 ]   [ 20 ]      |   |  [26]  Saturday, 26 Dec 2026 |   |  Title   [............]      |   |  [ 3 ]  [ 20 ]  [ 1 ]        |
|  entries  streak  words      |   |  [DEC] 10 min ago            |   |          12/80               |   |  entries words streak        |
+------------------------------+   |                              |   |  MOOD                        |   |                              |
|  [ Search titles, memories ] |   |  Morning run by the lake     |   |  (Joyful)(Grateful)(Calm)    |   |  Writing streak              |
|  (All)(Joyful)(Grateful)(Cal) |   |  ( o Calm )                  |   |  (Excited)(Reflective)(Mel.) |   |  +--------------------------+|
|  (Excited)(Reflective)(Mel.) |   |  #sport #morning             |   |                              |   |  |  3  days in a row        ||
|                              |   |  +------------------------+  |   |  Your memory                 |   |  |  Longest streak: 3 days  ||
|  +--------------------------+   |  |       photo (rounded)  |  |   |  [......................]    |   |  +--------------------------+|
|  | [26] Quiet Sunday tea    |   |  +------------------------+  |   |  [......................]    |   |                              |
|  | DEC  Tea, a book and...  |   |  ----------------------------|   |  20 words                    |   |  Mood mix                    |
|  | ( o Grateful ) #books    |   |  Full body text ...          |   |  Tags  [travel, sunset]      |   |  o Joyful   ██████████ 2·40% |
|  +--------------------------+   |                              |   |  PHOTOS 1/4                  |   |  o Calm     █████ 1·20%     |
|  +--------------------------+   |  Created 26 Dec 2026 · 10:00 |   |  [img]  Remove               |   |                              |
|  | [26] Morning run by ...  |   |                              |   |  [+ Add photo]               |   |  Top tags  #travel #sunset   |
|  | DEC  Five kilometres...  |   |  [ Delete entry ]            |   |                              |   |                              |
|  | ( o Calm ) #sport #morn. |   |                              |   |                              |   |  On this day                 |
|  +--------------------------+   |                              |   |                              |   |  [card from a previous year] |
|                       [+ New]|   |                              |   |                              |   |                              |
+------------------------------+   +------------------------------+   +------------------------------+   +------------------------------+
        MainActivity                     EntryDetailActivity               EditEntryActivity               InsightsActivity
```

States designed for `MainActivity`: **loading** (spinner), **empty journal** (gradient "Jx" tile,
"Your first memory starts here", CTA button) and **no matches** ("No memories match" + "Clear filters").

### 3.2 Software architecture

Three layers, one Gradle module, manual dependency injection (no DI framework needed at this size):

```
 UI layer (ui/, *Activity.kt)
   Compose screens (stateless)  <--StateFlow----  ViewModels (Main, Detail, Edit, Insights)
        |  callbacks upward                                |  repository calls
        v                                                  v
 Domain layer (domain/)                            Data layer (data/)
   EntryValidator  EntryFilter  JournalAnalytics      JournalRepository (interface)
   DateFormats  (pure Kotlin, unit tested)               └ RoomJournalRepository
                                                           └ JournalDao (Flow) -> JournalDatabase (Room/SQLite)
```

- **Activities** own a ViewModel (`by viewModels`), pass intent extras (entry id), and render a
  stateless screen inside `JournalXTheme`.
- **ViewModels** (`AndroidViewModel`) reach the repository through
  `(application as JournalXApplication).container.repository` and expose a single
  `StateFlow<UiState>` built with `combine`/`map` + `stateIn(WhileSubscribed(5_000))`.
- **Repository** adds timestamps and hides Room behind a small interface; tests substitute a fake DAO.
- **Domain** objects are pure Kotlin (no Android imports) and hold all rules worth testing:
  validation, tag normalisation, filtering, word counts, streaks, mood/tag statistics, and
  date formatting.
- **Room** observes queries as `Flow`, so every screen updates reactively after inserts,
  updates and deletes without manual refresh calls.

### 3.3 Data model

`JournalEntry` (table `entries`, schema exported in `app/schemas/.../1.json`):

| Column | Type | Notes |
|---|---|---|
| id | INTEGER PK | autoGenerate |
| title | TEXT | ≤ 80 chars (validated) |
| body | TEXT | ≤ 10 000 chars (validated) |
| mood | TEXT | `EntryMood` name; unknown values fall back to `REFLECTIVE` |
| tags | TEXT | `List<String>` flattened with U+001F via `Converters` |
| photos | TEXT | file names in `filesDir/photos` |
| createdAt / updatedAt | INTEGER | epoch millis, set by the repository clock |

### 3.4 Navigation

| From | Action | To | Mechanism |
|---|---|---|---|
| Main | FAB "+ New entry" / empty-state CTA | EditEntryActivity (no extra) | `startActivity` |
| Main | tap entry card | EntryDetailActivity (id) | explicit intent, `EXTRA_ENTRY_ID` |
| Main | "Insights" pill | InsightsActivity | `startActivity` |
| Detail | "Edit" | EditEntryActivity (id) | explicit intent |
| Detail | "Share" | System share sheet | implicit `ACTION_SEND` chooser |
| Detail | "Delete" + confirm | closes back to Main | repository delete → Flow emits null → `LaunchedEffect(deleted) { finish() }` |
| Editor / Insights | Save / Cancel / Back | closes | `finish()` |

---

## 4. Implementation highlights (code extracts)

**Reactive Room DAO** — `data/JournalDao.kt`:

```kotlin
@Query("SELECT * FROM entries ORDER BY createdAt DESC, id DESC")
fun observeAll(): Flow<List<JournalEntry>>
@Insert suspend fun insert(entry: JournalEntry): Long
@Update suspend fun update(entry: JournalEntry)
@Query("DELETE FROM entries WHERE id = :id") suspend fun deleteById(id: Long)
```

**Repository owns timestamps** — `data/JournalRepository.kt` (clock injectable for tests):

```kotlin
override suspend fun add(entry: JournalEntry): Long {
    val now = clock()
    return dao.insert(entry.copy(id = 0, createdAt = now, updatedAt = now))
}
override suspend fun update(entry: JournalEntry) = dao.update(entry.copy(updatedAt = clock()))
```

**Unidirectional state** — `ui/MainViewModel.kt`:

```kotlin
val uiState: StateFlow<MainUiState> = combine(repository.observeEntries(), query, moodFilter) { all, q, m ->
    MainUiState(
        entries = EntryFilter.apply(all, q, m),
        totalEntries = all.size, query = q, moodFilter = m,
        stats = JournalAnalytics.stats(all), loading = false,
    )
}.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MainUiState())
```

**Pure validation & tag normalisation** — `domain/EntryValidator.kt`:

```kotlin
fun parseTags(raw: String): List<String> =
    raw.split(',', '#', '，')
        .map { it.trim().lowercase().replace(Regex("\\s+"), " ") }
        .map { it.replace(Converters.SEPARATOR, "") }
        .filter { it.isNotEmpty() && it.length <= MAX_TAG_LENGTH }
        .distinct().take(MAX_TAGS)
```

**Streak calculation** — `domain/JournalAnalytics.kt` (a streak survives until the end of the
following day, so not having written yet today does not reset it):

```kotlin
fun currentStreak(days: Set<LocalDate>, today: LocalDate): Int {
    var cursor = if (today in days) today else today.minusDays(1)
    if (cursor !in days) return 0
    var streak = 0
    while (cursor in days) { streak++; cursor = cursor.minusDays(1) }
    return streak
}
```

**Photo import without permissions** — `ui/EditViewModel.kt` (system photo picker URI → private file):

```kotlin
val name = withContext(Dispatchers.IO) { runCatching { copyPhotoToPrivateStorage(uri) }.getOrNull() }
// copyPhotoToPrivateStorage: contentResolver.openInputStream(uri).copyTo(File(filesDir, "photos/$name"))
```

Images are decoded off the main thread with `BitmapFactory` and a power-of-two `inSampleSize`
cap (`ui/components/RememberPhoto.kt`), so a 12 MP camera photo cannot exhaust the heap.

**Contrast-safe accent pills** — `ui/theme/Color.kt`, used by selected filter/mood pills:

```kotlin
fun Color.onAccent(): Color = if (luminance() > 0.35f) Color(0xFF1B1233) else Color.White
```

**Vivid no-icon theme** — `ui/theme/Theme.kt` builds explicit light/dark Material 3 schemes from
the brand palette; dynamic colour is available but off by default to keep the identity.

---

## 5. Testing

### 5.1 Unit tests — 61 tests, 61 passing

Run: `./gradlew testDebugUnitTest` (JVM, no device required).

| Test class | Tests | What is covered |
|---|---|---|
| `EntryValidatorTest` | 13 | required/too-long title & body, both errors together, tag parsing (case, `#`, full-width comma, separator stripping, cap, dedupe), tag round-trip |
| `EntryFilterTest` | 9 | blank query, case-insensitive title/body/tag search, mood filter, combined filters, no-match, ordering |
| `JournalAnalyticsTest` | 19 | word counting, current streak (today/yesterday/gap/none), longest streak, mood counts order, top tags order & limit, full stats, empty journal, "On this day" across years |
| `DateFormatsTest` | 8 | day/month/full/short/time formatting, relative labels ("Just now" … "4 days ago", fallback to short date) |
| `ConvertersTest` | 7 | mood & list round-trips, unknown/null mood fallback, separator encoding |
| `RoomJournalRepositoryTest` | 8 | add stamps createdAt/updatedAt & ignores supplied id, increasing ids, update refreshes only updatedAt, delete, newest-first ordering, Flow emits null after delete, missing id, live update emission (FakeJournalDao) |

### 5.2 End-to-end testing on emulator

Device: Android emulator `Medium_Phone_API_37.0` (1080×2400), API 37, app `app-debug.apk`.
Every feature was exercised through the real UI; screenshots are in `screenshots/`.

| ID | Test case | Expected | Result |
|---|---|---|---|
| TC-01 | Fresh install → launch | Overview with gradient header, 0 entries, empty state CTA | PASS (`01_empty_state.png`) |
| TC-02 | Tap FAB "New entry" | Editor opens with empty title/body, Reflective selected | PASS (`02_editor_new.png`) |
| TC-03 | Tap Save with empty form | Inline errors "Give your entry a title" / "Write a few words before saving"; stays in editor; nothing saved | PASS (`03_validation_errors.png`) |
| TC-04 | Fill title, mood Excited, body, tags; Save | Returns to list; card shows date tile, title, preview, Excited badge, #travel #sunset; header 1 entry / 1 day streak / 5 words | PASS (`04_editor_filled.png`, `05_list_one_entry.png`) |
| TC-05 | Add 2 more entries (Calm, Grateful) | 3 cards newest-first; header 3 / 1 / 20 words | PASS (`06_list_three_entries.png`) |
| TC-06 | Search "rain" | Only the matching entry; "Clear" button appears; header totals unchanged | PASS (`07_search_rain.png`) |
| TC-07 | Search "rainzzz" | "No memories match" state with "Clear filters" | PASS (`08_search_nomatch.png`) |
| TC-08 | Clear search, tap mood pill Calm | Only Calm entry shown; pill highlighted; tap again deselects | PASS (`09_filter_calm.png`) |
| TC-09 | Tap a card | Detail shows date badge, full date, relative time, title, mood, tags, divider, body, Created timestamp, Delete button | PASS (`10_detail.png`) |
| TC-10 | Edit → change title + mood → Save | Pre-filled "Edit entry" screen; detail live-updates title/mood; "Edited 26 Dec 2026 at 03:50" appears | PASS (`11_editor_edit_prefilled.png`, `12_detail_after_edit.png`) |
| TC-11 | Delete → Cancel | Dialog closes, entry remains | PASS (activity still EntryDetailActivity) |
| TC-12 | Delete → confirm Delete | Returns to list; entries 2; words 15 | PASS (`14_list_after_delete.png`) |
| TC-13 | Home → Insights | Tiles 2/15/1, streak card, mood mix 50 %/50 % bars, top tags | PASS (`15_insights.png`, `36_insights_final.png`) |
| TC-14 | Back from Insights | Returns to MainActivity | PASS |
| TC-15 | Force-stop app, relaunch | Both entries still present (Room persistence) | PASS (`16_after_restart.png`) |
| TC-16 | Edit entry → Add photo → system photo picker → pick image → Done | Picker shows only the granted scope; thumbnail + "Remove" + "PHOTOS 1/4" | PASS (`17_photo_picker.png`, `19_editor_with_thumb.png`) |
| TC-17 | Save entry with photo | Detail shows large photo above body; list card shows "1 photo attached"; file present in app-private `files/photos` | PASS (`20_detail_with_photo.png`, `21_list_with_photo.png`) |
| TC-18 | Share from detail | System share sheet with title/body preview text | PASS (`22_share_sheet.png`) |
| TC-19 | Editor: type text then Cancel | Nothing saved, list unchanged (2 entries) | PASS |
| TC-20 | Edit entry → Remove photo → Save | Photo gone from detail and card; file deleted from `files/photos` | PASS (`24_detail_photo_removed.png`) |
| TC-21 | System dark mode (Insights, Detail, Editor, List) | All text readable, contrast-safe pills | PASS after fixes B-03/B-04 (`25`–`31`) |
| TC-22 | Light mode selected pills (Excited, Calm, Grateful, Joyful) | Dark ink on bright accents, white on deep accents, readable | PASS (`32`–`34`) |
| TC-23 | Kill + relaunch regression after final build | 2 entries, header correct | PASS (`38b_final_list.png`) |

**Not executable on this emulator (covered by unit tests instead):** "On this day" needs a
device clock in a future year (`adb shell date` is not permitted on a production emulator
image) → covered by `JournalAnalyticsTest.onThisDayFindsPreviousYearsSameDate`. Share target
handoff is system UI; only the chooser launch is asserted.

### 5.3 Static analysis (Android Lint)

`./gradlew lintDebug` after fixes: **0 errors**, 3 informational warnings (`GradleDependency`,
`NewerVersionAvailable` ×2 — deliberately pinned to the project template's toolchain versions).

---

## 6. Bug log (found during testing → fixed → re-verified)

| ID | Stage | Symptom | Root cause | Fix | Verification |
|---|---|---|---|---|---|
| B-01 | Build | Unresolved `dp` in `RememberPhoto.kt` | Missing import | Added `androidx.compose.ui.unit.dp` | `assembleDebug` green |
| B-02 | Unit tests | `observeEntriesEmitsUpdates` failed (`NoSuchElementException`) | Collector launched on `StandardTestDispatcher`, never ran before `job.cancel()` | Launch collector with `UnconfinedTestDispatcher(testScheduler)` | 61/61 tests pass |
| B-03 | Dark-mode E2E | Insights titles/labels, streak text and mood rows nearly black on dark background | Screens used a raw `Column` with `.background()` and no `Surface`, so `LocalContentColor` defaulted to black | Root screens (Insights, Detail, Editor) wrapped in `Surface(color = background, contentColor = onBackground)` | `28_dark_insights_fixed.png`, `29_dark_detail_fixed.png`, `30_dark_editor.png` |
| B-04 | Dark + light E2E | Selected pills had white text on bright accents (amber, sky) — poor contrast | Hard-coded `Color.White` content colour | Added `Color.onAccent()` luminance helper (threshold 0.45 → tuned to 0.35 so sky/teal/amber get dark ink) used by filter pills and mood picker | `31_dark_editor_joyful.png`, `32_light_editor_excited.png`, `33_light_editor_calm.png` |
| B-05 | Lint | 1 error (`UnusedMaterial3ScaffoldPaddingParameter`) + 12 warnings (redundant manifest label, 7 unused `colors.xml` entries, obsolete `mipmap-anydpi-v26`) | Scaffold padding ignored; template leftovers | Applied `innerPadding` to `LazyColumn`; removed redundant label; deleted unused `colors.xml`; renamed `mipmap-anydpi-v26` → `mipmap-anydpi` | Lint 0 errors |

**Observations left as-is (not defects):**
- After returning from a detail screen the search field keeps its focus highlight (standard
  Android focus restoration; keyboard is not shown). Cosmetic.
- Adding a photo and then cancelling the editor leaves an unreferenced file in `files/photos`
  (harmless; noted in future work as orphan cleanup).
- `adb input text` splits at a literal space — test-tool quirk, not an app bug (spaces were sent as `%s`).

---

## 7. Requirement compliance (Task 3 criteria)

| Criterion | Where satisfied |
|---|---|
| Add, update, view, delete entries | `EditViewModel` + `JournalRepository`; detail + delete dialog; E2E TC-04/10/11/12 |
| Overview of all entries | `MainActivity` (`MainScreen` `LazyColumn` of `EntryCard`) |
| Detailed view of every entry | `EntryDetailActivity` (`EntryDetailScreen`) |
| Several Android activities | 4: `MainActivity`, `EntryDetailActivity`, `EditEntryActivity`, `InsightsActivity` (manifest registered) |
| Tested using unit tests | 61 JUnit tests across 6 classes, all passing (§5.1) |
| Material Design & Android quality guidelines | Material 3 components, edge-to-edge, safe-drawing insets, 48 dp touch targets, `LazyColumn` keys, content descriptions on photos, dark theme, back handling, Lint clean |
| Source code documentation | KDoc/comment on every public class, property and non-trivial function; clear package layout |
| Code, resources and build config in a repository | Complete Gradle project (`gradlew`, version catalog, manifest, Room schema, tests) — commit and push to GitHub (§11) |
| Wireframes | §3.1 |
| Software design overview of components & interaction | §3.2–§3.4 |
| Code extracts explained | §4 |
| Critical evaluation & lessons learned | §6, §8, §9 |

---

## 8. Critical evaluation and future work

**What works well.** All required CRUD flows, overview, detail view and several activities are
implemented and verified on a real Android 37 emulator. The reactive Flow architecture means no
screen ever shows stale data after an edit or delete. Domain rules are isolated in pure Kotlin and
covered by tests that run in seconds. The UI is fully offline, icon-free by design, readable in
both light and dark mode.

**Limitations.**
- **No export/backup or sync.** Data lives only in the local database; reinstalling loses it.
  A JSON/ZIP export and an optional cloud sync (WebDAV) are the most valuable next features.
- **No app lock/encryption.** "Private" currently means app-sandbox only; a PIN/biometric gate and
  `FLAG_SECURE` would match the privacy-orientation of June or dairy.
- **Photos are local-only and uncompressed** (bounded at decode time, not at save time); cancelling
  an edit with a newly picked photo leaves an orphan file.
- **Search and filtering run in memory** over all entries — instant for ordinary journals, but a
  Room `FTS4` table would scale better to thousands of entries.
- **No calendar view.** The "On this day" card is a first step; a month grid marking days with
  entries is the natural next addition (aaf-easydiary/June both have one).
- **English-only** strings; no localisation yet.
- **Dynamic colour disabled by default** — an intentional brand decision, but a settings toggle
  would be a cheap addition.

---

## 9. Lessons learned

1. **Material 3 `LocalContentColor` is provided by `Surface`/`Scaffold`, not by `MaterialTheme`.**
   A screen root built from a bare `Column` with a background colour renders black default text in
   dark mode. Finishing every screen root with a themed `Surface` is the reliable pattern.
2. **Vivid palettes need a luminance-aware accent helper.** White text is wrong on amber/sky/teal;
   computing the content colour from `Color.luminance()` fixed contrast for every pill in both themes.
3. **Test the UI in dark mode as its own pass.** Three of the five fixed defects came from the
   dark-mode run — checking it late would have hidden them behind "it works in light mode".
4. **Pure logic + Flow repositories are cheap to test.** Hiding Room behind an interface and
   keeping validation/analytics as pure objects made 61 tests possible without a device, and kept
   one failing test to a test-dispatch detail (`UnconfinedTestDispatcher`) rather than an app bug.
5. **System photo picker removes the storage-permission problem** entirely and still satisfies
   "include photos"; copying the picked URI into app-private storage makes the entry self-contained.
6. **Lint is part of "done".** It caught a real Compose misuse (ignored Scaffold padding) plus
   template leftovers; fixing them took minutes and left a clean report.

---

## 10. Resources used

- Android Developers. *Design for Android* — developer.android.com/design
- Android Developers. *Guide to app architecture* — developer.android.com/topic/architecture
- Android Developers. *Room persistence library* — developer.android.com/training/data-storage/room
- Android Developers. *Jetpack Compose & Material 3* — developer.android.com/develop/ui/compose
- Android Developers. *Photo picker* — developer.android.com/training/data-storage/shared/photopicker
- Kotlin Coroutines & Flow documentation — kotlinlang.org/docs/coroutines-guide.html
- t2informatik. *Wireframing* — t2informatik.de/en/smartpedia/wireframing/
- Reference apps reviewed (no code used): `hanjoongcho/aaf-easydiary`, `DenserMeerkat/June`, `Vinald/dairy`

---

## 11. Repository

The complete project (code, resources, Gradle wrapper, Room schema, unit tests and emulator
screenshots) is ready to push as a standalone GitHub repository:

```bash
gh repo create JournalX --public --source . --push
```

Add the resulting URL here and in the README:

`https://github.com/<your-user>/JournalX`

---

## Appendix A — Test evidence (screenshots/)

| File | Shows |
|---|---|
| `01_empty_state.png` | Empty journal + gradient header + CTA |
| `02_editor_new.png`, `03_validation_errors.png`, `04_editor_filled.png` | New-entry editor, validation, filled form |
| `05_list_one_entry.png`, `06_list_three_entries.png` | Overview after saving entries |
| `07_search_rain.png`, `08_search_nomatch.png`, `09_filter_calm.png` | Search, no-match state, mood filter |
| `10_detail.png`, `11_editor_edit_prefilled.png`, `12_detail_after_edit.png` | Detail, edit, updated detail |
| `13_delete_dialog.png`, `14_list_after_delete.png` | Delete confirmation and result |
| `15_insights.png`, `36_insights_final.png` | Insights dashboard (light) |
| `16_after_restart.png` | Persistence after force-stop |
| `17_photo_picker.png`, `19_editor_with_thumb.png`, `20_detail_with_photo.png`, `21_list_with_photo.png` | Photo attach flow |
| `22_share_sheet.png` | Share chooser |
| `25_dark_list.png` → `31_dark_editor_joyful.png` | Dark-mode pass (before/after contrast fixes) |
| `32_light_editor_excited.png` → `34_light_editor_grateful.png` | Light-mode pill contrast |
| `38b_final_list.png` | Final regression state |

## Appendix B — Build & test commands

```bash
export JAVA_HOME="<Android Studio>/jbr"
./gradlew :app:testDebugUnitTest      # 61 tests, JVM
./gradlew :app:lintDebug              # 0 errors
./gradlew :app:assembleDebug          # app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:installDebug           # install on emulator/device
```
