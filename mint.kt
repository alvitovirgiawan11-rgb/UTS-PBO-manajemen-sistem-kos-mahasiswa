// ============================================================
// KOST-HUB: Sistem Manajemen Kos Mahasiswa
// UTS Pemrograman Berorientasi Objek - TE2514027
// Implementasi Enkapsulasi Kotlin
// ============================================================

// ============================================================
// CLASS: Kamar
// ============================================================
class Kamar(
    val nomorKamar: String,
    val tipeKamar: String,
    val hargaPerBulan: Double
) {
    // Data Hiding: status tidak bisa diakses/diubah sembarangan
    private var status: String = "Kosong"  // "Kosong" atau "Terisi"
    private var penyewaSaatIni: String = ""

    // Custom Getter: aman dibaca dari luar
    fun getStatus(): String = status
    fun getPenyewaSaatIni(): String = penyewaSaatIni

    // Custom Setter dengan validasi bisnis
    fun setStatus(statusBaru: String, namaPenyewa: String = ""): Boolean {
        val validStatus = listOf("Kosong", "Terisi")
        if (statusBaru !in validStatus) {
            println("[ERROR] Status tidak valid: '$statusBaru'. Gunakan 'Kosong' atau 'Terisi'.")
            return false
        }
        status = statusBaru
        penyewaSaatIni = if (statusBaru == "Terisi") namaPenyewa else ""
        return true
    }

    fun infoKamar(): String {
        return "Kamar $nomorKamar [$tipeKamar] - Rp${hargaPerBulan.toLong()}/bulan - Status: $status"
    }
}

// ============================================================
// CLASS: Penyewa
// ============================================================
class Penyewa(
    val nama: String,
    val nomorIdentitas: String,
    val kontakHP: String
) {
    // Data Hiding: saldo tidak boleh diakses langsung
    private var saldo: Double = 0.0
    private var kamarDisewa: String = ""
    private var riwayatPembayaran: MutableList<String> = mutableListOf()

    // Custom Getter
    fun getSaldo(): Double = saldo
    fun getKamarDisewa(): String = kamarDisewa
    fun getRiwayatPembayaran(): List<String> = riwayatPembayaran.toList()

    // Custom Setter: topUp saldo dengan validasi
    fun topUpSaldo(jumlah: Double): Boolean {
        if (jumlah <= 0) {
            println("[ERROR] Jumlah top-up harus lebih dari 0. Anda memasukkan: Rp${jumlah.toLong()}")
            return false
        }
        saldo += jumlah
        println("[INFO] Top-up berhasil. Saldo $nama sekarang: Rp${saldo.toLong()}")
        return true
    }

    // Method untuk set kamar yang disewa
    fun setKamarDisewa(nomorKamar: String) {
        kamarDisewa = nomorKamar
    }

    // Proses bayar tagihan — Aturan Bisnis: saldo berkurang
    fun bayarTagihan(jumlah: Double, keterangan: String): Boolean {
        if (saldo < jumlah) {
            println("[GAGAL] Pembayaran DITOLAK! Saldo $nama tidak mencukupi.")
            println("        Saldo saat ini : Rp${saldo.toLong()}")
            println("        Tagihan        : Rp${jumlah.toLong()}")
            println("        Kekurangan     : Rp${(jumlah - saldo).toLong()}")
            return false
        }
        saldo -= jumlah
        val record = "Pembayaran: $keterangan | Rp${jumlah.toLong()} | Saldo tersisa: Rp${saldo.toLong()}"
        riwayatPembayaran.add(record)
        println("[SUKSES] $record")
        return true
    }

    fun infoPenyewa(): String {
        return "Penyewa: $nama (ID: $nomorIdentitas) | HP: $kontakHP | Saldo: Rp${saldo.toLong()} | Kamar: ${if (kamarDisewa.isEmpty()) "Belum menyewa" else kamarDisewa}"
    }
}

