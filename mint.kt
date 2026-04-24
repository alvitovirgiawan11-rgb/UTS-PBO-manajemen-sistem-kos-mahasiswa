// ============================================
// SIMULASI SISTEM KOS-KOSAN — VERSI KOTLIN
// Konsep OOP: Data Hiding, Getter, Setter, Validasi
// ============================================

class Kamar(val nomorKamar: String, val harga: Int) {
    // DATA HIDING: Atribut private menggunakan visibility modifier 'private'
    private var status: String = "Kosong"

    // CUSTOM GETTER untuk melihat status kamar
    fun getStatus(): String = status

    // CUSTOM SETTER & VALIDASI untuk memesan kamar
    fun prosesPesan(): Boolean {
        return if (status == "Terisi") {
            false // Gagal karena sudah terisi
        } else {
            status = "Terisi"
            true // Sukses dipesan
        }
    }
}

class BapakKos(val nama: String) {
    // DATA HIDING: Pendapatan tidak boleh diubah sembarangan dari luar
    private var pendapatan: Int = 0

    fun getPendapatan(): Int = pendapatan

    // JALUR RESMI untuk menambah pendapatan
    fun tambahPendapatan(jumlah: Int) {
        if (jumlah > 0) {
            pendapatan += jumlah
        }
    }
}

class Penyewa(val nama: String, saldoAwal: Int) {
    // DATA HIDING: Saldo private agar tidak bisa dimanipulasi sembarangan
    private var saldo: Int = saldoAwal
    var kamar: Kamar? = null

    fun getSaldo(): Int = saldo

    // JALUR RESMI: Method untuk memesan kamar beserta validasinya
    fun pesanKamar(kamarTujuan: Kamar) {
        println("--> [$nama] mencoba memesan Kamar ${kamarTujuan.nomorKamar}...")
        if (kamarTujuan.prosesPesan()) {
            kamar = kamarTujuan
            println("SUKSES: Kamar ${kamarTujuan.nomorKamar} berhasil dipesan oleh $nama.")
        } else {
            println("GAGAL: Kamar ${kamarTujuan.nomorKamar} sudah Terisi! Pemesanan dibatalkan.")
        }
    }

    // JALUR RESMI: Method untuk membayar tagihan dengan validasi saldo
    fun bayarTagihan(bapakKos: BapakKos) {
        println("--> [$nama] mencoba membayar tagihan kos...")
        val kamarSaatIni = kamar
        if (kamarSaatIni == null) {
            println("GAGAL: $nama belum memesan kamar apapun.")
            return
        }

        val tagihan = kamarSaatIni.harga

        // Aturan Bisnis: Cek apakah saldo cukup
        if (saldo >= tagihan) {
            saldo -= tagihan                        // Saldo penyewa berkurang
            bapakKos.tambahPendapatan(tagihan)      // Pendapatan bapak kos bertambah
            println("SUKSES: Pembayaran Rp${"%,d".format(tagihan)} berhasil. Sisa saldo $nama: Rp${"%,d".format(saldo)}")
        } else {
            println("GAGAL: Saldo $nama (Rp${"%,d".format(saldo)}) tidak mencukupi untuk membayar tagihan (Rp${"%,d".format(tagihan)}).")
        }
    }
}

// ==========================================
// TAHAP SIMULASI DI MAIN FUNCTION
// ==========================================

fun main() {
    println("=== INISIALISASI DATA ===")
    val bapakKos  = BapakKos("Haji Anam")
    val kamar1    = Kamar("1", 1_000_000)   // Harga 1 juta per bulan, Air/Listrik/Wifi sudah termasuk
    val kamar2    = Kamar("2", 1_000_000)   // Harga 1 juta per bulan, Air/Listrik/Wifi sudah termasuk
    val penyewa1  = Penyewa("Bro Dion",   2_000_000)  // Saldo 2 juta (Cukup)
    val penyewa2  = Penyewa("Bro BapaOm", 3_000_000)  // Saldo 3 juta (Cukup)
    val penyewa3  = Penyewa("Bro Torkis",   500_000)  // Saldo 500 ribu (Tidak cukup)

    println("Pendapatan Awal ${bapakKos.nama}: Rp${"%,d".format(bapakKos.getPendapatan())}\n")

    println("=== SIMULASI Pemesanan Kamar ===")
    penyewa1.pesanKamar(kamar1)
    penyewa2.pesanKamar(kamar2)
    penyewa1.bayarTagihan(bapakKos)
    penyewa2.bayarTagihan(bapakKos)

    println("=== SIMULASI GAGAL (Kamar Terisi) ===")
    penyewa3.pesanKamar(kamar1)
    println("maaf ya bro torkis, kamar sudah terisi cari kos lain aja ya\n")

    println("=== SATU BULAN KEMUDIAN, WAKTU NYA BAYAR TAGIHAN BULANAN ===")
    println("=== SIMULASI PENAMBAHAN SALDO BAPAK KOS DAN PENGURANGAN SALDO PENYEWA ===")
    penyewa1.bayarTagihan(bapakKos)
    penyewa2.bayarTagihan(bapakKos)

    println("\nUpdate Akhir Pendapatan ${bapakKos.nama}: Rp${"%,d".format(bapakKos.getPendapatan())}")
}