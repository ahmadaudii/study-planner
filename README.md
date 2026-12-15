# Study & Deadline Planner

An Android app for university students who need to see their assignments and study tasks in the
context of their courses and deadlines. Built with Kotlin and Jetpack Compose for the
*Développement Android* course at USJ (2026–27) by **Abbas Kanso** and **Ahmad Audi**.

## What it does

| Feature | How to try it |
|---|---|
| **Create a task** with a title, a course and an optional deadline | Fill in the form, tap **Pick a deadline**, then **Add task** |
| **See it in context**: unfinished work first, soonest first; each row shows *Overdue*, *Due today* or *Due \<date\>* in its own colour | The list on the main screen |
| **Complete** a task | Tap its checkbox: it is crossed out and moves down |
| **Edit or delete** a task | **Edit** on a row opens a second screen; **Save** or **Delete** (asks to confirm) returns to the list |
| **Filter** by deadline status | Chips **All / Today / Overdue / Done**; the choice survives rotation |
| **Public holidays** from the internet, to plan around days off | **Holidays** in the top bar; shows Loading, the list, "none found" or an error with **Retry** |
| **A reminder on the morning a task is due**, even with the app closed | Allow notifications when asked (Android 13+); the reminder arrives at about 09:00 on the due day |
| **Kept on the phone** | Close the app or restart the phone: everything is still there |

## How to run it

1. Android Studio → **Open** → select this folder (the one containing `settings.gradle.kts`).
2. Wait for the first Gradle sync (needs internet the first time).
3. Pick an emulator or a phone (Android 7.0 / API 24 or newer) and press **Run**.
4. On Android 13 or newer, tap **Allow** when the app asks to send notifications.

The Holidays screen needs internet. Everything else works offline.

## How it is built

MVVM in one direction: **state flows down, events flow up.**

```
Screens (Compose)   TasksScreen · EditTaskScreen · HolidaysScreen      draw state, report taps
ViewModels          TasksViewModel · HolidaysViewModel                 own the state (sealed UI states)
Repositories        TaskRepository · HolidaysRepository                 hide where data comes from
Sources             Room (TaskDao, study_planner.db) · Retrofit (date.nager.at)
                    ReminderScheduler → WorkManager → DeadlineReminderWorker
```

| Course topic | Where |
|---|---|
| Compose UI, forms, lists, state hoisting | `ui/TasksScreen.kt`, `ui/EditTaskScreen.kt` |
| Navigation Compose | `ui/AppNavHost.kt`: routes `tasks`, `edit`, `holidays` |
| ViewModel + StateFlow + coroutines | `ui/TasksViewModel.kt`, `ui/HolidaysViewModel.kt` |
| Room persistence | `data/TaskEntity.kt`, `TaskDao.kt`, `AppDatabase.kt`, `TaskRepository.kt` |
| Retrofit + Gson, loading / empty / error states | `data/holidays/`, `ui/HolidaysScreen.kt` |
| Notification, background work, runtime permission | `reminders/`, `MainActivity.kt` |

### Decisions worth knowing

- **Sorting is done in SQL** (`ORDER BY completed, dueDate`), not in Kotlin.
- **No dependency-injection library.** `MainActivity` builds the database, repositories and scheduler once and passes them down through constructors and ViewModel factories.
- **Dates without `java.time`**, which needs API 26. Deadlines are stored as local midnight and handled with `Calendar`. "Tomorrow" means midnight of the next date, so labels stay right on the days clocks change.
- **Holidays are for France.** The free holiday service has no data for Lebanon: it answers "204 No Content". Changing `HOLIDAY_COUNTRY_CODE` to `"LB"` in `HolidaysRepository.kt` shows the "none found" state.
- **Reminders use WorkManager**, one booking per task. Ticking, deleting or clearing the deadline cancels it. Tasks without a reminder get one when the app opens.

## How we worked

One short branch per feature, merged in this order through reviewed pull requests:

| Branch | Adds |
|---|---|
| `feature/due-date` | deadlines, date picker, status label and colour |
| `feature/edit-delete` | Edit screen, navigation, delete with confirmation |
| `feature/filter` | All / Today / Overdue / Done chips |
| `feature/holidays` | Holidays screen (Retrofit) |
| `feature/reminders` | deadline reminders (WorkManager, notification, permission) |
| `feature/reminder-fixes` | clock-change fix, reminders for existing tasks |
| `feature/readme` | this README |

Every feature was tested on an Android 15 emulator before the next was started.

## Known limits

- A finished task whose date has passed still reads "Overdue" (in grey).
- In landscape the Add form takes the whole screen.
- After a phone restart, the reminder is handed back to Android once the app has been opened.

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
is.** If you do upgrade, keep the Kotlin and KSP versions matching: the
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
