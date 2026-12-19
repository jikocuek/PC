package com.example.save

import android.content.Context
import com.example.model.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SaveManager(private val context: Context) {

    private val autosaveFile: File get() = File(context.filesDir, "warnet_autosave.json")
    private fun slotFile(index: Int): File = File(context.filesDir, "warnet_slot_$index.json")

    fun hasAutosave(): Boolean = autosaveFile.exists()

    fun getSlotMetas(): List<SaveSlotMeta> {
        val list = ArrayList<SaveSlotMeta>()
        for (i in 1..3) {
            val f = slotFile(i)
            if (f.exists()) {
                try {
                    val json = JSONObject(f.readText())
                    list.add(
                        SaveSlotMeta(
                            slotIndex = i,
                            label = "Slot Manual $i",
                            exists = true,
                            day = json.optInt("day", 1),
                            gold = json.optInt("gold", 0),
                            reputation = json.optInt("reputation", 0),
                            savedAtText = json.optString("savedAt", "")
                        )
                    )
                } catch (_: Exception) {
                    list.add(SaveSlotMeta(i, "Slot Manual $i", false))
                }
            } else {
                list.add(SaveSlotMeta(i, "Slot Manual $i", false))
            }
        }
        return list
    }

    fun saveAutosave(state: GameUiState): Boolean = writeToFile(autosaveFile, state)
    fun saveSlot(slotIndex: Int, state: GameUiState): Boolean = writeToFile(slotFile(slotIndex), state)

    fun loadAutosave(fallback: GameUiState): GameUiState? = readFromFile(autosaveFile, fallback)
    fun loadSlot(slotIndex: Int, fallback: GameUiState): GameUiState? = readFromFile(slotFile(slotIndex), fallback)

    private fun writeToFile(file: File, s: GameUiState): Boolean {
        return try {
            val root = JSONObject().apply {
                put("version", 1)
                put("savedAt", SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date()))
                put("gold", s.gold)
                put("dailyIncome", s.dailyIncome)
                put("dailyExpenses", s.dailyExpenses)
                put("totalCustomersServed", s.totalCustomersServed)
                put("todayCustomers", s.todayCustomers)
                put("reputation", s.reputation)
                put("cleanliness", s.cleanliness.toDouble())
                put("trashCount", s.trashCount)
                put("electricityPaid", s.electricityPaid)
                put("internetPaid", s.internetPaid)
                put("electricityOn", s.electricityOn)
                put("internetOn", s.internetOn)
                put("electricityBill", s.electricityBill)
                put("internetBill", s.internetBill)
                put("day", s.day)
                put("timeOfDayHours", s.timeOfDayHours.toDouble())
                put("weather", s.weather.name)
                put("currentChapter", s.currentChapter)
                put("globalRateMultiplier", s.globalRateMultiplier.toDouble())
                put("cameraMode", s.cameraMode.name)

                put("player", JSONObject().apply {
                    put("x", s.player.x.toDouble())
                    put("y", s.player.y.toDouble())
                    put("z", s.player.z.toDouble())
                    put("yawDeg", s.player.yawDeg.toDouble())
                    put("pitchDeg", s.player.pitchDeg.toDouble())
                })

                put("computers", JSONArray().apply {
                    s.computers.forEach { c ->
                        put(JSONObject().apply {
                            put("id", c.id)
                            put("installed", c.installed)
                            put("tier", c.tier.name)
                            put("condition", c.condition.toDouble())
                            put("hourlyRate", c.hourlyRate)
                            put("isOn", c.isOn)
                            put("isBroken", c.isBroken)
                            put("totalEarned", c.totalEarned)
                        })
                    }
                })

                put("furniture", JSONArray().apply {
                    s.furniture.forEach { f ->
                        put(JSONObject().apply {
                            put("id", f.id)
                            put("type", f.type.name)
                            put("x", f.x.toDouble())
                            put("z", f.z.toDouble())
                            put("rotationDeg", f.rotationDeg.toDouble())
                            put("placed", f.placed)
                        })
                    }
                })

                put("inventoryFurniture", JSONArray().apply {
                    s.inventoryFurniture.forEach { put(it.name) }
                })

                put("staff", JSONArray().apply {
                    s.staff.forEach { st ->
                        put(JSONObject().apply {
                            put("id", st.id)
                            put("name", st.name)
                            put("role", st.role.name)
                            put("efficiency", st.efficiency.toDouble())
                            put("active", st.active)
                            put("x", st.x.toDouble())
                            put("z", st.z.toDouble())
                        })
                    }
                })

                put("quests", JSONArray().apply {
                    s.quests.forEach { q ->
                        put(JSONObject().apply {
                            put("id", q.id)
                            put("progress", q.progress)
                            put("completed", q.completed)
                            put("claimed", q.claimed)
                        })
                    }
                })

                put("settings", JSONObject().apply {
                    put("musicVolume", s.settings.musicVolume.toDouble())
                    put("sfxVolume", s.settings.sfxVolume.toDouble())
                    put("lookSensitivity", s.settings.lookSensitivity.toDouble())
                    put("fogEnabled", s.settings.fogEnabled)
                    put("bloomGlowEnabled", s.settings.bloomGlowEnabled)
                    put("dynamicLightingEnabled", s.settings.dynamicLightingEnabled)
                    put("showTouchControls", s.settings.showTouchControls)
                    put("highQualityShadows", s.settings.highQualityShadows)
                })
            }
            file.writeText(root.toString(2))
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun readFromFile(file: File, base: GameUiState): GameUiState? {
        if (!file.exists()) return null
        return try {
            val j = JSONObject(file.readText())
            val pObj = j.optJSONObject("player")
            val player = if (pObj != null) {
                PlayerState(
                    x = pObj.optDouble("x", 0.0).toFloat(),
                    y = pObj.optDouble("y", 0.0).toFloat(),
                    z = pObj.optDouble("z", 2.8).toFloat(),
                    yawDeg = pObj.optDouble("yawDeg", 180.0).toFloat(),
                    pitchDeg = pObj.optDouble("pitchDeg", -10.0).toFloat()
                )
            } else base.player

            val compArr = j.optJSONArray("computers")
            val comps = base.computers.map { slot ->
                var match: JSONObject? = null
                if (compArr != null) {
                    for (i in 0 until compArr.length()) {
                        val o = compArr.getJSONObject(i)
                        if (o.optInt("id") == slot.id) { match = o; break }
                    }
                }
                if (match != null) {
                    slot.copy(
                        installed = match.optBoolean("installed", slot.installed),
                        tier = runCatching { PcTier.valueOf(match.optString("tier")) }.getOrDefault(slot.tier),
                        condition = match.optDouble("condition", slot.condition.toDouble()).toFloat(),
                        hourlyRate = match.optInt("hourlyRate", slot.hourlyRate),
                        isOn = match.optBoolean("isOn", slot.isOn),
                        isBroken = match.optBoolean("isBroken", slot.isBroken),
                        occupiedByNpcId = null,
                        totalEarned = match.optInt("totalEarned", slot.totalEarned)
                    )
                } else slot
            }

            val furnArr = j.optJSONArray("furniture")
            val furns = if (furnArr != null) {
                (0 until furnArr.length()).mapNotNull { i ->
                    val o = furnArr.getJSONObject(i)
                    runCatching {
                        FurnitureItem(
                            id = o.getInt("id"),
                            type = FurnitureType.valueOf(o.getString("type")),
                            x = o.getDouble("x").toFloat(),
                            z = o.getDouble("z").toFloat(),
                            rotationDeg = o.optDouble("rotationDeg", 0.0).toFloat(),
                            placed = o.optBoolean("placed", true)
                        )
                    }.getOrNull()
                }
            } else base.furniture

            val invArr = j.optJSONArray("inventoryFurniture")
            val inv = if (invArr != null) {
                (0 until invArr.length()).mapNotNull { i ->
                    runCatching { FurnitureType.valueOf(invArr.getString(i)) }.getOrNull()
                }
            } else emptyList()

            val staffArr = j.optJSONArray("staff")
            val staff = if (staffArr != null) {
                (0 until staffArr.length()).mapNotNull { i ->
                    val o = staffArr.getJSONObject(i)
                    runCatching {
                        StaffMember(
                            id = o.getInt("id"),
                            name = o.getString("name"),
                            role = StaffRole.valueOf(o.getString("role")),
                            efficiency = o.optDouble("efficiency", 1.0).toFloat(),
                            active = o.optBoolean("active", true),
                            x = o.optDouble("x", 0.0).toFloat(),
                            z = o.optDouble("z", 0.0).toFloat()
                        )
                    }.getOrNull()
                }
            } else emptyList()

            val questArr = j.optJSONArray("quests")
            val quests = base.quests.map { q ->
                var match: JSONObject? = null
                if (questArr != null) {
                    for (i in 0 until questArr.length()) {
                        val o = questArr.getJSONObject(i)
                        if (o.optString("id") == q.id) { match = o; break }
                    }
                }
                if (match != null) {
                    q.copy(
                        progress = match.optInt("progress", q.progress),
                        completed = match.optBoolean("completed", q.completed),
                        claimed = match.optBoolean("claimed", q.claimed)
                    )
                } else q
            }

            val stObj = j.optJSONObject("settings")
            val settings = if (stObj != null) {
                GameSettings(
                    musicVolume = stObj.optDouble("musicVolume", 0.45).toFloat(),
                    sfxVolume = stObj.optDouble("sfxVolume", 0.75).toFloat(),
                    lookSensitivity = stObj.optDouble("lookSensitivity", 0.25).toFloat(),
                    fogEnabled = stObj.optBoolean("fogEnabled", true),
                    bloomGlowEnabled = stObj.optBoolean("bloomGlowEnabled", true),
                    dynamicLightingEnabled = stObj.optBoolean("dynamicLightingEnabled", true),
                    showTouchControls = stObj.optBoolean("showTouchControls", true),
                    highQualityShadows = stObj.optBoolean("highQualityShadows", true)
                )
            } else base.settings

            base.copy(
                gold = j.optInt("gold", base.gold),
                dailyIncome = j.optInt("dailyIncome", 0),
                dailyExpenses = j.optInt("dailyExpenses", 0),
                totalCustomersServed = j.optInt("totalCustomersServed", 0),
                todayCustomers = j.optInt("todayCustomers", 0),
                reputation = j.optInt("reputation", 12),
                cleanliness = j.optDouble("cleanliness", 94.0).toFloat(),
                trashCount = j.optInt("trashCount", 1),
                electricityPaid = j.optBoolean("electricityPaid", true),
                internetPaid = j.optBoolean("internetPaid", true),
                electricityOn = j.optBoolean("electricityOn", true),
                internetOn = j.optBoolean("internetOn", true),
                electricityBill = j.optInt("electricityBill", 45_000),
                internetBill = j.optInt("internetBill", 65_000),
                day = j.optInt("day", 1),
                timeOfDayHours = j.optDouble("timeOfDayHours", 17.5).toFloat(),
                weather = runCatching { WeatherType.valueOf(j.optString("weather")) }.getOrDefault(WeatherType.CLEAR),
                currentChapter = j.optInt("currentChapter", 1),
                globalRateMultiplier = j.optDouble("globalRateMultiplier", 1.0).toFloat(),
                cameraMode = runCatching { CameraMode.valueOf(j.optString("cameraMode")) }.getOrDefault(CameraMode.THIRD_PERSON),
                player = player,
                computers = comps,
                furniture = furns,
                inventoryFurniture = inv,
                staff = staff,
                quests = quests,
                settings = settings,
                npcs = emptyList()
            )
        } catch (_: Exception) {
            null
        }
    }
}
