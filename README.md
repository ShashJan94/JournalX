# JournalX

JournalX is an offline-first Android journal app for collecting memories: write down
thoughts, tag them with a mood and labels, attach photos and look back on them through
a vivid, icon-free Material 3 interface.

Built for IU International University of Applied Sciences — course
**DLBCSEMSE02 Mobile Software Engineering II**, Task 3: *Collecting memories – Develop a journal app*.

## Features

- Create, view, update and delete journal entries (full CRUD).
- Overview list of all entries, newest first, with date tile, preview, mood badge and tags.
- Detailed view of every entry with full text, photos, timestamps and a share action.
- Search across titles, bodies and tags; filter by mood.
- Six moods (Joyful, Grateful, Calm, Excited, Reflective, Melancholy) with vivid accent colours.
- Free-form tags, normalised and de-duplicated automatically.
- Up to four photos per entry picked through the Android system photo picker
  (no storage permission required), copied into app-private storage.
- Insights dashboard: totals, writing streak, longest streak, mood distribution,
  top tags and an "On this day" flashback section.
- Light and dark themes with a custom vivid palette; contrast-safe accent pills.
- Fully offline: all data lives in a local Room database.

## Tech stack

| Area | Choice |
|---|---|
| Language | Kotlin 2.2 |
| UI | Jetpack Compose, Material 3, custom vivid theme (no icon resources) |
| Architecture | Multi-Activity + MVVM, unidirectional data flow |
| Persistence | Room 2.8 (KSP), Flow-based DAO |
| Async | Coroutines + StateFlow |
| Min / target SDK | 26 / 37 |
| Build | Gradle 9.6, AGP 9.5 |
| Tests | JUnit 4, kotlinx-coroutines-test (61 JVM unit tests) |

## Screens

Four Android activities:

| Activity | Purpose |
|---|---|
| `MainActivity` | Overview list, gradient header with totals, search, mood filter pills, FAB |
| `EntryDetailActivity` | Detail view of one entry; share, edit, delete with confirmation |
| `EditEntryActivity` | Create a new entry or update an existing one; validation, mood, tags, photos |
| `InsightsActivity` | Analytics dashboard and "On this day" flashbacks |

## Build and run

Requirements: JDK 17+ (Android Studio bundled JBR works) and the Android SDK with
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
