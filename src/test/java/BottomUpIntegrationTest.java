import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * =============================================================================
 * PENGUJIAN BOTTOM-UP INTEGRATION TESTING
 * =============================================================================
 * Pengujian dimulai dari modul level terendah (ReturnService/Pembayaran analog)
 * lalu secara bertahap naik ke modul yang lebih tinggi. Modul yang belum
 * diintegrasikan digantikan oleh DRIVER.
 *
 * URUTAN PENGUJIAN (dari bawah ke atas):
 * Tahap 1: ReturnService (modul terendah, diuji dengan Driver)
 * Tahap 2: BorrowingService + ReturnService (Driver untuk UserAuth)
 * Tahap 3: BookCatalog + BorrowingService + ReturnService
 * Tahap 4: Semua modul lengkap (UserAuth ikut diintegrasikan)
 *
 * DRIVER adalah kode pengganti modul pemanggil (level atas) yang belum ada.
 * Driver memanggil modul yang sedang diuji dengan data pengujian yang sudah
 * ditentukan, mensimulasikan peran modul di atasnya.
 * =============================================================================
 */
public class BottomUpIntegrationTest {

    // =========================================================================
    // DEFINISI DRIVER (kelas pembantu simulasi)
    // =========================================================================

    /**
     * DRIVER untuk BorrowingService.
     * Mensimulasikan peran modul UserAuth (level atas) yang memanggil
     * BorrowingService. Digunakan sebelum UserAuth diintegrasikan.
     */
    static class BorrowingServiceDriver {
        private BorrowingService service;

        public BorrowingServiceDriver(BorrowingService service) {
            this.service = service;
        }

        /**
         * Simulasi: pengguna yang sudah "login" (diwakilkan driver) melakukan peminjaman.
         */
        public boolean simulateBorrow(String simulatedUser, String isbn) {
            // Driver langsung memanggil service tanpa validasi login
            // (karena UserAuth belum ada di tahap ini)
            return service.borrowBook(simulatedUser, isbn, "05-05-2025");
        }
    }

    /**
     * DRIVER untuk ReturnService.
     * Mensimulasikan peran modul BorrowingService (level atas) yang memanggil
     * ReturnService. Digunakan sebelum BorrowingService diintegrasikan.
     */
    static class ReturnServiceDriver {
        private ReturnService service;

        public ReturnServiceDriver(ReturnService service) {
            this.service = service;
        }

        /**
         * Simulasi: modul yang lebih tinggi meminta ReturnService memproses pengembalian.
         */
        public boolean simulateReturn(String simulatedUser) {
            return service.returnBook(simulatedUser);
        }
    }

    // =========================================================================
    // TAHAP 1: Modul ReturnService (level terendah)
    // Semua dependensi sudah nyata karena ReturnService butuh BorrowingService
    // dan BookCatalog. Kita uji logika internalnya dulu.
    // =========================================================================

    private BookCatalog catalog;
    private BorrowingService borrowingService;
    private ReturnService returnService;

    @Before
    public void setUp() {
        catalog = new BookCatalog();
        catalog.addBook("ISBN-A01", "Pemrograman Berorientasi Objek", "Deitel", 2);
        catalog.addBook("ISBN-A02", "Struktur Data dengan Java", "Karumanchi", 1);

        borrowingService = new BorrowingService(catalog);
        returnService = new ReturnService(borrowingService, catalog);
    }

    /**
     * Test Case BU-01 (Tahap 1): Uji ReturnService murni.
     * Sebelum ReturnService bisa mengembalikan, harus ada peminjaman aktif.
     * Di tahap ini kita langsung set-up state peminjaman tanpa melalui UserAuth.
     */
    @Test
    public void tahap1_ReturnService_PengembalianBerhasil() {
        // Setup langsung (tidak melalui UserAuth — masih di level bawah)
        borrowingService.borrowBook("testuser", "ISBN-A01", "01-05-2025");

        // Uji ReturnService
        boolean result = returnService.returnBook("testuser");
        assertTrue("Pengembalian harus berhasil", result);
        assertFalse("Tidak boleh ada peminjaman aktif setelah dikembalikan",
                borrowingService.hasBorrowed("testuser"));
    }

    @Test
    public void tahap1_ReturnService_PengembalianGagalTidakAdaPeminjaman() {
        // Tidak ada peminjaman sebelumnya
        boolean result = returnService.returnBook("testuser");
        assertFalse("Pengembalian harus gagal jika tidak ada peminjaman aktif", result);
    }

    @Test
    public void tahap1_ReturnService_StokBertambahSetelahKembali() {
        borrowingService.borrowBook("testuser", "ISBN-A01", "01-05-2025");
        assertEquals("Stok harus 1 setelah dipinjam", 1, catalog.getStock("ISBN-A01"));

        returnService.returnBook("testuser");
        assertEquals("Stok harus kembali ke 2 setelah dikembalikan", 2, catalog.getStock("ISBN-A01"));
    }

    @Test
    public void tahap1_ReturnService_StrukKonfirmasiValid() {
        String receipt = returnService.generateReturnReceipt("testuser", "ISBN-A01");
        assertTrue("Struk harus memuat nama pengguna", receipt.contains("testuser"));
        assertTrue("Struk harus memuat judul buku", receipt.contains("Pemrograman Berorientasi Objek"));
    }

    // =========================================================================
    // TAHAP 2: BorrowingService + ReturnService
    // Uji integrasi antara dua modul bawah ini. UserAuth belum terlibat.
    // DRIVER mensimulasikan peran UserAuth.
    // =========================================================================

