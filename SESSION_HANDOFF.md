# BitLut session handoff


<!-- BITLUT_HEALTH_RECOVERY_V3 -->

## Health recovery V3

Recovery V3: verify archive ZIP/JSON ingestion, partial write grants, provider interruption, reliable dashboard meal persistence across rotation and restart, system Back, pinned card order, EN/RU recipe search and theme accessibility. Use Settings → Health Connect export check on a signed release, then compare the same time window in the destination app. Local read-back is not proof of third-party ingestion. No release or physical-device acceptance is claimed.


Updated: 2026-12-05. Read `agents.md`, `context.md`, `design.md` and the current section of `sync.md` first.

## Current patch (December 5, 2026)

- Today: localized seven-day selector, date-specific meal editor and cached activity/workout history; current all-time record/trend cards retain their ordering and visibility. Recent-workout cache now keeps the already-read bounded history, enriching only the newest two as before. Historical metrics may be missing and are not invented. Layout preferences are retained.
- Single elastic Material pull-to-sync, static header sync button, content displacement held during actual sync and dashboard read. Theme-aware dock/rail, 18 dp cards and 16 dp controls keep the August brand.
- 126 editable composite meal presets from the existing 200 USDA reference foods, up to 30 distinct ingredients, gram scaling and one journal entry with nutrient snapshots. No new health permissions or cloud storage.
- Six-category export diagnostic: fixed 7-day UTC interval, up to 100 records per type, permission/availability/truncation, source and metadata counts, installed APK signer fingerprint. Copy report is local and cannot prove corporate ingestion. See `docs/HEALTH_CONNECT_RECOVERY.md` for transport and reader acceptance.
- Verification: this patch must pass static checks, `checkDebugAarMetadata`, `compileDebugKotlin` and `testDebugUnitTest` in Codespaces before a normal commit/push. No Android SDK/device build was run in the authoring environment. CI full lint/APK, physical rendering and corporate import are not established. Do not treat the November results below as December test results.

## Historical November delivered source changes

Health Connect certificate-fix client pin plus its AAR-required compile SDK 37.0 / AGP 9.1.1 / Gradle 9.3.1 migration (legacy Kotlin/DSL switches retained for Huawei), value-sensitive continuous/raw-step versions, bounded complete-workout transactions, whole-cycle provider failure deferral, optional background dashboard reads and a foreground-only bounded export diagnostic. Existing workout IDs, recording methods, overlap helpers, seven-day history, scope and lease remain. Huawei daily steps no longer count their own session-scoped duplicates in the dashboard.

Shared Material theme roles replace the fixed dark hero/white-tile behavior; System/Light/Dark choices persist and update content/system-bar contrast. Navigation has restrained tweens, a larger-window rail and bounded content. Four tabs and the brand palette remain.

Nutrition has 200 offline USDA-referenced foods/dishes, EN/RU search, gram scaling, calories/macros, custom entries, editing, delete/undo, historical days, optional user-defined kcal target and a Today card. Legacy journal values survive; unknown macros stay unknown. No nutrition export, network, account or backup.

Canonical documentation names are now `agents.md` and `context.md`. The historical sync document is preserved behind the current recovery section. Review `docs/VALIDATION_2026_11.md` for actual verification evidence and pending device gates.

AAR metadata and Kotlin compilation passed on the final JDK 17 / API 37.0 lane, and 10 unit tests passed. Build-only resource fixtures replaced binaries missing from Repomix; original branding, full lint/APK/release and device behavior remain unverified.

## Continue from evidence

