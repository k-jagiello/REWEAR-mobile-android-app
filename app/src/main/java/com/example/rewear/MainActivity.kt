
package com.example.rewear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import com.example.rewear.ui.screens.ClothingDetailsScreen
import com.example.rewear.ui.screens.EditClothingScreen
import com.example.rewear.ui.screens.ProfileScreen
import com.example.rewear.ui.screens.WardrobeScreen
import com.example.rewear.ui.screens.EditClothingScreen
import com.example.rewear.ui.screens.OutfitCreatorScreen
import com.example.rewear.ui.screens.AssistantScreen
import com.example.rewear.ui.screens.LocationDetailsScreen
import com.example.rewear.ui.screens.MapScreen
import com.example.rewear.ui.screens.LocationDetailsScreen
import com.example.rewear.ui.screens.LocationCreatorScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    //ProfileScreen()
                    //WardrobeScreen()
                    //ClothingDetailsScreen()
                    //EditClothingScreen()
                    //OutfitCreatorScreen()
                    //AssistantScreen()
                    //MapScreen()
                    //LocationDetailsScreen()
                    LocationCreatorScreen()
                }
            }
        }
    }
}