    /**
     * Test Case BU-02 (Tahap 2): BorrowingService dan ReturnService diuji bersama.
     * Driver digunakan untuk mensimulasikan panggilan dari UserAuth.
     */
    @Test
    public void tahap2_BorrowingDanReturn_AliranLengkap() {
        // Gunakan driver untuk mensimulasikan UserAuth yang memanggil BorrowingService
        BorrowingServiceDriver borrowDriver = new BorrowingServiceDriver(borrowingService);
        ReturnServiceDriver returnDriver = new ReturnServiceDriver(returnService);

        // Simulasi "pengguna sudah login" melalui driver
        boolean borrowed = borrowDriver.simulateBorrow("user_driver", "ISBN-A02");
        assertTrue("Driver harus berhasil mensimulasikan peminjaman", borrowed);
        assertEquals("Stok harus berkurang menjadi 0", 0, catalog.getStock("ISBN-A02"));

        // Kembalikan melalui driver
        boolean returned = returnDriver.simulateReturn("user_driver");
        assertTrue("Driver harus berhasil mensimulasikan pengembalian", returned);
        assertEquals("Stok harus kembali ke 1", 1, catalog.getStock("ISBN-A02"));
    }

    @Test
    public void tahap2_BorrowingService_GagalJikaBukuTidakAda() {
        BorrowingServiceDriver driver = new BorrowingServiceDriver(borrowingService);
        boolean result = driver.simulateBorrow("user_driver", "ISBN-TIDAK-ADA");
        assertFalse("Peminjaman harus gagal untuk ISBN yang tidak terdaftar", result);
    }

    // =========================================================================
    // TAHAP 3: BookCatalog + BorrowingService + ReturnService
    // Uji integrasi tiga modul bawah. UserAuth masih digantikan driver.
    // =========================================================================

    /**
     * Test Case BU-03 (Tahap 3): Tiga modul bawah diuji bersama.
     * Fokus pada validasi sinkronisasi stok antara BorrowingService dan BookCatalog.
     */
    @Test
    public void tahap3_TigaModul_ManajemenStokKonsisten() {
        // Tambah lebih banyak data ke katalog
        catalog.addBook("ISBN-B01", "Cloud Computing", "Buyya", 3);
        catalog.addBook("ISBN-B02", "Keamanan Jaringan", "Stallings", 2);

        // User 1 pinjam ISBN-B01
        borrowingService.borrowBook("user1", "ISBN-B01", "01-05-2025");
        assertEquals("Stok ISBN-B01 harus berkurang", 2, catalog.getStock("ISBN-B01"));

        // User 2 pinjam ISBN-B02
        borrowingService.borrowBook("user2", "ISBN-B02", "01-05-2025");
        assertEquals("Stok ISBN-B02 harus berkurang", 1, catalog.getStock("ISBN-B02"));

        // User 1 kembalikan
        returnService.returnBook("user1");
        assertEquals("Stok ISBN-B01 harus kembali ke 3", 3, catalog.getStock("ISBN-B01"));

        // User 2 kembalikan
        returnService.returnBook("user2");
        assertEquals("Stok ISBN-B02 harus kembali ke 2", 2, catalog.getStock("ISBN-B02"));
    }

    @Test
    public void tahap3_CatalogMenolak_BorrowingIkutGagal() {
        // Buku dengan stok 0 — katalog harus menolak, BorrowingService harus ikut gagal
        catalog.addBook("ISBN-B03", "Buku Langka", "Penulis", 0);

        boolean result = borrowingService.borrowBook("user1", "ISBN-B03", "01-05-2025");
        assertFalse("Peminjaman harus gagal karena stok di katalog = 0", result);
        assertFalse("Tidak boleh ada peminjaman aktif yang tercatat", borrowingService.hasBorrowed("user1"));
    }

    // =========================================================================
    // TAHAP 4: Semua modul (UserAuth diintegrasikan)
    // Ini adalah tahap puncak bottom-up: UserAuth mulai bergabung.
    // =========================================================================

    /**
     * Test Case BU-04 (Tahap 4): Integrasi penuh semua modul.
     * UserAuth kini nyata, tidak ada lagi driver yang diperlukan.
     */
    @Test
    public void tahap4_IntegrasiFull_LoginDanPeminjamanDanPengembalian() {
        UserAuth auth = new UserAuth();

        // Login terlebih dahulu
        boolean loginOk = auth.login("member", "member123");
        assertTrue("Login harus berhasil", loginOk);

        // Hanya lanjutkan peminjaman jika sudah login
        if (auth.isLoggedIn()) {
            boolean borrowed = borrowingService.borrowBook("member", "ISBN-A01", "05-05-2025");
            assertTrue("Peminjaman harus berhasil setelah login", borrowed);

            boolean returned = returnService.returnBook("member");
            assertTrue("Pengembalian harus berhasil", returned);
        }

        assertFalse("Tidak ada peminjaman aktif di akhir alur", borrowingService.hasBorrowed("member"));
    }

    @Test
    public void tahap4_AksesDitolak_JikaLoginGagal() {
        UserAuth auth = new UserAuth();

        // Login gagal
        boolean loginOk = auth.login("member", "passwordSalah");
        assertFalse("Login harus gagal", loginOk);

        // Karena tidak login, peminjaman tidak boleh diproses
        // (Ini disimulasikan dengan tidak memanggil borrowBook jika !isLoggedIn())
        assertFalse("Sistem tidak boleh memproses peminjaman tanpa login", auth.isLoggedIn());
    }
}
