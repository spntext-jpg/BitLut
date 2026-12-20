# BitLut Liquid Recovery V6.1

## Dashboard

- The dashboard content viewport uses measured navigation-bar coordinates.
- The viewport is recalculated for window size and navigation position.
- A Scaffold that already reserves the bottom bar is not padded twice.
- The former fixed dashboard wrapper is replaced where recognized.
- Recognized refresh-related vertical content translations are removed.
- Pull-to-refresh indicators and synchronization remain available.
- Dashboard edit and refresh toolbar buttons are removed.

## Navigation

- A single translucent navigation capsule replaces the old floating shell.
- The background is painted separately from the interactive navigation items.
- Opaque parent navigation surfaces are removed where recognized.
- Selected navigation item highlighting and interaction callbacks remain.
- Adaptive visual fallback is used for constrained devices.
- Transparency is not a claim of app-wide real-time backdrop blur.

## Nutrition

- New Street Food and Everyday Food categories.
- 126 additional example recipes.
- 486 total recipes in the extended V6 catalog.
- Original USDA food identifiers retained.
- Ingredient-based energy and macronutrient calculations.
- Russian search synonyms and alternative spellings.
- Existing journal and custom recipes remain compatible.

The recipes are illustrative estimates, not verified restaurant menu values.
Ingredient-mass recipes do not represent measured cooked yields.

## Acceptance checklist

- [ ] Fresh installation and automatic dashboard refresh.
- [ ] Refresh with the activity card at the bottom of the viewport.
- [ ] Manual pull-to-refresh and cancellation.
- [ ] Refresh during an active synchronization.
- [ ] Navigation transparency in light and dark themes.
- [ ] Android gesture and three-button navigation.
- [ ] 320 dp and 360 dp portrait layouts.
- [ ] 150% and 200% font scales.
- [ ] Landscape, split-screen and tablet navigation rail.
- [ ] Dashboard toolbar contains neither edit nor refresh buttons.
- [ ] Search for шаурма, кебаб, хычины, беляши and пельмени.
- [ ] Search for бургеры and чизбургеры.
- [ ] Change portion mass and save to the existing journal.
- [ ] Restart the application and verify journal persistence.
