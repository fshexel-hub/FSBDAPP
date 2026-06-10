package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.Tournament
import com.example.data.Player
import com.example.data.Match
import com.example.data.MatchStatus
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportHelper {

    fun sharePdf(context: Context, tournament: Tournament) {
        val pdfFile = generatePdfFile(context, tournament) ?: return
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Tournament Results: ${tournament.name}")
            putExtra(Intent.EXTRA_TEXT, "Here are the tournament results for ${tournament.name}!")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share PDF via"))
    }

    fun shareCsv(context: Context, tournament: Tournament) {
        val csvFile = generateCsvFile(context, tournament) ?: return
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            csvFile
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Excel Results: ${tournament.name}")
            putExtra(Intent.EXTRA_TEXT, "Here are the tournament results for ${tournament.name} in Excel format!")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Excel CSV via"))
    }

    private fun generatePdfFile(context: Context, tournament: Tournament): File? {
        try {
            val pdfDoc = PdfDocument()
            
            val pageWidth = 595
            val pageHeight = 842
            
            // PAGE 1: Leaderboard
            var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            var page = pdfDoc.startPage(pageInfo)
            var canvas = page.canvas
            
            val paint = Paint()
            val textPaint = Paint().apply {
                isAntiAlias = true
                color = android.graphics.Color.BLACK
            }
            
            // Header rect
            paint.color = 0xFF0F3D2E.toInt() // Deep Court Dark Green
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), 80f, paint)
            
            textPaint.apply {
                color = android.graphics.Color.WHITE
                textSize = 20f
                isFakeBoldText = true
            }
            canvas.drawText("FAIZ BADMINTON APP", 25f, 45f, textPaint)
            
            textPaint.apply {
                textSize = 11f
                isFakeBoldText = false
            }
            canvas.drawText("Offline Doubles Tournament Report • ${tournament.name}", 25f, 65f, textPaint)
            
            textPaint.color = android.graphics.Color.BLACK
            
            val df = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val dateStr = df.format(Date(tournament.createdAt))
            canvas.drawText("Generated: $dateStr", 25f, 110f, textPaint)
            
            val statusStr = if (tournament.isCompleted) "Completed" else "In Progress"
            canvas.drawText("Status: $statusStr", 25f, 126f, textPaint)
            
            // Leaderboard Title
            textPaint.apply {
                textSize = 14f
                isFakeBoldText = true
                color = 0xFF2D6A4F.toInt()
            }
            canvas.drawText("Tournament Leaderboard / Rankings", 25f, 160f, textPaint)
            
            var y = 180f
            paint.color = 0xFFD8F3DC.toInt() // Soft light green header
            canvas.drawRect(20f, y, (pageWidth - 20).toFloat(), y + 25f, paint)
            
            textPaint.apply {
                textSize = 10f
                isFakeBoldText = true
                color = android.graphics.Color.BLACK
            }
            
            canvas.drawText("Rank", 25f, y + 17f, textPaint)
            canvas.drawText("Player", 65f, y + 17f, textPaint)
            canvas.drawText("Played", 185f, y + 17f, textPaint)
            canvas.drawText("Won", 235f, y + 17f, textPaint)
            canvas.drawText("Lost", 285f, y + 17f, textPaint)
            canvas.drawText("Points +", 335f, y + 17f, textPaint)
            canvas.drawText("Points -", 395f, y + 17f, textPaint)
            canvas.drawText("Diff", 455f, y + 17f, textPaint)
            
            y += 25f
            textPaint.isFakeBoldText = false
            
            val sortedLeaderboard = tournament.players.sortedWith(
                compareByDescending<Player> { it.won }
                    .thenByDescending { it.pointDifference }
                    .thenByDescending { it.pointsScored }
            )
            
            for ((index, player) in sortedLeaderboard.withIndex()) {
                if (index % 2 == 1) {
                    paint.color = 0xFFF4F9F4.toInt()
                    canvas.drawRect(20f, y, (pageWidth - 20).toFloat(), y + 22f, paint)
                }
                
                canvas.drawText((index + 1).toString(), 25f, y + 15f, textPaint)
                canvas.drawText(player.name, 65f, y + 15f, textPaint)
                canvas.drawText(player.played.toString(), 185f, y + 15f, textPaint)
                canvas.drawText(player.won.toString(), 235f, y + 15f, textPaint)
                canvas.drawText(player.lost.toString(), 285f, y + 15f, textPaint)
                canvas.drawText(player.pointsScored.toString(), 335f, y + 15f, textPaint)
                canvas.drawText(player.pointsAgainst.toString(), 395f, y + 15f, textPaint)
                
                val diffStr = if (player.pointDifference > 0) "+${player.pointDifference}" else player.pointDifference.toString()
                canvas.drawText(diffStr, 455f, y + 15f, textPaint)
                
                paint.color = 0xFFE0E0E0.toInt()
                canvas.drawLine(20f, y + 22f, (pageWidth - 20).toFloat(), y + 22f, paint)
                
                y += 22f
            }
            
            // Podium Card
            if (sortedLeaderboard.isNotEmpty()) {
                y += 25f
                textPaint.apply {
                    textSize = 13f
                    isFakeBoldText = true
                    color = 0xFF0F3D2E.toInt()
                }
                canvas.drawText("🏆 TOURNAMENT WINNERS", 25f, y, textPaint)
                y += 18f
                textPaint.apply {
                    textSize = 10f
                    isFakeBoldText = false
                    color = android.graphics.Color.BLACK
                }
                
                val p1 = sortedLeaderboard.getOrNull(0)
                val p2 = sortedLeaderboard.getOrNull(1)
                val p3 = sortedLeaderboard.getOrNull(2)
                
                p1?.let { canvas.drawText("🥇 Champion (Gold): ${it.name} (Wins: ${it.won}, Diff: ${it.pointDifference})", 40f, y, textPaint); y += 17f }
                p2?.let { canvas.drawText("🥈 Runner-Up (Silver): ${it.name} (Wins: ${it.won}, Diff: ${it.pointDifference})", 40f, y, textPaint); y += 17f }
                p3?.let { canvas.drawText("🥉 Third Position (Bronze): ${it.name} (Wins: ${it.won}, Diff: ${it.pointDifference})", 40f, y, textPaint); y += 17f }
            }
            
            pdfDoc.finishPage(page)
            
            // PAGE 2: Matches
            pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 2).create()
            page = pdfDoc.startPage(pageInfo)
            canvas = page.canvas
            
            paint.color = 0xFF0F3D2E.toInt()
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), 50f, paint)
            
            textPaint.apply {
                color = android.graphics.Color.WHITE
                textSize = 15f
                isFakeBoldText = true
            }
            canvas.drawText("MATCH SCHEDULE & SCORES", 25f, 32f, textPaint)
            
            textPaint.apply {
                color = android.graphics.Color.BLACK
                textSize = 9f
                isFakeBoldText = false
            }
            
            y = 70f
            
            paint.color = 0xFFD8F3DC.toInt()
            canvas.drawRect(20f, y, (pageWidth - 20).toFloat(), y + 25f, paint)
            
            textPaint.isFakeBoldText = true
            canvas.drawText("Match #", 25f, y + 17f, textPaint)
            canvas.drawText("Team A (Doubles)", 85f, y + 17f, textPaint)
            canvas.drawText("Team B (Doubles)", 245f, y + 17f, textPaint)
            canvas.drawText("Scores", 405f, y + 17f, textPaint)
            canvas.drawText("Winner", 475f, y + 17f, textPaint)
            
            y += 25f
            textPaint.isFakeBoldText = false
            
            val playerNames = tournament.players.associate { it.id to it.name }
            
            for (match in tournament.matches) {
                if (match.id % 2 == 1) {
                    paint.color = 0xFFF4F9F4.toInt()
                    canvas.drawRect(20f, y, (pageWidth - 20).toFloat(), y + 22f, paint)
                }
                
                val a1 = playerNames[match.playerA1] ?: match.playerA1
                val a2 = playerNames[match.playerA2] ?: match.playerA2
                val b1 = playerNames[match.playerB1] ?: match.playerB1
                val b2 = playerNames[match.playerB2] ?: match.playerB2
                
                canvas.drawText("Match #${match.id}", 25f, y + 15f, textPaint)
                canvas.drawText("$a1 + $a2", 85f, y + 15f, textPaint)
                canvas.drawText("$b1 + $b2", 245f, y + 15f, textPaint)
                
                val scoreText = if (match.status == MatchStatus.COMPLETED) "${match.scoreA} - ${match.scoreB}" else "Pending"
                canvas.drawText(scoreText, 405f, y + 15f, textPaint)
                
                val winnerText = if (match.status == MatchStatus.COMPLETED) {
                    if (match.winnerTeam == "A") "Team A" else "Team B"
                } else {
                    "Pnd"
                }
                canvas.drawText(winnerText, 475f, y + 15f, textPaint)
                
                paint.color = 0xFFE0E0E0.toInt()
                canvas.drawLine(20f, y + 22f, (pageWidth - 20).toFloat(), y + 22f, paint)
                
                y += 22f
                
                if (y > pageHeight - 50f) {
                    pdfDoc.finishPage(page)
                    val nextNo = pdfDoc.pages.size + 1
                    val newInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, nextNo).create()
                    val newPage = pdfDoc.startPage(newInfo)
                    canvas = newPage.canvas
                    y = 30f
                    page = newPage
                }
            }
            
            pdfDoc.finishPage(page)
            
            val cachePath = File(context.cacheDir, "shared_files")
            cachePath.mkdirs()
            val file = File(cachePath, "Tournament_Report_${tournament.id}.pdf")
            val outputStream = FileOutputStream(file)
            pdfDoc.writeTo(outputStream)
            outputStream.close()
            pdfDoc.close()
            
            return file
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    private fun generateCsvFile(context: Context, tournament: Tournament): File? {
        try {
            val sb = StringBuilder()
            
            sb.append("TOURNAMENT RANKINGS: ${tournament.name}\n")
            sb.append("Rank,Player,Played,Won,Lost,Points Scored,Points Against,Difference\n")
            
            val sortedLeaderboard = tournament.players.sortedWith(
                compareByDescending<Player> { it.won }
                    .thenByDescending { it.pointDifference }
                    .thenByDescending { it.pointsScored }
            )
            
            for ((index, player) in sortedLeaderboard.withIndex()) {
                sb.append("${index + 1},\"${player.name}\",${player.played},${player.won},${player.lost},${player.pointsScored},${player.pointsAgainst},${player.pointDifference}\n")
            }
            
            sb.append("\n")
            sb.append("MATCH HISTORY\n")
            sb.append("Match Number,Player A1,Player A2,Player B1,Player B2,Score A,Score B,Status,Winner\n")
            
            val playerNames = tournament.players.associate { it.id to it.name }
            for (match in tournament.matches) {
                val a1 = playerNames[match.playerA1] ?: match.playerA1
                val a2 = playerNames[match.playerA2] ?: match.playerA2
                val b1 = playerNames[match.playerB1] ?: match.playerB1
                val b2 = playerNames[match.playerB2] ?: match.playerB2
                
                val scA = if (match.status == MatchStatus.COMPLETED) match.scoreA.toString() else ""
                val scB = if (match.status == MatchStatus.COMPLETED) match.scoreB.toString() else ""
                val statusStr = if (match.status == MatchStatus.COMPLETED) "Completed" else "Pending"
                val winStr = if (match.status == MatchStatus.COMPLETED) (if (match.winnerTeam == "A") "Team A" else "Team B") else ""
                
                sb.append("${match.id},\"$a1\",\"$a2\",\"$b1\",\"$b2\",$scA,$scB,$statusStr,\"$winStr\"\n")
            }
            
            val cachePath = File(context.cacheDir, "shared_files")
            cachePath.mkdirs()
            val file = File(cachePath, "Tournament_Report_${tournament.id}.csv")
            val outputStream = FileOutputStream(file)
            outputStream.write(sb.toString().toByteArray())
            outputStream.close()
            
            return file
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
}
