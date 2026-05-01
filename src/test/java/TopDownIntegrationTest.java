import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * =============================================================================
 * PENGUJIAN TOP-DOWN INTEGRATION TESTING
 * =============================================================================
 * Pengujian dimulai dari modul level tertinggi (UserAuth) lalu secara bertahap
 * menambahkan modul di bawahnya. Modul yang belum diuji digantikan oleh STUB.
 *
 * URUTAN PENGUJIAN:
 * Tahap 1: UserAuth saja (diuji murni)
 * Tahap 2: UserAuth + BookCatalog (stub untuk BorrowingService & ReturnService)
 * Tahap 3: UserAuth + BookCatalog + BorrowingService (stub untuk ReturnService)
 * Tahap 4: Semua modul nyata, tidak ada stub
 *
 * STUB adalah implementasi palsu yang menggantikan modul asli. Stub memberikan
 * respons yang sudah diprediksi agar modul yang sedang diuji dapat berfungsi.
 * =============================================================================
 */
public class TopDownIntegrationTest {

    // =========================================================================
    // DEFINISI STUB (kelas dalam/inner class)
    // =========================================================================

    /**
     * STUB untuk BookCatalog.
     * Menggantikan BookCatalog asli dengan perilaku yang sudah ditentukan.
     * Digunakan pada Tahap 1 saat BookCatalog belum diintegrasikan.
     */
    static class BookCatalogStub extends BookCatalog {
        private boolean shouldBeAvailable;

        public BookCatalogStub(boolean available) {
            this.shouldBeAvailable = available;
        }

        @Override
        public boolean isAvailable(String isbn) {
            // Stub selalu mengembalikan nilai yang sudah ditentukan
            return shouldBeAvailable;
        }

        @Override
        public boolean decreaseStock(String isbn) {
            return shouldBeAvailable;
        }

        @Override
        public void increaseStock(String isbn) {
            // Tidak melakukan apa-apa (stub)
        }

        @Override
        public String getTitle(String isbn) {
            return "Buku Stub [" + isbn + "]";
        }

        @Override
        public int getStock(String isbn) {
            return shouldBeAvailable ? 5 : 0;
        }
    }

    /**
     * STUB untuk BorrowingService.
     * Menggantikan BorrowingService asli agar ReturnService dapat diuji
     * tanpa bergantung pada implementasi nyata BorrowingService.
     */
    static class BorrowingServiceStub extends BorrowingService {
        private boolean hasBorrow;
        private String stubIsbn;

        public BorrowingServiceStub(BookCatalog catalog, boolean hasBorrow, String isbn) {
            super(catalog);
            this.hasBorrow = hasBorrow;
            this.stubIsbn = isbn;
        }

        @Override
        public boolean hasBorrowed(String username) {
            return hasBorrow;
        }

        @Override
        public String getBorrowedIsbn(String username) {
            return hasBorrow ? stubIsbn : null;
        }

        @Override
        public void clearBorrow(String username) {
            hasBorrow = false;
        }
    }

    // =========================================================================
    // TAHAP 1: Hanya modul UserAuth (modul tertinggi)
    // =========================================================================

    private UserAuth userAuth;

    @Before
    public void setUp() {
        userAuth = new UserAuth();
    }

    /**
     * Test Case TD-01 (Tahap 1): Pengujian modul UserAuth secara mandiri.
     * Pada tahap ini, modul di bawahnya belum diintegrasikan sama sekali.
     */
    @Test
    public void tahap1_LoginBerhasil() {
        boolean result = userAuth.login("admin", "admin123");
        assertTrue("Login admin harus berhasil", result);
        assertEquals("Nama pengguna aktif harus 'admin'", "admin", userAuth.getLoggedInUser());
    }

    @Test
    public void tahap1_LoginGagal() {
        boolean result = userAuth.login("admin", "salah");
        assertFalse("Login harus gagal dengan password salah", result);
        assertNull("Tidak ada pengguna yang login", userAuth.getLoggedInUser());
    }

    @Test
    public void tahap1_Logout() {
        userAuth.login("member", "member123");
        assertTrue("Harus login sebelum logout", userAuth.isLoggedIn());
        userAuth.logout();
        assertFalse("Status login harus false setelah logout", userAuth.isLoggedIn());
    }

    // =========================================================================
    // TAHAP 2: UserAuth + BookCatalog (Stub untuk BorrowingService)
    // =========================================================================

