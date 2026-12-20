# Compact Liquid Glass V7

## Navigation

- Replaced the visual body of AugustBottomNav.
- Kept the original tab enum and selection callback.
- Capsule height: 52 dp.
- Minimum selection target: 48 dp.
- Light tint alpha: 0.115–0.175.
- Dark tint alpha: 0.145–0.215.
- No opaque Material NavigationBar container.
- No capsule shadow or secondary decorative fill.
- Active MaterialTheme determines appearance.
- Selected indicators are local to their tabs.
- Measured list overlap protects the last scrollable card.
- Android navigation contrast scrim disabled on API 29+.
- Main scrollable lists instrumented: 2.
- Scaffold overlay transformations: 0.

The navigation uses real source-over alpha compositing, not a simulated opaque
background. It does not claim to implement a sampled backdrop blur.

A transparent surface cannot reveal content that is not rendered beneath it.
The layout must therefore be checked on physical devices in addition to JVM
and source-level tests.

## Nutrition

- USDA products: 7793.
- Meals: 678.
- Additional ingredient-based recipes: 174.
- Shawarma recipes: 60.
- Burger recipes: 45.
- Burger King USDA records: 18.
- Burger King burger records: 7.

The new street-food launcher is independent of the previous catalog's search
filters and is shown before the existing premium nutrition launcher.

The editor uses the existing local NutritionJournalPrefs save API and the
selected nutrition date. No Health Connect nutrition permissions are added.

## Data provenance

Source: USDA FoodData Central SR Legacy.

Dataset URL: https://fdc.nal.usda.gov/fdc-datasets/FoodData_Central_sr_legacy_food_csv_2018-04.zip

Downloaded archive SHA-256:

`b80817294b8850530aaedf2e515c02593b1824f763a0ff356e5c2081643e6fd0`

The checksum records the downloaded archive used for generation. It is not an
independent authenticity signature.

Burger King entries are historical US-market records from USDA SR Legacy.
They are labelled per 100 g. They must not be interpreted as current official
Russian, European, or other local restaurant-menu nutrition information.
No unknown serving weights are manufactured.

Restaurant-style generic recipes are calculated from ingredient weights.
Their values are estimates, not laboratory analyses or exact branded meals.
Cooked yield, absorbed oil and restaurant-specific formulation may vary.

## Required physical acceptance

- 320 / 360 / 411 / 600 dp screens.
- Font scales 100%, 130%, 150%, 200%.
- Dark application while Android is light.
- Light application while Android is dark.
- Theme switching while navigation is visible.
- Three-button and gesture navigation.
- Initial automatic refresh and manual pull-to-refresh.
- Last activity card completely reachable by scrolling.
- Visible moving content behind the navigation capsule.
- No opaque rectangular plate outside the capsule.
- Nutrition search: шаурма, шаверма, бургер, Бургер Кинг, Воппер.
- Editing grams and selecting each meal category.
- Saving on today's date and a historical date.
- Process recreation, rotation, keyboard and TalkBack.
- Confirm existing journal records survive the migration unchanged.

Automated checks do not substitute for device acceptance.

## V7.1 navigation callback recovery

The navigation transformation preserves the original AugustBottomNav API,
selection callbacks, tap handlers and secret log-viewer activation logic.

The navigation visual container is replaced independently from its original
event handlers. The callback occurrence counts and call arguments are checked
before and after the transformation.

The original touch and gesture rules are not replaced by an invented long-press
or tap-count sequence.

Additional checks are required on a physical device:

- Normal tab switching.
- Original secret log-viewer activation.
- Single-tap and repeated-tap behavior.
- Selected tab accessibility.
- Compact navigation with increased system font size.
- Gesture navigation and three-button system navigation.
