package com.eveningoutpost.dexdrip.glucomate.ui.screens.food

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eveningoutpost.dexdrip.glucomate.data.model.AustralianFoodDB
import com.eveningoutpost.dexdrip.glucomate.data.model.CustomFood
import com.eveningoutpost.dexdrip.glucomate.data.model.FoodEntry
import com.eveningoutpost.dexdrip.glucomate.data.model.FoodResult
import com.eveningoutpost.dexdrip.glucomate.ui.anim.pressClickable
import com.eveningoutpost.dexdrip.glucomate.ui.anim.reduceMotion
import com.eveningoutpost.dexdrip.glucomate.ui.anim.rememberHaptics
import com.eveningoutpost.dexdrip.glucomate.ui.components.*
import com.eveningoutpost.dexdrip.glucomate.ui.theme.GlucoMateColors
import com.eveningoutpost.dexdrip.glucomate.ui.theme.GlucoMateTheme
import com.eveningoutpost.dexdrip.glucomate.ui.theme.Radius
import com.eveningoutpost.dexdrip.glucomate.ui.theme.Space
import com.eveningoutpost.dexdrip.glucomate.ui.theme.Touch
import com.eveningoutpost.dexdrip.glucomate.ui.theme.Type
import com.eveningoutpost.dexdrip.glucomate.viewmodel.MealItem