- Run the supplied patch in the real Codespaces checkout. It refuses source drift/unrelated dirt, performs static/AAR checks and Kotlin compilation, commits only intended files, pushes normally, verifies the remote hash and only then deletes itself. Failure preserves it for retry.
- Push/PR CI now runs unit tests, AAR metadata, lint and APK assembly. The signed release remains a separate manual workflow.
- Re-test Huawei authorization, manual/background/screen-off sync and unchanged/corrected workout writes on Android 13 APK and Android 14+ platform providers.
- Compare Settings → Shared workouts with Health Connect itself and a timestamped corporate-reader run. The corporate source/logs are absent: the incident remains open until this succeeds. The TypeScript probe is a reader-team aid, not deployed corporate code.
- Verify live theme changes, both modes, Russian text, narrow phones, large fonts, keyboard, rail and midnight rollover on a real device. No screenshot/device validation is claimed by source inspection.
- Review AppGallery declarations for the expanded local nutrition journal and optional background health reading before the next store release. Do not add biometrics or change Huawei scopes as part of that review.
- Huawei scaling/calorie-scope console tasks remain in `docs/SCALING_ROADMAP.md`.

## Production candidate V4

- Shared NeoGlass card treatment with pointer hover.
- Finite screen entrance transitions.
- Preserve dashboard steps-first and nutrition-second ordering.
- Preserve Health Recovery V3 permissions, stable record identity,
  truthful Health Connect origin and nutrition journal storage.
- Do not switch to built-in Kotlin as part of a visual release.
- Keep Huawei AGConnect and Health Connect dependencies pinned pending
  an independently verified compatibility migration.
- Release assembly and lint remain CI responsibilities.
- Production device validation is recorded in
  `docs/PRODUCTION_CHECKLIST.md`.

## Liquid Glass V5

- Adaptive floating bottom navigation with translucent material.
- Clipping boundaries for recognized scrolling and refresh containers.
- Shared finite motion and screen-light effects.
- Workout guidance: eight categories, 24 localized tips and six JVM tests.
- No Health Connect schema, Huawei scope or nutrition storage migration.
- Device acceptance checklist: `docs/LIQUID_GLASS_V5.md`.

## Development session — Liquid Glass V7.2

Last validated application commit:

`caf3ee39fcd2b981f3fff629f474b68fccdd29cf`

### Completed engineering work

- Premium nutrition catalog and local journal extensions.
- Compact translucent floating navigation.
- Application-theme-aware navigation colors.
- Original tab selection and secret log-viewer callbacks preserved.
- Measured bottom content padding for dashboard and nutrition.
- Removed generic workout guidance header.
- Dedicated searchable street-food catalog.
- Nullable nutrition date compilation issue resolved.
- Existing Huawei and Health Connect application identity preserved.

### Nutrition catalog

- USDA food records: 7793.
- Meal records: 678.
- Shawarma variants: 60.
- Generic burger variants: 45.
- Burger King historical USDA records: 18.

Generic recipes are ingredient-based estimates.
Burger King records use historical US-market USDA SR Legacy
data per 100 g, not guaranteed current local restaurant values.

### Last confirmed automated validation

- Debug AAR metadata check: passed.
- Kotlin debug compilation: passed.
- JVM unit tests: 83 passed.
- Test failures: 0.
- Test errors: 0.
- Application commit pushed and remote SHA verified.
- GitHub Actions startup detected.

Signed production artifacts and downstream application
acceptance have not been independently verified.

### Required device acceptance

- Navigation translucency over scrolling content.
- No rectangular backing outside the navigation capsule.
- Explicit light and dark theme switching.
- Initial automatic refresh and manual pull-to-refresh.
- Last dashboard card visibility and reachability.
- Original secret log-viewer activation.
- Workout screen layout.
- Historical nutrition date persistence.
- Street food search and journal saving.
- Small displays, increased font sizes and accessibility.
- Gesture and three-button Android navigation.

### Remaining priorities

- Confirm actual third-party Health Connect data acceptance.
- Validate signed release workflow and production artifacts.
- Evaluate real backdrop blur on supported Android devices.
- Extend predictive back coverage where appropriate.
- Complete physical device and accessibility testing.
- Review and consolidate obsolete visual implementations
  only after confirming their remaining references.

### Maintenance

Temporary patch scripts and previous installation backups
were removed from the repository working directory and
archived outside the repository.

Do not commit credentials, local.properties, signing keys,
temporary migration scripts or generated build directories.
