package com.collins.myfinalproject.ui.screens.merchant

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.collins.myfinalproject.data.model.Transaction
import com.collins.myfinalproject.data.util.Resource
import com.collins.myfinalproject.viewmodel.MerchantViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MerchantDashboardScreen(navController: NavController, viewModel: MerchantViewModel) {
    val salesState by viewModel.sales.collectAsState()
    val currentUserId = viewModel.authRepository.currentUser?.id ?: ""

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Merchant Dashboard", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            when (salesState) {
                is Resource.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
                is Resource.Error -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Text((salesState as Resource.Error).message, color = Color.Red)
                }
                is Resource.Success -> {
                    val sales = (salesState as Resource.Success<List<Transaction>>).data
                    
                    // Filter items relevant to THIS merchant only
                    // (The repository already filters transactions containing at least one item,
                    // but we need to show only the merchant's specific items from those transactions)
                    
                    MerchantSummary(sales)

                    if (sales.isEmpty()) {
                        EmptySalesState()
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item { Text("Recent Sales", fontWeight = FontWeight.Bold, fontSize = 18.sp) }
                            items(sales) { transaction ->
                                SaleCard(transaction)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MerchantSummary(sales: List<Transaction>) {
    val totalRevenue = sales.sumOf { it.totalAmount }
    val totalOrders = sales.size

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(modifier = Modifier.weight(1f)) {
            Column(Modifier.padding(16.dp)) {
                Icon(Icons.Default.AttachMoney, null, tint = MaterialTheme.colorScheme.primary)
                Text("Revenue", fontSize = 12.sp, color = Color.Gray)
                Text("Ksh $totalRevenue", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        }
        Card(modifier = Modifier.weight(1f)) {
            Column(Modifier.padding(16.dp)) {
                Icon(Icons.Default.Inventory, null, tint = Color(0xFF4CAF50))
                Text("Orders", fontSize = 12.sp, color = Color.Gray)
                Text("$totalOrders", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        }
    }
}

@Composable
fun SaleCard(transaction: Transaction) {
    val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Column {
                    Text("Order from ${transaction.phoneNumber}", fontWeight = FontWeight.Bold)
                    Text(sdf.format(Date(transaction.timestamp)), fontSize = 12.sp, color = Color.Gray)
                }
                Surface(
                    color = Color(0xFFE8F5E9),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        "Paid", 
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        color = Color(0xFF2E7D32),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            HorizontalDivider(Modifier.padding(vertical = 12.dp))
            
            transaction.items.forEach { item ->
                Text("• ${item.name} (x${item.quantity})", fontSize = 14.sp)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Total Amount: Ksh ${transaction.totalAmount}", 
                modifier = Modifier.align(Alignment.End),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun EmptySalesState() {
    Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
        Icon(Icons.Default.People, null, Modifier.size(80.dp), tint = Color.LightGray)
        Text("No sales yet. Post items to start selling!", color = Color.Gray)
    }
}
