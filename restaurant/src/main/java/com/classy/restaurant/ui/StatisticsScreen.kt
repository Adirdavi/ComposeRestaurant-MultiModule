package com.classy.restaurant.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.classy.common.model.MenuItem
import com.classy.common.model.Order
import com.classy.common.model.OrderStatus
import com.classy.common.ui.theme.Gold40
import com.classy.common.ui.theme.SoftBlue
import com.classy.common.ui.theme.SoftGreen
import com.classy.common.ui.theme.SoftOrange
import com.classy.common.ui.theme.SoftRed

@Composable
fun StatisticsScreen(
    orders: List<Order>,
    menuItems: List<MenuItem>,
    modifier: Modifier = Modifier
) {
    val totalOrders = orders.size
    val totalRevenue = orders.filter { it.status != OrderStatus.CANCELLED }
        .sumOf { it.totalPrice }
    val avgOrderValue = if (totalOrders > 0) totalRevenue / totalOrders else 0.0

    // Most popular item
    val itemCounts = mutableMapOf<String, Int>()
    orders.filter { it.status != OrderStatus.CANCELLED }.forEach { order ->
        order.items.forEach { orderItem ->
            val name = orderItem.menuItem.name
            itemCounts[name] = (itemCounts[name] ?: 0) + orderItem.quantity
        }
    }
    val mostPopular = itemCounts.maxByOrNull { it.value }

    // Status breakdown
    val statusCounts = OrderStatus.entries.associateWith { status ->
        orders.count { it.status == status }
    }

    // Category revenue
    val categoryRevenue = mutableMapOf<String, Double>()
    orders.filter { it.status != OrderStatus.CANCELLED }.forEach { order ->
        order.items.forEach { orderItem ->
            val cat = orderItem.menuItem.category
            categoryRevenue[cat] = (categoryRevenue[cat] ?: 0.0) +
                    (orderItem.menuItem.price * orderItem.quantity)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Dashboard",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        // Summary cards row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Total Orders",
                    value = "$totalOrders",
                    icon = Icons.Default.Receipt,
                    color = SoftBlue,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Revenue",
                    value = "$${String.format("%.0f", totalRevenue)}",
                    icon = Icons.Default.AttachMoney,
                    color = SoftGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Avg Order",
                    value = "$${String.format("%.1f", avgOrderValue)}",
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    color = SoftOrange,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Most Popular",
                    value = mostPopular?.key ?: "N/A",
                    icon = Icons.Default.Favorite,
                    color = SoftRed,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Order status breakdown
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Order Status Breakdown",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    statusCounts.forEach { (status, count) ->
                        val fraction = if (totalOrders > 0) count.toFloat() / totalOrders else 0f
                        val color = when (status) {
                            OrderStatus.PENDING -> SoftOrange
                            OrderStatus.PREPARING -> SoftBlue
                            OrderStatus.READY -> SoftGreen
                            OrderStatus.DELIVERED -> Color.Gray
                            OrderStatus.CANCELLED -> SoftRed
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = status.displayName,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.width(120.dp)
                            )
                            LinearProgressIndicator(
                                progress = { fraction },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(8.dp),
                                color = color,
                                trackColor = color.copy(alpha = 0.1f),
                                strokeCap = StrokeCap.Round
                            )
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(32.dp),
                                color = color
                            )
                        }
                    }
                }
            }
        }

        // Category revenue breakdown
        if (categoryRevenue.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Revenue by Category",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        val maxRevenue = categoryRevenue.values.maxOrNull() ?: 1.0

                        categoryRevenue.toList().sortedByDescending { it.second }.forEach { (category, revenue) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = category,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.width(120.dp)
                                )
                                LinearProgressIndicator(
                                    progress = { (revenue / maxRevenue).toFloat() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp),
                                    color = Gold40,
                                    trackColor = Gold40.copy(alpha = 0.1f),
                                    strokeCap = StrokeCap.Round
                                )
                                Text(
                                    text = "$${String.format("%.0f", revenue)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(52.dp),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Top items
        if (itemCounts.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Top Items",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        itemCounts.toList()
                            .sortedByDescending { it.second }
                            .take(5)
                            .forEachIndexed { index, (name, count) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "${index + 1}.",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (index == 0) Gold40 else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.width(28.dp)
                                        )
                                        if (index == 0) {
                                            Icon(
                                                Icons.Default.Star,
                                                contentDescription = null,
                                                tint = Gold40,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                        }
                                        Text(
                                            text = name,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }
                                    Text(
                                        text = "${count}x ordered",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (index < itemCounts.size - 1) {
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                                }
                            }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
