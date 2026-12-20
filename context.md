# BitLut current context


<!-- BITLUT_HEALTH_RECOVERY_V3 -->

## Health recovery V3

Today pins steps first and the private nutrition journal second. The offline calculator contains 200 USDA reference foods and 126 editable meal presets. Dashboard saves use a lifecycle-retained writer and an idempotent request ID. Health Connect exports are permission-aware by category. Independent reader acceptance remains subject to device verification.


Updated: 2026-12-05. Current source is authoritative; older changelog entries describe past states.

BitLut is a free, private, on-device Kotlin/Compose bridge: Huawei Health → BitLut → Android Health Connect → independently authorized readers. It has no backend or account. Package remains `com.openhealth.sync`.

## Current work

- August sync recovery: Health Connect is intentionally pinned to `1.2.0-alpha06` for August certificate/signature fixes, with the AAR-required compile SDK 37.0 / AGP 9.1.1 / Gradle 9.3.1 migration and explicit legacy Kotlin/DSL compatibility switches; Huawei runtime is unchanged. Continuous and imported raw metrics now version source corrections; unchanged values keep their versions. Workouts are packed into bounded transactions without splitting their session/metric bundles. Provider/quota failures abort the cycle and defer to existing WorkManager backoff. Deterministic IDs, recording semantics and the seven-day window remain.
- Optional, feature-gated background-read access supports the existing worker dashboard refresh. Denial cannot block Huawei writes; foreground completion can refresh the dashboard directly. The Settings export check reads at most 100 records per supported written type, six types, for a fixed seven-day window; it reports permission, source, metadata, truncation and APK signer fingerprint.
- The corporate reader’s React Native source/logs are absent. Its regression is **not confirmed resolved**. `docs/HEALTH_CONNECT_RECOVERY.md` separates findings from hypotheses and gives the reader-side checklist and an integration probe.
- Theme: shared Material roles, System/Light/Dark, reference-style pale canvas, 18 dp cards, 16 dp controls, light/dark dock and rail with selected surface, date strip, steps-first dashboard and a single elastic pull-to-sync indicator. Navy/Lime/Tangerine/Purple/Inter remain.
- Nutrition: 200 offline reference foods plus 126 editable composite meal presets, retained USDA source IDs and preparation descriptions, EN/RU search, gram-based calories/protein/fat/carbs, editable ingredient snapshots, custom entries, edit/delete/undo, history and optional user-defined calorie target. Today reads the same journal, including before Health Connect connection. Nothing nutritional is uploaded or exported.

## Build baseline

Android compile SDK 37.0 / target 36 / min 26; AGP 9.1.1; Gradle 9.3.1; Kotlin/Compose plugin 2.3.21; JDK 17. Huawei AGConnect 1.9.6.300, Health Kit 6.11.0.303. Compose BOM 2026.06.01, Core 1.18.0, Activity 1.13.0, Lifecycle 2.10.0, AppCompat 1.8.0, Glance 1.2.0, WorkManager 2.11.2. Health Connect 1.2.0-alpha06 is the sole intentional preview exception.

## Invariants

Read `agents.md` for the workflow. Keep Huawei activity-only scope, real-data rules, workout normalization/helpers, stable IDs, no range deletion of daily Steps, process-wide lease, cache midnight guard and cancellation behavior. Huawei per-session distance wins over coarse aggregates. Calorie estimation remains display-only. The dashboard excludes workout-scoped steps from its daily-step sum because Huawei’s daily total already includes them.

Nutrition retains the original private preference file/key; old calories-only records decode without invented weight/macros. Logged nutrients are snapshots. Corrupt data is never silently erased. The reference catalog is a curated starter selection, not a worldwide popularity ranking.

## Validation boundary

Codespaces: resource/data checks, whitespace/AAR checks and mandatory Kotlin compilation before commit/push. CI: unit tests, AAR metadata, lint and APK build on every push/PR; signed release remains manual. AAR/Kotlin compilation and 10 unit regressions passed in the temporary JDK 17 checkout (omitted binary resources used build-only fixtures). Device acceptance is still required for Huawei auth, screen-off export, Health Connect provider versions, corporate import, live theme changes, keyboard, TalkBack, font scaling and midnight rollover. See `docs/VALIDATION_2026_11.md`.

Huawei scaling/user-cap review and optional calorie-scope approval remain external console tasks in `docs/SCALING_ROADMAP.md`.

## Production V4

The production candidate combines Health Recovery V3 with the shared
NeoGlass presentation layer. The food catalogue contains 200 reference
foods and 126 editable meal presets.

The local maintenance patch is not application source code. Patch
backups and patch scripts must remain outside release artifacts.

A successful JVM test run does not establish external reader acceptance,
release signing, store eligibility or successful production distribution.

## Liquid Glass V5

The current presentation layer adds floating navigation, viewport clipping,
a shared glass backdrop and a localized workout guidance catalogue.

The catalogue has eight categories and 24 general tips. It does not infer
medical conditions or generate Health Connect measurements.

Physical-device scrolling, refresh containment and accessibility remain
explicit release validation gates.
