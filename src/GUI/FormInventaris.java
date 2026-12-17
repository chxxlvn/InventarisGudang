/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package GUI;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import object.*;
import controller.*;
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
    private String kodeTerpilih = null;
    private boolean sedangIsiForm = false;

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
        tblBarang.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int row = tblBarang.getSelectedRow();
            if (row == -1) {
                return;
            }
            String kode = tableModel.getValueAt(row, 0).toString();
            Barang barang = cariBarang(kode);
            if (barang != null) {
                isiForm(barang);
            }
        });
    }

    private Barang cariBarang(String kode) {
        for (Barang b : daftarBarang) {
            if (b.getKodeBarang().equals(kode)) {
                return b;
            }
        }
        try {
            return BarangController.findByID(kode);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal mengambil data: " + e.getMessage());
            return null;
        }
    }

    private void isiForm(Barang barang) {
        sedangIsiForm = true;
        try {
            kodeTerpilih = barang.getKodeBarang();

            txtKode.setText(barang.getKodeBarang());
            txtKode.setEditable(false);
            txtNama.setText(barang.getNamaBarang());
            txtStok.setText(String.valueOf(barang.getStok()));
            txtHarga.setText(String.valueOf(barang.getHargaSatuan()));
            cmbKategori.setSelectedItem(barang.getKategori());
            aturFieldSpesifik(barang.getKategori());

            if (barang instanceof BarangElektronik elektronik) {
                txtSpesifik1.setText(String.valueOf(elektronik.getMasaGaransiBulan()));
                txtSpesifik2.setText(String.valueOf(elektronik.getDayaWatt()));
            } else if (barang instanceof BarangMakanan makanan) {
                txtSpesifik1.setText(makanan.getTanggalExpired().toString());
                txtSpesifik2.setText(String.valueOf(makanan.getBeratGram()));
            } else if (barang instanceof BarangMinuman minuman) {
                txtSpesifik1.setText(minuman.getTanggalExpired().toString());
                txtSpesifik2.setText(minuman.getSuhuSimpan());
            } else if (barang instanceof BarangPerabotan perabotan) {
                txtSpesifik1.setText(perabotan.getBahanMaterial());
                txtSpesifik2.setText(perabotan.getDimensiCm());
            }
        } finally {
            sedangIsiForm = false;
        }
    }

    private void aturFieldSpesifik(String kategori) {
        switch (kategori) {
            case "Elektronik":
                lblSpesifik1.setText("Masa Garansi (Bulan)");
                lblSpesifik2.setText("Daya (Watt)");
                txtSpesifik1.setToolTipText("Angka bulat >= 0, contoh: 12");
                txtSpesifik2.setToolTipText("Angka watt >= 0, contoh: 65");
                break;
            case "Makanan":
                lblSpesifik1.setText("Tgl Expired (YYYY-MM-DD)");
                lblSpesifik2.setText("Berat (Gram)");
                txtSpesifik1.setToolTipText("Format YYYY-MM-DD, contoh: 2027-09-30");
                txtSpesifik2.setToolTipText("Angka gram > 0, contoh: 250");
                break;
            case "Minuman":
                lblSpesifik1.setText("Tgl Expired (YYYY-MM-DD)");
                lblSpesifik2.setText("Suhu Simpan");
                txtSpesifik1.setToolTipText("Format YYYY-MM-DD, contoh: 2026-05-20");
                txtSpesifik2.setToolTipText("Contoh: Suhu Ruang / Dingin");
                break;
            case "Perabotan":
                lblSpesifik1.setText("Bahan Material");
                lblSpesifik2.setText("Dimensi (cm)");
                txtSpesifik1.setToolTipText("Contoh: Triplek & Besi");
                txtSpesifik2.setToolTipText("Contoh: 120x50x180");
                break;
        }
    }

    private Barang buildBarangFromForm(String kode) {
        String nama = txtNama.getText().trim();
        String spesifik1 = txtSpesifik1.getText().trim();
        String spesifik2 = txtSpesifik2.getText().trim();
        String kategori = cmbKategori.getSelectedItem().toString();

        if (kode.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kode barang harus diisi");
            return null;
        }
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama barang harus diisi");
            return null;
        }
        if (txtStok.getText().trim().isEmpty() || txtHarga.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Stok dan harga satuan harus diisi");
            return null;
        }

        int stok;
        try {
            stok = Integer.parseInt(txtStok.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Stok harus berupa angka bulat >= 0");
            return null;
        }
        if (stok < 0) {
            JOptionPane.showMessageDialog(this, "Stok harus berupa angka bulat >= 0");
            return null;
        }

        double harga;
        try {
            harga = Double.parseDouble(txtHarga.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Harga satuan harus berupa angka >= 0");
            return null;
        }
        if (harga < 0) {
            JOptionPane.showMessageDialog(this, "Harga satuan harus berupa angka >= 0");
            return null;
        }

        if (spesifik1.isEmpty() || spesifik2.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Field spesifik kategori " + kategori + " harus diisi");
            return null;
        }

        switch (kategori) {
            case "Elektronik": {
                int garansi;
                try {
                    garansi = Integer.parseInt(spesifik1);
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Masa garansi harus berupa angka bulat >= 0");
                    return null;
                }
                if (garansi < 0) {
                    JOptionPane.showMessageDialog(this, "Masa garansi harus berupa angka bulat >= 0");
                    return null;
                }
                int daya;
                try {
                    daya = Integer.parseInt(spesifik2);
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Daya harus berupa angka bulat >= 0");
                    return null;
                }
                if (daya < 0) {
                    JOptionPane.showMessageDialog(this, "Daya harus berupa angka bulat >= 0");
                    return null;
                }
                return new BarangElektronik(kode, nama, stok, harga, garansi, daya);
            }
            case "Makanan": {
                LocalDate tanggal;
                try {
                    tanggal = LocalDate.parse(spesifik1);
                } catch (DateTimeParseException e) {
                    JOptionPane.showMessageDialog(this, "Tanggal expired harus berformat YYYY-MM-DD");
                    return null;
                }
                double berat;
                try {
                    berat = Double.parseDouble(spesifik2);
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Berat harus berupa angka > 0");
                    return null;
                }
                if (berat <= 0) {
                    JOptionPane.showMessageDialog(this, "Berat harus berupa angka > 0");
                    return null;
                }
                return new BarangMakanan(kode, nama, stok, harga, tanggal, berat);
            }
            case "Minuman": {
                LocalDate tanggal;
                try {
                    tanggal = LocalDate.parse(spesifik1);
                } catch (DateTimeParseException e) {
                    JOptionPane.showMessageDialog(this, "Tanggal expired harus berformat YYYY-MM-DD");
                    return null;
                }
                return new BarangMinuman(kode, nama, stok, harga, tanggal, spesifik2);
            }
            default:
                return new BarangPerabotan(kode, nama, stok, harga, spesifik1, spesifik2);
        }
    }

    private void loadDataFromDatabase() {
        try {
            daftarBarang = BarangController.getAllBarang();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + e.getMessage());
        }
        refreshTable();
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
        txtKode.setEditable(true);
        kodeTerpilih = null;
        tblBarang.clearSelection();

        sedangIsiForm = true;
        try {
            cmbKategori.setSelectedIndex(0);
            aturFieldSpesifik("Elektronik");
        } finally {
            sedangIsiForm = false;
        }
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
        btnEdit = new javax.swing.JButton();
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
        btnKurangiStok1 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        cmbKategori.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Elektronik", "Makanan", "Minuman", "Perabotan" }));
        cmbKategori.addActionListener(this::cmbKategoriActionPerformed);

        btnTambah.setText("Tambah Barang");
        btnTambah.addActionListener(this::btnTambahActionPerformed);

        btnEdit.setText("Edit Barang");
        btnEdit.addActionListener(this::btnEditActionPerformed);

        btnCekKelayakan.setText("Cek Kelayakan");
        btnCekKelayakan.addActionListener(this::btnCekKelayakanActionPerformed);

        lblSpesifik1.setText("Masa Garansi (Bulan)");

        lblSpesifik2.setText("Daya (Watt)");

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

        btnKurangiStok1.setText("Clear");
        btnKurangiStok1.addActionListener(this::btnClearActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 679, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(txtStok, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(layout.createSequentialGroup()
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(lblSpesifik1, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(lblSpesifik2, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGap(152, 152, 152)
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
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnTambah)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnTambah1)
                                .addGap(18, 18, 18)
                                .addComponent(btnEdit)
                                .addGap(18, 18, 18)
                                .addComponent(btnCekKelayakan)
                                .addGap(18, 18, 18)
                                .addComponent(btnKurangiStok1)))
                        .addGap(0, 0, Short.MAX_VALUE)))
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
                    .addComponent(btnEdit)
                    .addComponent(btnCekKelayakan)
                    .addComponent(btnKurangiStok1)
                    .addComponent(btnTambah1))
                .addGap(77, 77, 77)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cmbKategoriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbKategoriActionPerformed
        // TODO add your handling code here:
        String kategori = cmbKategori.getSelectedItem().toString();
        aturFieldSpesifik(kategori);
        if (!sedangIsiForm) {
            txtSpesifik1.setText("");
            txtSpesifik2.setText("");
        }
    }//GEN-LAST:event_cmbKategoriActionPerformed

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        // TODO add your handling code here:
        if (kodeTerpilih != null) {
            JOptionPane.showMessageDialog(this, "Sedang dalam mode edit. Klik Clear sebelum menambah barang baru");
            return;
        }

        Barang barang = buildBarangFromForm(txtKode.getText().trim());
        if (barang == null) {
            return;
        }

        try {
            if (BarangController.tambahBarang(barang)) {
                JOptionPane.showMessageDialog(this, "Barang berhasil ditambahkan");
                resetForm();
                loadDataFromDatabase();
            } else {
                JOptionPane.showMessageDialog(this, "Barang gagal ditambahkan");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan data: " + e.getMessage());
        }
    }//GEN-LAST:event_btnTambahActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        if (kodeTerpilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih barang pada tabel terlebih dahulu");
            return;
        }

        Barang barang = buildBarangFromForm(kodeTerpilih);
        if (barang == null) {
            return;
        }

        try {
            if (BarangController.updateBarang(barang)) {
                JOptionPane.showMessageDialog(this, "Barang berhasil diperbarui");
                resetForm();
                loadDataFromDatabase();
            } else {
                JOptionPane.showMessageDialog(this, "Barang gagal diperbarui");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memperbarui data: " + e.getMessage());
        }
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnCekKelayakanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCekKelayakanActionPerformed
        // TODO add your handling code here:
        int row = tblBarang.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih barang pada tabel terlebih dahulu");
            return;
        }
        String kode = tableModel.getValueAt(row, 0).toString();

        try {
            Barang barang = BarangController.findByID(kode);
            if (barang == null) {
                JOptionPane.showMessageDialog(this, "Barang tidak ditemukan");
                return;
            }
            String info = barang.getNamaBarang()
                    + "\n" + barang.getInfoSpesifik()
                    + "\nStok: " + barang.getStok()
                    + "\nStatus: " + (barang.cekKelayakan() ? "Layak" : "Tidak Layak");
            JOptionPane.showMessageDialog(this, info, "Cek Kelayakan", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal mengambil data: " + e.getMessage());
        }
    }//GEN-LAST:event_btnCekKelayakanActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        // TODO add your handling code here:
        int row = tblBarang.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih barang pada tabel terlebih dahulu");
            return;
        }
        String kode = tableModel.getValueAt(row, 0).toString();

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus barang dengan kode " + kode + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        try {
            if (BarangController.hapusBarang(kode)) {
                JOptionPane.showMessageDialog(this, "Barang berhasil dihapus");
                loadDataFromDatabase();
            } else {
                JOptionPane.showMessageDialog(this, "Barang gagal dihapus");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus data: " + e.getMessage());
        }
    }//GEN-LAST:event_btnHapusActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        // TODO add your handling code here:
        resetForm();
    }//GEN-LAST:event_btnClearActionPerformed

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
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnKurangiStok1;
    private javax.swing.JButton btnTambah;
    private javax.swing.JButton btnTambah1;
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
