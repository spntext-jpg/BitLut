# BitLut Premium V6

## Nutrition

- 7793 USDA FoodData Central SR Legacy food entries
  with energy, protein, total fat and carbohydrate values.
- 360 additional ingredient-based meal combinations.
- Original v1 food catalog and original meal recipes remain available.
- Custom recipes, local favorites and bounded recently used foods.
- Copy existing journal entries between dates.
- Seven-day and calendar-month-to-date nutrition reporting.
- Local GTIN associations and Google Code Scanner integration.
- Manual barcode entry when Google Play Services is unavailable.

## Data provenance

Source: https://fdc.nal.usda.gov/fdc-datasets/FoodData_Central_sr_legacy_food_csv_2018-04.zip

Downloaded source SHA-256: `b80817294b8850530aaedf2e515c02593b1824f763a0ff356e5c2081643e6fd0`

USDA nutrient identifiers:

- 1008 Energy, kcal
- 1003 Protein, g
- 1004 Total lipid, g
- 1005 Carbohydrate, by difference, g

USDA values refer to 100 g of edible food.

Meal totals are calculated from ingredient mass. They are estimates,
not independent laboratory measurements or dietary recommendations.

Original USDA food descriptions are retained. Common meal ingredients
and generated meal titles have Russian aliases. The entire USDA dataset
has not been professionally translated.

Barcode-to-food associations are local user choices. No branded-product
identification service is implied.

The scanner is supplied by Google Play Services and may require an
initial module download. Manual input remains available without it.

## UI

- Adaptive surface opacity for memory-constrained and power-saving devices.
- Android 12+ cross-window blur in the Premium Center dialog when supported.
- Predictive Back progress animation in the Premium Center.
- System haptic feedback.
- Interactive animated charts.
- Fixed clipping boundaries around recognized refresh containers.

Cross-window blur is not an app-wide replacement for backdrop blur.
The Android system may disable blur at runtime.

## Privacy and compatibility

- Existing nutrition journal storage remains authoritative.
- Extension preferences use a separate private app-local namespace.
- No new Health Connect or camera permissions.
- No source identity changes or synthetic activity records.
- Existing Huawei and Health Connect integration is retained.
- No signing configuration changes.

## Required real-device acceptance

- [ ] Fresh install, first refresh, 320 dp portrait.
- [ ] Cold start with an existing journal.
- [ ] Refresh while the dashboard is scrolled to its last card.
- [ ] Refresh with the keyboard open.
- [ ] Gesture navigation and three-button navigation.
- [ ] 320 dp, 360 dp, 411 dp and 600 dp layouts.
- [ ] Font scale 100%, 130%, 150% and 200%.
- [ ] English and Russian locales.
- [ ] Light and dark appearance.
- [ ] Landscape and split screen.
- [ ] TalkBack navigation.
- [ ] Predictive Back completion and cancellation.
- [ ] System animations disabled.
- [ ] Android 12+ blur enabled and disabled.
- [ ] Low-memory and battery-saver behavior.
- [ ] Unavailable Google Play Services.
- [ ] Real EAN/UPC barcode scan and local lookup.
- [ ] Journal add, restart and persisted read-back.
- [ ] Copy entry and verify original composition.
- [ ] Recipe creation and application restart.
- [ ] Midnight, month boundary and time-zone changes.
- [ ] Release APK lint, signature and real-device installation.

Automated JVM and compilation checks do not replace this acceptance list.
