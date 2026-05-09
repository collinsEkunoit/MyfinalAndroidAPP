package com.collins.myfinalproject.ui.screens.orders

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.LocationOn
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
import com.collins.myfinalproject.viewmodel.OrdersViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(navController: NavController, viewModel: OrdersViewModel) {
    val ordersState by viewModel.orders.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Orders", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (ordersState) {
                is Resource.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                is Resource.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { 
                    Text((ordersState as Resource.Error).message, color = Color.Red) 
                }
                is Resource.Success -> {
                    val orders = (ordersState as Resource.Success<List<Transaction>>).data
                    if (orders.isEmpty()) {
                        EmptyOrdersState()
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(orders) { order ->
                                OrderCard(order)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrderCard(order: Transaction) {
    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    val dateString = sdf.format(Date(order.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text("Order #${order.transactionId.takeLast(6).uppercase()}", fontWeight = FontWeight.Bold, color = Color.Gray)
                Text(
                    text = order.status, 
                    color = if (order.status == "COMPLETED") Color(0xFF4CAF50) else Color(0xFFFFA500), 
                    fontWeight = FontWeight.Bold
                )
            }
            Text(dateString, fontSize = 12.sp, color = Color.Gray)
            
            HorizontalDivider(Modifier.padding(vertical = 12.dp))
            
            order.items.forEach { item ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${item.name} (x${item.quantity})", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text("Ksh ${item.price * item.quantity}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Surface(
                color = Color(0xFFE8F5E9),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Pickup Point Unlocked:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        Text("Available at Campus Student Center - Kiosk #4", fontSize = 13.sp)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Total Paid: Ksh ${order.totalAmount}", 
                fontWeight = FontWeight.ExtraBold, 
                fontSize = 16.sp, 
                modifier = Modifier.align(Alignment.End),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun EmptyOrdersState() {
    Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
        Icon(Icons.AutoMirrored.Filled.ReceiptLong, null, Modifier.size(80.dp), tint = Color.LightGray)
        Spacer(modifier = Modifier.height(16.dp))
        Text("You haven't ordered anything yet", color = Color.Gray)
    }
}
