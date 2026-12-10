package object;

import java.time.LocalDate;

public class BarangMinuman extends Barang {
    private LocalDate tanggalExpired;
    private String suhuSimpan;

    public BarangMinuman(String kode, String nama, int stok, double harga, LocalDate tanggalExpired, String suhuSimpan) {
        super(kode, nama, "Minuman", stok, harga);
        this.tanggalExpired = tanggalExpired;
        this.suhuSimpan = suhuSimpan;
    }

    @Override
    public String getInfoSpesifik() {
        return "Exp: " + tanggalExpired + " | Suhu: " + suhuSimpan;
    }

    @Override
    public boolean cekKelayakan() {
        return getStok() > 0 && tanggalExpired.isAfter(LocalDate.now());
    }

    public LocalDate getTanggalExpired() { return tanggalExpired; }
    public void setTanggalExpired(LocalDate tgl) { this.tanggalExpired = tgl; }

    public String getSuhuSimpan() { return suhuSimpan; }
    public void setSuhuSimpan(String suhu) { this.suhuSimpan = suhu; }
}