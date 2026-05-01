import java.util.HashMap;
import java.util.Map;

/**
 * Modul 3: Peminjaman Buku
 * Mengelola proses peminjaman buku oleh anggota perpustakaan.
 * Modul ini bergantung pada BookCatalog untuk mengecek ketersediaan.
 */
public class BorrowingService {

    // Menyimpan data peminjaman aktif: username -> {isbn, tanggal}
    private Map<String, Map<String, String>> activeBorrows = new HashMap<>();
    private BookCatalog catalog;

    /**
     * Konstruktor: menerima dependensi BookCatalog.
     * @param catalog referensi ke modul katalog buku
     */
    public BorrowingService(BookCatalog catalog) {
        this.catalog = catalog;
    }

    /**
     * Memproses peminjaman buku.
     * @param username nama peminjam
     * @param isbn     kode buku yang dipinjam
     * @param date     tanggal peminjaman (format: dd-MM-yyyy)
     * @return true jika berhasil dipinjam
     */
    public boolean borrowBook(String username, String isbn, String date) {
        // Validasi: pengguna tidak boleh meminjam lebih dari 1 buku sekaligus
        if (activeBorrows.containsKey(username)) {
            return false; // Sudah ada peminjaman aktif
        }
        // Cek ketersediaan buku di katalog
        if (!catalog.isAvailable(isbn)) {
            return false; // Stok habis atau buku tidak ditemukan
        }
        // Kurangi stok di katalog
        catalog.decreaseStock(isbn);

        // Catat data peminjaman
        Map<String, String> borrowData = new HashMap<>();
        borrowData.put("isbn", isbn);
        borrowData.put("date", date);
        activeBorrows.put(username, borrowData);

        return true;
    }

    /**
     * Mengecek apakah pengguna sedang memiliki peminjaman aktif.
     * @param username nama pengguna
     * @return true jika ada peminjaman aktif
     */
    public boolean hasBorrowed(String username) {
        return activeBorrows.containsKey(username);
    }

    /**
     * Mendapatkan ISBN buku yang sedang dipinjam pengguna.
     * @param username nama pengguna
     * @return ISBN buku, atau null jika tidak ada peminjaman
     */
    public String getBorrowedIsbn(String username) {
        if (!activeBorrows.containsKey(username)) return null;
        return activeBorrows.get(username).get("isbn");
    }

    /**
     * Melepas catatan peminjaman (dipanggil oleh ReturnService saat pengembalian).
     * @param username nama pengguna
     */
    public void clearBorrow(String username) {
        activeBorrows.remove(username);
    }
}
