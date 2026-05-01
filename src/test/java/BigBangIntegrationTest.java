import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * =============================================================================
 * PENGUJIAN BIG BANG INTEGRATION TESTING
 * =============================================================================
 * Semua modul (UserAuth, BookCatalog, BorrowingService, ReturnService) langsung
 * diuji secara bersamaan tanpa stub maupun driver. Ini mencerminkan pendekatan
 * Big Bang di mana seluruh sistem dirakit sekaligus sebelum diuji.
 *
 * Kelemahan yang akan terlihat: jika ada error, sulit dipastikan modul mana
 * yang menjadi penyebab karena semua modul aktif sekaligus.
 * =============================================================================
 */
public class BigBangIntegrationTest {

    // Semua modul dideklarasikan sebagai instance variable
    private UserAuth userAuth;
    private BookCatalog bookCatalog;
    private BorrowingService borrowingService;
    private ReturnService returnService;

    /**
     * Metode setUp dijalankan sebelum setiap test case.
     * Semua modul diinisialisasi dan disambungkan sekaligus.
     */
    @Before
    public void setUp() {
        // Inisialisasi semua modul sekaligus (Big Bang)
        userAuth = new UserAuth();
        bookCatalog = new BookCatalog();
        borrowingService = new BorrowingService(bookCatalog);
        returnService = new ReturnService(borrowingService, bookCatalog);

        // Tambahkan data awal ke katalog buku
        bookCatalog.addBook("ISBN-001", "Pemrograman Java", "Budi Santoso", 3);
        bookCatalog.addBook("ISBN-002", "Basis Data Lanjutan", "Siti Rahayu", 1);
        bookCatalog.addBook("ISBN-003", "Algoritma & Struktur Data", "Ahmad Fauzi", 0); // Stok habis
    }

    /**
     * Test Case BB-01: Skenario alur lengkap yang berhasil.
     * Login -> Cek katalog -> Pinjam buku -> Kembalikan buku.
     * Ini adalah happy path dari seluruh sistem.
     */
    @Test
    public void testAliranPenuhBerhasil() {
        // LANGKAH 1: Login sebagai member
        boolean loginResult = userAuth.login("member", "member123");
        assertTrue("Login harus berhasil dengan kredensial yang benar", loginResult);
        assertTrue("Status login harus aktif setelah login berhasil", userAuth.isLoggedIn());

        // LANGKAH 2: Cek apakah buku tersedia di katalog
        boolean isAvailable = bookCatalog.isAvailable("ISBN-001");
        assertTrue("Buku ISBN-001 seharusnya tersedia (stok = 3)", isAvailable);

        // LANGKAH 3: Pinjam buku
        boolean borrowResult = borrowingService.borrowBook("member", "ISBN-001", "01-01-2025");
        assertTrue("Peminjaman harus berhasil untuk buku yang tersedia", borrowResult);
        assertTrue("Pengguna seharusnya memiliki peminjaman aktif", borrowingService.hasBorrowed("member"));

        // Stok buku harus berkurang setelah dipinjam
        assertEquals("Stok harus berkurang 1 setelah dipinjam", 2, bookCatalog.getStock("ISBN-001"));

        // LANGKAH 4: Kembalikan buku
        boolean returnResult = returnService.returnBook("member");
        assertTrue("Pengembalian harus berhasil", returnResult);
        assertFalse("Setelah dikembalikan, tidak ada peminjaman aktif", borrowingService.hasBorrowed("member"));

        // Stok buku harus kembali ke semula
        assertEquals("Stok harus kembali ke 3 setelah pengembalian", 3, bookCatalog.getStock("ISBN-001"));
    }

    /**
     * Test Case BB-02: Login gagal dengan kata sandi salah.
     * Sistem harus menolak akses jika kredensial tidak valid.
     */
    @Test
    public void testLoginGagalPasswordSalah() {
        boolean loginResult = userAuth.login("member", "passwordSalah");
        assertFalse("Login harus gagal dengan kata sandi yang salah", loginResult);
        assertFalse("Status login harus tetap tidak aktif", userAuth.isLoggedIn());
    }

    /**
     * Test Case BB-03: Mencoba meminjam buku yang stoknya habis.
     * Sistem harus menolak peminjaman jika stok = 0.
     */
    @Test
    public void testPeminjamanBukuStokHabis() {
        userAuth.login("member", "member123");
        boolean borrowResult = borrowingService.borrowBook("member", "ISBN-003", "01-01-2025");
        assertFalse("Peminjaman harus gagal jika stok buku habis", borrowResult);
    }

    /**
     * Test Case BB-04: Mencoba meminjam buku kedua saat masih ada peminjaman aktif.
     * Sistem harus menolak peminjaman ganda dari pengguna yang sama.
     */
    @Test
    public void testPeminjamanGanda() {
        userAuth.login("member", "member123");

        // Pinjam buku pertama (berhasil)
        borrowingService.borrowBook("member", "ISBN-001", "01-01-2025");

        // Coba pinjam buku kedua (harus gagal)
        boolean secondBorrow = borrowingService.borrowBook("member", "ISBN-002", "01-01-2025");
        assertFalse("Peminjaman kedua harus gagal karena masih ada peminjaman aktif", secondBorrow);
    }

    /**
     * Test Case BB-05: Mencoba mengembalikan buku padahal tidak ada peminjaman.
     * Sistem harus menolak pengembalian yang tidak valid.
     */
    @Test
    public void testPengembalianTanpaPeminjaman() {
        boolean returnResult = returnService.returnBook("member");
        assertFalse("Pengembalian harus gagal jika tidak ada peminjaman aktif", returnResult);
    }

    /**
     * Test Case BB-06: Verifikasi struk pengembalian.
     * Sistem harus menghasilkan struk yang memuat nama pengguna dan judul buku.
     */
    @Test
    public void testStrukPengembalian() {
        String receipt = returnService.generateReturnReceipt("member", "ISBN-001");
        assertTrue("Struk harus memuat nama pengguna", receipt.contains("member"));
        assertTrue("Struk harus memuat judul buku", receipt.contains("Pemrograman Java"));
        assertTrue("Struk harus memuat ISBN", receipt.contains("ISBN-001"));
    }
}
