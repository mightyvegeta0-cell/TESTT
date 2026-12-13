package com.routeprobe

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private fun line(text: String, size: Float = 15f): TextView =
        TextView(this).apply {
            this.text = text
            textSize = size
            setPadding(0, 8, 0, 8)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
        }
        content.addView(line("ROUTE PROBE", 24f))
        content.addView(line("Motorola / Android audio-routing diagnostic", 14f))
        content.addView(line("Android version: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"))
        content.addView(line("Device: ${Build.MANUFACTURER} ${Build.MODEL}"))

        val permission = checkSelfPermission("android.permission.MODIFY_AUDIO_ROUTING")
        content.addView(line(
            "MODIFY_AUDIO_ROUTING: " +
                if (permission == PackageManager.PERMISSION_GRANTED) "GRANTED" else "NOT GRANTED"
        ))

        content.addView(line("AVAILABLE OUTPUT DEVICES", 19f))
        val audio = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val outputs = audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        if (outputs.isEmpty()) content.addView(line("No output devices reported."))
        outputs.forEach { device ->
            content.addView(line("• ${deviceName(device.type)} — ${device.productName}"))
        }

        content.addView(line("INSTALLED LAUNCHABLE APPS (${launcherApps().size})", 19f))
        launcherApps().forEach { (label, packageName) ->
            content.addView(line("$label\n$packageName", 13f))
        }

        content.addView(line(
            "IMPORTANT: This diagnostic does not route other apps. " +
                "A normal sideloaded app cannot grant itself the privileged audio-routing permission."
        ))
        val scroll = ScrollView(this).apply { addView(content) }
        setContentView(scroll)
    }

    private fun launcherApps(): List<Pair<String, String>> {
        val intent = android.content.Intent(android.content.Intent.ACTION_MAIN).addCategory(
            android.content.Intent.CATEGORY_LAUNCHER
        )
        return packageManager.queryIntentActivities(intent, 0)
            .map { it.loadLabel(packageManager).toString() to it.activityInfo.packageName }
            .distinctBy { it.second }
            .sortedBy { it.first.lowercase() }
    }

    private fun deviceName(type: Int): String = when (type) {
        AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> "Phone speaker"
        AudioDeviceInfo.TYPE_BUILTIN_EARPIECE -> "Earpiece"
        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP -> "Bluetooth A2DP"
        AudioDeviceInfo.TYPE_BLUETOOTH_SCO -> "Bluetooth SCO"
        AudioDeviceInfo.TYPE_USB_DEVICE, AudioDeviceInfo.TYPE_USB_HEADSET -> "USB audio"
        AudioDeviceInfo.TYPE_WIRED_HEADPHONES -> "Wired headphones"
        AudioDeviceInfo.TYPE_WIRED_HEADSET -> "Wired headset"
        else -> "Audio device type $type"
    }
}
