# Changelog

## Liquid Glass V6.2 — Unreleased

- Fixed navigation appearance when switching the application theme.
- Replaced fixed dark navigation colors with active Material theme colors.
- Reduced navigation opacity and removed redundant shadow layers.
- Removed recognized opaque bottom-navigation backgrounds.
- Removed the introductory workout guidance card.
- Preserved dashboard viewport containment and workout data.
- Added ten navigation appearance regression tests.

## Liquid Recovery V6.1 — Unreleased

- Replaced the floating navigation shell with a translucent capsule.
- Added measured dashboard containment above the bottom navigation.
- Removed redundant navigation backgrounds and dashboard toolbar actions.
- Added 126 ingredient-based street food and everyday recipes.
- Added dedicated nutrition categories and expanded Russian search.
- Added nine viewport regression tests.

## Premium Experience V6 — Unreleased

- Expanded USDA-based nutrition catalog and ingredient-based meal presets.
- Added local favorites, recent foods, custom recipes and entry copying.
- Added barcode scanning with manual fallback and local associations.
- Added interactive nutrition reports and adaptive visual effects.
- Added fixed refresh viewport containment.
- Added nutrition engine regression tests.
- Preserved existing health data source identity and journal storage.

## Liquid Glass V5

- Introduce adaptive floating navigation with a translucent background.
- Add cached reflected-light layers and restrained glass highlights.
- Clip recognized refresh and scroll viewports.
- Add an offline workout guide with 24 localized practical tips.
- Add regression tests for guidance category and tip selection.
- Preserve existing health synchronization and nutrition storage.

## Unreleased — Production V4 · NeoGlass

### Interface
- Shared glass material, highlight rim and adaptive elevation.
- Pointer hover and finite page arrival motion.
- Steps and nutrition remain the first dashboard cards.
- Improved native Back handling and configurable secondary cards.

### Health data
- Permission-aware writes and incomplete-read handling.
- Improved Huawei archive parsing and stable record processing.
- Export diagnostics for the actual Health Connect writer.
- No simulated device certification or fabricated measurements.

### Nutrition
- Dashboard save lifecycle and journal persistence improvements.
- 126 editable meal presets based on 200 reference foods.
- English and Russian search and recipe support.

### Maintenance
- Shared visual rendering policy and duplicate-import cleanup.
- Local patch artifacts excluded from release commits.
- External reader acceptance requires signed-device verification.

## 2026-12-05 — Date-aware Today, composite meals, export diagnostics

- Today now puts date navigation and direct meal logging before recent workouts and editable record cards. The reference-style palette mapping, card/control sizing and themed dock/rail preserve August colors and existing tabs. Selected-day activity comes from the bounded cached ledger; old historical workout metrics remain best-effort. Current records/trends stay explicitly current.
- A single Material nested-scroll refresh state drives the stretching arrow, displaced content and one spinner; it requests manual sync, and holds through the foreground dashboard read. Static header sync action remains accessible. Existing sync lease, source notices and permission flow remain.
- Added 24 simple bilingual meal presets using the 200 existing USDA reference foods, multi-ingredient totals and exact per-ingredient journal snapshots. Existing custom/legacy entries and privacy boundaries remain.
- Settings now checks six exported activity types with bounded per-type results, provenance/metadata counts and copyable installed-signing-fingerprint report. Local read-back is not proof of corporate import. Health Connect pin remains 1.2.0-alpha06 after official release review.
- Verification: patch preflight/static checks and Codespaces compile/test gates are required before commit. Device and signed-release acceptance remain open; corporate source/logs were not supplied.

## 2026-11-18 — Health Connect recovery, shared themes and offline nutrition

- Deliberate 1.2.0-alpha06 Health Connect pin for August certificate/signature fixes; AAR-required compile SDK 37.0 / AGP 9.1.1 / Gradle 9.3.1 migration with explicit legacy Kotlin/DSL compatibility. Target remains 36; Huawei runtime remains pinned.
- Continuous/raw-step value-sensitive versions, 100-record complete-bundle transactions, whole-cycle provider failure deferral and optional background reading. Read-only export diagnostic added; corporate regression remains unconfirmed without reader evidence.
- Corrected Huawei dashboard daily-step double counting.
- System/Light/Dark theme selection; shared semantic dashboard surfaces; flat cards; restrained navigation; adaptive rail and bounded content.
- 200-source-ID offline USDA food catalog with EN/RU search, portions/macros, custom entries, edit/delete/undo, optional calorie target and Today totals. Legacy journal migration and fail-closed storage behavior.
- Canonical docs renamed to agents.md/context.md. Regression tests and push/PR verification workflow added. See docs/VALIDATION_2026_11.md for verification boundaries.

## 2026-10-16 -- Today redesign from the mockup, four-tab navigation, Workouts tips, local Nutrition journal

One UI sprint in six stages (stages 1 and 2 landed on 2026-10-15, stages 3 to 6 on 2026-10-16), planned in `docs/PRODUCT_ROADMAP.md`; each stage was delivered as its own patch script behind the `:app:compileDebugKotlin` gate. Source: a three-variant mockup (ChatGPT / Claude / Figma Make); the dark-hero layout with one dominant number was chosen because BitLut has no photos. No new Health Connect or Huawei permission, no change to the 7-day window, no advanced-category path (the mockup's heart-rate tile became today's workout time); `SyncWorker`, the lease, retry/backoff and every Huawei/Health Connect read and write path are untouched.

- **Steps hero (2026-10-14, before the stages).** The home screen's steps card became: a label row with a goal-percent pill, the count with its goal ("8 432 / 10 000"), a pill progress bar with the "to go" line, and three stat tiles (distance, calories, today's workout time). Calories and workout minutes were already in the dashboard data but never shown; the calories tile shows a dash, not "0 kcal", when the source gives none. The loading skeleton was made taller to match.
- **Stage 1 -- four tabs.** `MainTab` is Today / Workouts / Nutrition / Settings. The navbar's center Sync button is gone; the dock has four destinations (16dp outer margin, 4dp gaps, labels auto-size from 11sp down to 9sp because "Тренировки" does not fit at 11sp) with two new drawn glyphs (dumbbell, fork and knife). The 5-tap log-viewer trigger on Settings is unchanged. Sync is now a 48dp round Tangerine button (`AugustSyncAction`) in the Today header, next to a round edit-layout button, under a time-of-day greeting (no name: BitLut has no account).
- **Stage 2 -- hero conformance.** The goal pill reads "N% of goal" and is Lime (it was Tangerine, which `AugustColor` reserves for sync and the Settings toggle); the unit chip beside the steps number is gone; the stat tiles are light (Surface) with a Lime icon chip, a bold value and its unit (km / kcal / min), each spoken as one node. Contrast, computed: Ink on Surface 17.72:1, Muted unit text on Surface 4.70:1, Ink icon on the Lime chip 15.74:1, Lime pill text on its 16% fill 9.18:1. Tangerine and Lime icons on a white tile fail 3:1 (2.58:1 and 1.13:1), hence Ink-on-Lime chips.
- **Stage 3 -- header inside the hero.** The greeting row, the edit-layout and sync buttons and the freshness/sync line now sit inside the dark hero card in every state (locked, loading, loaded), so Sync never disappears: `TodayPanelHeader` is passed as a slot into the loaded `StepsHeroCard`, the loading skeleton card and a header-only `TodayHeaderCard` for the locked state. `MinimalHeader` is title-only again (Settings, Workouts, Nutrition). Built as an inset card, not the mockup's full-bleed panel (reasoning in `docs/PRODUCT_ROADMAP.md`).
- **Stage 4 -- Workouts tab.** `WorkoutsScreen`: eight expandable tip cards, bundled and offline (`workout_tip_*` strings, EN + RU). The text is general starter guidance for the owner to review; it uses no health-record data.
- **Stage 5 -- Nutrition tab.** `NutritionScreen` + `NutritionJournalPrefs`: a manual food journal with a daily kcal total, day browsing (backwards only), four meal sections and an add dialog (meal, calories 1 to 9999, optional name). Local-only: one JSON array in a private SharedPreferences file (`bitlut_nutrition_journal`), no new dependency, no network, nothing written to Health Connect, nothing read from Huawei Health, excluded from backup (`allowBackup="false"`), untouched by disconnecting a data source. `agents.md` (product boundary) and `docs/PRIVACY_POLICY.md` were updated for it.
- **Docs.** `CHANGELOG.md`, `SESSION_HANDOFF.md`, `agents.md`, `context.md`, `design.md`, `README.md`, `docs/BACKLOG.md` and `docs/PRODUCT_ROADMAP.md`. README screenshots were not regenerated.
- **Verification status.** Every stage's patch script was reproduced byte-for-byte from a hand-edited mirror, tested for idempotency and for recovery after a failed gate, and the touched Kotlin was parsed with the Kotlin 2.3.21 compiler; none of that is a Gradle build and none of it renders Compose. Not yet seen on a device: the navbar with four labels (and the 9sp fallback on narrow phones), the nav glyph shapes, white stat tiles on the dark hero in the dark theme, the greeting size inside the hero, the 250dp loading skeleton (estimated, not measured) and the Nutrition dialog with the keyboard open.

## 2026-10-08 -- OnePlus 7 Pro field test: adaptive number text, Google Health workouts, source-not-connected notice, honest sync indicator

Four fixes from a real-device test on a OnePlus 7 Pro with Google Health selected as the data source. No new Health Connect or Huawei permission, no change to the 7-day window, no advanced-category path; `SyncWorker`, the lease, retry/backoff and every Huawei read/write path are untouched.

