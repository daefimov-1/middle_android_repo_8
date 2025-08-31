package ru.yandexpraktikum.blechat.utils

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.core.app.ActivityCompat

val ALL_BLE_PERMISSIONS = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    arrayOf(
        Manifest.permission.BLUETOOTH_CONNECT,
        Manifest.permission.BLUETOOTH_SCAN,
    )
} else
    arrayOf(
        Manifest.permission.BLUETOOTH_ADMIN,
        Manifest.permission.BLUETOOTH,
        Manifest.permission.ACCESS_FINE_LOCATION
    )

fun Context.checkForConnectPermission(action: () -> Unit) {
    val isBlePermissionsGranted = ALL_BLE_PERMISSIONS.all {
        ActivityCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
    }
    if (isBlePermissionsGranted) {
        action.invoke()
    }
}

@Composable
fun Context.bluetoothLauncher(
    updateBluetoothEnabled: () -> Unit
): ManagedActivityResultLauncher<Intent, ActivityResult> {
    val enableBluetoothLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            updateBluetoothEnabled()
            Log.i("scanner", "Bluetooth enabled")
        } else {
            Toast.makeText(this, "Failed to enable Bluetooth", Toast.LENGTH_SHORT).show()
        }
    }
    return enableBluetoothLauncher
}


@Composable
fun advertiseLauncher(
    onAdvertisingEnabled: () -> Unit,
): ManagedActivityResultLauncher<String, Boolean> {
    val advertiseLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onAdvertisingEnabled()
        } else {
            Log.i("Server", "Failed to enable advertising")
        }
    }
    return advertiseLauncher
}

@Composable
fun Context.connectLauncher(
    bluetoothLauncher: ManagedActivityResultLauncher<Intent, ActivityResult>,
): ManagedActivityResultLauncher<String, Boolean> {
    val connectLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        if (it) {
            bluetoothLauncher.launch(
                Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            )
        } else {
            Toast.makeText(this, "Failed to connect", Toast.LENGTH_SHORT).show()
        }
    }
    return connectLauncher
}



