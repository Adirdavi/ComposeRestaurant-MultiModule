package com.classy.restaurant

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.classy.common.BaseRestaurantActivity
import com.classy.restaurant.ui.MenuManagementScreen
import com.classy.restaurant.ui.OrderManagementScreen
import com.classy.restaurant.ui.StatisticsScreen

/**
 * Restaurant staff application.
 * Inherits from BaseRestaurantActivity and provides:
 * - Menu management (add/edit/delete/toggle items)
 * - Order management (view and update order statuses)
 * - Statistics dashboard
 */
class RestaurantActivity : BaseRestaurantActivity() {

    override fun getAppTitle(): String = "Restaurant Manager"

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun AppContent() {
        var selectedTab by remember { mutableIntStateOf(0) }

        val tabs = listOf("Menu", "Orders", "Stats")
        val icons = listOf(
            Icons.Default.RestaurantMenu,
            Icons.AutoMirrored.Filled.ListAlt,
            Icons.Default.BarChart
        )

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(getAppTitle()) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    tabs.forEachIndexed { index, title ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(icons[index], contentDescription = title) },
                            label = { Text(title) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (selectedTab) {
                    0 -> MenuManagementScreen(
                        menuItems = menuItems,
                        onAddItem = { item -> addMenuItem(item) },
                        onRemoveItem = { itemId ->
                            removeMenuItem(itemId)
                            showToast("Item removed")
                        },
                        onToggleAvailability = { itemId ->
                            toggleMenuItemAvailability(itemId)
                        },
                        onUpdateItem = { updatedItem ->
                            updateMenuItem(updatedItem)
                            showToast("Item updated")
                        }
                    )
                    1 -> OrderManagementScreen(
                        orders = orders,
                        onUpdateStatus = { orderId, newStatus ->
                            updateOrderStatus(orderId, newStatus)
                            showToast("Order status updated: ${newStatus.displayName}")
                        }
                    )
                    2 -> StatisticsScreen(
                        orders = orders,
                        menuItems = menuItems
                    )
                }
            }
        }
    }
}
