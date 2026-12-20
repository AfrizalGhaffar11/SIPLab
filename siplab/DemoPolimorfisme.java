package siplab;

import java.time.LocalDate;

import siplab.model.Alat;
import siplab.model.AlatElektronik;
import siplab.model.AlatNonElektronik;
import siplab.model.Anggota;
import siplab.model.Dosen;
import siplab.model.Mahasiswa;
import siplab.model.Peminjaman;
import siplab.model.Petugas;

/** Contoh polymorphism di konsol (bukti Hari 1): upcasting, overriding, dynamic binding. */
public final class DemoPolimorfisme {

    private DemoPolimorfisme() {
    }

    public static void jalankan() {
        // upcasting: subclass disimpan pada variabel superclass
        Anggota[] anggota = {
            new Mahasiswa(1, "Ahmad Fauzi", "081234567801", "202351001", "Sistem Informasi"),
            new Dosen(2, "Dr. Rina Wulandari", "081234567805", "0601018501", "Sistem Informasi")
        };
        System.out.println("=== Aturan anggota (overriding getBatasPinjam/getLamaPinjam) ===");
        for (Anggota a : anggota) {
            System.out.printf("%-22s batas=%d alat, lama=%d hari%n", a, a.getBatasPinjam(), a.getLamaPinjam());
        }

        Alat osiloskop = new AlatElektronik(1, "AL-001", "Osiloskop Digital", 5);
        Alat obeng = new AlatNonElektronik(2, "AL-005", "Set Obeng Presisi", 8);
        Alat[] alat = {osiloskop, obeng};
        System.out.println("\n=== Denda 2 hari terlambat, 1 unit (dynamic binding) ===");
        for (Alat a : alat) {
            System.out.printf("%-26s Rp%,d%n", a, a.hitungDenda(2, 1));
        }

        // total denda dihitung lewat loop atas Alat tanpa instanceof / if jenis
        Peminjaman p = new Peminjaman(1, LocalDate.of(2026, 12, 1), anggota[0],
                new Petugas(1, "admin", null, "Administrator"), null);
        p.tambahDetail(osiloskop, 1);
        p.tambahDetail(obeng, 1);
        p.kembalikanSemua(LocalDate.of(2026, 12, 6)); // jatuh tempo 4 Des -> terlambat 2 hari
        System.out.println("\n=== Peminjaman " + p.getTanggal() + ", jatuh tempo " + p.getJatuhTempo()
                + ", kembali 2026-12-06 ===");
        System.out.printf("Total denda: Rp%,d (status %s)%n", p.getTotalDenda(), p.getStatus());
    }
}