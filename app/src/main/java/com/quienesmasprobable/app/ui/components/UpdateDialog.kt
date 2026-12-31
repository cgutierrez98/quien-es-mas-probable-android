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
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Refresh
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
    onRetry: () -> Unit,
    onInstallNow: () -> Unit,
    onOpenInstallPermission: () -> Unit,
    onDismiss: () -> Unit
) {
    val release = when (status) {
        is UpdateStatus.Available -> status.release
        is UpdateStatus.Downloading -> status.release
        is UpdateStatus.ReadyToInstall -> status.release
        is UpdateStatus.Error -> status.release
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
                imageVector = if (status is UpdateStatus.Error) Icons.Rounded.ErrorOutline else Icons.Rounded.SystemUpdate,
                contentDescription = null,
                tint = if (status is UpdateStatus.Error) Color(0xFFFB7185) else BrandPrimary,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = when {
                    status is UpdateStatus.Error -> "Error al actualizar"
                    release != null -> "Nueva versión ${release.tagName}"
                    else -> "Actualización"
                },
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (status is UpdateStatus.Error) {
                    Text(
                        text = status.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFFDA4AF)
                    )
                    if (release != null) {
                        Text(
                            text = "Versión disponible: ${release.tagName} (tienes v$currentVersion).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedText
                        )
                    }
                } else if (release != null) {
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
                                    "Descarga completada. Permite instalar apps desde esta fuente y vuelve aquí para terminar."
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

                is UpdateStatus.Error -> {
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandPrimary,
                            contentColor = Color(0xFF180C38)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Reintentar", fontWeight = FontWeight.Bold)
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
