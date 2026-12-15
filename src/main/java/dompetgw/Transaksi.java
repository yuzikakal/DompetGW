/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dompetgw;

/**
 *
 * @author yuzika
 */
public class Transaksi {
    private int idTransaksi;
    private String idDompet;
    private String idKategori;
    private String tanggal;
    private int jumlah;
    private String keterangan;

    public Transaksi(int idTransaksi, String idDompet, String idKategori, String tanggal, int jumlah, String keterangan) {
        this.idTransaksi = idTransaksi;
        this.idDompet = idDompet;
        this.idKategori = idKategori;
        this.tanggal = tanggal;
        this.jumlah = jumlah;
        this.keterangan = keterangan;
    }

    // Getter & Setter
    public int getIdTransaksi() { return idTransaksi; }
    public String getIdDompet() { return idDompet; }
    public String getIdKategori() { return idKategori; }
    public String getTanggal() { return tanggal; }
    public int getJumlah() { return jumlah; }
    public String getKeterangan() { return keterangan; }
}
