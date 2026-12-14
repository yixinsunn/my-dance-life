package com.yixinsunn.mydancelife

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.yixinsunn.mydancelife.ui.MyDanceLifeApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MyDanceLifeApp()
            }
        }
    }

    override fun onStop() {
        super.onStop()
        (application as App).requestMetadataExport()
    }
}
