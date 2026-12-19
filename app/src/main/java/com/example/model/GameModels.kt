package com.example.model

enum class ScreenRoute {
    MAIN_MENU,
    PLAYING
}

enum class PanelTab {
    NONE,
    SHOP,
    INVENTORY,
    PC_MANAGE,
    STAFF,
    QUEST,
    MAP,
    SAVE_LOAD,
    SETTINGS,
    DEBUG,
    PAUSE
}

enum class CameraMode {
    THIRD_PERSON,
    FIRST_PERSON
}

enum class WeatherType {
    CLEAR,
    RAIN
}

enum class PcTier(
    val displayName: String,
    val basePrice: Int,
    val suggestedRate: Int,
    val maxCondition: Float,
    val powerDrain: Float,
    val accentHex: Long,
    val specLabel: String
) {
    RETRO("PC Warnet Jadul", 120_000, 4_000, 100f, 0.8f, 0xFF8FA8B8, "Core2 / GT 710 / 60Hz"),
    REGULAR("PC Reguler", 260_000, 7_000, 120f, 1.1f, 0xFF00E5FF, "i3 / GTX 1050Ti / 75Hz"),
    GAMING_RGB("PC Gaming RGB", 520_000, 12_000, 150f, 1.5f, 0xFFFF2E93, "i5 / RTX 3060 / 165Hz"),
    ESPORTS_PRO("PC Esports Pro", 980_000, 22_000, 200f, 2.0f, 0xFF00E676, "i7 / RTX 4070 / 240Hz")
}

data class ComputerSlot(
    val id: Int,
    val label: String,
    val x: Float,
    val z: Float,
    val facingYawDeg: Float,
    val installed: Boolean = false,
    val tier: PcTier = PcTier.RETRO,
    val condition: Float = 100f,
    val hourlyRate: Int = 5_000,
    val isOn: Boolean = true,
    val isBroken: Boolean = false,
    val occupiedByNpcId: Int? = null,
    val currentSessionMinutes: Float = 0f,
    val totalEarned: Int = 0
)

enum class FurnitureType(
    val displayName: String,
    val category: String,
    val price: Int,
    val repBonus: Int,
    val cleanBonus: Float,
    val incomeBonus: Float,
    val description: String
) {
    AC_SPLIT("AC Split Inverter", "Kenyamanan", 180_000, 8, 0.05f, 0.1f, "Bikin ruangan sejuk, pelanggan betah lebih lama."),
    KIPAS_DINDING("Kipas Dinding", "Kenyamanan", 55_000, 2, 0.0f, 0.02f, "Ventilasi hemat listrik untuk awal usaha."),
    RAK_MINUMAN("Rak Minuman Dingin", "Bisnis", 140_000, 5, 0.0f, 0.25f, "Pelanggan sering jajan es teh & kopi (+25% bonus)."),
    ROUTER_PRO("Router Fiber Pro", "Jaringan", 160_000, 7, 0.0f, 0.12f, "Ping hijau stabil, kurangi komplain lag."),
    PRINTER_SCAN("Printer & Fotokopi", "Bisnis", 110_000, 4, 0.0f, 0.15f, "Penghasilan tambahan dari tugas anak sekolah."),
    POSTER_ESPORTS("Poster Turnamen", "Dekorasi", 35_000, 3, 0.0f, 0.0f, "Hiasan dinding biar aura warnet makin niat."),
    NEON_RGB("Lampu Neon RGB", "Dekorasi", 95_000, 6, 0.0f, 0.08f, "Tarik perhatian pelanggan saat malam tiba."),
    TEMPAT_SAMPAH("Tempat Sampah Besar", "Kebersihan", 45_000, 2, 0.25f, 0.0f, "Menekan laju kotornya lantai warnet."),
    KURSI_GAMING("Upgrade Kursi Gaming", "Kenyamanan", 220_000, 10, 0.0f, 0.15f, "Kursi ergonomis bikin tip pelanggan meningkat.")
}

data class FurnitureItem(
    val id: Int,
    val type: FurnitureType,
    val x: Float,
    val z: Float,
    val rotationDeg: Float,
    val placed: Boolean = true
)

