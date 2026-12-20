<div align="center">

<img src="docs/bitlut-icon.png" alt="BitLut icon" width="112" />

# BitLut

### Local Huawei Health → Health Connect bridge for Android

**Private by design · Huawei-first · Android 16 ready · No backend**

<p>
  <img alt="Android" src="https://img.shields.io/badge/Android-compile%2037.0%20%2F%20target%2036-3DDC84?logo=android&logoColor=white" />
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.3.21-7F52FF?logo=kotlin&logoColor=white" />
  <img alt="Health Connect" src="https://img.shields.io/badge/Health%20Connect-1.2.0--alpha06-4285F4" />
  <img alt="Huawei" src="https://img.shields.io/badge/Huawei-Health%20Kit-E60012?logo=huawei&logoColor=white" />
  <img alt="AppGallery" src="https://img.shields.io/badge/Distribution-AppGallery-E60012" />
</p>

```text
HUAWEI Health  →  BitLut  →  Android Health Connect  →  compatible apps
```

</div>

---

## What BitLut does

BitLut is a local Android bridge that reads supported activity and workout data from **HUAWEI Health** and writes normalized records to **Android Health Connect**.

There is no BitLut account, cloud backend, advertising layer, or server-side health-data storage. Sync logic runs on-device.

<table>
<tr>
<td width="50%" valign="top">

### Activity

- Steps
- Distance
- Floors / elevation gain
- Calories when available
- Active-time related aggregates used by the dashboard

</td>
<td width="50%" valign="top">

### Workouts

- Exercise sessions
- Session-scoped distance
- Session-scoped steps
- Session-scoped active calories
- Huawei device/source metadata

</td>
</tr>
</table>

## Sync architecture

```mermaid
graph LR
    A[HUAWEI Health] -->|HMS Health Kit| B[BitLut]
    B -->|Normalize + deduplicate| C[Sync pipeline]
    C -->|Write permission| D[Health Connect]
    D --> E[Compatible apps]
    C --> F[Dashboard cache]
    F --> G[BitLut UI]
```

The sync path is intentionally conservative:

- Huawei remains the primary source of activity/workout data.
- Workout type normalization is centralized in `HuaweiWorkoutTypeMapper`.
- Non-workout states are filtered before export.
- Overlapping source sessions are normalized by retaining the richer real source record rather than fabricating clipped timestamps.
- Health Connect writes use deterministic record IDs and stable record versions.
- Exercise sessions and related metrics are written as a coherent bundle.
- Export requires Health Connect **write** permission; dashboard reads depend on **read** permission. Losing an unrelated read permission does not block valid background export.

### Workout fidelity

BitLut prefers Huawei's session-scoped workout metrics. It does **not** reconstruct workout distance from coarse daily Health Connect aggregates.

The only approved derived metric is a documented fallback for total workout calories when Huawei does not provide calories for a real workout, used only for BitLut's own dashboard display and not written to Health Connect. The fallback does not extend to distance, steps, elevation, or other metrics.

## Corporate wellness compatibility

Earlier builds were reported to import successfully into a corporate wellness app. Current end-to-end recovery is unverified because that reader’s React Native source and correlated logs were not supplied. Sync failures were reported again in late August/early September 2026; as a targeted response the per-workout payload was reduced on 2026-09-10 (elevation and total-calories removed) -- not yet a confirmed fix.

The important compatibility contract is that real per-workout distance and steps are written inside the workout's actual time window rather than exposed only as daily aggregates. See [`sync.md`](sync.md) for the full data contract and reliability notes.

## Interface

BitLut uses the **August** design system: Navy, Lime, Tangerine, Purple, Inter Variable, System/Light/Dark selection, semantic surfaces, and content-first hierarchy.

Current UI principles:

- quiet 22 dp cards, 18 dp controls and a pale light-theme canvas;
- rounded rectangular controls and comfortable touch targets;
- Lime reserved for the primary action;
- restrained tween motion on interactive controls;
- no decorative bounce on static content;
- theme-aware four-tab dock with a selected-tab surface, and a navigation rail on larger windows;
- four tabs: Today (week/date navigation, direct meal calculator, workouts, records and activity), Workouts (general training tips), Nutrition (200 offline foods, 126 simple meal presets, editable ingredients, gram-based calories/macros, custom entries and a private food log, never uploaded or written to Health Connect) and Settings;
- one elastic pull-to-sync indicator, with the content displaced until sync and the dashboard refresh finish.

Settings groups source/sync actions, the steps goal, appearance, six-category export verification and copyable provenance report and local logs. Nutrition has an optional user-entered calorie target.

## Production stack

