package com.xanderai.lumaplayer.data.repository

import com.xanderai.lumaplayer.data.model.AudioTrack
import com.xanderai.lumaplayer.data.model.CustomTag
import com.xanderai.lumaplayer.data.model.SmartMatchMode
import com.xanderai.lumaplayer.data.model.SmartPlaylist
import com.xanderai.lumaplayer.data.model.SmartRule
import com.xanderai.lumaplayer.data.model.SmartRuleField
import com.xanderai.lumaplayer.data.model.SmartRuleOperator
import com.xanderai.lumaplayer.data.model.TrackPlayStats
import org.json.JSONArray
import org.json.JSONObject

object SmartPlaylistEngine {

    private const val MS_PER_DAY = 24L * 60L * 60L * 1000L

    fun evaluate(
        playlist: SmartPlaylist,
        allTracks: List<AudioTrack>,
        trackTagIds: Map<Long, Set<Long>>,
        tagsById: Map<Long, CustomTag>,
        statsByTrackId: Map<Long, TrackPlayStats>,
        nowMs: Long = System.currentTimeMillis()
    ): List<AudioTrack> {
        if (playlist.rules.isEmpty()) return emptyList()
        return allTracks.filter { track ->
            val tagsForTrack = trackTagIds[track.id]
                .orEmpty()
                .mapNotNull { tagsById[it]?.name }
            val stats = statsByTrackId[track.id]
            when (playlist.matchMode) {
                SmartMatchMode.ALL -> playlist.rules.all { matchesRule(track, tagsForTrack, stats, it, nowMs) }
                SmartMatchMode.ANY -> playlist.rules.any { matchesRule(track, tagsForTrack, stats, it, nowMs) }
            }
        }
    }

    private fun matchesRule(
        track: AudioTrack,
        tagNames: List<String>,
        stats: TrackPlayStats?,
        rule: SmartRule,
        nowMs: Long
    ): Boolean {
        val rawValue = rule.value.trim()
        if (rawValue.isEmpty()) return true

        return when (rule.field) {
            SmartRuleField.TAG -> {
                val lowerTarget = rawValue.lowercase()
                when (rule.operator) {
                    SmartRuleOperator.EQUALS -> tagNames.any { it.equals(rawValue, ignoreCase = true) }
                    SmartRuleOperator.NOT_EQUALS -> tagNames.none { it.equals(rawValue, ignoreCase = true) }
                    else -> tagNames.any { it.lowercase().contains(lowerTarget) }
                }
            }
            SmartRuleField.ARTIST -> matchText(track.artist, rawValue, rule.operator)
            SmartRuleField.ALBUM -> matchText(track.album, rawValue, rule.operator)
            SmartRuleField.GENRE -> {
                if (track.genre.isBlank()) {
                    rule.operator == SmartRuleOperator.NOT_EQUALS
                } else {
                    matchText(track.genre, rawValue, rule.operator)
                }
            }
            SmartRuleField.YEAR -> {
                val target = rawValue.toLongOrNull() ?: return false
                if (track.year <= 0) return false
                matchNumber(track.year.toLong(), target, rule.operator)
            }
            SmartRuleField.DURATION_SEC -> {
                val target = rawValue.toLongOrNull() ?: return false
                matchNumber(track.durationMs / 1000L, target, rule.operator)
            }
            SmartRuleField.DAYS_SINCE_ADDED -> {
                val target = rawValue.toLongOrNull() ?: return false
                val addedMs = track.dateAddedSec * 1000L
                if (addedMs <= 0L) return false
                val days = ((nowMs - addedMs).coerceAtLeast(0L)) / MS_PER_DAY
                matchNumber(days, target, rule.operator)
            }
            SmartRuleField.DAYS_SINCE_PLAYED -> {
                val target = rawValue.toLongOrNull() ?: return false
                val lastPlayed = stats?.lastPlayedAt ?: 0L
                if (lastPlayed <= 0L) {
                    // Never played counts as very long ago for >=, not for <=
                    rule.operator == SmartRuleOperator.GREATER_OR_EQUAL
                } else {
                    val days = ((nowMs - lastPlayed).coerceAtLeast(0L)) / MS_PER_DAY
                    matchNumber(days, target, rule.operator)
                }
            }
            SmartRuleField.PLAY_COUNT -> {
                val target = rawValue.toLongOrNull() ?: return false
                val count = (stats?.playCount ?: 0).toLong()
                matchNumber(count, target, rule.operator)
            }
        }
    }

    private fun matchText(actual: String, target: String, operator: SmartRuleOperator): Boolean {
        val a = actual.trim().lowercase()
        val t = target.trim().lowercase()
        return when (operator) {
            SmartRuleOperator.EQUALS -> a == t
            SmartRuleOperator.NOT_EQUALS -> a != t
            SmartRuleOperator.CONTAINS -> a.contains(t)
            SmartRuleOperator.GREATER_OR_EQUAL -> a.contains(t)
            SmartRuleOperator.LESS_OR_EQUAL -> !a.contains(t)
        }
    }

    private fun matchNumber(actual: Long, target: Long, operator: SmartRuleOperator): Boolean {
        return when (operator) {
            SmartRuleOperator.EQUALS -> actual == target
            SmartRuleOperator.NOT_EQUALS -> actual != target
            SmartRuleOperator.GREATER_OR_EQUAL -> actual >= target
            SmartRuleOperator.LESS_OR_EQUAL -> actual <= target
            SmartRuleOperator.CONTAINS -> actual == target
        }
    }

    fun serializeRules(rules: List<SmartRule>): String {
        val arr = JSONArray()
        rules.forEach { rule ->
            val obj = JSONObject()
            obj.put("field", rule.field.name)
            obj.put("operator", rule.operator.name)
            obj.put("value", rule.value)
            arr.put(obj)
        }
        return arr.toString()
    }

    fun deserializeRules(rawJson: String): List<SmartRule> {
        if (rawJson.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(rawJson)
            val result = mutableListOf<SmartRule>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val field = runCatching {
                    SmartRuleField.valueOf(obj.optString("field"))
                }.getOrNull() ?: continue
                val op = runCatching {
                    SmartRuleOperator.valueOf(obj.optString("operator"))
                }.getOrDefault(
                    if (field.isNumeric) SmartRuleOperator.GREATER_OR_EQUAL else SmartRuleOperator.CONTAINS
                )
                val value = obj.optString("value", "")
                result.add(SmartRule(field = field, operator = op, value = value))
            }
            result
        }.getOrDefault(emptyList())
    }
}
