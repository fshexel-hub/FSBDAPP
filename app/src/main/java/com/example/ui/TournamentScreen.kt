package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Match
import com.example.data.MatchStatus
import com.example.data.Player
import com.example.data.Tournament
import com.example.ui.theme.*
import com.example.util.ExportHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentScreen(
    viewModel: BadmintonViewModel,
    tournamentId: Int,
    onNavigateBack: () -> Unit,
    onNavigateToScoreEntry: (Int) -> Unit
) {
    val context = LocalContext.current
    val activeTournament by viewModel.activeTournament.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }
    var showRegenDialog by remember { mutableStateOf(false) }
    var regenMatchesPerPlayer by remember { mutableIntStateOf(4) }

    // Synchronize loaded ID on start
    LaunchedEffect(tournamentId) {
        viewModel.loadTournament(tournamentId)
    }

    val tournament = activeTournament

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = tournament?.name ?: "Badminton Arena",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.closeActiveTournament()
                        onNavigateBack()
                    }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Home", tint = Color.White)
                    }
                },
                actions = {
                    tournament?.let { tourney ->
                        // Share Actions in App Bar for easy access
                        IconButton(
                            onClick = { ExportHelper.sharePdf(context, tourney) },
                            modifier = Modifier.testTag("share_pdf_icon")
                        ) {
                            Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = "Share PDF", tint = BadmintonYellow)
                        }
                        IconButton(
                            onClick = { ExportHelper.shareCsv(context, tourney) },
                            modifier = Modifier.testTag("share_excel_icon")
                        ) {
                            Icon(imageVector = Icons.Default.Share, contentDescription = "Share Excel", tint = BadmintonSoftGreen)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BadmintonDarkGreen)
            )
        },
        containerColor = CourtBackgroundDark
    ) { innerPadding ->
        if (tournament == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = BadmintonYellow)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Secondary M3 TabRow
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = CourtSurfaceDark,
                    contentColor = BadmintonYellow,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = BadmintonYellow
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Matches", fontWeight = FontWeight.Bold) },
                        icon = { Icon(Icons.Default.SportsTennis, contentDescription = "Match List") },
                        modifier = Modifier.testTag("tab_matches")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Leaderboard", fontWeight = FontWeight.Bold) },
                        icon = { Icon(Icons.Default.FormatListNumbered, contentDescription = "Leaderboard") },
                        modifier = Modifier.testTag("tab_leaderboard")
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("Summary", fontWeight = FontWeight.Bold) },
                        icon = { Icon(Icons.Default.EmojiEvents, contentDescription = "Summary") },
                        modifier = Modifier.testTag("tab_summary")
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (selectedTab) {
                        0 -> MatchListSubScreen(
                            tournament = tournament,
                            onMatchClick = onNavigateToScoreEntry,
                            onShuffleClick = { showRegenDialog = true }
                        )
                        1 -> LeaderboardSubScreen(tournament = tournament)
                        2 -> SummarySubScreen(tournament = tournament)
                    }
                }
            }
        }

        // REGENERATE MATCHES DIALOG (Shuffle action)
        if (showRegenDialog) {
            AlertDialog(
                onDismissRequest = { showRegenDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Shuffle, contentDescription = null, tint = BadmintonYellow)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reshuffle Matches?")
                    }
                },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "This will erase all existing scores and generate brand new randomized combination matches for the current players.",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Matches per Player: $regenMatchesPerPlayer",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            listOf(3, 4, 5, 6, 8).forEach { num ->
                                OutlinedIconToggleButton(
                                    checked = regenMatchesPerPlayer == num,
                                    onCheckedChange = { regenMatchesPerPlayer = num },
                                    colors = IconButtonDefaults.outlinedIconToggleButtonColors(
                                        checkedContainerColor = BadmintonBrightGreen,
                                        checkedContentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.size(44.dp)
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
                            showRegenDialog = false
                            viewModel.regenerateActiveTournamentMatches(regenMatchesPerPlayer)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF8A80))
                    ) {
                        Text("Reset & Shuffle", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showRegenDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

// ---------------- SUB-SCREENS ----------------

enum class MatchFilterState {
    ALL, PENDING, COMPLETED
}

@Composable
fun MatchListSubScreen(
    tournament: Tournament,
    onMatchClick: (Int) -> Unit,
    onShuffleClick: () -> Unit
) {
    val playerNames = remember(tournament.players) {
        tournament.players.associate { it.id to it.name }
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(MatchFilterState.ALL) }

    val filteredMatchesBySearch = remember(tournament.matches, playerNames, searchQuery, selectedFilter) {
        tournament.matches.filter { match ->
            val pA1 = playerNames[match.playerA1] ?: match.playerA1
            val pA2 = playerNames[match.playerA2] ?: match.playerA2
            val pB1 = playerNames[match.playerB1] ?: match.playerB1
            val pB2 = playerNames[match.playerB2] ?: match.playerB2

            val matchesSearch = searchQuery.isBlank() ||
                pA1.contains(searchQuery, ignoreCase = true) ||
                pA2.contains(searchQuery, ignoreCase = true) ||
                pB1.contains(searchQuery, ignoreCase = true) ||
                pB2.contains(searchQuery, ignoreCase = true)

            val matchesFilter = when (selectedFilter) {
                MatchFilterState.ALL -> true
                MatchFilterState.PENDING -> match.status != MatchStatus.COMPLETED
                MatchFilterState.COMPLETED -> match.status == MatchStatus.COMPLETED
            }

            matchesSearch && matchesFilter
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Doubles Match List (${tournament.matches.size} Games)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = BadmintonSoftGreen
                )

                // Additional Smart Feature: Random Shuffle Button
                TextButton(
                    onClick = onShuffleClick,
                    colors = ButtonDefaults.textButtonColors(contentColor = BadmintonYellow),
                    modifier = Modifier.testTag("shuffle_matches_btn")
                ) {
                    Icon(imageVector = Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Shuffle", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Search Bar Item
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search player name...", color = Color.White.copy(alpha = 0.5f)) },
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
                    unfocusedBorderColor = BadmintonAppleGreen.copy(alpha = 0.3f),
                    focusedContainerColor = CourtSurfaceDark,
                    unfocusedContainerColor = CourtSurfaceDark
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("match_search_bar"),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
        }

        // Filters ROW Item
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MatchFilterState.values().forEach { filter ->
                    val selected = selectedFilter == filter
                    val label = when (filter) {
                        MatchFilterState.ALL -> "All"
                        MatchFilterState.PENDING -> "Pending"
                        MatchFilterState.COMPLETED -> "Completed"
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { selectedFilter = filter },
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
                        modifier = Modifier.testTag("match_filter_chip_${filter.name}")
                    )
                }
            }
        }

        if (filteredMatchesBySearch.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No matches match your search or filter criteria.",
                        color = BadmintonSoftGreen.copy(alpha = 0.6f),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(filteredMatchesBySearch, key = { it.id }) { match ->
                MatchCard(
                    match = match,
                    playerNames = playerNames,
                    onClick = { onMatchClick(match.id) }
                )
            }
        }
    }
}

@Composable
fun MatchCard(
    match: Match,
    playerNames: Map<String, String>,
    onClick: () -> Unit
) {
    val a1Name = playerNames[match.playerA1] ?: match.playerA1
    val a2Name = playerNames[match.playerA2] ?: match.playerA2
    val b1Name = playerNames[match.playerB1] ?: match.playerB1
    val b2Name = playerNames[match.playerB2] ?: match.playerB2

    val isDone = match.status == MatchStatus.COMPLETED

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDone) CourtSurfaceDark.copy(alpha = 0.6f) else CourtSurfaceDark
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("match_card_${match.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Match #${match.id}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = BadmintonYellow
                )

                // Status pill
                if (isDone) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(BadmintonBrightGreen.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = BadmintonSoftGreen,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "Completed",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BadmintonSoftGreen
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFFFF3CD).copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Pending",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFD54F)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Teams Row Presentation (Vertical Split)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Team A info
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Team A",
                        fontSize = 11.sp,
                        color = BadmintonSoftGreen.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$a1Name\n$a2Name",
                        fontSize = 14.sp,
                        fontWeight = if (isDone && match.winnerTeam == "A") FontWeight.Bold else FontWeight.Medium,
                        color = if (isDone && match.winnerTeam == "A") BadmintonYellow else Color.White,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }

                // Scores Badge
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isDone) {
                        Box(
                            modifier = Modifier
                                .background(BadmintonBrightGreen, RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${match.scoreA} - ${match.scoreB}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    } else {
                        Text(
                            text = "VS",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BadmintonYellow,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                // Team B info
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Team B",
                        fontSize = 11.sp,
                        color = BadmintonSoftGreen.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$b1Name\n$b2Name",
                        fontSize = 14.sp,
                        fontWeight = if (isDone && match.winnerTeam == "B") FontWeight.Bold else FontWeight.Medium,
                        color = if (isDone && match.winnerTeam == "B") BadmintonYellow else Color.White,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
fun LeaderboardSubScreen(tournament: Tournament) {
    val sortedLeaderboard = remember(tournament.players) {
        tournament.players.sortedWith(
            compareByDescending<Player> { it.won }
                .thenByDescending { it.pointDifference }
                .thenByDescending { it.pointsScored }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Table Headers
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BadmintonDarkGreen, RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Rk", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BadmintonYellow, modifier = Modifier.width(30.dp), textAlign = TextAlign.Center)
            Text(text = "Player", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(1f))
            Text(text = "P", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.width(28.dp), textAlign = TextAlign.Center)
            Text(text = "W", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.width(28.dp), textAlign = TextAlign.Center)
            Text(text = "L", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.width(28.dp), textAlign = TextAlign.Center)
            Text(text = "Diff", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BadmintonYellow, modifier = Modifier.width(42.dp), textAlign = TextAlign.Center)
        }

        // Leaderboard List
        if (sortedLeaderboard.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "No stats calculated yet. Play matches!", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CourtSurfaceDark.copy(alpha = 0.4f), RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
            ) {
                items(sortedLeaderboard.withIndex().toList()) { (index, player) ->
                    val rank = index + 1
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 12.dp)
                            .testTag("leaderboard_row_${player.name}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Rank column (pills for podium)
                        Box(
                            modifier = Modifier
                                .width(30.dp)
                                .height(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            when (rank) {
                                1 -> Icon(imageVector = Icons.Default.EmojiEvents, contentDescription = "1st", tint = BadmintonGold, modifier = Modifier.size(20.dp))
                                2 -> Box(modifier = Modifier.background(Color.LightGray, CircleShape).size(18.dp), contentAlignment = Alignment.Center) { Text("2", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black) }
                                3 -> Box(modifier = Modifier.background(Color(0xFFCD7F32), CircleShape).size(18.dp), contentAlignment = Alignment.Center) { Text("3", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black) }
                                else -> Text(text = "$rank", fontSize = 14.sp, color = Color.White)
                            }
                        }

                        // Player details
                        Column(modifier = Modifier.weight(1f).padding(horizontal = 6.dp)) {
                            Text(text = player.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(text = "Points: ${player.pointsScored}-${player.pointsAgainst}", fontSize = 10.sp, color = BadmintonSoftGreen.copy(alpha = 0.7f))
                        }

                        // Stats columns
                        Text(text = player.played.toString(), fontSize = 14.sp, color = Color.White, modifier = Modifier.width(28.dp), textAlign = TextAlign.Center)
                        Text(text = player.won.toString(), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BadmintonSoftGreen, modifier = Modifier.width(28.dp), textAlign = TextAlign.Center)
                        Text(text = player.lost.toString(), fontSize = 14.sp, color = Color(0xFFFF8A80), modifier = Modifier.width(28.dp), textAlign = TextAlign.Center)
                        
                        val diffVal = player.pointDifference
                        val diffText = if (diffVal > 0) "+$diffVal" else diffVal.toString()
                        val diffColor = if (diffVal > 0) BadmintonSoftGreen else if (diffVal < 0) Color(0xFFFF8A80) else Color.White
                        
                        Text(
                            text = diffText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = diffColor,
                            modifier = Modifier.width(42.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                    Divider(color = BadmintonDarkGreen, thickness = 0.5.dp)
                }
            }
        }
    }
}

@Composable
fun SummarySubScreen(tournament: Tournament) {
    val context = LocalContext.current
    val sortedLeaderboard = remember(tournament.players) {
        tournament.players.sortedWith(
            compareByDescending<Player> { it.won }
                .thenByDescending { it.pointDifference }
                .thenByDescending { it.pointsScored }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Tournament Standing",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = BadmintonYellow,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )
        }

        if (sortedLeaderboard.size < 3) {
            item {
                Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                    Text("Requires players statistics to construct summary.", color = Color.Gray)
                }
            }
        } else {
            val gold = sortedLeaderboard.getOrNull(0)
            val silver = sortedLeaderboard.getOrNull(1)
            val bronze = sortedLeaderboard.getOrNull(2)

            // Visual Podium structure
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.Bottom
                ) {
                    // 2nd Place (Silver)
                    silver?.let {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(100.dp)
                        ) {
                            Text(text = it.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .background(Color.Gray.copy(alpha = 0.5f), RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                    .fillMaxWidth()
                                    .height(80.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = "🥈", fontSize = 24.sp)
                                    Text(text = "2nd Place", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text(text = "${it.won} Wins", fontSize = 10.sp, color = BadmintonSoftGreen)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // 1st Place (Gold Champion)
                    gold?.let {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(115.dp)
                        ) {
                            Text(text = it.name, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = BadmintonYellow, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .background(BadmintonBrightGreen, RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                                    .fillMaxWidth()
                                    .height(115.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = "🏆🥇", fontSize = 32.sp)
                                    Text(text = "Champion", fontSize = 12.sp, color = BadmintonGold, fontWeight = FontWeight.ExtraBold)
                                    Text(text = "${it.won} Wins", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text(text = "Diff: ${it.pointDifference}", fontSize = 9.sp, color = BadmintonSoftGreen)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // 3rd Place (Bronze)
                    bronze?.let {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(100.dp)
                        ) {
                            Text(text = it.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFCD7F32).copy(alpha = 0.5f), RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                    .fillMaxWidth()
                                    .height(65.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = "🥉", fontSize = 22.sp)
                                    Text(text = "3rd Place", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text(text = "${it.won} Wins", fontSize = 10.sp, color = BadmintonSoftGreen)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Action panel to share results
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CourtSurfaceDark),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Export & Share Results",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Report includes custom styled PDF printable sheet or XLSX-readable Excel CSV containing rankings table and match histories.",
                        fontSize = 12.sp,
                        color = Color.LightGray,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { ExportHelper.sharePdf(context, tournament) },
                            colors = ButtonDefaults.buttonColors(containerColor = BadmintonBrightGreen),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("share_pdf_btn")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Share PDF", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Button(
                            onClick = { ExportHelper.shareCsv(context, tournament) },
                            colors = ButtonDefaults.buttonColors(containerColor = BadmintonYellow),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("share_excel_btn")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Share CSV", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                        }
                    }
                }
            }
        }
    }
}
