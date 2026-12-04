package com.mtproducts.mtvistar.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import io.github.sceneview.SceneView
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelInstance
import io.github.sceneview.rememberModelLoader
import com.mtproducts.mtvistar.physics.BodyState
import com.mtproducts.mtvistar.physics.Impulse
import com.mtproducts.mtvistar.physics.NewtonianInteractionEngine
import kotlin.math.abs

/** Filament viewport with a deterministic Newtonian response to shake input. */
@Composable
fun SceneViewport(
    modelLocation: String?,
    shakeToken: Int = 0,
    modifier: Modifier = Modifier
) {
    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)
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
        SceneView(
            modifier = Modifier.fillMaxSize(),
            engine = engine,
            modelLoader = modelLoader
        ) {
            modelLocation?.let { path ->
                rememberModelInstance(modelLoader, path)?.let { instance ->
                    ModelNode(
                        modelInstance = instance,
                        scaleToUnits = 1.0f,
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
