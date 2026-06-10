package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.MatchStatus
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoreEntryScreen(
    viewModel: BadmintonViewModel,
    matchId: Int,
    onNavigateBack: () -> Unit
) {
    val activeTournament by viewModel.activeTournament.collectAsStateWithLifecycle()
    
    val tournament = activeTournament
    val match = remember(tournament, matchId) {
        tournament?.matches?.find { it.id == matchId }
    }

    val playerNames = remember(tournament) {
        tournament?.players?.associate { it.id to it.name } ?: emptyMap()
    }

    if (tournament == null || match == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Match details not found.", color = Color.White)
        }
        return
    }

    val a1Name = playerNames[match.playerA1] ?: match.playerA1
    val a2Name = playerNames[match.playerA2] ?: match.playerA2
    val b1Name = playerNames[match.playerB1] ?: match.playerB1
    val b2Name = playerNames[match.playerB2] ?: match.playerB2

    // State keepers
    var scoreAInput by remember { mutableStateOf(if (match.status == MatchStatus.COMPLETED) match.scoreA.toString() else "21") }
    var scoreBInput by remember { mutableStateOf(if (match.status == MatchStatus.COMPLETED) match.scoreB.toString() else "19") }
    
    // Dropdown / Segmented selection: "Auto" (computes based on scores), "A" (forced Team A), "B" (forced Team B)
    var selectedWinnerOverride by remember { mutableStateOf(match.winnerTeam ?: "Auto") }

    // Computes auto winner
    val parsedScoreA = scoreAInput.toIntOrNull() ?: 0
    val parsedScoreB = scoreBInput.toIntOrNull() ?: 0
    val autoWinner = if (parsedScoreA > parsedScoreB) "Team A" else if (parsedScoreB > parsedScoreA) "Team B" else "Tie"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Enter Match Details", fontWeight = FontWeight.Bold, color = Color.White) },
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
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Match Title Banner
            Text(
                text = "Match #${match.id}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = BadmintonYellow,
                textAlign = TextAlign.Center
            )

            // Team Rosters Display Panels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // TEAM A CARD
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = CourtSurfaceDark),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Team A", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BadmintonYellow)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$a1Name\n$a2Name",
                            fontSize = 14.sp,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // TEAM B CARD
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = CourtSurfaceDark),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Team B", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BadmintonYellow)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$b1Name\n$b2Name",
                            fontSize = 14.sp,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Score Entry Panels (Vertical arrangement with big buttons)
            Card(
                colors = CardDefaults.cardColors(containerColor = CourtSurfaceDark),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("Match Score", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        // Team A score input
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Team A", fontSize = 11.sp, color = BadmintonSoftGreen)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Button(
                                    onClick = {
                                        val v = (scoreAInput.toIntOrNull() ?: 21) - 1
                                        if (v >= 0) scoreAInput = v.toString()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = BadmintonDarkGreen),
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Text("-", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                                
                                OutlinedTextField(
                                    value = scoreAInput,
                                    onValueChange = { scoreAInput = it.filter { char -> char.isDigit() } },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 18.sp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = BadmintonYellow,
                                        unfocusedBorderColor = BadmintonAppleGreen
                                    ),
                                    modifier = Modifier
                                        .width(65.dp)
                                        .padding(horizontal = 4.dp),
                                    singleLine = true
                                )

                                Button(
                                    onClick = {
                                        val v = (scoreAInput.toIntOrNull() ?: 21) + 1
                                        scoreAInput = v.toString()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = BadmintonDarkGreen),
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Text("+", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                            }
                        }

                        Text("—", color = BadmintonYellow, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)

                        // Team B score input
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Team B", fontSize = 11.sp, color = BadmintonSoftGreen)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Button(
                                    onClick = {
                                        val v = (scoreBInput.toIntOrNull() ?: 21) - 1
                                        if (v >= 0) scoreBInput = v.toString()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = BadmintonDarkGreen),
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Text("-", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }

                                OutlinedTextField(
                                    value = scoreBInput,
                                    onValueChange = { scoreBInput = it.filter { char -> char.isDigit() } },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 18.sp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = BadmintonYellow,
                                        unfocusedBorderColor = BadmintonAppleGreen
                                    ),
                                    modifier = Modifier
                                        .width(65.dp)
                                        .padding(horizontal = 4.dp),
                                    singleLine = true
                                )

                                Button(
                                    onClick = {
                                        val v = (scoreBInput.toIntOrNull() ?: 21) + 1
                                        scoreBInput = v.toString()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = BadmintonDarkGreen),
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Text("+", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Winner Segmented Selection (Dropdown alternative)
            Card(
                colors = CardDefaults.cardColors(containerColor = CourtSurfaceDark),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Winner Determination", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)

                    // Auto winner label display
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(BadmintonDarkGreen, RoundedCornerShape(8.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(imageVector = Icons.Default.EmojiEvents, contentDescription = null, tint = BadmintonGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Auto Winner: $autoWinner",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text("Override Match Winner:", fontSize = 12.sp, color = BadmintonSoftGreen.copy(alpha = 0.8f))

                    // Buttons representing Dropdown selection states
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { selectedWinnerOverride = "Auto" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedWinnerOverride == "Auto") BadmintonBrightGreen else BadmintonDarkGreen,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Auto Detect", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { selectedWinnerOverride = "A" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedWinnerOverride == "A") BadmintonYellow else BadmintonDarkGreen,
                                contentColor = if (selectedWinnerOverride == "A") Color.Black else Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Team A", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { selectedWinnerOverride = "B" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedWinnerOverride == "B") BadmintonYellow else BadmintonDarkGreen,
                                contentColor = if (selectedWinnerOverride == "B") Color.Black else Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Team B", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Save Result Button
            val canSave = scoreAInput.isNotBlank() && scoreBInput.isNotBlank()
            Button(
                onClick = {
                    val scA = scoreAInput.toIntOrNull() ?: 0
                    val scB = scoreBInput.toIntOrNull() ?: 0
                    viewModel.saveMatchScore(
                        matchId = matchId,
                        scoreA = scA,
                        scoreB = scB,
                        selectedWinner = selectedWinnerOverride
                    )
                    onNavigateBack()
                },
                enabled = canSave,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BadmintonYellow,
                    disabledContainerColor = Color.Gray
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_score_btn")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(imageVector = Icons.Default.Save, contentDescription = "Save", tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Result", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                }
            }
        }
    }
}
