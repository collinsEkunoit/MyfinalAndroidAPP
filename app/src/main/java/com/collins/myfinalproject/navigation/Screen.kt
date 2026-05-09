package com.collins.myfinalproject.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Search : Screen("search")
    object PostListing : Screen("post_listing")
    object ItemDetails : Screen("item_details/{listingId}") {
        fun createRoute(listingId: String) = "item_details/$listingId"
    }
    object Chat : Screen("chat/{chatId}") {
        fun createRoute(chatId: String) = "chat/$chatId"
    }
    object Messages : Screen("messages")
    object Profile : Screen("profile")
    object MyListings : Screen("my_listings")
    object Cart : Screen("cart")
    object Orders : Screen("orders")
    object MerchantDashboard : Screen("merchant_dashboard")
    object OrderStatus : Screen("order_status/{orderId}") {
        fun createRoute(orderId: String) = "order_status/$orderId"
    }
}
