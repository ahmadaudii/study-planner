# Study & Deadline Planner — midterm feature

A complete Android Studio project. Nothing has to be created or configured:
the Gradle files, the manifest, the theme, the launcher icon and all the Kotlin
code are already here.

Midterm scope, from the topic brief:

> Create a task, display it in a list, mark it complete, and retain the change
> after restarting the app.

---

## How to run it

1. Unzip this folder somewhere you keep projects.
2. Android Studio → **Open** → select the `StudyPlanner` folder (the one that
   contains `settings.gradle.kts`). Do **not** use New Project.
3. Wait for the first Gradle sync. It downloads Gradle 8.9 and the libraries,
   so it needs internet and takes a few minutes the first time.
   If Android Studio says an SDK component is missing, accept the download.
4. Pick a device in the toolbar: an emulator, or your phone with USB debugging on.
5. Press **Run** (the green triangle, or Shift+F10).

That is all. No files to edit.

---

## What to check once it runs

| Midterm requirement | How to demonstrate it |
|---|---|
| Create a task | Type a title and a course, press **Add task**. The row appears. |
| Display it in a list | Add several. They appear as rows and the list scrolls. |
| Mark it complete | Tap a checkbox. The title gets a line through it, the row moves down, the counter changes. |
| Retain after restart | Press the red **Stop** button (or swipe the app out of recent apps), then Run again. Everything is still there. |

Two extras worth showing, because they are about state ownership:

- **Rotate the phone while typing.** The half-typed title survives — that is
  `rememberSaveable`.
- **Unfinished tasks sort above finished ones.** That ordering comes from the
  SQL query, not from the UI.

---

## What is in the project

```
settings.gradle.kts           project and repositories
build.gradle.kts              plugin versions for the whole build
gradle.properties             JVM and AndroidX settings
gradle/wrapper/               pins Gradle 8.9
app/build.gradle.kts          SDK levels and dependencies
app/src/main/AndroidManifest.xml
app/src/main/res/             app name, window theme, launcher icon
app/src/main/java/com/example/studyplanner/
    MainActivity.kt           builds the database and starts Compose
    data/
        TaskEntity.kt         one task = one database row
        TaskDao.kt            the three SQL operations
        AppDatabase.kt        the Room database
        TaskRepository.kt     the boundary above storage
    ui/
        TasksUiState.kt       Loading / Content / Error
        TasksViewModel.kt     owns screen state, handles events
        TasksScreen.kt        the UI
        theme/                colours and typography
```

`StudyPlanner-code-explained.pdf` explains every one of those files line by
line, traces what happens when you add a task, tick a checkbox and restart the
app, and lists the questions you may be asked with answers.

---

## Versions used

| Thing | Version |
|---|---|
| Android Gradle Plugin | 8.7.3 |
| Gradle | 8.9 |
| Kotlin | 2.0.21 |
| KSP | 2.0.21-1.0.28 |
| compileSdk / targetSdk | 35 |
| minSdk | 24 |
| Compose BOM | 2024.10.01 |
| Room | 2.6.1 |
| Lifecycle | 2.8.7 |

These are a known-compatible set. **If Android Studio offers to upgrade the
Android Gradle Plugin, you can say "Remind me later" — the project builds as it
is.** If you do upgrade, let the assistant change the versions for you rather
than editing them by hand, and keep the Kotlin and KSP versions matching: the
part of the KSP version before the dash must equal the Kotlin version.

---

## If a sync or build fails

| Message | Cause | Fix |
|---|---|---|
| `SDK location not found` | no `local.properties` yet | Android Studio writes it on first sync; just sync again, or set `ANDROID_HOME` |
| `Failed to install the following Android SDK packages` | platform 35 or build-tools missing | accept the download prompt Android Studio shows |
| `Could not resolve ...` | offline during the first sync | connect to the internet and press **Sync Now** again |
| `Unsupported Gradle JVM` / `requires Java 17` | wrong JDK selected | Settings → Build Tools → Gradle → Gradle JDK → pick the bundled JDK 17 or newer |
| `KSP ... is incompatible with Kotlin ...` | the two versions drifted apart | in `build.gradle.kts` keep `org.jetbrains.kotlin.android` and the part of the KSP version before the dash identical |
| `Unresolved reference: HorizontalDivider` | older Material 3 | replace `HorizontalDivider()` with `Divider()` in `TasksScreen.kt` |
| `Cannot access database on the main thread` | a `suspend` was removed somewhere | every DAO write stays `suspend` and is called inside `viewModelScope.launch` |

---

## What is deliberately not implemented

Edit and delete, filtering, grouping by course, a real deadline date, the
reminder notification, a second screen with `NavHost`, and any API call. They
belong to later milestones. The `dueDate` column already exists in the entity
and the query already sorts by it, so adding deadlines later needs no database
migration.