@Composable
fun FoodScreen(mealItems: List<MealItem>, totalCarbs: Int, searchQuery: String, searchResults: List<FoodResult>, isSearching: Boolean, searchError: String? = null, customFoods: List<CustomFood> = emptyList(), ausnutSearch: (String) -> List<FoodEntry> = { emptyList() }, onQueryChange: (String) -> Unit, onClearSearch: () -> Unit, onAddMealItem: (String, Int, String) -> Unit, onRemoveMealItem: (String) -> Unit, onDeleteCustomFood: (Long) -> Unit = {}, onSaveFood: (String, Int, String) -> Unit = { _, _, _ -> }, onLogCarbsOnly: () -> Unit = {}, onNavigateToDose: () -> Unit) {
    val c = GlucoMateTheme.colors; val haptics = rememberHaptics(); val rm = reduceMotion()
    var selectedCat by remember { mutableStateOf<String?>(null) }
    var mode by remember { mutableStateOf("manual") }
    var localQuery by remember { mutableStateOf("") }
    val modes = listOf("manual" to "Manual", "browse" to "Browse", "search" to "Search")
    val modeIndex = modes.indexOfFirst { it.first == mode }.coerceAtLeast(0)

    Column(Modifier.fillMaxSize().padding(horizontal = Space.xl).padding(bottom = 90.dp)) {
        Spacer(Modifier.height(6.dp))

        // ═══ MEAL TRAY ═══
        if (mealItems.isNotEmpty()) {
            GMCard(Modifier.border(1.dp, c.food.copy(alpha = 0.3f), RoundedCornerShape(Radius.lg))) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    SectionLabel("MEAL TRAY", c.food)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("$totalCarbs", fontSize = Type.value, fontFamily = Mono, fontWeight = FontWeight.Bold, color = c.food)
                        Text("g total", fontSize = Type.captionSm, color = c.textSecondary, modifier = Modifier.padding(start = 2.dp, bottom = 2.dp))
                    }
                }
                Spacer(Modifier.height(Space.xs))
                mealItems.forEach { item ->
                    val saved = customFoods.any { it.name.equals(item.name.trim(), ignoreCase = true) && it.carbs == item.carbs }
                    Row(Modifier.fillMaxWidth().heightIn(min = 40.dp), Arrangement.spacedBy(Space.sm), Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(item.name, fontSize = Type.caption, color = c.textPrimary, maxLines = 1)
                            if (item.note.isNotEmpty()) Text(item.note, fontSize = 9.sp, color = c.textDim, maxLines = 1)
                        }
                        Text("${item.carbs}g", fontSize = Type.caption, fontFamily = Mono, fontWeight = FontWeight.SemiBold, color = c.food)
                        // Explicit save-to-My-Foods (replaces the old silent auto-save). Filled star = already saved.
                        Box(Modifier.size(Touch.min).clip(CircleShape)
                            .pressClickable(enabled = !saved && item.carbs > 0) { haptics.tick(); onSaveFood(item.name, item.carbs, item.note) }
                            .semantics { contentDescription = if (saved) "Saved to My Foods" else "Save ${item.name} to My Foods" },
                            contentAlignment = Alignment.Center) {
                            Text(if (saved) "★" else "☆", fontSize = Type.body, color = if (saved) c.food else c.textDim)
                        }
                        Box(Modifier.size(Touch.min).clip(CircleShape).clickable { onRemoveMealItem(item.id) }
                            .semantics { contentDescription = "Remove ${item.name}" }, contentAlignment = Alignment.Center) {
                            Text("✕", fontSize = Type.caption, color = c.textDim)
                        }
                    }
                }
                Spacer(Modifier.height(Space.md))
                var carbsLogged by remember { mutableStateOf(false) }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.sm)) {
                    Box(Modifier.weight(1f).heightIn(min = Touch.min).clip(RoundedCornerShape(Radius.md)).background(c.food).pressClickable { haptics.tick(); onNavigateToDose() }.padding(vertical = Space.md), contentAlignment = Alignment.Center) {
                        Text("Calculate dose →", fontSize = Type.caption, fontWeight = FontWeight.SemiBold, color = Color.White)
                    }
                    if (!carbsLogged) {
                        Box(Modifier.weight(1f).heightIn(min = Touch.min).clip(RoundedCornerShape(Radius.md)).background(Color.Transparent).border(1.dp, c.food.copy(alpha = 0.5f), RoundedCornerShape(Radius.md))
                            .pressClickable { haptics.tick(); onLogCarbsOnly(); carbsLogged = true }.padding(vertical = Space.md), contentAlignment = Alignment.Center) {
                            Text("Log carbs only", fontSize = Type.caption, fontWeight = FontWeight.SemiBold, color = c.food)
                        }
                    } else {
                        Box(Modifier.weight(1f).heightIn(min = Touch.min).clip(RoundedCornerShape(Radius.md)).background(c.inRangeDim).padding(vertical = Space.md), contentAlignment = Alignment.Center) {
                            Text("✓ Logged", fontSize = Type.caption, fontWeight = FontWeight.SemiBold, color = c.inRange)
                        }
                    }
                }
            }
            Spacer(Modifier.height(Space.md))
        }

        // ═══ MODE TOGGLE — segmented control with a sliding selection pill ═══
        BoxWithConstraints(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(c.elevated).padding(3.dp)) {
            val cellW = maxWidth / modes.size
            val pillX by animateDpAsState(
                targetValue = cellW * modeIndex,
                animationSpec = if (rm) snap() else spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
                label = "modePill"
            )
            Box(Modifier.offset(x = pillX).width(cellW).height(32.dp).clip(RoundedCornerShape(8.dp)).background(c.card))
            Row(Modifier.fillMaxWidth().height(32.dp)) {
                modes.forEach { (m, l) ->
                    val selected = mode == m
                    Box(Modifier.weight(1f).fillMaxHeight()
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                            if (mode != m) { haptics.tick(); mode = m; selectedCat = null }
                        },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(l, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (selected) c.textPrimary else c.textDim)
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        // ═══════════════════════════════════════
        // MANUAL ENTRY
        // ═══════════════════════════════════════
        if (mode == "manual") {
            var manualName by remember { mutableStateOf("") }
            var manualCarbs by remember { mutableStateOf("") }
            var added by remember { mutableStateOf(false) }

            GMCard {
                SectionLabel("ENTER CARBS MANUALLY")
                Text("Type the food name and carb count.", fontSize = Type.eyebrow, color = c.textDim, modifier = Modifier.padding(bottom = Space.md))
                TextField(
                    value = manualName, onValueChange = { manualName = it; added = false },
                    placeholder = { Text("Food name (e.g. Toast)", color = c.textDim, fontSize = Type.caption) },
                    singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(Radius.md),
                    colors = TextFieldDefaults.colors(focusedContainerColor = c.elevated, unfocusedContainerColor = c.elevated, focusedTextColor = c.textPrimary, cursorColor = c.food, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent)
                )
                Spacer(Modifier.height(Space.sm))
                TextField(
                    value = manualCarbs, onValueChange = { manualCarbs = it.filter { ch -> ch.isDigit() }; added = false },
                    placeholder = { Text("Carbs in grams (e.g. 30)", color = c.textDim, fontSize = Type.caption) },
                    singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(Radius.md),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = TextFieldDefaults.colors(focusedContainerColor = c.elevated, unfocusedContainerColor = c.elevated, focusedTextColor = c.textPrimary, cursorColor = c.food, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent)
                )
                Spacer(Modifier.height(Space.md))
                val carbsInt = manualCarbs.toIntOrNull()
                val canAdd = manualName.isNotBlank() && carbsInt != null && carbsInt > 0
                if (added) {
                    Box(Modifier.fillMaxWidth().heightIn(min = Touch.min).clip(RoundedCornerShape(Radius.md)).background(c.inRangeDim), contentAlignment = Alignment.Center) {
                        Text("✓ Added to meal tray", fontSize = Type.caption, fontWeight = FontWeight.Medium, color = c.inRange)
                    }
                } else {
                    Box(Modifier.fillMaxWidth().heightIn(min = Touch.min).clip(RoundedCornerShape(Radius.md)).background(if (canAdd) c.food else c.elevated)
                        .pressClickable(enabled = canAdd) { if (canAdd) { haptics.tick(); onAddMealItem(manualName.trim(), carbsInt!!, "Manual entry"); added = true; manualName = ""; manualCarbs = "" } }
                        .padding(vertical = Space.md), contentAlignment = Alignment.Center) {
                        Text("Add ${carbsInt ?: 0}g to meal", fontSize = Type.bodySm, fontWeight = FontWeight.SemiBold, color = if (canAdd) Color.White else c.textDim)
                    }
                }
            }
            Spacer(Modifier.height(Space.md))
            Text("QUICK ADD", fontSize = Type.captionSm, fontWeight = FontWeight.SemiBold, color = c.textDim, letterSpacing = 1.sp, modifier = Modifier.padding(bottom = Space.sm))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.sm)) {
                listOf(10 to "Snack", 20 to "Light", 40 to "Medium", 60 to "Large").forEach { (carbs, label) ->
                    Box(Modifier.weight(1f).height(Touch.row).clip(RoundedCornerShape(Radius.md)).background(c.card).border(1.dp, c.border, RoundedCornerShape(Radius.md))
                        .pressClickable { haptics.tick(); onAddMealItem("$label meal", carbs, "Quick add ${carbs}g") }, contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${carbs}g", fontSize = Type.body, fontFamily = Mono, fontWeight = FontWeight.Bold, color = c.food)
                            Text(label, fontSize = 9.sp, color = c.textDim)
                        }
                    }
                }
            }
        }

        // ═══════════════════════════════════════
        // BROWSE — Australian Food Database
        // ═══════════════════════════════════════
        if (mode == "browse") {
            if (selectedCat == null) {
                // Filter within browse — same SearchField (with clear) as API search
                SearchField(
                    value = localQuery, onValueChange = { localQuery = it }, onClear = { localQuery = "" },
                    placeholder = "Filter foods (e.g. weet-bix, pie, coffee)", c = c
                )
                Spacer(Modifier.height(Space.sm))

                if (localQuery.length >= 2) {
                    // Unified search: custom foods + curated AU list + authoritative FSANZ data
                    val terms = localQuery.lowercase().split(" ").filter { it.isNotEmpty() }
                    val customMatches = remember(localQuery, customFoods) {
                        customFoods.filter { food -> terms.all { t -> food.name.lowercase().contains(t) || food.serve.lowercase().contains(t) } }
                    }
                    val dbMatches = remember(localQuery) { AustralianFoodDB.search(localQuery) }
                    val fsanzMatches = remember(localQuery) { ausnutSearch(localQuery) }
                    val totalMatches = customMatches.size + dbMatches.size + fsanzMatches.size

                    if (totalMatches == 0) {
                        SearchStatus(c) {
                            Text("No matches", fontSize = Type.caption, fontWeight = FontWeight.Medium, color = c.textPrimary)
                            Text("Nothing for \"$localQuery\"", fontSize = Type.captionSm, color = c.textDim, modifier = Modifier.padding(top = Space.xxs))
                        }
                    } else {
                        Text("$totalMatches match${if (totalMatches > 1) "es" else ""}", fontSize = Type.captionSm, color = c.textDim, modifier = Modifier.padding(bottom = Space.xs))
                        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Space.sm)) {
                            if (customMatches.isNotEmpty()) {
                                item { FoodSectionLabel("MY FOODS", c.food, c) }
                                items(customMatches) { food -> CustomFoodRow(food, c, onAddMealItem, onDeleteCustomFood) }
                            }
                            if (dbMatches.isNotEmpty()) {
                                item { FoodSectionLabel("COMMON FOODS", c.textDim, c) }
                                items(dbMatches) { food -> FoodEntryRow(food, c, onAddMealItem) }
                            }
                            if (fsanzMatches.isNotEmpty()) {
                                item { FoodSectionLabel("AUSTRALIAN FOOD DATA · FSANZ", c.inRange, c) }
                                items(fsanzMatches) { food -> FoodEntryRow(food, c, onAddMealItem) }
                            }
                        }
                    }
                } else {
                    // Show My Foods at top + category grid
                    if (customFoods.isNotEmpty()) {
                        Row(Modifier.fillMaxWidth().padding(bottom = Space.sm), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                            Text("★ MY FOODS", fontSize = Type.captionSm, fontWeight = FontWeight.SemiBold, color = c.food, letterSpacing = 1.sp)
                            if (customFoods.size > 4) Text("View all ${customFoods.size} →", fontSize = Type.captionSm, color = c.food,
                                modifier = Modifier.pressClickable { selectedCat = "custom" }.padding(vertical = Space.xxs))
                        }
                        // Top 4 most-used custom foods as quick chips (2 columns, name + carb pill)
                        customFoods.take(4).chunked(2).forEach { row ->
                            Row(Modifier.fillMaxWidth().padding(bottom = Space.sm), horizontalArrangement = Arrangement.spacedBy(Space.sm)) {
                                row.forEach { food ->
                                    Row(Modifier.weight(1f).heightIn(min = Touch.min).clip(RoundedCornerShape(Radius.md)).background(c.card).border(1.dp, c.food.copy(alpha = 0.3f), RoundedCornerShape(Radius.md))
                                        .pressClickable { haptics.tick(); onAddMealItem(food.name, food.carbs, food.serve) }.padding(horizontal = Space.md, vertical = Space.sm),
                                        verticalAlignment = Alignment.CenterVertically) {
                                        Text(food.name, fontSize = Type.caption, fontWeight = FontWeight.Medium, color = c.textPrimary, maxLines = 1, modifier = Modifier.weight(1f))
                                        Text("${food.carbs}g", fontSize = Type.caption, fontFamily = Mono, fontWeight = FontWeight.Bold, color = c.food, modifier = Modifier.padding(start = Space.xs))
                                    }
                                }
                                repeat(2 - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                        Spacer(Modifier.height(Space.xs))
                    }
                    Row(Modifier.fillMaxWidth().padding(bottom = Space.sm), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text("BROWSE CATEGORIES", fontSize = Type.captionSm, fontWeight = FontWeight.SemiBold, color = c.textSecondary, letterSpacing = 1.sp)
                        Text("${AustralianFoodDB.allFoods.size} foods", fontSize = Type.captionSm, color = c.textDim)
                    }
                    LazyVerticalGrid(GridCells.Fixed(2), Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(Space.sm), verticalArrangement = Arrangement.spacedBy(Space.sm)) {
                        items(AustralianFoodDB.categories) { (label, key) ->
                            val (emoji, name) = splitEmoji(label)
                            CategoryTile(emoji, name, AustralianFoodDB.foods[key]?.size ?: 0, c) { haptics.tick(); selectedCat = key }
                        }
                    }
                }
            } else if (selectedCat == "custom") {
                // Full custom foods list with delete
                BrowseHeader("★ My Foods (${customFoods.size})", c) { selectedCat = null; haptics.tick() }
                if (customFoods.isEmpty()) {
                    SearchStatus(c) {
                        Text("No saved foods yet", fontSize = Type.caption, fontWeight = FontWeight.Medium, color = c.textPrimary)
                        Text("Tap the ☆ on a meal item to save it here", fontSize = Type.captionSm, color = c.textDim, textAlign = TextAlign.Center, modifier = Modifier.padding(top = Space.xxs))
                    }
                } else {
                    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Space.sm)) {
                        items(customFoods) { food -> CustomFoodRow(food, c, onAddMealItem, onDeleteCustomFood) }
                    }
                }
            } else {
                // Show foods in selected category
                val catLabel = AustralianFoodDB.categories.firstOrNull { it.second == selectedCat }?.first ?: ""
                BrowseHeader(catLabel, c) { selectedCat = null; haptics.tick() }
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Space.sm)) {
                    items(AustralianFoodDB.foods[selectedCat] ?: emptyList()) { food ->
                        FoodEntryRow(food, c, onAddMealItem)
                    }
                }
            }
        }

        // ═══════════════════════════════════════
        // SEARCH — API (for packaged products)
        // ═══════════════════════════════════════
        if (mode == "search") {
            Text("Search packaged products globally", fontSize = Type.captionSm, color = c.textDim, modifier = Modifier.padding(bottom = Space.xs))
            SearchField(
                value = searchQuery, onValueChange = onQueryChange, onClear = onClearSearch,
                placeholder = "Search (e.g. Vegemite, Nutella)", c = c
            )
            Spacer(Modifier.height(Space.md))
            when {
                isSearching -> SearchStatus(c) {
                    CircularProgressIndicator(color = c.food, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.height(Space.md))
                    Text("Searching Open Food Facts…", fontSize = Type.caption, color = c.textSecondary)
                }
                searchResults.isNotEmpty() -> {
                    Text("${searchResults.size} result${if (searchResults.size > 1) "s" else ""}", fontSize = Type.captionSm, color = c.textDim, modifier = Modifier.padding(bottom = Space.xs))
                    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Space.sm)) {
                        items(searchResults) { food -> FoodResultRow(food, c, onAddMealItem) }
                    }
                }
                searchError != null -> SearchStatus(c) {
                    Text("⚠", fontSize = 24.sp, color = c.veryHigh)
                    Spacer(Modifier.height(Space.sm))
                    Text(searchError, fontSize = Type.caption, color = c.textSecondary, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(Space.md))
                    Text("Try Browse for common foods →", fontSize = Type.caption, color = c.food,
                        modifier = Modifier.pressClickable { mode = "browse"; localQuery = searchQuery }.padding(Space.xs))
                }
                searchQuery.length >= 2 -> SearchStatus(c) {
                    Text("No packaged products found", fontSize = Type.caption, fontWeight = FontWeight.Medium, color = c.textPrimary)
                    Spacer(Modifier.height(Space.xs))
                    Text("\"$searchQuery\" isn't in Open Food Facts", fontSize = Type.captionSm, color = c.textDim, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(Space.md))
                    Text("Try Browse for common foods →", fontSize = Type.caption, color = c.food,
                        modifier = Modifier.pressClickable { mode = "browse"; localQuery = searchQuery }.padding(Space.xs))
                }
                else -> SearchStatus(c) {
                    Text("🔍", fontSize = 22.sp)
                    Spacer(Modifier.height(Space.sm))
                    Text("Search for a packaged product", fontSize = Type.caption, color = c.textSecondary, textAlign = TextAlign.Center)
                    Text("Best for branded items with a barcode", fontSize = Type.captionSm, color = c.textDim, textAlign = TextAlign.Center, modifier = Modifier.padding(top = Space.xxs))
                }
            }
        }
    }
}

