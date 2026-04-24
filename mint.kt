class Kamar(val nomorKamar: String, val harga: Int) {
    private var status: String = "Kosong"

    fun getStatus(): String {
        return status
    }

    fun prosesPesan(): Boolean {
        return if (status == "Terisi") {
            false
        } else {
            status = "Terisi"
            true
        }
    }
}

class BapakKos(val nama: String) {
    private var pendapatan: Int = 0

    fun getPendapatan(): Int {
        return pendapatan
    }

    fun tambahPendapatan(jumlah: Int) {
        if (jumlah > 0) {
            pendapatan += jumlah
        }
    }
}

class Penyewa(val nama: String, saldoAwal: Int) {
    private var saldo: Int = saldoAwal
    var kamar: Kamar? = null

    fun pesanKamar(kamarTujuan: Kamar) {
        println("--> [$nama] mencoba memesan Kamar ${kamarTujuan.nomorKamar}...")
        if (kamarTujuan.prosesPesan()) {
            kamar = kamarTujuan
            println("SUKSES: Kamar ${kamarTujuan.nomorKamar} berhasil dipesan")
        } else {
            println("GAGAL: Kamar sudah terisi!")
        }
    }

    fun bayarTagihan(bapakKos: BapakKos) {
        println("--> [$nama] mencoba membayar tagihan...")
        if (kamar == null) {
            println("GAGAL: Belum punya kamar")
            return
        }

        val tagihan = kamar!!.harga

        if (saldo >= tagihan) {
            saldo -= tagihan
            bapakKos.tambahPendapatan(tagihan)
            println("SUKSES: Bayar Rp$tagihan | Sisa saldo: Rp$saldo")
        } else {
            println("GAGAL: Saldo tidak cukup!")
        }
    }
}

fun main() {
    val bapakKos = BapakKos("Haji Anam")
    val kamar1 = Kamar("1", 1000000)
    val kamar2 = Kamar("2", 1000000)

    val penyewa1 = Penyewa("Bro Dion", 2000000)
    val penyewa2 = Penyewa("Bro BapaOm", 3000000)
    val penyewa3 = Penyewa("Bro Torkis", 500000)

    penyewa1.pesanKamar(kamar1)
    penyewa2.pesanKamar(kamar2)

    penyewa1.bayarTagihan(bapakKos)
    penyewa2.bayarTagihan(bapakKos)

    penyewa3.pesanKamar(kamar1)

    penyewa1.bayarTagihan(bapakKos)
    penyewa2.bayarTagihan(bapakKos)

    println("\nTotal Pendapatan: Rp${bapakKos.getPendapatan()}")
}