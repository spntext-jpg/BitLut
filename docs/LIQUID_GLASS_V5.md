# BitLut Liquid Glass V5

## Rendering

The Android-native visual layer uses cached gradients, shaped highlights,
screen-relative reflected light and finite Compose animations.

The navigation capsule has adaptive horizontal margins and an independent
translucent background. Text and navigation icons retain their own opacity.

This is a local rendering implementation, not a platform backdrop blur.
It does not capture surrounding screens or allocate screenshot bitmaps.

## Scrolling and refresh

Scrollable content receives an outer clipping boundary before translation
and entrance effects. Existing nested-scroll and refresh state remain intact.

The navigation reservation and existing system insets must be preserved.

## Workout guidance

The workout screen includes eight selectable educational categories:

- Getting started
- Walking
- Running
- Cycling
- Strength
- Recovery
- Fuel and water
- Mobility

The catalogue provides 24 local tips in English and Russian.

Tips are general educational information. They are not individualized
medical advice, a diagnosis or a calculation based on unavailable health
measurements. They do not modify Health Connect records.

## Physical-device acceptance

- [ ] Pull to refresh from the top of each refreshable screen.
- [ ] Repeat refresh with the final card visible.
- [ ] Verify that content does not escape the viewport.
- [ ] Verify that the final row remains reachable above navigation.
- [ ] Test an empty day and an extensive workout history.
- [ ] Check rapid repeated pulls and cancellation.
- [ ] Verify floating navigation under gesture and three-button navigation.
- [ ] Test landscape and split-screen windows.
- [ ] Check 320 dp, 360 dp, 600 dp and larger screens.
- [ ] Verify English and Russian at 100%, 150% and 200% font scale.
- [ ] Check light theme, dark theme and system theme.
- [ ] Verify TalkBack, pointer hover and keyboard focus.
- [ ] Check disabled system animations.
- [ ] Select all workout guidance categories.
- [ ] Expand and collapse guidance without losing workout history.
- [ ] Confirm the original synchronization and nutrition flows.
- [ ] Run release lint and signed assembly through GitHub Actions.

A successful compilation does not substitute for physical-device visual
testing or independent downstream health-data acceptance.
