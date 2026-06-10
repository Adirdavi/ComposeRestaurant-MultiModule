package com.classy.common

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import com.classy.common.model.Ingredient
import com.classy.common.model.MenuItem
import com.classy.common.model.Order
import com.classy.common.model.OrderItem
import com.classy.common.model.OrderStatus
import com.classy.common.ui.theme.RestaurantTheme

/**
 * Abstract base activity for both restaurant and customer applications.
 * Provides shared data, logic, and UI theme setup.
 *
 * Both RestaurantActivity and CustomerActivity inherit from this class
 * and implement their own UI through the abstract AppContent() composable.
 */
abstract class BaseRestaurantActivity : ComponentActivity() {

    // =============================================
    // Abstract methods - must be implemented by each app
    // =============================================

    /** Returns the title displayed in the app's top bar */
    abstract fun getAppTitle(): String

    /** The main composable content of the app */
    @Composable
    abstract fun AppContent()

    // =============================================
    // Shared state - accessible by both apps
    // =============================================

    /** Shared menu items list - observable by Compose */
    protected val menuItems = mutableStateListOf<MenuItem>()

    /** Shared orders list - observable by Compose */
    protected val orders = mutableStateListOf<Order>()

    // =============================================
    // Shared logic - menu management
    // =============================================

    /** Add a new menu item */
    protected fun addMenuItem(item: MenuItem) {
        menuItems.add(item)
    }

    /** Remove a menu item by ID */
    protected fun removeMenuItem(itemId: String) {
        menuItems.removeAll { it.id == itemId }
    }

    /** Toggle a menu item's availability */
    protected fun toggleMenuItemAvailability(itemId: String) {
        val index = menuItems.indexOfFirst { it.id == itemId }
        if (index != -1) {
            menuItems[index] = menuItems[index].copy(
                isAvailable = !menuItems[index].isAvailable
            )
        }
    }

    /** Update a menu item */
    protected fun updateMenuItem(updatedItem: MenuItem) {
        val index = menuItems.indexOfFirst { it.id == updatedItem.id }
        if (index != -1) {
            menuItems[index] = updatedItem
        }
    }

    // =============================================
    // Shared logic - order management
    // =============================================

    /** Add a new order */
    protected fun addOrder(order: Order) {
        orders.add(order)
    }

    /** Update order status */
    protected fun updateOrderStatus(orderId: String, newStatus: OrderStatus) {
        val index = orders.indexOfFirst { it.id == orderId }
        if (index != -1) {
            orders[index] = orders[index].copy(status = newStatus)
        }
    }

    /** Rate an order (1-5 stars) */
    protected fun rateOrder(orderId: String, rating: Int) {
        val index = orders.indexOfFirst { it.id == orderId }
        if (index != -1) {
            orders[index] = orders[index].copy(rating = rating.coerceIn(1, 5))
        }
    }

    // =============================================
    // Shared utility functions
    // =============================================

    /** Show a short toast message */
    protected fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    /** Calculate total price from order items */
    protected fun calculateTotalPrice(items: List<OrderItem>): Double {
        return items.sumOf { it.menuItem.price * it.quantity }
    }

    /** Generate next order ID */
    protected fun generateOrderId(): String {
        val nextNum = (orders.maxOfOrNull {
            it.id.removePrefix("ORD-").toIntOrNull() ?: 0
        } ?: 0) + 1
        return "ORD-%03d".format(nextNum)
    }

    // =============================================
    // Sample data initialization
    // =============================================

    /** Initialize sample data for demonstration */
    protected fun initSampleData() {
        if (menuItems.isEmpty()) {
            menuItems.addAll(createSampleMenuItems())
        }
        if (orders.isEmpty()) {
            orders.addAll(createSampleOrders())
        }
    }

