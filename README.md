# 🍽️ Restaurant Multi-App Project

A multi-module Android project featuring two applications (a **Customer App** and a **Restaurant Manager App**) sharing a unified codebase through a **Common Library Module**. Designed with a premium theme, modern architecture, and robust business constraints.

---

## 🏗️ Architecture & Project Structure

The project is structured as a multi-module Gradle project to maximize code reuse:

```mermaid
graph TD
    subgraph "common module (Library)"
        BA["BaseRestaurantActivity\n(abstract)"]
        MI["MenuItem"]
        OR["Order / OrderItem"]
        OS["OrderStatus"]
        TH["RestaurantTheme"]
    end
    
    subgraph "restaurant app"
        RA["RestaurantActivity"]
        MS["MenuManagementScreen"]
        OMS["OrderManagementScreen"]
        SS["StatisticsScreen"]
    end
    
    subgraph "customer app"
        CA["CustomerActivity"]
        MB["MenuBrowseScreen"]
        PO["PlaceOrderScreen"]
        OT["OrderTrackingScreen"]
    end
    
    RA -->|extends| BA
    CA -->|extends| BA
    RA --> MI
    RA --> OR
    CA --> MI
    CA --> OR
```

### Modules:
1. **`:common` (Android Library)**: Contains the abstract `BaseRestaurantActivity` which manages shared states (in-memory menu and orders) and theme definitions. Includes data models (`MenuItem`, `Ingredient`, `Order`, `OrderItem`, `OrderStatus`) and the styling configuration.
2. **`:customer` (Android Application)**: The client-facing app used to browse the menu, customize dishes, place orders, and track active order statuses.
3. **`:restaurant` (Android Application)**: The staff-facing management app used to monitor incoming orders, update order statuses, toggle menu item/ingredient availability, and view restaurant statistics.

---

## 🌟 Key Features

### 🛒 Customer App
- **Interactive Menu**: Grouped by category chips (All, Starters, Main Courses, Desserts, Drinks) with search query filtering.
- **Smart Customization**:
  - **Required Ingredients**: Core ingredients of dishes (e.g., *Romaine Lettuce* in Caesar Salad) are marked as required and locked (preventing removal).
  - **Deselection Limit**: Customers can remove a maximum of 2 optional ingredients. Once the limit is reached, remaining checkboxes are locked.
  - **Bypass Logic**: To speed up ordering, drinks and desserts without ice cream (like *Tiramisu*) bypass the customization dialog entirely and add directly to the cart.
- **Star Rating**: Customers can rate completed orders (1-5 stars).
- **Privacy-First Tracking**: Displays the progression steps of orders while hiding customer names from client screens.

### 💼 Restaurant Manager App
- **Live Order Board**: Displays orders by status group. Allows staff to advance statuses (Pending $\rightarrow$ Preparing $\rightarrow$ Ready) or cancel orders.
- **Menu & Stock Management**:
  - Add or delete menu items.
  - Toggle global item availability (out-of-stock items are automatically greyed out/crossed out in the Customer App).
  - Toggle stock for individual ingredients.
  - Mark ingredients as required dynamically.
- **Statistics Dashboard**: Real-time business reporting, including total orders, total revenue, popular items, and order status breakdowns.

---

## 🎨 Theme & Styling

- **Color Palette**: A premium, warm restaurant theme featuring Burgundy (`#800020`), Gold (`#DAA520`), Cream background, and soft greens/reds for status indicators.
- **Visuals**: Clean, modern typography using Material 3 guidelines.
- **Constraint**: The user interface is completely free of distracting emojis, providing a professional and premium look.

---

## 🛠️ Build and Run Instructions

### Prerequisites
- Android Studio Ladybug (or newer)
- Android SDK 33+ (Compile SDK is set to 36)

### How to Compile
Run the Gradle wrapper commands from the project root:

- **Build Common Module**:
  ```bash
  ./gradlew :common:assembleDebug
  ```
- **Build Customer App**:
  ```bash
  ./gradlew :customer:assembleDebug
  ```
- **Build Restaurant App**:
  ```bash
  ./gradlew :restaurant:assembleDebug
  ```

---

## 📂 Code Organization

```
HomeWork/
├── common/                          ← Shared library module
│   ├── build.gradle.kts
│   └── src/main/java/com/classy/common/
│       ├── BaseRestaurantActivity.kt    ← Central abstract Activity
│       ├── model/                       ← Unified models
│       │   ├── MenuItem.kt
│       │   └── Order.kt
│       └── ui/theme/                    ← Custom theme
│
├── customer/                        ← Customer facing app
│   ├── build.gradle.kts
│   └── src/main/java/com/classy/customer/
│       ├── CustomerActivity.kt
│       └── ui/                          ← Customer Compose UI
│
├── restaurant/                      ← Restaurant manager app
│   ├── build.gradle.kts
│   └── src/main/java/com/classy/restaurant/
│       ├── RestaurantActivity.kt
│       └── ui/                          ← Manager Compose UI
│
└── settings.gradle.kts              ← Project settings
```
