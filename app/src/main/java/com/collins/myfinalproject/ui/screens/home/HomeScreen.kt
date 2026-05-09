package com.collins.myfinalproject.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.collins.myfinalproject.data.model.Listing
import com.collins.myfinalproject.data.util.Resource
import com.collins.myfinalproject.navigation.Screen
import com.collins.myfinalproject.viewmodel.HomeViewModel
import com.collins.myfinalproject.viewmodel.CartViewModel
import kotlinx.coroutines.delay

data class CategoryItem(val name: String, val icon: ImageVector, val color: Color)
data class BannerItem(val title: String, val subtitle: String, val color: Color, val imageRes: String? = null)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, viewModel: HomeViewModel, cartViewModel: CartViewModel) {
    val listingsState by viewModel.listings.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val cartItemsResource by cartViewModel.cartItems.collectAsState()
    val cartCount = (cartItemsResource as? Resource.Success)?.data?.size ?: 0
    val user = viewModel.currentUser

    val categories = listOf(
        CategoryItem("All", Icons.Default.GridView, Color(0xFF6200EE)),
        CategoryItem("Electronics", Icons.Default.Laptop, Color(0xFF03DAC5)),
        CategoryItem("Books", Icons.AutoMirrored.Filled.MenuBook, Color(0xFFFF9800)),
        CategoryItem("Clothing", Icons.Default.Checkroom, Color(0xFFE91E63)),
        CategoryItem("Furniture", Icons.Default.Chair, Color(0xFF795548)),
        CategoryItem("Other", Icons.Default.MoreHoriz, Color(0xFF607D8B))
    )

    val banners = listOf(
        BannerItem("Flash Sale!", "Up to 50% off on Electronics", Color(0xFF6200EE)),
        BannerItem("New Semester", "Books & Stationery at best prices", Color(0xFFE91E63)),
        BannerItem("Free Campus Delivery", "For orders above Ksh 500", Color(0xFF4CAF50))
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "UniMarket",
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )
                },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.Search.route) }) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                    BadgedBox(
                        badge = {
                            if (cartCount > 0) {
                                Badge(containerColor = Color.Red) { Text(cartCount.toString(), color = Color.White) }
                            }
                        },
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .clickable { navController.navigate(Screen.Cart.route) }
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { navController.navigate(Screen.PostListing.route) },
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("Sell Item") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Home") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary
                    )
                )
                NavigationBarItem(selected = false, onClick = { navController.navigate(Screen.Search.route) }, icon = { Icon(Icons.Default.Explore, null) }, label = { Text("Explore") })
                NavigationBarItem(selected = false, onClick = { navController.navigate(Screen.Messages.route) }, icon = { Icon(Icons.Default.Chat, null) }, label = { Text("Chats") })
                NavigationBarItem(selected = false, onClick = { navController.navigate(Screen.Profile.route) }, icon = { Icon(Icons.Default.Person, null) }, label = { Text("Account") })
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8F9FA))
        ) {
            // WELCOME HEADER
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(
                    text = "Hi, ${user?.email?.split("@")?.firstOrNull() ?: "there"} 👋",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = "What are you looking for today?",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }

            // SCROLLABLE CONTENT
            Box(modifier = Modifier.weight(1f)) {
                Column {
                    // JUMIA-STYLE CATEGORY ROW
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .padding(vertical = 12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        items(categories) { category ->
                            CategoryIcon(
                                category = category,
                                isSelected = selectedCategory == category.name,
                                onClick = { viewModel.setCategory(category.name) }
                            )
                        }
                    }

                    // PROMO BANNERS
                    PromoBanners(banners)

                    Spacer(modifier = Modifier.height(8.dp))

                    // LISTINGS HEADER
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (selectedCategory == "All") "Popular Items" else "$selectedCategory Items",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        TextButton(onClick = { navController.navigate(Screen.Search.route) }) {
                            Text("See All", color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    when (listingsState) {
                        is Resource.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
                        is Resource.Success -> {
                            val listings = (listingsState as Resource.Success<List<Listing>>).data
                            if (listings.isEmpty()) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Default.Inbox, null, modifier = Modifier.size(64.dp), tint = Color.LightGray)
                                    Text("No items found", color = Color.Gray)
                                }
                            } else {
                                LazyVerticalStaggeredGrid(
                                    columns = StaggeredGridCells.Fixed(2),
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalItemSpacing = 8.dp
                                ) {
                                    items(listings) { listing ->
                                        ListingCard(listing = listing) {
                                            navController.navigate(Screen.ItemDetails.createRoute(listing.listingId))
                                        }
                                    }
                                }
                            }
                        }
                        is Resource.Error -> Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Error loading items.") }
                    }
                }
            }
        }
    }
}

@Composable
fun PromoBanners(banners: List<BannerItem>) {
    val pagerState = rememberPagerState(pageCount = { banners.size })

    LaunchedEffect(Unit) {
        while (true) {
            delay(4000)
            val nextPage = (pagerState.currentPage + 1) % banners.size
            pagerState.animateScrollToPage(nextPage)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .padding(16.dp)
            .clip(RoundedCornerShape(16.dp))
    ) {
        HorizontalPager(state = pagerState) { page ->
            val banner = banners[page]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(banner.color, banner.color.copy(alpha = 0.7f))
                        )
                    )
                    .padding(24.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Column {
                    Text(
                        text = banner.title,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = banner.subtitle,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text(
                            "Shop Now",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = banner.color
                        )
                    }
                }
            }
        }

        // Pager Indicators
        Row(
            Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            repeat(banners.size) { iteration ->
                val color = if (pagerState.currentPage == iteration) Color.White else Color.White.copy(alpha = 0.5f)
                Box(
                    modifier = Modifier
                        .size(if (pagerState.currentPage == iteration) 12.dp else 6.dp, 6.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }
    }
}

@Composable
fun CategoryIcon(category: CategoryItem, isSelected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Surface(
            modifier = Modifier.size(56.dp),
            shape = CircleShape,
            color = if (isSelected) category.color else Color.White,
            shadowElevation = if (isSelected) 4.dp else 0.dp,
            border = if (!isSelected) BorderStroke(1.dp, Color(0xFFEEEEEE)) else null
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = null,
                    tint = if (isSelected) Color.White else category.color,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = category.name,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) category.color else Color.DarkGray
        )
    }
}

@Composable
fun ListingCard(listing: Listing, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(Color(0xFFF1F3F5))
            ) {
                if (listing.imageUrls.isNotEmpty()) {
                    AsyncImage(
                        model = listing.imageUrls.first(),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    val placeholderIcon = when (listing.category) {
                        "Electronics" -> Icons.Default.Laptop
                        "Books" -> Icons.AutoMirrored.Filled.MenuBook
                        "Clothing" -> Icons.Default.Checkroom
                        "Furniture" -> Icons.Default.Chair
                        else -> Icons.Default.Image
                    }
                    Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
                        Icon(placeholderIcon, null, tint = Color.LightGray, modifier = Modifier.size(48.dp))
                        Text("No Photo", fontSize = 11.sp, color = Color.LightGray)
                    }
                }
                
                // PRICE TAG OVERLAY
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(topEnd = 12.dp, bottomStart = 12.dp),
                    modifier = Modifier.align(Alignment.BottomStart)
                ) {
                    Text(
                        text = "Ksh ${listing.price}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = listing.title,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 15.sp,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = listing.sellerName,
                        fontSize = 11.sp,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (listing.university != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = listing.university,
                            fontSize = 11.sp,
                            color = Color.Gray,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