/** Consistent search text field with a leading 🔍 and a clear (✕) affordance when non-empty. */
@Composable
private fun SearchField(value: String, onValueChange: (String) -> Unit, onClear: () -> Unit, placeholder: String, c: GlucoMateColors) {
    TextField(
        value = value, onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = c.textDim, fontSize = Type.caption) },
        singleLine = true, modifier = Modifier.fillMaxWidth(),
        leadingIcon = { Text("🔍", fontSize = Type.caption, modifier = Modifier.padding(start = Space.xs)) },
        trailingIcon = {
            if (value.isNotEmpty()) Box(Modifier.size(Touch.min).clip(CircleShape).clickable { onClear() }.semantics { contentDescription = "Clear search" }, contentAlignment = Alignment.Center) {
                Text("✕", fontSize = Type.caption, color = c.textSecondary)
            }
        },
        shape = RoundedCornerShape(Radius.md),
        colors = TextFieldDefaults.colors(focusedContainerColor = c.card, unfocusedContainerColor = c.card, focusedTextColor = c.textPrimary, cursorColor = c.food, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent)
    )
}

/** Split a category label like "🍞 Bread & Toast" into (emoji, name). */
private fun splitEmoji(label: String): Pair<String, String> {
    val idx = label.indexOf(' ')
    return if (idx > 0) label.substring(0, idx) to label.substring(idx + 1) else "" to label
}

