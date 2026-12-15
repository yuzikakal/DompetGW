/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dompetgw;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author yuzika
 */
public class DompetDAO {

    // INSERT (Tambah Dompet)
    public int tambah(Dompet d) throws SQLException {
        String sql = "INSERT INTO dompet (id_dompet, nama_dompet, saldo) VALUES (?, ?, ?)";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getIdDompet());
            ps.setString(2, d.getNamaDompet());
            ps.setInt(3, d.getSaldo());
            return ps.executeUpdate();
        }
    }

    // SELECT ALL (Ambil semua dompet untuk tabel)
    public List<Dompet> ambilSemua() throws SQLException {
        List<Dompet> list = new ArrayList<>();
        String sql = "SELECT * FROM dompet";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Dompet(
                        rs.getString("id_dompet"),
                        rs.getString("nama_dompet"),
                        rs.getInt("saldo")
                ));
            }
        }
        return list;
    }
    
    // SELECT BY ID (Ambil data dompet untuk form)
    public Dompet ambilById(String id) throws SQLException {
        String sql = "SELECT * FROM dompet WHERE id_dompet = ?";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Dompet(
                        rs.getString("id_dompet"),
                        rs.getString("nama_dompet"),
                        rs.getInt("saldo")
                    );
                }
            }
        }
        return null;
    }

    // SELECT BY ID (Untuk cek apakah ID sudah dipakai)
    public boolean cariById(String id) throws SQLException {
        String sql = "SELECT id_dompet FROM dompet WHERE id_dompet = ?";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // UPDATE (Ubah Nama Dompet / Saldo)
    public int updateData(Dompet d) throws SQLException {
        String sql = "UPDATE dompet SET nama_dompet = ?, saldo = ? WHERE id_dompet = ?";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getNamaDompet());
            ps.setInt(2, d.getSaldo());
            ps.setString(3, d.getIdDompet());
            return ps.executeUpdate();
        }
    }

    // DELETE (Hapus Dompet)
    public int hapus(String id) throws SQLException {
        String sql = "DELETE FROM dompet WHERE id_dompet = ?";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate();
        }
    }
}