<table>
<tr><th align="left">Layer</th><th align="left">Production baseline</th></tr>
<tr><td>Android</td><td>compileSdk 37.0 · targetSdk 36 · minSdk 26</td></tr>
<tr><td>Android Gradle Plugin</td><td>9.1.1</td></tr>
<tr><td>Gradle</td><td>9.3.1</td></tr>
<tr><td>Kotlin / Compose plugin</td><td>2.3.21</td></tr>
<tr><td>Compose BOM</td><td>2026.06.01</td></tr>
<tr><td>AndroidX Core</td><td>1.18.0</td></tr>
<tr><td>Lifecycle</td><td>2.10.0</td></tr>
<tr><td>Health Connect client</td><td>1.2.0-alpha06 (explicit certificate-fix preview exception)</td></tr>
<tr><td>Huawei AGConnect plugin</td><td>1.9.6.300</td></tr>
<tr><td>Huawei Health Kit</td><td>6.11.0.303</td></tr>
<tr><td>JDK</td><td>17</td></tr>
</table>

Health Connect has one intentional preview exception for the August 2026 certificate/signature fixes. Its AAR requires the compile SDK 37.0 / AGP 9.1.1 / Gradle 9.3.1 upgrade. Target SDK remains 36 and Huawei’s runtime stays pinned; official legacy Kotlin/DSL compatibility switches preserve the current AGConnect integration. See [recovery investigation](docs/HEALTH_CONNECT_RECOVERY.md). This is a deliberate Huawei-compatibility migration, requiring real-device and signed-release acceptance.

## Build & verification

> [!IMPORTANT]
> **Codespaces local gate:** run structural checks plus AAR metadata and `:app:compileDebugKotlin`. Do not run `assembleDebug` or `lintDebug` locally; full build/lint remains authoritative in GitHub Actions.

### Codespaces

Use only lightweight checks before committing:

```bash
python3 <patch>.py
git diff --check
git status --short
```

Patch scripts must include their own structural/resource/AAR verification and must be idempotent and fail-closed.

### GitHub Actions

Push/PR verification now runs unit tests, dependency metadata, lint and debug assembly. The separate manual release workflow performs the signed production gate on a clean runner:

```text
AAR metadata compatibility
        ↓
    lintRelease
        ↓
  assembleRelease
        ↓
 signing + APK verification
        ↓
   release artifact
```

Lint reports are uploaded even when lint fails. A release is considered verified only after the GitHub Actions workflow succeeds.

## Repository guide

| Path | Purpose |
| --- | --- |
| `app/src/main/java/com/openhealth/sync/data/` | Huawei / Health Connect data access and sync storage |
| `app/src/main/java/com/openhealth/sync/domain/` | Sync orchestration |
| `app/src/main/java/com/openhealth/sync/ui/` | Compose UI, dashboard, import and sync state |
| `app/src/main/java/com/openhealth/sync/ui/theme/` | August tokens and theme |
| `app/src/main/java/com/openhealth/sync/widget/` | Home-screen widget |
| `sync.md` | Sync contract and reliability rules |
| `design.md` | August UI decisions |
| `context.md` | Long-lived engineering context |
| `SESSION_HANDOFF.md` | Current continuation point for the next coding session |

## Engineering rules

Before changing code, read `agents.md`, `context.md`, `SESSION_HANDOFF.md`, `design.md`, and `sync.md`.

- Preserve working Huawei → Health Connect behavior while changing UI.
- Never suppress lint or create a lint baseline just to make CI green.
- Keep English/Russian string-resource keys in parity.
- Do not infer dead code from a lexical scan alone; search call sites first.
- Keep one-shot patch scripts out of the repository after successful application.
- Prefer small, symptom-based, idempotent patches over broad refactors.
- If historical documentation conflicts with current source plus a successful GitHub Actions run, **current source + green Actions are authoritative**.

---

<div align="center">

**BitLut** · built for reliable local health-data interoperability on Huawei-first Android devices

</div>

<!-- BITLUT_HEALTH_RECOVERY_V3 -->

## Health recovery V3

Current dashboard: steps first, nutrition second, configurable supporting cards. Nutrition includes 200 USDA reference foods and 126 editable meal examples. Health Connect writes use the installed BitLut package and actual granted permissions. The export check distinguishes missing write permissions from local read-back. Destination apps independently decide which sources and record types they accept.

### NeoGlass interface

BitLut uses a shared adaptive glass surface treatment, restrained
pointer hover and finite screen transitions. The dashboard prioritizes
steps and nutrition, with configurable secondary cards.

The nutrition catalogue contains 200 USDA reference products and
126 editable meal presets. Recipe values are estimates for the selected
ingredients and portions.

Production validation: [release checklist](docs/PRODUCTION_CHECKLIST.md).
