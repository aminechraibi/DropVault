package com.example.ui.screens

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.server.ServerService
import com.example.ui.InboxViewModel
import com.example.ui.components.ServerStatusCard
import com.example.ui.components.StorageCard
import kotlinx.coroutines.delay

@Composable
fun WebAccessScreen(
    viewModel: InboxViewModel
) {
    val context = LocalContext.current
    val totalInboxSize by viewModel.totalInboxSize.collectAsStateWithLifecycle()
    val storageUsage by viewModel.storageUsage.collectAsStateWithLifecycle()
    val persistedPort by viewModel.settingsRepository.serverPort.collectAsStateWithLifecycle(initialValue = 8080)
    val persistedPin by viewModel.settingsRepository.serverPin.collectAsStateWithLifecycle(initialValue = "")

    var isServerRunning by remember { mutableStateOf(false) }
    var serverPort by remember { mutableStateOf(8080) }
    var serverPin by remember { mutableStateOf("") }
    var boundService by remember { mutableStateOf<ServerService?>(null) }
    var deviceInfo by remember { mutableStateOf(viewModel.deviceInfoProvider.getDeviceDetails()) }

    fun syncFromService(srv: ServerService?) {
        deviceInfo = viewModel.deviceInfoProvider.getDeviceDetails()
        if (srv != null) {
            isServerRunning = srv.isRunning
            serverPort = if (srv.currentPort > 0) srv.currentPort else persistedPort
            serverPin = srv.currentPin.ifBlank { persistedPin }
        } else {
            serverPort = persistedPort
            serverPin = persistedPin
        }
    }

    LaunchedEffect(persistedPort, persistedPin, boundService) {
        syncFromService(boundService)
    }

    LaunchedEffect(isServerRunning, boundService) {
        val srv = boundService
        if (srv != null && isServerRunning && srv.currentPin.isBlank()) {
            repeat(6) {
                delay(250)
                syncFromService(srv)
                if (srv.isRunning && srv.currentPin.isNotBlank()) return@LaunchedEffect
            }
        }
    }

    val connection = remember {
        object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                val binder = service as ServerService.LocalBinder
                val srv = binder.getService()
                boundService = srv
                syncFromService(srv)
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                boundService = null
                isServerRunning = false
            }
        }
    }

    DisposableEffect(Unit) {
        val intent = Intent(context, ServerService::class.java)
        context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
        onDispose {
            try {
                context.unbindService(connection)
            } catch (_: Exception) { }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Local Network Sharing",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = { syncFromService(boundService) },
                    modifier = Modifier.testTag("refresh_web_access_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh server status and IP address",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            ServerStatusCard(
                isRunning = isServerRunning,
                ipAddress = deviceInfo.ipAddress,
                port = serverPort,
                pin = serverPin.ifBlank { "------" },
                onToggleServer = { enabled ->
                    val intent = Intent(context, ServerService::class.java)
                    if (enabled) {
                        context.startService(intent)
                        isServerRunning = true
                        serverPort = persistedPort
                        serverPin = persistedPin
                    } else {
                        intent.action = ServerService.ACTION_STOP
                        context.startService(intent)
                        isServerRunning = false
                    }
                },
                onRegeneratePin = {
                    boundService?.regeneratePin { newPin ->
                        serverPin = newPin
                    }
                }
            )

            StorageCard(
                inboxSizeBytes = totalInboxSize,
                totalCount = storageUsage.sumOf { it.count },
                storageUsage = storageUsage,
                onClearCache = {
                    viewModel.clearCache()
                }
            )
        }
    }
}