- **Adaptive number text (root cause: character-count font table).** `HeroMetricBlock` and `MinimalMetricCard` picked the font size from the *number of characters* in the value, never from the width actually available. With `maxLines = 1` and soft wrapping on, the space in "7 842" became a legal line break, so larger system text or a narrower screen produced "7...". Both now use `Text(autoSize = TextAutoSize.StepBased(...))` with `softWrap = false` (steps hero 48sp down to 20sp, minimal card 56sp down to 22sp), so the size follows measured width, system font scale, display size and split-screen. The 7-day stat tiles got the same treatment (18sp down to 11sp).
- **Google Health source: workouts.** "Google Health" is the renamed Fitbit app (Play package `com.fitbit.FitbitMobile`, rollout began 2026-05-19) and is a different Health Connect data origin from Google Fit (`com.google.android.apps.fitness`). The dashboard read only the Google Fit origin, which fits steps appearing while workouts recorded in Google Health were filtered out. Workout *sessions* and their per-workout aggregates are now read from both origins (`DataSourcePrefs.selectedWorkoutOriginPackages`, `GoogleHealthManager.selectedWorkoutDataOrigins`); sessions from different origins that overlap by 80% or more of the shorter one are treated as the same workout. Daily totals deliberately still use the single Google Fit origin so two apps are never summed twice. The UI label is now "Google Health"; the enum/storage value stays `google_fit`, so no migration. **Not yet confirmed on a device:** this is the evidence-based cause (verified package mismatch), not a captured log. If the Google source still shows no workouts, `GoogleHealthManager` now logs once per process which origins actually own exercise sessions in Health Connect -- read that line in the in-app log before changing anything else.
- **Source-not-connected notice.** An explicit Sync tap on an unreadable source used to be a silent no-op (`SyncWorker` degrades to `GracefulNoop`). `MainActivity.triggerImmediateSync()` now checks the selected source first; for Huawei that means HMS Core installed, Huawei Health installed and BitLut authorized (all local reads). If not, a top banner (`SourceNoticeBanner`, driven by `SyncUiState.sourceNotice`) slides in under the status bar -- "Data source not connected / Please select it in Settings." (RU: "Источник данных не подключён / Пожалуйста, выберите его в настройках."), opens Settings when tapped and dismisses itself after 5 seconds. Health Connect permission gaps keep their existing permission flow. Automatic syncs (launch/resume) and the sync that follows choosing a source in Settings stay silent.
- **Sync indicator follows the data.** The Summary capsule followed only WorkManager state, so it could vanish while a live Health Connect read was still pending and the numbers then changed seconds later. `DashboardUiState.isRefreshing` now covers every in-flight live `load()`, and the capsule shows while `SyncUiState.isSyncing || DashboardUiState.isRefreshing`. `SyncOrchestrator` refreshes the dashboard *before* reporting completion, and `MainActivity` refreshes it from cache in the same step in which a background sync stops running.
- **Docs.** agents.md's stale "navbar 64dp" line corrected to the verified 56dp (`GlassNavigation.kt`).

## 2026-09-25 -- GUI pass 2 (Apple Health alignment, CJM polish) + dead-code audit

Three-script delivery covering all of `tasks.md`'s Part A (explicit asks),
Part B (opinionated proposals, all six approved and built), and a follow-up
GUI-layer dead-code audit. No Health Connect/Huawei permission, sync-window,
or advanced-category changes anywhere in this pass; `SyncOrchestrator`/
`SyncWorker`/`GoogleHealthManager`/`HuaweiHealthManager`/`AchievementsStore`'s
streak calculation were not touched.

**Part A:**
- Bottom nav bar slimmed 64dp -> 56dp (icon tile, padding, and spacer
  reduced together to avoid repeating the 2026-08-30 clipping regression;
  tap targets verified >=48dp).
- Dropped the redundant "Summary" title on the Today tab (`MinimalHeader`'s
  `title` is now nullable); Settings' own header is unaffected.
- Replaced the "engraved wood plaque" developer signature with a plain
  `palette.secondaryText`-at-40%-alpha line paired with the app version
  (`BuildConfig.VERSION_NAME`) -- also fixed a real bug in the process: the
  old effect used fixed hex values with no light/dark theme variation.
- `STREAK` dropped from `DashboardCardType.DEFAULT_ORDER` (default-off, not
  a full removal) -- the enum entry, both `FinalBitLutShell.kt` `when`
  branches, `StreakCard`, and `AchievementsStore`'s streak math are all
  untouched; anyone with "streak" already in their saved card order keeps it.

**Part B (all six approved):**
- Light, unboxed "Activity"/"Workouts" section labels above consecutive
  same-group dashboard cards -- deliberately does not re-sort cards by
  group, only labels runs as they already appear in the user's own order.
- `MinimalMetricCard`'s icon moved from a trailing 52dp decoration to a
  leading 32dp badge (Apple Health list-row convention); the progress ring
  variant is unchanged.
- Nav bar selected-tab background pill removed entirely (this was actually
  a two-layer pill -- an outer white container plus an inner lime icon
  tile, not the single tile originally assumed) -- selection is now
  tint-only (`AugustColor.Lime`), verified for contrast against the bar's
  near-black background before landing.
- `DashboardLoadingCard`'s spinner+text row replaced with a shimmering
  placeholder shaped like the eventual Hero+metric-card layout;
  `status_syncing` preserved as an accessibility label rather than visible
  text.
- Additive `PullToRefreshBox` on the Today tab's `LazyColumn`, alongside
  (not replacing) the existing nav-bar sync button.
- Extended the pass-1 sentence-case/weight cleanup to the one remaining
  genuine ALL-CAPS+`FontWeight.Black` label found outside Today's original
  scope (`WorkoutRecencyCard`'s label, which was `.uppercase()`'d) -- the
  other 12 `FontWeight.Black` usages in the file are numeric/value displays
  or button/badge text, individually verified as a different pattern and
  intentionally left untouched.

**Part C (dead-code audit, GUI layer only):**
- Removed a dead `androidx.compose.foundation.layout.offset` import in
  `FinalBitLutShell.kt`, orphaned by Part A's own `EngravedSignature`
  rewrite.