/** Clean left-aligned category tile: emoji, name, and an "N foods" sub-label. */
@Composable
private fun CategoryTile(emoji: String, name: String, count: Int, c: GlucoMateColors, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().height(84.dp)
            .clip(RoundedCornerShape(Radius.lg)).background(c.card)
            .border(1.dp, c.border, RoundedCornerShape(Radius.lg))
            .pressClickable { onClick() }
            .semantics { contentDescription = "$name, $count foods" }
            .padding(Space.md),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(emoji, fontSize = 22.sp)
        Column {
            Text(name, fontSize = Type.bodySm, fontWeight = FontWeight.SemiBold, color = c.textPrimary, maxLines = 2, lineHeight = 16.sp)
            Text("$count foods", fontSize = Type.captionSm, color = c.textDim, modifier = Modifier.padding(top = Space.xxs))
        }
    }
}

/** Small uppercase section divider used between result groups in unified search. */
@Composable
private fun FoodSectionLabel(text: String, color: Color, c: GlucoMateColors) {
    Text(text, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = color, letterSpacing = 1.sp,
        modifier = Modifier.padding(top = Space.xs, bottom = Space.xxs))
}

/** Back + title header used by the Browse sub-views (category list, My Foods list). */
@Composable
private fun BrowseHeader(title: String, c: GlucoMateColors, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(bottom = Space.sm), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Box(Modifier.heightIn(min = Touch.min).clip(RoundedCornerShape(Radius.sm)).pressClickable { onBack() }
            .semantics { contentDescription = "Back" }, contentAlignment = Alignment.CenterStart) {
            Text("← Back", fontSize = Type.caption, color = c.food, fontWeight = FontWeight.Medium)
        }
        Text(title, fontSize = Type.caption, fontWeight = FontWeight.SemiBold, color = c.textPrimary)
    }
}

