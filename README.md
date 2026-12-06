# Pengujian Integrasi SQA: Big Bang, Top Down, dan Bottom Up

Proyek praktikum *Software Quality Assurance* (SQA) yang membandingkan tiga strategi **pengujian integrasi** pada simulasi perpustakaan. Pengujian integrasi memeriksa apakah beberapa modul bekerja bersama; misalnya, saat buku dipinjam, stok katalog berkurang dan saat dikembalikan, stok kembali bertambah.

## Modul yang diuji

| Modul | Tanggung jawab |
| --- | --- |
| `UserAuth` | Simulasi login, logout, dan status pengguna yang sedang masuk. |
| `BookCatalog` | Menyimpan buku berdasarkan ISBN serta memeriksa dan mengubah stok. |
| `BorrowingService` | Mencatat peminjaman aktif dan mengurangi stok; satu pengguna hanya boleh memiliki satu peminjaman aktif. |
| `ReturnService` | Mengembalikan stok, menghapus peminjaman aktif, dan membuat teks konfirmasi pengembalian. |

Data disimpan di memori selama tes berjalan. Kredensial pada `UserAuth` adalah contoh yang ditulis langsung di kode, bukan sistem autentikasi untuk penggunaan nyata. `BorrowingService` tidak memeriksa `UserAuth` sendiri; urutan login sebelum meminjam disimulasikan dalam beberapa skenario pengujian.

## Tiga strategi pengujian

| Strategi | Implementasi dalam repositori | Pengganti sementara |
| --- | --- | --- |
| **Big Bang** | `BigBangIntegrationTest`: keempat modul nyata dirangkai dan diuji bersama sejak awal. | Tidak ada. |
| **Top Down** | `TopDownIntegrationTest`: mulai dari login, lalu katalog, peminjaman, dan akhirnya pengembalian. | `BookCatalogStub` digunakan pada salah satu skenario peminjaman untuk memberi respons katalog yang dikendalikan. |
| **Bottom Up** | `BottomUpIntegrationTest`: mulai dari pengembalian dan modul yang dibutuhkannya, lalu menambah alur peminjaman, katalog, dan login. | `BorrowingServiceDriver` serta `ReturnServiceDriver` mensimulasikan pemanggil pada beberapa tahap. |

**Stub** adalah pengganti dependensi yang memberi respons terkontrol, misalnya katalog yang selalu menyatakan buku tidak tersedia. **Driver** adalah pemanggil sementara yang menjalankan modul bawah sebelum alur dari modul atas tersedia. Tahap pada kedua kelas pengujian merupakan pengelompokan skenario di dalam kelas tes; Maven menjalankan metode-metode tesnya, bukan sebuah proses integrasi interaktif yang berhenti di tiap tahap.

Total ada **26 metode tes**: 6 Big Bang, 10 Top Down, dan 10 Bottom Up. Skenarionya meliputi login berhasil atau gagal, buku dengan stok kosong, peminjaman berulang, pengembalian tanpa peminjaman, perubahan stok, struk, dan alur pinjam-kembali.

## Teknologi dan cara menjalankan

Proyek memakai **Java 24**, **Maven**, dan **JUnit 4.13.2** sesuai `pom.xml`. Siapkan JDK 24 dan Maven, kemudian:

```bash
git clone https://github.com/Ferroy-FS/SQA-bigbang-topdown-bottomup.git
cd SQA-bigbang-topdown-bottomup
mvn clean test
```

Untuk menjalankan satu strategi saja, gunakan salah satu perintah berikut:

```bash
mvn -Dtest=BigBangIntegrationTest test
mvn -Dtest=TopDownIntegrationTest test
mvn -Dtest=BottomUpIntegrationTest test
```

Hasil setiap kelas tes tersedia di `target/surefire-reports/` setelah dijalankan. Isi `target/` yang sudah tercatat di repositori adalah hasil build sebelumnya; jalankan tes kembali untuk melihat hasil terbaru.

## Struktur utama

```text
pom.xml
src/main/java/com/praktikum/perpustakaantest/
  UserAuth.java
  BookCatalog.java
  BorrowingService.java
  ReturnService.java
src/test/java/
  BigBangIntegrationTest.java
  TopDownIntegrationTest.java
  BottomUpIntegrationTest.java
```

Proyek ini merupakan demonstrasi teknik pengujian. Tidak ada antarmuka aplikasi atau basis data yang perlu dijalankan.
