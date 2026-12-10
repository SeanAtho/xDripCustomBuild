package com.eveningoutpost.dexdrip.glucomate.data.model

/**
 * Curated Australian food database for carb counting.
 *
 * Every entry is a SINGLE SERVE with realistic carb counts
 * based on Australian serving sizes. Sources: Calorie King AU,
 * FSANZ nutrient tables, dietitian resources.
 *
 * This is NOT a barcode database — it's what T1Ds actually need:
 * common foods with quick, reliable carb estimates.
 */

data class FoodEntry(
    val name: String,
    val carbs: Int,          // grams per serve
    val serve: String,       // serving description
    val category: String,    // category key
    val carbsLow: Int = (carbs * 0.8).toInt(),
    val carbsHigh: Int = (carbs * 1.2).toInt(),
)

object AustralianFoodDB {

    val categories = listOf(
        "🍞 Bread & Toast" to "bread",
        "🥣 Breakfast" to "breakfast",
        "🍚 Rice & Noodles" to "rice",
        "🍝 Pasta" to "pasta",
        "🍕 Pizza" to "pizza",
        "🍔 Burgers & Wraps" to "burgers",
        "🥧 Aussie Classics" to "aussie",
        "🌮 Asian & Thai" to "asian",
        "🌯 Mexican" to "mexican",
        "🥗 Salads & Bowls" to "salads",
        "🍟 Sides" to "sides",
        "🍎 Fruit" to "fruit",
        "🥤 Drinks" to "drinks",
        "🍫 Snacks & Treats" to "snacks",
        "🍰 Desserts" to "desserts",
        "🥛 Dairy" to "dairy",
        "🥜 Nuts & Seeds" to "nuts",
    )

