/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dompetgw;

/**
 *
 * @author yuzika
 */
public class Kategori {
    private String idKategori;
    private String namaKategori;
    private String tipe;

    public Kategori(String idKategori, String namaKategori, String tipe) {
        this.idKategori = idKategori;
        this.namaKategori = namaKategori;
        this.tipe = tipe;
    }

    public String getIdKategori() { return idKategori; }
    public void setIdKategori(String idKategori) { this.idKategori = idKategori; }

    public String getNamaKategori() { return namaKategori; }
    public void setNamaKategori(String namaKategori) { this.namaKategori = namaKategori; }

    public String getTipe() { return tipe; }
    public void setTipe(String tipe) { this.tipe = tipe; }

    // Penting untuk ComboBox di form Transaksi nanti
    @Override
    public String toString() {
        return idKategori + " - " + namaKategori + " (" + tipe + ")";
    }
}
