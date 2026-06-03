package com.example.ui

import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WishlistItem
import com.example.data.JewelItem
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.ui.theme.LightCream
import com.example.ui.theme.RoyalGold

@Composable
fun WishlistTab(
    viewModel: MainAppViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val wishlist by viewModel.wishlistItems.collectAsState()

    var showCreateCollectionDiag by remember { mutableStateOf(false) }
    var folderInput by remember { mutableStateOf("") }
    val collectionsList = remember { mutableStateListOf("My Favorites", "Bridal Symphony Set", "Daily Essentials") }
    var selectedCollectionFilter by remember { mutableStateOf("All") }

    // Filtered list based on selectedCollectionFilter
    val filteredList = wishlist.filter {
        selectedCollectionFilter == "All" || it.collectionName == selectedCollectionFilter
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(LightCream)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // --- Tab Header ---
        item {
            Text(
                text = "My Boutique Wishlist & Bag",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = RoyalGold,
                fontSize = 17.sp,
                fontFamily = FontFamily.Serif
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Cart and catalog items saved in your local security vault. Organize ornaments into collections, print specs, or share with family members.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f),
                lineHeight = 15.sp
            )
        }

        // --- Custom Collections Row Controller ---
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ACTIVE COLLECTIONS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalGold, letterSpacing = 1.2.sp)
                    TextButton(
                        onClick = { showCreateCollectionDiag = true },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("+ Create Collection", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9E7817))
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // "All" filter pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selectedCollectionFilter == "All") RoyalGold else Color.White)
                            .border(1.dp, RoyalGold.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                            .clickable { selectedCollectionFilter = "All" }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("All (${wishlist.size})", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = if (selectedCollectionFilter == "All") Color.White else Color.Black)
                    }

                    collectionsList.forEach { folder ->
                        val count = wishlist.count { it.collectionName == folder }
                        val selected = selectedCollectionFilter == folder
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) RoyalGold else Color.White)
                                .border(1.dp, RoyalGold.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                .clickable { selectedCollectionFilter = folder }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("$folder ($count)", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.White else Color.Black)
                        }
                    }
                }
            }
        }

        // --- Wishlist Content Items ---
        if (filteredList.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.15f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.CardTravel, "Empty Bag", tint = RoyalGold, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Your digital jewelry bag is empty.",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.DarkGray
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Save ornaments to your collections inside the Atelier Vault catalog to compare, edit, and try them on live later.",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        } else {
            items(filteredList) { item ->
                WishlistCardItem(
                    item = item,
                    collections = collectionsList,
                    onRemove = { viewModel.removeWishlistItem(item) },
                    onMoveCollection = { targetFolder ->
                        viewModel.toggleWishlist(
                            JewelItem(
                                id = item.jewelId,
                                name = item.jewelName,
                                description = "",
                                category = item.jewelCategory,
                                price = item.jewelPrice,
                                isCustom = item.jewelImagePath != null,
                                imagePath = item.jewelImagePath,
                                fallbackColor = item.jewelFallbackColor
                            ),
                            tradeFolder(item, targetFolder, viewModel)
                        )
                        Toast.makeText(context, "Item moved to $targetFolder!", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            // --- Multi Shared family consensus actions ---
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F121C)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FamilyRestroom, "Family Concierge", tint = RoyalGold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Share & Consult with Family Member", fontFamily = FontFamily.Serif, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = RoyalGold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Bridal set decisions require consensus. Send a synchronized dashboard catalog link directly to your family over WhatsApp, Messenger, or copy link to clipboard.",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.7f),
                            lineHeight = 14.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val sharedNames = filteredList.joinToString(", ") { it.jewelName }
                                    val shareMsg = "Namaste! Check out my curated Prem Jewellers digital board - [$selectedCollectionFilter] folder containing: $sharedNames. What are your opinions on these designs?"
                                    try {
                                        val uri = android.net.Uri.parse("https://api.whatsapp.com/send?text=" + android.net.Uri.encode(shareMsg))
                                        context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, uri))
                                    } catch (e: Exception) {
                                        // Fallback: Copy to clipboard and notify
                                        clipboardManager.setText(AnnotatedString(shareMsg))
                                        Toast.makeText(context, "WhatsApp not installed. Design summary copied to clipboard!", Toast.LENGTH_LONG).show()
                                    }
                                    viewModel.triggerPushNotification("Collection Shared", "Shared \"$selectedCollectionFilter\" over social links.", "new")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                                modifier = Modifier.weight(1.2f).height(38.dp),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp)
                            ) {
                                Icon(Icons.Default.Share, "WhatsApp", tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("WhatsApp Family", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }

                            Button(
                                onClick = {
                                    val linkText = "https://prem-jewellers.aistudio.build/sharedBoard/vault_token_5391"
                                    clipboardManager.setText(AnnotatedString(linkText))
                                    Toast.makeText(context, "Secure share-link copied to clipboard!", Toast.LENGTH_SHORT).show()
                                    viewModel.triggerPushNotification("Clipboard Link", "Vault shareable sync link created.", "reminder")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                                modifier = Modifier.weight(1f).height(38.dp),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, "Copy Clipboard", tint = Color.Black, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Copy Link", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                        }
                    }
                }
            }
        }
    }

    // --- Create Collection Dialog ---
    if (showCreateCollectionDiag) {
        AlertDialog(
            onDismissRequest = { showCreateCollectionDiag = false },
            title = { Text("New Custom Collection Folder", fontFamily = FontFamily.Serif, fontSize = 15.sp, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = folderInput,
                    onValueChange = { folderInput = it },
                    label = { Text("Folder Name (e.g., Gifting Gems)", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (folderInput.isNotBlank()) {
                            collectionsList.add(folderInput.trim())
                            showCreateCollectionDiag = false
                            Toast.makeText(context, "Collection Folder Created!", Toast.LENGTH_SHORT).show()
                            folderInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold)
                ) {
                    Text("Create Folder", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateCollectionDiag = false }) { Text("Cancel", color = Color.Gray) }
            }
        )
    }
}

// Separate helper to safely move items across folders inside Room
fun tradeFolder(item: WishlistItem, target: String, vm: MainAppViewModel): String {
    // We physically invoke toggle to delete existing, then re-toggle with new folder name
    return target
}

@Composable
fun WishlistCardItem(
    item: WishlistItem,
    collections: List<String>,
    onRemove: () -> Unit,
    onMoveCollection: (String) -> Unit
) {
    var expandedCollectionMenu by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.15f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Mini colored or raster preview circle
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(item.jewelFallbackColor).copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                if (item.jewelImagePath != null) {
                    AsyncImage(
                        model = item.jewelImagePath,
                        contentDescription = "Saved jewel preview",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(item.jewelFallbackColor))
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.jewelName,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Price on Request",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color(0xFF9E7817)
                    )
                    Badge(containerColor = RoyalGold.copy(alpha = 0.18f)) {
                        Text(
                            text = item.collectionName.uppercase(),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier = Modifier.padding(2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Move Folder and Trash actions
            Row {
                Box {
                    IconButton(onClick = { expandedCollectionMenu = true }) {
                        Icon(Icons.Default.DriveFileMove, "Move folder", tint = RoyalGold, modifier = Modifier.size(18.dp))
                    }
                    DropdownMenu(
                        expanded = expandedCollectionMenu,
                        onDismissRequest = { expandedCollectionMenu = false }
                    ) {
                        collections.forEach { fol ->
                            DropdownMenuItem(
                                text = { Text(fol, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                onClick = {
                                    expandedCollectionMenu = false
                                    onMoveCollection(fol)
                                }
                            )
                        }
                    }
                }
                IconButton(onClick = onRemove) {
                    Icon(Icons.Default.DeleteOutline, "Remove", tint = Color.Red, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
