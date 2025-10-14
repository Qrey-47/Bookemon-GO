package com.codewithfk.bookemonGo.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.google.ar.core.Anchor
import com.google.ar.core.Config
import com.google.ar.core.Frame
import com.google.ar.core.Plane
import com.google.ar.core.Session
import com.google.ar.core.TrackingState
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.ar.node.AnchorNode
import io.github.sceneview.node.ModelNode
import io.github.sceneview.math.Rotation
import kotlinx.coroutines.launch

private const val TAG = "HuntScreen"

@Composable
fun HuntScreen(navController: NavController) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Reference to the AR scene view
    var arSceneView by remember { mutableStateOf<ARSceneView?>(null) }

    // Track if a plane is detected
    var planeDetected by remember { mutableStateOf(false) }
    var planeCount by remember { mutableStateOf(0) }

    // Store current session and frame
    var currentSession by remember { mutableStateOf<Session?>(null) }
    var currentFrame by remember { mutableStateOf<Frame?>(null) }

    // Rotation speed (degrees per second)
    var rotationSpeed by remember { mutableStateOf(45f) }
    var showRotationDialog by remember { mutableStateOf(false) }

    // Rotation speed dialog
    if (showRotationDialog) {
        AlertDialog(
            onDismissRequest = { showRotationDialog = false },
            title = { Text("Rotation Speed") },
            text = {
                Column {
                    Text("Adjust rotation speed (degrees/second)")
                    Spacer(modifier = Modifier.height(16.dp))
                    Slider(
                        value = rotationSpeed,
                        onValueChange = { rotationSpeed = it },
                        valueRange = 0f..180f,
                        steps = 17
                    )
                    Text("Speed: ${rotationSpeed.toInt()}°/s")
                }
            },
            confirmButton = {
                TextButton(onClick = { showRotationDialog = false }) {
                    Text("Done")
                }
            }
        )
    }

    Scaffold(
        floatingActionButton = {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Rotation settings button
                SmallFloatingActionButton(
                    onClick = { showRotationDialog = true }
                ) {
                    Text("⚙️")
                }

                // Debug info
                if (planeCount > 0) {
                    Text(
                        text = "Planes: $planeCount",
                        modifier = Modifier.padding(8.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                FloatingActionButton(
                    onClick = {
                        Log.d(TAG, "Place button clicked")
                        arSceneView?.let { sceneView ->
                            currentSession?.let { session ->
                                currentFrame?.let { frame ->
                                    coroutineScope.launch {
                                        placeModelOnPlane(sceneView, session, frame, rotationSpeed)
                                    }
                                }
                            }
                        }
                    },
                    containerColor = if (planeDetected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(if (planeDetected) "Place Book" else "Scanning...")
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { ctx ->
                    ARSceneView(ctx).apply {
                        arSceneView = this

                        Log.d(TAG, "ARSceneView created")

                        // Configure AR session with best lighting
                        configureSession { session, config ->
                            Log.d(TAG, "Configuring AR session")
                            config.planeFindingMode = Config.PlaneFindingMode.HORIZONTAL
                            config.depthMode = Config.DepthMode.AUTOMATIC
                            config.instantPlacementMode = Config.InstantPlacementMode.DISABLED
                            config.lightEstimationMode = Config.LightEstimationMode.ENVIRONMENTAL_HDR
                        }

                        planeRenderer.isEnabled = true
                        planeRenderer.isVisible = true

                        Log.d(TAG, "Plane renderer enabled")

                        // Monitor AR frames for plane detection
                        onSessionUpdated = { session: Session, frame: Frame ->
                            currentSession = session
                            currentFrame = frame

                            // Check for detected planes
                            val allPlanes = session.getAllTrackables(Plane::class.java)
                            val trackingPlanes = allPlanes.filter { plane ->
                                plane.trackingState == TrackingState.TRACKING &&
                                        plane.type == Plane.Type.HORIZONTAL_UPWARD_FACING
                            }

                            planeCount = trackingPlanes.size
                            planeDetected = trackingPlanes.isNotEmpty()

                            if (planeCount > 0 && planeCount % 5 == 0) {
                                Log.d(TAG, "Detected $planeCount horizontal planes")
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Show instruction text
            if (!planeDetected) {
                Card(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                    )
                ) {
                    Text(
                        text = "Move your device slowly to detect flat surfaces",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

// Helper function to place model on a detected plane with rotation
private suspend fun placeModelOnPlane(
    sceneView: ARSceneView,
    session: Session,
    frame: Frame,
    rotationSpeed: Float
) {
    try {
        Log.d(TAG, "Attempting to place model with rotation speed: $rotationSpeed°/s")

        // Get the center of the screen
        val screenCenter = floatArrayOf(
            sceneView.width / 2f,
            sceneView.height / 2f
        )

        Log.d(TAG, "Screen center: ${screenCenter[0]}, ${screenCenter[1]}")

        // Perform hit test to find a plane
        val hits = frame.hitTest(screenCenter[0], screenCenter[1])
        Log.d(TAG, "Hit test results: ${hits.size} hits")

        val planeHit = hits.firstOrNull { hit ->
            val trackable = hit.trackable
            val isPlane = trackable is Plane
            val isPoseInPolygon = if (trackable is Plane) {
                trackable.isPoseInPolygon(hit.hitPose)
            } else false
            val isHorizontal = if (trackable is Plane) {
                trackable.type == Plane.Type.HORIZONTAL_UPWARD_FACING
            } else false

            Log.d(TAG, "Hit - isPlane: $isPlane, isPoseInPolygon: $isPoseInPolygon, isHorizontal: $isHorizontal")

            isPlane && isPoseInPolygon && isHorizontal
        }

        if (planeHit != null) {
            Log.d(TAG, "Valid plane hit found, creating anchor")

            // Create anchor at the hit location
            val anchor: Anchor = planeHit.createAnchor()
            Log.d(TAG, "Anchor created: ${anchor.trackingState}")

            // Load the book model
            val modelLoader = sceneView.modelLoader
            Log.d(TAG, "Loading model: book.glb")

            val modelInstance = modelLoader.loadModelInstance("book.glb")

            if (modelInstance != null) {
                Log.d(TAG, "Model loaded successfully")

                // Create an anchor node
                val anchorNode = AnchorNode(sceneView.engine, anchor)

                // Create model node with rotation
                val modelNode = ModelNode(
                    modelInstance = modelInstance,
                    scaleToUnits = 0.3f // Scale the book to 30cm
                ).apply {
                    isVisible = true
                    isShadowCaster = true
                    isShadowReceiver = true

                    // Add continuous rotation on frame update
                    var totalRotation = 0f
                    var lastFrameTime = 0L
                    onFrame = { frameTime ->
                        // Use System.nanoTime() for smooth rotation
                        val currentTime = System.nanoTime()
                        if (lastFrameTime != 0L) {
                            val deltaSeconds = (currentTime - lastFrameTime) / 1_000_000_000f
                            totalRotation += rotationSpeed * deltaSeconds
                            rotation = Rotation(0f, totalRotation, 0f)
                        }
                        lastFrameTime = currentTime
                    }
                }

                anchorNode.addChildNode(modelNode)
                sceneView.addChildNode(anchorNode)

                Log.d(TAG, "Model placed successfully with rotation")
            } else {
                Log.e(TAG, "Failed to load model - modelInstance is null")
            }
        } else {
            Log.w(TAG, "No valid plane hit found at screen center")

            // Try to get any plane and place it there
            val allPlanes = session.getAllTrackables(Plane::class.java)
            val trackingPlane = allPlanes.firstOrNull {
                it.trackingState == TrackingState.TRACKING &&
                        it.type == Plane.Type.HORIZONTAL_UPWARD_FACING
            }

            if (trackingPlane != null) {
                Log.d(TAG, "Using center of detected plane")
                val anchor = session.createAnchor(trackingPlane.centerPose)

                val modelLoader = sceneView.modelLoader
                val modelInstance = modelLoader.loadModelInstance("book.glb")

                if (modelInstance != null) {
                    val anchorNode = AnchorNode(sceneView.engine, anchor)
                    val modelNode = ModelNode(
                        modelInstance = modelInstance,
                        scaleToUnits = 0.3f
                    ).apply {
                        isVisible = true
                        isShadowCaster = true
                        isShadowReceiver = true

                        // Add continuous rotation
                        var totalRotation = 0f
                        var lastFrameTime = 0L
                        onFrame = { frameTime ->
                            val currentTime = System.nanoTime()
                            if (lastFrameTime != 0L) {
                                val deltaSeconds = (currentTime - lastFrameTime) / 1_000_000_000f
                                totalRotation += rotationSpeed * deltaSeconds
                                rotation = Rotation(0f, totalRotation, 0f)
                            }
                            lastFrameTime = currentTime
                        }
                    }
                    anchorNode.addChildNode(modelNode)
                    sceneView.addChildNode(anchorNode)
                    Log.d(TAG, "Model placed on plane center with rotation")
                } else {
                    Log.e(TAG, "Failed to load model")
                }
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Error placing model", e)
        e.printStackTrace()
    }
}