/** Centered status container for search loading/empty/error states. */
@Composable
private fun SearchStatus(c: GlucoMateColors, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(Space.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        content = content,
    )
}

/** Trailing carb amount shown as a consistent pill across every food row. */
@Composable
private fun CarbPill(grams: Int, c: GlucoMateColors, sub: String? = null) {
    Column(horizontalAlignment = Alignment.End) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text("$grams", fontSize = Type.value, fontFamily = Mono, fontWeight = FontWeight.Bold, color = c.food)
            Text("g", fontSize = Type.captionSm, fontFamily = Mono, fontWeight = FontWeight.Bold, color = c.food, modifier = Modifier.padding(start = 1.dp, bottom = 1.dp))
        }
        if (sub != null) Text(sub, fontSize = 9.sp, color = c.textDim)
    }
}

/** Shared row scaffold: consistent height, radius, padding, press-scale, accessible label. */
@Composable
private fun FoodRowScaffold(
    c: GlucoMateColors,
    borderColor: Color,
    contentDesc: String,
    onClick: () -> Unit,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = Touch.row)
            .clip(RoundedCornerShape(Radius.md)).background(c.card)
            .border(1.dp, borderColor, RoundedCornerShape(Radius.md))
            .pressClickable { onClick() }
            .semantics { contentDescription = contentDesc }
            .padding(horizontal = Space.md, vertical = Space.sm),
        horizontalArrangement = Arrangement.spacedBy(Space.md),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
