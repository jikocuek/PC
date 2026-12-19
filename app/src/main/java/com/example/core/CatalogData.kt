package com.example.core

import com.example.model.*

object CatalogData {

    val chapters: List<StoryChapter> = listOf(
        StoryChapter(
            number = 1,
            title = "Warnet Pertama",
            subtitle = "Membangun mimpi dari 2 PC tua",
            introDialogue = "Pak RT: Akhirnya ruko ini resmi jadi warnet! Layani pelanggan pertamamu, jaga kebersihan, dan beli unit PC tambahan."
        ),
        StoryChapter(
            number = 2,
            title = "Mulai Ramai",
            subtitle = "Menambah fasilitas dan kenyamanan",
            introDialogue = "Rani (Kasir): Anak sekolah mulai antre sepulang kelas. Ayo tambah PC Gaming, pasang AC atau Rak Minuman biar makin laris!"
        ),
        StoryChapter(
            number = 3,
            title = "Masalah Kota",
            subtitle = "Pemadaman listrik & gangguan fiber",
            introDialogue = "Bang Dimas (Teknisi): Hati-hati, minggu ini listrik kota sering kedip dan kabel fiber rawan putus. Pastikan tagihan & kondisi PC selalu aman!"
        ),
        StoryChapter(
            number = 4,
            title = "Persaingan Warnet",
            subtitle = "Menangkan hati Pro Player & Streamer",
            introDialogue = "Kiki (Streamer): Warnet sebelah baru buka promo gila-gilaan. Upgrade ke Gaming RGB & Esports Pro agar komunitas pindah ke tempatmu!"
        ),
        StoryChapter(
            number = 5,
            title = "Warnet Terbesar",
            subtitle = "Ikon esports nomor satu di kota",
            introDialogue = "Jiko (Founder): Semua mata tertuju padamu! Lengkapi 8 station esports, rekrut tim solid, dan pecahkan rekor reputasi kota!"
        )
    )

    val initialComputers: List<ComputerSlot> = listOf(
        ComputerSlot(id = 0, label = "PC-01", x = -4.2f, z = -3.8f, facingYawDeg = 0f, installed = true, tier = PcTier.REGULAR, condition = 96f, hourlyRate = 7_000),
        ComputerSlot(id = 1, label = "PC-02", x = -2.2f, z = -3.8f, facingYawDeg = 0f, installed = true, tier = PcTier.RETRO, condition = 88f, hourlyRate = 4_000),
        ComputerSlot(id = 2, label = "PC-03", x = 2.2f, z = -3.8f, facingYawDeg = 0f, installed = false, tier = PcTier.RETRO, condition = 100f, hourlyRate = 5_000),
        ComputerSlot(id = 3, label = "PC-04", x = 4.2f, z = -3.8f, facingYawDeg = 0f, installed = false, tier = PcTier.REGULAR, condition = 100f, hourlyRate = 7_000),
        ComputerSlot(id = 4, label = "PC-05", x = -4.2f, z = -0.3f, facingYawDeg = 180f, installed = false, tier = PcTier.GAMING_RGB, condition = 100f, hourlyRate = 12_000),
        ComputerSlot(id = 5, label = "PC-06", x = -2.2f, z = -0.3f, facingYawDeg = 180f, installed = false, tier = PcTier.GAMING_RGB, condition = 100f, hourlyRate = 12_000),
        ComputerSlot(id = 6, label = "PC-07", x = 2.2f, z = -0.3f, facingYawDeg = 180f, installed = false, tier = PcTier.ESPORTS_PRO, condition = 100f, hourlyRate = 22_000),
        ComputerSlot(id = 7, label = "PC-08", x = 4.2f, z = -0.3f, facingYawDeg = 180f, installed = false, tier = PcTier.ESPORTS_PRO, condition = 100f, hourlyRate = 22_000)
    )

    val initialFurniture: List<FurnitureItem> = listOf(
        FurnitureItem(id = 1, type = FurnitureType.KIPAS_DINDING, x = -5.6f, z = -2.2f, rotationDeg = 90f),
        FurnitureItem(id = 2, type = FurnitureType.POSTER_ESPORTS, x = -5.85f, z = -3.8f, rotationDeg = 90f),
        FurnitureItem(id = 3, type = FurnitureType.TEMPAT_SAMPAH, x = 5.1f, z = 2.6f, rotationDeg = 0f)
    )

