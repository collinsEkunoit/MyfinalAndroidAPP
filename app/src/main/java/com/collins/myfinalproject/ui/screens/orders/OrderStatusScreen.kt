package com.collins.myfinalproject.ui.screens.orders

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.collins.myfinalproject.data.repository.OrderRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderStatusScreen(navController: NavController, orderId: String, repository: OrderRepository) {
    // This collects the status from Realtime Database INSTANTLY
    val currentStatus by repository.trackOrderStatus(orderId).collectAsState(initial = "Pending")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Live Order Tracking") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Order ID: #$orderId", color = Color.Gray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(32.dp))

            // Progress Stepper
            TrackingStep(
                title = "Order Received",
                description = "The kiosk has received your M-Pesa payment.",
                icon = Icons.Default.Check,
                isActive = true,
                isCompleted = true
            )
            TrackingLine(isCompleted = currentStatus != "Pending")
            
            TrackingStep(
                title = "Preparing",
                description = "The seller is packing your items.",
                icon = Icons.Default.Storefront,
                isActive = currentStatus == "Preparing",
                isCompleted = currentStatus == "Shipped" || currentStatus == "Delivered"
            )
            TrackingLine(isCompleted = currentStatus == "Shipped" || currentStatus == "Delivered")

            TrackingStep(
                title = "Out for Delivery",
                description = "Your item is moving to the pickup point.",
                icon = Icons.Default.LocalShipping,
                isActive = currentStatus == "Shipped",
                isCompleted = currentStatus == "Delivered"
            )
            TrackingLine(isCompleted = currentStatus == "Delivered")

            TrackingStep(
                title = "Ready for Pickup",
                description = "Pick your item at the agreed location.",
                icon = Icons.Default.Check,
                isActive = currentStatus == "Delivered",
                isCompleted = currentStatus == "Delivered"
            )
        }
    }
}

@Composable
fun TrackingStep(title: String, description: String, icon: ImageVector, isActive: Boolean, isCompleted: Boolean) {
    val color by animateColorAsState(
        if (isCompleted || isActive) MaterialTheme.colorScheme.primary else Color.LightGray
    )

    Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = CircleShape,
            color = color
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = if (isActive) color else Color.Black)
            Text(text = description, fontSize = 13.sp, color = Color.Gray)
        }
    }
}

@Composable
fun TrackingLine(isCompleted: Boolean) {
    Box(
        modifier = Modifier
            .padding(start = 20.dp)
            .width(2.dp)
            .height(40.dp)
            .background(if (isCompleted) MaterialTheme.colorScheme.primary else Color.LightGray)
    )
}
