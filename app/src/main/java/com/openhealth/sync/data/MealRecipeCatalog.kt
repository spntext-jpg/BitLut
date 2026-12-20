package com.openhealth.sync.data

// BITLUT_HEALTH_RECOVERY_V3

import java.util.Locale

/** Example portions, not independent laboratory measurements. All nutrients come from FoodCatalog. */
internal data class RecipePreset(val id: String, val nameEn: String, val nameRu: String, val ingredients: List<Pair<String, Double>>) {
    fun name(locale: Locale) = if (locale.language == "ru") nameRu else nameEn
}

internal object MealRecipeCatalog {
    val presets = listOf(
        RecipePreset("syrniki_oat", "Oat syrniki", "Сырники с овсяными хлопьями", listOf("usda-172179" to 180.0, "usda-169705" to 30.0, "usda-172187" to 35.0, "usda-169655" to 10.0, "usda-171017" to 5.0)),
        RecipePreset("syrniki_sourcream", "Syrniki with sour cream", "Сырники со сметаной", listOf("usda-172179" to 180.0, "usda-169705" to 25.0, "usda-172187" to 35.0, "usda-169655" to 10.0, "usda-171017" to 5.0, "usda-173442" to 30.0)),
        RecipePreset("syrniki_banana", "Banana syrniki", "Банановые сырники", listOf("usda-172179" to 150.0, "usda-173944" to 60.0, "usda-169705" to 25.0, "usda-172187" to 30.0, "usda-171017" to 4.0)),
        RecipePreset("syrniki_berries", "Berry syrniki", "Сырники с ягодами", listOf("usda-172179" to 160.0, "usda-169705" to 25.0, "usda-172187" to 30.0, "usda-167762" to 50.0, "usda-171711" to 35.0, "usda-171017" to 4.0)),
        RecipePreset("sandwich_cheese", "Cheese sandwich", "Бутерброд с сыром", listOf("usda-172688" to 45.0, "usda-173414" to 30.0, "usda-173410" to 5.0)),
        RecipePreset("fried_eggs_tomato", "Fried eggs with tomato", "Яичница с помидорами", listOf("usda-173423" to 100.0, "usda-170457" to 100.0)),
        RecipePreset("syrniki_raisins", "Syrniki with raisins", "Сырники с изюмом", listOf("usda-172179" to 170.0, "usda-169705" to 25.0, "usda-172187" to 35.0, "usda-168165" to 20.0, "usda-171017" to 5.0)),
        RecipePreset("syrniki_jam", "Syrniki with jam", "Сырники с вареньем", listOf("usda-172179" to 180.0, "usda-169705" to 25.0, "usda-172187" to 35.0, "usda-171017" to 5.0, "usda-169641" to 25.0)),
        RecipePreset("syrniki_apple", "Apple syrniki", "Сырники с яблоком", listOf("usda-172179" to 150.0, "usda-171688" to 70.0, "usda-169705" to 25.0, "usda-172187" to 35.0, "usda-171017" to 4.0)),
        RecipePreset("syrniki_honey", "Syrniki with honey", "Сырники с мёдом", listOf("usda-172179" to 170.0, "usda-169705" to 30.0, "usda-172187" to 35.0, "usda-171017" to 5.0, "usda-169640" to 15.0)),
        RecipePreset("sandwich_ham", "Ham sandwich", "Бутерброд с ветчиной", listOf("usda-172684" to 45.0, "usda-173864" to 50.0, "usda-168409" to 30.0)),
        RecipePreset("sandwich_salami", "Salami sandwich", "Бутерброд с колбасой салями", listOf("usda-172684" to 45.0, "usda-174582" to 30.0, "usda-173410" to 5.0)),
        RecipePreset("sandwich_butter", "Bread and butter", "Бутерброд с маслом", listOf("usda-174924" to 40.0, "usda-173410" to 10.0)),
        RecipePreset("sandwich_salmon", "Salmon and cream cheese sandwich", "Бутерброд с лососем и сливочным сыром", listOf("usda-172688" to 50.0, "usda-175168" to 60.0, "usda-173418" to 20.0, "usda-168409" to 30.0)),
        RecipePreset("sandwich_avocado_egg", "Avocado and egg sandwich", "Бутерброд с авокадо и яйцом", listOf("usda-172688" to 50.0, "usda-171705" to 60.0, "usda-173424" to 50.0)),
        RecipePreset("sandwich_chicken", "Chicken sandwich", "Бутерброд с курицей", listOf("usda-172688" to 60.0, "usda-171477" to 70.0, "usda-169247" to 25.0, "usda-170457" to 40.0)),
        RecipePreset("sandwich_turkey", "Turkey sandwich", "Бутерброд с индейкой", listOf("usda-172688" to 60.0, "usda-171496" to 60.0, "usda-173414" to 20.0, "usda-168409" to 30.0)),
        RecipePreset("sandwich_tuna_egg", "Tuna and egg sandwich", "Бутерброд с тунцом и яйцом", listOf("usda-172684" to 50.0, "usda-173709" to 60.0, "usda-173424" to 50.0, "usda-170894" to 15.0)),
        RecipePreset("sandwich_peanut_banana", "Peanut butter and banana toast", "Бутерброд с арахисовой пастой и бананом", listOf("usda-172688" to 45.0, "usda-172470" to 20.0, "usda-173944" to 60.0)),
        RecipePreset("sandwich_cream_cucumber", "Cream cheese and cucumber toast", "Бутерброд с творожным сыром и огурцом", listOf("usda-172684" to 45.0, "usda-173418" to 25.0, "usda-168409" to 50.0)),
        RecipePreset("sandwich_mozzarella", "Mozzarella and tomato sandwich", "Бутерброд с моцареллой и помидором", listOf("usda-172688" to 50.0, "usda-170845" to 45.0, "usda-170457" to 70.0)),
        RecipePreset("sandwich_feta", "Feta and vegetable toast", "Бутерброд с фетой и овощами", listOf("usda-172684" to 45.0, "usda-173420" to 35.0, "usda-170457" to 50.0, "usda-168409" to 30.0)),
        RecipePreset("sandwich_hummus", "Hummus sandwich", "Бутерброд с хумусом", listOf("usda-172688" to 50.0, "usda-174289" to 45.0, "usda-168409" to 50.0)),
        RecipePreset("sandwich_egg_cheese", "Egg and cheese toast", "Горячий бутерброд с яйцом и сыром", listOf("usda-174924" to 50.0, "usda-173423" to 50.0, "usda-173414" to 25.0)),
        RecipePreset("fried_eggs_bacon", "Fried eggs and bacon", "Яичница с беконом", listOf("usda-173423" to 100.0, "usda-167914" to 30.0)),
        RecipePreset("fried_eggs_ham", "Fried eggs with ham", "Яичница с ветчиной", listOf("usda-173423" to 100.0, "usda-173864" to 50.0)),
        RecipePreset("fried_eggs_cheese", "Fried eggs with cheddar", "Яичница с сыром", listOf("usda-173423" to 100.0, "usda-173414" to 25.0)),
        RecipePreset("fried_eggs_sausage", "Fried eggs with sausage", "Яичница с сосисками", listOf("usda-173423" to 100.0, "usda-174614" to 70.0)),
        RecipePreset("fried_eggs_bread", "Fried eggs on toast", "Яичница-глазунья с хлебом", listOf("usda-173423" to 100.0, "usda-172688" to 45.0)),
        RecipePreset("fried_eggs_vegetables", "Fried eggs with vegetables", "Яичница с овощами", listOf("usda-173423" to 100.0, "usda-170457" to 70.0, "usda-170108" to 50.0, "usda-170000" to 20.0)),
        RecipePreset("fried_eggs_avocado", "Fried eggs and avocado", "Яичница с авокадо", listOf("usda-173423" to 100.0, "usda-171705" to 70.0)),
        RecipePreset("scrambled_cheese", "Scrambled eggs with cheese", "Яичница-болтунья с сыром", listOf("usda-172187" to 120.0, "usda-173414" to 25.0)),
        RecipePreset("scrambled_spinach", "Scrambled eggs with spinach", "Скрэмбл со шпинатом", listOf("usda-172187" to 120.0, "usda-168462" to 50.0, "usda-170845" to 30.0)),
        RecipePreset("omelet_ham_cheese", "Ham and cheese omelet", "Омлет с ветчиной и сыром", listOf("usda-172185" to 130.0, "usda-173864" to 45.0, "usda-173414" to 25.0)),
        RecipePreset("omelet_broccoli", "Broccoli omelet", "Омлет с брокколи", listOf("usda-172185" to 130.0, "usda-169967" to 80.0)),
        RecipePreset("omelet_chicken", "Chicken omelet", "Омлет с курицей", listOf("usda-172185" to 120.0, "usda-171477" to 70.0, "usda-170457" to 50.0)),
        RecipePreset("poached_avocado", "Poached egg and avocado toast", "Тост с яйцом пашот и авокадо", listOf("usda-172688" to 45.0, "usda-172186" to 50.0, "usda-171705" to 60.0)),
        RecipePreset("oatmeal_apple", "Apple oatmeal", "Овсянка с яблоком", listOf("usda-173905" to 200.0, "usda-171688" to 100.0)),
        RecipePreset("oatmeal_nuts_honey", "Oatmeal with walnuts and honey", "Овсянка с орехами и мёдом", listOf("usda-173905" to 200.0, "usda-170187" to 20.0, "usda-169640" to 10.0)),
        RecipePreset("oatmeal_berry", "Berry oatmeal", "Овсянка с ягодами", listOf("usda-173905" to 200.0, "usda-167762" to 50.0, "usda-171711" to 50.0)),
        RecipePreset("oatmeal_chocolate", "Chocolate banana oatmeal", "Шоколадная овсянка с бананом", listOf("usda-173905" to 200.0, "usda-173944" to 80.0, "usda-170273" to 15.0)),
        RecipePreset("oatmeal_driedfruit", "Oatmeal with dried fruit", "Овсяная каша с сухофруктами", listOf("usda-173905" to 200.0, "usda-173941" to 25.0, "usda-168165" to 20.0)),
        RecipePreset("overnight_oats", "Overnight oats", "Ленивая овсянка", listOf("usda-169705" to 50.0, "usda-171304" to 120.0, "usda-172217" to 70.0, "usda-171711" to 50.0)),
        RecipePreset("chia_pudding", "Chia pudding with berries", "Чиа-пудинг с ягодами", listOf("usda-170554" to 25.0, "usda-172217" to 180.0, "usda-167762" to 60.0)),
        RecipePreset("millet_milk", "Millet porridge with milk", "Пшённая каша с молоком", listOf("usda-168871" to 180.0, "usda-172217" to 100.0, "usda-173410" to 5.0)),
        RecipePreset("rice_porridge", "Rice porridge with milk", "Рисовая молочная каша", listOf("usda-169757" to 150.0, "usda-172217" to 120.0, "usda-169655" to 8.0)),
        RecipePreset("buckwheat_milk", "Buckwheat with milk", "Гречневая каша с молоком", listOf("usda-170686" to 160.0, "usda-172217" to 120.0)),
        RecipePreset("cottage_banana", "Cottage cheese with banana", "Творог с бананом", listOf("usda-172179" to 180.0, "usda-173944" to 100.0)),
        RecipePreset("cottage_sourcream", "Cottage cheese with sour cream", "Творог со сметаной", listOf("usda-172179" to 180.0, "usda-173442" to 30.0)),
        RecipePreset("cottage_honey", "Cottage cheese with honey", "Творог с мёдом и орехами", listOf("usda-172179" to 180.0, "usda-169640" to 15.0, "usda-170187" to 15.0)),
        RecipePreset("cottage_berry", "Cottage cheese with berries", "Творог с ягодами", listOf("usda-172182" to 180.0, "usda-167762" to 60.0, "usda-171711" to 40.0)),
        RecipePreset("pancakes_jam", "Pancakes with jam", "Блинчики с вареньем", listOf("usda-175047" to 120.0, "usda-169641" to 25.0)),
        RecipePreset("pancakes_sourcream", "Pancakes with sour cream", "Блины со сметаной", listOf("usda-175047" to 120.0, "usda-173442" to 30.0)),
        RecipePreset("pancakes_cottage", "Pancakes with cottage cheese", "Блины с творогом", listOf("usda-175047" to 100.0, "usda-172179" to 90.0)),
        RecipePreset("waffles_banana", "Waffles with banana", "Вафли с бананом", listOf("usda-175039" to 100.0, "usda-173944" to 80.0, "usda-171304" to 40.0)),
        RecipePreset("waffles_berries", "Waffles with berries", "Вафли с ягодами", listOf("usda-175039" to 100.0, "usda-167762" to 60.0, "usda-171711" to 40.0)),
        RecipePreset("buckwheat_egg", "Buckwheat with egg", "Гречка с яйцом", listOf("usda-170686" to 180.0, "usda-173424" to 100.0, "usda-173410" to 5.0)),
        RecipePreset("buckwheat_turkey", "Buckwheat with turkey", "Гречка с индейкой", listOf("usda-170686" to 170.0, "usda-171496" to 120.0)),
        RecipePreset("buckwheat_mushrooms", "Buckwheat with mushrooms", "Гречка с шампиньонами", listOf("usda-170686" to 170.0, "usda-169251" to 80.0, "usda-171413" to 5.0)),
        RecipePreset("rice_salmon", "Rice with salmon", "Рис с лососем", listOf("usda-169757" to 160.0, "usda-175168" to 120.0)),
        RecipePreset("rice_turkey", "Rice with turkey", "Рис с индейкой", listOf("usda-169757" to 160.0, "usda-171496" to 120.0)),
        RecipePreset("rice_vegetables", "Rice with vegetables", "Рис с овощами", listOf("usda-169757" to 160.0, "usda-169967" to 80.0, "usda-170393" to 50.0, "usda-170108" to 50.0)),
        RecipePreset("rice_shrimp", "Rice with shrimp", "Рис с креветками", listOf("usda-169757" to 160.0, "usda-171971" to 110.0, "usda-171413" to 5.0)),
        RecipePreset("rice_egg", "Rice with scrambled egg", "Рис с яйцом", listOf("usda-169757" to 160.0, "usda-172187" to 80.0)),
        RecipePreset("pasta_chicken", "Pasta with chicken", "Макароны с курицей", listOf("usda-169737" to 180.0, "usda-171477" to 110.0, "usda-170457" to 60.0)),
        RecipePreset("pasta_tuna", "Pasta with tuna", "Паста с тунцом", listOf("usda-169737" to 180.0, "usda-173709" to 100.0, "usda-170457" to 70.0)),
        RecipePreset("pasta_cheddar", "Pasta with cheddar", "Макароны с чеддером", listOf("usda-169737" to 180.0, "usda-173414" to 35.0, "usda-173410" to 5.0)),
        RecipePreset("potato_chicken", "Potatoes with chicken", "Картошка с курицей", listOf("usda-170440" to 200.0, "usda-171477" to 130.0)),
        RecipePreset("mash_chicken", "Mashed potatoes with chicken", "Картофельное пюре с курицей", listOf("usda-168555" to 200.0, "usda-171477" to 120.0)),
        RecipePreset("potato_egg", "Potatoes with egg", "Картофель с яйцом", listOf("usda-170440" to 180.0, "usda-173424" to 100.0)),
        RecipePreset("potato_beef", "Potatoes with beef", "Картошка с говядиной", listOf("usda-170440" to 180.0, "usda-171794" to 110.0)),
        RecipePreset("potato_herring", "Potatoes with herring", "Картошка с сельдью", listOf("usda-170440" to 180.0, "usda-175117" to 100.0, "usda-170000" to 30.0)),
        RecipePreset("quinoa_chicken", "Chicken quinoa bowl", "Боул с киноа и курицей", listOf("usda-168917" to 140.0, "usda-171477" to 100.0, "usda-171705" to 50.0, "usda-170457" to 60.0)),
        RecipePreset("quinoa_salmon", "Salmon quinoa bowl", "Боул с киноа и лососем", listOf("usda-168917" to 140.0, "usda-175168" to 100.0, "usda-168409" to 70.0)),
        RecipePreset("vegetable_salad", "Tomato and cucumber salad", "Салат из помидоров и огурцов", listOf("usda-170457" to 120.0, "usda-168409" to 100.0, "usda-170000" to 20.0, "usda-171413" to 10.0)),
        RecipePreset("cabbage_carrot", "Cabbage and carrot salad", "Салат из капусты и моркови", listOf("usda-169975" to 130.0, "usda-170393" to 60.0, "usda-171017" to 8.0)),
        RecipePreset("beet_walnut", "Beetroot and walnut salad", "Салат из свёклы с орехами", listOf("usda-169146" to 150.0, "usda-170187" to 20.0, "usda-173442" to 20.0)),
        RecipePreset("tuna_vegetable_salad", "Tuna and vegetable salad", "Салат с тунцом и овощами", listOf("usda-173709" to 100.0, "usda-170457" to 100.0, "usda-168409" to 80.0, "usda-169247" to 50.0, "usda-171413" to 7.0)),
        RecipePreset("egg_salad", "Egg and cucumber salad", "Салат с яйцом и огурцом", listOf("usda-173424" to 100.0, "usda-168409" to 100.0, "usda-171304" to 30.0)),
        RecipePreset("turkey_wrap", "Turkey wrap", "Ролл с индейкой", listOf("usda-167535" to 65.0, "usda-171496" to 100.0, "usda-169247" to 30.0, "usda-170457" to 50.0)),
        RecipePreset("salmon_wrap", "Salmon wrap", "Ролл с лососем", listOf("usda-167535" to 65.0, "usda-175168" to 80.0, "usda-173418" to 25.0, "usda-168409" to 50.0)),
        RecipePreset("chicken_pita", "Chicken and hummus pita", "Пита с курицей и хумусом", listOf("usda-174915" to 70.0, "usda-171477" to 100.0, "usda-174289" to 40.0, "usda-168409" to 50.0)),
        RecipePreset("latte", "Coffee latte", "Кофе латте", listOf("usda-171890" to 40.0, "usda-172217" to 180.0)),
        RecipePreset("cappuccino", "Cappuccino", "Капучино", listOf("usda-171890" to 40.0, "usda-171267" to 110.0)),
        RecipePreset("coffee_sugar_milk", "Coffee with milk and sugar", "Кофе с молоком и сахаром", listOf("usda-171890" to 180.0, "usda-172217" to 40.0, "usda-169655" to 8.0)),
        RecipePreset("tea_honey", "Tea with honey", "Чай с мёдом", listOf("usda-173227" to 220.0, "usda-169640" to 12.0)),
        RecipePreset("berry_smoothie", "Berry yogurt smoothie", "Ягодный смузи с йогуртом", listOf("usda-171304" to 150.0, "usda-167762" to 80.0, "usda-171711" to 50.0, "usda-173944" to 70.0)),
        RecipePreset("banana_peanut_shake", "Banana peanut shake", "Банановый коктейль с арахисовой пастой", listOf("usda-172217" to 200.0, "usda-173944" to 100.0, "usda-172470" to 20.0)),
        RecipePreset("fruit_yogurt", "Fruit yogurt bowl", "Йогурт с фруктами", listOf("usda-171304" to 150.0, "usda-171688" to 70.0, "usda-173944" to 60.0, "usda-167762" to 50.0)),
        RecipePreset("apple_peanut", "Apple with peanut butter", "Яблоко с арахисовой пастой", listOf("usda-171688" to 160.0, "usda-172470" to 20.0)),
        RecipePreset("nut_mix", "Mixed nuts and raisins", "Смесь орехов и изюма", listOf("usda-170567" to 15.0, "usda-170187" to 15.0, "usda-170162" to 15.0, "usda-168165" to 15.0)),
        RecipePreset("yogurt_chocolate", "Greek yogurt with dark chocolate", "Греческий йогурт с шоколадом", listOf("usda-170894" to 170.0, "usda-170273" to 20.0, "usda-173944" to 60.0)),
        RecipePreset("rye_egg", "Rye toast with eggs", "Ржаной тост с яйцами", listOf("usda-172684" to 50.0, "usda-173424" to 100.0, "usda-173410" to 5.0)),
        RecipePreset("bagel_salmon", "Salmon bagel", "Бейгл с лососем", listOf("usda-174899" to 85.0, "usda-175168" to 70.0, "usda-173418" to 25.0)),
        RecipePreset("croissant_ham", "Ham and cheese croissant", "Круассан с ветчиной и сыром", listOf("usda-174987" to 70.0, "usda-173864" to 45.0, "usda-173414" to 25.0)),
        RecipePreset("oat_banana_pancake", "Banana oat pancakes", "Овсяноблин с бананом", listOf("usda-169705" to 45.0, "usda-173944" to 90.0, "usda-172187" to 50.0, "usda-171017" to 4.0)),
        RecipePreset("oat_cottage_pancake", "Oat pancake with cottage cheese", "Овсяноблин с творогом", listOf("usda-169705" to 40.0, "usda-172187" to 50.0, "usda-172179" to 90.0, "usda-171017" to 4.0)),
        RecipePreset("broccoli_chicken", "Chicken and broccoli", "Куриная грудка с брокколи", listOf("usda-171477" to 150.0, "usda-169967" to 150.0, "usda-171413" to 7.0)),
        RecipePreset("salmon_vegetables", "Salmon with vegetables", "Лосось с овощами", listOf("usda-175168" to 130.0, "usda-169967" to 100.0, "usda-170397" to 90.0)),
        RecipePreset("lentils_chicken", "Lentils with chicken", "Чечевица с курицей", listOf("usda-172421" to 150.0, "usda-171477" to 120.0)),
        RecipePreset("bulgur_turkey", "Bulgur with turkey", "Булгур с индейкой", listOf("usda-170287" to 160.0, "usda-171496" to 120.0)),
        RecipePreset("couscous_chicken", "Couscous with chicken", "Кускус с курицей", listOf("usda-169700" to 160.0, "usda-171477" to 120.0, "usda-170457" to 60.0)),
        RecipePreset("oatmeal_banana", "Oatmeal with banana", "Овсянка с бананом", listOf("usda-173905" to 200.0, "usda-173944" to 100.0)),
        RecipePreset("oatmeal_milk", "Oatmeal with milk", "Овсянка с молоком", listOf("usda-173905" to 180.0, "usda-172217" to 100.0)),
        RecipePreset("yogurt_berries", "Yogurt with berries", "Йогурт с ягодами", listOf("usda-171304" to 150.0, "usda-167762" to 75.0, "usda-171711" to 50.0)),
        RecipePreset("cottage_apple", "Cottage cheese with apple", "Творог с яблоком", listOf("usda-172179" to 150.0, "usda-171688" to 100.0)),
        RecipePreset("egg_toast", "Egg and toast", "Яйцо с тостом", listOf("usda-173424" to 100.0, "usda-172688" to 40.0)),
        RecipePreset("avocado_toast", "Avocado toast", "Тост с авокадо", listOf("usda-172688" to 60.0, "usda-171705" to 70.0)),
        RecipePreset("omelet_tomato", "Omelet with tomato", "Омлет с помидорами", listOf("usda-172185" to 120.0, "usda-170457" to 80.0)),
        RecipePreset("rice_chicken", "Rice with chicken", "Рис с курицей", listOf("usda-169757" to 150.0, "usda-171477" to 120.0)),
        RecipePreset("buckwheat_chicken", "Buckwheat with chicken", "Гречка с курицей", listOf("usda-170686" to 150.0, "usda-171477" to 120.0)),
        RecipePreset("buckwheat_beef", "Buckwheat with beef", "Гречка с говядиной", listOf("usda-170686" to 150.0, "usda-171794" to 100.0)),
        RecipePreset("pasta_beef", "Pasta with beef", "Макароны с говядиной", listOf("usda-169737" to 180.0, "usda-171794" to 100.0, "usda-170457" to 80.0)),
        RecipePreset("potato_salmon", "Potatoes with salmon", "Картофель с лососем", listOf("usda-170440" to 180.0, "usda-175168" to 120.0)),
        RecipePreset("potato_cod", "Potatoes with cod", "Картофель с треской", listOf("usda-170440" to 180.0, "usda-171956" to 120.0)),
        RecipePreset("rice_beans", "Rice and beans", "Рис с фасолью", listOf("usda-169757" to 150.0, "usda-173735" to 120.0)),
        RecipePreset("chicken_salad", "Chicken and vegetable salad", "Салат с курицей", listOf("usda-171477" to 100.0, "usda-169247" to 60.0, "usda-170457" to 100.0, "usda-168409" to 100.0, "usda-171413" to 10.0)),
        RecipePreset("greek_salad", "Greek-style salad", "Греческий салат", listOf("usda-170457" to 100.0, "usda-168409" to 100.0, "usda-173420" to 50.0, "usda-171413" to 10.0, "usda-170000" to 20.0)),
        RecipePreset("tuna_sandwich", "Tuna sandwich", "Сэндвич с тунцом", listOf("usda-172688" to 80.0, "usda-173709" to 80.0, "usda-170457" to 50.0)),
        RecipePreset("ham_cheese", "Ham and cheese sandwich", "Сэндвич с ветчиной и сыром", listOf("usda-174924" to 80.0, "usda-173864" to 50.0, "usda-173414" to 30.0)),
        RecipePreset("fruit_salad", "Fruit salad", "Фруктовый салат", listOf("usda-171688" to 100.0, "usda-173944" to 100.0, "usda-169097" to 100.0)),
        RecipePreset("lentil_bowl", "Lentils and vegetables", "Чечевица с овощами", listOf("usda-172421" to 150.0, "usda-169967" to 100.0, "usda-170393" to 70.0, "usda-171413" to 10.0)),
        RecipePreset("tofu_rice", "Rice with tofu", "Рис с тофу", listOf("usda-169757" to 150.0, "usda-172475" to 120.0, "usda-169967" to 80.0)),
        RecipePreset("hummus_pita", "Pita with hummus", "Пита с хумусом", listOf("usda-174915" to 60.0, "usda-174289" to 80.0, "usda-168409" to 50.0)),
        RecipePreset("chicken_wrap", "Chicken wrap", "Ролл с курицей", listOf("usda-167535" to 60.0, "usda-171477" to 100.0, "usda-169247" to 40.0, "usda-170457" to 60.0)),
        RecipePreset("banana_milk", "Banana milk smoothie", "Молочный коктейль с бананом", listOf("usda-172217" to 250.0, "usda-173944" to 120.0))
    )
    fun search(query: String) = presets.filter { preset ->
        val aliases = when {
            preset.id.startsWith("syrniki") ->
                "сырник сырники творожники творожный творог syrniki sirniki cottage cheese pancakes"
            preset.id.startsWith("sandwich") || "sandwich" in preset.nameEn.lowercase() ->
                "бутерброд бутерброды сэндвич сэндвичи сендвич sandwich toast тост"
            preset.id.startsWith("fried_eggs") ->
                "яичница глазунья яйца яйцо жареные жареное fried eggs sunny side up"
            preset.id.startsWith("scrambled") ->
                "яичница болтунья скрэмбл скрембл scrambled eggs"
            preset.id.startsWith("oatmeal") ->
                "овсянка овсяная каша геркулес oatmeal porridge"
            preset.id.startsWith("pancakes") ->
                "блины блин блинчики pancakes"
            else -> ""
        }
        val text = normalizeFoodSearch("${preset.nameEn} ${preset.nameRu} $aliases")
        normalizeFoodSearch(query).split(Regex("\\s+")).filter { it.isNotBlank() }.all { it in text }
    }
}
