package com.example.mob_kv.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mob_kv.data.GameEntry
import com.example.mob_kv.ui.components.HudText
import com.example.mob_kv.ui.components.RetroAdminTextField
import com.example.mob_kv.ui.components.RetroButton
import com.example.mob_kv.ui.components.RetroToastBanner
import com.example.mob_kv.ui.components.StarfieldBackground
import com.example.mob_kv.ui.theme.CRTGreen
import com.example.mob_kv.ui.theme.DimStar
import com.example.mob_kv.ui.theme.GridLine
import com.example.mob_kv.ui.theme.LaserRed
import com.example.mob_kv.ui.theme.StarWhite
import com.example.mob_kv.ui.theme.WarnAmber
import com.example.mob_kv.viewmodel.AdminDashboardViewModel
import com.example.mob_kv.viewmodel.AdminUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminDashboardScreen(navController: NavController) {
    val viewModel: AdminDashboardViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    StarfieldBackground {
        Column(modifier = Modifier.fillMaxSize()) {

            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.navigate("main_menu_screen") }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = CRTGreen
                    )
                }
                HudText(
                    text = "ADMIN DASHBOARD",
                    size = 20,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            HorizontalDivider(color = GridLine, thickness = 1.dp)

            //  Content 
            when (val state = uiState) {
                is AdminUiState.LOADING -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = CRTGreen)
                    }
                }

                is AdminUiState.FORBIDDEN -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            HudText(text = "ACCESS DENIED", color = LaserRed, size = 22)
                            Spacer(Modifier.height(8.dp))
                            HudText(text = "ADMIN CLEARANCE REQUIRED", color = DimStar, size = 12)
                        }
                    }
                }

                is AdminUiState.ERROR -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            HudText(text = "ERROR LOADING DATA", color = LaserRed)
                            Spacer(Modifier.height(16.dp))
                            RetroButton(
                                text = "RETRY",
                                onClick = viewModel::checkAdminAndLoad
                            )
                        }
                    }
                }

                is AdminUiState.SUCCESS -> {
                    state.toast?.let { msg ->
                        RetroToastBanner(message = msg, onDismiss = viewModel::clearToast)
                    }

                    if (state.editingEntry != null) {
                        EntryEditorPanel(
                            entry = state.editingEntry,
                            isSubmitting = state.isSubmitting,
                            onSave = viewModel::saveEntry,
                            onCancel = viewModel::closeEditor
                        )
                    } else {
                        AdminContent(
                            entries = state.entries,
                            onAdd = { viewModel.openEditor(null) },
                            onEdit = { viewModel.openEditor(it) },
                            onDelete = { viewModel.deleteEntry(it) }
                        )
                    }
                }
            }
        }
    }
}

