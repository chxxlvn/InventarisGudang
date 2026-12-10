package object;

public class BarangPerabotan extends Barang {
    private String bahanMaterial;
    private String dimensiCm;

    public BarangPerabotan(String kode, String nama, int stok, double harga, String bahanMaterial, String dimensiCm) {
        super(kode, nama, "Perabotan", stok, harga);
        this.bahanMaterial = bahanMaterial;
        this.dimensiCm = dimensiCm;
    }

    @Override
    public String getInfoSpesifik() {
        return "Bahan: " + bahanMaterial + " | Dimensi: " + dimensiCm + " cm";
    }

    @Override
    public boolean cekKelayakan() {
        return getStok() > 0 && bahanMaterial != null && !bahanMaterial.isEmpty();
    }

    public String getBahanMaterial() { return bahanMaterial; }
    public void setBahanMaterial(String bahan) { this.bahanMaterial = bahan; }

    public String getDimensiCm() { return dimensiCm; }
    public void setDimensiCm(String dimensi) { this.dimensiCm = dimensi; }
}