package com.bucket.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.bucket.app.ui.navigation.BucketNavGraph
import com.bucket.app.ui.theme.BackgroundCanvas
import com.bucket.app.ui.theme.BucketTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BucketTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BackgroundCanvas
                ) {
                    val navController = rememberNavController()
                    BucketNavGraph(navController = navController)
                }
            }
        }
    }
}
