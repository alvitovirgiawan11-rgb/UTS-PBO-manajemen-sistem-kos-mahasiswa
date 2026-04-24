class Kamar:
    def __init__(self, nomor_kamar, harga):
        self.nomor_kamar = nomor_kamar
        self.harga = harga
        # DATA HIDING: Atribut private menggunakan dunder (double underscore)
        self.__status = "Kosong" 

    # CUSTOM GETTER untuk melihat status kamar
    def get_status(self):
        return self.__status

    # CUSTOM SETTER & VALIDASI untuk memesan kamar
    def proses_pesan(self):
        if self.__status == "Terisi":
            return False # Gagal karena sudah terisi
        else:
            self.__status = "Terisi"
            return True # Sukses dipesan


class BapakKos:
    def __init__(self, nama):
        self.nama = nama
        # DATA HIDING: Pendapatan tidak boleh diubah sembarangan dari luar
        self.__pendapatan = 0 

    def get_pendapatan(self):
        return self.__pendapatan

    # JALUR RESMI untuk menambah pendapatan
    def tambah_pendapatan(self, jumlah):
        if jumlah > 0:
            self.__pendapatan += jumlah


class Penyewa:
    def __init__(self, nama, saldo_awal):
        self.nama = nama
        # DATA HIDING: Saldo private agar tidak bisa dimanipulasi dengan operator =
        self.__saldo = saldo_awal 
        self.kamar = None

    def get_saldo(self):
        return self.__saldo

    # JALUR RESMI: Method untuk memesan kamar beserta validasinya
    def pesan_kamar(self, kamar_tujuan):
        print(f"--> [{self.nama}] mencoba memesan Kamar {kamar_tujuan.nomor_kamar}...")
        if kamar_tujuan.proses_pesan():
            self.kamar = kamar_tujuan
            print(f"SUKSES: Kamar {kamar_tujuan.nomor_kamar} berhasil dipesan oleh {self.nama}.")
        else:
            print(f"GAGAL: Kamar {kamar_tujuan.nomor_kamar} sudah Terisi! Pemesanan dibatalkan.")

    # JALUR RESMI: Method untuk membayar tagihan dengan validasi saldo
    def bayar_tagihan(self, bapak_kos):
        print(f"--> [{self.nama}] mencoba membayar tagihan kos...")
        if self.kamar is None:
            print(f"GAGAL: {self.nama} belum memesan kamar apapun.")
            return

        tagihan = self.kamar.harga
        
        # Aturan Bisnis: Cek apakah saldo cukup
        if self.__saldo >= tagihan:
            self.__saldo -= tagihan # Saldo penyewa berkurang
            bapak_kos.tambah_pendapatan(tagihan) # Pendapatan bapak kos bertambah
            print(f"SUKSES: Pembayaran Rp{tagihan:,} berhasil. Sisa saldo {self.nama}: Rp{self.__saldo:,}")
        else:
            print(f"GAGAL: Saldo {self.nama} (Rp{self.__saldo:,}) tidak mencukupi untuk membayar tagihan (Rp{tagihan:,}).")


# ==========================================
# TAHAP SIMULASI DI MAIN FUNCTION
# ==========================================
def main():
    print("=== INISIALISASI DATA ===")
    bapak_kos = BapakKos("Haji Anam")
    kamar_1 = Kamar("1", 1000000) # Harga 1 juta Per bulan Air, Listrik, Wifi sudah termasuk
    kamar_2 = Kamar("2",1000000) # Harga 1 juta Per bulan Air, Listrik, Wifi sudah termasuk

    penyewa_1= Penyewa("Bro Dion", 2000000) # Saldo 2 juta (Cukup)
    penyewa_2= Penyewa("Bro BapaOm", 3000000) # Saldo 3 juta (Cukup)
    penyewa_3= Penyewa("Bro Torkis", 500000) # Saldo 500 ribu (Tidak cukup)

    print(f"Pendapatan Awal {bapak_kos.nama}: Rp{bapak_kos.get_pendapatan():,}\n")

    print("=== SIMULASI Pemesanan Kamar ===")
    # Bro Dion memesan kamar 1 dan membayar dengan saldo yang cukup
    penyewa_1.pesan_kamar(kamar_1)
    penyewa_2.pesan_kamar(kamar_2)
    penyewa_1.bayar_tagihan(bapak_kos=bapak_kos)
    penyewa_2.bayar_tagihan(bapak_kos=bapak_kos)  

    print("=== SIMULASI GAGAL (Kamar Terisi) ===")
    # Bro Torkis mencoba memesan kamar 1
    penyewa_3.pesan_kamar(kamar_1)
    print("maaf ya bro torkis, kamar sudah terisi cari kos lain aja ya\n")
   
    print("=== SATU BULAN KEMUDIAN, WAKTU NYA BAYAR TAGIHAN BULANAN ===")
    print("=== SIMULASI PENAMBAHAN SALDO BAPAK KOS DAN PENGURANGAN SALDO PENYEWA ===") 
    # Bro dion Bayar Tagihan Bulanan dan Bro Bapaom Juga Bayar tagihan Bulanan Maka Saldo Bapak Kos Bertambah dan Saldo Penyewa Berkurang
    penyewa_1.bayar_tagihan(bapak_kos=bapak_kos)
    penyewa_2.bayar_tagihan(bapak_kos)
    print(f"\nUpdate Akhir Pendapatan {bapak_kos.nama}: Rp{bapak_kos.get_pendapatan():,}")

if __name__ == "__main__":
    main()