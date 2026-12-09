/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;
import database.Koneksi;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.*;
/**
 *
 * @author MSI
 */
public class FormInventaris extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FormInventaris.class.getName());

    /**
     * Creates new form FormInventaris
     */
private ArrayList<Barang> daftarBarang = new ArrayList<>();
    private DefaultTableModel tableModel;

    public FormInventaris() {
        initComponents();
        setLocationRelativeTo(null);
        initTable();
        loadDataFromDatabase();
    }

    private void initTable() {
        String[] kolom = {"Kode", "Nama Barang", "Kategori", "Stok", "Harga Satuan", "Info Spesifik", "Status"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblBarang.setModel(tableModel);
    }

    private void loadDataFromDatabase() {
        daftarBarang.clear();
        String sql = "SELECT * FROM barang ORDER BY kode_barang";
        try (java.sql.PreparedStatement pst = database.Koneksi.configDB().prepareStatement(sql);
             java.sql.ResultSet rs = pst.executeQuery()) {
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
        } catch (java.sql.SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal memuat data: " + e.getMessage());
        }
        refreshTable();
    }

    private LocalDate nullToDate(ResultSet rs, String kolom) throws SQLException {
        java.sql.Date tanggal = rs.getDate(kolom);
        return tanggal == null ? LocalDate.now() : tanggal.toLocalDate();
    }

    private int nullToInt(Integer nilai) {
        return nilai == null ? 0 : nilai;
    }

    private double nullToDouble(Double nilai) {
        return nilai == null ? 0 : nilai;
    }

    private String nullToStr(String nilai) {
        return nilai == null ? "-" : nilai;
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Barang b : daftarBarang) {
            Object[] row = {
                b.getKodeBarang(),
                b.getNamaBarang(),
                b.getKategori(),
                b.getStok(),
                String.format("Rp %,.0f", b.getHargaSatuan()),
                b.getInfoSpesifik(),
                b.cekKelayakan() ? "Layak" : "Tidak Layak"
            };
            tableModel.addRow(row);
        }
    }

    private void resetForm() {
        txtKode.setText("");
        txtNama.setText("");
        txtStok.setText("");
        txtHarga.setText("");
        txtSpesifik1.setText("");
        txtSpesifik2.setText("");
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        cmbKategori = new javax.swing.JComboBox<>();
        txtKode = new javax.swing.JTextField();
        txtNama = new javax.swing.JTextField();
        txtStok = new javax.swing.JTextField();
        txtHarga = new javax.swing.JTextField();
        btnTambah = new javax.swing.JButton();
        btnTambahStok = new javax.swing.JButton();
        btnKurangiStok = new javax.swing.JButton();
        btnCekKelayakan = new javax.swing.JButton();
        lblSpesifik1 = new javax.swing.JLabel();
        lblSpesifik2 = new javax.swing.JLabel();
        txtSpesifik1 = new javax.swing.JTextField();
        txtSpesifik2 = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblBarang = new javax.swing.JTable();
        btnTambah1 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        cmbKategori.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Elektronik", "Makanan", "Minuman", "Perabotan" }));
        cmbKategori.addActionListener(this::cmbKategoriActionPerformed);

        txtKode.addActionListener(this::txtKodeActionPerformed);

        txtHarga.addActionListener(this::txtHargaActionPerformed);

        btnTambah.setText("Tambah Barang");
        btnTambah.addActionListener(this::btnTambahActionPerformed);

        btnTambahStok.setText("+ Stok");
        btnTambahStok.addActionListener(this::btnTambahStokActionPerformed);

        btnKurangiStok.setText("- Stok");
        btnKurangiStok.addActionListener(this::btnKurangiStokActionPerformed);

        btnCekKelayakan.setText("Cek Kelayakan");
        btnCekKelayakan.addActionListener(this::btnCekKelayakanActionPerformed);

        lblSpesifik1.setText("Masa Garansi (Bulan)");

        lblSpesifik2.setText("Daya (Watt)");

        txtSpesifik1.addActionListener(this::txtSpesifik1ActionPerformed);

        txtSpesifik2.addActionListener(this::txtSpesifik2ActionPerformed);

        jLabel3.setText("Kategori");

        jLabel4.setText("Kode Barang");

        jLabel5.setText("Nama Barang");

        jLabel6.setText("Stok");

        jLabel7.setText("Harga Satuan");

        tblBarang.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(tblBarang);

        btnTambah1.setText("Hapus Barang");
        btnTambah1.addActionListener(this::btnHapusActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnTambah)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 42, Short.MAX_VALUE)
                                .addComponent(btnTambah1)
                                .addGap(28, 28, 28)
                                .addComponent(btnTambahStok)
                                .addGap(26, 26, 26)
                                .addComponent(btnKurangiStok))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(txtStok, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblSpesifik1, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblSpesifik2, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(169, 169, 169)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txtHarga)
                                    .addComponent(txtSpesifik1)
                                    .addComponent(txtSpesifik2, javax.swing.GroupLayout.DEFAULT_SIZE, 126, Short.MAX_VALUE)))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, 109, Short.MAX_VALUE))
                                        .addGap(223, 223, 223))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addGap(206, 206, 206)))
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(cmbKategori, 0, 126, Short.MAX_VALUE)
                                    .addComponent(txtKode)
                                    .addComponent(txtNama))))
                        .addGap(40, 40, 40)
                        .addComponent(btnCekKelayakan)
                        .addGap(0, 74, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cmbKategori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel3))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtKode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtStok, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel6))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtHarga, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7))
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtSpesifik1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblSpesifik1))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSpesifik2)
                    .addComponent(txtSpesifik2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTambah)
                    .addComponent(btnTambahStok)
                    .addComponent(btnKurangiStok)
                    .addComponent(btnCekKelayakan)
                    .addComponent(btnTambah1))
                .addGap(68, 68, 68)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cmbKategoriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbKategoriActionPerformed
        // TODO add your handling code here:
        String kategori = cmbKategori.getSelectedItem().toString();
        switch (kategori) {
            case "Elektronik":
                lblSpesifik1.setText("Masa Garansi (Bulan)");
                lblSpesifik2.setText("Daya (Watt)");
                break;
            case "Makanan":
                lblSpesifik1.setText("Tgl Expired (YYYY-MM-DD)");
                lblSpesifik2.setText("Berat (Gram)");
                break;
            case "Minuman":
                lblSpesifik1.setText("Tgl Expired (YYYY-MM-DD)");
                lblSpesifik2.setText("Suhu Simpan");
                break;
            case "Perabotan":
                lblSpesifik1.setText("Bahan Material");
                lblSpesifik2.setText("Dimensi (cm)");
                break;
        }
    }//GEN-LAST:event_cmbKategoriActionPerformed

    private void txtKodeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtKodeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtKodeActionPerformed

    private void txtHargaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtHargaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtHargaActionPerformed

    private void txtSpesifik1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSpesifik1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSpesifik1ActionPerformed

    private void txtSpesifik2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSpesifik2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSpesifik2ActionPerformed

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        // TODO add your handling code here:

    }//GEN-LAST:event_btnTambahActionPerformed

    private void btnCekKelayakanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCekKelayakanActionPerformed
        // TODO add your handling code here:

    }//GEN-LAST:event_btnCekKelayakanActionPerformed

    private void btnTambahStokActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahStokActionPerformed
        // TODO add your handling code here:

    }//GEN-LAST:event_btnTambahStokActionPerformed

    private void btnKurangiStokActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKurangiStokActionPerformed
        // TODO add your handling code here:

    }//GEN-LAST:event_btnKurangiStokActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnHapusActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FormInventaris().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCekKelayakan;
    private javax.swing.JButton btnKurangiStok;
    private javax.swing.JButton btnTambah;
    private javax.swing.JButton btnTambah1;
    private javax.swing.JButton btnTambahStok;
    private javax.swing.JComboBox<String> cmbKategori;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblSpesifik1;
    private javax.swing.JLabel lblSpesifik2;
    private javax.swing.JTable tblBarang;
    private javax.swing.JTextField txtHarga;
    private javax.swing.JTextField txtKode;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtSpesifik1;
    private javax.swing.JTextField txtSpesifik2;
    private javax.swing.JTextField txtStok;
    // End of variables declaration//GEN-END:variables
}