private fun FoodEntryRow(food: FoodEntry, c: GlucoMateColors, onAdd: (String, Int, String) -> Unit) {
    val haptics = rememberHaptics()
    FoodRowScaffold(c, c.border, "Add ${food.name}, ${food.carbs} grams", { haptics.tick(); onAdd(food.name, food.carbs, food.serve) }) {
        Column(Modifier.weight(1f)) {
            Text(food.name, fontSize = Type.bodySm, fontWeight = FontWeight.Medium, color = c.textPrimary, maxLines = 1)
            if (food.serve.isNotEmpty()) Text(food.serve, fontSize = Type.captionSm, color = c.textSecondary, modifier = Modifier.padding(top = Space.xxs))
        }
        CarbPill(food.carbs, c, sub = if (food.carbsLow != food.carbsHigh) "${food.carbsLow}–${food.carbsHigh}" else null)
    }
}

@Composable
private fun FoodResultRow(food: FoodResult, c: GlucoMateColors, onAdd: (String, Int, String) -> Unit) {
    val haptics = rememberHaptics()
    // Be honest about the basis: only say "per serve" when OFF actually gave a serving size,
    // otherwise the figure is per 100g and labelling it "per serve" would be misleading.
    val hasServe = food.servingSize.isNotBlank()
    val basis = if (hasServe) "per serve" else "per 100g"
    FoodRowScaffold(c, c.border, "Add ${food.name}, ${food.carbsPerServing} grams $basis",
        { haptics.tick(); onAdd(food.name, food.carbsPerServing, "${food.brand} · ${food.carbsPer100g}g/100g") }) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                Text(food.name, fontSize = Type.bodySm, fontWeight = FontWeight.Medium, color = c.textPrimary, maxLines = 1, modifier = Modifier.weight(1f, fill = false))
                if (food.source.contains("AU")) Text("AU", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = c.inRange,
                    modifier = Modifier.clip(RoundedCornerShape(Radius.sm)).background(c.inRangeDim).padding(horizontal = Space.xs, vertical = 1.dp))
            }
            Text(if (food.brand == "Unknown") (food.servingSize.ifBlank { "100g" }) else "${food.brand} · ${food.servingSize.ifBlank { "100g" }}",
                fontSize = Type.captionSm, color = c.textSecondary, maxLines = 1, modifier = Modifier.padding(top = Space.xxs))
        }
        CarbPill(food.carbsPerServing, c, sub = basis)
    }
}