- Removed 13 dead `AugustColor` tokens (`Accent`, `AccentDark`,
  `GrowthLime`, `AccentLight`, `SuccessBg`/`Fg`, `WarningBg`/`Fg`,
  `NeutralBg`/`Fg`, `AccentStatusBg`/`Fg`, `GrowthStatusFg`) -- an earlier
  design-system migration's compatibility aliases and semantic-status
  colors, verified to have zero call sites anywhere including
  `BitLutExpressiveTheme.kt`. `DarkPanel`/`DangerBg`/`DangerFg`/
  `GrowthStatusBg` were also flagged by the first-pass sweep but are real
  (`BitLutExpressiveTheme.kt`'s color schemes read all four) and were left
  alone.
- Removed 95 unused string resources (both `values/strings.xml` and
  `values-ru/strings.xml`, parity verified before and after) -- orphaned
  remnants of at least one earlier Today-tab/onboarding screen version that
  predates the current `FinalBitLutShell.kt`, plus the unused template
  `app_name` (the manifest's `android:label` is hardcoded to "BitLut", not
  `@string/app_name`).
- Explicitly did NOT remove `BitLutExpressiveTheme()` (real -- invoked as a
  trailing lambda in `MainActivity.kt`, which a naive text search for
  `BitLutExpressiveTheme(` misses) or any `getValue`/`setValue` imports
  (real -- back `by remember { ... }` property-delegate syntax throughout).
  Both were first-pass false positives, confirmed by manual re-verification
  before this pass concluded anything was actually dead.

## 2026-09-16 (b) -- experiment: English-only fallback workout titles

- **New candidate cause for the open corporate-reader "binder died" investigation** (`docs/BACKLOG.md`): fallback workout titles written to Health Connect -- used only when Huawei supplies no name of its own -- previously came from `HuaweiWorkoutTypeMapper.localizedDisplayName()`, which resolves via the app's active device locale (Russian on a Russian-locale device, English otherwise). Paulo observed the corporate reader's import failures coincide with BitLut's own fallback titles switching from English to Russian text.
- **Added `HuaweiWorkoutTypeMapper.exportDisplayName()`**, which resolves the same `displayNameRes` string table pinned to `Locale.ENGLISH` via `createConfigurationContext`, regardless of device locale. `HuaweiHealthManager.kt` and `HuaweiExportParser.kt` (live sync and archive import, the two Health-Connect-write call sites) now call this instead of `localizedDisplayName()`.
- **`localizedDisplayName()` itself is unchanged** and is not called anywhere in the UI layer -- BitLut's own dashboard display is unaffected by this change either way.
- **This is an experiment, not a confirmed fix.** No corporate-app-side log yet confirms non-Latin `ExerciseSessionRecord.title` text as the actual cause. If a real-device retest with the corporate reader does not resolve the failures, revert by pointing both call sites back at `localizedDisplayName()`.

## 2026-09-16 -- Health Connect downstream change-churn hardening

- Removed the recurring seven-day `StepsRecord` time-range delete. After workout-scoped Steps were added on 2026-08-30, that reconcile deleted and recreated valid workout Steps every ~30 minutes, producing avoidable downstream deletion/upsertion traffic.
- Added stable per-day `clientRecordVersion` state for Huawei daily step totals. Unchanged historical totals no longer appear as fresh Health Connect changes; a real Huawei count correction still advances the version and upserts.
- Health Connect `RemoteException`/binder write failures now abort the remaining provider calls, invalidate the cached client, and defer retry to WorkManager backoff instead of rapidly replaying the full pipeline.
- Workout session bundle contents, IDs, recording method, and metadata were intentionally left unchanged.

## 2026-09-16 -- Health Connect permission recovery and downstream churn reduction

- Removed obsolete `WRITE_TOTAL_CALORIES_BURNED` from the manifest and Huawei export preflight. BitLut stopped writing `TotalCaloriesBurnedRecord` on 2026-09-10, so keeping that unused write grant could turn a lost/stranded permission into a full export no-op. `READ_TOTAL_CALORIES_BURNED` remains for the Google Fit dashboard source.
- Fixed Health Connect permission-cache recovery: `SecurityException`/empty and stale-fallback snapshots are no longer stamped as fresh for 30 seconds. Only a successful provider permission read refreshes the cache.
- Persist exact missing selected-source Health Connect permissions in `SyncDiagnosticLog` instead of logging only a generic no-op.
- Reduced unnecessary downstream change churn: workout `clientRecordVersion` no longer changes when dashboard-only total-calorie/elevation values change after those record types were removed from the workout bundle.
- Updated stale Codespaces guidance: local patch verification is structural/XML/locale checks plus `:app:compileDebugKotlin` only; full assemble/lint remains in GitHub Actions.

## 2026-09-10 (b) -- workout Health Connect payload reduced (elevation, calories removed)

- **Corporate wellness app sync failures reported** (late August/early
  September 2026): "binder died" and rate-limit errors after roughly two
  minutes when the corporate app tries to sync from Health Connect. No
  corporate-app-side timestamped log exists yet to confirm correlation
  with BitLut's own sync activity -- tracked as an open investigation in
  `docs/BACKLOG.md`.
- **As a direct, requested response, reduced the per-workout Health
  Connect payload.** `writeActivitySessionsBatch()` (`GoogleHealthManager.kt`)
  no longer bundles `ElevationGainedRecord` or `TotalCaloriesBurnedRecord`
  with a workout -- only `ExerciseSessionRecord` (which carries duration
  via its own start/end time), `DistanceRecord`, and `StepsRecord` remain.
  `sessionSubMetricsFor()`'s per-exercise-type table and the
  `SessionSubMetric` enum were updated to match (ELEVATION case removed
  entirely). The now-orphaned `estimatedTotalCaloriesKcal()` wrapper in
  `GoogleHealthManager.kt` was removed (verified zero remaining callers);
  the underlying `WorkoutCalorieEstimator` utility is untouched and still
  backs BitLut's own dashboard calorie display directly.
- **This is a targeted volume reduction, not a confirmed fix** for the
  corporate app's errors -- documented as such in `sync.md` sections 4.7
  and 4.11, and `docs/HEALTH_DATA_PERMISSION_MATRIX.md`. Both database
  investigation avenues were checked before landing on this change:
  `replaceRecords()` already uses `insertRecords` as a stable-ID upsert,
  not Google's documented delete-and-reinsert anti-pattern, and both the
  session-scoped and continuous-metric write paths already use
  fingerprint/version-stable `clientRecordVersion`s that shouldn't
  generate Health Connect changelog noise on unchanged data -- so the
  payload-size angle (large `insertRecords` transactions, consistent with
  a "binder died" `TransactionTooLargeException`-style failure) was judged
  the more actionable lever pending real correlated evidence.
- **Neither BitLut's own dashboard is affected.** Hiking/biking elevation
  and workout calories are still shown on BitLut's workout cards
  (`workoutMetricDisplays()` in `FinalBitLutShell.kt`), computed from the
  live Huawei snapshot each sync -- this was already independent of what
  gets written to Health Connect, confirmed before making this change.
  Only third-party readers (the corporate app, or any other Health
  Connect client) lose access to these two fields per workout going
  forward.
- `docs/HEALTH_DATA_PERMISSION_MATRIX.md` corrected to reflect the
  Health-Connect-write removal for the calorie estimate; `sync.md`
  sections 4.7 and 4.11 rewritten with the full before/after and the
  explicit "not a confirmed fix" caveat; `docs/BACKLOG.md` updated with
  the open investigation item.

## 2026-09-10 -- Android 12+ battery-optimization hint, periodic-sync reliability, DRY/YAGNI pass

- **Root-caused a "sync got worse" report as NOT a code regression.**
  Diffed two repomix exports taken before and after Paulo's own manual
  code changes: `app/` source was byte-identical across both, and the
  2026-09-02/03 documentation patches that predated this report only ever
  touched `.md` files (confirmed against their own file lists) -- neither
  could have caused a behavior change. Real cause, from a real-device
  diagnostic log (Xiaomi M2102K1G, Android 13/MIUI): a ~5.2 hour gap where
  the 30-minute periodic background sync never ran, only catching up once
  the app was opened manually -- MIUI/HyperOS force-stopping the app
  process, the same class of issue as Huawei EMUI's "Protected Apps"
  behavior.
- **`SyncApplication.onCreate()` now schedules the periodic sync and
  evening reminder**, moved from `MainActivity.onCreate()`, so
  BitLut's own idempotent scheduling call (`ExistingPeriodicWorkPolicy.KEEP`
  plus a one-time migration flag, both already idempotent) runs on every
  process start, not only when a person opens the app. Deliberately does
  **not** add a custom `BOOT_COMPLETED` receiver -- verified WorkManager's
  own `RescheduleReceiver`/`ForceStopRunnable` already handle reboot and
  force-stop recovery internally; a custom receiver would be redundant
  (YAGNI).
- **New Android 12+ (API 31) `BatteryOptimizationCard` in Settings**
  (`BatteryOptimizationHelper.kt`), shown when the OS reports BitLut is
  not exempt from battery optimization. Opens the general "ignore battery
  optimizations" settings list (`ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS`)
  rather than the direct one-tap exemption dialog, which needs an extra
  manifest permission meant for apps whose core function requires it
  (VPNs, alarm clocks) -- not best-effort background sync like BitLut's.
  No new manifest permission added. Re-evaluated on every `onResume()` so
  the card disappears immediately once the person grants the exemption.
- **Code-quality pass (DRY/SOLID/KISS/YAGNI), requested in the same
  sprint.** Consolidated `GoogleHealthManager`'s four near-identical
  `write*Batch` functions into a single `writeContinuousMetricBatch()`
  helper. Consolidated `FinalBitLutShell.kt`'s `PrimaryButton`/
  `SecondaryButton` around a shared `PillActionButton` core (both keep
  their existing call signatures). Removed `WorkoutFilterPrefs`'
  `setMinDurationMinutes()`/`setExcludedExerciseTypes()`/
  `MIN_DURATION_PRESETS_MINUTES` -- zero callers anywhere in the codebase
  (verified by exact-name grep, not a heuristic), leftover from a Settings
  UI that was removed; Paulo's explicit call to delete rather than keep
  for later. `FinalBitLutShell.kt`'s size (~2500 lines, 41 composables)
  was noted as a Single-Responsibility observation but deliberately not
  acted on -- a real refactor without a real compiler available to verify
  it was judged not worth the regression risk. A first-pass automated
  unused-import regex sweep was run and discarded as unreliable (it
  flagged obviously-used symbols like `ComponentActivity`); none of its
  findings were acted on.
- Delivered as `patch_battery_sync_reliability_2026_09_10_v1.py`. This
  changelog entry was added retroactively (2026-09-10, same day, later
  patch) -- the original patch was code/strings-only and didn't touch any
  `.md` doc.

## 2026-09-11 -- lint/compiler cleanup after Android 16 migration

- Fixed all five release-lint blockers reported after the API 36.1 migration. Compose-facing locale reads now come from observable `LocalConfiguration` rather than `Locale.getDefault()`, including UI number/date formatters.
- Removed the explicit compiler warnings surfaced by the same run where safe and behavior-preserving: AutoMirrored directional icons, Lifecycle Observer parameter naming, deprecated Compose clipboard access, the Kotlin annotation target warning in the widget, and redundant deprecated system-bar color writes.
- `ComponentActivity.enableEdgeToEdge()` is now the sole system-bar styling owner, matching current Android guidance and Activity 1.13 behavior.
- Release CI now runs dependency metadata validation, then lint, then APK assembly/signing as separate gates and always uploads the lint report for diagnosis.

## 2026-09-11 -- Android 16 production modernization sprint

- Raised the production Android baseline to `compileSdk 36.1` / `targetSdk 36` with AGP `8.13.2`, Gradle `8.13`, Kotlin/Compose compiler plugin `2.3.21`, and AppGallery Connect plugin `1.9.6.300`. JDK stays on 17, the required/default AGP 8.13 runtime.
- Restored stable `androidx.health.connect:connect-client:1.1.0` now that its API/AGP metadata requirements are satisfied by the whole toolchain instead of bypassed in isolation. The 2026-09-11 overlap/permission/workout-bundle hardening remains unchanged.
- Production AndroidX lane after the first GitHub Actions AAR gate: Compose BOM `2026.06.01` (Compose 1.11.4 line), Core `1.18.0`, Activity `1.13.0`, Lifecycle `2.10.0`, AppCompat `1.8.0`, Glance `1.2.0`, WorkManager `2.11.2`, and coroutines `1.11.0`. The newer Compose 1.12 / Core 1.19 / Lifecycle 2.11 lines require API 37 and AGP 9.1+, so they are deliberately excluded from the Huawei-safe AGP 8.13 production lane. Preview/alpha/RC dependencies are not used.
- Kept `com.huawei.hms:health:6.11.0.303` deliberately: it is the repository-proven Android device-side Health Kit artifact and no newer device-side Maven coordinate was authoritatively verified during this sprint. Huawei cloud/HarmonyOS release numbers must not be substituted for the Android artifact.
- AGP 9.x / Kotlin 2.4.x are deliberately outside this production sprint. They require AGP 9's built-in Kotlin migration and a newer R8 line, while Huawei's current AGConnect Android integration documentation still describes the classic Android/Kotlin plugin model and does not establish AGP 9 compatibility. `8.13.2 + Kotlin 2.3.21` is therefore the newest stable classic lane with explicit Android compatibility and materially lower AppGallery risk.
- Modernized the GitHub release workflow to checkout v7, setup-java v6, setup-android v4, upload-artifact v7, deterministic Android 16 QPR2 / API 36.1 SDK installation, Gradle caching, and `lintRelease` before packaging/signing. The existing proven AppGallery APK signing path is unchanged.

## 2026-09-11 -- AppGallery build compatibility correction

