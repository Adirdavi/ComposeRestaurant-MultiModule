package com.classy.customer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.classy.common.BaseRestaurantActivity
import com.classy.common.model.MenuItem
import com.classy.common.model.Order
import com.classy.common.model.OrderItem
import com.classy.common.model.OrderStatus
import com.classy.customer.ui.MenuBrowseScreen
import com.classy.customer.ui.OrderTrackingScreen
import com.classy.customer.ui.PlaceOrderScreen

/**
 * Customer application.
 * Inherits from BaseRestaurantActivity and provides:
 * - Menu browsing with category filters
 * - Shopping cart and order placement
 * - Order tracking with status progress and rating
 */
class CustomerActivity : BaseRestaurantActivity() {

    /** Customer's shopping cart */
    private val cartItems = mutableStateListOf<OrderItem>()

    override fun getAppTitle(): String = "Restaurant Menu"

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun AppContent() {
        var selectedTab by remember { mutableIntStateOf(0) }

        val tabs = listOf("Menu", "Cart", "Orders")
        val icons = listOf(
            Icons.Default.RestaurantMenu,
            Icons.Default.ShoppingCart,
            Icons.Default.DeliveryDining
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
                            icon = {
                                if (index == 1 && cartItems.isNotEmpty()) {
                                    BadgedBox(
                                        badge = {
                                            Badge {
                                                Text("${cartItems.sumOf { it.quantity }}")
                                            }
                                        }
                                    ) {
                                        Icon(icons[index], contentDescription = title)
                                    }
                                } else {
                                    Icon(icons[index], contentDescription = title)
                                }
                            },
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
                    0 -> MenuBrowseScreen(
                        menuItems = menuItems.filter { it.isAvailable },
                        onAddToCart = { menuItem -> addToCart(menuItem) }
                    )
                    1 -> PlaceOrderScreen(
                        cartItems = cartItems,
                        onUpdateQuantity = { item, delta -> updateCartQuantity(item, delta) },
                        onRemoveFromCart = { item -> removeFromCart(item) },
                        onPlaceOrder = { name, notes ->
                            placeOrder(name, notes)
                            selectedTab = 2 // Switch to tracking tab
                        }
                    )
                    2 -> OrderTrackingScreen(
                        orders = orders,
                        onRateOrder = { orderId, rating ->
                            rateOrder(orderId, rating)
                            showToast("Thank you for your rating!")
                        }
                    )
                }
            }
        }
    }

    // =============================================
    // Cart management (customer-specific logic)
    // =============================================

    private fun addToCart(menuItem: MenuItem) {
        val existingIndex = cartItems.indexOfFirst {
            it.menuItem.id == menuItem.id && it.menuItem.ingredients == menuItem.ingredients
        }
        if (existingIndex != -1) {
            val existing = cartItems[existingIndex]
            cartItems[existingIndex] = existing.copy(quantity = existing.quantity + 1)
        } else {
            cartItems.add(OrderItem(menuItem, 1))
        }
        showToast("${menuItem.name} added to cart")
    }

    private fun updateCartQuantity(menuItem: MenuItem, delta: Int) {
        val index = cartItems.indexOfFirst {
            it.menuItem.id == menuItem.id && it.menuItem.ingredients == menuItem.ingredients
        }
        if (index != -1) {
            val newQty = cartItems[index].quantity + delta
            if (newQty > 0) {
                cartItems[index] = cartItems[index].copy(quantity = newQty)
            } else {
                cartItems.removeAt(index)
            }
        }
    }

    private fun removeFromCart(menuItem: MenuItem) {
        cartItems.removeAll {
            it.menuItem.id == menuItem.id && it.menuItem.ingredients == menuItem.ingredients
        }
    }

    private fun placeOrder(customerName: String, notes: String) {
        if (cartItems.isEmpty()) return

        val orderId = generateOrderId()
        val totalPrice = calculateTotalPrice(cartItems)

        val newOrder = Order(
            id = orderId,
            items = cartItems.toList(),
            customerName = customerName,
            status = OrderStatus.PENDING,
            totalPrice = totalPrice,
            timestamp = System.currentTimeMillis(),
            notes = notes
        )

        addOrder(newOrder)
        cartItems.clear()
        showToast("Order $orderId placed successfully!")
    }
}