// ============================================================
// CLASS: BapakKos
// ============================================================
class BapakKos(
    val nama: String,
    val namaKos: String,
    val alamat: String
) {
    // Data Hiding: pendapatan sangat sensitif
    private var pendapatan: Double = 0.0
    private var daftarKamar: MutableList<Kamar> = mutableListOf()
    private var riwayatTransaksi: MutableList<String> = mutableListOf()

    // Custom Getter
    fun getPendapatan(): Double = pendapatan
    fun getDaftarKamar(): List<Kamar> = daftarKamar.toList()
    fun getRiwayatTransaksi(): List<String> = riwayatTransaksi.toList()

    // Tambah kamar ke sistem kos
    fun tambahKamar(kamar: Kamar): Boolean {
        val sudahAda = daftarKamar.any { it.nomorKamar == kamar.nomorKamar }
        if (sudahAda) {
            println("[ERROR] Kamar ${kamar.nomorKamar} sudah terdaftar!")
            return false
        }
        daftarKamar.add(kamar)
        println("[INFO] Kamar ${kamar.nomorKamar} berhasil ditambahkan ke ${namaKos}.")
        return true
    }

    // Proses pemesanan kamar — Aturan Bisnis: gagal jika status "Terisi"
    fun prosesPemesanan(penyewa: Penyewa, nomorKamar: String): Boolean {
        val kamar = daftarKamar.find { it.nomorKamar == nomorKamar }

        if (kamar == null) {
            println("[GAGAL] Pemesanan DITOLAK! Kamar '$nomorKamar' tidak ditemukan di sistem.")
            return false
        }

        // ATURAN BISNIS UTAMA: Cek status kamar
        if (kamar.getStatus() == "Terisi") {
            println("[GAGAL] Pemesanan DITOLAK! Kamar ${kamar.nomorKamar} berstatus 'TERISI'.")
            println("        Penyewa saat ini: ${kamar.getPenyewaSaatIni()}")
            return false
        }

        // Kamar kosong, lanjutkan pemesanan
        kamar.setStatus("Terisi", penyewa.nama)
        penyewa.setKamarDisewa(nomorKamar)
        val record = "Pemesanan Kamar $nomorKamar oleh ${penyewa.nama}"
        riwayatTransaksi.add(record)
        println("[SUKSES] Kamar ${kamar.nomorKamar} berhasil dipesan oleh ${penyewa.nama}.")
        return true
    }

    // Proses pembayaran tagihan bulanan — Aturan Bisnis: pendapatan BapakKos bertambah
    fun prosesTagihanBulanan(penyewa: Penyewa, bulan: String): Boolean {
        val kamar = daftarKamar.find { it.nomorKamar == penyewa.getKamarDisewa() }

        if (kamar == null) {
            println("[GAGAL] Tagihan GAGAL! ${penyewa.nama} tidak memiliki kamar aktif.")
            return false
        }

        val jumlahTagihan = kamar.hargaPerBulan
        println("\n[INFO] Memproses tagihan $bulan untuk ${penyewa.nama}...")
        println("       Kamar: ${kamar.nomorKamar} | Tagihan: Rp${jumlahTagihan.toLong()}")

        val berhasil = penyewa.bayarTagihan(jumlahTagihan, "Sewa Kamar ${kamar.nomorKamar} - $bulan")

        if (berhasil) {
            // ATURAN BISNIS: Pendapatan BapakKos bertambah setelah pembayaran sukses
            pendapatan += jumlahTagihan
            val record = "Penerimaan dari ${penyewa.nama} - Kamar ${kamar.nomorKamar} - $bulan: Rp${jumlahTagihan.toLong()}"
            riwayatTransaksi.add(record)
            println("       Pendapatan $nama bertambah. Total pendapatan: Rp${pendapatan.toLong()}")
        }

        return berhasil
    }

    // Kosongkan kamar saat penyewa pindah
    fun prosesPindahKamar(penyewa: Penyewa): Boolean {
        val kamar = daftarKamar.find { it.nomorKamar == penyewa.getKamarDisewa() }
        if (kamar == null) {
            println("[ERROR] ${penyewa.nama} tidak memiliki kamar aktif untuk dikosongkan.")
            return false
        }
        kamar.setStatus("Kosong")
        penyewa.setKamarDisewa("")
        println("[INFO] Kamar ${kamar.nomorKamar} sekarang berstatus 'Kosong'.")
        return true
    }

    fun infoBapakKos(): String {
        return "BapakKos: $nama | Kos: $namaKos ($alamat) | Total Pendapatan: Rp${pendapatan.toLong()} | Kamar: ${daftarKamar.size}"
    }
}

