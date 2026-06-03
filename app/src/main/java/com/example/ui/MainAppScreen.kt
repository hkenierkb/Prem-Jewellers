package com.example.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import com.example.R
import com.example.data.AppNotification
import com.example.data.JewelItem
import com.example.ui.theme.LightCream
import com.example.ui.theme.RoyalGold
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    modifier: Modifier = Modifier,
    viewModel: MainAppViewModel = viewModel()
) {
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(0) }

    val notifications by viewModel.notifications.collectAsState()
    val unreadNotifications = notifications.filter { !it.isRead }

    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showOwnerUploadDialog by remember { mutableStateOf(false) }

    val isOwnerMode by viewModel.isOwnerMode.collectAsState()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(LightCream),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_jewel_logo_1780412313065),
                            contentDescription = "Prem Jewellers Logo",
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "PREM JEWELLERS",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            letterSpacing = 2.5.sp,
                            color = Color(0xFF9E7817)
                        )
                    }
                },
                actions = {
                    Box(modifier = Modifier.padding(end = 6.dp)) {
                        IconButton(
                            onClick = { showNotificationsDialog = true },
                            modifier = Modifier.testTag("button_unread_notifications")
                        ) {
                            Icon(
                                imageVector = if (unreadNotifications.isNotEmpty()) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                                contentDescription = "Alerts feed",
                                tint = if (unreadNotifications.isNotEmpty()) Color.Red else Color(0xFF9E7817)
                            )
                        }
                        if (unreadNotifications.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(17.dp)
                                    .background(Color.Red, CircleShape)
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-2).dp, y = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = unreadNotifications.size.toString(),
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color(0xFF9E7817)
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 6.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                // Tab 0: Virtual AR Fit Room Screen
                NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    icon = { Icon(if (activeTab == 0) Icons.Default.Videocam else Icons.Outlined.Videocam, "AR Fit") },
                    label = { Text("AR Fit Room", fontSize = 9.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color(0xFF9E7817),
                        indicatorColor = Color(0xFF9E7817),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    ),
                    modifier = Modifier.testTag("nav_ar")
                )

                // Tab 1: Digital Jewelry Catalog Screen
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    icon = { Icon(if (activeTab == 1) Icons.Default.Diamond else Icons.Outlined.Diamond, "Catalog") },
                    label = { Text("Atelier Vault", fontSize = 9.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color(0xFF9E7817),
                        indicatorColor = Color(0xFF9E7817),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    ),
                    modifier = Modifier.testTag("nav_catalog")
                )

                // Tab 2: Bespoke Craft blueprint Screen
                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    icon = { Icon(if (activeTab == 2) Icons.Default.DesignServices else Icons.Outlined.DesignServices, "Bespoke") },
                    label = { Text("Custom Craft", fontSize = 9.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color(0xFF9E7817),
                        indicatorColor = Color(0xFF9E7817),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    ),
                    modifier = Modifier.testTag("nav_bespoke")
                )

                // Tab 3: Wishlists Cart folder Screen
                NavigationBarItem(
                    selected = activeTab == 3,
                    onClick = { activeTab = 3 },
                    icon = { Icon(if (activeTab == 3) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder, "Favorites") },
                    label = { Text("Wishlist Bag", fontSize = 9.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color(0xFF9E7817),
                        indicatorColor = Color(0xFF9E7817),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    ),
                    modifier = Modifier.testTag("nav_wishlist")
                )
            }
        },
        floatingActionButton = {
            // Owner Only Floating Action upload Button
            if (activeTab == 1 && isOwnerMode) {
                FloatingActionButton(
                    onClick = { showOwnerUploadDialog = true },
                    containerColor = Color(0xFF0F121C),
                    contentColor = RoyalGold,
                    modifier = Modifier.testTag("fab_upload_jewel")
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, "Upload Jewel")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (activeTab) {
                0 -> ArFitRoomTab(viewModel)
                1 -> CatalogTab(viewModel, onTryInFitRoomClick = { activeTab = 0; viewModel.selectJewel(it) })
                2 -> BespokeTab(viewModel)
                3 -> WishlistTab(viewModel)
            }
        }
    }

    // --- Dynamic Alerts popup Dialog ---
    if (showNotificationsDialog) {
        AppNotificationsDialog(
            notifications = notifications,
            onDismiss = { showNotificationsDialog = false },
            onMarkRead = { id -> viewModel.markNotificationRead(id) },
            onClearAll = {
                viewModel.clearNotifications()
                showNotificationsDialog = false
                Toast.makeText(context, "Notifications cleared!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // --- Owner Only Upload new jewel Dialog ---
    if (showOwnerUploadDialog && isOwnerMode) {
        AddJewelDialog(
            onDismiss = { showOwnerUploadDialog = false },
            onConfirmAdd = { name, category, desc, price, img, fallbackHex ->
                viewModel.addCustomJewel(name, category, desc, price, img, fallbackHex)
                showOwnerUploadDialog = false
                Toast.makeText(context, "Design uploaded as official try-on!", Toast.LENGTH_LONG).show()
            }
        )
    }
}

// AR Try-On Screen Tab
@Composable
fun ArFitRoomTab(viewModel: MainAppViewModel) {
    val context = LocalContext.current
    val selectedJewel by viewModel.selectedJewel.collectAsState()
    var showCapturedDiag by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Full screen interactive camera try on canvas
        ArTryOnCanvas(
            viewModel = viewModel,
            modifier = Modifier.fillMaxSize()
        )

        // Clean Floating Bottom Overlay with only the Capture Screenshot action
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 24.dp, start = 20.dp, end = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Selected Jewel Mini Floating Card Indicator so the user knows what they are previewing
            selectedJewel?.let { jewel ->
                Surface(
                    color = Color.Black.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color(jewel.fallbackColor))
                        )
                        Text(
                            text = "Fitting: ${jewel.name}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // High contrast Screenshot Capture FAB
            Button(
                onClick = { showCapturedDiag = true },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("button_screenshot"),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
            ) {
                Icon(Icons.Default.CameraAlt, "Capture screenshot", tint = Color.Black, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Capture Fitting Screenshot", fontSize = 13.sp, color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }

    // --- Mock Captured Screenshot Watermark Modal ---
    if (showCapturedDiag && selectedJewel != null) {
        CapturedScreenshotDialog(
            jewel = selectedJewel!!,
            onDismiss = { showCapturedDiag = false }
        )
    }
}

// Captured screen dialog mockup
@Composable
fun CapturedScreenshotDialog(
    jewel: JewelItem,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, "Captured Success", tint = Color(0xFF4CAF50))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Try-On Captured!", fontFamily = FontFamily.Serif, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().background(Color.White).padding(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Saved directly to your gallery folder in high definition. Preview watermark draft below:", fontSize = 11.sp, color = Color.Gray)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, RoyalGold)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0F121C))
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "PREM JEWELLERS ESTD 1948",
                            color = RoyalGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .clip(CircleShape)
                                .background(Color(jewel.fallbackColor)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Verified, "Try on watermark badge", tint = Color.White, modifier = Modifier.size(34.dp))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(jewel.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Pure Hallmark Certified Custom Fit", color = Color.Gray, fontSize = 9.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    Toast.makeText(context, "Screenshot shared successfully over WhatsApp/social links!", Toast.LENGTH_SHORT).show()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold)
            ) {
                Text("Share Screenshot", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = Color.Gray) }
        }
    )
}

