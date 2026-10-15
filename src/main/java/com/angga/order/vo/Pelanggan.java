package com.angga.order.vo;

public class Pelanggan {

  private Long id;
  private String nama;
  private String alamat;
  private String email;

  private JenisKelamin jenis_kelamin;

  public Pelanggan() {
  }

  public Pelanggan(Long id, String nama, String alamat, String email, JenisKelamin jenis_kelamin) {
    this.id = id;
    this.nama = nama;
    this.alamat = alamat;
    this.email = email;
    this.jenis_kelamin = jenis_kelamin;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getNama() {
    return nama;
  }

  public void setNama(String nama) {
    this.nama = nama;
  }

  public String getAlamat() {
    return alamat;
  }

  public void setAlamat(String alamat) {
    this.alamat = alamat;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public JenisKelamin getJenis_kelamin() {
    return jenis_kelamin;
  }

  public void setJenis_kelamin(JenisKelamin jenis_kelamin) {
    this.jenis_kelamin = jenis_kelamin;
  }
}
