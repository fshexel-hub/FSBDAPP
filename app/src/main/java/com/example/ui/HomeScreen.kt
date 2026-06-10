package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.SportsGymnastics
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Tournament
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: BadmintonViewModel,
    onNavigateToPlayers: () -> Unit,
    onNavigateToTournament: (Int) -> Unit
) {
    val savedTournaments by viewModel.savedTournaments.collectAsStateWithLifecycle()
    var tournamentToDelete by remember { mutableStateOf<Tournament?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.SportsTennis,
                            contentDescription = "Racket",
                            tint = BadmintonYellow,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Faiz Badminton App",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BadmintonDarkGreen
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToPlayers,
                icon = { Icon(Icons.Default.Add, contentDescription = "New Tournament") },
                text = { Text("New Tourney") },
                containerColor = BadmintonYellow,
                contentColor = Color.Black,
                modifier = Modifier.testTag("new_tournament_fab")
            )
        },
        containerColor = CourtBackgroundDark
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (savedTournaments.isEmpty()) {
                // Empty State with professional badminton-themed visual hints
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Trophy",
                        tint = BadmintonGold.copy(alpha = 0.8f),
                        modifier = Modifier.size(100.dp)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Ready for Badminton?",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No tournaments matches found. Tap 'New Tourney' below to add players and auto-generate doubles matchups!",
                        fontSize = 14.sp,
                        color = BadmintonSoftGreen.copy(alpha = 0.8f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        lineHeight = 20.sp,
                        modifier = Modifier.widthIn(max = 300.dp)
                    )
                    Spacer(modifier = Modifier.height(30.dp))
                    Button(
                        onClick = onNavigateToPlayers,
                        colors = ButtonDefaults.buttonColors(containerColor = BadmintonBrightGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Get Started", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Saved Tournaments",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = BadmintonYellow,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }

                    items(savedTournaments, key = { it.id }) { tournament ->
                        TournamentCard(
                            tournament = tournament,
                            onCardClick = { onNavigateToTournament(tournament.id) },
                            onDeleteClick = { tournamentToDelete = tournament }
                        )
                    }
                }
            }

            // Deletion Confirm Dialog
            tournamentToDelete?.let { tournament ->
                AlertDialog(
                    onDismissRequest = { tournamentToDelete = null },
                    title = { Text("Delete Tournament?") },
                    text = { Text("Are you sure you want to delete '${tournament.name}'? All matches, scores, and rankings will be lost permanently.") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                viewModel.deleteTournament(tournament)
                                tournamentToDelete = null
                            },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Delete")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { tournamentToDelete = null }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun TournamentCard(
    tournament: Tournament,
    onCardClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val df = SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault())
    val dateString = df.format(Date(tournament.createdAt))

    // Sorted leaderboard to display the winner
    val sortedLeaderboard = remember(tournament.players) {
        tournament.players.sortedWith(
            compareByDescending<com.example.data.Player> { it.won }
                .thenByDescending { it.pointDifference }
                .thenByDescending { it.pointsScored }
        )
    }
    val championName = sortedLeaderboard.firstOrNull()?.name ?: "None"

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CourtSurfaceDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick)
            .testTag("tournament_card_${tournament.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tournament.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dateString,
                        fontSize = 12.sp,
                        color = BadmintonSoftGreen.copy(alpha = 0.7f)
                    )
                }

                // Deletion Icon
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.testTag("delete_tournament_btn_${tournament.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Delete Tournament",
                        tint = Color(0xFFFF8A80)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Progress/Completion Indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Status pill
                val isDone = tournament.isCompleted
                val (statusLabel, pillColor, textColor) = if (isDone) {
                    Triple("Completed", Color(0xFFD8F3DC), Color(0xFF0F3D2E))
                } else {
                    Triple("In Progress", Color(0xFFFFF3CD), Color(0xFF856404))
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(pillColor)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = statusLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                }

                // Champions Hint
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Winner",
                        tint = if (isDone) BadmintonGold else Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isDone) "Champ: $championName" else "Players: ${tournament.players.size}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isDone) BadmintonYellow else Color.White
                    )
                }
            }
        }
    }
}
