package com.owlquill.spellbookgrammar.data

import android.content.Context
import com.owlquill.spellbookgrammar.model.House
import com.owlquill.spellbookgrammar.model.UserProfile
import org.json.JSONArray
import org.json.JSONObject

class UserStorage(context: Context) {

    private val prefs = context.getSharedPreferences("spellbook_grammar_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_USER = "current_user"
        private const val KEY_HOUSE_POINTS = "house_cup_points"
    }

    fun loadUser(): UserProfile? {
        val raw = prefs.getString(KEY_USER, null) ?: return null
        return try {
            val json = JSONObject(raw)
            val lecturesArray = json.optJSONArray("completedLectures") ?: JSONArray()
            val lectures = buildSet {
                for (i in 0 until lecturesArray.length()) {
                    add(lecturesArray.getString(i))
                }
            }
            val scoresObj = json.optJSONObject("quizScores") ?: JSONObject()
            val scores = buildMap {
                scoresObj.keys().forEach { key ->
                    put(key, scoresObj.getInt(key))
                }
            }
            UserProfile(
                name = json.getString("name"),
                email = json.getString("email"),
                house = House.fromId(json.getString("houseId")),
                xp = json.optInt("xp", 0),
                completedLectureIds = lectures,
                quizScores = scores,
                completedGames = json.optJSONArray("completedGames")?.let { array ->
                    (0 until array.length()).map { array.getString(it) }.toSet()
                } ?: emptySet(),
                completedChapters = json.optJSONArray("completedChapters")?.let { array ->
                    (0 until array.length()).map { array.getString(it) }.toSet()
                } ?: emptySet(),
                storySound = json.optBoolean("storySound", true)
            )
        } catch (_: Exception) {
            null
        }
    }

    fun saveUser(user: UserProfile) {
        val json = JSONObject().apply {
            put("name", user.name)
            put("email", user.email)
            put("houseId", user.house.id)
            put("xp", user.xp)
            put("completedLectures", JSONArray(user.completedLectureIds.toList()))
            val scoresObj = JSONObject()
            user.quizScores.forEach { (k, v) -> scoresObj.put(k, v) }
            put("quizScores", scoresObj)
            put("completedGames", JSONArray(user.completedGames.toList()))
            put("completedChapters", JSONArray(user.completedChapters.toList()))
            put("storySound", user.storySound)
        }
        prefs.edit().putString(KEY_USER, json.toString()).apply()
    }

    fun clearUser() {
        prefs.edit().remove(KEY_USER).apply()
    }

    fun loadHousePoints(): Map<House, Int> {
        val defaults = mapOf(
            House.CRIMSON_LIONS to 140,
            House.EMERALD_SERPENTS to 135,
            House.SAPPHIRE_EAGLES to 150,
            House.AMBER_BADGERS to 130
        )
        val raw = prefs.getString(KEY_HOUSE_POINTS, null) ?: return defaults
        return try {
            val json = JSONObject(raw)
            House.entries.associateWith { house ->
                json.optInt(house.id, defaults[house] ?: 100)
            }
        } catch (_: Exception) {
            defaults
        }
    }

    fun addHousePoints(house: House, points: Int): Map<House, Int> {
        val updated = loadHousePoints().toMutableMap()
        updated[house] = (updated[house] ?: 0) + points
        val json = JSONObject()
        updated.forEach { (h, p) -> json.put(h.id, p) }
        prefs.edit().putString(KEY_HOUSE_POINTS, json.toString()).apply()
        return updated
    }
}
