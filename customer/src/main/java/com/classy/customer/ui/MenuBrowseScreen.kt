package com.classy.customer.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.TextButton
import com.classy.common.model.Ingredient
import com.classy.common.model.MenuItem
import com.classy.common.ui.theme.SoftGreen
import com.classy.common.ui.theme.SoftRed

@Composable
fun MenuBrowseScreen(
    menuItems: List<MenuItem>,
    onAddToCart: (MenuItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var customizingItem by remember { mutableStateOf<MenuItem?>(null) }

    val categories = listOf("All") + menuItems.map { it.category }.distinct()
    val filteredItems = menuItems.filter { item ->
        val matchesSearch = searchQuery.isBlank() ||
            item.name.contains(searchQuery, ignoreCase = true) ||
            item.description.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategory == "All" || item.category == selectedCategory
        matchesSearch && matchesCategory
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search menu...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            singleLine = true,
            shape = MaterialTheme.shapes.large
        )

        // Category filter chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            items(categories) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = {
                        Text(text = category)
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        // Results count
        Text(
            text = "${filteredItems.size} items",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Menu items list
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(
                items = filteredItems,
                key = { it.id }
            ) { item ->
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + scaleIn(initialScale = 0.95f)
                ) {
                    MenuItemCard(
                        item = item,
                        onAddToCart = {
                            val isDrink = item.category.trim().lowercase().let { cat ->
                                cat == "drinks" || 
                                cat == "beverages" || 
                                cat == "שתייה" || 
                                cat == "שתיה" || 
                                cat == "משקאות" || 
                                cat == "משקה" || 
                                cat.contains("drink") || 
                                cat.contains("beverage") || 
                                cat.contains("שתיה") || 
                                cat.contains("שתייה") || 
                                cat.contains("משקה") || 
                                cat.contains("משקאות")
                            }
                            val isDessert = item.category.trim().lowercase().let { cat ->
                                cat == "desserts" || 
                                cat == "dessert" || 
                                cat == "קינוחים" || 
                                cat == "קינוח" ||
                                cat.contains("dessert") ||
                                cat.contains("קינוח")
                            }
                            val hasIceCream = item.ingredients.any { ingredient ->
                                val name = ingredient.name.lowercase()
                                name.contains("ice cream") || name.contains("גלידה")
                            }
                            val shouldBypassDialog = isDrink || (isDessert && !hasIceCream)

                            if (item.ingredients.isNotEmpty() && !shouldBypassDialog) {
                                customizingItem = item
                            } else {
                                onAddToCart(item)
                            }
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    customizingItem?.let { item ->
        CustomizeDishDialog(
            item = item,
            onDismiss = { customizingItem = null },
            onAddToCart = { customizedItem ->
                onAddToCart(customizedItem)
                customizingItem = null
            }
        )
    }
}

@Composable
private fun MenuItemCard(
    item: MenuItem,
    onAddToCart: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (item.ingredients.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    val ingredientsText = buildAnnotatedString {
                        append("Ingredients: ")
                        item.ingredients.forEachIndexed { index, ingredient ->
                            val name = ingredient.name
                            if (ingredient.isAvailable) {
                                append(name)
                            } else {
                                withStyle(style = SpanStyle(textDecoration = TextDecoration.LineThrough, color = SoftRed)) {
                                    append(name)
                                }
                                withStyle(style = SpanStyle(color = SoftRed, fontWeight = FontWeight.Bold)) {
                                    append(" (Out)")
                                }
                            }
                            if (index < item.ingredients.size - 1) {
                                append(", ")
                            }
                        }
                    }
                    Text(
                        text = ingredientsText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$${String.format("%.2f", item.price)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            IconButton(onClick = onAddToCart) {
                Icon(
                    Icons.Default.AddCircle,
                    contentDescription = "Add to cart",
                    tint = SoftGreen,
                    modifier = Modifier.height(36.dp).width(36.dp)
                )
            }
        }
    }
}

@Composable
private fun CustomizeDishDialog(
    item: MenuItem,
    onDismiss: () -> Unit,
    onAddToCart: (MenuItem) -> Unit
) {
    var ingredients by remember { mutableStateOf(item.ingredients) }
    
    val availableIngredients = ingredients.filter { it.isAvailable }
    val selectedCount = availableIngredients.count { it.isSelected }
    val deselectedCount = availableIngredients.count { !it.isSelected }
    
    // Limits and validations
    val isLimitReached = deselectedCount >= 2
    val isAddEnabled = selectedCount > 0 && deselectedCount <= 2

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Customize ${item.name}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Select ingredients to include in your dish (remove up to 2):",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))

                ingredients.forEachIndexed { index, ingredient ->
                    val isLastSelected = ingredient.isSelected && selectedCount == 1 && ingredient.isAvailable
                    val isLocked = ingredient.isRequired || isLastSelected
                    val isRowClickable = ingredient.isAvailable && !isLocked && !(isLimitReached && ingredient.isSelected)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = isRowClickable) {
                                ingredients = ingredients.toMutableList().apply {
                                    this[index] = this[index].copy(isSelected = !this[index].isSelected)
                                }
                            }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = ingredient.isSelected && ingredient.isAvailable,
                                onCheckedChange = { isChecked ->
                                    ingredients = ingredients.toMutableList().apply {
                                        this[index] = this[index].copy(isSelected = isChecked)
                                    }
                                },
                                enabled = isRowClickable
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = ingredient.name,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (ingredient.isAvailable) 
                                    MaterialTheme.colorScheme.onSurface 
                                else 
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                textDecoration = if (!ingredient.isAvailable) TextDecoration.LineThrough else null
                            )
                        }

                        if (!ingredient.isAvailable) {
                            Text(
                                text = "(Unavailable)",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftRed,
                                fontWeight = FontWeight.Bold
                            )
                        } else if (ingredient.isRequired) {
                            Text(
                                text = "Required",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else if (isLastSelected) {
                            Text(
                                text = "Required",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                if (isLimitReached) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Limit reached: You can remove a maximum of 2 ingredients.",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (!isAddEnabled && selectedCount == 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Error: You must select at least one ingredient to order.",
                        color = SoftRed,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (isAddEnabled) {
                        onAddToCart(item.copy(ingredients = ingredients))
                    }
                },
                enabled = isAddEnabled
            ) {
                Text("Add to Cart")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}


