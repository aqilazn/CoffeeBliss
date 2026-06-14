# Coffee Bliss - Digital Membership Card

Aplikasi Android modern untuk menggantikan kartu member fisik Coffee Bliss.

## Teknologi

- Kotlin
- Jetpack Compose dan Material 3
- Room Database
- MVVM Architecture
- Navigation Compose
- ZXing QR Code

## Fitur

- Registrasi member (nama, email, nomor HP)
- Login member menggunakan email
- Kartu member digital dengan nomor member, status, poin, dan QR Code
- Tambah transaksi dan kalkulasi otomatis `Rp10.000 = 1 poin`
- Riwayat transaksi
- Redeem Espresso (50 poin), Cappuccino (100 poin), dan Latte Gratis (150 poin)
- Membership tier berdasarkan total poin lifetime: Bronze, Silver, Gold, dan Platinum
- Riwayat redeem berisi hadiah, poin terpakai, dan tanggal penukaran
- Data tersimpan lokal di Room Database

## Menjalankan di Android Studio

1. Buka folder `CoffeeBliss` melalui Android Studio.
2. Tunggu Gradle Sync selesai.
3. Pilih emulator/perangkat Android API 26 atau lebih baru.
4. Klik **Run app**.
5. Daftarkan member baru, lalu login memakai email yang didaftarkan.

## Struktur Utama

- `data/entity`: tabel Room
- `data/dao`: akses database
- `data/repository`: aturan transaksi dan redeem poin
- `ui/viewmodel`: state dan logika MVVM
- `ui/screens`: seluruh layar Compose
- `navigation`: rute Navigation Compose

## Aturan Poin

Poin dihitung menggunakan pembagian bulat:

```text
point = nominal transaksi / 10.000
```

Contoh: transaksi Rp150.000 menghasilkan 15 poin.

## Membership Tier

- Bronze: 0-99 total poin
- Silver: 100-299 total poin
- Gold: 300-599 total poin
- Platinum: 600+ total poin

Tier memakai total poin yang pernah diperoleh, sehingga tidak turun saat saldo poin ditukar.
