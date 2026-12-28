package dev.tade.gtvloader

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import dev.tade.gtvloader.ui.theme.GoogleTvLoaderTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GoogleTvLoaderTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    LoaderDemoScreen()
                }
            }
        }
    }
}
