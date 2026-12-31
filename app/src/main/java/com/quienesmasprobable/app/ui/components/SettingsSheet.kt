package com.quienesmasprobable.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.quienesmasprobable.app.data.UserSettings
import com.quienesmasprobable.app.ui.theme.BrandPrimary
import com.quienesmasprobable.app.ui.theme.DividerSubtle
import com.quienesmasprobable.app.ui.theme.MidnightSurface
import com.quienesmasprobable.app.ui.theme.MutedText
import com.quienesmasprobable.app.update.UpdateStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    settings: UserSettings,
    appVersionName: String,
    updateStatus: UpdateStatus,
    onUpdateSettings: ((UserSettings) -> UserSettings) -> Unit,
    onCheckForUpdates: () -> Unit,
    onResetProgress: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var confirmReset by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightSurface,
        contentColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Ajustes",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
            Text(
                text = "Personaliza el ritmo de la partida",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedText
            )

            Spacer(modifier = Modifier.height(8.dp))

            SettingsToggleRow(
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                title = "Sonidos sutiles",
                subtitle = "Efectos cortos al pasar tarjeta y en la cuenta atrás",
                checked = settings.soundEnabled,
                onCheckedChange = { checked -> onUpdateSettings { it.copy(soundEnabled = checked) } }
            )
            SettingsToggleRow(
                icon = Icons.Rounded.Vibration,
                title = "Vibración háptica",
                subtitle = "Pulso táctil al deslizar, guardar y señalar",
                checked = settings.hapticsEnabled,
                onCheckedChange = { checked -> onUpdateSettings { it.copy(hapticsEnabled = checked) } }
            )
            SettingsToggleRow(
                icon = Icons.Rounded.Timer,
                title = "Cuenta atrás automática",
                subtitle = "Lanza 3-2-1 al mostrar cada nueva tarjeta",
                checked = settings.autoCountdown,
                onCheckedChange = { checked -> onUpdateSettings { it.copy(autoCountdown = checked) } }
            )
            SettingsToggleRow(
                icon = Icons.Rounded.LocalFireDepartment,
                title = "Mostrar mazo Picante +18",
                subtitle = "Incluye o esconde la categoría para adultos",
                checked = settings.adultEnabled,
                onCheckedChange = { checked -> onUpdateSettings { it.copy(adultEnabled = checked) } }
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = DividerSubtle
            )

            OutlinedButton(
                onClick = onCheckForUpdates,
                enabled = updateStatus !is UpdateStatus.Checking && updateStatus !is UpdateStatus.Downloading,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
            ) {
                if (updateStatus is UpdateStatus.Checking) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .size(16.dp),
                        strokeWidth = 2.dp,
                        color = BrandPrimary
                    )
                    Text("Comprobando actualizaciones…")
                } else {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = BrandPrimary,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = when (updateStatus) {
                            UpdateStatus.UpToDate -> "Ya tienes la última versión (v$appVersionName)"
                            is UpdateStatus.Available -> "Actualizar a ${updateStatus.release.tagName}"
                            is UpdateStatus.ReadyToInstall -> "Instalar ${updateStatus.release.tagName}"
                            is UpdateStatus.Error -> "Reintentar búsqueda (v$appVersionName)"
                            else -> "Buscar actualizaciones (v$appVersionName)"
                        }
                    )
                }
            }

            if (updateStatus is UpdateStatus.Error) {
                Text(
                    text = updateStatus.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFFB7185),
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            OutlinedButton(
                onClick = {
                    if (confirmReset) {
                        onResetProgress()
                        confirmReset = false
                    } else {
                        confirmReset = true
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (confirmReset) Color(0xFFFB7185) else Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = if (confirmReset) "Pulsa otra vez para reiniciar todo" else "Reiniciar progreso de mazos"
                )
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) BrandPrimary else MutedText
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = Color.White)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MutedText)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = BrandPrimary
            )
        )
    }
}
