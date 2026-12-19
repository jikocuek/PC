package com.example.core

import com.example.audio.WarnetAudioEngine
import com.example.graphics.VecMath
import com.example.model.*
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.random.Random

class GameEngine(private val audio: WarnetAudioEngine) {

    @Volatile var state: GameUiState = createInitialState()
        private set

    private var nextNpcId = 1
    private var nextFurnId = 10
    private var nextStaffId = 1
    private var nextNotifId = 1L
    private var npcSpawnTimer = 2.0f
    private var stepSoundTimer = 0f
    private var eventTimer = 55f
    private var autosaveTimer = 35f

    var onRequestAutosave: ((GameUiState) -> Unit)? = null

    fun createInitialState(): GameUiState {
        val vehicles = listOf(
            TrafficVehicle(1, true, -24f, 9.4f, 1f, 7.5f, 0xFF00E5FFL),
            TrafficVehicle(2, false, -6f, 9.6f, 1f, 9.2f, 0xFFFF2E93L),
            TrafficVehicle(3, false, 18f, 11.7f, -1f, 8.8f, 0xFFFFB300L),
            TrafficVehicle(4, true, 4f, 11.8f, -1f, 6.8f, 0xFFECEFF1L)
        )
        return GameUiState(
            computers = CatalogData.initialComputers,
            furniture = CatalogData.initialFurniture,
            quests = CatalogData.initialQuests,
            vehicles = vehicles,
            timeOfDayHours = 17.8f
        )
    }

    fun resetNewGame(keepSettings: GameSettings = state.settings) {
        nextNpcId = 1
        nextFurnId = 10
        nextStaffId = 1
        npcSpawnTimer = 1.6f
        state = createInitialState().copy(
            screen = ScreenRoute.PLAYING,
            settings = keepSettings,
            activeDialogue = DialogueState(
                speaker = "Pak RT",
                message = CatalogData.chapters.first().introDialogue,
                badge = "Chapter 1"
            )
        )
        pushNotif("Selamat datang di WARNET LIFE! Layani pelanggan pertamamu.", 0xFF00E5FFL)
        audio.playDoor()
    }

    fun loadGameState(loaded: GameUiState) {
        state = loaded.copy(screen = ScreenRoute.PLAYING, activePanel = PanelTab.NONE)
        audio.musicVolume = loaded.settings.musicVolume
        audio.sfxVolume = loaded.settings.sfxVolume
        audio.isRaining = loaded.weather == WeatherType.RAIN
        pushNotif("Progres JSON berhasil dimuat (Hari ${loaded.day}).", 0xFF00E676L)
    }

    fun updateState(transform: (GameUiState) -> GameUiState) {
        state = transform(state)
    }

