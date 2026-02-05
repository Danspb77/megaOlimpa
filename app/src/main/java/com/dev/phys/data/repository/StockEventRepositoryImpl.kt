package com.dev.phys.data.repository

import com.dev.phys.data.api.ApiGameDetailsDto
import com.dev.phys.data.api.ApiGameDto
import com.dev.phys.data.api.ApiTeamDto
import com.dev.phys.data.api.GameJsonMapper
import com.dev.phys.data.api.JsonParsing
import com.dev.phys.data.api.StockStatsApi
import com.dev.phys.domain.model.StockEvent
import com.dev.phys.domain.model.StockEventDetails
import com.dev.phys.domain.model.TimeWindow
import com.dev.phys.util.DateTimeFormatters
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import java.time.LocalDateTime

class StockEventRepositoryImpl(
    private val api: StockStatsApi
) : StockEventRepository {

    override suspend fun getUpcomingStockEvents(
        from: LocalDateTime,
        to: LocalDateTime
    ): Result<List<StockEvent>> = runCatching {
        val params = buildParams(
            from = DateTimeFormatters.formatApi(from),
            to = DateTimeFormatters.formatApi(to),
            upcoming = true,
            ended = false
        )
        val raw = api.getGamesRaw(params)
        val games = JsonParsing.parseList(
            element = raw,
            typeToken = object : TypeToken<List<JsonObject>>() {},
            arrayKeys = listOf("data", "results", "items", "games", "matches")
        )
        games.mapNotNull { GameJsonMapper.toStockEvent(it) }
    }

    override suspend fun searchStockEvents(
        leagueId: Long,
        window: TimeWindow,
        showArchive: Boolean
    ): Result<List<StockEvent>> = runCatching {
        val now = LocalDateTime.now()
        val to = now.plusDays(window.days)
        val params = buildParams(
            from = DateTimeFormatters.formatApi(now),
            to = DateTimeFormatters.formatApi(to),
            leagueId = leagueId,
            upcoming = !showArchive,
            ended = showArchive
        )
        val raw = api.getGamesRaw(params)
        val games = JsonParsing.parseList(
            element = raw,
            typeToken = object : TypeToken<List<JsonObject>>() {},
            arrayKeys = listOf("data", "results", "items", "games", "matches")
        )
        games.mapNotNull { GameJsonMapper.toStockEvent(it) }
    }

    override suspend fun getStockEventDetails(id: Long): Result<StockEventDetails> = runCatching {
        val raw = api.getGameRaw(id)
        val obj = when {
            raw.isJsonObject -> {
                val root = raw.asJsonObject
                val data = root.get("data")?.takeIf { it.isJsonObject }?.asJsonObject
                val game = data?.get("game")?.takeIf { it.isJsonObject }?.asJsonObject
                game ?: data ?: root
            }
            else -> throw IllegalStateException("Details response is not an object")
        }
        GameJsonMapper.toStockEventDetails(obj)
            ?: throw IllegalStateException("Empty details response")
    }

    private fun buildParams(
        from: String,
        to: String,
        leagueId: Long? = null,
        upcoming: Boolean? = null,
        ended: Boolean? = null
    ): Map<String, String> {
        val map = mutableMapOf<String, String>()
        map["From"] = from
        map["To"] = to
        leagueId?.let {
            map["LeagueId"] = it.toString()
        }
        upcoming?.let {
            map["Upcoming"] = it.toString()
        }
        ended?.let {
            map["Ended"] = it.toString()
        }
        return map
    }
}

private fun ApiGameDto.toStockEventOrNull(): StockEvent? {
    val gameId = id ?: return null
    val home = home ?: team1 ?: teams?.getOrNull(0)
    val away = away ?: team2 ?: teams?.getOrNull(1)
    val leagueName = league?.name ?: "Unknown league"
    val countryName = country?.name ?: league?.country?.name ?: "Unknown country"
    return StockEvent(
        id = gameId,
        startTime = DateTimeFormatters.formatUi(time ?: startsAt ?: date),
        issuerA = home?.name ?: "TBD",
        issuerB = away?.name ?: "TBD",
        exchangeName = leagueName,
        countryName = countryName,
        issuerALogo = home.iconUrl(),
        issuerBLogo = away.iconUrl(),
        exchangeLogo = league.iconUrl(),
        countryFlag = country?.flag ?: country?.logo ?: country?.image ?: league?.country?.flag
    )
}

private fun ApiGameDetailsDto.toStockEventDetails(): StockEventDetails {
    val home = home ?: team1 ?: teams?.getOrNull(0)
    val away = away ?: team2 ?: teams?.getOrNull(1)
    val leagueName = league?.name ?: "Unknown league"
    val countryName = country?.name ?: league?.country?.name ?: "Unknown country"
    val scoreText = if (score?.home != null && score.away != null) {
        "${score.home}:${score.away}"
    } else {
        null
    }
    return StockEventDetails(
        id = id ?: 0L,
        startTime = DateTimeFormatters.formatUi(time ?: startsAt ?: date),
        issuerA = home?.name ?: "TBD",
        issuerB = away?.name ?: "TBD",
        exchangeName = leagueName,
        countryName = countryName,
        issuerALogo = home.iconUrl(),
        issuerBLogo = away.iconUrl(),
        exchangeLogo = league.iconUrl(),
        countryFlag = country?.flag ?: country?.logo ?: country?.image ?: league?.country?.flag,
        status = status,
        scoreText = scoreText
    )
}

private fun ApiTeamDto?.iconUrl(): String? {
    if (this == null) return null
    return logo ?: icon ?: image
}

private fun com.dev.phys.data.api.ApiLeagueDto?.iconUrl(): String? {
    if (this == null) return null
    return logo ?: image
}
