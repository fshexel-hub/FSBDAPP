package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@JsonClass(generateAdapter = true)
data class Player(
    val id: String = "",
    val name: String = "",
    val played: Int = 0,
    val won: Int = 0,
    val lost: Int = 0,
    val pointsScored: Int = 0,
    val pointsAgainst: Int = 0,
    val pointDifference: Int = 0
)

enum class MatchStatus {
    PENDING, COMPLETED
}

@JsonClass(generateAdapter = true)
data class Match(
    val id: Int = 0, // Match number
    val playerA1: String = "",
    val playerA2: String = "",
    val playerB1: String = "",
    val playerB2: String = "",
    val scoreA: Int = 0,
    val scoreB: Int = 0,
    val status: MatchStatus = MatchStatus.PENDING,
    val winnerTeam: String? = null // "A" or "B"
)

@Entity(tableName = "tournaments")
data class Tournament(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val players: List<Player> = emptyList(),
    val matches: List<Match> = emptyList(),
    val isCompleted: Boolean = false
)

class Converters {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

    private val playerListType = Types.newParameterizedType(List::class.java, Player::class.java)
    private val playerAdapter = moshi.adapter<List<Player>>(playerListType)

    @TypeConverter
    fun stringToPlayerList(value: String?): List<Player>? {
        return value?.let { playerAdapter.fromJson(it) }
    }

    @TypeConverter
    fun playerListToString(list: List<Player>?): String? {
        return list?.let { playerAdapter.toJson(it) }
    }

    private val matchListType = Types.newParameterizedType(List::class.java, Match::class.java)
    private val matchAdapter = moshi.adapter<List<Match>>(matchListType)

    @TypeConverter
    fun stringToMatchList(value: String?): List<Match>? {
        return value?.let { matchAdapter.fromJson(it) }
    }

    @TypeConverter
    fun matchListToString(list: List<Match>?): String? {
        return list?.let { matchAdapter.toJson(it) }
    }
}
