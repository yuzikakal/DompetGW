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
public class KategoriDAO {

    public int tambah(Kategori k) throws SQLException {
        String sql = "INSERT INTO kategori (id_kategori, nama_kategori, tipe) VALUES (?, ?, ?)";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, k.getIdKategori());
            ps.setString(2, k.getNamaKategori());
            ps.setString(3, k.getTipe());
            return ps.executeUpdate();
        }
    }

    public List<Kategori> ambilSemua() throws SQLException {
        List<Kategori> list = new ArrayList<>();
        String sql = "SELECT * FROM kategori";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Kategori(
                        rs.getString("id_kategori"),
                        rs.getString("nama_kategori"),
                        rs.getString("tipe")
                ));
            }
        }
        return list;
    }

    public Kategori ambilById(String id) throws SQLException {
        String sql = "SELECT * FROM kategori WHERE id_kategori = ?";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Kategori(
                        rs.getString("id_kategori"),
                        rs.getString("nama_kategori"),
                        rs.getString("tipe")
                    );
                }
            }
        }
        return null;
    }

    public boolean cariById(String id) throws SQLException {
        String sql = "SELECT id_kategori FROM kategori WHERE id_kategori = ?";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int updateData(Kategori k) throws SQLException {
        String sql = "UPDATE kategori SET nama_kategori = ?, tipe = ? WHERE id_kategori = ?";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, k.getNamaKategori());
            ps.setString(2, k.getTipe());
            ps.setString(3, k.getIdKategori());
            return ps.executeUpdate();
        }
    }

    public int hapus(String id) throws SQLException {
        String sql = "DELETE FROM kategori WHERE id_kategori = ?";
        try (Connection conn = KoneksiDB.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate();
        }
    }
}