- Restored `androidx.health.connect:connect-client:1.1.0-alpha12` after the stable `1.1.0` AAR failed the repository's validated Huawei build profile: stable `1.1.0` requires `compileSdk 36` and Android Gradle Plugin `8.9.1+`, while BitLut remains on `compileSdk/targetSdk 35`, AGP `8.7.3`, Gradle `8.9`, and AppGallery Connect plugin `1.9.1.300`.
- This is an intentional Huawei/AppGallery compatibility pin, not a rollback of the 2026-09-11 synchronization hardening. Overlap normalization, role-specific Health Connect permissions, stable workout IDs/bundles, WorkManager `RUNNING` semantics, and the August GUI fixes remain unchanged.
- Do not raise Android API/AGP levels only to satisfy Health Connect while the Huawei toolchain is the primary release path. Re-evaluate the stack as one tested migration when Huawei/AGConnect compatibility and a concrete product need justify it.

## 2026-09-11 -- Health Connect reliability + August GUI hardening

- Moved the production Health Connect client from `1.1.0-alpha12` to stable `1.1.0`.
- Hardened workout interoperability against overlapping Huawei sessions: exact duplicates prefer the richer session; remaining overlaps keep the richer source session without clipping/fabricating timestamps, and log the dropped overlap. Session + calorie + scoped sub-metric bundle semantics and write ordering remain unchanged.
- Decoupled selected-source sync permissions from dashboard permissions: Huawei export requires Health Connect writes; Google Fit dashboard refresh requires reads; full connection/onboarding status still reports the complete requested set.
- Fixed the WorkManager activity signal: only `RUNNING` is an active background sync. Periodic `ENQUEUED`/`BLOCKED` work no longer causes a false persistent syncing state.
- Reworked Today header metadata into one stable-height crossfade row. Tangerine remains the active spinner; syncing copy uses semantic foreground and light-theme metadata uses InkSoft so small status text stays readable.
- Fixed Primary/Secondary button focus rings to observe the Material Button's real interaction source, added selected semantics to bottom-nav tabs, localized the diagnostic viewer, and restored stronger dark surface hierarchy with a Navy canvas behind DarkPanel cards.
- September 2026 investigation: Google Health 5.05 introduced a Health Connect permission/connection regression and 5.07 (rolling from 2026-08-28) shipped the fix. No September Health Connect write-schema break was found. Current Android guidance also explicitly warns against overlapping workout sessions and documents user-controlled Activity source priority for aggregate reads; both are now reflected in code/docs.

## 2026-09-03 -- scaling roadmap: 100-user cap, calorie scope gap

- **New `docs/SCALING_ROADMAP.md`**, the durable reference for lifting the
  Huawei Health Kit 100-user test-phase cap (the current top-priority
  goal) and for the one Basic-tier scope BitLut hasn't requested yet.
  Researched against Huawei's current (2026) developer documentation;
  sources linked in the doc itself.
- **Key finding: the 100-user cap and the data-scope tier are separate
  gates.** Lifting the cap is Huawei's "Applying for Verification" step --
  individual account, no new scopes, no cost beyond developer time, ~15
  working day review. It does not require Enterprise status.
- **Key finding: `HEALTHKIT_CALORIES_READ` has never been requested.**
  BitLut's scope array (`HuaweiHealthManager.kt`) is Step/Distance/
  Activity/ActivityRecord/HistoryWeek only. Calories are a separate OAuth
  scope, not a field bundled into those five. Huawei's own documentation
  places calories (and separately, height/weight) in the unrestricted,
  quickly-approved Basic-tier bucket -- distinct from the manually-reviewed
  bucket (heart rate, blood pressure, blood glucose, SpO2) and the
  individual-developer-closed Advanced bucket (sleep, stress). This is
  reachable without an Enterprise account.
- **Correction: `sync.md` section 4.11 and
  `docs/HEALTH_DATA_PERMISSION_MATRIX.md` previously described Huawei
  `activeCalories`/`ActiveCaloriesBurnedRecord` as permanently blocked**,
  conflating it with the genuinely permanent Advanced-tier ceiling
  (sleep/heart rate/SpO2/stress). `sync.md` section 3.2 itself already
  correctly listed active calories as part of the individual-developer-
  reachable activity tier -- the 50005 error is fully explained by the
  scope never having been requested, not by a platform-level block. Both
  documents corrected; the MET-formula estimate (`WorkoutCalorieEstimator`)
  remains in place and in use until/unless the real scope is requested and
  approved. No code changed -- both existing call sites already prefer
  real Huawei data over the estimate via a plain `?:` fallback, so adding
  the scope later needs no restructuring.
- `docs/BACKLOG.md`, `context.md`, `agents.md`, and `SESSION_HANDOFF.md`
  updated with pointers to `docs/SCALING_ROADMAP.md` and the two action
  items (Verification submission, calorie-scope request) as current
  highest priority.
- Explicitly not recommended: `HEALTHKIT_HEIGHTWEIGHT_READ` (also
  Basic-tier/quickly-approved, but BitLut has no feature that would use
  it) and anything in the Advanced tier (still permanently closed to
  individual developers; the only path is incorporating an enterprise
  entity with >= CNY 5,000,000 paid-up capital, out of scope for this
  project).

## 2026-09-02 -- documentation sync pass, repo root cleanup

- **Corporate wellness app status corrected across all docs.** `sync.md`
  (2026-08-31) already recorded that the corporate wellness app reliably
  imports and accepts BitLut-synced workouts once the session-scoped
  Distance/Steps/Elevation sub-metric write landed, but `agents.md`,
  `context.md`, `SESSION_HANDOFF.md`, `docs/BACKLOG.md`, and `README.md`
  had not been updated to match and still described this as an open,
  unresolved investigation. All five now point to `sync.md` section 4.6 as
  the resolved explanation; no code change, documentation only.
- `agents.md`'s "Current baseline" header was still dated 2026-08-29, a day
  behind its own already-current content plus the 2026-08-31 work recorded
  everywhere else (navbar rebuild, session-scoped workout sub-metrics,
  sync-activity signal, midnight-cache guard). Updated the header and added
  the two missing baseline bullets so the file matches its own sibling docs.
- `design.md` described only the Navy/Lime/Tangerine/Purple palette names;
  `AugustTokens.kt` is the actual source of truth and additionally uses
  Ink/Canvas/Surface as the core neutral-role names (Navy is a same-color
  alias for Ink in its architectural/navigation role). Doc now names both
  so it doesn't read as a mismatch against the real token file.
- `README.md` translated from Russian to English for parity with every
  other project doc, and its corporate-app section corrected to match.
- Removed `patch_localize_exercise_titles_v1.py` and
  `patch_security_audit_cleanup_v1.py` from the repo root -- both verified
  already fully applied in source (localized fallback workout titles;
  removal of the dead Huawei OAuth-style client secret, dead activity-
  session constants, and duplicated manifest comments) -- per the standing
  "repo root stays clean between sessions" rule.

## 2026-08-31 -- navbar rebuild, workout Health Connect sub-records, Syncing indicator + midnight-cache fixes

- **Navbar rebuild.** The 2026-08-29 (b) resize had shrunk `AugustDestination`'s
  fixed *height* (58->46dp) to make Today/Settings read as secondary next to
  Refresh, but a `Row.weight(1f)` child's height has nothing to do with
  relative prominence -- only width does -- and 46dp was too short for a
  24dp icon + spacer + 10sp label to lay out without clipping (confirmed
  real-device report: labels invisible). Fix: every navbar control now
  shares one common height (64dp); Refresh reads as primary via width
  (84dp pill) instead of height. Both destination buttons remain identical
  to each other.
- **"Syncing..." layout jump fixed.** `AnimatedVisibility(fadeIn/fadeOut)`
  collapsed the status line's layout height to zero the instant it became
  invisible, yanking the subtitle text upward when a sync finished. Fixed
  by keeping the line's `Column` always present at a fixed reserved height
  and animating only `alpha` via `graphicsLayer`.
- **Walking-steps undercount: diagnostics only, not yet fixed.** The
  2026-08-29 (c) sum-across-points fix is confirmed correct for what it
  does, but a real-device log still shows some walking activities summing
  to zero/low steps from Huawei's own `ActivitySummary.dataSummary` (see
  "Steps: still under investigation" below for the follow-up evidence).
  Added per-point diagnostic logging (type name + every field name/value,
  matched or not) plus a final match-count summary log, so the real cause
  can be found from evidence instead of a third blind guess. Zero
  behavior change.
- **Workout session-scoped Health Connect records (real interoperability
  fix).** `session.distanceMeters`/`steps`/`elevationMeters` were computed
  correctly by `HuaweiHealthManager` but only ever used for BitLut's own
  dashboard display -- never written to Health Connect as records scoped
  to the workout's own time window. Per Health Connect's documented
  pattern (a session's own metrics are read back by querying
  Distance/Steps/Elevation records over the *same time range* as the
  exercise session -- there is no explicit link), any third-party reader
  had nothing trustworthy to find for a workout's own distance/steps/
  elevation: only the separate, coarser background daily aggregate
  existed in that window, and its sample windows are already documented
  below as not lining up cleanly with an exact workout interval. Fixed:
  `writeActivitySessionsBatch()` now bundles `DistanceRecord`,
  `StepsRecord`, `ElevationGainedRecord` (plus a forward-compatible
  `ActiveCaloriesBurnedRecord`, currently always null in practice) into
  the same `insertRecords` call as the exercise session, scoped to its
  exact interval -- but only for exercise types that can plausibly
  produce each metric (new `sessionSubMetricsFor()`, mirroring
  `workoutMetricDisplays()`'s existing per-type contract exactly, so
  strength/weightlifting/HIIT/yoga/pilates never get a fabricated
  distance or step count). Applies to every workout regardless of source
  (live sync and archive import share this one write path). No new
  Health Connect permissions required.
