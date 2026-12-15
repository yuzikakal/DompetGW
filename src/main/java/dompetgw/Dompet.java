/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dompetgw;

/**
 *
 * @author yuzika
 */
public class Dompet {
    private String idDompet;
    private String namaDompet;
    private int saldo;

    public Dompet(String idDompet, String namaDompet, int saldo) {
        this.idDompet = idDompet;
        this.namaDompet = namaDompet;
        this.saldo = saldo;
    }

    public String getIdDompet() { return idDompet; }
    public void setIdDompet(String idDompet) { this.idDompet = idDompet; }

    public String getNamaDompet() { return namaDompet; }
    public void setNamaDompet(String namaDompet) { this.namaDompet = namaDompet; }

    public int getSaldo() { return saldo; }
    public void setSaldo(int saldo) { this.saldo = saldo; }

    // Ini PENTING agar ComboBox di Form Transaksi nanti menampilkan nama dompet
    @Override
    public String toString() {
        return idDompet + " - " + namaDompet; 
    }
}