    val foods: Map<String, List<FoodEntry>> = mapOf(

        // ═══════════════════════════════════════
        // BREAD & TOAST
        // ═══════════════════════════════════════
        "bread" to listOf(
            FoodEntry("White bread", 14, "1 slice", "bread"),
            FoodEntry("Wholemeal bread", 12, "1 slice", "bread"),
            FoodEntry("Sourdough", 15, "1 slice", "bread"),
            FoodEntry("Rye bread", 14, "1 slice", "bread"),
            FoodEntry("Multigrain bread", 13, "1 slice", "bread"),
            FoodEntry("Toast with Vegemite", 15, "1 slice + spread", "bread"),
            FoodEntry("Toast with peanut butter", 17, "1 slice + spread", "bread"),
            FoodEntry("Toast with jam", 22, "1 slice + jam", "bread"),
            FoodEntry("Toast with honey", 24, "1 slice + honey", "bread"),
            FoodEntry("Avocado toast", 16, "1 slice + avo", "bread"),
            FoodEntry("Crumpet", 20, "1 crumpet", "bread"),
            FoodEntry("English muffin", 24, "1 muffin", "bread"),
            FoodEntry("Croissant", 26, "1 medium", "bread"),
            FoodEntry("Bagel", 48, "1 bagel", "bread"),
            FoodEntry("Garlic bread", 18, "2 slices", "bread"),
            FoodEntry("Turkish bread", 30, "1 piece/quarter", "bread"),
            FoodEntry("Pita bread", 28, "1 round", "bread"),
            FoodEntry("Naan bread", 42, "1 naan", "bread"),
            FoodEntry("Sandwich (2 slices)", 28, "bread only", "bread"),
            FoodEntry("Wrap/tortilla", 22, "1 large", "bread"),
        ),

        // ═══════════════════════════════════════
        // BREAKFAST
        // ═══════════════════════════════════════
        "breakfast" to listOf(
            FoodEntry("Weet-Bix (2)", 22, "2 biscuits + milk", "breakfast"),
            FoodEntry("Weet-Bix (3)", 30, "3 biscuits + milk", "breakfast"),
            FoodEntry("Weet-Bix (4)", 38, "4 biscuits + milk", "breakfast"),
            FoodEntry("Porridge / oats", 32, "1 cup cooked + milk", "breakfast"),
            FoodEntry("Muesli", 42, "½ cup + milk", "breakfast"),
            FoodEntry("Granola", 48, "½ cup + yoghurt", "breakfast"),
            FoodEntry("Cornflakes", 28, "1 cup + milk", "breakfast"),
            FoodEntry("Coco Pops", 32, "1 cup + milk", "breakfast"),
            FoodEntry("Up & Go", 28, "1 carton (250mL)", "breakfast"),
            FoodEntry("Eggs on toast (2)", 28, "2 eggs + 2 toast", "breakfast"),
            FoodEntry("Bacon & egg roll", 30, "1 roll", "breakfast"),
            FoodEntry("Big breakfast", 55, "eggs, bacon, toast, hash brown", "breakfast", 42, 68),
            FoodEntry("Pancakes (2)", 42, "2 medium + maple syrup", "breakfast"),
            FoodEntry("French toast", 35, "2 slices", "breakfast"),
            FoodEntry("Acai bowl", 58, "regular bowl", "breakfast", 45, 70),
            FoodEntry("Smoothie bowl", 48, "regular bowl", "breakfast", 38, 58),
            FoodEntry("Banana smoothie", 40, "1 large", "breakfast"),
            FoodEntry("Fruit toast", 18, "1 slice", "breakfast"),
            FoodEntry("Hash brown", 12, "1 piece", "breakfast"),
            FoodEntry("Yoghurt + muesli", 35, "200g + ¼ cup muesli", "breakfast"),
        ),

        // ═══════════════════════════════════════
        // RICE & NOODLES
        // ═══════════════════════════════════════
        "rice" to listOf(
            FoodEntry("White rice", 45, "1 cup cooked", "rice"),
            FoodEntry("Brown rice", 42, "1 cup cooked", "rice"),
            FoodEntry("Fried rice", 55, "1 plate / container", "rice", 45, 68),
            FoodEntry("Sushi rice (nigiri)", 8, "1 piece", "rice"),
            FoodEntry("Sushi hand roll", 15, "1 roll", "rice"),
            FoodEntry("Sushi train plate (3 pcs)", 24, "3 nigiri pieces", "rice"),
            FoodEntry("Poke bowl", 55, "regular bowl", "rice", 42, 65),
            FoodEntry("Rice paper roll (1)", 8, "1 roll", "rice"),
            FoodEntry("Rice paper rolls (3)", 24, "3 rolls", "rice"),
            FoodEntry("Risotto", 52, "1 bowl", "rice", 42, 62),
            FoodEntry("Rice crackers", 18, "10 crackers", "rice"),
            FoodEntry("Instant noodles", 52, "1 packet", "rice"),
            FoodEntry("Ramen", 58, "1 bowl", "rice", 48, 68),
            FoodEntry("Udon noodles", 48, "1 bowl", "rice"),
            FoodEntry("Rice noodles (pad thai)", 55, "1 plate", "rice", 45, 65),
            FoodEntry("Vermicelli noodles", 42, "1 serve", "rice"),
        ),

        // ═══════════════════════════════════════
        // PASTA
        // ═══════════════════════════════════════
        "pasta" to listOf(
            FoodEntry("Spaghetti Bolognese", 65, "restaurant serve", "pasta", 52, 78),
            FoodEntry("Pasta (plain, cooked)", 42, "1 cup", "pasta"),
            FoodEntry("Carbonara", 60, "restaurant serve", "pasta", 48, 72),
            FoodEntry("Penne arrabiata", 62, "restaurant serve", "pasta", 50, 72),
            FoodEntry("Mac and cheese", 48, "1 bowl", "pasta", 38, 58),
            FoodEntry("Lasagne", 38, "1 slice", "pasta", 30, 48),
            FoodEntry("Gnocchi", 52, "1 serve", "pasta", 42, 62),
            FoodEntry("Ravioli", 42, "1 serve (8-10)", "pasta"),
        ),

        // ═══════════════════════════════════════
        // PIZZA
        // ═══════════════════════════════════════
        "pizza" to listOf(
            FoodEntry("Margherita (1 slice)", 28, "1/8 large pizza", "pizza", 24, 32),
            FoodEntry("Pepperoni (1 slice)", 30, "1/8 large pizza", "pizza", 26, 34),
            FoodEntry("Hawaiian (1 slice)", 32, "1/8 large pizza", "pizza", 28, 36),
            FoodEntry("Meat Lovers (1 slice)", 32, "1/8 large thick base", "pizza", 28, 38),
            FoodEntry("Supreme (1 slice)", 30, "1/8 large pizza", "pizza", 26, 34),
            FoodEntry("Pizza (2 slices)", 60, "¼ of large pizza", "pizza", 50, 70),
            FoodEntry("Pizza (3 slices)", 90, "⅜ of large pizza", "pizza", 76, 105),
            FoodEntry("Pizza (half)", 120, "½ of large pizza", "pizza", 100, 140),
            FoodEntry("Domino's garlic bread", 28, "4 pieces", "pizza"),
        ),

        // ═══════════════════════════════════════
        // BURGERS & WRAPS
        // ═══════════════════════════════════════
        "burgers" to listOf(
            FoodEntry("Classic burger", 40, "bun + patty + salad", "burgers", 34, 48),
            FoodEntry("Cheeseburger", 42, "bun + patty + cheese", "burgers", 36, 50),
            FoodEntry("Chicken burger", 44, "bun + fillet", "burgers", 38, 52),
            FoodEntry("Maccas Big Mac", 42, "1 burger", "burgers"),
            FoodEntry("Maccas Quarter Pounder", 38, "1 burger", "burgers"),
            FoodEntry("Maccas McChicken", 40, "1 burger", "burgers"),
            FoodEntry("Maccas Cheeseburger", 30, "1 burger", "burgers"),
            FoodEntry("Maccas fries (small)", 28, "1 small", "burgers"),
            FoodEntry("Maccas fries (medium)", 42, "1 medium", "burgers"),
            FoodEntry("Maccas fries (large)", 56, "1 large", "burgers"),
            FoodEntry("HJ's Whopper", 48, "1 burger", "burgers"),
            FoodEntry("KFC original piece", 8, "1 piece", "burgers"),
            FoodEntry("KFC wicked wings (3)", 15, "3 pieces", "burgers"),
            FoodEntry("KFC chips (regular)", 38, "1 regular", "burgers"),
            FoodEntry("Chicken wrap", 36, "1 wrap", "burgers", 30, 42),
            FoodEntry("Kebab wrap", 48, "standard kebab", "burgers", 38, 58),
            FoodEntry("HSP (halal snack pack)", 65, "regular box", "burgers", 50, 80),
            FoodEntry("Subway 6-inch", 42, "6-inch sub", "burgers", 36, 50),
            FoodEntry("Subway footlong", 84, "footlong sub", "burgers", 72, 98),
        ),

        // ═══════════════════════════════════════
        // AUSSIE CLASSICS
        // ═══════════════════════════════════════
        "aussie" to listOf(
            FoodEntry("Meat pie", 32, "1 standard pie", "aussie", 28, 38),
            FoodEntry("Sausage roll", 22, "1 standard", "aussie", 18, 26),
            FoodEntry("Party pie (1)", 8, "1 mini pie", "aussie"),
            FoodEntry("Party pies (4)", 32, "4 mini pies", "aussie"),
            FoodEntry("Dim sim (1)", 6, "1 steamed", "aussie"),
            FoodEntry("Dim sims (4)", 24, "4 steamed", "aussie"),
            FoodEntry("Spring roll (1)", 12, "1 large", "aussie"),
            FoodEntry("Fish and chips", 72, "1 piece fish + chips", "aussie", 58, 85),
            FoodEntry("Battered fish (no chips)", 18, "1 piece", "aussie"),
            FoodEntry("Chicken schnitzel", 20, "1 schnitty (crumbed)", "aussie"),
            FoodEntry("Chicken parma", 28, "1 parma (no sides)", "aussie"),
            FoodEntry("Parma + chips", 65, "parma + side of chips", "aussie", 52, 78),
            FoodEntry("Lamington", 22, "1 lamington", "aussie"),
            FoodEntry("Sausage in bread", 22, "1 snag + bread + sauce", "aussie"),
            FoodEntry("Vegemite scroll", 28, "1 scroll", "aussie"),
            FoodEntry("Chiko Roll", 26, "1 roll", "aussie"),
            FoodEntry("Potato cake/scallop", 15, "1 piece", "aussie"),
            FoodEntry("Fairy bread", 18, "2 triangles", "aussie"),
        ),

        // ═══════════════════════════════════════
        // ASIAN & THAI
        // ═══════════════════════════════════════
        "asian" to listOf(
            FoodEntry("Pad Thai", 58, "1 plate", "asian", 48, 68),
            FoodEntry("Green curry + rice", 55, "1 serve", "asian", 45, 65),
            FoodEntry("Massaman curry + rice", 58, "1 serve", "asian", 48, 68),
            FoodEntry("Laksa", 45, "1 bowl", "asian", 35, 55),
            FoodEntry("Satay chicken + rice", 52, "1 serve", "asian", 42, 62),
            FoodEntry("Dumplings (6)", 28, "6 steamed", "asian", 22, 34),
            FoodEntry("Dumplings (10)", 46, "10 steamed", "asian", 38, 55),
            FoodEntry("Spring rolls (3)", 28, "3 small", "asian"),
            FoodEntry("San choy bow", 8, "1 lettuce cup", "asian"),
            FoodEntry("Stir-fry + rice", 55, "1 plate", "asian", 45, 65),
            FoodEntry("Stir-fry (no rice)", 12, "1 plate veggies + meat", "asian"),
            FoodEntry("Sweet & sour pork", 45, "1 serve + rice", "asian", 35, 55),
            FoodEntry("Chicken chow mein", 48, "1 plate", "asian"),
            FoodEntry("Pho", 42, "1 bowl", "asian", 35, 52),
            FoodEntry("Banh mi", 42, "1 roll", "asian", 36, 48),
            FoodEntry("Teriyaki chicken bowl", 55, "1 bowl", "asian", 45, 65),
            FoodEntry("Bao bun (1)", 18, "1 bun", "asian"),
        ),

        // ═══════════════════════════════════════
        // MEXICAN
        // ═══════════════════════════════════════
        "mexican" to listOf(
            FoodEntry("Burrito", 55, "1 standard", "mexican", 45, 65),
            FoodEntry("Burrito bowl (no tortilla)", 35, "rice + beans + meat", "mexican"),
            FoodEntry("Tacos (3 soft)", 36, "3 soft shell", "mexican", 30, 42),
            FoodEntry("Tacos (3 hard)", 24, "3 hard shell", "mexican", 20, 28),
            FoodEntry("Nachos", 48, "1 serve", "mexican", 38, 58),
            FoodEntry("Quesadilla", 32, "1 standard", "mexican", 26, 38),
            FoodEntry("Enchilada (1)", 22, "1 enchilada", "mexican"),
            FoodEntry("Corn chips + salsa", 28, "1 bowl", "mexican"),
            FoodEntry("Guacamole + chips", 32, "1 serve", "mexican"),
            FoodEntry("Zambreros burrito", 58, "1 regular", "mexican", 48, 68),
            FoodEntry("Guzman burrito", 62, "1 regular", "mexican", 52, 72),
        ),

        // ═══════════════════════════════════════
        // SALADS & BOWLS
        // ═══════════════════════════════════════
        "salads" to listOf(
            FoodEntry("Garden salad (no dressing)", 5, "1 side", "salads"),
            FoodEntry("Caesar salad", 18, "1 serve", "salads", 12, 24),
            FoodEntry("Greek salad", 10, "1 serve", "salads"),
            FoodEntry("Pasta salad", 35, "1 serve", "salads"),
            FoodEntry("Potato salad", 22, "1 serve", "salads"),
            FoodEntry("Grain/quinoa bowl", 45, "1 bowl", "salads", 35, 55),
            FoodEntry("Buddha bowl", 42, "1 bowl", "salads", 35, 52),
            FoodEntry("Coleslaw", 12, "1 serve", "salads"),
        ),

        // ═══════════════════════════════════════
        // SIDES
        // ═══════════════════════════════════════
        "sides" to listOf(
            FoodEntry("Hot chips", 42, "1 serve / small bowl", "sides", 34, 52),
            FoodEntry("Wedges", 38, "1 serve", "sides", 30, 48),
            FoodEntry("Sweet potato fries", 35, "1 serve", "sides"),
            FoodEntry("Mashed potato", 22, "1 scoop", "sides"),
            FoodEntry("Baked potato", 35, "1 medium", "sides"),
            FoodEntry("Jacket potato + toppings", 42, "1 potato", "sides", 35, 52),
            FoodEntry("Corn on the cob", 18, "1 cob", "sides"),
            FoodEntry("Steamed veggies", 8, "1 serve", "sides"),
            FoodEntry("Onion rings", 28, "6-8 rings", "sides"),
            FoodEntry("Soup (pumpkin)", 18, "1 bowl", "sides"),
            FoodEntry("Soup (minestrone)", 22, "1 bowl", "sides"),
        ),

        // ═══════════════════════════════════════
        // FRUIT
        // ═══════════════════════════════════════
        "fruit" to listOf(
            FoodEntry("Apple", 15, "1 medium", "fruit"),
            FoodEntry("Banana", 24, "1 medium", "fruit"),
            FoodEntry("Banana (small)", 18, "1 small", "fruit"),
            FoodEntry("Orange", 12, "1 medium", "fruit"),
            FoodEntry("Mandarin", 8, "1 medium", "fruit"),
            FoodEntry("Grapes", 18, "1 cup", "fruit"),
            FoodEntry("Watermelon", 12, "1 slice (wedge)", "fruit"),
            FoodEntry("Mango", 28, "1 whole", "fruit"),
            FoodEntry("Strawberries", 8, "1 cup", "fruit"),
            FoodEntry("Blueberries", 14, "1 cup", "fruit"),
            FoodEntry("Pear", 16, "1 medium", "fruit"),
            FoodEntry("Peach / nectarine", 12, "1 medium", "fruit"),
            FoodEntry("Kiwi fruit", 8, "1 fruit", "fruit"),
            FoodEntry("Pineapple", 16, "1 cup chunks", "fruit"),
            FoodEntry("Fruit salad", 22, "1 cup", "fruit"),
            FoodEntry("Dried apricots (5)", 15, "5 pieces", "fruit"),
            FoodEntry("Dates (3)", 18, "3 medjool dates", "fruit"),
            FoodEntry("Sultanas / raisins", 22, "¼ cup", "fruit"),
        ),

        // ═══════════════════════════════════════
        // DRINKS
        // ═══════════════════════════════════════
        "drinks" to listOf(
            FoodEntry("Flat white", 8, "regular (full cream)", "drinks"),
            FoodEntry("Cappuccino", 8, "regular", "drinks"),
            FoodEntry("Latte", 10, "regular", "drinks"),
            FoodEntry("Long black", 0, "no milk", "drinks"),
            FoodEntry("Chai latte", 28, "regular", "drinks"),
            FoodEntry("Hot chocolate", 30, "regular", "drinks"),
            FoodEntry("Iced coffee", 32, "with ice cream", "drinks"),
            FoodEntry("Iced chocolate", 38, "with ice cream", "drinks"),
            FoodEntry("Coca-Cola", 40, "375mL can", "drinks"),
            FoodEntry("Coke Zero / Diet", 0, "any size", "drinks"),
            FoodEntry("Sprite / lemonade", 36, "375mL can", "drinks"),
            FoodEntry("Fanta", 42, "375mL can", "drinks"),
            FoodEntry("Ginger beer", 38, "375mL bottle", "drinks"),
            FoodEntry("Orange juice", 22, "250mL glass", "drinks"),
            FoodEntry("Apple juice", 24, "250mL glass", "drinks"),
            FoodEntry("Smoothie (fruit)", 42, "regular", "drinks", 32, 52),
            FoodEntry("Gatorade", 36, "600mL bottle", "drinks"),
            FoodEntry("Powerade", 34, "600mL bottle", "drinks"),
            FoodEntry("Kombucha", 8, "330mL bottle", "drinks"),
            FoodEntry("Milk (full cream)", 12, "1 glass (250mL)", "drinks"),
            FoodEntry("Oat milk coffee", 12, "regular latte", "drinks"),
            FoodEntry("Beer (full strength)", 10, "1 schooner (425mL)", "drinks"),
            FoodEntry("Wine (red/white)", 2, "1 standard glass", "drinks"),
            FoodEntry("Cider", 18, "1 pint", "drinks"),
        ),

        // ═══════════════════════════════════════
        // SNACKS & TREATS
        // ═══════════════════════════════════════
        "snacks" to listOf(
            FoodEntry("Tim Tams (2)", 16, "2 biscuits", "snacks"),
            FoodEntry("Tim Tams (3)", 24, "3 biscuits", "snacks"),
            FoodEntry("Shapes", 18, "½ box / 12 crackers", "snacks"),
            FoodEntry("Arnott's biscuits (2)", 14, "2 biscuits", "snacks"),
            FoodEntry("Muesli bar", 18, "1 bar", "snacks"),
            FoodEntry("Protein bar", 22, "1 bar (depends on brand)", "snacks", 15, 30),
            FoodEntry("Chips (small bag)", 22, "single serve 28g", "snacks"),
            FoodEntry("Chips (share bag)", 55, "half a 175g bag", "snacks"),
            FoodEntry("Popcorn", 18, "1 small cinema", "snacks"),
            FoodEntry("Twisties / Cheezels", 14, "single serve", "snacks"),
            FoodEntry("Freddo Frog", 10, "1 freddo", "snacks"),
            FoodEntry("Kit Kat (4 finger)", 28, "1 bar", "snacks"),
            FoodEntry("Mars Bar", 38, "1 bar", "snacks"),
            FoodEntry("Snickers", 32, "1 bar", "snacks"),
            FoodEntry("Cadbury block (row)", 14, "1 row (5 squares)", "snacks"),
            FoodEntry("Cadbury block (half)", 55, "half a 200g block", "snacks"),
            FoodEntry("Lollies / gummy bears", 22, "small handful", "snacks"),
            FoodEntry("Jelly beans (10)", 22, "10 beans", "snacks"),
            FoodEntry("Rice cakes (2)", 14, "2 plain cakes", "snacks"),
            FoodEntry("Crackers + cheese", 15, "4-5 crackers + cheese", "snacks"),
            FoodEntry("Trail mix", 18, "¼ cup", "snacks"),
            FoodEntry("Banana bread (cafe)", 42, "1 thick slice", "snacks"),
        ),

        // ═══════════════════════════════════════
        // DESSERTS
        // ═══════════════════════════════════════
        "desserts" to listOf(
            FoodEntry("Ice cream (1 scoop)", 18, "1 scoop", "desserts"),
            FoodEntry("Ice cream (2 scoops)", 36, "2 scoops", "desserts"),
            FoodEntry("Magnum", 28, "1 bar", "desserts"),
            FoodEntry("Paddle Pop", 14, "1 paddle pop", "desserts"),
            FoodEntry("Golden Gaytime", 22, "1 bar", "desserts"),
            FoodEntry("Cornetto", 24, "1 cone", "desserts"),
            FoodEntry("Chocolate cake", 40, "1 cafe slice", "desserts", 32, 50),
            FoodEntry("Cheesecake", 32, "1 slice", "desserts", 26, 40),
            FoodEntry("Pavlova", 35, "1 slice", "desserts", 28, 42),
            FoodEntry("Sticky date pudding", 52, "1 serve + sauce", "desserts"),
            FoodEntry("Apple crumble", 42, "1 serve", "desserts"),
            FoodEntry("Brownie", 28, "1 piece", "desserts"),
            FoodEntry("Muffin (choc chip)", 45, "1 cafe muffin", "desserts"),
            FoodEntry("Doughnut", 32, "1 standard", "desserts"),
            FoodEntry("Custard tart", 22, "1 tart", "desserts"),
            FoodEntry("Churros (3)", 28, "3 with choc sauce", "desserts"),
            FoodEntry("Frozen yoghurt", 28, "1 regular cup", "desserts"),
        ),

        // ═══════════════════════════════════════
        // DAIRY
        // ═══════════════════════════════════════
        "dairy" to listOf(
            FoodEntry("Yoghurt (plain)", 8, "170g tub", "dairy"),
            FoodEntry("Yoghurt (flavoured)", 18, "170g tub", "dairy"),
            FoodEntry("Chobani yoghurt", 14, "1 tub", "dairy"),
            FoodEntry("YoPro yoghurt", 8, "1 tub", "dairy"),
            FoodEntry("Cheese (hard)", 0, "1 slice / 30g", "dairy"),
            FoodEntry("Cream cheese", 1, "1 tbsp", "dairy"),
            FoodEntry("Cottage cheese", 3, "½ cup", "dairy"),
            FoodEntry("Custard", 18, "½ cup", "dairy"),
        ),

        // ═══════════════════════════════════════
        // NUTS & SEEDS
        // ═══════════════════════════════════════
        "nuts" to listOf(
            FoodEntry("Almonds (20)", 3, "small handful", "nuts"),
            FoodEntry("Cashews (15)", 8, "small handful", "nuts"),
            FoodEntry("Peanuts", 4, "small handful", "nuts"),
            FoodEntry("Mixed nuts", 5, "¼ cup", "nuts"),
            FoodEntry("Peanut butter", 3, "1 tbsp", "nuts"),
            FoodEntry("Almond butter", 3, "1 tbsp", "nuts"),
            FoodEntry("Hummus", 5, "2 tbsp", "nuts"),
            FoodEntry("Hummus + carrots", 12, "2 tbsp + sticks", "nuts"),
        ),
    )

    /** Flat list of all foods for search/filter */
    val allFoods: List<FoodEntry> = foods.values.flatten()

    /** Search by name (case-insensitive, partial match) */
    fun search(query: String): List<FoodEntry> {
        if (query.length < 2) return emptyList()
        val terms = query.lowercase().split(" ").filter { it.isNotEmpty() }
        return allFoods.filter { food ->
            terms.all { term ->
                food.name.lowercase().contains(term) ||
                food.serve.lowercase().contains(term) ||
                food.category.lowercase().contains(term)
            }
        }.take(25)
    }
}