- **"Syncing..." indicator never appeared (real device log, not a
  guess).** Root cause: `SyncUiState.isSyncing` was wired only to
  `SyncViewModel.markSyncStarted()`/`markSyncCompleted()`, called only
  from `MainActivity`'s two UI-triggered sync paths (manual refresh,
  auto-sync-on-launch). `SyncWorker` -- whether running as the periodic
  30-minute job or a one-time manual job -- is a plain `CoroutineWorker`
  with no path to that flag. The supplied log showed the periodic
  background worker winning the sync-run lease race and doing the real
  ~10-second sync, while the UI-triggered attempt lost the race and its
  own started->completed pair collapsed to under a second -- too fast to
  ever render. Fixed with a new `HuaweiConfig.SYNC_ACTIVITY_TAG`, applied
  only to `SyncWorker`'s two enqueue sites (not the unrelated
  `EveningReminderWorker`, which shares the older generic
  `SYNC_WORKER_TAG`). `MainActivity` now observes
  `WorkManager.getWorkInfosByTagLiveData(SYNC_ACTIVITY_TAG)` and feeds
  "any tagged work RUNNING/ENQUEUED/BLOCKED" into a new
  `SyncViewModel.setBackgroundSyncActive()`. `SyncUiState.isSyncing` is
  now a computed property: `isUiTriggeredSyncing || isBackgroundSyncActive`.
- **Yesterday's steps flashed before clearing at midnight (real device
  log).** `DashboardViewModel.buildInitialState()` already zeroed daily
  totals when the on-disk cache predates today (2026-08-26 fix), but
  `refreshFromCache()` -- called both on a sync's own completion and on
  `SyncOrchestrator`'s lease-collision retry timer (8s/12s after the
  *deferred* sync's own result, independent of when the *winning* sync's
  cache write actually lands) -- applied the cached snapshot
  unconditionally. The retry can read the on-disk cache in the narrow
  window before the winning sync's fresh write for the new day lands,
  re-applying yesterday's still-cached real numbers over the
  correctly-zeroed initial state. Fixed by extracting the zeroing logic
  into a shared `zeroedDailyTotals()` helper and applying the identical
  cache-predates-today check in `refreshFromCache()`.
- Delivered as `patch_navbar_rebuild_sync_status_steps_diag_v1.py`,
  `patch_workout_session_scoped_metrics_v1.py`, and
  `patch_sync_activity_signal_and_midnight_cache_v1.py`; all removed
  after verification per standing process.

## 2026-08-30 -- repo cleanup, handoff consolidation

- Removed six verified/committed one-off patch scripts from the repo
  root (`patch_navbar_resize_v1.py`, `patch_sync_status_indicator_v1.py`,
  `patch_navbar_sync_status_docs_v1.py`,
  `patch_huawei_workout_summary_sum_v1.py`,
  `patch_settings_engraved_signature_v1.py`,
  `patch_sync_status_wording_and_docs_v1.py`) and the `.bitlut_patch_backup/`
  directory, per standing process (delivery artifacts are not kept once
  their changes are committed).
- Consolidated `SESSION_HANDOFF.md`'s "UI decisions" section: the three
  same-day dated sub-entries from 2026-08-29 (b)/(c) are now described as
  current state rather than a changelog-style trail (that history already
  lives here). Moved the Huawei per-activity summary-sum fact into
  "Workout import and Health Connect" where it technically belongs.
  Added the delivered-script list for (b) and (c), and a guardrail note
  that a patch script or backup file sitting in the repo root is stale
  debris, not pending work.
- Fixed a stale line in `context.md`'s "UI baseline" that still said
  "Updating..." after the wording was tightened to "Syncing..." in the
  previous sprint's `strings.xml` change (the docs patch for that sprint
  updated `SESSION_HANDOFF.md`/`CHANGELOG.md` but missed `context.md`).
  Also added the Settings signature and Huawei summary-sum facts that
  were likewise missing from `context.md`.

## 2026-08-29 (c) -- Huawei workout summary fix, Settings signature, wording pass

- Fixed a confirmed real-device bug: a walking workout showed a correct
  2.5 km distance but only 250 steps. Root cause: Huawei splits
  steps/calories/elevation across multiple sample points per activity,
  and `HuaweiHealthManager.readActivityRecordSummary()` kept only the
  first matching point instead of summing them (distance already summed
  correctly via its existing fallback path, which masked the same bug
  class for that one metric). Steps, calories, and elevation now sum all
  matching points, consistent with distance.
