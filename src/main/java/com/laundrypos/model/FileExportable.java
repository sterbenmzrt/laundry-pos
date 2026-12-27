package com.laundrypos.model;

/**
 * Kontrak untuk objek domain yang dapat diformat menjadi representasi berkas teks.
 *
 * <p>Digunakan oleh modul penyimpanan berkas nota ({@code .txt}) pada layanan I/O.</p>
 */
public interface FileExportable {

    /**
     * Mengubah data objek menjadi teks terstruktur yang siap ditulis ke berkas.
     *
     * @return string terformat yang merepresentasikan isi berkas
     */
    String toFileFormat();
}
