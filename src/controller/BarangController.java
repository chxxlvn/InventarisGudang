package controller;

import database.Koneksi;
import object.*;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class BarangController {

    public static ArrayList<Barang> getAllBarang() throws SQLException {
        ArrayList<Barang> daftarBarang = new ArrayList<>();
        String sql = "SELECT * FROM barang ORDER BY kode_barang";

        Connection koneksi = Koneksi.configDB();
        try (PreparedStatement pst = koneksi.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                Barang barang = mapRow(rs);
                if (barang != null) {
                    daftarBarang.add(barang);
                }
            }
        }
        return daftarBarang;
    }

    // mendapat 1 buah data
    public static Barang findByID(String id) throws SQLException {
        String query = "SELECT * FROM barang WHERE kode_barang = ?";

        Connection koneksi = Koneksi.configDB();
        try (PreparedStatement ps = koneksi.prepareStatement(query)) {

            ps.setString(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    private static Barang mapRow(ResultSet rs) throws SQLException {
        String kode     = rs.getString("kode_barang");
        String nama     = rs.getString("nama_barang");
        String kategori = rs.getString("kategori");
        int stok        = rs.getInt("stok");
        double harga    = rs.getDouble("harga_satuan");

        Barang barang = null;
        switch (kategori) {
            case "Elektronik":
                barang = new BarangElektronik(kode, nama, stok, harga,
                        nullToInt(rs.getObject("masa_garansi_bulan", Integer.class)),
                        nullToInt(rs.getObject("daya_watt", Integer.class)));
                break;
            case "Makanan":
                barang = new BarangMakanan(kode, nama, stok, harga,
                        nullToDate(rs, "tanggal_expired"),
                        nullToDouble(rs.getObject("berat_gram", Double.class)));
                break;
            case "Minuman":
                barang = new BarangMinuman(kode, nama, stok, harga,
                        nullToDate(rs, "tanggal_expired"),
                        nullToStr(rs.getString("suhu_simpan")));
                break;
            case "Perabotan":
                barang = new BarangPerabotan(kode, nama, stok, harga,
                        nullToStr(rs.getString("bahan_material")),
                        nullToStr(rs.getString("dimensi_cm")));
                break;
        }
        return barang;
    }

    // untuk menambah data
    public static boolean tambahBarang(Barang barang) throws SQLException {
        String sql = "INSERT INTO barang (kode_barang, nama_barang, kategori, stok, harga_satuan, "
                + "masa_garansi_bulan, daya_watt, tanggal_expired, berat_gram, suhu_simpan, "
                + "bahan_material, dimensi_cm) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection koneksi = Koneksi.configDB();
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {

            ps.setString(1, barang.getKodeBarang());
            bindBarang(ps, barang, 2);
            return ps.executeUpdate() > 0;
        }
    }

    // untuk mengubah data
    public static boolean updateBarang(Barang barang) throws SQLException {
        String sql = "UPDATE barang SET nama_barang = ?, kategori = ?, stok = ?, harga_satuan = ?, "
                + "masa_garansi_bulan = ?, daya_watt = ?, tanggal_expired = ?, berat_gram = ?, "
                + "suhu_simpan = ?, bahan_material = ?, dimensi_cm = ? WHERE kode_barang = ?";

        Connection koneksi = Koneksi.configDB();
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {

            bindBarang(ps, barang, 1);
            ps.setString(12, barang.getKodeBarang());
            return ps.executeUpdate() > 0;
        }
    }

    // untuk menghapus data
    public static boolean hapusBarang(String kode) throws SQLException {
        String sql = "DELETE FROM barang WHERE kode_barang = ?";

        Connection koneksi = Koneksi.configDB();
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {

            ps.setString(1, kode);
            return ps.executeUpdate() > 0;
        }
    }

    private static void bindBarang(PreparedStatement ps, Barang barang, int offset) throws SQLException {
        Integer masaGaransi = null;
        Integer dayaWatt = null;
        Date tanggalExpired = null;
        Double beratGram = null;
        String suhuSimpan = null;
        String bahanMaterial = null;
        String dimensiCm = null;

        if (barang instanceof BarangElektronik elektronik) {
            masaGaransi = elektronik.getMasaGaransiBulan();
            dayaWatt = elektronik.getDayaWatt();
        } else if (barang instanceof BarangMakanan makanan) {
            tanggalExpired = toSqlDate(makanan.getTanggalExpired());
            beratGram = makanan.getBeratGram();
        } else if (barang instanceof BarangMinuman minuman) {
            tanggalExpired = toSqlDate(minuman.getTanggalExpired());
            suhuSimpan = minuman.getSuhuSimpan();
        } else if (barang instanceof BarangPerabotan perabotan) {
            bahanMaterial = perabotan.getBahanMaterial();
            dimensiCm = perabotan.getDimensiCm();
        }

        ps.setString(offset, barang.getNamaBarang());
        ps.setString(offset + 1, barang.getKategori());
        ps.setInt(offset + 2, barang.getStok());
        ps.setDouble(offset + 3, barang.getHargaSatuan());
        setNullableInt(ps, offset + 4, masaGaransi);
        setNullableInt(ps, offset + 5, dayaWatt);
        setNullableDate(ps, offset + 6, tanggalExpired);
        setNullableDouble(ps, offset + 7, beratGram);
        setNullableString(ps, offset + 8, suhuSimpan);
        setNullableString(ps, offset + 9, bahanMaterial);
        setNullableString(ps, offset + 10, dimensiCm);
    }

    private static Date toSqlDate(LocalDate tanggal) {
        return tanggal == null ? null : Date.valueOf(tanggal);
    }

    private static void setNullableInt(PreparedStatement ps, int index, Integer nilai) throws SQLException {
        if (nilai == null) {
            ps.setNull(index, java.sql.Types.INTEGER);
        } else {
            ps.setInt(index, nilai);
        }
    }

    private static void setNullableDouble(PreparedStatement ps, int index, Double nilai) throws SQLException {
        if (nilai == null) {
            ps.setNull(index, java.sql.Types.DOUBLE);
        } else {
            ps.setDouble(index, nilai);
        }
    }

    private static void setNullableString(PreparedStatement ps, int index, String nilai) throws SQLException {
        if (nilai == null) {
            ps.setNull(index, java.sql.Types.VARCHAR);
        } else {
            ps.setString(index, nilai);
        }
    }

    private static void setNullableDate(PreparedStatement ps, int index, Date nilai) throws SQLException {
        if (nilai == null) {
            ps.setNull(index, java.sql.Types.DATE);
        } else {
            ps.setDate(index, nilai);
        }
    }

    private static LocalDate nullToDate(ResultSet rs, String kolom) throws SQLException {
        Date tanggal = rs.getDate(kolom);
        return tanggal == null ? LocalDate.now() : tanggal.toLocalDate();
    }

    private static int nullToInt(Integer nilai) {
        return nilai == null ? 0 : nilai;
    }

    private static double nullToDouble(Double nilai) {
        return nilai == null ? 0 : nilai;
    }

    private static String nullToStr(String nilai) {
        return nilai == null ? "-" : nilai;
    }
}
