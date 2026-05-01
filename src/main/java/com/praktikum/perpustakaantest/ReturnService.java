/**
 * Modul 4: Pengembalian Buku
 * Mengelola proses pengembalian buku yang telah dipinjam.
 * Modul ini bergantung pada BorrowingService dan BookCatalog.
 */
public class ReturnService {

    private BorrowingService borrowingService;
    private BookCatalog catalog;

    /**
     * Konstruktor: menerima dependensi BorrowingService dan BookCatalog.
     * @param borrowingService referensi ke modul peminjaman
     * @param catalog          referensi ke modul katalog buku
     */
    public ReturnService(BorrowingService borrowingService, BookCatalog catalog) {
        this.borrowingService = borrowingService;
        this.catalog = catalog;
    }

    /**
     * Memproses pengembalian buku.
     * @param username nama pengguna yang mengembalikan buku
     * @return true jika pengembalian berhasil diproses
     */
    public boolean returnBook(String username) {
        // Cek apakah pengguna memang memiliki peminjaman aktif
        if (!borrowingService.hasBorrowed(username)) {
            return false; // Tidak ada yang perlu dikembalikan
        }

        // Ambil ISBN buku yang dipinjam
        String isbn = borrowingService.getBorrowedIsbn(username);

        // Kembalikan stok buku ke katalog
        catalog.increaseStock(isbn);

        // Hapus catatan peminjaman aktif
        borrowingService.clearBorrow(username);

        return true;
    }

    /**
     * Menghasilkan struk/konfirmasi pengembalian.
     * @param username nama pengguna
     * @param isbn     kode buku yang dikembalikan
     * @return string konfirmasi pengembalian
     */
    public String generateReturnReceipt(String username, String isbn) {
        String title = catalog.getTitle(isbn);
        if (title == null) title = "Buku tidak dikenal";
        return "Konfirmasi Pengembalian - Pengguna: " + username
                + " | Buku: " + title
                + " (" + isbn + ")";
    }
}