    fun tick(dtRaw: Float, moveX: Float, moveY: Float, sprinting: Boolean) {
        val dt = dtRaw.coerceIn(0f, 0.05f)
        if (state.screen != ScreenRoute.PLAYING) {
            // Keep gentle traffic & time alive on menu background if visible
            tickVehicles(dt)
            return
        }
        if (state.activePanel != PanelTab.NONE && state.activePanel != PanelTab.DEBUG) {
            return
        }

        var s = state
        // Advance day/night clock (~1 in-game hour per 32 real seconds)
        var newTime = s.timeOfDayHours + dt * (1f / 32f)
        var newDay = s.day
        var gold = s.gold
        var dailyInc = s.dailyIncome
        var dailyExp = s.dailyExpenses
        var todayCust = s.todayCustomers
        var elecPaid = s.electricityPaid
        var netPaid = s.internetPaid
        var elecBill = s.electricityBill
        var netBill = s.internetBill

        if (newTime >= 24f) {
            newTime -= 24f
            newDay += 1
            todayCust = 0
            // Pay daily staff salaries automatically
            val salaries = s.staff.filter { it.active }.sumOf { it.role.dailySalary }
            if (salaries > 0) {
                gold = (gold - salaries).coerceAtLeast(0)
                dailyExp += salaries
                pushNotif("Gaji pegawai hari ke-$newDay dibayar: ${CatalogData.formatRupiah(salaries)}", 0xFFFFB300L)
            }
            // Generate new bills every morning
            val installedCount = s.computers.count { it.installed }
            elecBill = 30_000 + installedCount * 15_000
            netBill = 55_000 + (if (s.furniture.any { it.type == FurnitureType.ROUTER_PRO }) 20_000 else 0)
            elecPaid = false
            netPaid = false
            dailyInc = 0
            dailyExp = salaries
            pushNotif("Hari ke-$newDay dimulai! Tagihan listrik & internet tersedia.", 0xFF00E5FFL)
        }

        // Player movement + collision
        val p = movePlayer(s.player, moveX, moveY, sprinting, dt)
        val zone = detectPlayerZone(p.x, p.z)

        // Update moving traffic
        val vehicles = moveVehicles(s.vehicles, dt)

        // Staff passive automation
        var comps = s.computers
        var trash = s.trashCount
        var clean = s.cleanliness
        var rep = s.reputation
        val hasOb = s.staff.any { it.active && it.role == StaffRole.OB }
        val hasTech = s.staff.any { it.active && it.role == StaffRole.TEKNISI }
        val hasKasir = s.staff.any { it.active && it.role == StaffRole.KASIR }
        val hasSatpam = s.staff.any { it.active && it.role == StaffRole.SATPAM }

        if (hasOb && (trash > 0 || clean < 99f) && Random.nextFloat() < dt * 0.25f) {
            if (trash > 0) trash -= 1
            clean = (clean + 6f).coerceAtMost(100f)
        }
        if (hasTech && comps.any { it.isBroken } && Random.nextFloat() < dt * 0.16f) {
            val idx = comps.indexOfFirst { it.isBroken }
            if (idx >= 0) {
                val fixed = comps[idx].copy(isBroken = false, condition = comps[idx].tier.maxCondition * 0.9f)
                comps = comps.toMutableList().also { it[idx] = fixed }
                pushNotif("Teknisi memperbaiki ${fixed.label} otomatis!", 0xFFFF2E93L)
            }
        }
        if (hasSatpam && newTime >= 20f && Random.nextFloat() < dt * 0.02f) {
            rep += 1
        }

        // Trash slows cleanliness drop if big trash bin exists
        val hasBigBin = s.furniture.any { it.type == FurnitureType.TEMPAT_SAMPAH }
        val dirtyRate = if (hasBigBin) 0.06f else 0.14f
        clean = (clean - trash * dirtyRate * dt).coerceIn(10f, 100f)

        // Spawn customers periodically
        npcSpawnTimer -= dt
        val installedCount = comps.count { it.installed && it.isOn && !it.isBroken }
        val maxNpcs = (installedCount + 2).coerceIn(2, 10)
        var npcs = s.npcs
        if (npcSpawnTimer <= 0f && npcs.size < maxNpcs && s.electricityOn && s.internetOn) {
            val demandFactor = (1.5f / s.globalRateMultiplier.coerceAtLeast(0.5f)).coerceIn(0.45f, 1.8f)
            val repFactor = (1f + s.reputation / 45f).coerceIn(1f, 2.2f)
            npcSpawnTimer = (Random.nextFloat() * 4.5f + 4.0f) / (demandFactor * repFactor)
            npcs = npcs + spawnNpc()
        }

        // Update NPC AI State Machine
        val npcResult = updateNpcs(
            npcs = npcs,
            computers = comps,
            state = s.copy(gold = gold, cleanliness = clean, trashCount = trash, reputation = rep),
            dt = dt,
            hasKasir = hasKasir
        )
        npcs = npcResult.npcs
        comps = npcResult.computers
        gold = npcResult.gold
        dailyInc += npcResult.earnedNow
        trash = npcResult.trashCount
        clean = npcResult.cleanliness
        rep = npcResult.reputation
        val servedNow = npcResult.servedNow
        todayCust += servedNow

        // Mystery / Weather event timer
        var weather = s.weather
        var mysteryBanner = s.mysteryEventBanner
        eventTimer -= dt
        if (eventTimer <= 0f) {
            eventTimer = 60f + Random.nextFloat() * 45f
            if (Random.nextFloat() < 0.45f) {
                weather = if (weather == WeatherType.CLEAR) WeatherType.RAIN else WeatherType.CLEAR
                audio.isRaining = weather == WeatherType.RAIN
                mysteryBanner = if (weather == WeatherType.RAIN) {
                    "Hujan turun! Pelanggan berteduh & bonus suasana +10%."
                } else null
                pushNotif(
                    if (weather == WeatherType.RAIN) "Cuaca berubah menjadi Hujan!" else "Cuaca kembali Cerah.",
                    0xFF00E5FFL
                )
            } else if (Random.nextFloat() < 0.4f && comps.any { it.installed && !it.isBroken }) {
                val bonus = 65_000
                gold += bonus
                dailyInc += bonus
                mysteryBanner = "Event Viral! Anak sekolah ramai-ramai mampir (+${CatalogData.formatRupiah(bonus)})."
                pushNotif(mysteryBanner, 0xFF00E676L)
                audio.playCash()
            }
        }

        // Update quest progress
        val totalServed = s.totalCustomersServed + servedNow
        val quests = evaluateQuests(
            s.quests,
            totalServed = totalServed,
            todayServed = todayCust,
            installedCount = comps.count { it.installed },
            furnitureCount = s.furniture.size,
            reputation = rep,
            staffCount = s.staff.size,
            hasRgbOrPro = comps.any { it.installed && (it.tier == PcTier.GAMING_RGB || it.tier == PcTier.ESPORTS_PRO) },
            cleanliness = clean,
            servedInRain = servedNow > 0 && weather == WeatherType.RAIN
        )

        // Update chapter progression
        val chapter = computeCurrentChapter(quests)

        // Nearest interaction prompt
        val prompt = findInteractionPrompt(p, comps, trash, elecPaid, netPaid)

        // Trim old notifications
        val nowMs = System.currentTimeMillis()
        val notifs = s.notifications.filter { nowMs - it.timestampMs < 6500L }.takeLast(4)

        state = s.copy(
            player = p,
            playerZone = zone,
            vehicles = vehicles,
            npcs = npcs,
            computers = comps,
            gold = gold,
            dailyIncome = dailyInc,
            dailyExpenses = dailyExp,
            totalCustomersServed = totalServed,
            todayCustomers = todayCust,
            reputation = rep.coerceAtLeast(0),
            cleanliness = clean,
            trashCount = trash,
            electricityPaid = elecPaid,
            internetPaid = netPaid,
            electricityBill = elecBill,
            internetBill = netBill,
            timeOfDayHours = newTime,
            day = newDay,
            weather = weather,
            mysteryEventBanner = mysteryBanner,
            quests = quests,
            currentChapter = chapter,
            interactPrompt = prompt,
            notifications = notifs
        )

        autosaveTimer -= dt
        if (autosaveTimer <= 0f) {
            autosaveTimer = 35f
            onRequestAutosave?.invoke(state)
        }
    }

