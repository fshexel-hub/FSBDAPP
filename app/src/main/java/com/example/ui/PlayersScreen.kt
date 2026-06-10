package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Player
import com.example.ui.theme.*

enum class PlayerFilter {
    ALL, A_M, N_Z
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayersScreen(
    viewModel: BadmintonViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToTournament: (Int) -> Unit
) {
    val draftPlayers by viewModel.draftPlayers.collectAsStateWithLifecycle()
    var inputName by remember { mutableStateOf("") }
    var editingPlayer by remember { mutableStateOf<Player?>(null) }
    var editInputName by remember { mutableStateOf("") }
    
    // Generator dialog state
    var showGenDialog by remember { mutableStateOf(false) }
    var tournamentNameInput by remember { mutableStateOf("") }
    var matchesPerPlayerSelection by remember { mutableIntStateOf(4) }

    val focusManager = LocalFocusManager.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Player Setup", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BadmintonDarkGreen)
            )
        },
        containerColor = CourtBackgroundDark
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Player counts header
            Text(
                text = "Total Players: ${draftPlayers.size}  (Required: 4 - 15)",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = if (draftPlayers.size in 4..15) BadmintonSoftGreen else Color(0xFFFF8A80)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Inline Input Group to Add Player
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputName,
                    onValueChange = { inputName = it },
                    placeholder = { Text("Enter player name") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = BadmintonYellow,
                        unfocusedBorderColor = BadmintonAppleGreen,
                        focusedContainerColor = CourtSurfaceDark,
                        unfocusedContainerColor = CourtSurfaceDark
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_player_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = {
                        val trimmed = inputName.trim()
                        if (trimmed.isNotEmpty() && draftPlayers.size < 15) {
                            viewModel.addDraftPlayer(trimmed)
                            inputName = ""
                            focusManager.clearFocus()
                        }
                    },
                    enabled = inputName.isNotBlank() && draftPlayers.size < 15,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BadmintonYellow,
                        disabledContainerColor = Color.Gray
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("add_player_button")
                ) {
                    Text("+ Add", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Search and filtering controls
            var searchQuery by remember { mutableStateOf("") }
            var playerFilter by remember { mutableStateOf(PlayerFilter.ALL) }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search players...", color = Color.White.copy(alpha = 0.5f)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = BadmintonYellow) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search", tint = Color.LightGray)
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = BadmintonYellow,
                    unfocusedBorderColor = BadmintonAppleGreen.copy(alpha = 0.5f),
                    focusedContainerColor = CourtSurfaceDark,
                    unfocusedContainerColor = CourtSurfaceDark
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("player_search_bar"),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlayerFilter.values().forEach { filter ->
                    val selected = playerFilter == filter
                    val label = when (filter) {
                        PlayerFilter.ALL -> "All"
                        PlayerFilter.A_M -> "A – M"
                        PlayerFilter.N_Z -> "N – Z"
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { playerFilter = filter },
                        label = { Text(label, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = CourtSurfaceDark,
                            labelColor = Color.LightGray,
                            selectedContainerColor = BadmintonBrightGreen,
                            selectedLabelColor = Color.White
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = BadmintonAppleGreen.copy(alpha = 0.3f),
                            selectedBorderColor = BadmintonBrightGreen
                        ),
                        modifier = Modifier.testTag("player_filter_chip_${filter.name}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val filteredPlayersBySearch = remember(draftPlayers, searchQuery, playerFilter) {
                draftPlayers.filter { player ->
                    val matchesSearch = player.name.contains(searchQuery, ignoreCase = true)
                    val matchesFilter = when (playerFilter) {
                        PlayerFilter.ALL -> true
                        PlayerFilter.A_M -> player.name.firstOrNull()?.uppercaseChar() in 'A'..'M'
                        PlayerFilter.N_Z -> player.name.firstOrNull()?.uppercaseChar() in 'N'..'Z'
                    }
                    matchesSearch && matchesFilter
                }
            }

            // Players List
            if (draftPlayers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No players added yet. Add at least 4 players to start a doubles match list!",
                        color = BadmintonSoftGreen.copy(alpha = 0.6f),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                }
            } else if (filteredPlayersBySearch.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No players match your search or filter.",
                        color = BadmintonSoftGreen.copy(alpha = 0.6f),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredPlayersBySearch, key = { it.id }) { player ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(CourtSurfaceDark, RoundedCornerShape(12.dp))
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .testTag("player_row_${player.name}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = BadmintonYellow,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = player.name,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            Row {
                                // Edit Action Icon
                                IconButton(
                                    onClick = {
                                        editingPlayer = player
                                        editInputName = player.name
                                    },
                                    modifier = Modifier.testTag("edit_player_btn_${player.name}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit Player",
                                        tint = BadmintonSoftGreen
                                    )
                                }

                                // Delete Action Icon
                                IconButton(
                                    onClick = { viewModel.deleteDraftPlayer(player.id) },
                                    modifier = Modifier.testTag("delete_player_btn_${player.name}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete Player",
                                        tint = Color(0xFFFF8A80)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Generate Button Panel
            val isGenerationEnabled = draftPlayers.size in 4..15
            Button(
                onClick = { 
                    tournamentNameInput = "Faiz Tournament ${draftPlayers.size}P"
                    showGenDialog = true 
                },
                enabled = isGenerationEnabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BadmintonBrightGreen,
                    disabledContainerColor = Color.LightGray.copy(alpha = 0.2f)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("generate_tournament_btn")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SportsTennis,
                        contentDescription = null,
                        tint = if (isGenerationEnabled) BadmintonYellow else Color.Gray
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Generate Tournament",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isGenerationEnabled) Color.White else Color.Gray
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = if (isGenerationEnabled) Color.White else Color.Gray
                    )
                }
            }
        }

        // EDIT PLAYER NAME DIALOG
        editingPlayer?.let { player ->
            AlertDialog(
                onDismissRequest = { editingPlayer = null },
                title = { Text("Edit Player Name") },
                text = {
                    Column {
                        OutlinedTextField(
                            value = editInputName,
                            onValueChange = { editInputName = it },
                            placeholder = { Text("Enter name") },
                            singleLine = true,
                            modifier = Modifier.testTag("edit_player_dialog_input")
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val trimmed = editInputName.trim()
                            if (trimmed.isNotEmpty()) {
                                viewModel.editDraftPlayer(player.id, trimmed)
                                editingPlayer = null
                            }
                        }
                    ) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { editingPlayer = null }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // TOURNAMENT SETUP AND GENERATOR PARAMETERS DIALOG
        if (showGenDialog) {
            AlertDialog(
                onDismissRequest = { showGenDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.SportsTennis, contentDescription = null, tint = BadmintonYellow)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Configure Tournament")
                    }
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Configure details for your fair doubles matches.",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // Tournament Name field
                        Text("Tournament Name", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = tournamentNameInput,
                            onValueChange = { tournamentNameInput = it },
                            placeholder = { Text("e.g. Sunday Night Doubles") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tournament_name_input")
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Matches per player selector
                        Text(
                            text = "Matches per Player: $matchesPerPlayerSelection",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Determines how many matches each player should ideally play. Higher values build longer tournaments.",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            lineHeight = 15.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Row of numbers
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            listOf(3, 4, 5, 6, 8).forEach { num ->
                                OutlinedIconToggleButton(
                                    checked = matchesPerPlayerSelection == num,
                                    onCheckedChange = { matchesPerPlayerSelection = num },
                                    colors = IconButtonDefaults.outlinedIconToggleButtonColors(
                                        checkedContainerColor = BadmintonBrightGreen,
                                        checkedContentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .size(45.dp)
                                        .testTag("matches_per_player_btn_$num")
                                ) {
                                    Text(text = num.toString(), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showGenDialog = false
                            viewModel.generateTournament(
                                tournamentName = tournamentNameInput,
                                matchesPerPlayer = matchesPerPlayerSelection,
                                onComplete = { generatedId ->
                                    onNavigateToTournament(generatedId)
                                }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BadmintonBrightGreen),
                        modifier = Modifier.testTag("confirm_generation_btn")
                    ) {
                        Text("Create & Match", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showGenDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
