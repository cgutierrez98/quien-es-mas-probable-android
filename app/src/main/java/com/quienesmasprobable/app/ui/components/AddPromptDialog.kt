package com.quienesmasprobable.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.quienesmasprobable.app.data.DeckId
import com.quienesmasprobable.app.data.PromptCard
import com.quienesmasprobable.app.ui.theme.BrandPrimary
import com.quienesmasprobable.app.ui.theme.MidnightSurface
import com.quienesmasprobable.app.ui.theme.MutedText

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddPromptDialog(
    existingPrompt: PromptCard? = null,
    adultEnabled: Boolean,
    onDismiss: () -> Unit,
    onSave: (DeckId, String) -> Unit
) {
    val availableDecks = remember(adultEnabled) {
        DeckId.entries.filter { adultEnabled || !it.isAdult }
    }
    var selectedDeck by remember(existingPrompt) {
        mutableStateOf(existingPrompt?.deckId ?: DeckId.CLASICO)
    }
    var text by remember(existingPrompt) {
        mutableStateOf(existingPrompt?.text ?: "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightSurface,
        titleContentColor = Color.White,
        textContentColor = Color.White,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = if (existingPrompt == null) "Nueva frase" else "Editar frase",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Completa la frase: «¿Quién es más probable que…»",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedText
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { if (it.length <= 160) text = it },
                    placeholder = { Text("Ej. se duerma en plena fiesta") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
                Text(
                    text = "Mazo:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MutedText
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    availableDecks.forEach { deck ->
                        FilterChip(
                            selected = selectedDeck == deck,
                            onClick = { selectedDeck = deck },
                            label = { Text("${deck.emoji} ${deck.title}", maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = deck.gradientStart,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedDeck, text) },
                enabled = text.trim().length >= 4,
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary, contentColor = Color(0xFF180C38))
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = MutedText)
            }
        }
    )
}