@Composable
private fun CustomFoodRow(food: CustomFood, c: GlucoMateColors, onAdd: (String, Int, String) -> Unit, onDelete: (Long) -> Unit) {
    val haptics = rememberHaptics()
    FoodRowScaffold(c, c.food.copy(alpha = 0.25f), "Add saved food ${food.name}, ${food.carbs} grams",
        { haptics.tick(); onAdd(food.name, food.carbs, food.serve.ifEmpty { "Saved food" }) }) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                Text("★", fontSize = Type.captionSm, color = c.food)
                Text(food.name, fontSize = Type.bodySm, fontWeight = FontWeight.Medium, color = c.textPrimary, maxLines = 1, modifier = Modifier.weight(1f, fill = false))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Space.sm), modifier = Modifier.padding(top = Space.xxs)) {
                if (food.serve.isNotEmpty()) Text(food.serve, fontSize = Type.captionSm, color = c.textSecondary)
                Text("used ${food.useCount}×", fontSize = Type.captionSm, color = c.textDim)
            }
        }
        CarbPill(food.carbs, c)
        Box(Modifier.size(Touch.min).clip(CircleShape).clickable { onDelete(food.id) }.semantics { contentDescription = "Delete ${food.name}" }, contentAlignment = Alignment.Center) {
            Text("✕", fontSize = Type.caption, color = c.textDim)
        }
    }
}
