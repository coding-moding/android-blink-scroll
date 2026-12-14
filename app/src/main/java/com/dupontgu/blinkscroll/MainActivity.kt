package com.dupontgu.blinkscroll

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.Button
import androidx.compose.material.Slider
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat

private const val REQUEST_CODE_PERMISSIONS = 10
private const val PREFS_NAME = "blink_scroll_prefs"
private const val KEY_THRESHOLD = "eye_open_threshold"
private const val KEY_FRAMES = "required_closed_frames"
private const val KEY_SCROLL_PERCENT = "scroll_percent"

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MainScreen(this::navigateToAccessibilitySettings) }
        if (!allPermissionsGranted()) {
            ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS)
        }
    }

    private fun navigateToAccessibilitySettings() {
        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>, grantResults:
        IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            if (!allPermissionsGranted()) {
                Toast.makeText(
                    this,
                    "Permissions not granted by the user.",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            }
        }
    }
}

@Preview
@Composable
fun MainScreen(
    navToAccessibilitySettings: () -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var threshold by remember { mutableStateOf(prefs.getFloat(KEY_THRESHOLD, 0.2f)) }
    var frames by remember { mutableStateOf(prefs.getInt(KEY_FRAMES, 5)) }
    var scrollPercent by remember { mutableStateOf(prefs.getInt(KEY_SCROLL_PERCENT, 33)) }

    Column(
        Modifier
            .background(Color.White)
            .fillMaxSize()
            .padding(32.dp)
    ) {
        Text("Instructions", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text("1. Allow Camera permissions for this app.")
        Text("2. Go to 'Accessibility' settings, find the switch for 'BlinkScroll'")
        Text("3. Turn 'BlinkScroll' on, accept screen control permissions.")
        Text("4. Blink to scroll!! (Works everywhere until turned off)")
        Spacer(modifier = Modifier.height(24.dp))

        Text("Settings", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        // Eye Open Threshold Slider
        SettingSliderRow(
            label = "Eye Open Threshold",
            valueLabel = "%.2f".format(threshold),
            value = threshold,
            onValueChange = { newVal ->
                threshold = newVal
                prefs.edit().putFloat(KEY_THRESHOLD, newVal).apply()
            },
            range = 0.05f..0.5f,
            steps = 45
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Required Closed Frames Slider
        SettingSliderRow(
            label = "Required Closed Frames",
            valueLabel = frames.toString(),
            value = frames.toFloat(),
            onValueChange = { newVal ->
                frames = newVal.toInt()
                prefs.edit().putInt(KEY_FRAMES, frames).apply()
            },
            range = 1f..10f,
            steps = 9
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Scroll Percent Slider
        SettingSliderRow(
            label = "Scroll Distance (% of page)",
            valueLabel = "$scrollPercent%",
            value = scrollPercent.toFloat(),
            onValueChange = { newVal ->
                scrollPercent = newVal.toInt()
                prefs.edit().putInt(KEY_SCROLL_PERCENT, scrollPercent).apply()
            },
            range = 10f..100f,
            steps = 90
        )

        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = navToAccessibilitySettings, modifier = Modifier.fillMaxWidth()) {
            Text("Open Accessibility Settings", fontSize = 16.sp)
        }
    }
}

@Composable
fun SettingSliderRow(
    label: String,
    valueLabel: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    range: ClosedFloatingPointRange<Float>,
    steps: Int
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontSize = 16.sp)
            Text(valueLabel, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Slider(
            modifier = Modifier.fillMaxWidth(),
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            steps = steps
        )
    }
}