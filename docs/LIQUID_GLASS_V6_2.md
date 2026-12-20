# BitLut Liquid Glass V6.2

## Navigation appearance

The floating navigation bar uses the active Material application theme,
rather than the operating system's dark-mode preference.

The glass surface has one translucent gradient and a thin edge.

Standard opacity:

- Light: 0.30–0.41
- Dark: 0.35–0.46

Reduced-performance opacity:

- Light: 0.55–0.64
- Dark: 0.60–0.69

Removed:

- Fixed dark navy navigation surface.
- Elevation shadow beneath the capsule.
- Additional reflective fill.
- Recognized opaque navigation container backgrounds.
- Recognized decorative bottom-bar strips.

Existing dashboard viewport measurements are preserved.

Transparency is implemented using composited colors.
It does not imply live sampling or blurring of underlying content.

## Workouts

The introductory WorkoutGuidanceCard is no longer displayed above
the workout history.

Actual workout records, totals, filters and synchronization remain intact.

## Acceptance checklist

- [ ] Android system dark, BitLut light.
- [ ] Android system light, BitLut dark.
- [ ] Switch BitLut light to dark without restarting.
- [ ] Switch BitLut dark to light without restarting.
- [ ] Switch BitLut to follow the system theme.
- [ ] Verify absence of a rectangular background behind the navbar.
- [ ] Verify absence of a dark shadow inside the glass capsule.
- [ ] Verify active and inactive icon contrast.
- [ ] Verify dashboard automatic refresh containment.
- [ ] Verify manual pull-to-refresh containment.
- [ ] Verify workout history without the introductory tips.
- [ ] Verify Android gesture and three-button navigation.
- [ ] Verify low-power mode.
- [ ] Verify 320 dp display and 200% font scaling.

Compilation and unit tests do not replace physical-device acceptance.