    val initialQuests: List<QuestItem> = listOf(
        QuestItem("ch1_serve3", 1, QuestCategory.STORY, "Pelanggan Pertama", "Layani 3 pelanggan hingga selesai membayar.", "Pak RT", "Awal yang bagus! Pastikan PC menyala dan harganya masuk akal.", 3, 0, 180_000, 8),
        QuestItem("ch1_buy_pc", 1, QuestCategory.STORY, "Tambah Unit Ketiga", "Pasang minimal 3 PC aktif di dalam warnet.", "Bang Dimas", "Dua PC cepat penuh kalau jam pulang sekolah.", 3, 2, 220_000, 10),
        QuestItem("ch2_furn", 2, QuestCategory.STORY, "Upgrade Fasilitas", "Miliki minimal 5 furniture di dalam warnet.", "Rani", "Pasang AC atau Rak Minuman biar betah!", 5, 3, 300_000, 12),
        QuestItem("ch2_rep", 2, QuestCategory.STORY, "Nama Mulai Dikenal", "Capai reputasi warnet sebesar 28.", "Warga Gang", "Dari gang sampai sekolah pada ngomongin warnetmu!", 28, 12, 340_000, 15),
        QuestItem("ch3_staff", 3, QuestCategory.STORY, "Rekrut Tim Inti", "Rekrut minimal 2 pegawai untuk membantu operasional.", "Bang Dimas", "Kamu nggak bisa kerja sendirian pas ramai!", 2, 0, 420_000, 18),
        QuestItem("ch3_bills", 3, QuestCategory.STORY, "Jaga Stabilitas Kota", "Bayar tagihan listrik atau internet tepat waktu.", "Pak RT", "Kalau listrik & internet aman, warga tetap percaya.", 1, 0, 260_000, 14),
        QuestItem("ch4_rgb", 4, QuestCategory.STORY, "Era Gaming RGB", "Pasang minimal 1 PC Gaming RGB atau Esports Pro.", "Kiki", "Viewers-ku suka banget background RGB yang keren!", 1, 0, 600_000, 22),
        QuestItem("ch5_full", 5, QuestCategory.STORY, "Warnet Terbesar", "Aktifkan semua 8 station PC di warnetmu.", "Jiko", "Inilah puncak perjalanan WARNET LIFE. Jadikan legenda!", 8, 2, 1_500_000, 40),
        QuestItem("daily_clean", 1, QuestCategory.DAILY, "Bersih-Bersih Harian", "Bersihkan sampah atau jaga kebersihan di atas 95%.", "OB Lokal", "Lantai kinclong bikin pelanggan nyaman main seharian.", 1, 0, 75_000, 4),
        QuestItem("daily_serve5", 1, QuestCategory.DAILY, "Target Harian", "Layani 5 pelanggan hari ini.", "Kasir", "Ayo kejar omzet harian sebelum tutup malam!", 5, 0, 120_000, 6),
        QuestItem("side_repair", 1, QuestCategory.SIDE, "Tangan Ajaib", "Perbaiki komputer yang mengalami kerusakan.", "Teknisi", "Kalau PC bluescreen, langsung perbaiki biar nggak rugi.", 1, 0, 95_000, 5),
        QuestItem("mystery_rain", 1, QuestCategory.MYSTERY, "Misteri Malam Hujan", "Tetap layani pelanggan saat cuaca hujan turun.", "??? (Pengunjung)", "Hujan deras begini, paling enak main di warnet hangat...", 1, 0, 210_000, 12)
    )

    val landmarks: List<WorldLandmark> = listOf(
        WorldLandmark("warnet", "Warnet Life HQ", "Pusat bisnis utamamu dengan 8 slot PC.", 0f, 1.5f, 0xFF00E5FF),
        WorldLandmark("warkop", "Warkop Barokah", "Tempat nongkrong kopi & gorengan sebelah warnet.", -12.5f, 1.0f, 0xFFFFB300),
        WorldLandmark("sekolah", "SMA Harapan Jaya", "Sumber utama pelanggan pelajar setiap siang.", 14.5f, -3.5f, 0xFF42A5F5),
        WorldLandmark("gang", "Gang Melati & Rumah Warga", "Akses pemukiman warga lokal dan driver ojol.", -14.0f, 14.0f, 0xFF00E676),
        WorldLandmark("basket", "Lapangan Basket", "Tempat kumpul anak muda & calon Pro Player.", 12.5f, 13.5f, 0xFFFF7043),
        WorldLandmark("bengkel", "Bengkel Jaya Motor", "Di seberang jalan raya, ramai suara motor.", -2.5f, 18.0f, 0xFFFF2E93),
        WorldLandmark("toko", "Toko Komponen PC", "Suplier hardware & peripheral terdekat.", 6.5f, 17.5f, 0xFFAB47BC)
    )

    val npcNames: List<String> = listOf(
        "Raka", "Dito", "Fajar", "Sinta", "Budi", "Alya", "Rizky", "Nadia",
        "Hendra", "Bagas", "Putri", "Ilham", "Yoga", "Tegar", "Vina", "Reza",
        "Dimas", "Arif", "Kiki", "Wahyu", "Gilang", "Sari", "Andre", "Eko"
    )

    val staffNames: Map<StaffRole, List<String>> = mapOf(
        StaffRole.KASIR to listOf("Rani", "Maya", "Dewi", "Tari"),
        StaffRole.TEKNISI to listOf("Dimas", "Rendra", "Arga", "Fikri"),
        StaffRole.OB to listOf("Ujang", "Slamet", "Joko", "Tono"),
        StaffRole.SATPAM to listOf("Pak Bambang", "Bang Herman", "Pak Dedi")
    )

    fun formatRupiah(amount: Int): String {
        val sign = if (amount < 0) "-" else ""
        val abs = kotlin.math.abs(amount).toString()
        val sb = StringBuilder()
        for (i in abs.indices) {
            sb.append(abs[i])
            val rem = abs.length - i - 1
            if (rem > 0 && rem % 3 == 0) sb.append('.')
        }
        return "${sign}Rp $sb"
    }

    fun formatClock(hours: Float): String {
        val wrapped = ((hours % 24f) + 24f) % 24f
        val h = wrapped.toInt()
        val m = ((wrapped - h) * 60f).toInt().coerceIn(0, 59)
        return "%02d:%02d".format(h, m)
    }
}