// Entry list
@Composable
private fun AdminContent(
    entries : List<GameEntry>,
    onAdd : () -> Unit,
    onEdit : (GameEntry) -> Unit,
    onDelete : (GameEntry) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {

        // ADD button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.End
        ) {
            RetroButton(
                text = "+ ADD ENTRY",
                onClick = onAdd,
                modifier = Modifier.fillMaxWidth(),
                glowColor = CRTGreen
            )
        }

        // Column headers
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            HudText(text = "#", size = 12, color = DimStar, modifier = Modifier.weight(0.5f))
            HudText(text = "NICKNAME", size = 12, color = DimStar, modifier = Modifier.weight(2f))
            HudText(text = "SCORE", size = 12, color = DimStar, modifier = Modifier.weight(1f))
            HudText(text = "DATE", size = 12, color = DimStar, modifier = Modifier.weight(1.8f))
            Spacer(modifier = Modifier.weight(1f))
        }

        HorizontalDivider(
            color = CRTGreen.copy(alpha = 0.3f),
            thickness = 1.dp,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )

        if (entries.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                HudText(text = "NO RECORDS YET", color = DimStar)
            }
        } else {
            val dateFormat = SimpleDateFormat("dd.MM.yy - HH:mm", Locale.getDefault())
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                itemsIndexed(entries, key = { _, e -> e.id }) { index, entry ->
                    AdminEntryRow(
                        rank = index + 1,
                        entry = entry,
                        dateFormat = dateFormat,
                        onEdit = { onEdit(entry) },
                        onDelete = { onDelete(entry) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminEntryRow(
    rank : Int,
    entry : GameEntry,
    dateFormat : SimpleDateFormat,
    onEdit : () -> Unit,
    onDelete : () -> Unit
) {
    var confirmDelete by remember { mutableStateOf(false) }

    val rankColor = DimStar

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$rank",
                modifier = Modifier.weight(0.5f),
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    color = rankColor,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = entry.nickname.uppercase(),
                modifier = Modifier.weight(2f),
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    color = StarWhite
                )
            )
            Text(
                text = "${entry.score}",
                modifier = Modifier.weight(1f),
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    color = CRTGreen,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = dateFormat.format(entry.playedAt),
                modifier = Modifier.weight(1.8f),
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = DimStar
                )
            )

            //  Action icons 
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = WarnAmber,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(4.dp))
                IconButton(
                    onClick = { confirmDelete = true },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = LaserRed,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        //  Inline delete confirmation 
        if (confirmDelete) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
                    .border(BorderStroke(1.dp, LaserRed))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                HudText(text = "DELETE THIS ENTRY?", color = LaserRed, size = 11)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "YES",
                        modifier = Modifier.clickable {
                            confirmDelete = false
                            onDelete()
                        },
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = LaserRed,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "NO",
                        modifier = Modifier.clickable { confirmDelete = false },
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = CRTGreen,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        HorizontalDivider(color = GridLine.copy(alpha = 0.4f), thickness = 1.dp)
    }
}

//  Editor panel
@Composable
private fun EntryEditorPanel(
    entry : GameEntry,
    isSubmitting : Boolean,
    onSave : (GameEntry) -> Unit,
    onCancel : () -> Unit
) {
    var nickname by remember(entry.id) { mutableStateOf(entry.nickname) }
    var score by remember(entry.id) { mutableIntStateOf(entry.score) }
    var dateText by remember(entry.id) {
        val fmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        mutableStateOf(fmt.format(entry.playedAt))
    }

    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    val isNew = entry.id.isBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        HudText(
            text = if (isNew) "NEW ENTRY" else "EDIT ENTRY",
            size = 18,
            color = if (isNew) CRTGreen else WarnAmber
        )

        if (!isNew) {
            HudText(text = "ID: ${entry.id}", size = 10, color = DimStar)
        }

        HorizontalDivider(color = GridLine, thickness = 1.dp)

        RetroAdminTextField(
            label = "NICKNAME",
            value = nickname,
            onValueChange = { nickname = it },
            keyboardType  = KeyboardType.Text
        )
        
        RetroAdminTextField(
            label = "SCORE",
            value = if (score == 0 && nickname.isEmpty()) "" else score.toString(),
            onValueChange = { score = it.filter(Char::isDigit).toIntOrNull() ?: 0 },
            keyboardType  = KeyboardType.Number
        )

        RetroAdminTextField(
            label = "DATE  (dd/MM/yyyy HH:mm)",
            value = dateText,
            onValueChange = { dateText = it },
            keyboardType = KeyboardType.Text
        )
        HudText(text = "FORMAT: 24/06/2025 13:45", size = 10, color = DimStar)

        Spacer(Modifier.weight(1f))

        //  Action buttons 
        if (isSubmitting) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = CRTGreen)
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RetroButton(
                    text = "✕  CANCEL",
                    onClick = onCancel,
                    glowColor = LaserRed,
                    modifier = Modifier.weight(1f).height(52.dp)
                )
                RetroButton(
                    text = "✔  SAVE",
                    onClick = {
                        val parsedDate = runCatching {
                            dateFormat.parse(dateText) ?: Date()
                        }.getOrElse { Date() }

                        onSave(
                            entry.copy(
                                nickname = nickname.trim(),
                                score = score,
                                playedAt = parsedDate
                            )
                        )
                    },
                    modifier = Modifier.weight(1f).height(52.dp)
                )
            }
        }
    }
}