    private fun tickVehicles(dt: Float) {
        state = state.copy(vehicles = moveVehicles(state.vehicles, dt))
    }

    private fun moveVehicles(list: List<TrafficVehicle>, dt: Float): List<TrafficVehicle> {
        return list.map { v ->
            var nx = v.x + v.dir * v.speed * dt
            if (nx > 34f) nx = -34f
            if (nx < -34f) nx = 34f
            v.copy(x = nx)
        }
    }

    private fun movePlayer(p: PlayerState, moveX: Float, moveY: Float, sprinting: Boolean, dt: Float): PlayerState {
        val mag = hypot(moveX, moveY)
        var nx = p.x
        var nz = p.z
        var walkPhase = p.walkPhase
        val speed = if (sprinting) 5.6f else 3.6f

        if (mag > 0.08f) {
            val (fx, fz) = VecMath.forwardXZ(p.yawDeg)
            val (rx, rz) = VecMath.rightXZ(p.yawDeg)
            // moveY > 0 is forward, moveX > 0 is right
            val dx = (fx * moveY + rx * moveX) * speed * dt
            val dz = (fz * moveY + rz * moveX) * speed * dt

            if (!collidesWorld(nx + dx, nz)) nx += dx
            if (!collidesWorld(nx, nz + dz)) nz += dz
            walkPhase += dt * (if (sprinting) 14f else 9.5f)
            stepSoundTimer -= dt
            if (stepSoundTimer <= 0f && p.grounded) {
                stepSoundTimer = if (sprinting) 0.28f else 0.44f
                audio.playFootstep()
            }
        }

        // Gravity & jump
        var ny = p.y
        var vy = p.vy
        var grounded = p.grounded
        if (!grounded || vy != 0f) {
            vy -= 18f * dt
            ny += vy * dt
            if (ny <= 0f) {
                ny = 0f
                vy = 0f
                grounded = true
            }
        }

        return p.copy(
            x = nx.coerceIn(-21f, 21f),
            y = ny,
            z = nz.coerceIn(-4.8f, 21f),
            vy = vy,
            grounded = grounded,
            sprinting = sprinting && mag > 0.08f,
            walkPhase = walkPhase
        )
    }

    private fun collidesWorld(x: Float, z: Float): Boolean {
        val r = 0.35f
        // Warnet back, left, right walls
        if (x in -6.5f..6.5f && z in -5.8f..-5.2f) return true
        if (z in -5.6f..4.75f && (x in -6.4f..-5.7f || x in 5.7f..6.4f)) return true
        // Front wall left/right of open doorway (-1.3..1.3 is open)
        if (z in 4.35f..4.85f && (x < -1.2f || x > 1.2f) && x in -6.4f..6.4f) return true
        // Kasir counter
        if (x in (-5.1f - r)..(-2.45f + r) && z in (2.35f - r)..(3.35f + r)) return true
        // Two desk rows
        if (z in (-4.2f - r)..(-3.4f + r) && (x in -5.0f..-1.4f || x in 1.4f..5.0f)) return true
        if (z in (-0.7f - r)..(0.1f + r) && (x in -5.0f..-1.4f || x in 1.4f..5.0f)) return true
        // Exterior neighbor walls
        if (x in -16.2f..-8.8f && z in -2.8f..3.8f) return true // Warkop
        if (x in 8.8f..20.4f && z in -6.6f..1.8f) return true   // Sekolah
        return false
    }

    private fun detectPlayerZone(x: Float, z: Float): String {
        return when {
            x in -6.1f..6.1f && z in -5.6f..4.6f -> "Interior Warnet"
            x < -8.0f && z < 8.5f -> "Area Warkop Barokah"
            x > 8.0f && z < 8.5f -> "Halaman SMA Harapan Jaya"
            z in 8.0f..13.5f -> "Jalan Raya"
            z > 13.5f && x > 9f -> "Lapangan Basket"
            z > 13.5f && x < -6f -> "Gang Melati & Rumah Warga"
            z > 13.5f -> "Seberang Toko & Bengkel"
            else -> "Teras Depan Warnet"
        }
    }

