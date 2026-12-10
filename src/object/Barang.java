package object;

public abstract class Barang {
    private String kodeBarang;
    private String namaBarang;
    private String kategori;
    private int stok;
    private double hargaSatuan;

    public Barang(String kodeBarang, String namaBarang, String kategori, int stok, double hargaSatuan) {
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.kategori = kategori;
        this.stok = stok;
        this.hargaSatuan = hargaSatuan;
    }

    public void getInfoBarang() {
        System.out.println(kodeBarang + " | " + namaBarang + " | " + kategori + " | Stok: " + stok + " | Rp" + hargaSatuan);
    }

    public void tambahStok(int jumlah) {
        if (jumlah > 0) this.stok += jumlah;
    }

    public boolean kurangiStok(int jumlah) {
        if (jumlah > 0 && this.stok >= jumlah) {
            this.stok -= jumlah;
            return true;
        }
        return false;
    }

    public abstract String getInfoSpesifik();
    public abstract boolean cekKelayakan();

    public String getKodeBarang() { return kodeBarang; }
    public void setKodeBarang(String kode) { this.kodeBarang = kode; }

    public String getNamaBarang() { return namaBarang; }
    public void setNamaBarang(String nama) { this.namaBarang = nama; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }

    public double getHargaSatuan() { return hargaSatuan; }
    public void setHargaSatuan(double harga) { this.hargaSatuan = harga; }
}