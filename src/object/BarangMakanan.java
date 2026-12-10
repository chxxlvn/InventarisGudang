package object;

import java.time.LocalDate;

public class BarangMakanan extends Barang {
    private LocalDate tanggalExpired;
    private double beratGram;

    public BarangMakanan(String kode, String nama, int stok, double harga, LocalDate tanggalExpired, double beratGram) {
        super(kode, nama, "Makanan", stok, harga);
        this.tanggalExpired = tanggalExpired;
        this.beratGram = beratGram;
    }

    @Override
    public String getInfoSpesifik() {
        return "Exp: " + tanggalExpired + " | Berat: " + beratGram + "g";
    }

    @Override
    public boolean cekKelayakan() {
        return getStok() > 0 && tanggalExpired.isAfter(LocalDate.now());
    }

    public LocalDate getTanggalExpired() { return tanggalExpired; }
    public void setTanggalExpired(LocalDate tgl) { this.tanggalExpired = tgl; }

    public double getBeratGram() { return beratGram; }
    public void setBeratGram(double berat) { this.beratGram = berat; }
}