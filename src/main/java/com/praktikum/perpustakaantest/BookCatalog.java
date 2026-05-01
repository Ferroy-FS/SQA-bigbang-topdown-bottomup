import java.util.HashMap;
import java.util.Map;

/**
 * Modul 2: Katalog Buku
 * Mengelola data buku yang tersedia di perpustakaan.
 */
public class BookCatalog {

    // Struktur data: ISBN -> {title, author, stock}
    private Map<String, Map<String, Object>> books = new HashMap<>();

    /**
     * Menambahkan buku baru ke katalog.
     * @param isbn   kode unik buku
     * @param title  judul buku
     * @param author nama pengarang
     * @param stock  jumlah stok tersedia
     */
    public void addBook(String isbn, String title, String author, int stock) {
        Map<String, Object> bookData = new HashMap<>();
        bookData.put("title", title);
        bookData.put("author", author);
        bookData.put("stock", stock);
        books.put(isbn, bookData);
    }

    /**
     * Mengecek apakah buku tersedia (stok > 0).
     * @param isbn kode buku
     * @return true jika tersedia
     */
    public boolean isAvailable(String isbn) {
        if (!books.containsKey(isbn)) return false;
        int stock = (int) books.get(isbn).get("stock");
        return stock > 0;
    }

    /**
     * Mengurangi stok buku sebanyak 1 saat dipinjam.
     * @param isbn kode buku
     * @return true jika berhasil dikurangi
     */
    public boolean decreaseStock(String isbn) {
        if (!isAvailable(isbn)) return false;
        Map<String, Object> book = books.get(isbn);
        int currentStock = (int) book.get("stock");
        book.put("stock", currentStock - 1);
        return true;
    }

    /**
     * Menambah stok buku sebanyak 1 saat dikembalikan.
     * @param isbn kode buku
     */
    public void increaseStock(String isbn) {
        if (!books.containsKey(isbn)) return;
        Map<String, Object> book = books.get(isbn);
        int currentStock = (int) book.get("stock");
        book.put("stock", currentStock + 1);
    }

    /**
     * Mendapatkan judul buku berdasarkan ISBN.
     * @param isbn kode buku
     * @return judul buku, atau null jika tidak ditemukan
     */
    public String getTitle(String isbn) {
        if (!books.containsKey(isbn)) return null;
        return (String) books.get(isbn).get("title");
    }

    /**
     * Mendapatkan stok buku saat ini.
     * @param isbn kode buku
     * @return jumlah stok, atau -1 jika buku tidak ditemukan
     */
    public int getStock(String isbn) {
        if (!books.containsKey(isbn)) return -1;
        return (int) books.get(isbn).get("stock");
    }
}
