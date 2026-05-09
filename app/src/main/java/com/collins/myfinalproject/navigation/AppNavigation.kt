package com.collins.myfinalproject.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.compose.ui.platform.LocalContext
import com.collins.myfinalproject.data.remote.supabase
import com.collins.myfinalproject.data.repository.*
import com.collins.myfinalproject.ui.screens.auth.LoginScreen
import com.collins.myfinalproject.ui.screens.auth.RegisterScreen
import com.collins.myfinalproject.ui.screens.cart.CartScreen
import com.collins.myfinalproject.ui.screens.chat.ChatScreen
import com.collins.myfinalproject.ui.screens.chat.MessagesScreen
import com.collins.myfinalproject.ui.screens.home.HomeScreen
import com.collins.myfinalproject.ui.screens.item.ItemDetailsScreen
import com.collins.myfinalproject.ui.screens.item.MyListingsScreen
import com.collins.myfinalproject.ui.screens.item.PostListingScreen
import com.collins.myfinalproject.ui.screens.merchant.MerchantDashboardScreen
import com.collins.myfinalproject.ui.screens.orders.OrderStatusScreen
import com.collins.myfinalproject.ui.screens.orders.OrdersScreen
import com.collins.myfinalproject.ui.screens.profile.ProfileScreen
import com.collins.myfinalproject.ui.screens.search.SearchScreen
import com.collins.myfinalproject.ui.screens.splash.SplashScreen
import com.collins.myfinalproject.viewmodel.*

@Composable
fun AppNavigation(navController: NavHostController) {
    val context = LocalContext.current
    val authRepo = remember { AuthRepository() }
    val userRepo = remember { UserRepository() }
    val listingRepo = remember { ListingRepository() }
    val storageRepo = remember { StorageRepository(context) }
    val chatRepo = remember { ChatRepository() }
    val paymentRepo = remember { PaymentRepository() }
    val productRepo = remember { ProductRepository() }
    val cartRepo = remember { CartRepository() }
    val orderRepo = remember { OrderRepository() }

    val cartViewModel: CartViewModel = viewModel { CartViewModel(authRepo, cartRepo, productRepo) }

    NavHost(navController = navController, startDestination = Screen.Splash.route) {

        composable(Screen.Splash.route) {
            SplashScreen(navController, authRepo)
        }

        composable(Screen.Login.route) {
            val viewModel: AuthViewModel = viewModel { AuthViewModel(authRepo, userRepo, storageRepo) }
            LoginScreen(navController, viewModel)
        }

        composable(Screen.Register.route) {
            val viewModel: AuthViewModel = viewModel { AuthViewModel(authRepo, userRepo, storageRepo) }
            RegisterScreen(navController, viewModel)
        }

        composable(Screen.Home.route) {
            val viewModel: HomeViewModel = viewModel { HomeViewModel(authRepo, listingRepo) }
            HomeScreen(navController, viewModel, cartViewModel)
        }

        composable(Screen.Search.route) {
            val viewModel: SearchViewModel = viewModel { SearchViewModel(listingRepo) }
            SearchScreen(navController, viewModel, cartViewModel)
        }

        composable(Screen.PostListing.route) {
            val viewModel: PostViewModel = viewModel {
                PostViewModel(authRepo, productRepo, storageRepo, listingRepo)
            }
            PostListingScreen(navController, viewModel)
        }

        composable(
            route = Screen.ItemDetails.route,
            arguments = listOf(navArgument("listingId") { type = NavType.StringType })
        ) { backStackEntry ->
            val listingId = backStackEntry.arguments?.getString("listingId") ?: ""
            val viewModel: ItemDetailsViewModel = viewModel {
                ItemDetailsViewModel(authRepo, listingRepo, chatRepo, paymentRepo, productRepo, cartRepo)
            }
            val paymentViewModel: PaymentViewModel = viewModel {
                PaymentViewModel(authRepo, paymentRepo, orderRepo, cartRepo, productRepo)
            }
            ItemDetailsScreen(navController, listingId, viewModel, paymentViewModel, cartViewModel)
        }

        composable(Screen.Cart.route) {
            val paymentViewModel: PaymentViewModel = viewModel {
                PaymentViewModel(authRepo, paymentRepo, orderRepo, cartRepo, productRepo)
            }
            CartScreen(navController, cartViewModel, paymentViewModel)
        }

        composable(Screen.Profile.route) {
            val viewModel: ProfileViewModel = viewModel {
                ProfileViewModel(authRepo, userRepo, storageRepo)
            }
            ProfileScreen(navController, viewModel)
        }

        composable(Screen.Messages.route) {
            MessagesScreen(navController, chatRepo, authRepo)
        }

        composable(
            route = Screen.Chat.route,
            arguments = listOf(navArgument("chatId") { type = NavType.StringType })
        ) { backStackEntry ->
            val chatId = backStackEntry.arguments?.getString("chatId") ?: ""
            val viewModel: ChatViewModel = viewModel { ChatViewModel(authRepo, chatRepo) }
            ChatScreen(navController, chatId, viewModel)
        }

        composable(Screen.MyListings.route) {
            val viewModel: MyListingsViewModel = viewModel {
                MyListingsViewModel(authRepo, listingRepo)
            }
            MyListingsScreen(navController, viewModel)
        }

        composable(Screen.Orders.route) {
            val viewModel: OrdersViewModel = viewModel { OrdersViewModel(authRepo, paymentRepo) }
            OrdersScreen(navController, viewModel)
        }

        composable(Screen.MerchantDashboard.route) {
            val viewModel: MerchantViewModel = viewModel { MerchantViewModel(authRepo, paymentRepo) }
            MerchantDashboardScreen(navController, viewModel)
        }

        composable(
            route = Screen.OrderStatus.route,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            OrderStatusScreen(navController, orderId, orderRepo)
        }
    }
}