enum class NpcType(
    val displayName: String,
    val shirtColor: Long,
    val pantsColor: Long,
    val skinColor: Long,
    val speed: Float,
    val budgetMultiplier: Float,
    val patienceSec: Float,
    val sessionMinutes: Float,
    val greeting: String
) {
    ANAK_SD("Bocil SD", 0xFFD93838, 0xFFB71C1C, 0xFFD9A67D, 1.9f, 0.7f, 22f, 45f, "Bang, main 1 jam ya!"),
    ANAK_SMP("Pelajar SMP", 0xFFECEFF1, 0xFF1565C0, 0xFFCFA079, 2.0f, 0.9f, 24f, 65f, "PC yang nggak lag dong bang."),
    ANAK_SMA("Pelajar SMA", 0xFFECEFF1, 0xFF546E7A, 0xFFD4A37B, 2.1f, 1.05f, 25f, 85f, "Gas mabar rank nih!"),
    MAHASISWA("Mahasiswa", 0xFF26A69A, 0xFF263238, 0xFFCC9970, 1.85f, 1.15f, 28f, 95f, "Wifi lancar kan? Mau nugas."),
    GAMER_PRO("Pro Player", 0xFFFF2E93, 0xFF10131F, 0xFFDAB08C, 2.2f, 1.5f, 18f, 120f, "Cari PC 165Hz+ bang!"),
    STREAMER("Streamer Lokal", 0xFF7C4DFF, 0xFF212121, 0xFFDEB28E, 2.0f, 1.8f, 20f, 110f, "Halo guys, live dari warnet!"),
    PEKERJA_KANTOR("Pekerja Kantor", 0xFF42A5F5, 0xFF37474F, 0xFFCB966E, 1.75f, 1.3f, 26f, 60f, "Perlu print & email cepat."),
    OJOL("Driver Ojol", 0xFF00C853, 0xFF212121, 0xFFC08A60, 2.0f, 0.85f, 22f, 40f, "Numpang ngadem sebentar bang."),
    WARGA_LOKAL("Warga Gang", 0xFFFFA726, 0xFF4E342E, 0xFFC89368, 1.6f, 0.95f, 30f, 55f, "Rame juga warnetnya ya!"),
    TEKNISI_LEPAS("Teknisi Freelance", 0xFF5C6BC0, 0xFF1F2937, 0xFFCE9A72, 1.9f, 1.2f, 26f, 70f, "PC mantap nih, kipasnya adem."),
    PELANGGAN_VIP("Sultan Lokal", 0xFFFFD54F, 0xFF1A1A2E, 0xFFD9AE8B, 1.8f, 2.2f, 16f, 135f, "Saya ambil PC terbaik!"),
    PEMILIK_TOKO("Juragan Warung", 0xFFEC407A, 0xFF3E2723, 0xFFCA946A, 1.65f, 1.25f, 28f, 50f, "Mampir sambil cek orderan.")
}

enum class NpcState {
    SPAWN,
    WALK_TO_WARNET,
    ENTER_BUILDING,
    FIND_COMPUTER,
    WALK_TO_SEAT,
    SIT,
    PLAY_COMPUTER,
    WALK_TO_PAY,
    PAY,
    REACT_HAPPY,
    REACT_ANGRY,
    LEAVE
}

data class NpcEntity(
    val id: Int,
    val name: String,
    val type: NpcType,
    val state: NpcState,
    val x: Float,
    val y: Float,
    val z: Float,
    val yawDeg: Float,
    val targetX: Float,
    val targetZ: Float,
    val assignedSlotId: Int? = null,
    val stateTimer: Float = 0f,
    val playDurationSec: Float = 18f,
    val walkPhase: Float = 0f,
    val talkText: String = "",
    val mood: Float = 1f,
    val waypoints: List<Pair<Float, Float>> = emptyList()
)

enum class StaffRole(
    val displayName: String,
    val hireCost: Int,
    val dailySalary: Int,
    val description: String,
    val colorHex: Long
) {
    KASIR("Kasir Warnet", 150_000, 35_000, "Layani pembayaran & bonus tip pelanggan +10%.", 0xFF00E5FF),
    TEKNISI("Teknisi PC", 240_000, 55_000, "Otomatis memperbaiki PC rusak lebih cepat.", 0xFFFF2E93),
    OB("Kebersihan (OB)", 110_000, 25_000, "Membersihkan sampah & menjaga lantai tetap mengilap.", 0xFF00E676),
    SATPAM("Keamanan", 190_000, 42_000, "Cegah keributan & naikkan reputasi malam hari.", 0xFFFFB300)
}

data class StaffMember(
    val id: Int,
    val name: String,
    val role: StaffRole,
    val efficiency: Float = 1.0f,
    val active: Boolean = true,
    val x: Float = 0f,
    val z: Float = 0f
)

