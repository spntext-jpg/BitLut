# BitLut production acceptance

A source commit is a release candidate, not proof of distribution.

## Build and signing

- [ ] GitHub Actions release assembly succeeds.
- [ ] Release lint succeeds without suppressing new findings.
- [ ] Release APK/AAB uses the approved signing identity.
- [ ] applicationId is com.openhealth.sync.
- [ ] Huawei configuration and signing fingerprint match the deployment.
- [ ] The store accepts the new version code.
- [ ] No patch scripts, backup directories or private keys are packaged.

## Health Connect

- [ ] Install the signed release on a supported Android device.
- [ ] Confirm Huawei and Health Connect grants.
- [ ] Synchronize a real recent workout.
- [ ] Confirm the actual writer origin is com.openhealth.sync.
- [ ] Confirm timestamps, workout type, steps and distance against Huawei.
- [ ] Repeat sync and verify there are no additional duplicate records.
- [ ] Check operation with one optional category denied.
- [ ] Check that unavailable data is not replaced by estimated exports.
- [ ] Confirm local read-back separately from downstream acceptance.
- [ ] Confirm the recipient has its own Health Connect permissions.
- [ ] Verify the recipient supports the actual writer and integration.
- [ ] Check that the recipient does not double-count overlapping records.

## Nutrition

- [ ] Add a meal from the dashboard and reopen the application.
- [ ] Confirm meal date, amount and energy survive process recreation.
- [ ] Check a previous date and a midnight/time-zone transition.
- [ ] Verify the existing journal survives an application upgrade.
- [ ] Check syrniki, sandwiches and egg-based meal presets.
- [ ] Confirm unknown macros remain unknown.

## Interface

- [ ] Steps first, nutrition second.
- [ ] Secondary cards can be reordered and hidden.
- [ ] Back dismisses the active editor or overlay before leaving a tab.
- [ ] Check light/dark theme overrides and system theme.
- [ ] Check pointer hover without losing existing click targets.
- [ ] Check TalkBack, 200% font size, EN/RU and 320 dp.
- [ ] Check split screen, landscape and the software keyboard.
- [ ] Disable Android animations and confirm all screens remain usable.
- [ ] Check scrolling performance on a lower-end physical device.

## Distribution

- [ ] Review CI results for the exact pushed commit.
- [ ] Verify the signed artifact on a real device.
- [ ] Confirm recipient ingestion with timestamp-correlated evidence.
- [ ] Publish through the established release process.
