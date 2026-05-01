/**
 * Modul 1: Login & Autentikasi Pengguna
 * Mengelola proses login dan validasi pengguna perpustakaan.
 */
public class UserAuth {

    private String loggedInUser = null;

    /**
     * Melakukan login pengguna.
     * @param username nama pengguna
     * @param password kata sandi
     * @return true jika login berhasil, false jika gagal
     */
    public boolean login(String username, String password) {
        // Simulasi validasi: hanya "admin"/"admin123" dan "member"/"member123" yang valid
        if ("admin".equals(username) && "admin123".equals(password)) {
            loggedInUser = username;
            return true;
        } else if ("member".equals(username) && "member123".equals(password)) {
            loggedInUser = username;
            return true;
        }
        return false;
    }

    /**
     * Melakukan logout pengguna yang sedang aktif.
     */
    public void logout() {
        loggedInUser = null;
    }

    /**
     * Mengecek apakah ada pengguna yang sedang login.
     * @return true jika ada pengguna yang sedang login
     */
    public boolean isLoggedIn() {
        return loggedInUser != null;
    }

    /**
     * Mendapatkan nama pengguna yang sedang login.
     * @return nama pengguna, atau null jika tidak ada yang login
     */
    public String getLoggedInUser() {
        return loggedInUser;
    }
}