enum class QuestCategory(val label: String) {
    STORY("Cerita"),
    SIDE("Sampingan"),
    DAILY("Harian"),
    MYSTERY("Misteri")
}

data class QuestItem(
    val id: String,
    val chapter: Int,
    val category: QuestCategory,
    val title: String,
    val description: String,
    val npcSpeaker: String,
    val dialogue: String,
    val targetValue: Int,
    val progress: Int = 0,
    val rewardGold: Int,
    val rewardRep: Int,
    val completed: Boolean = false,
    val claimed: Boolean = false
)

data class StoryChapter(
    val number: Int,
    val title: String,
    val subtitle: String,
    val introDialogue: String
)

data class WorldLandmark(
    val id: String,
    val name: String,
    val description: String,
    val x: Float,
    val z: Float,
    val colorHex: Long
)

data class GameNotification(
    val id: Long,
    val message: String,
    val colorHex: Long = 0xFF00E5FF,
    val timestampMs: Long = System.currentTimeMillis()
)

data class TrafficVehicle(
    val id: Int,
    val isCar: Boolean,
    val x: Float,
    val z: Float,
    val dir: Float,
    val speed: Float,
    val colorHex: Long
)

data class PlayerState(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 2.8f,
    val vy: Float = 0f,
    val yawDeg: Float = 180f,
    val pitchDeg: Float = -10f,
    val grounded: Boolean = true,
    val sprinting: Boolean = false,
    val walkPhase: Float = 0f
)

data class GameSettings(
    val musicVolume: Float = 0.45f,
    val sfxVolume: Float = 0.75f,
    val lookSensitivity: Float = 0.25f,
    val fogEnabled: Boolean = true,
    val bloomGlowEnabled: Boolean = true,
    val dynamicLightingEnabled: Boolean = true,
    val showTouchControls: Boolean = true,
    val highQualityShadows: Boolean = true
)

data class SaveSlotMeta(
    val slotIndex: Int,
    val label: String,
    val exists: Boolean,
    val day: Int = 1,
    val gold: Int = 0,
    val reputation: Int = 0,
    val savedAtText: String = ""
)

data class InteractionPrompt(
    val label: String,
    val subLabel: String,
    val actionType: String,
    val targetId: Int = -1
)

data class DialogueState(
    val speaker: String,
    val message: String,
    val badge: String
)

data class RenderMetrics(
    val fps: Int = 60,
    val drawCalls: Int = 0,
    val npcCount: Int = 0,
    val activeLights: Int = 0
)

data class GameUiState(
    val screen: ScreenRoute = ScreenRoute.MAIN_MENU,
    val activePanel: PanelTab = PanelTab.NONE,
    val cameraMode: CameraMode = CameraMode.THIRD_PERSON,
    val player: PlayerState = PlayerState(),
    val gold: Int = 450_000,
    val dailyIncome: Int = 0,
    val dailyExpenses: Int = 0,
    val totalCustomersServed: Int = 0,
    val todayCustomers: Int = 0,
    val reputation: Int = 12,
    val cleanliness: Float = 94f,
    val trashCount: Int = 1,
    val electricityPaid: Boolean = true,
    val internetPaid: Boolean = true,
    val electricityBill: Int = 45_000,
    val internetBill: Int = 65_000,
    val electricityOn: Boolean = true,
    val internetOn: Boolean = true,
    val day: Int = 1,
    val timeOfDayHours: Float = 17.5f,
    val weather: WeatherType = WeatherType.CLEAR,
    val currentChapter: Int = 1,
    val globalRateMultiplier: Float = 1.0f,
    val computers: List<ComputerSlot> = emptyList(),
    val furniture: List<FurnitureItem> = emptyList(),
    val inventoryFurniture: List<FurnitureType> = emptyList(),
    val npcs: List<NpcEntity> = emptyList(),
    val vehicles: List<TrafficVehicle> = emptyList(),
    val staff: List<StaffMember> = emptyList(),
    val quests: List<QuestItem> = emptyList(),
    val notifications: List<GameNotification> = emptyList(),
    val settings: GameSettings = GameSettings(),
    val interactPrompt: InteractionPrompt? = null,
    val activeDialogue: DialogueState? = null,
    val saveSlots: List<SaveSlotMeta> = emptyList(),
    val hasAutosave: Boolean = false,
    val playerZone: String = "Interior Warnet",
    val metrics: RenderMetrics = RenderMetrics(),
    val movingFurnitureId: Int? = null,
    val mysteryEventBanner: String? = null,
    val introPlayed: Boolean = false
)