    private fun createSampleMenuItems(): List<MenuItem> {
        return listOf(
            // Starters
            MenuItem(
                "1", "Caesar Salad", "Fresh romaine lettuce with parmesan and croutons", 12.99, "Starters",
                ingredients = listOf(
                    Ingredient("Romaine Lettuce", isRequired = true),
                    Ingredient("Parmesan"),
                    Ingredient("Croutons"),
                    Ingredient("Caesar Dressing")
                )
            ),
            MenuItem(
                "2", "Bruschetta", "Toasted bread with tomatoes, basil, and olive oil", 9.99, "Starters",
                ingredients = listOf(
                    Ingredient("Grilled Bread", isRequired = true),
                    Ingredient("Tomatoes"),
                    Ingredient("Garlic"),
                    Ingredient("Fresh Basil"),
                    Ingredient("Olive Oil")
                )
            ),
            MenuItem(
                "3", "Hummus Plate", "Creamy hummus with warm pita bread", 8.99, "Starters",
                ingredients = listOf(
                    Ingredient("Hummus", isRequired = true),
                    Ingredient("Pita Bread"),
                    Ingredient("Olive Oil"),
                    Ingredient("Tahini")
                )
            ),
            // Main Courses
            MenuItem(
                "4", "Grilled Salmon", "Atlantic salmon with lemon butter sauce", 24.99, "Main Courses",
                ingredients = listOf(
                    Ingredient("Salmon Fillet", isRequired = true),
                    Ingredient("Lemon Butter"),
                    Ingredient("Asparagus"),
                    Ingredient("Garlic")
                )
            ),
            MenuItem(
                "5", "Beef Burger", "Angus beef with cheddar and special sauce", 18.99, "Main Courses",
                ingredients = listOf(
                    Ingredient("Beef Patty", isRequired = true),
                    Ingredient("Cheddar Cheese"),
                    Ingredient("Lettuce"),
                    Ingredient("Tomato"),
                    Ingredient("Burger Sauce")
                )
            ),
            MenuItem(
                "6", "Pasta Carbonara", "Spaghetti with pancetta and parmesan cream", 16.99, "Main Courses",
                ingredients = listOf(
                    Ingredient("Spaghetti", isRequired = true),
                    Ingredient("Pancetta"),
                    Ingredient("Egg Yolk"),
                    Ingredient("Parmesan Cream")
                )
            ),
            MenuItem(
                "7", "Chicken Shawarma", "Marinated chicken with tahini sauce", 15.99, "Main Courses",
                ingredients = listOf(
                    Ingredient("Chicken Shawarma", isRequired = true),
                    Ingredient("Tahini Sauce"),
                    Ingredient("Pita Bread"),
                    Ingredient("Pickles")
                )
            ),
            MenuItem(
                "8", "Margherita Pizza", "Classic tomato, mozzarella, and basil", 14.99, "Main Courses",
                ingredients = listOf(
                    Ingredient("Pizza Dough", isRequired = true),
                    Ingredient("Tomato Sauce"),
                    Ingredient("Mozzarella"),
                    Ingredient("Fresh Basil")
                )
            ),
            // Desserts
            MenuItem(
                "9", "Chocolate Lava Cake", "Warm chocolate cake with vanilla ice cream", 10.99, "Desserts",
                ingredients = listOf(
                    Ingredient("Chocolate Cake", isRequired = true),
                    Ingredient("Vanilla Ice Cream"),
                    Ingredient("Chocolate Fudge")
                )
            ),
            MenuItem(
                "10", "Crème Brûlée", "Classic French vanilla custard", 9.99, "Desserts",
                ingredients = listOf(
                    Ingredient("Vanilla Custard", isRequired = true),
                    Ingredient("Caramelized Sugar")
                )
            ),
            MenuItem(
                "11", "Tiramisu", "Italian coffee-flavored dessert", 11.99, "Desserts",
                ingredients = listOf(
                    Ingredient("Ladyfingers", isRequired = true),
                    Ingredient("Espresso"),
                    Ingredient("Mascarpone Cream"),
                    Ingredient("Cocoa Powder")
                )
            ),
            // Drinks
            MenuItem(
                "12", "Fresh Orange Juice", "Freshly squeezed oranges", 5.99, "Drinks",
                ingredients = listOf(Ingredient("Oranges", isRequired = true))
            ),
            MenuItem(
                "13", "Coca Cola", "Classic cola drink", 3.99, "Drinks",
                ingredients = listOf(
                    Ingredient("Coca Cola Syrup", isRequired = true),
                    Ingredient("Carbonated Water")
                )
            ),
            MenuItem(
                "14", "Sparkling Water", "Premium sparkling mineral water", 2.99, "Drinks",
                ingredients = listOf(Ingredient("Sparkling Water", isRequired = true))
            )
        )
    }

    private fun createSampleOrders(): List<Order> {
        val sampleItems = createSampleMenuItems()
        val itemMap = sampleItems.associateBy { it.id }
        return listOf(
            Order(
                id = "ORD-001",
                items = listOf(
                    OrderItem(itemMap["1"]!!, 1),
                    OrderItem(itemMap["4"]!!, 1)
                ),
                customerName = "David Cohen",
                status = OrderStatus.PREPARING,
                totalPrice = 37.98,
                timestamp = System.currentTimeMillis() - 1_800_000
            ),
            Order(
                id = "ORD-002",
                items = listOf(
                    OrderItem(itemMap["5"]!!, 2),
                    OrderItem(itemMap["13"]!!, 2)
                ),
                customerName = "Sarah Levi",
                status = OrderStatus.PENDING,
                totalPrice = 45.96,
                timestamp = System.currentTimeMillis() - 600_000
            ),
            Order(
                id = "ORD-003",
                items = listOf(
                    OrderItem(itemMap["6"]!!, 1),
                    OrderItem(itemMap["11"]!!, 1),
                    OrderItem(itemMap["14"]!!, 1)
                ),
                customerName = "Yoni Israeli",
                status = OrderStatus.READY,
                totalPrice = 31.97,
                timestamp = System.currentTimeMillis() - 3_600_000
            )
        )
    }

    // =============================================
    // Activity lifecycle - shared setup
    // =============================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initSampleData()
        enableEdgeToEdge()
        setContent {
            RestaurantTheme {
                AppContent()
            }
        }
    }
}
