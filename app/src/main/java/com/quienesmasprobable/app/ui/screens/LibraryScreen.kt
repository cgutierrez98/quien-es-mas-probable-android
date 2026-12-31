package com.quienesmasprobable.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quienesmasprobable.app.data.DeckId
import com.quienesmasprobable.app.data.LibraryState
import com.quienesmasprobable.app.data.PromptCard
import com.quienesmasprobable.app.ui.components.AddPromptDialog
import com.quienesmasprobable.app.ui.theme.BrandPink
import com.quienesmasprobable.app.ui.theme.BrandPrimary
import com.quienesmasprobable.app.ui.theme.MidnightBg
import com.quienesmasprobable.app.ui.theme.MidnightSurface
import com.quienesmasprobable.app.ui.theme.MidnightSurfaceHigh
import com.quienesmasprobable.app.ui.theme.MutedText

@Composable
fun LibraryScreen(
    library: LibraryState,
    adultEnabled: Boolean,
    onBack: () -> Unit,
    onPlayFavorites: () -> Unit,
    onPlayCustom: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddPrompt: (DeckId, String) -> Unit,
    onUpdatePrompt: (String, DeckId, String) -> Unit,
    onDeletePrompt: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingPrompt by remember { mutableStateOf<PromptCard?>(null) }

    val activeList = if (selectedTab == 0) library.favorites else library.customPrompts

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF171133), MidnightBg)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MidnightSurfaceHigh)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver",
                        tint = Color.White
                    )
                }
                Text(
                    text = "Tu colección",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = BrandPrimary,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Favoritas (${library.favorites.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Mis frases (${library.customPrompts.size})") }
                )
            }

            if (activeList.isNotEmpty()) {
                Button(
                    onClick = { if (selectedTab == 0) onPlayFavorites() else onPlayCustom() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedTab == 0) BrandPink else BrandPrimary,
                        contentColor = Color(0xFF180C38)
                    )
                ) {
                    Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (selectedTab == 0) "Jugar favoritas" else "Jugar mis frases",
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            if (activeList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (selectedTab == 0) "💖" else "✍️",
                            fontSize = 48.sp
                        )
                        Text(
                            text = if (selectedTab == 0) "Aún no tienes favoritas" else "Crea tus propias frases",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (selectedTab == 0) {
                                "Pulsa el corazón en cualquier tarjeta durante la partida para guardarla aquí."
                            } else {
                                "Añade bromas internas de tu grupo usando el botón +."
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MutedText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(activeList, key = { it.id }) { card ->
                        Surface(
                            color = MidnightSurface,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${card.deckId.emoji} ${card.deckId.title}",
                                        color = card.deckId.accent,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = card.text,
                                        color = Color.White,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                if (selectedTab == 0) {
                                    IconButton(onClick = { onToggleFavorite(card.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Favorite,
                                            contentDescription = "Quitar de favoritas",
                                            tint = BrandPink
                                        )
                                    }
                                } else {
                                    Row {
                                        IconButton(onClick = { editingPrompt = card }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = "Editar",
                                                tint = Color.White.copy(alpha = 0.8f)
                                            )
                                        }
                                        IconButton(onClick = { onDeletePrompt(card.id) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Delete,
                                                contentDescription = "Borrar",
                                                tint = Color(0xFFFB7185)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = BrandPrimary,
            contentColor = Color(0xFF180C38),
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(20.dp)
        ) {
            Icon(imageVector = Icons.Rounded.Add, contentDescription = "Añadir frase")
        }
    }

    if (showAddDialog) {
        AddPromptDialog(
            adultEnabled = adultEnabled,
            onDismiss = { showAddDialog = false },
            onSave = { deckId, text ->
                onAddPrompt(deckId, text)
                showAddDialog = false
                selectedTab = 1
            }
        )
    }

    editingPrompt?.let { prompt ->
        AddPromptDialog(
            existingPrompt = prompt,
            adultEnabled = adultEnabled,
            onDismiss = { editingPrompt = null },
            onSave = { deckId, text ->
                onUpdatePrompt(prompt.id, deckId, text)
                editingPrompt = null
            }
        )
    }
}
