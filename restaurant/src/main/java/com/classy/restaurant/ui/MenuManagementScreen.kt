package com.classy.restaurant.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Checkbox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.ui.draw.scale
import com.classy.common.model.Ingredient
import com.classy.common.model.MenuItem
import com.classy.common.ui.theme.SoftGreen
import com.classy.common.ui.theme.SoftRed

@Composable
fun MenuManagementScreen(
    menuItems: List<MenuItem>,
    onAddItem: (MenuItem) -> Unit,
    onRemoveItem: (String) -> Unit,
    onToggleAvailability: (String) -> Unit,
    onUpdateItem: (MenuItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<MenuItem?>(null) }
    val categories = menuItems.map { it.category }.distinct()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Item")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header
            Text(
                text = "Menu Items (${menuItems.size})",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(16.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { category ->
                    val categoryItems = menuItems.filter { it.category == category }

                    item {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }

                    items(
                        items = categoryItems,
                        key = { it.id }
                    ) { menuItem ->
                        MenuItemCard(
                            item = menuItem,
                            onToggleAvailability = { onToggleAvailability(menuItem.id) },
                            onDelete = { onRemoveItem(menuItem.id) },
                            onEdit = { editingItem = menuItem }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }

    if (showAddDialog) {
        AddMenuItemDialog(
            existingCategories = categories,
            onDismiss = { showAddDialog = false },
            onAdd = { item ->
                onAddItem(item)
                showAddDialog = false
            }
        )
    }

    editingItem?.let { item ->
        EditMenuItemDialog(
            item = item,
            existingCategories = categories,
            onDismiss = { editingItem = null },
            onUpdate = { updated ->
                onUpdateItem(updated)
                editingItem = null
            }
        )
    }
}

@Composable
private fun MenuItemCard(
    item: MenuItem,
    onToggleAvailability: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .animateContentSize(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isAvailable)
                MaterialTheme.colorScheme.surface
            else
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textDecoration = if (!item.isAvailable) TextDecoration.LineThrough else null
                    )
                    Text(
                        text = "$${String.format("%.2f", item.price)}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = item.isAvailable,
                        onCheckedChange = { onToggleAvailability() },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = SoftGreen,
                            uncheckedTrackColor = SoftRed.copy(alpha = 0.5f)
                        )
                    )
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(
                            if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Expand"
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Category: ${item.category}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (item.ingredients.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Ingredients:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            item.ingredients.forEach { ingredient ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = ingredient.name,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (ingredient.isAvailable)
                                            MaterialTheme.colorScheme.onSurface
                                        else
                                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                        textDecoration = if (!ingredient.isAvailable) TextDecoration.LineThrough else null
                                    )
                                    Text(
                                        text = if (ingredient.isAvailable) "In Stock" else "Out of Stock",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (ingredient.isAvailable) SoftGreen else SoftRed,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onEdit) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Edit",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = onDelete) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = SoftRed
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddMenuItemDialog(
    existingCategories: List<String>,
    onDismiss: () -> Unit,
    onAdd: (MenuItem) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(existingCategories.firstOrNull() ?: "Starters") }
    var categoryExpanded by remember { mutableStateOf(false) }
    var ingredients by remember { mutableStateOf<List<Ingredient>>(emptyList()) }

    val allCategories = (existingCategories + listOf("Starters", "Main Courses", "Desserts", "Drinks")).distinct()
    val scrollState = rememberScrollState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Menu Item") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Price ($)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = !categoryExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedCategory,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        allCategories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category) },
                                onClick = {
                                    selectedCategory = category
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                IngredientsManager(
                    ingredients = ingredients,
                    onIngredientsChange = { ingredients = it }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val parsedPrice = price.toDoubleOrNull() ?: 0.0
                    if (name.isNotBlank() && parsedPrice > 0) {
                        val newItem = MenuItem(
                            id = System.currentTimeMillis().toString(),
                            name = name,
                            description = description,
                            price = parsedPrice,
                            category = selectedCategory,
                            ingredients = ingredients
                        )
                        onAdd(newItem)
                    }
                },
                enabled = name.isNotBlank() && (price.toDoubleOrNull() ?: 0.0) > 0
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditMenuItemDialog(
    item: MenuItem,
    existingCategories: List<String>,
    onDismiss: () -> Unit,
    onUpdate: (MenuItem) -> Unit
) {
    var name by remember { mutableStateOf(item.name) }
    var description by remember { mutableStateOf(item.description) }
    var price by remember { mutableStateOf(item.price.toString()) }
    var selectedCategory by remember { mutableStateOf(item.category) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var ingredients by remember { mutableStateOf(item.ingredients) }

    val allCategories = (existingCategories + listOf("Starters", "Main Courses", "Desserts", "Drinks")).distinct()
    val scrollState = rememberScrollState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Menu Item") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Price ($)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = !categoryExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedCategory,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        allCategories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category) },
                                onClick = {
                                    selectedCategory = category
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                IngredientsManager(
                    ingredients = ingredients,
                    onIngredientsChange = { ingredients = it }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val parsedPrice = price.toDoubleOrNull() ?: 0.0
                    if (name.isNotBlank() && parsedPrice > 0) {
                        val updatedItem = item.copy(
                            name = name,
                            description = description,
                            price = parsedPrice,
                            category = selectedCategory,
                            ingredients = ingredients
                        )
                        onUpdate(updatedItem)
                    }
                },
                enabled = name.isNotBlank() && (price.toDoubleOrNull() ?: 0.0) > 0
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun IngredientsManager(
    ingredients: List<Ingredient>,
    onIngredientsChange: (List<Ingredient>) -> Unit
) {
    var newIngredientName by remember { mutableStateOf("") }

    Column {
        Text(
            text = "Ingredients",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = newIngredientName,
                onValueChange = { newIngredientName = it },
                placeholder = { Text("New ingredient...") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (newIngredientName.isNotBlank()) {
                        val updated = ingredients + Ingredient(newIngredientName.trim(), true)
                        onIngredientsChange(updated)
                        newIngredientName = ""
                    }
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Ingredient", tint = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ingredients.forEachIndexed { index, ingredient ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = {
                                val updated = ingredients.toMutableList().apply { removeAt(index) }
                                onIngredientsChange(updated)
                            }
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = SoftRed)
                        }
                        Text(
                            text = ingredient.name,
                            style = MaterialTheme.typography.bodyMedium,
                            textDecoration = if (!ingredient.isAvailable) TextDecoration.LineThrough else null
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Required toggle
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Req",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Checkbox(
                                checked = ingredient.isRequired,
                                onCheckedChange = { isChecked ->
                                    val updated = ingredients.toMutableList().apply {
                                        this[index] = this[index].copy(isRequired = isChecked)
                                    }
                                    onIngredientsChange(updated)
                                },
                                modifier = Modifier.scale(0.8f)
                            )
                        }

                        // Stock toggle
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (ingredient.isAvailable) "In Stock" else "Out of Stock",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (ingredient.isAvailable) SoftGreen else SoftRed,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                            Switch(
                                checked = ingredient.isAvailable,
                                onCheckedChange = { isChecked ->
                                    val updated = ingredients.toMutableList().apply {
                                        this[index] = this[index].copy(isAvailable = isChecked)
                                    }
                                    onIngredientsChange(updated)
                                },
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = SoftGreen,
                                    uncheckedTrackColor = SoftRed.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier.scale(0.7f)
                            )
                        }
                    }
                }
            }
        }
    }
}