// ============================================================
// MAIN FUNCTION - SIMULASI
// ============================================================
fun main() {
    println("=" .repeat(60))
    println("  KOST-HUB: SISTEM MANAJEMEN KOS MAHASISWA")
    println("  UTS Pemrograman Berorientasi Objek - 2025/2026")
    println("=" .repeat(60))

    // --- Inisialisasi Data ---
    println("\n>>> INISIALISASI SISTEM <<<")
    val bapakKos = BapakKos("Pak Hendra", "Kos Maju Jaya", "Jl. Mawar No. 10, Balikpapan")

    val kamar101 = Kamar("101", "Standar", 800_000.0)
    val kamar102 = Kamar("102", "AC", 1_200_000.0)
    val kamar103 = Kamar("103", "AC+Kamar Mandi Dalam", 1_500_000.0)

    bapakKos.tambahKamar(kamar101)
    bapakKos.tambahKamar(kamar102)
    bapakKos.tambahKamar(kamar103)

    val penyewa1 = Penyewa("Andi Saputra", "KTM-2021001", "081234567890")
    val penyewa2 = Penyewa("Budi Santoso", "KTM-2021002", "082345678901")
    val penyewa3 = Penyewa("Citra Dewi",  "KTM-2021003", "083456789012")

    println("\n${bapakKos.infoBapakKos()}")
    println(kamar101.infoKamar())
    println(kamar102.infoKamar())
    println(kamar103.infoKamar())

    // --- SIMULASI GAGAL 1: Top-up dengan jumlah negatif ---
    println("\n" + "=" .repeat(60))
    println(">>> SIMULASI GAGAL #1: Top-up Saldo Tidak Valid <<<")
    println("=" .repeat(60))
    penyewa1.topUpSaldo(-50_000.0)
    penyewa1.topUpSaldo(0.0)

    // Top-up valid
    penyewa1.topUpSaldo(2_000_000.0)
    penyewa2.topUpSaldo(500_000.0)   // Saldo tidak cukup untuk sewa
    penyewa3.topUpSaldo(1_500_000.0)

    // --- SIMULASI SUKSES 1: Pemesanan Kamar Berhasil ---
    println("\n" + "=" .repeat(60))
    println(">>> SIMULASI SUKSES #1: Pemesanan Kamar <<<")
    println("=" .repeat(60))
    bapakKos.prosesPemesanan(penyewa1, "101")  // Andi → Kamar 101
    bapakKos.prosesPemesanan(penyewa3, "103")  // Citra → Kamar 103
    println(kamar101.infoKamar())
    println(kamar103.infoKamar())

    // --- SIMULASI GAGAL 2: Pemesanan Kamar yang Sudah Terisi ---
    println("\n" + "=" .repeat(60))
    println(">>> SIMULASI GAGAL #2: Memesan Kamar yang Sudah Terisi <<<")
    println("=" .repeat(60))
    // Budi coba pesan Kamar 101 yang sudah diisi Andi
    bapakKos.prosesPemesanan(penyewa2, "101")
    // Budi coba pesan Kamar 999 yang tidak ada
    bapakKos.prosesPemesanan(penyewa2, "999")

    // --- SIMULASI SUKSES 2: Budi Pesan Kamar yang Masih Kosong ---
    println("\n" + "=" .repeat(60))
    println(">>> SIMULASI SUKSES #2: Budi Pesan Kamar 102 <<<")
    println("=" .repeat(60))
    bapakKos.prosesPemesanan(penyewa2, "102")  // Budi → Kamar 102
    println(kamar102.infoKamar())

    // --- SIMULASI SUKSES 3: Pembayaran Tagihan Berhasil ---
    println("\n" + "=" .repeat(60))
    println(">>> SIMULASI SUKSES #3: Pembayaran Tagihan Bulanan <<<")
    println("=" .repeat(60))
    bapakKos.prosesTagihanBulanan(penyewa1, "April 2026")  // Andi bayar → SUKSES
    bapakKos.prosesTagihanBulanan(penyewa3, "April 2026")  // Citra bayar → SUKSES

    // --- SIMULASI GAGAL 3: Pembayaran Saldo Kurang ---
    println("\n" + "=" .repeat(60))
    println(">>> SIMULASI GAGAL #3: Pembayaran Saldo Tidak Mencukupi <<<")
    println("=" .repeat(60))
    bapakKos.prosesTagihanBulanan(penyewa2, "April 2026")  // Budi saldo 500rb < 1.2jt → GAGAL

    // --- Laporan Akhir ---
    println("\n" + "=" .repeat(60))
    println(">>> LAPORAN AKHIR SISTEM <<<")
    println("=" .repeat(60))
    println(bapakKos.infoBapakKos())
    println(penyewa1.infoPenyewa())
    println(penyewa2.infoPenyewa())
    println(penyewa3.infoPenyewa())

    println("\n--- Status Semua Kamar ---")
    bapakKos.getDaftarKamar().forEach { println(it.infoKamar()) }

    println("\n--- Riwayat Transaksi BapakKos ---")
    bapakKos.getRiwayatTransaksi().forEachIndexed { i, t -> println("${i+1}. $t") }

    println("\n--- Riwayat Pembayaran Andi ---")
    penyewa1.getRiwayatPembayaran().forEachIndexed { i, r -> println("${i+1}. $r") }

    println("\n" + "=" .repeat(60))
    println("  Simulasi Selesai - KOST-HUB v1.0")
    println("=" .repeat(60))
}