package controller;

import database.Koneksi;
import object.*;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class BarangController {

    public static ArrayList<Barang> getAllBarang() throws SQLException {
        ArrayList<Barang> daftarBarang = new ArrayList<>();
        String sql = "SELECT * FROM barang ORDER BY kode_barang";

        try (PreparedStatement pst = Koneksi.configDB().prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                String kode     = rs.getString("kode_barang");
                String nama     = rs.getString("nama_barang");
                String kategori = rs.getString("kategori");
                int stok        = rs.getInt("stok");
                double harga    = rs.getDouble("harga_satuan");

                switch (kategori) {
                    case "Elektronik":
                        daftarBarang.add(new BarangElektronik(kode, nama, stok, harga,
                                nullToInt(rs.getObject("masa_garansi_bulan", Integer.class)),
                                nullToInt(rs.getObject("daya_watt", Integer.class))));
                        break;
                    case "Makanan":
                        daftarBarang.add(new BarangMakanan(kode, nama, stok, harga,
                                nullToDate(rs, "tanggal_expired"),
                                nullToDouble(rs.getObject("berat_gram", Double.class))));
                        break;
                    case "Minuman":
                        daftarBarang.add(new BarangMinuman(kode, nama, stok, harga,
                                nullToDate(rs, "tanggal_expired"),
                                nullToStr(rs.getString("suhu_simpan"))));
                        break;
                    case "Perabotan":
                        daftarBarang.add(new BarangPerabotan(kode, nama, stok, harga,
                                nullToStr(rs.getString("bahan_material")),
                                nullToStr(rs.getString("dimensi_cm"))));
                        break;
                }
            }
        }
        return daftarBarang;
    }

    private static LocalDate nullToDate(ResultSet rs, String kolom) throws SQLException {
        java.sql.Date tanggal = rs.getDate(kolom);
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
