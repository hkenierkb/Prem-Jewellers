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
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.WishingDesign
import com.example.ui.theme.LightCream
import com.example.ui.theme.RoyalGold
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun BespokeTab(
    viewModel: MainAppViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeUser by viewModel.activeUser.collectAsState()
    val isOwnerMode by viewModel.isOwnerMode.collectAsState()
    val customDesigns by viewModel.wishingDesignsList.collectAsState()
    val chatMessages by viewModel.chatMessages.collectAsState()

    val isOwner = activeUser?.phoneNumber?.trim() == "9425383165" || isOwnerMode
    val filteredDrafts = remember(customDesigns, activeUser, isOwner) {
        if (isOwner) {
            customDesigns
        } else {
            customDesigns.filter { draft ->
                val userPhone = activeUser?.phoneNumber?.trim() ?: ""
                if (userPhone.isNotEmpty()) {
                    draft.contactNo.trim() == userPhone
                } else {
                    false
                }
            }
        }
    }

    var activeSubTab by remember { mutableStateOf(0) } // 0 = Bespoke Commissions, 1 = Live Helpdesk Chat

    // Bespoke upload variables
    var showUploadDraftDiag by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LightCream)
    ) {
        // --- Multi Sub Tabs Slider Toggle Header ---
        TabRow(
            selectedTabIndex = activeSubTab,
            containerColor = Color.White,
            contentColor = RoyalGold,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[activeSubTab]),
                    color = RoyalGold
                )
            }
        ) {
            Tab(
                selected = activeSubTab == 0,
                onClick = { activeSubTab = 0 },
                text = { Text("Custom Commission Drafts", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                icon = { Icon(Icons.Default.DesignServices, "Drawings Drawer", modifier = Modifier.size(16.dp)) }
            )
            Tab(
                selected = activeSubTab == 1,
                onClick = { activeSubTab = 1 },
                text = { Text("Live Chat Desk", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                icon = { Icon(Icons.Default.QuestionAnswer, "In-app Chat Helpdesk", modifier = Modifier.size(16.dp)) }
            )
        }

        Box(modifier = Modifier.fillMaxSize().weight(1f)) {
            when (activeSubTab) {
                0 -> {
                    // Commissions drafts dashboard
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Jewelry Customizer",
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = RoyalGold
                                    )
                                    Text("Submit design blueprints or sketch files to let our designers draft it.", fontSize = 11.sp, color = Color.Gray)
                                }
                                Button(
                                    onClick = { showUploadDraftDiag = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Text("+ Start Draft", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (filteredDrafts.isEmpty()) {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.15f)),
                                    modifier = Modifier.padding(vertical = 12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(Icons.Default.Gesture, "Sketch Outline", tint = RoyalGold, modifier = Modifier.size(44.dp))
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text("No blueprints submitted yet.", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                        Text("Begin by uploading reference photos or drawn outlines and we'll calculate physical pricing models instantly.", fontSize = 10.5.sp, color = Color.Gray, textAlign = TextAlign.Center)
                                    }
                                }
                            }
                        } else {
                            items(filteredDrafts) { draft ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.15f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(70.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(draft.fallbackColor).copy(alpha = 0.12f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (draft.imagePath != null) {
                                                AsyncImage(
                                                    model = draft.imagePath,
                                                    contentDescription = "Bespoke upload sketch",
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )
                                            } else {
                                                Icon(Icons.Default.Highlight, "Procedural design", tint = RoyalGold, modifier = Modifier.size(24.dp))
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Badge(containerColor = Color(0xFF0F121C)) {
                                                    Text(draft.category.uppercase(), color = RoyalGold, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(2.dp))
                                                }
                                                val dateStr = SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(draft.uploadedAt))
                                                Text(dateStr, fontSize = 8.5.sp, color = Color.Gray)
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(draft.description, fontSize = 11.sp, color = Color.DarkGray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("Design Quote: Valuation pending", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9E7817))
                                            
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                val isCreatedByMe = remember(activeUser, draft) {
                                                    activeUser == null || 
                                                    (draft.customerName.trim().lowercase() == activeUser?.fullName?.trim()?.lowercase() &&
                                                     draft.contactNo.trim() == activeUser?.phoneNumber?.trim())
                                                }
                                                Badge(containerColor = Color(0xFFE2E4E9)) {
                                                    Text("Status: Under Artisan Design Draft", color = Color.DarkGray, fontSize = 8.5.sp, modifier = Modifier.padding(2.dp))
                                                }
                                                if (isCreatedByMe) {
                                                    Badge(containerColor = Color(0xFFE8F5E9)) {
                                                        Text("Your Design", color = Color(0xFF2E7D32), fontSize = 8.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(2.dp))
                                                    }
                                                } else {
                                                    Badge(containerColor = Color(0xFFECEFF1)) {
                                                        Text("Created by ${draft.customerName}", color = Color.Gray, fontSize = 8.5.sp, modifier = Modifier.padding(2.dp))
                                                    }
                                                }
                                            }
                                        }

                                        val isCreatedByMe = remember(activeUser, draft) {
                                            activeUser == null || 
                                            (draft.customerName.trim().lowercase() == activeUser?.fullName?.trim()?.lowercase() &&
                                             draft.contactNo.trim() == activeUser?.phoneNumber?.trim())
                                        }
                                        if (isCreatedByMe) {
                                            IconButton(onClick = { viewModel.removeWishingDesign(draft) }) {
                                                Icon(Icons.Default.DeleteOutline, "Remove Draft", tint = Color.Red, modifier = Modifier.size(18.dp))
                                            }
                                        } else {
                                            IconButton(
                                                onClick = { 
                                                    Toast.makeText(context, "You cannot edit or delete designs submitted by other clients.", Toast.LENGTH_SHORT).show()
                                                }
                                            ) {
                                                Icon(Icons.Default.Lock, "Read-Only Design", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    // Helpdesk integrated chat workspace
                    var chatInputText by remember { mutableStateOf("") }
                    
                    // States for non-logged in guest user so they can chat privately
                    var typedPhone by remember { mutableStateOf("") }
                    var typedName by remember { mutableStateOf("") }
                    
                    val effectivePhone = remember(activeUser, typedPhone) {
                        activeUser?.phoneNumber ?: typedPhone.ifBlank { "Guest" }
                    }
                    val effectiveName = remember(activeUser, typedName) {
                        activeUser?.fullName ?: typedName.ifBlank { "Guest User" }
                    }

                    // Group threads if owner
                    val chatThreads = remember(chatMessages) {
                        chatMessages.groupBy { it.customerPhone }
                            .filterKeys { it.isNotBlank() }
                    }
                    
                    var selectedClientPhone by remember { mutableStateOf("") }
                    
                    // Automatically pick first thread if none is selected
                    LaunchedEffect(chatThreads) {
                        if (selectedClientPhone.isBlank() && chatThreads.isNotEmpty()) {
                            selectedClientPhone = chatThreads.keys.first()
                        }
                    }
                    
                    val threadMessages = remember(chatMessages, selectedClientPhone, isOwner, effectivePhone) {
                        if (isOwner) {
                            chatMessages.filter { it.customerPhone == selectedClientPhone }
                        } else {
                            chatMessages.filter { it.customerPhone == effectivePhone }
                        }
                    }

                    Column(modifier = Modifier.fillMaxSize()) {
                        TopAppBar(
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(8.dp).background(Color.Green, CircleShape))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            text = if (isOwner) "Exclusive Jeweller Inbox" else "Private Studio Chat with Bablu", 
                                            fontSize = 13.sp, 
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text("Direct line to Prem Jewellers Atelier • Online", fontSize = 9.sp, color = Color.Gray)
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                            actions = {
                                TextButton(onClick = { viewModel.clearLiveChat() }) {
                                    Text("Clear All Chats", color = Color.Red, fontSize = 10.sp)
                                }
                            }
                        )

                        // If user is owner, present horizontal bar with each customer's phone to choose who to reply to!
                        if (isOwner) {
                            if (chatThreads.isNotEmpty()) {
                                LazyRow(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color.White)
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    item {
                                        Text("Select Client Chat:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = RoyalGold)
                                    }
                                    items(chatThreads.keys.toList()) { phone ->
                                        val cName = chatThreads[phone]?.firstOrNull()?.customerName ?: "Guest"
                                        val isSelected = phone == selectedClientPhone
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { selectedClientPhone = phone },
                                            label = { Text("$cName ($phone)", fontSize = 10.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = RoyalGold.copy(alpha = 0.2f),
                                                selectedLabelColor = Color.Black
                                            )
                                        )
                                    }
                                }
                                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFFFF9E6))
                                        .padding(10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No customer chat sessions active yet.", fontSize = 11.sp, color = Color.DarkGray, fontWeight = FontWeight.Medium)
                                }
                            }
                        } else {
                            // If a non-logged in guest user, ask them to input who they are so we keep a separate chat database partition
                            if (activeUser == null) {
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                                    colors = CardDefaults.cardColors(containerColor = RoyalGold.copy(alpha = 0.08f)),
                                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.25f))
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("Connect with Master Artisan Bablu Soni (9425383165)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                        Text("Your messages will be private & secure between just you and our atelier.", fontSize = 9.sp, color = Color.Gray)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = typedName,
                                                onValueChange = { typedName = it },
                                                placeholder = { Text("Your Signature Name", fontSize = 10.sp) },
                                                modifier = Modifier.weight(1f).height(46.dp),
                                                singleLine = true,
                                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalGold, unfocusedBorderColor = Color.Gray),
                                                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp)
                                            )
                                            OutlinedTextField(
                                                value = typedPhone,
                                                onValueChange = { typedPhone = it },
                                                placeholder = { Text("Your Contact Mobile", fontSize = 10.sp) },
                                                modifier = Modifier.weight(1f).height(46.dp),
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalGold, unfocusedBorderColor = Color.Gray),
                                                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Message boards list
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (threadMessages.isEmpty()) {
                                item {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(Icons.Default.SpeakerNotes, "Advisor suite", tint = RoyalGold, modifier = Modifier.size(38.dp))
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = if (isOwner) "Select a customer thread above to begin chatting privately." else "Welcome to your Private Concierge Chat", 
                                            fontWeight = FontWeight.Bold, 
                                            fontSize = 12.sp,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = if (isOwner) "You can converse one-on-one with clients regarding their customized specifications." else "Direct secure messaging with our master designer Bablu Soni. Enter details and talk securely about resizing or orders.", 
                                            fontSize = 10.sp, 
                                            color = Color.Gray, 
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            } else {
                                items(threadMessages) { chat ->
                                    val isMeSender = (isOwner && chat.sender == "Jeweller") || (!isOwner && chat.sender == "Customer")
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = if (isMeSender) Arrangement.End else Arrangement.Start
                                    ) {
                                        Card(
                                            shape = RoundedCornerShape(
                                                topStart = 12.dp,
                                                topEnd = 12.dp,
                                                bottomStart = if (isMeSender) 12.dp else 0.dp,
                                                bottomEnd = if (isMeSender) 0.dp else 12.dp
                                            ),
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isMeSender) Color(0xFF0F121C) else Color.White
                                            ),
                                            border = if (isMeSender) null else BorderStroke(1.dp, RoyalGold.copy(alpha = 0.28f)),
                                            modifier = Modifier.widthIn(max = 260.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                val senderLabel = if (chat.sender == "Jeweller") "Atelier Designer" else chat.customerName
                                                Text(
                                                    text = senderLabel,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isMeSender) RoyalGold.copy(alpha = 0.7f) else Color.DarkGray
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = chat.message,
                                                    fontSize = 11.sp,
                                                    color = if (isMeSender) RoyalGold else Color.Black,
                                                    lineHeight = 14.sp
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                val dateStr = SimpleDateFormat("hh:mm a", Locale.US).format(Date(chat.sentAt))
                                                Text(
                                                    text = dateStr,
                                                    fontSize = 8.sp,
                                                    color = Color.Gray,
                                                    modifier = Modifier.align(Alignment.End)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Send row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White)
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = chatInputText,
                                onValueChange = { chatInputText = it },
                                placeholder = { 
                                    val ph = if (isOwner) "Reply to $selectedClientPhone..." else "Describe designs resizing or enquire rate..."
                                    Text(ph, fontSize = 11.5.sp) 
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chat_typing_field"),
                                singleLine = true,
                                shape = RoundedCornerShape(20.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = RoyalGold,
                                    unfocusedBorderColor = Color.LightGray
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            IconButton(
                                onClick = {
                                    if (chatInputText.isNotBlank()) {
                                        if (isOwner) {
                                            val clientName = chatThreads[selectedClientPhone]?.firstOrNull()?.customerName ?: "Customer"
                                            viewModel.sendChatMessage(chatInputText.trim(), selectedClientPhone, clientName)
                                        } else {
                                            viewModel.sendChatMessage(chatInputText.trim(), effectivePhone, effectiveName)
                                        }
                                        chatInputText = ""
                                    }
                                },
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(RoyalGold, CircleShape)
                            ) {
                                Icon(Icons.Default.Send, "Send message", tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // --- Start Draft Sheet Dialog ---
    if (showUploadDraftDiag) {
        AddBespokeDraftDialog(
            activeUser = activeUser,
            onDismiss = { showUploadDraftDiag = false },
            onConfirmAdd = { name, phone, desc, category, budget, path ->
                viewModel.submitWishingDesign(name, phone, desc, category, budget, path)
                showUploadDraftDiag = false
                Toast.makeText(context, "Craft blueprint submitted! Check status.", Toast.LENGTH_LONG).show()
                activeSubTab = 0 // routes to Commissions panel
            }
        )
    }
}

// Add BespokeDraft dialog helper
@Composable
fun AddBespokeDraftDialog(
    activeUser: com.example.data.RegisteredUser?,
    onDismiss: () -> Unit,
    onConfirmAdd: (name: String, phone: String, desc: String, category: String, budget: Double, path: String?) -> Unit
) {
    var name by remember { mutableStateOf(activeUser?.fullName ?: "") }
    var phone by remember { mutableStateOf(activeUser?.phoneNumber ?: "") }
    var desc by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Necklace") }
    var budgetStr by remember { mutableStateOf("") }

    var sketchUri by remember { mutableStateOf<Uri?>(null) }
    val photoPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { sketchUri = it }

    val categories = listOf("Necklace", "Earring", "Tiara", "Bracelet", "Ring")
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Gesture, "Drawings Drawer", tint = RoyalGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Customizer Draft", fontFamily = FontFamily.Serif, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text("Upload your sketched ideas or desired designs references for direct artisanal review:", fontSize = 11.sp, color = Color.Gray)

                // Sketch Image Field Clicker
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.04f))
                        .border(1.dp, RoyalGold.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .clickable { photoPickerLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    sketchUri?.let { uri ->
                        AsyncImage(model = uri, contentDescription = "Sketch", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                    } ?: run {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddPhotoAlternate, "Pick photo", tint = RoyalGold, modifier = Modifier.size(28.dp))
                            Text("Select Drawing or Reference Outline File", fontSize = 10.sp, color = RoyalGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Your Registered Signature Name", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Contact WhatsApp Mobile", fontSize = 11.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Custom Order Category:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalGold)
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
                    value = budgetStr,
                    onValueChange = { budgetStr = it },
                    label = { Text("Target Budget (INR)", fontSize = 11.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Describe gold, purity (e.g., Kundan 22K), diamond details", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && phone.isNotBlank() && desc.isNotBlank() && budgetStr.isNotBlank()) {
                        onConfirmAdd(
                            name,
                            phone,
                            desc,
                            selectedCategory,
                            budgetStr.toDoubleOrNull() ?: 100000.0,
                            sketchUri?.toString()
                        )
                    } else {
                        Toast.makeText(context, "Please fulfill all required fields.", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Confirm Blueprint", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Color.Gray) }
        }
    )
}

fun formatIndianBespokeCurrency(price: Double): String {
    val format = java.text.NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    return format.format(price).removeSuffix(".00")
}