    private fun spawnNpc(): NpcEntity {
        val type = NpcType.entries[Random.nextInt(NpcType.entries.size)]
        val fromLeft = Random.nextBoolean()
        val sx = if (fromLeft) -16f else 16f
        val sz = 6.3f + Random.nextFloat() * 0.9f
        val name = CatalogData.npcNames[Random.nextInt(CatalogData.npcNames.size)]
        return NpcEntity(
            id = nextNpcId++,
            name = name,
            type = type,
            state = NpcState.WALK_TO_WARNET,
            x = sx,
            y = 0f,
            z = sz,
            yawDeg = if (fromLeft) 90f else -90f,
            targetX = 0f,
            targetZ = 5.6f,
            playDurationSec = (type.sessionMinutes / 5f).coerceIn(9f, 24f),
            talkText = type.greeting
        )
    }

    private data class NpcTickResult(
        val npcs: List<NpcEntity>,
        val computers: List<ComputerSlot>,
        val gold: Int,
        val earnedNow: Int,
        val trashCount: Int,
        val cleanliness: Float,
        val reputation: Int,
        val servedNow: Int
    )

    private fun updateNpcs(
        npcs: List<NpcEntity>,
        computers: List<ComputerSlot>,
        state: GameUiState,
        dt: Float,
        hasKasir: Boolean
    ): NpcTickResult {
        val compList = computers.toMutableList()
        var gold = state.gold
        var earnedNow = 0
        var trash = state.trashCount
        var clean = state.cleanliness
        var rep = state.reputation
        var servedNow = 0
        val furnBonus = state.furniture.sumOf { it.type.incomeBonus.toDouble() }.toFloat()

        val updated = ArrayList<NpcEntity>(npcs.size)
        for (raw in npcs) {
            var n = raw
            when (n.state) {
                NpcState.SPAWN, NpcState.WALK_TO_WARNET -> {
                    n = moveToward(n, 0f, 5.4f, dt)
                    if (hypot(n.x - 0f, n.z - 5.4f) < 0.4f) {
                        n = n.copy(state = NpcState.ENTER_BUILDING)
                    }
                }
                NpcState.ENTER_BUILDING -> {
                    n = moveToward(n, 0f, 2.2f, dt)
                    if (hypot(n.x - 0f, n.z - 2.2f) < 0.45f) {
                        n = n.copy(state = NpcState.FIND_COMPUTER)
                    }
                }
                NpcState.FIND_COMPUTER -> {
                    val freeIdx = compList.indexOfFirst { it.installed && it.isOn && !it.isBroken && it.occupiedByNpcId == null }
                    if (freeIdx >= 0 && state.electricityOn && state.internetOn) {
                        val slot = compList[freeIdx]
                        val maxFairRate = slot.tier.suggestedRate * n.type.budgetMultiplier * 1.45f
                        if (slot.hourlyRate <= maxFairRate) {
                            compList[freeIdx] = slot.copy(occupiedByNpcId = n.id)
                            val dir = if (slot.facingYawDeg == 0f) 1f else -1f
                            val seatZ = slot.z + dir * 0.68f
                            n = n.copy(
                                state = NpcState.WALK_TO_SEAT,
                                assignedSlotId = slot.id,
                                targetX = slot.x,
                                targetZ = seatZ,
                                waypoints = listOf(0f to (if (slot.z < -2f) -2.0f else 1.8f))
                            )
                        } else {
                            n = n.copy(state = NpcState.REACT_ANGRY, stateTimer = 2.0f, talkText = "Mahal banget bang!")
                            rep = (rep - 1).coerceAtLeast(0)
                        }
                    } else {
                        val waitT = n.stateTimer + dt
                        if (waitT > 4.5f) {
                            n = n.copy(state = NpcState.REACT_ANGRY, stateTimer = 1.6f, talkText = "Penuh terus nih!")
                        } else {
                            n = n.copy(stateTimer = waitT)
                        }
                    }
                }
                NpcState.WALK_TO_SEAT -> {
                    val wp = n.waypoints.firstOrNull()
                    if (wp != null) {
                        n = moveToward(n, wp.first, wp.second, dt)
                        if (hypot(n.x - wp.first, n.z - wp.second) < 0.45f) {
                            n = n.copy(waypoints = n.waypoints.drop(1))
                        }
                    } else {
                        n = moveToward(n, n.targetX, n.targetZ, dt)
                        if (hypot(n.x - n.targetX, n.z - n.targetZ) < 0.25f) {
                            val slot = compList.firstOrNull { it.id == n.assignedSlotId }
                            val faceYaw = if (slot?.facingYawDeg == 0f) 180f else 0f
                            n = n.copy(state = NpcState.PLAY_COMPUTER, stateTimer = 0f, yawDeg = faceYaw)
                        }
                    }
                }
                NpcState.SIT -> {
                    n = n.copy(state = NpcState.PLAY_COMPUTER, stateTimer = 0f)
                }
                NpcState.PLAY_COMPUTER -> {
                    val t = n.stateTimer + dt
                    val idx = compList.indexOfFirst { it.id == n.assignedSlotId }
                    if (idx >= 0) {
                        val slot = compList[idx]
                        if (!state.electricityOn || !state.internetOn || slot.isBroken || !slot.isOn) {
                            compList[idx] = slot.copy(occupiedByNpcId = null)
                            n = n.copy(state = NpcState.REACT_ANGRY, stateTimer = 2.0f, talkText = "Yah mati! Rugi dah.", assignedSlotId = null)
                            rep = (rep - 1).coerceAtLeast(0)
                        } else {
                            val wear = dt * 0.42f * (if (state.weather == WeatherType.RAIN) 0.9f else 1f)
                            val newCond = (slot.condition - wear).coerceAtLeast(0f)
                            val broke = newCond <= 8f && Random.nextFloat() < 0.25f
                            compList[idx] = slot.copy(condition = newCond, isBroken = broke || slot.isBroken, currentSessionMinutes = t * 5f)
                            if (t >= n.playDurationSec) {
                                n = n.copy(state = NpcState.WALK_TO_PAY, stateTimer = 0f, targetX = -2.2f, targetZ = 2.8f)
                            } else {
                                n = n.copy(stateTimer = t)
                            }
                        }
                    } else {
                        n = n.copy(state = NpcState.LEAVE)
                    }
                }
                NpcState.WALK_TO_PAY -> {
                    n = moveToward(n, -2.2f, 2.8f, dt)
                    if (hypot(n.x - (-2.2f), n.z - 2.8f) < 0.6f) {
                        val idx = compList.indexOfFirst { it.id == n.assignedSlotId }
                        val baseFee = if (idx >= 0) {
                            val slot = compList[idx]
                            val fee = ((slot.hourlyRate * (n.type.sessionMinutes / 60f)) * n.type.budgetMultiplier).toInt()
                            compList[idx] = slot.copy(occupiedByNpcId = null, currentSessionMinutes = 0f, totalEarned = slot.totalEarned + fee)
                            fee
                        } else 10_000
                        val bonusMul = 1f + furnBonus + (if (hasKasir) 0.1f else 0f) + (if (clean > 85f) 0.1f else 0f) + (if (state.weather == WeatherType.RAIN) 0.1f else 0f)
                        val totalPay = (baseFee * bonusMul).toInt().coerceAtLeast(4_000)
                        gold += totalPay
                        earnedNow += totalPay
                        servedNow += 1
                        rep += 1
                        if (Random.nextFloat() < 0.35f) {
                            trash = (trash + 1).coerceAtMost(12)
                        }
                        audio.playCash()
                        pushNotif("${n.name} (${n.type.displayName}) bayar ${CatalogData.formatRupiah(totalPay)}", 0xFF00E676L)
                        n = n.copy(state = NpcState.REACT_HAPPY, stateTimer = 1.8f, assignedSlotId = null, talkText = "Mantap bang, next time balik lagi!")
                    }
                }
                NpcState.PAY, NpcState.REACT_HAPPY, NpcState.REACT_ANGRY -> {
                    val t = n.stateTimer - dt
                    if (t <= 0f) {
                        n = n.copy(state = NpcState.LEAVE, targetX = 0f, targetZ = 5.8f)
                    } else {
                        n = n.copy(stateTimer = t)
                    }
                }
                NpcState.LEAVE -> {
                    n = if (n.z < 5.3f) {
                        moveToward(n, 0f, 5.8f, dt)
                    } else {
                        moveToward(n, 18f, 6.8f, dt)
                    }
                    if (n.x > 16.5f) {
                        continue
                    }
                }
            }
            updated.add(n)
        }
        return NpcTickResult(updated, compList, gold, earnedNow, trash, clean, rep, servedNow)
    }

