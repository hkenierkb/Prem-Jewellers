package com.example.ui

import android.widget.Toast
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
import androidx.compose.ui.graphics.Brush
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
import coil.compose.AsyncImage
import com.example.data.CustomerReview
import com.example.data.JewelItem
import com.example.ui.theme.LightCream
import com.example.ui.theme.RoyalGold
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CatalogTab(
    viewModel: MainAppViewModel,
    modifier: Modifier = Modifier,
    onTryInFitRoomClick: (JewelItem) -> Unit
) {
    val context = LocalContext.current
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filterCategory by viewModel.filterCategory.collectAsState()
    val filterOccasion by viewModel.filterOccasion.collectAsState()
    val filterPurity by viewModel.filterPurity.collectAsState()
    val filterMaxPrice by viewModel.filterMaxPrice.collectAsState()
    val filterMaxWeight by viewModel.filterMaxWeight.collectAsState()
    val filterStyle by viewModel.filterStyle.collectAsState()

    val filteredList by viewModel.filteredCatalogList.collectAsState()
    val selectedJewel by viewModel.selectedJewel.collectAsState()
    val comparisonList by viewModel.comparisonList.collectAsState()

    var showFiltersDetail by remember { mutableStateOf(false) }
    var showReviewFormDiag by remember { mutableStateOf(false) }
    var showBookAppointmentDiag by remember { mutableStateOf(false) }
    var showVoiceSearchDiag by remember { mutableStateOf(false) }

    val categories = listOf("All", "Necklace", "Earring", "Tiara", "Bracelet", "Ring")
    val occasions = listOf("All", "Wedding", "Daily Wear", "Gifting")
    val purities = listOf("All", "18K", "20K", "22K")
    val styles = listOf("All", "Antique", "Kundan", "Polki", "Solitaire", "Pearl")

    // Realistic Customer Preset Portrait Images for testimonial listings
    val customerGallery = listOf(
        "https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&q=80&w=200",
        "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&q=80&w=200",
        "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=200",
        "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?auto=format&fit=crop&q=80&w=200"
    )

    val showFestiveCampaigns = remember {
        val month = Calendar.getInstance().get(Calendar.MONTH)
        month in listOf(Calendar.AUGUST, Calendar.SEPTEMBER, Calendar.OCTOBER, Calendar.NOVEMBER, Calendar.APRIL)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(LightCream)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // --- Festival Campaigns Header Banner (Diwali, Akshaya Tritiya, etc.) ---
        if (showFestiveCampaigns) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "FESTIVAL CAMPAIGNS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp,
                    color = Color(0xFF9E7817),
                    fontFamily = FontFamily.Serif
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Campaign Cards that apply preset filters
                    item {
                        CampaignBannerCard(
                            title = "Bridal Symphony",
                            sub = "Heavy Masterpieces",
                            colorHex = 0xFF4A0E17,
                            onClick = {
                                viewModel.filterOccasion.value = "Wedding"
                                viewModel.filterCategory.value = "Necklace"
                                viewModel.filterMaxPrice.value = 1500000.0
                                Toast.makeText(context, "Bridal filters applied!", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                    item {
                        CampaignBannerCard(
                            title = "Akshaya Tritiya",
                            sub = "Pure 22K Gold Collections",
                            colorHex = 0xFFD4AF37,
                            onClick = {
                                viewModel.filterPurity.value = "22K"
                                viewModel.filterOccasion.value = "All"
                                Toast.makeText(context, "Pure 22K gold filters active", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                    item {
                        CampaignBannerCard(
                            title = "Diwali Glow",
                            sub = "Traditional Brilliance",
                            colorHex = 0xFF14213D,
                            onClick = {
                                viewModel.filterStyle.value = "Kundan"
                                viewModel.searchQuery.value = ""
                                Toast.makeText(context, "Diwali Kundan selection active", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                    item {
                        CampaignBannerCard(
                            title = "Karva Chauth",
                            sub = "Bangles & Set Elegance",
                            colorHex = 0xFF3D0C11,
                            onClick = {
                                viewModel.filterCategory.value = "Bracelet"
                                viewModel.filterOccasion.value = "Wedding"
                                Toast.makeText(context, "Bangles filter applied!", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }
        }

        // --- Search bar & Voice Search Mic Option ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("catalog_search_input"),
                    placeholder = { Text("Search ornaments (e.g., kundan, choker)...", fontSize = 13.sp) },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, "Search Icon", tint = Color.Gray) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                Icon(Icons.Default.Close, "Clear", tint = Color.Gray)
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedIndicatorColor = RoyalGold,
                        unfocusedIndicatorColor = RoyalGold.copy(alpha = 0.5f)
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                
                // Voice Micro button
                IconButton(
                    onClick = { showVoiceSearchDiag = true },
                    modifier = Modifier
                        .size(48.dp)
                        .background(RoyalGold, CircleShape)
                        .testTag("button_voice_search")
                ) {
                    Icon(Icons.Default.Mic, "Speech Input", tint = Color.White)
                }
            }
        }

        // --- Categories Pill Selects ---
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { cat ->
                    val active = filterCategory.lowercase() == cat.lowercase()
                    FilterPill(
                        text = cat,
                        isActive = active,
                        onClick = { viewModel.filterCategory.value = cat }
                    )
                }
            }
        }

        // --- Filters Toggle bar info ---
        item {
            Card(
                onClick = { showFiltersDetail = !showFiltersDetail },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.28f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FilterList, "Filters", tint = Color(0xFF9E7817))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Filter by: Purity, Budget, Weight & Occasion",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF333333)
                        )
                    }
                    Icon(
                        if (showFiltersDetail) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        "Toggle Expand",
                        tint = RoyalGold
                    )
                }
            }
        }

        // --- Expanded Advanced Filters Sliders & Dropdowns ---
        if (showFiltersDetail) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.15f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Occasion Selector
                        Text("Occasion Categorization", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalGold)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            occasions.forEach { occ ->
                                val active = filterOccasion == occ
                                FilterPillSmall(occ, active) { viewModel.filterOccasion.value = occ }
                            }
                        }

                        // Gold Purity Selector
                        Text("Gold Purity (Karat Standards)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalGold)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            purities.forEach { pur ->
                                val active = filterPurity == pur
                                FilterPillSmall(pur, active) { viewModel.filterPurity.value = pur }
                            }
                        }

                        // Style selector
                        Text("Style Heritage Tag", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalGold)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            styles.forEach { sty ->
                                val active = filterStyle == sty
                                FilterPillSmall(sty, active) { viewModel.filterStyle.value = sty }
                            }
                        }

                        // Budget Limit Slider
                        Column {
                            val formattedBudget = NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(filterMaxPrice).removeSuffix(".00")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Maximum Budget", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalGold)
                                Text(formattedBudget, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                            }
                            Slider(
                                value = filterMaxPrice.toFloat(),
                                onValueChange = { viewModel.filterMaxPrice.value = it.toDouble() },
                                valueRange = 50000.0f..1500000.0f,
                                colors = SliderDefaults.colors(
                                    thumbColor = RoyalGold,
                                    activeTrackColor = RoyalGold,
                                    inactiveTrackColor = RoyalGold.copy(alpha = 0.24f)
                                )
                            )
                        }

                        // Weight Slider
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Maximum Weight", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalGold)
                                Text("${filterMaxWeight.toInt()} grams", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                            }
                            Slider(
                                value = filterMaxWeight.toFloat(),
                                onValueChange = { viewModel.filterMaxWeight.value = it.toDouble() },
                                valueRange = 10f..120f,
                                colors = SliderDefaults.colors(
                                    thumbColor = RoyalGold,
                                    activeTrackColor = RoyalGold,
                                    inactiveTrackColor = RoyalGold.copy(alpha = 0.24f)
                                )
                            )
                        }

                        // Reset Button
                        TextButton(
                            onClick = {
                                viewModel.searchQuery.value = ""
                                viewModel.filterCategory.value = "All"
                                viewModel.filterOccasion.value = "All"
                                viewModel.filterPurity.value = "All"
                                viewModel.filterMaxPrice.value = 1500000.0
                                viewModel.filterMaxWeight.value = 120.0
                                viewModel.filterStyle.value = "All"
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Reset All Filters", color = Color.Red, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // --- Catalog Grid list ---
        item {
            Text(
                text = "CURATED PREMIUM DESIGNS (${filteredList.size})",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp,
                color = Color(0xFF9E7817),
                fontFamily = FontFamily.Serif
            )
        }

        if (filteredList.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.SearchOff, "No Results", modifier = Modifier.size(54.dp), tint = Color.Gray)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No matching designs found in the Vault.", fontWeight = FontWeight.Medium, color = Color.Gray, fontSize = 14.sp)
                    Text("Try modifying your purity, budget or search tags.", color = Color.Gray.copy(alpha = 0.7f), fontSize = 11.sp)
                }
            }
        } else {
            items(filteredList) { jewel ->
                val isSelected = selectedJewel?.id == jewel.id
                val isInComp = comparisonList.any { it.id == jewel.id }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectJewel(jewel) }
                        .testTag("catalog_item_${jewel.id}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0xFFFAF2DE) else Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) RoyalGold else RoyalGold.copy(alpha = 0.15f)
                    )
                ) {
                    Column {
                        // Image layer with category and try CTA banner
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .background(Color(jewel.fallbackColor).copy(alpha = 0.15f))
                        ) {
                            // Check if has imagePath else procedural
                            if (jewel.imagePath != null) {
                                AsyncImage(
                                    model = jewel.imagePath,
                                    contentDescription = jewel.name,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                // Draw high-contrast preview badge representation
                                Box(
                                    modifier = Modifier
                                        .size(90.dp)
                                        .clip(CircleShape)
                                        .background(Color(jewel.fallbackColor))
                                        .border(2.dp, Color.White, CircleShape)
                                        .align(Alignment.Center)
                                ) {
                                    Icon(
                                        imageVector = when (jewel.category.lowercase()) {
                                            "necklace" -> Icons.Default.AcUnit
                                            "bracelet" -> Icons.Default.AllInclusive
                                            "earring" -> Icons.Default.AutoAwesome
                                            "tiara" -> Icons.Default.FilterVintage
                                            else -> Icons.Default.OfflineBolt
                                        },
                                        contentDescription = "Graphic indicator",
                                        tint = Color.White,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .align(Alignment.Center)
                                    )
                                }
                            }

                            // Try on overlays CTA
                            Button(
                                onClick = { onTryInFitRoomClick(jewel) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                                    .height(30.dp),
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(Icons.Default.Videocam, "Try-on", tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Virtual Try-On", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }

                            // Category badge tag
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp)
                            ) {
                                Badge(containerColor = Color.Black.copy(alpha = 0.6f)) {
                                    Text(jewel.category.uppercase(), color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(2.dp))
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Badge(containerColor = Color(0xFF9E7817)) {
                                    Text(viewModel.getSimulatedPurity(jewel), color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(2.dp))
                                }
                            }
                        }

                        // Product specs and parameters details
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = jewel.name,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color(0xFF0F121C),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "Price on Request",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = Color(0xFF9E7817)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = jewel.description,
                                fontSize = 11.sp,
                                color = Color.DarkGray,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 15.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            // Weight information & rating display tag
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Scale, "Weight", tint = RoyalGold, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Weight: ${String.format("%.2f", viewModel.getSimulatedWeight(jewel))}g",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.DarkGray
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Star, "Rating", tint = RoyalGold, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = "4.9 (42 reviews)",
                                        fontSize = 10.sp,
                                        color = Color.DarkGray
                                    )
                                }
                            }

                            // If expanded selected, show multi-views, 360-degree interactive sliders and actions
                            if (isSelected) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Divider(color = RoyalGold.copy(alpha = 0.15f))
                                Spacer(modifier = Modifier.height(10.dp))

                                // Multiple photos & 360° Drag & Video controls
                                InteractiveMediaShowcase(viewModel, jewel)

                                Spacer(modifier = Modifier.height(12.dp))

                                // Core CTA Actions Row: Send on WhatsApp, Book Appointment, Request Price, Wishlist
                                ActionButtonsMatrix(
                                    viewModel = viewModel,
                                    jewel = jewel,
                                    isInComp = isInComp,
                                    onBookClick = { showBookAppointmentDiag = true }
                                )

                                Spacer(modifier = Modifier.height(12.dp))
                                Divider(color = RoyalGold.copy(alpha = 0.15f))
                                Spacer(modifier = Modifier.height(10.dp))

                                // Real customer reviews lists
                                ReviewBoardSection(
                                    viewModel = viewModel,
                                    jewel = jewel,
                                    customerGallery = customerGallery,
                                    onAddReviewClick = { showReviewFormDiag = true }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // --- Add Review dialog ---
    if (showReviewFormDiag && selectedJewel != null) {
        AddReviewDialog(
            jewel = selectedJewel!!,
            onDismiss = { showReviewFormDiag = false },
            onSubmit = { name, rating, text ->
                viewModel.submitCustomerReview(selectedJewel!!.id, name, rating, text)
                showReviewFormDiag = false
                Toast.makeText(context, "Thank you! Your testimonial has been logged.", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // --- Book Appointment Dialog ---
    if (showBookAppointmentDiag && selectedJewel != null) {
        BookShowroomAppointmentDialog(
            jewel = selectedJewel!!,
            onDismiss = { showBookAppointmentDiag = false },
            onConfirm = { name, phone, date, slot, notes ->
                viewModel.bookShowroomAppointment(name, phone, selectedJewel!!.name, date, slot, notes) {
                    showBookAppointmentDiag = false
                    Toast.makeText(context, "VIP Salon appointment booked!", Toast.LENGTH_LONG).show()
                }
            }
        )
    }

    // --- Voice Search Helpdesk Dialog ---
    if (showVoiceSearchDiag) {
        VoiceSearchSimulatorDialog(
            onDismiss = { showVoiceSearchDiag = false },
            onApplyPhrase = { phrase ->
                val feedback = viewModel.parseAndApplyVoiceCommand(phrase)
                Toast.makeText(context, feedback, Toast.LENGTH_LONG).show()
                showVoiceSearchDiag = false
                viewModel.filterCategory.value = viewModel.filterCategory.value // re-trigger flow
            }
        )
    }
}

// Custom Campaigns button cards
@Composable
fun CampaignBannerCard(
    title: String,
    sub: String,
    colorHex: Long,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(170.dp)
            .height(72.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(colorHex))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp, fontFamily = FontFamily.Serif)
            Text(sub, fontSize = 9.5.sp, color = Color.White.copy(alpha = 0.85f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

// Media showcase
@Composable
fun InteractiveMediaShowcase(viewModel: MainAppViewModel, jewel: JewelItem) {
    val viewDegrees by viewModel.viewDegrees360.collectAsState()
    val imgIndex by viewModel.currentImageIndex.collectAsState()

    var activeMediaMode by remember { mutableStateOf(0) } // 0 = 360, 1 = Photos, 2 = Video

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("360° Drag View", "Multiple Photos", "Model Video").forEachIndexed { idx, label ->
                val active = activeMediaMode == idx
                OutlinedButton(
                    onClick = { activeMediaMode = idx },
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, if (active) RoyalGold else RoyalGold.copy(alpha = 0.28f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (active) RoyalGold.copy(alpha = 0.12f) else Color.Transparent
                    ),
                    modifier = Modifier.weight(1f).height(30.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (active) Color.Black else Color.DarkGray)
                }
            }
        }

        when (activeMediaMode) {
            0 -> {
                // 360° rotation simulator slider
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.05f), RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("DRAG SLIDER TO ROTATE 360°", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = RoyalGold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Graphic that rotates procedurally with slider degrees
                        Icon(
                            Icons.Default.CropRotate, "Rotator graphic",
                            tint = Color(jewel.fallbackColor),
                            modifier = Modifier
                                .size(90.dp)
                                .background(Color.White, CircleShape)
                                .border(1.dp, RoyalGold.copy(alpha = 0.2f), CircleShape)
                                .padding(14.dp)
                        )
                    }
                    Slider(
                        value = viewDegrees,
                        onValueChange = { viewModel.viewDegrees360.value = it },
                        valueRange = 0f..360f,
                        colors = SliderDefaults.colors(
                            thumbColor = RoyalGold,
                            activeTrackColor = RoyalGold
                        )
                    )
                    Text("Viewing angle: ${viewDegrees.toInt()}°", fontSize = 9.sp, color = Color.Gray)
                }
            }
            1 -> {
                // Multi-photos carousel preview dots
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("Front Facet", "Filigree Detail", "Prong Close").forEachIndexed { idx, aspect ->
                            val selected = imgIndex == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (selected) RoyalGold.copy(alpha = 0.2f) else Color.Black.copy(alpha = 0.03f))
                                    .border(1.dp, if (selected) RoyalGold else Color.Transparent, RoundedCornerShape(4.dp))
                                    .clickable { viewModel.currentImageIndex.value = idx },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(aspect, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.05f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Collections, "Gallery icon", tint = RoyalGold, modifier = Modifier.size(34.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Atelier Closeup Shot: Part #${imgIndex + 1}", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            Text("High resolution transparency render active", fontSize = 9.sp, color = Color.Gray)
                        }
                    }
                }
            }
            2 -> {
                // Simulated model video playing
                var isPlaying by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    if (isPlaying) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = RoyalGold, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Simulating Model Runway Video Clip...", color = Color.White, fontSize = 11.sp)
                            TextButton(onClick = { isPlaying = false }) {
                                Text("Pause", color = RoyalGold, fontSize = 10.sp)
                            }
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(onClick = { isPlaying = true }) {
                                Icon(Icons.Default.PlayCircle, "Play Video", tint = RoyalGold, modifier = Modifier.size(48.dp))
                            }
                            Text("Play 15s HD Atelier Catwalk Video", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            Text("Real gold luster under ambient studio lights", color = Color.Gray, fontSize = 9.sp)
                        }
                    }
                }
            }
        }
    }
}

// CTA matrix buttons
@Composable
fun ActionButtonsMatrix(
    viewModel: MainAppViewModel,
    jewel: JewelItem,
    isInComp: Boolean,
    onBookClick: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Send on WhatsApp
            Button(
                onClick = {
                    val msg = "Namaste! I am interested in customizable bridal orders for ${jewel.name}. Please share the current price quote and customized configurations."
                    try {
                        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                            data = android.net.Uri.parse("https://api.whatsapp.com/send?text=" + android.net.Uri.encode(msg))
                        }
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(msg))
                        Toast.makeText(context, "WhatsApp not installed. Query copied to clipboard!", Toast.LENGTH_LONG).show()
                    }
                },
                modifier = Modifier.weight(1f).height(38.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)), // WhatsApp Green
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                Icon(Icons.Default.Share, "WhatsApp", tint = Color.White, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("WhatsApp Us", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            // Book Appointment slots
            Button(
                onClick = onBookClick,
                modifier = Modifier.weight(1f).height(38.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                Icon(Icons.Default.CalendarToday, "Appointment", tint = Color.Black, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Book Salon", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            }

            // Request Custom Price check
            Button(
                onClick = {
                    Toast.makeText(context, "Price Request Sent! Our executive will share current gold rates for ${jewel.name} shortly.", Toast.LENGTH_LONG).show()
                    viewModel.triggerPushNotification("Price Inquiry Sent", "Quote requested for ${jewel.name}. Our bullion suite will text details shortly.", "reminder")
                },
                modifier = Modifier.weight(1f).height(38.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F121C)),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                Icon(Icons.Default.Loyalty, "Price", tint = RoyalGold, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Request Price", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = RoyalGold)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Compare items
            OutlinedButton(
                onClick = { viewModel.toggleComparison(jewel) },
                modifier = Modifier.weight(1f).height(36.dp),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, if (isInComp) Color.Red else RoyalGold)
            ) {
                Icon(Icons.Default.Compare, "Compare", tint = if (isInComp) Color.Red else RoyalGold, modifier = Modifier.size(13.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isInComp) "Remove Compare" else "Add to Compare", fontSize = 10.sp, color = if (isInComp) Color.Red else Color.Black)
            }

            // Save to Wishlists Bag
            Button(
                onClick = { viewModel.toggleWishlist(jewel) },
                modifier = Modifier.weight(1.0f).height(36.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9E7817)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Favorite, "Wishlist", tint = Color.White, modifier = Modifier.size(13.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Save to Wishlist", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

// Review and testimonials panel list
@Composable
fun ReviewBoardSection(
    viewModel: MainAppViewModel,
    jewel: JewelItem,
    customerGallery: List<String>,
    onAddReviewClick: () -> Unit
) {
    val reviews by viewModel.allReviews.collectAsState()
    val associatedReviews = reviews.filter { it.jewelId == jewel.id }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Verified Customer Testimonials", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F121C))
            OutlinedButton(
                onClick = onAddReviewClick,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.height(26.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
                border = BorderStroke(1.dp, RoyalGold)
            ) {
                Text("+ Write Review", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = RoyalGold)
            }
        }

        // Customer gallery presets
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Client Fitting Logs:", fontSize = 9.5.sp, color = Color.Gray)
            Spacer(modifier = Modifier.width(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                customerGallery.forEachIndexed { i, url ->
                    AsyncImage(
                        model = url,
                        contentDescription = "Testimonial face",
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .border(1.dp, RoyalGold, CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text("+140 premium orders", fontSize = 9.sp, color = Color.Gray)
        }

        if (associatedReviews.isEmpty()) {
            Text("Be the first to review this spectacular hand-crafted masterpiece!", fontSize = 10.5.sp, color = Color.Gray, fontStyle = FontStyle.Italic)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                associatedReviews.forEach { rev ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.02f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(rev.customerName, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.DarkGray)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Star, "Reviewer star", tint = RoyalGold, modifier = Modifier.size(11.dp))
                                    Text(String.format("%.1f", rev.rating), fontSize = 10.sp, color = Color.DarkGray)
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(rev.reviewText, fontSize = 10.sp, color = Color.DarkGray, lineHeight = 13.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            val dateStr = SimpleDateFormat("dd MMM, yyyy", Locale.US).format(Date(rev.reviewDate))
                            Text(dateStr, fontSize = 8.5.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

// Add Review Form dialog
@Composable
fun AddReviewDialog(
    jewel: JewelItem,
    onDismiss: () -> Unit,
    onSubmit: (name: String, rating: Float, text: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var text by remember { mutableStateOf("") }
    var rating by remember { mutableStateOf(5.0f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Verified Review", fontFamily = FontFamily.Serif, fontSize = 15.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Text("Sharing your experience with ${jewel.name}.", fontSize = 11.sp, color = Color.Gray)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Your Signature Name", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Rating Star Core", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("${rating.toInt()} Stars", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalGold)
                    }
                    Slider(
                        value = rating,
                        onValueChange = { rating = it },
                        valueRange = 1f..5f,
                        steps = 3,
                        colors = SliderDefaults.colors(thumbColor = RoyalGold, activeTrackColor = RoyalGold)
                    )
                }

                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Write your premium jewellery experience...", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && text.isNotBlank()) {
                        onSubmit(name, rating, text)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Publish Review", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        }
    )
}

// Book Appointment dialog
@Composable
fun BookShowroomAppointmentDialog(
    jewel: JewelItem,
    onDismiss: () -> Unit,
    onConfirm: (name: String, phone: String, date: String, slot: String, notes: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var dateChoice by remember { mutableStateOf("05 June, 2026") }
    var slotChoice by remember { mutableStateOf("4:00 PM - 5:30 PM (Tea Service)") }
    var notes by remember { mutableStateOf("") }

    val slotsList = listOf(
        "10:30 AM - 12:00 PM (Lounge Suite)",
        "12:30 PM - 2:00 PM (Platinum Vault)",
        "2:30 PM - 4:00 PM (Atelier Suite)",
        "4:00 PM - 5:30 PM (Tea Service)",
        "6:00 PM - 7:30 PM (Candlelight Viewing)"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CalendarMonth, "Calendar", tint = RoyalGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text("VIP Atelier Booking", fontFamily = FontFamily.Serif, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text("Reserve a private viewing session for:  ${jewel.name}.", fontSize = 11.sp, color = Color.Gray)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Guest Name", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Contact Number", fontSize = 11.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dateChoice,
                    onValueChange = { dateChoice = it },
                    label = { Text("Appointment Date Choice", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Choose Stylist Lounge Window:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalGold)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    slotsList.forEach { sl ->
                        val selected = slotChoice == sl
                        Card(
                            onClick = { slotChoice = sl },
                            border = BorderStroke(1.dp, if (selected) RoyalGold else Color.LightGray.copy(alpha = 0.5f)),
                            colors = CardDefaults.cardColors(containerColor = if (selected) RoyalGold.copy(alpha = 0.12f) else Color.White),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(sl, fontSize = 10.sp, modifier = Modifier.padding(6.dp), color = if (selected) Color.Black else Color.DarkGray)
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Special requirements (e.g., customized resizing)", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && phone.isNotBlank()) {
                        onConfirm(name, phone, dateChoice, slotChoice, notes)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Reserve Lounge", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        }
    )
}

// Voice Search Simulator dialog
@Composable
fun VoiceSearchSimulatorDialog(
    onDismiss: () -> Unit,
    onApplyPhrase: (String) -> Unit
) {
    val presets = listOf(
        "Show bridal necklace under ₹5 lakh",
        "22K gold bangles",
        "Gold rings under ₹1 lakh",
        "रानी हार १८ कैरेट सोने का",
        "Gold earrings under 2 lakh"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Face, "Speech Analyzer", tint = RoyalGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Voice Assistant Simulator", fontFamily = FontFamily.Serif, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Text("Customers can speak in English or Hindi. Click a preset query below to simulate voice recognition translation input:", fontSize = 11.sp, color = Color.Gray)
                presets.forEach { pr ->
                    Card(
                        onClick = { onApplyPhrase(pr) },
                        colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.04f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, "Speech trigger", tint = RoyalGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(pr, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Color.Gray)
            }
        }
    )
}

// Helper filters pills
@Composable
fun FilterPill(text: String, isActive: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isActive) RoyalGold else Color.White)
            .border(1.dp, if (isActive) Color.Transparent else RoyalGold.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            color = if (isActive) Color.White else Color.Black,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun FilterPillSmall(text: String, isActive: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isActive) RoyalGold.copy(alpha = 0.15f) else Color.Transparent)
            .border(1.dp, if (isActive) RoyalGold else Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = if (isActive) Color.Black else Color.DarkGray,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

fun formatIndianCurrency(price: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    return format.format(price).removeSuffix(".00")
}