- Settings screen: new wood-carved-style signature at the very bottom
  (`EngravedSignature()`), built from Inter Black + letter-spacing + a
  two-layer engraved-shadow effect (no new font asset added -- see
  agents.md's GMS-free/Downloadable-Fonts constraint). New string
  `settings_signature`, EN + RU.
- Tightened `sync_status_updating` wording for both locales to match
  existing sync terminology: EN "Updating..." -> "Syncing..."; RU
  "Идёт обновление..." -> "Синхронизация...".
- Delivered as `patch_huawei_workout_summary_sum_v1.py`,
  `patch_settings_engraved_signature_v1.py`, and
  `patch_sync_status_wording_and_docs_v1.py`; all removed after
  verification per standing process.

## 2026-08-29 (b) -- bottom navbar resize, animated background-sync status

- Bottom navbar: Today/Settings destination buttons shrunk ~20% (button
  height 58->46dp, icon 21/20->17/16dp, icon tile 30->24dp, tile radius
  12->10dp); center Refresh (sync) button grown ~20% (60->72dp, icon
  28->34dp). Both destination buttons remain identical to each other
  (shared composable, `Modifier.weight(1f)`), preserving symmetry.
- Today screen header: new "Updating..." status line under the existing
  "<source> - <last sync>" text, shown only while a sync is actually in
  flight (`SyncUiState.isSyncing`, already tracked but never rendered
  before this patch). Fades in/out via `AnimatedVisibility` +
  `fadeIn`/`fadeOut` (`AugustMotion.MediumMs` + `StandardEasing`, the same
  tokens already used elsewhere in this file) rather than snapping.
- New string resource `sync_status_updating`, EN + RU, parity preserved
  (255 keys each locale).
- Delivered as `patch_navbar_resize_v1.py` and
  `patch_sync_status_indicator_v1.py`; both removed after verification per
  standing process (one-off delivery scripts are not kept in the repo).

## 2026-08-29 -- workout interoperability hardening, build/lint recovery, UI cleanup

- Corrected Huawei workout IDs and centralized mapping in `HuaweiWorkoutTypeMapper`; non-workout states are filtered.
- Preserved workout type and available metrics in Huawei archive imports.
- Fixed workout distance source: per-session Huawei activity samples win over coarse Health Connect overlap aggregates.
- Health Connect workouts are written as `ACTIVELY_RECORDED`, use Huawei device metadata, deterministic client IDs/versions, and bundle the exercise session with related total calories.
- Dashboard workout metrics are exercise-type aware: pace for walk/run, speed for cycling, pace/100 m for swimming, elevation for hiking, and duration/calories-focused strength cards.
- Repaired the post-hardening Kotlin regressions, restored two live dashboard helpers, fixed Glance `RestrictedApi` usage, and restored EN/RU resource parity. Final verification is `assembleDebug + lintDebug`; lint is not suppressed or baselined.
- Settings remains intentionally minimal: one data-source selector, one grouped action surface, Health Connect settings deep link, and steps goal only.
- UI refinement keeps the August palette but moves to a quieter 2026 content-first surface model: flat outlined cards, restrained hero depth, pill controls, one primary Settings action, larger icon controls and restrained navigation motion.
- Removed dead CSV-export plumbing, legacy `WidgetVisibilityPrefs` dashboard visibility layer, unused non-step goals, and orphan achievement-summary state.
- Removed one-off patch/hotfix/verify delivery scripts after verification.
- Corporate wellness import remains unresolved. Leading evidence points to reader-side Health Connect source-origin allowlisting; BitLut cannot spoof `Metadata.dataOrigin`.

## 2026-08-22 (d) -- dark-mode invisible icons/text, navbar bounce on every button, biking's 4th metric fixed

Fourth patch of the day, on real-device feedback after the dark theme and
Tangerine/navbar work shipped: several elements were still unreadable in
dark mode, and a bike workout card showed "Steps" as its 4th metric, which
made no sense for cycling.

- Root cause for all dark-mode gray text/icons (Last 7 Days card numbers,
  Personal Records trophy/flame icons, workout-type icons on
  WorkoutRecencyCard, several Settings/onboarding icons): `HealthAccent`
  (`activity`/`mind`/`violet`) was a single fixed `AugustColor.InkSoft`
  alias, correct against light mode's white Surface but never made
  theme-aware. Measured against dark mode's NavyRaised card background,
  InkSoft contrasts at ~1.2:1 -- effectively invisible, matching the report
  exactly. `palette.secondaryText` (used for some of the same labels) was
  already correctly theme-aware before this fix and needed no change --
  the bug was entirely in `HealthAccent`.
- `HealthAccent`'s three properties became `@Composable` functions reading
  `isSystemInDarkTheme()` directly (`HealthAccent.activity` ->
  `HealthAccent.activity()`, etc.), resolving to Lime in dark mode
  (~14.5:1 contrast against NavyRaised, contrast-checked) and unchanged
  InkSoft in light mode. All ~43 call sites across ~15 composables were
  converted from property access to function calls in the same patch.
  `BitPalette.light()`/`dark()` -- plain non-composable factory functions
  that previously also read `HealthAccent.activity`/`.mind` -- could not
  follow the same conversion (a non-composable function cannot call a
  `@Composable` one), so each now hardcodes its own already-correct value
  directly instead (InkSoft for `light()`, Lime for `dark()`).
- Navbar: all three buttons' press-release scale animation changed from a
  flat `tween` to a `spring` (`Spring.DampingRatioMediumBouncy`,
  `Spring.StiffnessMedium`), producing a slight overshoot-then-settle "light
  bounce" on release, as requested for every button. The two side
  destination buttons (Today/Settings) also gained a small icon tilt
  (-8 degrees on press, same spring) as their own distinct press flourish,
  echoing but not literally copying the Refresh button's existing -24-degree
  rotation, which is unchanged.
- Biking's 4th workout-card metric: `workoutMetricDisplays()` now takes the
  session's `exerciseType` and swaps Steps for Elevation gain specifically
  for `EXERCISE_TYPE_BIKING` (confirmed choice over Active Calories --
  elevation is more semantically meaningful for cycling despite being, like
  Steps, frequently unpopulated for a given ride; falls back to `--` same as
  every other slot). This re-introduces `workout_stat_elevation_label` /
  `workout_elevation_value` to `strings.xml` (en+ru), correctly removed as
  dead code by the four-metrics patch three days ago -- a deliberate,
  same-project follow-up reversal driven by new product direction, not an
  accidental duplicate of already-completed work. Active Calories is
  untouched: still dropped from the card entirely everywhere else, still
  scope-denied by Huawei independent of exercise type.
- Found and fixed in passing: `scripts/verify_workout_nav_freshness_sprint.py`
  still asserted the retired `AugustColor.LimeActive` string for the navbar
  Refresh button's pressed-fill token -- the Tangerine patch earlier this
  week (see below) changed that token to `AugustColor.TangerineActive` but
  never updated this assertion, which had been silently failing since that
  patch landed. Unrelated to today's five requests; fixed while already in
  this exact file for the elevation-related assertion updates.

## 2026-08-22 (c) -- Steps Hero two-value layout, Tangerine accent, narrower navbar

Third patch of the day. Three independent, confirmed UI changes.

- Steps Hero card: Distance now renders as its own big-number +
  small-"km" block, the same visual weight as Steps, instead of being
  folded into Steps' small trailing unit string ("steps · 0.1 km"). New
  `StepsHeroCard`/`HeroMetricBlock` composables handle this; `MinimalMetricCard`
  itself is untouched and stays in use everywhere else it already appeared
  (Connect Google lock screen, the Distance card inside
  `DashboardOrderedCard`, etc.) -- this is a dedicated Hero-only composable,
  not a generalization of the existing one. The steps-goal progress ring
  moved below both numbers instead of sitting beside them, since two
  big-number blocks plus a ring all competing for one row was too tight
  once Distance became first-class instead of trailing text. Added
  `distance_unit_km` string (en+ru) -- `distance_today_value` bundles the
  number and "km" into one template string, which is exactly why Distance
  couldn't be split into a big number + small unit before this patch.
- New `AugustColor.Tangerine`/`TangerineActive` tokens: replaces Purple as
  the "on/active" signal in exactly two places -- the two Settings toggle
  tracks (`DataSourceToggleRow`, `WidgetVisibilityRow`) and the navbar's
  center Refresh button fill (was Lime). Purple keeps every other existing
  role (focus rings, links, selection detail) untouched, including the
  navbar's own focus-visible ring. `#F28500` is the commonly documented
  "Tangerine" named color (ColorHexa/Wikipedia's canonical value), not any
  single company's brand orange. `TangerineActive` (`#DD7A00`, the Refresh
  button's pressed-state fill) is derived by applying the same relative HSV
  saturation/value shift that produces `LimeActive` from `Lime`, not
  eyeballed. Ink-on-Tangerine clears ~6.9:1 WCAG AA; white-on-Tangerine
  fails at ~2.6:1, so the Refresh icon moved from `LimeInk` to the
  equivalent `Ink`.
- Navbar: outer horizontal margin increased 16.dp -> 24.dp
  (`NAV_BAR_OUTER_HORIZONTAL_MARGIN`) so the two side destination buttons
  shrink and the pill reads narrower -- a deliberately conservative first
  pass, not the ~44.dp a literal "20% narrower" derivation would produce on
  a typical ~400.dp-wide screen, since that number could not be visually
  verified in this environment. The Refresh button itself grew 15%
  (58.dp -> 67.dp, icon 27.dp -> 31.dp) to read as the dominant middle
  action against the now-narrower side buttons.
- Found and fixed in passing: one pre-existing unused import
  (`AugustColor.AugustRadius`) in `GlassNavigation.kt` -- every shape in
  that file uses a raw `RoundedCornerShape(N.dp)` literal, never
  `AugustRadius.*`, verified by grep before removal.

## 2026-08-22 (b) -- August v3 dark theme activated, driven by system appearance

Second patch of the day. `BitPalette.dark()` already existed in
`FinalBitLutShell.kt` but was completely unreachable: the one call site was
hardcoded to `BitPalette.light()`, and two separate verify-script guardrails
explicitly asserted that OS dark mode must NOT be wired up. This was mostly
"finish and activate a dark theme someone already half-built," not a
from-scratch design.

- New `AugustDarkScheme` (`darkColorScheme(...)`) in `BitLutExpressiveTheme.kt`,
  wired to `isSystemInDarkTheme()`; status bar color and icon contrast now
  follow the active scheme. Dark Canvas = Navy, dark Surface = NavyRaised,
  dark Soft = NavySoft -- extending the existing Navy ramp's role rather
  than inventing a second, unrelated dark palette, matching the light
  scheme's own Canvas -> Surface -> Soft elevation relationship, just
  inverted. The source August v3 doc (re-attached this session) has no
  "dark mode" section of its own -- it only specifies Navy as a permanent
  architectural anchor inside an otherwise light-canvas product (a
  different product, a web media tool) -- so this dark theme's actual
  surface mapping is this session's own design decision, not a literal
  doc translation.
- Every reused color pairing checked against real WCAG contrast math before
  reuse, not eyeballed: Surface/DarkSecondaryText/Lime/Ink all clear 7:1+
  against Navy/NavyRaised/NavySoft. `DangerFg` (tuned for white) drops to
  2.62:1 on NavyRaised and was deliberately NOT reused for dark error text;
  `AugustColor`'s pre-existing but previously-unused `DarkErrorContainerFg`
  (`#FFC9C9`) is used instead, clearing 11:1+ against both Navy and
  NavyRaised.
- Confirmed product decisions (not inferred): Lime stays a filled surface
  with Ink text in both modes; the Steps Hero card stays NavyRaised
  unchanged in both modes (`SoftCard`'s `hero` branch in `GlassCards.kt`
  already hardcoded `NavyRaised` independent of `palette`, so it needed no
  change at all).
- Flipped the two verify-script guardrails in
  `scripts/verify_sync_august_v3_recovery.py` that explicitly forbade dark
  mode; added assertions for the new `AugustDarkScheme` content itself.
- Found and fixed in passing: a stale comment in `MainActivity.kt` that
  described an `isSystemInDarkTheme()` call inside `FinalBitLutShell` which
  did not actually exist anywhere in the codebase before this patch; two
  already-broken, unrelated verify-script assertions in
  `scripts/verify_reliability_and_design_sprint.py` (a `sleep =
  HealthAccent.sleep` check referencing a field removed by an earlier
  sleep-feature removal, and a `LightShadowTint` check referencing a symbol
  that no longer exists after `GlassCards.kt`'s phase-2 rewrite); one
  now-dead `glass_cards` file-read variable in that same verify script,
  orphaned by removing its only two checks.

## 2026-08-22 (a) -- workout cards narrowed to four metrics for every exercise type

First patch of the day, prompted by a real-device diagnostic log review.
The log's "last workout shows wrong steps, no distance" turned out to be
confirmed-expected data staleness, not a bug: that workout was more than 7
days old, outside BitLut's continuous per-minute Huawei sync window, and its
`steps=251` figure was a legitimate Health Connect aggregate over a
historical interval with genuinely sparse underlying Huawei source data
(0 distance points, 0 activeCalories, separately scope-denied). No code
path was misbehaving; this matches the project's own "do not reopen the
workout-distance fallback" rule.

- The requested change instead: `workoutMetricDisplays()` rewritten to drop
  Active Calories and Elevation gain from the workout card display
  entirely (not conditionally hidden -- removed as a display contract) for
  ALL exercise types, leaving Duration, Distance, Avg speed, Steps.
  Rationale: Huawei `activeCalories` is frequently scope-denied (50005) and
  elevation is rarely populated for the same reason, so the old six-slot
  layout mostly showed four real values and two permanent dashes.
  `ActivitySessionData.activeCaloriesKcal`/`.elevationMeters` are unchanged
  -- still read/synced for CSV export and daily totals; only this card's
  display was narrowed.
- `WorkoutStatsGrid`'s cap changed from `metrics.take(6)` to `metrics.take(4)`.
- Removed the now-dead `workout_stat_calories_label`/`workout_calories_value`/
  `workout_stat_elevation_label`/`workout_elevation_value` strings (en+ru) --
  nothing referenced them after the display change. (Two of these four were
  re-added three patches later the same day for biking's 4th metric; see
  2026-08-22 (d) above -- a deliberate follow-up, not a mistake undone.)
- Updated `scripts/verify_workout_nav_freshness_sprint.py`, which had
  hard-coded the old six-slot contract as a regression gate; left unpatched
  it would have permanently failed after this legitimate change.

## 2026-07-22 -- partial Huawei scope denial no longer discards the whole sync

Real device log evidence this time: `localHuaweiAuthorized=true`, with
steps (176 points) and distance (232 points) both read and deduplicated
successfully -- the first confirmed real-device authorization success in
this project's history. In the same sync attempt, `activeCalories` alone
failed with `HUAWEI_SCOPE_UNAUTHORIZED` (50005), while steps/distance/
elevation succeeded -- Huawei approves scopes incrementally, and the code
did not handle that.

- Root cause: `HuaweiHealthManager.readSnapshot()` built its
  `HuaweiHealthSnapshot` by evaluating all 6 category reads as constructor
  arguments in one expression. A `SecurityException` from any one of them
  (deliberately re-thrown by `readPointsRaw()`, "propagate to caller") threw
  out of the whole function, discarding every already-successfully-read
  category. `SyncWorker`'s catch block then called
  `huaweiManager.markAppGalleryVerificationRequired()` unconditionally on
  ANY 50005 -- which sets `isAuthorized=false`/`pendingApproval=true` --
  incorrectly resetting a *correctly obtained* authorization state back to
  "not authorized," so every subsequent sync attempt regressed to a full
  graceful no-op without even trying to read data again.
- Fix: `readSnapshot()` now reads each of the 6 categories (steps,
  distance, floors, elevation, activeCalories, activitySessions)
  independently, catching `SecurityException` per category and simply
  skipping that one (same graceful-degradation shape already used for
  floors on SDKs without a floors DataType). Authorization is only treated
  as fully denied -- re-throwing to trigger `SyncWorker`'s existing 50005
  handling exactly as before -- if EVERY category comes back denied with
  zero successes. A partial denial now proceeds normally with whatever
  categories ARE authorized, and no longer touches the persisted
  authorization state at all.
- Updated the stale comment on `readPointsRaw()`'s `SecurityException`
  re-throw (previously said "must propagate to SyncWorker" -- it now
  propagates to `readSnapshot()`, which decides skip-one-category vs.
  fully-unauthorized, not directly to `SyncWorker` for a single-category
  failure).
- Updated agents.md: refreshed "Current status" (first confirmed real
  device auth success; this fix), corrected Gotcha 13's now-stale "working
  theory" framing, added Gotcha 14 documenting the exact bug and fix.

## 2026-07-18 -- Huawei auth failure reasons + retry button (post-AppGallery-rejection)

Triggered by a real AppGallery review rejection: "does not collect to
Huawei Health successfully." The test evidence quoted was BitLut's own
`toast_huawei_pending` string, confirmed via exact text match -- meaning
the reviewer hit the same 50005 wall real devices had shown for weeks, with
no way to tell from that one message which of 5 different HMS failure
codes was actually in play (all 5 triggered the identical toast).

- Added `HuaweiAuthFailureReason` enum (`SCOPE_PENDING_APPROVAL`,
  `PRIVACY_NOT_ACCEPTED`, `CERTIFICATE_MISMATCH`, `INVALID_CONFIGURATION`,
  `UNKNOWN`) to `HealthDataContracts.kt`, plus `lastAuthFailureReason()` on
  `HuaweiHealthReader`.
- `HuaweiHealthManager.handleAuthorizationResult()` now classifies and
  persists the specific reason via a new `classifyFailure()` mapping (HMS
  codes 50005/50011/907135702/6003/907135000 -> the enum above), separately
  from the pre-existing `isAuthorized()`/`isPendingApproval()` booleans.
- Generalized the Settings screen's single 50005-only explanation card
  (`HuaweiPendingApprovalCard`) into `HuaweiAuthIssueCard`, which shows the
  right explanation for whichever of the 5 reasons actually happened --
  previously the other 4 cases showed nothing at all in Settings, just the
  same generic toast.
- Added a "Try connecting again" retry button on the card, shown only for
  `SCOPE_PENDING_APPROVAL` and `PRIVACY_NOT_ACCEPTED` (the two reasons a
  fresh attempt can plausibly fix) -- deliberately not shown for
  `CERTIFICATE_MISMATCH`/`INVALID_CONFIGURATION`, which need an AppGallery
  Connect-side fix first and would just fail the same way again.
- Replaced the old generic `toast_huawei_pending` toast (now dead, deleted)
  with `toast_huawei_failed`, which points to Settings for the specific
  explanation instead of trying to cram reason-specific detail into a
  fleeting Toast.
- Added `huawei_reason_*_title`/`_body` string resources for the 4
  previously-unhandled reasons, plus `huawei_retry_connect`, in both
  `values/strings.xml` and `values-ru/strings.xml`.
- Removed the now-dead `SyncUiState.isHuaweiPendingApproval` boolean field
  (fully superseded by `lastHuaweiAuthFailureReason`, confirmed zero
  remaining reads via grep) and its population in `refreshStatuses()`.

Separately: while this fix was in progress, Huawei approved BitLut's
Health Kit scope application at the app level (App ID 117824685). Device
logs taken immediately after still showed `localHuaweiAuthorized=false`/
50005 -- expected, not a regression, since that's a locally-cached flag
from the last real OAuth attempt, decoupled from the server-side approval
(see agents.md Gotcha 12). The new retry button exists specifically to
make the next required action -- a fresh authorization attempt -- obvious,
since Huawei's approval notification arrives outside the app entirely and
BitLut has no way to detect it on its own.

## 2026-07-16 -- two real-device hotfixes: widget colors, edge-to-edge insets, widget stuck while pending

Two separate real-device reports after the 2026-07-14 sprint below shipped,
each root-caused from device logs/screenshots rather than guessed.

**Widget colors (`Gradle compileDebugKotlin` failure, caught before commit)**
- `ColorProvider(day = Color(...), night = Color(...))` does not exist in
  `glance-appwidget:1.1.1` -- only `ColorProvider(color: Color)` and
  `ColorProvider(resId: Int)` do (see agents.md Gotcha 9). Switched
  `widget/HomeWidget.kt` to resource-qualified colors instead: added
  `widget_card`/`widget_text`/`widget_secondary_text` to both
  `values/colors.xml` (light) and a new `values-night/colors.xml` (dark).

**Edge-to-edge inset regression ("Copy button half covered" in Log Viewer)**
- `PermissionsOnboardingScreen` and `LogViewerScreen` both render as
  siblings of the main `Scaffold`, not through its content slot, so they
  never got the Scaffold's automatic safe-area inset padding -- invisible
  before `enableEdgeToEdge()`, a real visible bug the moment it shipped
  (see agents.md Gotcha 10). Fixed with `.statusBarsPadding()`/
  `.navigationBarsPadding()` on both screens' root `Box`. The 2026-07-14
  sprint's own new `DataScopesScreen` was unaffected -- it renders inside
  `SettingsScreen`, inside the Scaffold's own padding.

**Home screen widget stuck showing nothing while Huawei stayed pending**
- `SyncWorker` only ever called `refreshDashboardCacheAfterWrite()` (the
  function the widget's data ultimately comes from) deep inside the
  Huawei-sync-succeeded branch. While Huawei was pending -- true for weeks
  -- that branch was never reached, so the widget stayed stuck indefinitely
  even though Health Connect could already contain real data from other
  apps regardless of Huawei's state (see agents.md Gotcha 11). Fixed by
  calling the refresh on the `isPendingApproval()` and
  `!localHuaweiAuthorized` graceful-no-op paths too.
- Investigated but deliberately did NOT change: a separately reported
  "sync only works after opening Google Fit first" symptom. Traced
  `DashboardViewModel.load()`'s live `readDashboardSnapshot()` call and
  confirmed it does not depend on Huawei's auth state at all -- with
  Huawei still blocked at the time, BitLut could not have been writing the
  data being seen, so it was very likely coming from another app (Google
  Fit) that may only push to Health Connect when opened. Not a BitLut bug
  as far as the evidence showed; worth re-checking once Huawei sync is
  actually live and BitLut itself is writing on its own schedule.

## 2026-07-14 -- Sprint 2: edge-to-edge/predictive back, trust screen, Huawei pending-approval card, CSV export, home screen widget

Delivered as two scripts: Part 1 (no new Gradle dependency) and Part 2 (the
home screen widget, which adds `androidx.glance:glance-appwidget:1.1.1`),
kept separate specifically so a problem in the higher-risk widget piece
wouldn't block the other four.

**Edge-to-edge + predictive back**
- `MainActivity.onCreate()` now calls `enableEdgeToEdge()` before
  `setContent`. `AndroidManifest.xml`'s `<application>` tag gained
  `android:enableOnBackInvokedCallback="true"` for the predictive back
  gesture. targetSdk stayed at 35 (not bumped to 36) since the current AGP
  version doesn't support compileSdk 36.

**"What data is shared" trust screen**
- New `DataScopesScreen` composable, reachable any time from a link in
  Settings (not a one-time onboarding step) -- lists the actual 5 Huawei
  Health Kit scopes BitLut requests, matching `requestedScopeNames()`
  verbatim in substance, plus a one-line statement that everything goes to
  Google Health Connect on-device and nowhere else. Answers the most common
  complaint pattern in reviews of similar sync apps: "I don't understand
  what's being synced where."

**Huawei pending-approval status card**
- `SyncUiState` gained `isHuaweiPendingApproval`; a new
  `HuaweiPendingApprovalCard` in Settings explains the 50005 wait state in
  plain language instead of a silent no-op degrade, so a new install
  doesn't read "no data" as "broken." (Generalized into
  `HuaweiAuthIssueCard` on 2026-07-18 above -- this card's specific name
  and single-reason scope no longer exist as of that date.)

**CSV export**
- New `util/CsvExporter.kt`: writes daily totals (`GoogleHealthManager.
  readDailyTotals()`, added alongside it, same raw-records-not-aggregate
  pattern as the dashboard) plus recent workouts to a CSV in `cacheDir/
  export/`, handed off via a new `FileProvider` (`res/xml/file_paths.xml`)
  to the system share sheet. Reachable from a link in Settings.

**Home screen widget (Jetpack Glance)**
- New `widget/HomeWidget.kt` + `HomeWidgetReceiver`: one tile, today's
  steps + last-sync time, tap anywhere enqueues the same
  `BackgroundSyncScheduler.enqueueImmediateSync` work request the Settings
  "Sync now" button uses. Reads `DashboardSnapshotCache` only, never Health
  Connect directly, so `provideGlance()` stays cheap. New
  `res/xml/home_widget_info.xml` provider info (2x1 cell, 30-minute
  fallback `updatePeriodMillis`, real refresh driven by `SyncWorker`
  calling `updateAll()` after every successful cache write).

## 2026-07-14 -- full removal sprint: sleep/HR/SpO2/stress + History deleted outright

Follow-up to the 2026-07-10 series. That sprint removed History from the
bottom nav and stubbed sleep/heart-rate/SpO2/stress fields to empty/null,
but deliberately left the underlying code in place, dormant, as minimal-diff
precedent. This sprint changes that precedent for code proven to be
permanently dead (see agents.md Gotcha 8) and deletes it outright instead.

**Sleep / heart-rate / SpO2 / stress -- removed in full**
- `GoogleDashboardSnapshot`, `DashboardUiState`, and `DashboardSnapshotCache`
  no longer carry `sleepHours`, `sleepQualityScore`, `heartRateBpm`,
  `heartRateTodayBars`, `stressScore`, `spo2Percent`, `sleepBars`, or
  `heartRateBars` fields at all -- previously these existed and were just
  hardcoded to `0.0`/`null`/`emptyList()`.
- `HealthAccent.heart` deleted outright (confirmed zero real UI usage --
  only ever referenced by the also-deleted `BitPalette.heart` mapping).
  `HealthAccent.sleep` renamed to `HealthAccent.violet`: it *was* live UI
  (the Manual Sync card's accent color in Settings), just never actually
  representing sleep data, so the color stays and only the misleading name
  goes. `BitPalette.sleep`/`BitPalette.heart` fields deleted (confirmed
  zero reads anywhere, only ever assigned).
- Corrected a stale doc comment above `HealthAccent` describing a "Sleep
  progress ring on Summary" that had not existed in the UI for several
  sprints, and two similarly stale comments in `MinimalSquareTile`/
  `ProgressRingChip` referencing a "Heart/Sleep" 2x2 grid and "Sleep vs the
  8h reference" that describe a design that was never actually shipped.
- Removed 8 dead sleep/heart-rate-named string resources (`bpm`,
  `bpm_unit`, `avg_bpm_7d`, plus 5 History-only strings listed below) from
  both `values/strings.xml` and `values-ru/strings.xml`, confirmed unused
  via a full `R.string.<name>` grep first.

**History -- removed in full, not left dormant**
- Deleted `HistoryScreen`, `HistoryRangeChips`, and `WorkoutTypeCard`
  composables from `FinalBitLutShell.kt` (confirmed unreachable from the
  `MainTab` enum / nav dispatch -- History was already removed from the
  bottom nav in the 2026-07-10 sprint, this just finishes the job).
- Deleted the bar-chart infrastructure that existed solely to feed
  History's chart, once confirmed to have zero other callers: `MetricBar`
  data type, `computeMetricBarRanges`/`bucketsOfEqualSize`/
  `calendarMonthBuckets`, `readStepsBars()`, `readWorkoutSummariesByType()`,
  `MiniSparkline`, `formatBarValueShort()`, `barDateLabel()`. Deleted the
  entire `ui/components/MetricCharts.kt` file (existed only for the now-gone
  `MetricBarChartCard`) and the standalone `MetricBarReflectionTest.kt`
  scratch file (only exercised the now-gone `MetricBar` type).
- Removed the `stepsBars`/`workoutSummaries` fields from
  `GoogleDashboardSnapshot`/`DashboardUiState` and their
  `DashboardSnapshotCache` JSON (de)serialization -- these existed only to
  feed the deleted History chart and per-type workout list.
- Removed `HISTORY_RANGE_OPTIONS`, `DashboardViewModel.onHistoryRangeSelected()`,
  `DashboardUiState.selectedHistoryRangeDays`, and the
  `onHistoryRangeSelected` parameter/wiring through `FinalBitLutShell` and
  `MainActivity`.
- `HealthConnectManager.readDashboardSnapshot()` lost its `daysBack`
  parameter (in the interface, the `GoogleHealthManager` implementation,
  and the `SyncWorker` call site that had hardcoded it to `7` anyway) --
  it was only ever there to plumb History's range-chip selection through,
  and had been fully unused inside the function body since the 2026-07-10
  trim.
- Removed 6 dead History-named string resources (`tab_history`,
  `history_title`, `history_subtitle`, `history_short_title`, `tab_7days`,
  `history_title_final`) plus 3 more that were dead *and* referenced the
  removed screen in their text (`permissions_body`, `onboarding_step5`,
  `connect_google_history_body`) from both locale files, and reworded
  `widget_visibility_section_body` to drop its now-inaccurate "...and in
  history" clause.
- Updated `agents.md` to match: Gotcha 8's "deliberately unused, don't
  clean up reflexively" list no longer includes anything from History
  (only `DashboardWidgetGrid`/`WeeklyComparisonCard`/
  `readWeekOverWeekComparison` remain dormant by that precedent -- unrelated
  to today's change, still awaiting a possible future UI return).

## 2026-07-10 -- sync reliability + UI simplification sprint series

Six days, one continuous thread: get the log-viewer build green, get the
HUAWEI Health Kit application resubmitted cleanly, then chase a sync
freshness bug through five distinct real root causes using actual device
logs rather than guessing. Ends with a fully working, tested sync pipeline
that is simply waiting on HUAWEI's own scope approval to show real data.

**Build fix**
- Added the missing `collectAsStateWithLifecycle` import that broke the
  log-viewer build (the other two reported compiler errors were cascades
  from this one, not separate bugs).

**HUAWEI Health Kit application**
- Diagnosed the "Basic activity management permission and scenario
  description are not provided" rejection: Huawei's Data Usage Scenario
  tab requires a description for every checked scope, matched 1:1 -- ours
  was missing for the already-approved basic scope.
- Confirmed individual developers cannot access HUAWEI's advanced data tier
  (sleep/heart-rate/SpO2/stress) at all, regardless of application quality
  -- dropped those from scope entirely rather than fighting an unwinnable
  approval.
- Drafted the Data Usage / App Info / Self-Check sheet content for the 5
  scopes actually used in code (Step, Distance/ascent/altitude, Activity
  record, Activity, Reading historical data).

**Health-data cleanup**
- Removed 24 unused sleep/heart-rate/SpO2/stress string resources (in both
  `values/strings.xml` and `values-ru/strings.xml`) left over from before
  the activity-only pivot -- confirmed unused via a full grep for
  `R.string.<name>` across every `.kt` file first.
- Fixed a stale README section that falsely described pulse/sleep/SpO2/
  stress as currently-working features; removed 4 stale rows from the
  "supported Health Connect records" table for the same reason.

**History screen removed**
- The unresolved "history bars don't update on range toggle" bug was never
  fully root-caused; the screen was removed from the bottom nav entirely
  instead (2-tab nav: Today, Settings). Its composables/view-model logic
  were left in place, unreachable, not deleted.

**Sync reliability chase (chronological, each one a real fix to a real
regression, found from actual device logs)**
1. Cold launch showed cached data with no auto-refresh -> added an
   automatic Huawei -> Health Connect sync trigger.
2. That trigger only ran once (`onCreate`, once per process) -> moved to
   `onResume()` so every return to the app re-triggers it, not just the
   first one.
3. A lease-collision race meant a no-op "already syncing" result could
   trigger a premature dashboard refresh before the real sync had actually
   finished writing -> `SyncOrchestrator` now checks the completion reason
   and defers follow-up refreshes instead of refreshing immediately on a
   no-op.
4. Concurrent permission checks at cold launch could produce a false
   "permissions missing" flash -> coalesced behind a mutex + 3s cache in
   `GoogleHealthManager`.
5. Root cause of "only fresh after opening Google Fit first":
   `HealthConnectClient.aggregate()` is a provider-side cache that lags
   behind recent writes -> switched steps/distance/calories reads to raw
   `readRecords()` + manual sum, matching the pattern already used
   (correctly) by workout-minutes/active-hours reads.
6. Root cause of "sync got worse, widgets disappear, Connect Health Connect
   flashes": `DashboardViewModel.load()` was making ~16 Health Connect calls
   per invocation, including ~9 for screens/cards removed from the UI
   sprints ago (`stepsBars` alone was one call per day in range) -> trimmed
   to only what's actually rendered, and added a 5-second debounce on
   manual/resume sync triggers. A real device log showed 11+ triggers in 60
   seconds before this fix; confirmed gone after.
7. `DashboardViewModel.load()` was catching its own routine
   `CancellationException` (from cancelling a superseded prior call) as a
   generic error, logging noise and forcing `isLoading=false` on jobs that
   were only ever superseded -> re-throw `CancellationException` before the
   generic catch, matching the guard already used everywhere else in this
   codebase.

Confirmed via a clean final device log: no rate-limit errors, no swallowed
cancellations, no foreground-only read failures. The only remaining blocker
to real data is HUAWEI's own scope approval (`localHuaweiAuthorized=false`,
error 50005) -- not a code issue.

**UI simplification sprint**
- Today screen fixed to exactly 5 widgets matching the actual data scope:
  steps today, workout time, personal records, streak, last imported
  workout. Removed the calories/active-hours mini-grid and the
  week-over-week comparison card from the UI (their code was left dormant,
  see the trimming fix above for why the *data calls* also had to go, not
  just the UI).
- Both remaining screens switched from scrolling `LazyColumn` to a fixed,
  compact `Column`. Settings: connection cards dropped their body/status
  text (title + icon only), Connect/Refresh buttons compacted onto one row
  each. Daily goals moved to the top of Settings, calories dropped from it.
  Widget-visibility toggle section removed entirely -- widget set is fixed
  now, not user-configurable.
- Added a centered, larger (66dp vs 54dp), warm-orange manual refresh
  button to the bottom nav, wired to the same action as Settings' "Sync
  now".
- Fixed the steps-today value font clipping past 10,000 (dynamic font size
  based on formatted string length instead of a fixed 56sp).
