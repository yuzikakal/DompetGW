package dompetgw;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TransaksiDAO {

    // 1. INSERT Transaksi + UPDATE Saldo Dompet (Revisi: Pakai Pengali)
    public boolean tambah(Transaksi t, String tipeKategori) throws SQLException {
        String sqlInsert = "INSERT INTO transaksi (id_dompet, id_kategori, tanggal, jumlah, keterangan) VALUES (?, ?, ?, ?, ?)";
        // Query statis, tidak ada concat (+ / -)
        String sqlUpdateSaldo = "UPDATE dompet SET saldo = saldo + ? WHERE id_dompet = ?";

        Connection conn = null;
        try {
            conn = KoneksiDB.getKoneksi();
            conn.setAutoCommit(false);

            // Insert Transaksi
            try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                ps.setString(1, t.getIdDompet());
                ps.setString(2, t.getIdKategori());
                ps.setString(3, t.getTanggal());
                ps.setInt(4, t.getJumlah());
                ps.setString(5, t.getKeterangan());
                ps.executeUpdate();
            }

            // Update Saldo (Jumlah dikali 1 atau -1)
            int multiplier = tipeKategori.equalsIgnoreCase("Pemasukan") ? 1 : -1;
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdateSaldo)) {
                ps.setInt(1, t.getJumlah() * multiplier);
                ps.setString(2, t.getIdDompet());
                ps.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) conn.close();
        }
    }

    // 2. UPDATE Transaksi + SESUAIKAN Saldo Dompet (Revisi Baru)
    public boolean ubah(Transaksi t, String tipeKategoriBaru) throws SQLException {
        String sqlUpdateTransaksi = "UPDATE transaksi SET id_dompet=?, id_kategori=?, tanggal=?, jumlah=?, keterangan=? WHERE id_transaksi=?";
        String sqlUpdateSaldo = "UPDATE dompet SET saldo = saldo + ? WHERE id_dompet = ?";
        
        Connection conn = null;
        try {
            conn = KoneksiDB.getKoneksi();
            conn.setAutoCommit(false);

            // A. Ambil data transaksi LAMA untuk membatalkan efek saldo sebelumnya
            String oldDompet = "";
            int oldJumlah = 0;
            int oldMultiplier = 1;
            
            String sqlCariLama = "SELECT t.id_dompet, t.jumlah, k.tipe FROM transaksi t " +
                                 "JOIN kategori k ON t.id_kategori = k.id_kategori WHERE t.id_transaksi = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlCariLama)) {
                ps.setInt(1, t.getIdTransaksi());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        oldDompet = rs.getString("id_dompet");
                        oldJumlah = rs.getInt("jumlah");
                        oldMultiplier = rs.getString("tipe").equalsIgnoreCase("Pemasukan") ? 1 : -1;
                    } else {
                        return false;
                    }
                }
            }

            // B. Kembalikan saldo ke kondisi sebelum transaksi lama (Kalikan -1)
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdateSaldo)) {
                ps.setInt(1, oldJumlah * oldMultiplier * -1); 
                ps.setString(2, oldDompet);
                ps.executeUpdate();
            }

            // C. Terapkan saldo dari transaksi BARU
            int newMultiplier = tipeKategoriBaru.equalsIgnoreCase("Pemasukan") ? 1 : -1;
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdateSaldo)) {
                ps.setInt(1, t.getJumlah() * newMultiplier);
                ps.setString(2, t.getIdDompet());
                ps.executeUpdate();
            }

            // D. Update data di tabel transaksi
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdateTransaksi)) {
                ps.setString(1, t.getIdDompet());
                ps.setString(2, t.getIdKategori());
                ps.setString(3, t.getTanggal());
                ps.setInt(4, t.getJumlah());
                ps.setString(5, t.getKeterangan());
                ps.setInt(6, t.getIdTransaksi());
                ps.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) conn.close();
        }
    }

    // 3. HAPUS TRANSAKSI (Revisi: Pakai Pengali)
    public boolean hapus(int idTransaksi) throws SQLException {
        String sqlCari = "SELECT t.id_dompet, t.jumlah, k.tipe FROM transaksi t " +
                         "JOIN kategori k ON t.id_kategori = k.id_kategori WHERE t.id_transaksi = ?";
        String sqlUpdateSaldo = "UPDATE dompet SET saldo = saldo + ? WHERE id_dompet = ?";
        String sqlDelete = "DELETE FROM transaksi WHERE id_transaksi = ?";

        Connection conn = null;
        try {
            conn = KoneksiDB.getKoneksi();
            conn.setAutoCommit(false);

            String idDompet = "";
            int jumlah = 0;
            int multiplier = 1;

            // A. Cari data sebelum dihapus
            try (PreparedStatement ps = conn.prepareStatement(sqlCari)) {
                ps.setInt(1, idTransaksi);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        idDompet = rs.getString("id_dompet");
                        jumlah = rs.getInt("jumlah");
                        multiplier = rs.getString("tipe").equalsIgnoreCase("Pemasukan") ? 1 : -1;
                    } else {
                        return false;
                    }
                }
            }

            // B. Kembalikan Saldo (Kalikan -1 dari efek aslinya)
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdateSaldo)) {
                ps.setInt(1, jumlah * multiplier * -1);
                ps.setString(2, idDompet);
                ps.executeUpdate();
            }

            // C. Hapus data
            try (PreparedStatement ps = conn.prepareStatement(sqlDelete)) {
                ps.setInt(1, idTransaksi);
                ps.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) conn.close();
        }
    }

    // 4. AMBIL SEMUA DATA (Untuk JTable)
    public List<Object[]> ambilSemua() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT t.id_transaksi, t.tanggal, d.nama_dompet, k.nama_kategori, k.tipe, t.jumlah, t.keterangan, " +
                     "t.id_dompet, t.id_kategori " + // Sembunyikan ini dari tabel nanti (untuk keperluan Edit)
                     "FROM transaksi t JOIN dompet d ON t.id_dompet = d.id_dompet " +
                     "JOIN kategori k ON t.id_kategori = k.id_kategori ORDER BY t.id_transaksi DESC";
                     
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getInt("id_transaksi"),
                    rs.getString("tanggal"),
                    rs.getString("nama_dompet"),
                    rs.getString("nama_kategori"),
                    rs.getString("tipe"),
                    rs.getInt("jumlah"),
                    rs.getString("keterangan"),
                    rs.getString("id_dompet"),    // Index 7 (hidden)
                    rs.getString("id_kategori")   // Index 8 (hidden)
                });
            }
        }
        return list;
    }
}