    private fun moveToward(n: NpcEntity, tx: Float, tz: Float, dt: Float): NpcEntity {
        val dx = tx - n.x
        val dz = tz - n.z
        val dist = hypot(dx, dz)
        if (dist < 0.05f) return n
        val step = (n.type.speed * dt).coerceAtMost(dist)
        val yaw = (atan2(dx.toDouble(), dz.toDouble()) * 180.0 / Math.PI).toFloat()
        return n.copy(
            x = n.x + (dx / dist) * step,
            z = n.z + (dz / dist) * step,
            yawDeg = yaw,
            walkPhase = n.walkPhase + dt * 9f
        )
    }

    private fun findInteractionPrompt(
        p: PlayerState,
        comps: List<ComputerSlot>,
        trash: Int,
        elecPaid: Boolean,
        netPaid: Boolean
    ): InteractionPrompt? {
        // Near Kasir
        if (hypot(p.x - (-3.8f), p.z - 2.85f) < 2.3f) {
            return if (!elecPaid || !netPaid) {
                InteractionPrompt("Bayar Tagihan", "Listrik / Internet belum lunas", "OPEN_PC_MANAGE")
            } else {
                InteractionPrompt("Meja Kasir", "Kelola PC, Harga & Tagihan", "OPEN_PC_MANAGE")
            }
        }
        // Near any PC slot
        val nearPc = comps.minByOrNull { hypot(p.x - it.x, p.z - it.z) }
        if (nearPc != null && hypot(p.x - nearPc.x, p.z - nearPc.z) < 1.85f) {
            return when {
                !nearPc.installed -> InteractionPrompt("Pasang ${nearPc.label}", "Buka Toko untuk beli PC", "OPEN_SHOP", nearPc.id)
                nearPc.isBroken -> InteractionPrompt("Perbaiki ${nearPc.label}", "Gratis / Cepat!", "REPAIR_PC", nearPc.id)
                nearPc.condition < 75f -> InteractionPrompt("Servis ${nearPc.label}", "Kondisi ${nearPc.condition.toInt()}%", "REPAIR_PC", nearPc.id)
                else -> InteractionPrompt("Kelola ${nearPc.label}", "${nearPc.tier.displayName} • ${CatalogData.formatRupiah(nearPc.hourlyRate)}/jam", "OPEN_PC_MANAGE", nearPc.id)
            }
        }
        // Clean trash anywhere nearby inside
        if (trash > 0 && p.x in -6f..6f && p.z in -5f..4.2f) {
            return InteractionPrompt("Bersihkan Sampah", "$trash sampah di lantai", "CLEAN_TRASH")
        }
        return null
    }

