package com.mtproducts.mtvistar

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.lifecycleScope
import com.mtproducts.mtvistar.ui.MTVistApp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var orientationStore: OrientationStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        orientationStore = OrientationStore(applicationContext)
        setContent {
            val orientation by orientationStore.mode.collectAsState(initial = OrientationMode.AUTO)
            LaunchedEffect(orientation) {
                requestedOrientation = when (orientation) {
                    OrientationMode.AUTO -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    OrientationMode.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                    OrientationMode.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                }
            }
            MTVistApp(
                orientation = orientation,
                onOrientationSelected = { mode ->
                    lifecycleScope.launch { orientationStore.save(mode) }
                }
            )
        }
    }
}
