package com.example.turniejmobilny.backup

import com.example.turniejmobilny.domain.model.MatchStatus
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.Strictness
import com.google.gson.JsonSyntaxException

sealed class BackupParseResult {
    data class Success(val backup: TournamentBackup) : BackupParseResult()
    data class Error(val message: String) : BackupParseResult()
}

object BackupJsonSerializer {
    private val gson: Gson = GsonBuilder()
        .setStrictness(Strictness.STRICT)
        .serializeNulls()
        .setPrettyPrinting()
        .create()

    fun serialize(backup: TournamentBackup): String = gson.toJson(backup)

    fun deserialize(json: String): BackupParseResult {
        if (json.isBlank()) {
            return BackupParseResult.Error("Plik kopii zapasowej jest pusty.")
        }

        val rootElement: JsonElement? = try {
            gson.fromJson(json, JsonElement::class.java)
        } catch (_: JsonSyntaxException) {
            return BackupParseResult.Error("Plik nie zawiera poprawnego formatu JSON.")
        }

        if (rootElement == null || !rootElement.isJsonObject) {
            return BackupParseResult.Error("Niepoprawna struktura główna pliku JSON.")
        }

        val root = rootElement.asJsonObject
        return try {
            val schemaVersion = requireInt(root, "schemaVersion")
            val exportedAt = optionalString(root, "exportedAt") ?: ""
            val tournamentObj = requireObject(root, "tournament")
            val teamsArray = requireArray(root, "teams")
            val matchesArray = requireArray(root, "matches")

            val tournament = BackupTournament(
                name = requireString(tournamentObj, "name"),
                discipline = requireString(tournamentObj, "discipline"),
                dateIso = requireString(tournamentObj, "dateIso"),
                matchDurationMinutes = requireInt(tournamentObj, "matchDurationMinutes")
            )

            val teams = teamsArray.mapIndexed { idx, el ->
                if (!el.isJsonObject) {
                    throw IllegalArgumentException("Pozycja drużyny #$idx nie jest obiektem JSON.")
                }
                val obj = el.asJsonObject
                BackupTeam(
                    id = requireLong(obj, "id"),
                    name = requireString(obj, "name")
                )
            }

            val matches = matchesArray.mapIndexed { idx, el ->
                if (!el.isJsonObject) {
                    throw IllegalArgumentException("Pozycja meczu #$idx nie jest obiektem JSON.")
                }
                val obj = el.asJsonObject
                val statusRaw = requireString(obj, "status")
                val status = MatchStatus.entries.firstOrNull { it.name == statusRaw }
                    ?: throw IllegalArgumentException("Nieznany status meczu: $statusRaw.")

                BackupMatch(
                    id = requireLong(obj, "id"),
                    homeTeamId = requireLong(obj, "homeTeamId"),
                    awayTeamId = requireLong(obj, "awayTeamId"),
                    startTimeEpochMillis = requireLong(obj, "startTimeEpochMillis"),
                    pitch = requireString(obj, "pitch"),
                    status = status,
                    homeScore = optionalInt(obj, "homeScore"),
                    awayScore = optionalInt(obj, "awayScore")
                )
            }

            BackupParseResult.Success(
                TournamentBackup(
                    schemaVersion = schemaVersion,
                    exportedAt = exportedAt,
                    tournament = tournament,
                    teams = teams,
                    matches = matches
                )
            )
        } catch (ex: IllegalArgumentException) {
            BackupParseResult.Error(ex.message ?: "Niepoprawne pola w pliku kopii zapasowej.")
        }
    }

    private fun requireObject(obj: JsonObject, key: String): JsonObject {
        val el = obj.get(key)
        if (el == null || !el.isJsonObject) {
            throw IllegalArgumentException("Brak wymaganego obiektu „$key” w pliku JSON.")
        }
        return el.asJsonObject
    }

    private fun requireArray(obj: JsonObject, key: String) =
        obj.get(key)?.takeIf { it.isJsonArray }?.asJsonArray
            ?: throw IllegalArgumentException("Brak wymaganej listy „$key” w pliku JSON.")

    private fun requireString(obj: JsonObject, key: String): String {
        val el = obj.get(key)
        if (el == null || !el.isJsonPrimitive || !el.asJsonPrimitive.isString) {
            throw IllegalArgumentException("Pole „$key” musi być tekstem.")
        }
        return el.asString
    }

    private fun optionalString(obj: JsonObject, key: String): String? {
        val el = obj.get(key) ?: return null
        if (el.isJsonNull) return null
        if (!el.isJsonPrimitive || !el.asJsonPrimitive.isString) {
            throw IllegalArgumentException("Pole „$key” musi być tekstem.")
        }
        return el.asString
    }

    private fun requireInt(obj: JsonObject, key: String): Int {
        val el = obj.get(key)
        if (el == null || !el.isJsonPrimitive || !el.asJsonPrimitive.isNumber) {
            throw IllegalArgumentException("Pole „$key” musi być liczbą całkowitą.")
        }
        val num = el.asBigDecimal
        return try {
            num.intValueExact()
        } catch (_: ArithmeticException) {
            throw IllegalArgumentException("Pole „$key” musi być liczbą całkowitą.")
        }
    }

    private fun optionalInt(obj: JsonObject, key: String): Int? {
        val el = obj.get(key) ?: return null
        if (el.isJsonNull) return null
        if (!el.isJsonPrimitive || !el.asJsonPrimitive.isNumber) {
            throw IllegalArgumentException("Pole „$key” musi być liczbą całkowitą lub null.")
        }
        return try {
            el.asBigDecimal.intValueExact()
        } catch (_: ArithmeticException) {
            throw IllegalArgumentException("Pole „$key” musi być liczbą całkowitą.")
        }
    }

    private fun requireLong(obj: JsonObject, key: String): Long {
        val el = obj.get(key)
        if (el == null || !el.isJsonPrimitive || !el.asJsonPrimitive.isNumber) {
            throw IllegalArgumentException("Pole „$key” musi być identyfikatorem całkowitym.")
        }
        return try {
            el.asBigDecimal.longValueExact()
        } catch (_: ArithmeticException) {
            throw IllegalArgumentException("Pole „$key” musi być liczbą całkowitą.")
        }
    }
}