    private fun evaluateQuests(
        quests: List<QuestItem>,
        totalServed: Int,
        todayServed: Int,
        installedCount: Int,
        furnitureCount: Int,
        reputation: Int,
        staffCount: Int,
        hasRgbOrPro: Boolean,
        cleanliness: Float,
        servedInRain: Boolean
    ): List<QuestItem> {
        return quests.map { q ->
            if (q.claimed) return@map q
            val prog = when (q.id) {
                "ch1_serve3" -> totalServed
                "ch1_buy_pc" -> installedCount
                "ch2_furn" -> furnitureCount
                "ch2_rep" -> reputation
                "ch3_staff" -> staffCount
                "ch4_rgb" -> if (hasRgbOrPro) 1 else 0
                "ch5_full" -> installedCount
                "daily_clean" -> if (cleanliness >= 95f) 1 else q.progress
                "daily_serve5" -> todayServed
                "mystery_rain" -> if (servedInRain) 1 else q.progress
                else -> q.progress
            }.coerceAtMost(q.targetValue)
            q.copy(progress = prog, completed = prog >= q.targetValue)
        }
    }

    private fun computeCurrentChapter(quests: List<QuestItem>): Int {
        val c1Done = quests.filter { it.chapter == 1 && it.category == QuestCategory.STORY }.all { it.completed }
        val c2Done = quests.filter { it.chapter == 2 && it.category == QuestCategory.STORY }.all { it.completed }
        val c3Done = quests.filter { it.chapter == 3 && it.category == QuestCategory.STORY }.all { it.completed }
        val c4Done = quests.filter { it.chapter == 4 && it.category == QuestCategory.STORY }.all { it.completed }
        return when {
            !c1Done -> 1
            !c2Done -> 2
            !c3Done -> 3
            !c4Done -> 4
            else -> 5
        }
    }

    // ---- Player Actions ----

    fun rotateCamera(dx: Float, dy: Float) {
        val sens = state.settings.lookSensitivity
        val p = state.player
        state = state.copy(
            player = p.copy(
                yawDeg = p.yawDeg - dx * sens,
                pitchDeg = (p.pitchDeg - dy * sens * 0.6f).coerceIn(-48f, 38f)
            )
        )
    }

    fun jump() {
        val p = state.player
        if (p.grounded) {
            state = state.copy(player = p.copy(vy = 6.2f, grounded = false))
            audio.playClick()
        }
    }

    fun toggleCameraMode() {
        val next = if (state.cameraMode == CameraMode.THIRD_PERSON) CameraMode.FIRST_PERSON else CameraMode.THIRD_PERSON
        state = state.copy(cameraMode = next)
        pushNotif(if (next == CameraMode.FIRST_PERSON) "Mode Kamera: First-Person" else "Mode Kamera: Third-Person", 0xFF00E5FFL)
        audio.playClick()
    }

    fun triggerInteract() {
        val prompt = state.interactPrompt ?: return
        when (prompt.actionType) {
            "REPAIR_PC" -> repairComputer(prompt.targetId)
            "CLEAN_TRASH" -> cleanWarnet()
            "OPEN_SHOP" -> updateState { it.copy(activePanel = PanelTab.SHOP) }
            "OPEN_PC_MANAGE" -> updateState { it.copy(activePanel = PanelTab.PC_MANAGE) }
        }
    }