// App Notifications Overlay Dialog
@Composable
fun AppNotificationsDialog(
    notifications: List<AppNotification>,
    onDismiss: () -> Unit,
    onMarkRead: (Int) -> Unit,
    onClearAll: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Atelier Notifications", fontFamily = FontFamily.Serif, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                if (notifications.isNotEmpty()) {
                    TextButton(onClick = onClearAll) {
                        Text("Clear All", color = Color.Red, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 300.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                if (notifications.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.NotificationsOff, "Quiet feed", tint = Color.Gray, modifier = Modifier.size(34.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Quiet as gold bullion.", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Simulated push drops (gold rates, bridal campaigns) trigger alerts here.", fontSize = 10.sp, color = Color.Gray, textAlign = TextAlign.Center)
                    }
                } else {
                    notifications.forEach { note ->
                        Card(
                            onClick = { onMarkRead(note.id) },
                            colors = CardDefaults.cardColors(
                                containerColor = if (note.isRead) Color.Black.copy(alpha = 0.02f) else Color(0xFFFAF2DE)
                            ),
                            border = BorderStroke(1.dp, if (note.isRead) Color.LightGray.copy(alpha = 0.5f) else RoyalGold),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(note.title, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Color.DarkGray)
                                    val dateStr = SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(note.sentAt))
                                    Text(dateStr, fontSize = 8.5.sp, color = Color.Gray)
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(note.message, fontSize = 10.5.sp, color = Color.DarkGray, lineHeight = 13.5.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold)
            ) {
                Text("Dismiss", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    )
}

// Owner only: Add Jewel Item Dialog
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddJewelDialog(
    onDismiss: () -> Unit,
    onConfirmAdd: (name: String, category: String, description: String, price: Double, imagePath: String?, fallbackColor: Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var priceStr by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Necklace") }

    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    val photoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { cameraUri = it }

    val categories = listOf("Necklace", "Earring", "Tiara", "Bracelet", "Ring")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AddPhotoAlternate, "Admin Upload", tint = RoyalGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Upload Try-On Jewel (Admin)", fontFamily = FontFamily.Serif, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text("Admin restricted: choosing file and compiling pricing updates ornaments instant try-on catalog:", fontSize = 11.sp, color = Color.Gray)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(115.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.04f))
                        .border(1.dp, RoyalGold.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .clickable { photoLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    cameraUri?.let { uri ->
                        AsyncImage(model = uri, contentDescription = "Jewel raster file", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                    } ?: run {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddPhotoAlternate, "Pick photo", tint = RoyalGold, modifier = Modifier.size(28.dp))
                            Text("Select Jewel Image JPG/PNG", fontSize = 10.sp, color = RoyalGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Jewel Name Title", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_jewel_name")
                )

                Text("Category Type Select:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalGold)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    categories.chunked(3).forEach { rowList ->
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            rowList.forEach { cat ->
                                val selected = selectedCategory == cat
                                OutlinedButton(
                                    onClick = { selectedCategory = cat },
                                    modifier = Modifier.weight(1f).height(30.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (selected) RoyalGold.copy(alpha = 0.12f) else Color.Transparent
                                    ),
                                    border = BorderStroke(1.dp, if (selected) RoyalGold else RoyalGold.copy(alpha = 0.28f)),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(cat, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.Black else Color.DarkGray)
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it },
                    label = { Text("Pricing (INR - Indian Rupees)", fontSize = 11.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("add_jewel_price")
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Atelier Filigree and Gem specifications", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("add_jewel_desc")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && priceStr.isNotBlank() && desc.isNotBlank()) {
                        val pr = priceStr.toDoubleOrNull() ?: 10000.0
                        onConfirmAdd(
                            name,
                            selectedCategory,
                            desc,
                            pr,
                            cameraUri?.toString(),
                            0xFF9E7817
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("add_jewel_confirm")
            ) {
                Text("Publish to Catalog", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Color.Gray) }
        }
    )
}
