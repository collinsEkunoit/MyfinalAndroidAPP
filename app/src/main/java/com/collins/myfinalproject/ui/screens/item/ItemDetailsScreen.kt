package com.collins.myfinalproject.ui.screens.item

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.collins.myfinalproject.data.model.CartItem
import com.collins.myfinalproject.data.model.Listing
import com.collins.myfinalproject.data.util.Resource
import com.collins.myfinalproject.viewmodel.CartViewModel
import com.collins.myfinalproject.viewmodel.ItemDetailsViewModel
import com.collins.myfinalproject.viewmodel.PaymentViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailsScreen(
    navController: NavController,
    listingId: String,
    viewModel: ItemDetailsViewModel,
    paymentViewModel: PaymentViewModel,
    cartViewModel: CartViewModel
) {
    var listing by remember {
        mutableStateOf(
            Listing(
                listingId = listingId,
                title = "Loading Item...",
                price = 0.0,
                description = "Fetching details...",
                pickupLocation = "Main Campus - Block C",
                imageUrls = listOf("https://via.placeholder.com/400")
            )
        )
    }

    val fetchedListing by viewModel.listing.collectAsState()
    val paymentState by paymentViewModel.paymentState.collectAsState()
    val isPaid by viewModel.isPaid.collectAsState()
    val chatCreationState by viewModel.chatCreationState.collectAsState()
    
    var showPaymentDialog by remember { mutableStateOf(false) }
    var mpesaNumber by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(listingId) {
        viewModel.fetchListing(listingId)
        viewModel.checkPaymentStatus(listingId)
    }

    LaunchedEffect(fetchedListing) {
        fetchedListing?.let { listing = it }
    }

    LaunchedEffect(paymentState) {
        if (paymentState is Resource.Success) {
            viewModel.setPaidStatus(true)
            snackbarHostState.showSnackbar("Payment Sent! Check your phone.")
            paymentViewModel.resetPaymentState()
        }
    }

    LaunchedEffect(chatCreationState) {
        if (chatCreationState is Resource.Success) {
            val chatId = (chatCreationState as Resource.Success<String>).data
            navController.navigate("chat/$chatId")
            viewModel.resetStates()
        } else if (chatCreationState is Resource.Error) {
            snackbarHostState.showSnackbar((chatCreationState as Resource.Error).message)
            viewModel.resetStates()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Item Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Share logic */ }) {
                        Icon(Icons.Default.Share, contentDescription = "Share")
                    }
                }
            )
        }
    ) { padding ->
        val item = listing

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .background(Color(0xFFF8F9FA))
        ) {
            // PAGER SECTION
            Box(modifier = Modifier
                .fillMaxWidth()
                .height(350.dp)
                .background(Color.White)) {
                val pagerState = rememberPagerState(pageCount = {
                    if (item.imageUrls.isEmpty()) 1 else item.imageUrls.size
                })
                
                HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                    if (item.imageUrls.isNotEmpty()) {
                        AsyncImage(
                            model = item.imageUrls[page],
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Box(Modifier.fillMaxSize(), Alignment.Center) {
                            Icon(Icons.Default.Image, null, Modifier.size(80.dp), tint = Color.LightGray)
                        }
                    }
                }

                if (item.imageUrls.size > 1) {
                    Row(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        repeat(item.imageUrls.size) { iteration ->
                            val color = if (pagerState.currentPage == iteration)
                                MaterialTheme.colorScheme.primary else Color.LightGray
                            Box(
                                modifier = Modifier
                                    .padding(3.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .size(8.dp)
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                // PRICE AND TITLE
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = item.title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        Text(
                            text = "Ksh ${item.price}",
                            fontSize = 24.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    IconButton(onClick = { /* Toggle wishlist */ }) {
                        Icon(Icons.Default.FavoriteBorder, null, tint = Color.Red)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // TRUST BADGES
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TrustBadge(Icons.Default.VerifiedUser, "Verified Seller", Color(0xFFE3F2FD), Color(0xFF1976D2))
                    TrustBadge(Icons.Default.Security, "Secure Pay", Color(0xFFE8F5E9), Color(0xFF2E7D32))
                }

                Spacer(modifier = Modifier.height(16.dp))

                // SELLER INFO
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp),
                    shadowElevation = 1.dp
                ) {
                    Row(
                        Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = CircleShape, color = Color(0xFFF5F5F5), modifier = Modifier.size(40.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Person, null, tint = Color.Gray)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = item.sellerName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(text = item.university ?: "Main Campus", fontSize = 12.sp, color = Color.Gray)
                        }
                        OutlinedButton(
                            onClick = { viewModel.getOrCreateChat(item) },
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Icon(Icons.Default.Chat, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Chat", fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // LOCATION STATUS
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isPaid) Color(0xFFE8F5E9) else Color(0xFFFFF8E1)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (isPaid) Icons.Default.LocationOn else Icons.Default.Lock,
                                null,
                                tint = if (isPaid) Color(0xFF2E7D32) else Color(0xFFF57C00)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (isPaid) "PICKUP LOCATION UNLOCKED" else "Location Locked",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (isPaid) Color(0xFF2E7D32) else Color(0xFFF57C00)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isPaid) item.pickupLocation else "Pay via M-Pesa to see the exact pickup location.",
                            fontSize = 13.sp,
                            color = Color.DarkGray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                
                // DESCRIPTION
                Text("Product Details", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.padding(vertical = 8.dp),
                    shadowElevation = 0.5.dp
                ) {
                    Text(
                        item.description,
                        color = Color.DarkGray,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(16.dp),
                        lineHeight = 20.sp
                    )
                }

                Spacer(modifier = Modifier.height(80.dp)) // Padding for bottom buttons
            }
        }

        // BOTTOM ACTION BAR
        Box(modifier = Modifier.fillMaxSize()) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                shadowElevation = 16.dp,
                color = Color.White
            ) {
                Row(
                    Modifier
                        .padding(16.dp)
                        .navigationBarsPadding(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!isPaid) {
                        OutlinedButton(
                            onClick = {
                                cartViewModel.addToCart(item)
                                scope.launch { snackbarHostState.showSnackbar("Added to Cart!") }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.AddShoppingCart, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Cart", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { showPaymentDialog = true },
                            modifier = Modifier
                                .weight(1.5f)
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                        ) {
                            Icon(Icons.Default.Bolt, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Buy Now", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = {},
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                        ) {
                            Icon(Icons.Default.CheckCircle, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Paid - Ready for Pickup", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (showPaymentDialog) {
            AlertDialog(
                onDismissRequest = { showPaymentDialog = false },
                title = { Text("Checkout") },
                text = {
                    Column {
                        Text("Amount to Pay: Ksh ${item.price}")
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = mpesaNumber,
                            onValueChange = { mpesaNumber = it },
                            label = { Text("M-Pesa Number") },
                            placeholder = { Text("07XXXXXXXX") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        if (mpesaNumber.length >= 10) {
                            val singleItemCart = listOf(
                                CartItem(
                                    productId = item.listingId,
                                    name = item.title,
                                    price = item.price,
                                    imageUrl = item.imageUrls.firstOrNull() ?: "",
                                    sellerId = item.sellerId
                                )
                            )
                            paymentViewModel.checkout(mpesaNumber, item.price, singleItemCart)
                            showPaymentDialog = false
                        }
                    }) {
                        Text("Pay Now")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPaymentDialog = false }) { Text("Cancel") }
                }
            )
        }
    }
}

@Composable
fun TrustBadge(icon: ImageVector, text: String, containerColor: Color, contentColor: Color) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, modifier = Modifier.size(14.dp), tint = contentColor)
            Spacer(modifier = Modifier.width(4.dp))
            Text(text, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = contentColor)
        }
    }
}
