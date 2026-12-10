package object;

public class BarangElektronik extends Barang {
    private int masaGaransiBulan;
    private int dayaWatt;

    public BarangElektronik(String kode, String nama, int stok, double harga, int masaGaransiBulan, int dayaWatt) {
        super(kode, nama, "Elektronik", stok, harga);
        this.masaGaransiBulan = masaGaransiBulan;
        this.dayaWatt = dayaWatt;
    }

    @Override
    public String getInfoSpesifik() {
        return "Garansi: " + masaGaransiBulan + " bln | Daya: " + dayaWatt + "W";
    }

    @Override
    public boolean cekKelayakan() {
        return getStok() > 0 && masaGaransiBulan > 0 && dayaWatt > 0;
    }

    public int getMasaGaransiBulan() { return masaGaransiBulan; }
    public void setMasaGaransiBulan(int bln) { this.masaGaransiBulan = bln; }

    public int getDayaWatt() { return dayaWatt; }
    public void setDayaWatt(int watt) { this.dayaWatt = watt; }
}