    fun buyAndInstallPc(slotId: Int, tier: PcTier) {
        val s = state
        if (s.gold < tier.basePrice) {
            pushNotif("Gold tidak cukup! Butuh ${CatalogData.formatRupiah(tier.basePrice)}.", 0xFFFF4D5AL)
            audio.playError()
            return
        }
        val comps = s.computers.map {
            if (it.id == slotId) it.copy(
                installed = true,
                tier = tier,
                condition = tier.maxCondition,
                hourlyRate = (tier.suggestedRate * s.globalRateMultiplier).toInt(),
                isOn = true,
                isBroken = false
            ) else it
        }
        state = s.copy(
            gold = s.gold - tier.basePrice,
            dailyExpenses = s.dailyExpenses + tier.basePrice,
            computers = comps,
            reputation = s.reputation + 2
        )
        audio.playCash()
        pushNotif("${tier.displayName} berhasil dipasang di slot ${comps.firstOrNull { it.id == slotId }?.label}!", 0xFF00E676L)
    }

    fun repairComputer(slotId: Int) {
        val s = state
        val slot = s.computers.firstOrNull { it.id == slotId } ?: return
        val repairCost = if (slot.isBroken) 25_000 else 10_000
        if (s.gold < repairCost) {
            pushNotif("Gold kurang untuk servis (${CatalogData.formatRupiah(repairCost)}).", 0xFFFF4D5AL)
            audio.playError()
            return
        }
        val comps = s.computers.map {
            if (it.id == slotId) it.copy(condition = it.tier.maxCondition, isBroken = false) else it
        }
        val quests = s.quests.map {
            if (it.id == "side_repair") it.copy(progress = 1, completed = true) else it
        }
        state = s.copy(
            gold = s.gold - repairCost,
            dailyExpenses = s.dailyExpenses + repairCost,
            computers = comps,
            quests = quests
        )
        audio.playRepair()
        pushNotif("${slot.label} berhasil diservis hingga 100%!", 0xFF00E5FFL)
    }

    fun toggleComputerPower(slotId: Int) {
        val comps = state.computers.map {
            if (it.id == slotId) it.copy(isOn = !it.isOn) else it
        }
        state = state.copy(computers = comps)
        audio.playClick()
    }

    fun adjustPcRate(slotId: Int, delta: Int) {
        val comps = state.computers.map {
            if (it.id == slotId) it.copy(hourlyRate = (it.hourlyRate + delta).coerceIn(2_000, 60_000)) else it
        }
        state = state.copy(computers = comps)
        audio.playClick()
    }

    fun setGlobalRateMultiplier(mul: Float) {
        val clamped = mul.coerceIn(0.6f, 2.0f)
        val comps = state.computers.map {
            it.copy(hourlyRate = (it.tier.suggestedRate * clamped).toInt())
        }
        state = state.copy(globalRateMultiplier = clamped, computers = comps)
        audio.playClick()
    }

    fun buyFurniture(type: FurnitureType) {
        val s = state
        if (s.gold < type.price) {
            pushNotif("Gold kurang! Butuh ${CatalogData.formatRupiah(type.price)}.", 0xFFFF4D5AL)
            audio.playError()
            return
        }
        state = s.copy(
            gold = s.gold - type.price,
            dailyExpenses = s.dailyExpenses + type.price,
            inventoryFurniture = s.inventoryFurniture + type,
            reputation = s.reputation + type.repBonus
        )
        audio.playCash()
        pushNotif("${type.displayName} masuk ke Inventaris. Pasang di dalam warnet!", 0xFF00E676L)
    }

    fun placeFurnitureFromInventory(index: Int) {
        val s = state
        val type = s.inventoryFurniture.getOrNull(index) ?: return
        val newInv = s.inventoryFurniture.toMutableList().also { it.removeAt(index) }
        val px = s.player.x.coerceIn(-5.2f, 5.2f)
        val pz = s.player.z.coerceIn(-4.8f, 3.8f)
        val item = FurnitureItem(id = nextFurnId++, type = type, x = px, z = pz, rotationDeg = 0f, placed = true)
        state = s.copy(inventoryFurniture = newInv, furniture = s.furniture + item)
        audio.playDoor()
        pushNotif("${type.displayName} dipasang di dekat posisimu!", 0xFF00E5FFL)
    }

    fun moveFurnitureToPlayer(furnitureId: Int) {
        val s = state
        val px = s.player.x.coerceIn(-5.4f, 5.4f)
        val pz = s.player.z.coerceIn(-4.8f, 3.8f)
        val updated = s.furniture.map {
            if (it.id == furnitureId) it.copy(x = px, z = pz, rotationDeg = (it.rotationDeg + 90f) % 360f) else it
        }
        state = s.copy(furniture = updated)
        audio.playClick()
        pushNotif("Furniture dipindahkan ke posisimu.", 0xFF00E5FFL)
    }

    fun cleanWarnet() {
        val s = state
        val quests = s.quests.map {
            if (it.id == "daily_clean") it.copy(progress = 1, completed = true) else it
        }
        state = s.copy(trashCount = 0, cleanliness = 100f, quests = quests)
        audio.playRepair()
        pushNotif("Lantai warnet kembali kinclong 100%!", 0xFF00E676L)
    }

