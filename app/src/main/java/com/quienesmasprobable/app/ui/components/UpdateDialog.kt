package com.quienesmasprobable.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.quienesmasprobable.app.ui.theme.BrandPrimary
import com.quienesmasprobable.app.ui.theme.MidnightSurface
import com.quienesmasprobable.app.ui.theme.MutedText
import com.quienesmasprobable.app.update.UpdateStatus
import kotlin.math.roundToInt

@Composable
fun UpdateDialog(
    status: UpdateStatus,
    currentVersion: String,
    canInstallPackages: Boolean,
    onStartDownload: () -> Unit,
    onInstallNow: () -> Unit,
    onOpenInstallPermission: () -> Unit,
    onDismiss: () -> Unit
) {
    val release = when (status) {
        is UpdateStatus.Available -> status.release
        is UpdateStatus.Downloading -> status.release
        is UpdateStatus.ReadyToInstall -> status.release
        else -> return
    }

    AlertDialog(
        onDismissRequest = {
            if (status !is UpdateStatus.Downloading) onDismiss()
        },
        containerColor = MidnightSurface,
        titleContentColor = Color.White,
        textContentColor = Color.White,
        shape = RoundedCornerShape(24.dp),
        icon = {
            Icon(
                imageVector = Icons.Rounded.SystemUpdate,
                contentDescription = null,
                tint = BrandPrimary,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "Nueva versión ${release.tagName}",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Tienes instalada la v$currentVersion. Hay una actualización disponible desde GitHub Releases.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedText
                )

                if (release.releaseNotes.isNotBlank()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = release.releaseNotes
                                .replace("## ", "")
                                .take(500),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }

                when (status) {
                    is UpdateStatus.Downloading -> {
                        val pct = (status.progress * 100).roundToInt()
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            LinearProgressIndicator(
                                progress = { status.progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = BrandPrimary,
                                trackColor = Color.White.copy(alpha = 0.14f)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Descargando APK…", color = MutedText, style = MaterialTheme.typography.bodyMedium)
                                Text("$pct%", color = BrandPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    is UpdateStatus.ReadyToInstall -> {
                        Text(
                            text = if (canInstallPackages) {
                                "Descarga completada. Pulsa Instalar para actualizar."
                            } else {
                                "Descarga completada. Permite instalar apps desde esta fuente para continuar."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = BrandPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    else -> {
                        if (release.apkSizeBytes > 0) {
                            val mb = release.apkSizeBytes / (1024.0 * 1024.0)
                            Text(
                                text = "Tamaño: %.1f MB".format(mb),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedText
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            when (status) {
                is UpdateStatus.Available -> {
                    Button(
                        onClick = onStartDownload,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandPrimary,
                            contentColor = Color(0xFF180C38)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Actualizar ahora", fontWeight = FontWeight.Bold)
                    }
                }

                is UpdateStatus.Downloading -> {
                    Button(
                        onClick = {},
                        enabled = false
                    ) {
                        Text("Descargando…")
                    }
                }

                is UpdateStatus.ReadyToInstall -> {
                    Button(
                        onClick = {
                            if (canInstallPackages) onInstallNow() else onOpenInstallPermission()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandPrimary,
                            contentColor = Color(0xFF180C38)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.InstallMobile,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = if (canInstallPackages) "Instalar" else "Permitir e instalar",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                else -> Unit
            }
        },
        dismissButton = {
            if (status !is UpdateStatus.Downloading) {
                TextButton(onClick = onDismiss) {
                    Text("Más tarde", color = MutedText)
                }
            }
        }
    )
}
