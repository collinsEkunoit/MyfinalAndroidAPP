package com.collins.myfinalproject.ui.screens.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.collins.myfinalproject.data.util.Resource
import com.collins.myfinalproject.navigation.Screen
import com.collins.myfinalproject.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController, viewModel: ProfileViewModel) {
    val userProfileState by viewModel.userProfile.collectAsState()
    
    var name by remember { mutableStateOf("") }
    var university by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var isEditing by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    LaunchedEffect(userProfileState) {
        if (userProfileState is Resource.Success) {
            val user = (userProfileState as Resource.Success).data
            name = user.name
            university = user.university
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Account", fontWeight = FontWeight.Bold) },
                actions = {
                    if (isEditing) {
                        IconButton(onClick = { 
                            viewModel.updateProfile(name, university, imageUri)
                            isEditing = false
                        }) {
                            Icon(Icons.Default.Check, contentDescription = "Save")
                        }
                    } else {
                        IconButton(onClick = { isEditing = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray)
                    .clickable(enabled = isEditing) { launcher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                val profilePhoto = if (imageUri != null) imageUri else (userProfileState as? Resource.Success)?.data?.photoUrl
                if (!profilePhoto?.toString().isNullOrEmpty()) {
                    AsyncImage(
                        model = profilePhoto,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(50.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isEditing) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = university,
                    onValueChange = { university = it },
                    label = { Text("University/Kiosk Name") },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(text = name.ifEmpty { "UniMarket User" }, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(text = university.ifEmpty { "Not set" }, fontSize = 14.sp, color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text("MY TRADING", modifier = Modifier.align(Alignment.Start), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            ListTile(
                title = "My Orders (Purchases)",
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                onClick = { navController.navigate(Screen.Orders.route) }
            )
            
            ListTile(
                title = "My Store (Sales Dashboard)",
                icon = Icons.Default.Storefront,
                onClick = { navController.navigate(Screen.MyListings.route) }
            )

            Spacer(modifier = Modifier.height(24.dp))
            Text("ACCOUNT", modifier = Modifier.align(Alignment.Start), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            ListTile(
                title = "Logout",
                icon = Icons.AutoMirrored.Filled.ExitToApp,
                onClick = { 
                    viewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                textColor = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
fun ListTile(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit, textColor: Color = Color.Unspecified) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = if (textColor != Color.Unspecified) textColor else Color.Gray, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = title, fontWeight = FontWeight.Medium, color = textColor, fontSize = 16.sp)
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(20.dp))
        }
    }
}
