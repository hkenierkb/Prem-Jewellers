package com.example.ui

import android.graphics.Bitmap
import android.net.Uri
import android.util.Size
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.data.JewelItem
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import java.io.File
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ArTryOnCanvas(
    viewModel: MainAppViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val cameraPermissionState = rememberPermissionState(android.Manifest.permission.CAMERA)

    LaunchedEffect(Unit) {
        if (!cameraPermissionState.status.isGranted) {
            cameraPermissionState.launchPermissionRequest()
        }
    }

    val selectedJewel by viewModel.selectedJewel.collectAsState()
    val modelIndex by viewModel.selectedModelIndex.collectAsState()

    // Interactive Transformations
    val zoom by viewModel.arZoom.collectAsState()
    val offsetX by viewModel.arOffsetX.collectAsState()
    val offsetY by viewModel.arOffsetY.collectAsState()
    val rotation by viewModel.arRotation.collectAsState()

    var showCalibrationPanel by remember { mutableStateOf(false) }

    // Pulsing gemstone light sparkles
    val infiniteTransition = rememberInfiniteTransition(label = "SparkleLoop")
    val sparkleScale by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gemSparkle"
    )

    val sparkleOffsetRun by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sparkleOffsetRun"
    )

    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager }
    var sensorX by remember { mutableStateOf(0f) }
    var sensorY by remember { mutableStateOf(0f) }

    val animatedSensorX by animateFloatAsState(
        targetValue = sensorX,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "sensorX"
    )
    val animatedSensorY by animateFloatAsState(
        targetValue = sensorY,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "sensorY"
    )

    DisposableEffect(sensorManager) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event != null && event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                    // event.values[0] is X (left/right tilt), event.values[1] is Y (up/down tilt)
                    sensorX = -event.values[0] * 12f
                    sensorY = event.values[1] * 12f
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (accelSensor != null) {
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_GAME)
        }

        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    // Robustly track cameraProvider to prevent BufferQueue and Surface abandonment crashes on tab switches
    val cameraProviderState = remember { mutableStateOf<ProcessCameraProvider?>(null) }
    DisposableEffect(lifecycleOwner) {
        onDispose {
            try {
                cameraProviderState.value?.unbindAll()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Layout configuration
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("ar_fitting_box")
    ) {
        
        // --- Try-On Background Layer ---
        if (cameraPermissionState.status.isGranted) {
            // Live CameraX Feed
            Box(modifier = Modifier.fillMaxSize()) {
                AndroidView(
                    factory = { ctx ->
                        val previewView = PreviewView(ctx).apply {
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                        }
                        
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
                            try {
                                val cameraProvider = cameraProviderFuture.get()
                                cameraProviderState.value = cameraProvider
                                val preview = Preview.Builder().build().apply {
                                    setSurfaceProvider(previewView.surfaceProvider)
                                }
                                
                                val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    cameraSelector,
                                    preview
                                )
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }, androidx.core.content.ContextCompat.getMainExecutor(ctx))
                        
                        previewView
                    },
                    modifier = Modifier.fillMaxSize()
                )
                
                // Camera Indicator Badge
                Surface(
                    color = Color.Green.copy(alpha = 0.82f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .padding(16.dp)
                        .align(Alignment.TopStart)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(Color.White, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "LIVE AR CAM",
                            color = Color.Black,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            // Simulated Backdrop fitting environments
            Box(modifier = Modifier.fillMaxSize()) {
                when (modelIndex) {
                    0 -> SimulatedModelFace(categoryLabel = "Portrait Neck Profile")
                    1 -> SimulatedCollarBone(categoryLabel = "Bridal Collar Profile")
                    2 -> SimulatedEarlobe(categoryLabel = "Earlobe Showcase Profile")
                    3 -> SimulatedWristAndHand(categoryLabel = "Rings & Kada Profile")
                }

                // Call to action click permission
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                ) {
                    Button(
                        onClick = { cameraPermissionState.launchPermissionRequest() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Videocam, "Enable Camera", tint = Color.Black)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Enable Live Cam", fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // --- Master Augmented Reality Multi-Gesture Fitting Layer ---
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, panDrag, zoomChange, rotationChange ->
                        viewModel.arZoom.value = (zoom * zoomChange).coerceIn(0.2f, 4.0f)
                        viewModel.arOffsetX.value += panDrag.x
                        viewModel.arOffsetY.value += panDrag.y
                        viewModel.arRotation.value += rotationChange
                    }
                }
                .testTag("ar_touch_pane")
        ) {
            
            selectedJewel?.let { jewel ->
                val breathingX = kotlin.math.sin(sparkleOffsetRun * Math.PI.toFloat() / 180f) * 6f
                val breathingY = kotlin.math.cos(sparkleOffsetRun * Math.PI.toFloat() / 180f) * 4f
                // Render the interactive Jewelry graphic overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            translationX = offsetX + animatedSensorX + breathingX,
                            translationY = offsetY + animatedSensorY + breathingY,
                            scaleX = zoom,
                            scaleY = zoom,
                            rotationZ = rotation
                        )
                        .align(Alignment.Center)
                ) {
                    // Jewel drawing area
                    if (jewel.isCustom && !jewel.imagePath.isNullOrEmpty()) {
                        // Display customer custom jewel photo overlay with fit styling
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(Uri.parse(jewel.imagePath))
                                .crossfade(true)
                                .build(),
                            contentDescription = "Custom Jewel Try-on Overlay",
                            modifier = Modifier
                                .size(240.dp)
                                .align(Alignment.Center)
                                .testTag("custom_jewel_raster"),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        // Drawing vector high-end procedural elements with sparkly shimmer
                        Canvas(
                            modifier = Modifier
                                .size(250.dp)
                                .align(Alignment.Center)
                                .testTag("procedural_jewel_canvas")
                        ) {
                            val center = Offset(size.width / 2f, size.height / 2f)

                            val catLower = jewel.category.lowercase()
                            when {
                                catLower.contains("necklace") || catLower.contains("choker") || catLower.contains("set") -> {
                                    // Royal Multilayer Bridal Choker Golden Arc set
                                    for (layer in 0..2) {
                                        val offsetFactor = layer * 22f
                                        val neckArcPath = Path().apply {
                                            moveTo(center.x - 100f, center.y - 75f + offsetFactor * 0.4f)
                                            quadraticTo(
                                                center.x, center.y + 60f + offsetFactor,
                                                center.x + 100f, center.y - 75f + offsetFactor * 0.4f
                                            )
                                        }
                                        
                                        // Gold base path
                                        drawPath(
                                            path = neckArcPath,
                                            color = Color(0xFF9E7817),
                                            style = Stroke(width = 12f - layer * 2f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                        )
                                        drawPath(
                                            path = neckArcPath,
                                            color = if (layer == 1) Color(0xFFF3E5AB) else Color(0xFFD4AF37), // Champagne Gold / Classic
                                            style = Stroke(width = 6f - layer, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                        )
                                    }

                                    // Intricate Hanging Gemstone Droplets on the bottom layer
                                    val totalGems = 11
                                    for (i in 0 until totalGems) {
                                        val t = i.toFloat() / (totalGems - 1)
                                        val x = (1-t)*(1-t)*(center.x - 100f) + 2*(1-t)*t*center.x + t*t*(center.x + 100f)
                                        val y = (1-t)*(1-t)*(center.y - 75f + 44f * 0.4f) + 2*(1-t)*t*(center.y + 60f + 44f) + t*t*(center.y - 75f + 44f * 0.4f)
                                        
                                        // Golden link connection
                                        drawLine(
                                            color = Color(0xFFD4AF37),
                                            start = Offset(x, y),
                                            end = Offset(x, y + 15f),
                                            strokeWidth = 3f
                                        )
                                        // Mini pearls
                                        drawCircle(
                                            color = Color.White,
                                            radius = 4f,
                                            center = Offset(x, y + 8f)
                                        )
                                        // Elite Royal teardrop emerald/ruby
                                        val gemColor = if (jewel.fallbackColor != 0xFFD4AF37L) Color(jewel.fallbackColor) else Color(0xFF004B23) // Emerald Green by default
                                        drawCircle(
                                            color = gemColor,
                                            radius = 9f,
                                            center = Offset(x, y + 20f)
                                        )
                                        // Shimmer point highlighting
                                        drawCircle(
                                            color = Color.White.copy(alpha = 0.8f),
                                            radius = 2.5f,
                                            center = Offset(x - 2.5f, y + 17.5f)
                                        )
                                    }

                                    // Dynamic Sparkle sparkles
                                    drawSparkle(center.x - 45f, center.y + 40f, sparkleScale)
                                    drawSparkle(center.x + 45f, center.y + 40f, sparkleScale * 0.9f)
                                    drawSparkle(center.x, center.y + 70f, sparkleScale * 1.2f)
                                }
                                catLower.contains("mangalsutra") -> {
                                    // Varanasi Traditional Auspicious Loop
                                    val arcPath = Path().apply {
                                        moveTo(center.x - 85f, center.y - 80f)
                                        quadraticTo(center.x, center.y + 50f, center.x + 85f, center.y - 80f)
                                    }
                                    
                                    // Main thin gold thread
                                    drawPath(
                                        path = arcPath,
                                        color = Color(0xFF9E7817),
                                        style = Stroke(width = 4f)
                                    )

                                    // Onyx and gold beaded symmetry
                                    val totalBeads = 15
                                    for (i in 0 until totalBeads) {
                                        val t = i.toFloat() / (totalBeads - 1)
                                        val x = (1-t)*(1-t)*(center.x - 85f) + 2*(1-t)*t*center.x + t*t*(center.x + 85f)
                                        val y = (1-t)*(1-t)*(center.y - 80f) + 2*(1-t)*t*(center.y + 50f) + t*t*(center.y - 80f)
                                        
                                        val isBlackBead = i % 2 == 0
                                        drawCircle(
                                            color = if (isBlackBead) Color(0xFF111111) else Color(0xFFD4AF37), // Black onyx or gold
                                            radius = if (isBlackBead) 5.5f else 4f,
                                            center = Offset(x, y)
                                        )
                                    }

                                    // Heavy central custom floral auspicious pendant
                                    drawCircle(Color(0xFFD4AF37), 14f, Offset(center.x, center.y + 43f))
                                    drawCircle(Color(0xFF111111), 6f, Offset(center.x, center.y + 43f)) // Black heart
                                    
                                    // Custom ruby hanging dropdowns
                                    val rubyColor = Color(0xFFB7094C)
                                    drawCircle(rubyColor, 7f, Offset(center.x - 10f, center.y + 55f))
                                    drawCircle(rubyColor, 7f, Offset(center.x + 10f, center.y + 55f))
                                    drawCircle(Color.White, 3f, Offset(center.x, center.y + 61f))
                                    
                                    drawSparkle(center.x, center.y + 43f, sparkleScale * 1.1f)
                                }
                                catLower.contains("pendant") -> {
                                    // Elegant high-end single gold chain
                                    val chainPath = Path().apply {
                                        moveTo(center.x - 60f, center.y - 80f)
                                        quadraticTo(center.x, center.y + 20f, center.x + 60f, center.y - 80f)
                                    }
                                    drawPath(chainPath, Color(0xFFD4AF37), style = Stroke(width = 3.5f))
                                    
                                    // Beautiful teardrop link lock
                                    drawCircle(Color(0xFF9E7817), 5f, Offset(center.x, center.y + 19f))
                                    
                                    // Radiant Solitaire Medallion with diamond border
                                    val fallbackGemColor = Color(jewel.fallbackColor)
                                    drawCircle(Color.White, 16f, Offset(center.x, center.y + 36f))
                                    drawCircle(fallbackGemColor, 11f, Offset(center.x, center.y + 36f))
                                    
                                    // Star facets highlights
                                    val starPath = Path().apply {
                                        moveTo(center.x, center.y + 22f)
                                        lineTo(center.x + 4f, center.y + 32f)
                                        lineTo(center.x + 14f, center.y + 36f)
                                        lineTo(center.x + 4f, center.y + 40f)
                                        lineTo(center.x, center.y + 50f)
                                        lineTo(center.x - 4f, center.y + 40f)
                                        lineTo(center.x - 14f, center.y + 36f)
                                        lineTo(center.x - 4f, center.y + 32f)
                                        close()
                                    }
                                    drawPath(starPath, Color.White.copy(alpha = 0.52f))
                                    drawSparkle(center.x, center.y + 36f, sparkleScale * 1.3f)
                                }
                                catLower.contains("earring") || catLower.contains("jhumka") || catLower.contains("stud") -> {
                                    // High-Fidelity Twin Hanging Chandeliers aligned near left & right ears
                                    val earSeparation = 82f
                                    val positions = listOf(
                                        Offset(center.x - earSeparation, center.y - 15f),
                                        Offset(center.x + earSeparation, center.y - 15f)
                                    )

                                    for (pos in positions) {
                                        // Slender link wire
                                        drawLine(Color(0xFFD4AF37), Offset(pos.x, pos.y - 30f), pos, strokeWidth = 3f)
                                        
                                        // Upper stud floral crown
                                        drawCircle(Color(0xFF9E7817), 9f, Offset(pos.x, pos.y - 30f))
                                        drawCircle(Color.White, 5f, Offset(pos.x, pos.y - 30f))

                                        // Elegant filigree umbrella jhumka dome
                                        val jhumkaDome = Path().apply {
                                            moveTo(pos.x - 24f, pos.y + 16f)
                                            quadraticTo(pos.x, pos.y - 14f, pos.x + 24f, pos.y + 16f)
                                            close()
                                        }
                                        drawPath(jhumkaDome, Color(0xFFD4AF37))
                                        drawPath(jhumkaDome, Color(0xFF9E7817), style = Stroke(width = 2.5f))
                                        
                                        // Base Kundan ruby band rim
                                        drawLine(
                                            color = Color(jewel.fallbackColor),
                                            start = Offset(pos.x - 24f, pos.y + 16f),
                                            end = Offset(pos.x + 24f, pos.y + 16f),
                                            strokeWidth = 6f
                                        )

                                        // 5 elegant hanging pearls
                                        for (idx in -2..2) {
                                            val beadX = pos.x + (idx * 9f)
                                            val beadY = pos.y + 16f + (5f - kotlin.math.abs(idx) * 2.5f)
                                            drawLine(Color(0xFFD4AF37), Offset(beadX, beadY), Offset(beadX, beadY + 16f), 2.5f)
                                            drawCircle(Color.White, 4f, Offset(beadX, beadY + 16f))
                                        }

                                        drawSparkle(pos.x, pos.y + 4f, sparkleScale * 0.9f)
                                    }
                                }
                                catLower.contains("bangle") || catLower.contains("bracelet") || catLower.contains("kada") -> {
                                    // High contrast triple stacked traditional pure Gold Kada
                                    val r = 60f
                                    for (offset in listOf(-12f, 0f, 12f)) {
                                        drawCircle(
                                            color = Color(0xFFD4AF37),
                                            radius = r,
                                            center = Offset(center.x + offset * 0.3f, center.y + offset),
                                            style = Stroke(width = 8f)
                                        )
                                        drawCircle(
                                            color = Color(0xFF9E7817),
                                            radius = r - 2f,
                                            center = Offset(center.x + offset * 0.3f, center.y + offset),
                                            style = Stroke(width = 2f)
                                        )
                                    }

                                    // Diamond-encrusted clasp points
                                    drawCircle(Color.White, 9f, Offset(center.x, center.y - r))
                                    drawCircle(Color(jewel.fallbackColor), 5f, Offset(center.x, center.y - r))
                                    drawCircle(Color.White, 9f, Offset(center.x, center.y + r))
                                    drawCircle(Color(jewel.fallbackColor), 5f, Offset(center.x, center.y + r))

                                    // Realistic reflective facet stripes
                                    for (angle in 0..360 step 45) {
                                        val radian = Math.toRadians(angle.toDouble() + sparkleOffsetRun)
                                        val x = center.x + r * cos(radian).toFloat()
                                        val y = center.y + r * sin(radian).toFloat()
                                        drawCircle(Color.White.copy(alpha = 0.72f), 3f, Offset(x, y))
                                    }
                                    drawSparkle(center.x + r, center.y, sparkleScale)
                                }
                                catLower.contains("ring") -> {
                                    // Premium Elite Diamond Prong Band ring structure
                                    drawCircle(
                                        color = Color(0xFFE2E4E9), // Shiny Platinum base
                                        radius = 32f,
                                        center = center,
                                        style = Stroke(width = 7f)
                                    )
                                    drawCircle(
                                        color = Color(0xFFD4AF37), // Dual Tone interior
                                        radius = 29f,
                                        center = center,
                                        style = Stroke(width = 2f)
                                    )
                                    
                                    // Micro prong setting mount
                                    val mountPath = Path().apply {
                                        moveTo(center.x - 16f, center.y - 32f)
                                        lineTo(center.x - 24f, center.y - 50f)
                                        lineTo(center.x + 24f, center.y - 50f)
                                        lineTo(center.x + 16f, center.y - 32f)
                                        close()
                                    }
                                    drawPath(mountPath, Color(0xFFB0B3C0))

                                    // Glorious Cushion-cut Solitaire Gemstone
                                    val gemColor = Color(jewel.fallbackColor)
                                    drawCircle(gemColor, 22f, Offset(center.x, center.y - 50f))
                                    
                                    // Facet reflections
                                    val facetPath = Path().apply {
                                        moveTo(center.x, center.y - 68f)
                                        lineTo(center.x + 16f, center.y - 50f)
                                        lineTo(center.x, center.y - 32f)
                                        lineTo(center.x - 16f, center.y - 50f)
                                        close()
                                    }
                                    drawPath(facetPath, Color.White.copy(alpha = 0.58f))
                                    drawSparkle(center.x, center.y - 50f, sparkleScale * 1.4f)
                                }
                                catLower.contains("nose") -> {
                                    // Traditional Elegant Pearl Nose Ring (Crescent Hoop offset to left cheek)
                                    val noseOffset = Offset(center.x - 25f, center.y - 10f)
                                    
                                    // Thin gold crescent hoop
                                    drawArc(
                                        color = Color(0xFFD4AF37),
                                        startAngle = 0f,
                                        sweepAngle = 270f,
                                        useCenter = false,
                                        topLeft = Offset(noseOffset.x - 18f, noseOffset.y - 18f),
                                        size = androidx.compose.ui.geometry.Size(36f, 36f),
                                        style = Stroke(width = 3.5f)
                                    )

                                    // Hanging ruby and pearl droplets
                                    drawCircle(Color.White, 4.5f, Offset(noseOffset.x + 8f, noseOffset.y + 14f))
                                    drawCircle(Color(0xFFB7094C), 3.5f, Offset(noseOffset.x + 8f, noseOffset.y + 22f))
                                    
                                    drawSparkle(noseOffset.x + 8f, noseOffset.y + 14f, sparkleScale * 0.8f)
                                }
                                catLower.contains("tikka") -> {
                                    // Foreground Maang Tikka - Vertical hairline chain downwards
                                    val startY = center.y - 105f
                                    val endY = center.y - 45f
                                    
                                    // Beaded suspension chain
                                    drawLine(
                                        color = Color(0xFF9E7817),
                                        start = Offset(center.x, startY),
                                        end = Offset(center.x, endY),
                                        strokeWidth = 3.5f
                                    )
                                    for (y in startY.toInt()..endY.toInt() step 12) {
                                        drawCircle(Color(0xFFD4AF37), 3f, Offset(center.x, y.toFloat()))
                                    }

                                    // Gorgeous circular medallion centerpiece
                                    val emblemRadius = 18f
                                    drawCircle(Color(0xFFD4AF37), emblemRadius, Offset(center.x, endY))
                                    drawCircle(Color(jewel.fallbackColor), 11f, Offset(center.x, endY))
                                    
                                    // Glimmering micro diamonds frame
                                    for (angle in 0..360 step 60) {
                                        val rad = Math.toRadians(angle.toDouble())
                                        val frameX = center.x + emblemRadius * cos(rad).toFloat()
                                        val frameY = endY + emblemRadius * sin(rad).toFloat()
                                        drawCircle(Color.White, 3f, Offset(frameX, frameY))
                                    }

                                    drawSparkle(center.x, endY, sparkleScale * 1.2f)
                                }
                                else -> {
                                    // Default: Majestic Prince Tiara Crown base structure
                                    drawArc(
                                        color = Color(0xFFB0B3C0),
                                        startAngle = 180f,
                                        sweepAngle = 180f,
                                        useCenter = false,
                                        topLeft = Offset(center.x - 95f, center.y - 15f),
                                        size = androidx.compose.ui.geometry.Size(190f, 60f),
                                        style = Stroke(width = 4f)
                                    )
                                    val crownPoints = listOf(
                                        Offset(center.x - 80f, center.y - 12f) to Offset(center.x - 60f, center.y - 35f),
                                        Offset(center.x - 60f, center.y - 35f) to Offset(center.x - 30f, center.y - 55f),
                                        Offset(center.x - 30f, center.y - 55f) to Offset(center.x, center.y - 85f),
                                        Offset(center.x, center.y - 85f) to Offset(center.x + 30f, center.y - 55f),
                                        Offset(center.x + 30f, center.y - 55f) to Offset(center.x + 60f, center.y - 35f),
                                        Offset(center.x + 60f, center.y - 35f) to Offset(center.x + 80f, center.y - 12f)
                                    )
                                    for (item in crownPoints) {
                                        drawLine(color = Color(0xFFD4AF37), start = item.first, end = item.second, strokeWidth = 5f)
                                    }
                                    drawCircle(Color(jewel.fallbackColor), 14f, Offset(center.x, center.y - 85f))
                                    drawCircle(Color.White, 6f, Offset(center.x, center.y - 85f))
                                    drawSparkle(center.x, center.y - 85f, sparkleScale)
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- AR Calibration Overlay ---
        if (showCalibrationPanel) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.85f)),
                border = BorderStroke(1.dp, Color(0xFFD4AF37).copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 70.dp, start = 16.dp, end = 16.dp)
                    .fillMaxWidth()
                    .testTag("fit_calibration_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Tune, "Calibrate", tint = Color(0xFFD4AF37), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Virtual TRY-ON Precision Calibration", 
                                color = Color.White, 
                                fontSize = 11.sp, 
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(
                            onClick = { showCalibrationPanel = false },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Close, "Close calibration", tint = Color.Gray, modifier = Modifier.size(14.dp))
                        }
                    }
                    Text(
                        "Calibrate dimensions & angle using high-precision microscopic sliders.", 
                        color = Color.LightGray, 
                        fontSize = 9.sp
                    )

                    // 1. Zoom Slider
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Scale Ratio (Size Fit)", color = Color.Gray, fontSize = 9.sp)
                            Text(String.format(Locale.US, "%.2fx", zoom), color = Color(0xFFD4AF37), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = zoom,
                            onValueChange = { viewModel.arZoom.value = it },
                            valueRange = 0.2f..4.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFD4AF37),
                                activeTrackColor = Color(0xFFD4AF37),
                                inactiveTrackColor = Color.DarkGray
                            ),
                            modifier = Modifier.height(24.dp)
                        )
                    }

                    // 2. Horizontal Offset Slider
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Horizontal Align (X-Axis)", color = Color.Gray, fontSize = 9.sp)
                            Text(String.format(Locale.US, "%.0f px", offsetX), color = Color(0xFFD4AF37), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = offsetX,
                            onValueChange = { viewModel.arOffsetX.value = it },
                            valueRange = -300f..300f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFD4AF37),
                                activeTrackColor = Color(0xFFD4AF37),
                                inactiveTrackColor = Color.DarkGray
                            ),
                            modifier = Modifier.height(24.dp)
                        )
                    }

                    // 3. Vertical Offset Slider
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Vertical Align (Y-Axis)", color = Color.Gray, fontSize = 9.sp)
                            Text(String.format(Locale.US, "%.0f px", offsetY), color = Color(0xFFD4AF37), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = offsetY,
                            onValueChange = { viewModel.arOffsetY.value = it },
                            valueRange = -500f..500f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFD4AF37),
                                activeTrackColor = Color(0xFFD4AF37),
                                inactiveTrackColor = Color.DarkGray
                            ),
                            modifier = Modifier.height(24.dp)
                        )
                    }

                    // 4. Rotation Slider
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Styling Slant (Z-Rotate)", color = Color.Gray, fontSize = 9.sp)
                            Text(String.format(Locale.US, "%.1f°", rotation), color = Color(0xFFD4AF37), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = rotation,
                            onValueChange = { viewModel.arRotation.value = it },
                            valueRange = -180f..180f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFD4AF37),
                                activeTrackColor = Color(0xFFD4AF37),
                                inactiveTrackColor = Color.DarkGray
                            ),
                            modifier = Modifier.height(24.dp)
                        )
                    }
                }
            }
        }

        // --- AR Canvas Reset & Control Assist Overlays ---
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 20.dp)
                .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(13.dp))
                .padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    viewModel.arZoom.value = 1.0f
                    viewModel.arOffsetX.value = 0f
                    viewModel.arOffsetY.value = 0f
                    viewModel.arRotation.value = 0f
                },
                modifier = Modifier.size(34.dp)
            ) {
                Icon(Icons.Default.Refresh, "Reset Placement", tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .width(1.dp)
                    .height(20.dp)
                    .background(Color.White.copy(alpha = 0.3f))
            )
            IconButton(
                onClick = { showCalibrationPanel = !showCalibrationPanel },
                modifier = Modifier.size(34.dp).testTag("button_calibrate")
            ) {
                Icon(
                    imageVector = Icons.Default.Tune, 
                    contentDescription = "Calibrate Fit", 
                    tint = if (showCalibrationPanel) Color(0xFFD4AF37) else Color.White, 
                    modifier = Modifier.size(18.dp)
                )
            }
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .width(1.dp)
                    .height(20.dp)
                    .background(Color.White.copy(alpha = 0.3f))
            )
            Text(
                text = "Pinch to Scale • Spin to Rotate • Drag to Position",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// Canvas extension helper to draw sparkly diamond sparkles
fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSparkle(x: Float, y: Float, scale: Float) {
    if (scale < 0.4f) return
    val p = Path().apply {
        moveTo(x, y - (18f * scale))
        quadraticTo(x, y, x + (18f * scale), y)
        quadraticTo(x, y, x, y + (18f * scale))
        quadraticTo(x, y, x - (18f * scale), y)
        quadraticTo(x, y, x, y - (18f * scale))
        close()
    }
    drawPath(p, Color.White)
    drawCircle(Color.White, 3f * scale, Offset(x, y))
}

// Simulated Background Models using canvas or shapes representing face features to fit correctly
@Composable
fun SimulatedModelFace(categoryLabel: String) {
    Box(modifier = Modifier.fillMaxSize()) {
        // High fidelity luxury sketch background representation of a beautiful royal face
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            
            // Warm Royal Cream Backdrop
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF1E212E), Color(0xFF0F111A))
                )
            )

            // Oval representing Face structures
            drawCircle(
                color = Color(0xFFFAF2DE).copy(alpha = 0.08f),
                radius = 280f,
                center = Offset(w / 2f, h / 2f - 180f)
            )

            // Neck outlines for chokers fits
            val neck = Path().apply {
                moveTo(w / 2f - 90f, h / 2f - 40f)
                lineTo(w / 2f - 90f, h / 2f + 250f)
                lineTo(w / 2f + 90f, h / 2f + 250f)
                lineTo(w / 2f + 90f, h / 2f - 40f)
            }
            drawPath(neck, Color(0xFFFAF2DE).copy(alpha = 0.05f))

            // Chin curves
            drawArc(
                color = Color(0xFFD4AF37).copy(alpha = 0.25f),
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w / 2f - 140f, h / 2f - 140f),
                size = androidx.compose.ui.geometry.Size(280f, 180f),
                style = Stroke(width = 3.5f)
            )
        }
        
        // Portrait Profile Title overlay
        ModelLabel(categoryLabel)
    }
}