    fun payElectricity() {
        val s = state
        if (s.electricityPaid) return
        if (s.gold < s.electricityBill) {
            pushNotif("Gold kurang untuk bayar listrik!", 0xFFFF4D5AL)
            audio.playError()
            return
        }
        val quests = s.quests.map { if (it.id == "ch3_bills") it.copy(progress = 1, completed = true) else it }
        state = s.copy(
            gold = s.gold - s.electricityBill,
            dailyExpenses = s.dailyExpenses + s.electricityBill,
            electricityPaid = true,
            electricityOn = true,
            quests = quests
        )
        audio.playCash()
        pushNotif("Tagihan Listrik LUNAS! Daya stabil.", 0xFF00E676L)
    }

    fun payInternet() {
        val s = state
        if (s.internetPaid) return
        if (s.gold < s.internetBill) {
            pushNotif("Gold kurang untuk bayar internet!", 0xFFFF4D5AL)
            audio.playError()
            return
        }
        val quests = s.quests.map { if (it.id == "ch3_bills") it.copy(progress = 1, completed = true) else it }
        state = s.copy(
            gold = s.gold - s.internetBill,
            dailyExpenses = s.dailyExpenses + s.internetBill,
            internetPaid = true,
            internetOn = true,
            quests = quests
        )
        audio.playCash()
        pushNotif("Tagihan Internet Fiber LUNAS! Ping hijau.", 0xFF00E676L)
    }

    fun hireStaff(role: StaffRole) {
        val s = state
        if (s.gold < role.hireCost) {
            pushNotif("Gold kurang! Butuh ${CatalogData.formatRupiah(role.hireCost)}.", 0xFFFF4D5AL)
            audio.playError()
            return
        }
        val names = CatalogData.staffNames[role] ?: listOf("Pegawai")
        val name = names[s.staff.size % names.size]
        val pos = when (role) {
            StaffRole.KASIR -> -3.8f to 1.8f
            StaffRole.TEKNISI -> 3.6f to -2.0f
            StaffRole.OB -> 0.4f to -1.8f
            StaffRole.SATPAM -> 0.8f to 5.4f
        }
        val member = StaffMember(id = nextStaffId++, name = name, role = role, x = pos.first, z = pos.second)
        state = s.copy(
            gold = s.gold - role.hireCost,
            dailyExpenses = s.dailyExpenses + role.hireCost,
            staff = s.staff + member,
            reputation = s.reputation + 4
        )
        audio.playCash()
        pushNotif("$name (${role.displayName}) resmi bergabung!", 0xFF00E676L)
    }

    fun fireStaff(staffId: Int) {
        state = state.copy(staff = state.staff.filterNot { it.id == staffId })
        audio.playClick()
        pushNotif("Pegawai diberhentikan.", 0xFFFFB300L)
    }

    fun claimQuest(questId: String) {
        val s = state
        val q = s.quests.firstOrNull { it.id == questId } ?: return
        if (!q.completed || q.claimed) return
        val quests = s.quests.map { if (it.id == questId) it.copy(claimed = true) else it }
        state = s.copy(
            gold = s.gold + q.rewardGold,
            dailyIncome = s.dailyIncome + q.rewardGold,
            reputation = s.reputation + q.rewardRep,
            quests = quests,
            activeDialogue = DialogueState(q.npcSpeaker, q.dialogue, q.category.label)
        )
        audio.playCash()
        pushNotif("Hadiah Quest: +${CatalogData.formatRupiah(q.rewardGold)} & +${q.rewardRep} Rep!", 0xFFFFD54FL)
    }

    fun fastTravel(landmark: WorldLandmark) {
        state = state.copy(
            player = state.player.copy(x = landmark.x, y = 0f, z = landmark.z, yawDeg = 180f),
            activePanel = PanelTab.NONE,
            playerZone = landmark.name
        )
        audio.playDoor()
        pushNotif("Tiba di ${landmark.name}", landmark.colorHex)
    }

    fun applySettings(settings: GameSettings) {
        audio.musicVolume = settings.musicVolume
        audio.sfxVolume = settings.sfxVolume
        state = state.copy(settings = settings)
    }

    fun toggleWeather() {
        val next = if (state.weather == WeatherType.CLEAR) WeatherType.RAIN else WeatherType.CLEAR
        audio.isRaining = next == WeatherType.RAIN
        state = state.copy(weather = next)
        pushNotif("Cuaca: ${if (next == WeatherType.RAIN) "Hujan" else "Cerah"}", 0xFF00E5FFL)
    }

    fun debugAddGold(amount: Int) {
        state = state.copy(gold = state.gold + amount)
        audio.playCash()
        pushNotif("[Debug] +${CatalogData.formatRupiah(amount)}", 0xFFFFD54FL)
    }

    fun pushNotif(msg: String, colorHex: Long) {
        val n = GameNotification(nextNotifId++, msg, colorHex)
        state = state.copy(notifications = (state.notifications + n).takeLast(4))
    }
}
