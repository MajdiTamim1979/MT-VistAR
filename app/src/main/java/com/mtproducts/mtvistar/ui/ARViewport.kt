package com.mtproducts.mtvistar.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.ar.core.Anchor
import com.google.ar.core.Plane
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.ar.arcore.createAnchorOrNull
import io.github.sceneview.ar.arcore.getUpdatedPlanes
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.ar.rememberARCameraNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelInstance
import io.github.sceneview.rememberModelLoader
import com.mtproducts.mtvistar.physics.BodyState
import com.mtproducts.mtvistar.physics.Impulse
import com.mtproducts.mtvistar.physics.NewtonianInteractionEngine
import kotlin.math.abs

/** ARCore camera + detected-plane anchor + Newtonian model response. */
@Composable
fun ARViewport(
    modelLocation: String?,
    shakeToken: Int = 0,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var permissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { permissionGranted = it }
    LaunchedEffect(Unit) {
        if (!permissionGranted) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    if (!permissionGranted) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                Text("السماح بالكاميرا لتشغيل AR")
            }
        }
        return
    }

    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)
    val modelInstance = modelLocation?.let { rememberModelInstance(modelLoader, it) }
    var anchor by remember { mutableStateOf<Anchor?>(null) }
    val physics = remember { NewtonianInteractionEngine() }
    var body by remember { mutableStateOf(BodyState(massKg = 1.8f, inertia = 0.55f)) }

    LaunchedEffect(shakeToken) {
        if (shakeToken > 0) {
            body = physics.applyNewtonImpulse(body, Impulse(0.24f, 0.10f, 0.34f))
            var previous = withFrameNanos { it }
            repeat(120) {
                val now = withFrameNanos { it }
                val dt = ((now - previous) / 1_000_000_000.0).toFloat().coerceIn(0f, 0.05f)
                previous = now
                body = physics.step(body, dt)
                if (abs(body.vx) + abs(body.vy) + abs(body.angularVelocity) < 0.015f) {
                    return@LaunchedEffect
                }
            }
        }
    }

    Box(modifier = modifier) {
        ARSceneView(
            modifier = Modifier.fillMaxSize(),
            engine = engine,
            modelLoader = modelLoader,
            cameraNode = rememberARCameraNode(engine),
            planeRenderer = true,
            onSessionUpdated = { _, frame ->
                if (anchor == null) {
                    anchor = frame.getUpdatedPlanes()
                        .firstOrNull { it.type == Plane.Type.HORIZONTAL_UPWARD_FACING }
                        ?.let { it.createAnchorOrNull(it.centerPose) }
                }
            }
        ) {
            anchor?.let { placedAnchor ->
                AnchorNode(anchor = placedAnchor) {
                    modelInstance?.let { instance ->
                        ModelNode(
                            modelInstance = instance,
                            scaleToUnits = 0.5f,
                            autoAnimate = true,
                            isEditable = true,
                            position = Position(body.x, body.y, 0f),
                            rotation = Rotation(z = body.rotationRadians * 57.29578f)
                        )
                    }
                }
            }
        }
    }
}
