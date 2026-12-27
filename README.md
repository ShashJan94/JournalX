# JournalX

**An offline-first Android journal app for collecting memories** — write down thoughts,
tag them with a mood and labels, attach photos and look back on them through a vivid,
icon-free Material 3 interface.

Built for IU International University of Applied Sciences — course
**DLBCSEMSE02 Mobile Software Engineering II**, Task 3: *Collecting memories – Develop a journal app*.

Repository: `https://github.com/ShashJan94/JournalX`

---

## Features

### Core journaling (required by the task)
- **Create entries** — title, free-text body, mood, tags and up to four photos.
- **Overview list** — every entry, newest first, as a card with a calendar-style date tile,
  title, two-line preview, mood badge, tags and photo count.
- **Detailed view** — full body, full date and relative timestamp, mood, tags, photos,
  created/updated timestamps.
- **Update entries** — the editor opens pre-filled with the stored values; saved changes
  appear immediately on every screen (reactive Room `Flow`).
- **Delete entries** — an explicit confirmation dialog guards the destructive action.
- **Four Android activities** — overview, detail, editor and insights (see table below).

### Organisation and discovery
- **Search** across titles, bodies and tags — case-insensitive, instant, with a "Clear" action.
- **Mood filter pills** — filter the list by one of six moods; tap again to clear.
- **Six moods** — Joyful, Grateful, Calm, Excited, Reflective, Melancholy — each with its own
  vivid accent colour used on the date tile, badge and statistics.
- **Tags** — free-form labels ("travel, #sunset, friends") are normalised automatically:
  lower-cased, `#` stripped, duplicates removed, capped at 8 per entry.
- **Validation** — required title (≤ 80 chars) and body (≤ 10 000 chars) with inline errors.

### Media
- **Photos** — up to 4 per entry, chosen through the Android **system photo picker**
  (no storage permission needed), copied into app-private storage and shown as thumbnails
  in the editor and large images on the detail screen.
- **Share** — send an entry's title and text to any other app via the Android share sheet.

### Insights
- **Header totals** — entries, current day streak, total words written.
- **Insights dashboard** — summary tiles, current and longest writing streak, mood-mix bars
  with counts and percentages, top tags, and an **"On this day"** flashback section that
  resurfaces entries written on the same calendar day in previous years.

### Look & feel
- **Material 3 + Jetpack Compose** with a custom vivid palette (violet `#5B2EFF`,
  pink `#FF3D7F`, coral `#FF5A36`, amber, sky, teal, indigo).
- **Deliberately icon-free UI** — every affordance is text or shape based; no icon fonts or
  vector icon libraries are used.
- **Light and dark themes** — the brand palette stays vivid in both; accent pills compute a
  contrast-safe text colour from luminance.
- **Edge-to-edge layout** with proper insets, predictive back handling and `LazyColumn` keys.
- **100 % offline** — all data lives in a local Room (SQLite) database; nothing leaves the device.

### Screens

| Activity | Purpose |
|---|---|
| `MainActivity` | Overview list, gradient header with totals, search, mood filter pills, "+ New entry" FAB, empty and no-match states |
| `EntryDetailActivity` | Detail view of one entry; Share, Edit, Delete with confirmation |
| `EditEntryActivity` | Create a new entry or update an existing one; validation, mood picker, tags, photo attachments |
| `InsightsActivity` | Analytics dashboard and "On this day" flashbacks |

Screenshots of every screen and state are in [`screenshots/`](screenshots/).

---

## Development process

JournalX was developed in six phases, documented in detail in [`REPORT.md`](REPORT.md).

### 1. Requirements and research
- Read the Task 3 brief: add/update/view/delete entries, overview, detail view, several
  Android activities, unit tests, Material Design, documented source, repository, report.
- Reviewed current popular open-source Android journal apps for feature parity (no code
  taken): `hanjoongcho/aaf-easydiary`, `DenserMeerkat/June`, `Vinald/dairy` — adopting
  offline-first Room storage, moods, tags, search, streak statistics and "On this day".

### 2. Concept and design
- Defined the app domain (private memory journal), the feature set and the media types
  (text, mood, tags, photos).
- Sketched wireframes for all four screens plus loading, empty and no-match states
  (reproduced in `REPORT.md` §3.1).
- Chose the architecture: **multi-Activity + MVVM with unidirectional data flow**, three
  layers (UI → domain → data), manual dependency injection via `AppContainer`.
- Chose the visual direction: vivid brand palette, Material 3, text/shape-only UI.

### 3. Implementation
- Project skeleton: Kotlin 2.2.10, AGP 9.5, Gradle 9.6, Compose BOM 2026.02, compileSdk 37,
  minSdk 26 (chosen for `java.time` without desugaring).
- **Data layer** — Room 2.8 (KSP): `JournalEntry` entity, `JournalDao` with `Flow` queries,
  `Converters` for mood/lists, `JournalDatabase` singleton, `JournalRepository` interface +
  `RoomJournalRepository` (owns timestamps, injectable clock).