@Composable
fun SimulatedCollarBone(categoryLabel: String) {
    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF1D2130), Color(0xFF0C0E17))
                )
            )

            // Dynamic shoulder arcs
            val p = Path().apply {
                moveTo(0f, h - 80f)
                quadraticTo(w * 0.2f, h - 220f, w * 0.4f, h - 180f)
                quadraticTo(w / 2f, h - 130f, w * 0.6f, h - 180f)
                quadraticTo(w * 0.8f, h - 220f, w, h - 80f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(p, Color(0xFFFDE9C9).copy(alpha = 0.07f))

            // Collarbones representation
            drawLine(
                Color(0xFFD4AF37).copy(alpha = 0.2f),
                Offset(w * 0.15f, h - 140f),
                Offset(w * 0.42f, h - 100f),
                strokeWidth = 3f
            )
            drawLine(
                Color(0xFFD4AF37).copy(alpha = 0.2f),
                Offset(w * 0.85f, h - 140f),
                Offset(w * 0.58f, h - 100f),
                strokeWidth = 3f
            )
        }
        
        ModelLabel(categoryLabel)
    }
}

@Composable
fun SimulatedEarlobe(categoryLabel: String) {
    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF23293D), Color(0xFF090B12)),
                    center = Offset(w / 2f, h / 2f)
                )
            )

            // Side face profile & ear arch sketch
            val earOuter = Path().apply {
                moveTo(w / 2f - 40f, h / 2f - 180f)
                quadraticTo(w / 2f + 90f, h / 2f - 160f, w / 2f + 60f, h / 2f)
                quadraticTo(w / 2f + 40f, h / 2f + 90f, w / 2f - 20f, h / 2f + 60f)
                quadraticTo(w / 2f - 60f, h / 2f + 40f, w / 2f - 30f, h / 2f - 20f)
            }
            drawPath(earOuter, Color(0xFFD4AF37).copy(alpha = 0.2f), style = Stroke(width = 4f))

            // Earlobe piercing mark where earrings will rest automatically
            drawCircle(Color(0xFFD4AF37).copy(alpha = 0.7f), 6f, Offset(w / 2f, h / 2f + 45f))
        }
        
        ModelLabel(categoryLabel)
    }
}

