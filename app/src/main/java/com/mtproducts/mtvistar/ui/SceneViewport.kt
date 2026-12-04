package com.mtproducts.mtvistar.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.sceneview.SceneView
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelInstance
import io.github.sceneview.rememberModelLoader

/**
 * Real Filament viewport. modelLocation is an app-private absolute path to a
 * validated, self-contained GLB file (not a decorative placeholder).
 */
@Composable
fun SceneViewport(
    modelLocation: String?,
    modifier: Modifier = Modifier
) {
    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)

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
                        isEditable = true
                    )
                }
            }
        }
    }
}