- **Domain layer** — pure Kotlin objects: `EntryValidator` (validation + tag parsing),
  `EntryFilter` (search/mood), `JournalAnalytics` (words, streaks, mood counts, top tags,
  "On this day"), `DateFormats`.
- **ViewModels** — `MainViewModel`, `DetailViewModel`, `EditViewModel`, `InsightsViewModel`;
  each exposes one `StateFlow<UiState>` built with `combine`/`map` + `stateIn`.
- **UI** — stateless Compose screens, shared components (`EntryCard`, `MoodBadge`, `FilterPill`,
  `MoodPicker`, `DateBadge`, `VividHeader`, `RememberPhoto`), custom `JournalXTheme`.
- Room schema exported to `app/schemas/` for migration history.

### 4. Testing
- **61 JVM unit tests** (JUnit 4 + `kotlinx-coroutines-test`) across 6 test classes covering
  validation, tag parsing, search/filter, analytics/streaks, date formatting, converters and
  the repository (with a fake DAO) — run with `./gradlew :app:testDebugUnitTest`.
- **23 end-to-end test cases** executed on an Android API 37 emulator
  (`Medium_Phone`, 1080×2400), stepping through every feature in light and dark mode and
  capturing a screenshot of each step (`screenshots/`).
- **Android Lint** — `./gradlew lintDebug` finishes with 0 errors.

### 5. Bug fixing during testing
1. Missing `dp` import broke the first compile — fixed.
2. One unit test failed because its Flow collector ran on `StandardTestDispatcher` —
   switched to `UnconfinedTestDispatcher(testScheduler)`; 61/61 green.
3. Dark mode rendered several Insights/Detail/Editor texts near-black — screen roots were
   plain `Column`s without a `Surface`, so `LocalContentColor` defaulted to black; each
   screen root now sits in a themed `Surface`.
4. Selected mood/filter pills used white text on bright accents — added a luminance-based
   `Color.onAccent()` helper (threshold tuned to 0.35).
5. Lint reported an ignored Scaffold padding parameter, a redundant manifest label, unused
   `colors.xml` entries and an obsolete `mipmap-anydpi-v26` qualifier — all cleaned up.

The full bug log with root causes and verification evidence is in `REPORT.md` §6.

### 6. Documentation
- KDoc comments on all public classes, properties and non-trivial functions.
- `README.md` (this file) and `REPORT.md` (full project report incl. wireframes, architecture,
  code extracts, test matrix and critical evaluation).

**Tools used:** Android Studio (JBR JDK 25), Gradle wrapper 9.6, Git/GitHub, Android SDK
platform 37, Android emulator API 37, `adb` for scripted UI verification.

---

## Tech stack

| Area | Choice |
|---|---|
| Language | Kotlin 2.2 |
| UI | Jetpack Compose, Material 3, custom vivid theme (no icon resources) |
| Architecture | Multi-Activity + MVVM, unidirectional data flow |
| Persistence | Room 2.8 (KSP), Flow-based DAO |
| Async | Coroutines + StateFlow |
| Min / target SDK | 26 / 37 |
| Build | Gradle 9.6, AGP 9.5, version catalog (`gradle/libs.versions.toml`) |
| Tests | JUnit 4, kotlinx-coroutines-test (61 JVM unit tests) |

## Architecture

```
 UI layer (ui/, *Activity.kt)
   Compose screens (stateless)  <--StateFlow----  ViewModels (Main, Detail, Edit, Insights)
        |  callbacks upward                                |  repository calls
        v                                                  v
 Domain layer (domain/)                            Data layer (data/)
   EntryValidator  EntryFilter  JournalAnalytics      JournalRepository (interface)
   DateFormats  (pure Kotlin, unit tested)               └ RoomJournalRepository
                                                           └ JournalDao (Flow) → JournalDatabase (Room/SQLite)
```

## Build, test and run

Requirements: JDK 17+ (Android Studio's bundled JBR works) and the Android SDK with
platform 37.

```bash
# Debug APK
./gradlew assembleDebug

# JVM unit tests (61 tests)
./gradlew testDebugUnitTest

# Android Lint
./gradlew lintDebug

# Install on a connected device / emulator
./gradlew installDebug
```

## Project structure

```
app/src/main/java/com/example/journalx/
  data/      Room entity, DAO, database, converters, repository
  domain/    Pure logic: validation, filtering, analytics, date formatting
  ui/        ViewModels, screens (Compose), theme, shared components
  *.kt       Activities (Main, EntryDetail, EditEntry, Insights) + Application
app/src/test/java/com/example/journalx/
  data/      ConvertersTest, RoomJournalRepositoryTest (fake DAO)
  domain/    EntryValidatorTest, EntryFilterTest, JournalAnalyticsTest, DateFormatsTest
app/schemas/ Exported Room schema
screenshots/ Emulator screenshots from end-to-end testing
REPORT.md    Full project report (concept, wireframes, design, tests, bug log)
```

## License

Educational project created for IU International University of Applied Sciences
(DLBCSEMSE02). Not intended for redistribution of examination materials.