@Composable
fun SimulatedWristAndHand(categoryLabel: String) {
    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF161925), Color(0xFF0B0D14))
                )
            )

            // Diagonal stylized Arm & Wrist contour
            val arm = Path().apply {
                moveTo(0f, h)
                lineTo(w * 0.4f, h - 350f)
                quadraticTo(w * 0.5f, h - 330f, w * 0.55f, h - 220f)
                lineTo(w * 0.3f, h)
                close()
            }
            drawPath(arm, Color(0xFFFAF2DE).copy(alpha = 0.08f))

            // Hand contour line
            val hand = Path().apply {
                moveTo(w * 0.4f, h - 350f)
                lineTo(w * 0.52f, h - 480f) // Index Finger
                moveTo(w * 0.44f, h - 340f)
                lineTo(w * 0.60f, h - 510f) // Middle Finger
                moveTo(w * 0.47f, h - 330f)
                lineTo(w * 0.63f, h - 470f) // Ring Finger fit
            }
            drawPath(hand, Color(0xFFD4AF37).copy(alpha = 0.15f), style = Stroke(width = 3.5f))
        }
        
        ModelLabel(categoryLabel)
    }
}

@Composable
fun ModelLabel(text: String) {
    Surface(
        color = Color.Black.copy(alpha = 0.52f),
        shape = RoundedCornerShape(topStart = 0.dp, bottomStart = 16.dp, topEnd = 16.dp, bottomEnd = 0.dp),
        modifier = Modifier.padding(1.dp)
    ) {
        Text(
            text = "Fit Backdrop: $text",
            color = Color(0xFFFFF2CD),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }
}
