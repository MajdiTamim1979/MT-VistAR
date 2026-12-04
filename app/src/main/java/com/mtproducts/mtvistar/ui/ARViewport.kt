package com.mtproducts.mtvistar.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.google.ar.core.Anchor
import com.google.ar.core.Plane
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.ar.arcore.createAnchorOrNull
import io.github.sceneview.ar.arcore.getUpdatedPlanes
import io.github.sceneview.rememberModelInstance

/**
 * ARCore + Filament scene. It anchors only after ARCore reports a real
 * upward-facing horizontal plane; it never fabricates a floating marker.
 */
@Composable
fun ARViewport(
    modelLocation: String?,
    modifier: Modifier = Modifier
) {
    val anchorState = remember { mutableStateOf<Anchor?>(null) }

    ARSceneView(
        modifier = modifier,
        planeRenderer = true,
        onSessionUpdated = { _, frame ->
            if (anchorState.value == null) {
                anchorState.value = frame.getUpdatedPlanes()
                    .firstOrNull { it.type == Plane.Type.HORIZONTAL_UPWARD_FACING }
                    ?.let { plane -> plane.createAnchorOrNull(plane.centerPose) }
            }
        }
    ) {
        if (modelLocation != null) {
            val model = rememberModelInstance(modelLoader, modelLocation)
            val anchor = anchorState.value
            if (model != null && anchor != null) {
                AnchorNode(anchor = anchor) {
                    ModelNode(
                        modelInstance = model,
                        scaleToUnits = 0.5f,
                        autoAnimate = true
                    )
                }
            }
        }
    }
}