    /**
     * Test Case TD-02 (Tahap 2): UserAuth diintegrasikan dengan BookCatalog nyata.
     * BorrowingService masih menggunakan stub karena belum diintegrasikan.
     */
    @Test
    public void tahap2_LoginLaluCekKatalog_BukuTersedia() {
        // Gunakan BookCatalog nyata
        BookCatalog catalog = new BookCatalog();
        catalog.addBook("ISBN-101", "Rekayasa Perangkat Lunak", "Pressman", 2);

        // UserAuth sudah nyata
        boolean loginOk = userAuth.login("member", "member123");
        assertTrue("Login harus berhasil", loginOk);

        // Cek katalog setelah login
        boolean available = catalog.isAvailable("ISBN-101");
        assertTrue("Buku harus tersedia di katalog", available);
    }

    @Test
    public void tahap2_CekKatalog_BukuTidakTersedia() {
        BookCatalog catalog = new BookCatalog();
        catalog.addBook("ISBN-102", "Kecerdasan Buatan", "Russell", 0);

        boolean available = catalog.isAvailable("ISBN-102");
        assertFalse("Buku dengan stok 0 tidak seharusnya tersedia", available);
    }

    @Test
    public void tahap2_StokBerkurangSetelahPinjam() {
        BookCatalog catalog = new BookCatalog();
        catalog.addBook("ISBN-103", "Jaringan Komputer", "Tanenbaum", 3);

        // Simulasi penurunan stok (stub meminjam buku)
        catalog.decreaseStock("ISBN-103");
        assertEquals("Stok harus berkurang menjadi 2", 2, catalog.getStock("ISBN-103"));
    }

    // =========================================================================
    // TAHAP 3: UserAuth + BookCatalog + BorrowingService (nyata)
    // =========================================================================

    /**
     * Test Case TD-03 (Tahap 3): BorrowingService nyata mulai diintegrasikan.
     * ReturnService masih belum perlu diuji di tahap ini.
     * Stub BookCatalog digunakan untuk skenario tertentu.
     */
    @Test
    public void tahap3_PeminjamanBerhasil_DenganCatalogNyata() {
        BookCatalog catalog = new BookCatalog();
        catalog.addBook("ISBN-201", "Sistem Operasi", "Silberschatz", 1);
        BorrowingService borrowing = new BorrowingService(catalog);

        userAuth.login("member", "member123");
        boolean result = borrowing.borrowBook("member", "ISBN-201", "05-05-2025");

        assertTrue("Peminjaman harus berhasil", result);
        assertTrue("Pengguna harus memiliki peminjaman aktif", borrowing.hasBorrowed("member"));
        assertEquals("Stok harus berkurang menjadi 0", 0, catalog.getStock("ISBN-201"));
    }

    @Test
    public void tahap3_PeminjamanGagal_DenganStubCatalog() {
        // Gunakan STUB katalog yang selalu mengembalikan "tidak tersedia"
        BookCatalogStub stubCatalog = new BookCatalogStub(false);
        BorrowingService borrowing = new BorrowingService(stubCatalog);

        userAuth.login("member", "member123");
        boolean result = borrowing.borrowBook("member", "ISBN-999", "05-05-2025");

        assertFalse("Peminjaman harus gagal karena stub katalog menolak", result);
        assertFalse("Tidak ada peminjaman aktif", borrowing.hasBorrowed("member"));
    }

    // =========================================================================
    // TAHAP 4: Semua modul nyata (tidak ada stub sama sekali)
    // =========================================================================

    /**
     * Test Case TD-04 (Tahap 4): Integrasi penuh semua modul.
     * Ini adalah tahap akhir top-down di mana tidak ada lagi stub yang digunakan.
     */
    @Test
    public void tahap4_AliranPenuh_SemuaModulNyata() {
        BookCatalog catalog = new BookCatalog();
        catalog.addBook("ISBN-301", "Manajemen Proyek TI", "Hughes", 2);

        BorrowingService borrowing = new BorrowingService(catalog);
        ReturnService returning = new ReturnService(borrowing, catalog);

        // Login
        userAuth.login("admin", "admin123");
        assertTrue("Admin harus berhasil login", userAuth.isLoggedIn());

        // Pinjam
        assertTrue("Peminjaman harus berhasil", borrowing.borrowBook("admin", "ISBN-301", "05-05-2025"));

        // Kembalikan
        assertTrue("Pengembalian harus berhasil", returning.returnBook("admin"));
        assertFalse("Tidak ada peminjaman aktif setelah dikembalikan", borrowing.hasBorrowed("admin"));
        assertEquals("Stok harus kembali ke 2", 2, catalog.getStock("ISBN-301"));
    }

    @Test
    public void tahap4_PengembalianGagal_TidakAdaPeminjaman() {
        BookCatalog catalog = new BookCatalog();
        BorrowingService borrowing = new BorrowingService(catalog);
        ReturnService returning = new ReturnService(borrowing, catalog);

        // Coba kembalikan tanpa ada peminjaman (harus gagal)
        boolean result = returning.returnBook("admin");
        assertFalse("Pengembalian harus gagal jika tidak ada peminjaman aktif", result);
    }
}
