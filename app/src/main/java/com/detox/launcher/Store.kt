package com.detox.launcher

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Schedule(val days: String, val start: String, val durationMin: Int, val enabled: Boolean = true)
data class Profile(val name: String, val apps: MutableSet<String> = mutableSetOf(), val schedules: MutableList<Schedule> = mutableListOf())

object Store {
    private fun prefs(c: Context) = c.getSharedPreferences("detox", Context.MODE_PRIVATE)

    fun profiles(c: Context): MutableList<Profile> {
        val raw = prefs(c).getString("profiles", null) ?: return defaultProfiles().also { saveProfiles(c, it) }
        val arr = JSONArray(raw); val out = mutableListOf<Profile>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val apps = mutableSetOf<String>(); val a = o.optJSONArray("apps") ?: JSONArray()
            for (j in 0 until a.length()) apps.add(a.getString(j))
            val scheds = mutableListOf<Schedule>(); val s = o.optJSONArray("schedules") ?: JSONArray()
            for (j in 0 until s.length()) { val x = s.getJSONObject(j)
                scheds.add(Schedule(x.optString("days"), x.optString("start"), x.optInt("durationMin", 60), x.optBoolean("enabled", true))) }
            out.add(Profile(o.getString("name"), apps, scheds))
        }
        return out
    }
    fun saveProfiles(c: Context, list: List<Profile>) {
        val arr = JSONArray()
        list.forEach { p ->
            val o = JSONObject().put("name", p.name)
                .put("apps", JSONArray(p.apps.toList()))
            val s = JSONArray(); p.schedules.forEach { s.put(JSONObject().put("days", it.days).put("start", it.start).put("durationMin", it.durationMin).put("enabled", it.enabled)) }
            o.put("schedules", s); arr.put(o)
        }
        prefs(c).edit().putString("profiles", arr.toString()).apply()
    }
    private fun defaultProfiles() = mutableListOf(
        Profile("concentração", schedules = mutableListOf(Schedule("Todos os dias", "07:00", 240), Schedule("Todos os dias", "18:00", 480))),
        Profile("dormir", schedules = mutableListOf(Schedule("Todos os dias", "22:30", 420))),
        Profile("Estudos", schedules = mutableListOf(Schedule("Seg Qua Sex Dom", "10:00", 60))),
        Profile("documentário/filmes"),
        Profile("concentração²")
    )
    // Sessão ativa
    fun startDetox(c: Context, profile: String, minutes: Int, strict: Boolean) {
        prefs(c).edit().putString("activeProfile", profile)
            .putLong("activeUntil", System.currentTimeMillis() + minutes * 60_000L)
            .putBoolean("activeStrict", strict).apply()
    }
    fun stopDetox(c: Context) { prefs(c).edit().remove("activeProfile").remove("activeUntil").putBoolean("activeStrict", false).apply() }
    fun activeProfile(c: Context): String? {
        val until = prefs(c).getLong("activeUntil", 0)
        if (System.currentTimeMillis() > until) return null
        return prefs(c).getString("activeProfile", null)
    }
    fun activeUntil(c: Context) = prefs(c).getLong("activeUntil", 0)
    fun activeStrict(c: Context) = prefs(c).getBoolean("activeStrict", false) && activeProfile(c) != null
    fun allowedPackages(c: Context): Set<String> {
        val name = activeProfile(c) ?: return emptySet()
        return profiles(c).firstOrNull { it.name == name }?.apps ?: emptySet()
    }
    // Preferências simples (personalização + rigoroso)
    fun getBool(c: Context, k: String, def: Boolean) = prefs(c).getBoolean(k, def)
    fun putBool(c: Context, k: String, v: Boolean) { prefs(c).edit().putBoolean(k, v).apply() }
    fun getInt(c: Context, k: String, def: Int) = prefs(c).getInt(k, def)
    fun putInt(c: Context, k: String, v: Int) { prefs(c).edit().putInt(k, v).apply() }
    fun getStr(c: Context, k: String, def: String) = prefs(c).getString(k, def) ?: def
    fun putStr(c: Context, k: String, v: String) { prefs(c).edit().putString(k, v).apply() }
}
