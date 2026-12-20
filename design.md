# BitLut design system


<!-- BITLUT_HEALTH_RECOVERY_V3 -->

## Health recovery V3

The dashboard uses a grouped neutral canvas, 22 dp cards, a 26 dp steps hero, category-specific accents, a seven-day activity chart and a themed date selector. Steps precede nutrition; all remaining activity cards can be reordered or hidden. System Back dismisses overlays, leaves secondary screens, returns to Today and resets historical selection or scroll before Android handles root navigation. This is an Android-native health-summary design; an independent December 2026 Apple Health visual specification was not available for verification.


Updated: 2026-12-05. Android/Material adaptation of August; see `docs/GUI_AUDIT_2026_11.md` for findings and acceptance checks.

## Palette and hierarchy

Keep the brand palette and bundled Inter Variable. Exact values remain in `AugustTokens.kt`.

| Role | Light | Dark |
|---|---|---|
| Canvas | Canvas `#F1F1F6` | Navy `#151728` |
| Card / hero | Surface `#FFFFFF` | NavyRaised `#1C1E33` |
| Nested quiet surface | Soft `#F2F3F7` | NavySoft `#24263D` |
| Primary content | Ink `#151728` | Surface `#FFFFFF` |
| Secondary content | InkSoft `#292C3E` | DarkSecondaryText `#B8BDCE` |
| Filled primary action | Lime with Ink | Lime with Ink |
| Text action / field focus | PurpleDark | Lime |
| Sync action | Tangerine with Ink | Tangerine with Ink |
| Navigation surface | Surface | NavyRaised |

`BitLutExpressiveTheme` is the sole theme decision point. `ThemeMode` persists System (default), Light or Dark. `BitPalette.from(MaterialTheme.colorScheme)` adapts existing components; it does not independently sample OS mode. Root surfaces, hero, greeting, values, progress track and stat tiles update immediately. The dock and rail use the selected theme surface and a quiet selected-tab fill.

Lime is a filled brand surface, not small text on a white background. Light Material focus/text roles use the existing PurpleDark. Outlined inputs use contrast-bearing outlines; normal cards keep the quieter decorative border.

## Layout and controls

Cards use 22 dp rounding, heroes 26 dp, 16–20 dp padding and quiet outlines. Main actions use 16 dp rounded rectangles. Keep one dominant metric, clear section hierarchy and generous whitespace. Use readable, scalable type; numbers may fit their measured width with `TextAutoSize`, never a character-count lookup. Avoid truncating data to create symmetry.

Use a minimum 48 dp action target, labelled icon controls, visible focus and standard Material input/radio/chip semantics. Static cards do not animate. Navigation uses short tweens. Pull-to-sync has one elastic arrow and one in-flight spinner; the list remains displaced until sync and foreground dashboard refresh settle. Four destinations remain Today, Workouts, Nutrition, Settings; sync stays in Today’s header. At 600 dp available width the dock becomes a navigation rail. Content is capped at 840 dp and the food editor at 600 dp.

## Screens

- Today: localized date/title, edit and sync actions, seven-day date strip with week navigation, food-intake card with direct calculator, configured workout/record cards, and activity summary. Date selection filters logged meals and available workout history; record and trend cards remain current with an explicit label. Activity history uses the existing cached day ledger, not live queries per tap. Eaten calories and macros have their own card and are not mixed with burned calories. Local nutrition remains accessible without Health Connect permission.
- Nutrition: day navigation, daily kcal/macros and optional target, food list grouped by meal, searchable offline catalog with portion preview, editable multi-ingredient meals, presets, custom entries and editable log rows. Deletion offers Undo. Empty, unavailable catalog, invalid input, incomplete macros and storage failures are explicit states. The editor scrolls above the keyboard and preserves form state across recreation.
- Settings: data-source and sync actions, steps goal, theme selection, bounded activity export check and local log access.
- Workouts: existing offline training tips retain their behavior.

The catalog distinguishes raw/cooked and other preparation details. Values are per 100 g of edible food, scaled to the entered grams. Custom fields are explicitly whole-portion values and do not silently scale when weight changes. No default personal calorie target is prescribed.

## Accessibility, localization and checks

Control and body copy use resources with EN/RU key/format parity; catalog names carry EN/RU labels. Test TalkBack, 320/360 dp phones, 200% fonts, landscape, split screen, large windows, keyboard, both system themes and manual theme overrides. Theme checks must cover loaded, locked, empty and loading dashboard states. Keep existing cache and missing-metric semantics intact.

Reference baseline, reviewed 2026-11-18: [Android accessibility](https://developer.android.com/design/ui/mobile/guides/foundations/accessibility) (scalable text, contrast, semantics and 48 dp targets); [adaptive app quality](https://developer.android.com/docs/quality-guidelines/adaptive-app-quality/tier-2) (window-aware layout, rails and bounded secondary surfaces). Code inspection does not certify visual quality; device acceptance remains required.

## NeoGlass V4

The shared rendering policy lives in `BitLutNeoGlass.kt`.

- Existing readable card backgrounds remain the contrast foundation.
- A cached diagonal wash, translucent rim and soft elevation provide
  depth without capturing or blurring health information.
- Pointer hover uses a finite transition and preserves click semantics.
- Screen arrival uses a short opacity and translation transition.
- No continuously running decorative animations or bitmap snapshots.
- Existing theme selection, accessibility labels and Android Back
  handling remain authoritative.
- Animation must be checked with Android duration scale set to zero.
- Verify 320 dp, split screen, EN/RU, dark mode, TalkBack and 200% text.

Visual effects do not change the Health Connect or nutrition data models.

## Liquid Glass V5

The visual system uses restrained reflected light, a separately composited
floating bottom navigation capsule and clipped scrolling viewports.

Keep adaptive touch targets and existing Android Back behavior. Apply
translucency to surfaces rather than entire UI subtrees. Never blur text,
capture screen pixels or run permanent decorative animation loops.

Workout guidance is an offline, localized educational component.
See `docs/LIQUID_GLASS_V5.md` for device acceptance.
