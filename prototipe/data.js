// Semua nama hotel, maskapai, kereta, harga, dan ulasan di file ini adalah DATA CONTOH.
const KOTA = [
  { id: 'lbj', n: 'Labuan Bajo', p: 'Nusa Tenggara Timur', s: 'laut', t: 'Pantai', seed: 0 },
  { id: 'ubd', n: 'Ubud', p: 'Bali', s: 'sawah', t: 'Alam', seed: 1 },
  { id: 'yog', n: 'Yogyakarta', p: 'DI Yogyakarta', s: 'candi', t: 'Budaya', seed: 2 },
  { id: 'bdg', n: 'Bandung', p: 'Jawa Barat', s: 'gunung', t: 'Alam', seed: 3 },
  { id: 'jkt', n: 'Jakarta', p: 'DKI Jakarta', s: 'kota', t: 'Kota', seed: 5 },
  { id: 'mlg', n: 'Malang', p: 'Jawa Timur', s: 'gunung', t: 'Alam', seed: 6 },
  { id: 'sby', n: 'Surabaya', p: 'Jawa Timur', s: 'kota', t: 'Kota', seed: 3 },
];
const kota = id => KOTA.find(k => k.id === id);
const FAS = { wifi: ['wifi', 'Wi-Fi'], kolam: ['kolam', 'Kolam'], sarapan: ['kopi', 'Sarapan'], parkir: ['mobil', 'Parkir'], gym: ['gym', 'Gym'], ac: ['ac', 'AC'] };
const H = (id, n, k, area, bt, sk, ul, h, s, seed, f, x, y, tipe = 'Hotel') => ({ id, n, k, area, bt, sk, ul, h, s, seed, f, x, y, tipe });
const HOTEL = [
  H('h1', 'Laguna Bay Resort', 'lbj', 'Waecicu', 5, 9.1, 812, 920000, 'kolam', 0, ['wifi', 'kolam', 'sarapan', 'parkir', 'gym', 'ac'], 66, 26, 'Resor'),
  H('h2', 'Pondok Karang', 'lbj', 'Pusat kota', 3, 8.7, 341, 480000, 'laut', 2, ['wifi', 'sarapan', 'ac'], 36, 52, 'Penginapan'),
  H('h3', 'Bukit Senja Hotel', 'lbj', 'Puncak Waringin', 4, 8.9, 527, 655000, 'laut', 1, ['wifi', 'kolam', 'sarapan', 'parkir', 'ac'], 58, 42),
  H('h4', 'Pelabuhan Inn', 'lbj', 'Pelabuhan', 2, 7.8, 198, 310000, 'kota', 2, ['wifi', 'ac'], 26, 66, 'Penginapan'),
  H('h5', 'Teras Padi Villa', 'ubd', 'Tegallalang', 5, 9.3, 604, 1150000, 'sawah', 1, ['wifi', 'kolam', 'sarapan', 'parkir', 'ac'], 48, 28, 'Vila'),
  H('h6', 'Rumah Kelapa', 'ubd', 'Pusat Ubud', 3, 8.8, 455, 520000, 'kolam', 3, ['wifi', 'kolam', 'sarapan', 'ac'], 58, 56, 'Penginapan'),
  H('h7', 'Griya Stupa', 'yog', 'Prawirotaman', 4, 9.0, 731, 495000, 'candi', 2, ['wifi', 'kolam', 'sarapan', 'parkir', 'ac'], 48, 54),
  H('h8', 'Losmen Tugu Pagi', 'yog', 'Dekat Tugu', 2, 8.4, 389, 265000, 'kota', 1, ['wifi', 'ac'], 38, 30, 'Penginapan'),
  H('h9', 'Kabut Lembang Lodge', 'bdg', 'Lembang', 4, 8.9, 498, 710000, 'gunung', 3, ['wifi', 'sarapan', 'parkir', 'gym'], 50, 26, 'Resor'),
  H('h10', 'Braga Corner Hotel', 'bdg', 'Braga', 3, 8.3, 276, 430000, 'kota', 0, ['wifi', 'sarapan', 'ac'], 56, 60),
  H('h11', 'Menara Teduh', 'jkt', 'Sudirman', 5, 9.0, 1204, 1080000, 'kota', 5, ['wifi', 'kolam', 'sarapan', 'parkir', 'gym', 'ac'], 52, 46),
  H('h12', 'Kebun Apel Batu', 'mlg', 'Batu', 3, 8.6, 312, 390000, 'gunung', 6, ['wifi', 'sarapan', 'parkir'], 42, 34, 'Penginapan'),
  H('h13', 'Jembatan Merah Hotel', 'sby', 'Kota lama', 3, 8.2, 233, 405000, 'kota', 3, ['wifi', 'sarapan', 'parkir', 'ac'], 56, 40),
];
const hotel = id => HOTEL.find(h => h.id === id);
const KAMAR = [
  { id: 'r1', n: 'Superior', kasur: '1 kasur queen', max: 2, m: 1, sisa: 6, seed: 1, batal: false, sarapan: false },
  { id: 'r2', n: 'Deluxe', kasur: '1 kasur king', max: 2, m: 1.22, sisa: 3, seed: 0, batal: true, sarapan: true },
  { id: 'r3', n: 'Suite Keluarga', kasur: '1 king, 2 single', max: 4, m: 1.7, sisa: 2, seed: 2, batal: true, sarapan: true },
];
const ULASAN = [
  { n: 'Keluarga, 3 malam', sk: 9.4, x: 'Kamar bersih dan pemandangan paginya bagus. Sarapan cukup beragam untuk anak.' },
  { n: 'Pasangan, 2 malam', sk: 9.0, x: 'Staf membantu mengatur jemputan. Kolamnya ramai saat sore.' },
  { n: 'Solo, 1 malam', sk: 8.2, x: 'Lokasi gampang dicari. Suara jalan masih terdengar di lantai bawah.' },
];
const BANDARA = [{ id: 'CGK', n: 'Jakarta', b: 'Soekarno-Hatta' }, { id: 'LBJ', n: 'Labuan Bajo', b: 'Komodo' }, { id: 'DPS', n: 'Denpasar', b: 'Ngurah Rai' }, { id: 'YIA', n: 'Yogyakarta', b: 'Kulon Progo' }, { id: 'SUB', n: 'Surabaya', b: 'Juanda' }, { id: 'BDO', n: 'Bandung', b: 'Husein Sastranegara' }];
const STASIUN = [{ id: 'GMR', n: 'Jakarta', b: 'Gambir' }, { id: 'YK', n: 'Yogyakarta', b: 'Tugu' }, { id: 'BD', n: 'Bandung', b: 'Bandung' }, { id: 'SGU', n: 'Surabaya', b: 'Gubeng' }, { id: 'ML', n: 'Malang', b: 'Malang' }];
const tempat = (t, id) => (t === 'kereta' ? STASIUN : BANDARA).find(x => x.id === id);
const OPS = {
  pesawat: [
    { id: 'p1', n: 'Nusa Air', k: 'NA 204', j: '06.10', t: '08.45', d: 155, h: 1240000, tr: 0, kls: 'Ekonomi', c: '#0E7C86' },
    { id: 'p2', n: 'Langit Timur', k: 'LT 118', j: '07.40', t: '11.55', d: 255, h: 985000, tr: 1, kls: 'Ekonomi', c: '#A85A28' },
    { id: 'p3', n: 'Garis Biru', k: 'GB 532', j: '10.25', t: '13.05', d: 160, h: 1310000, tr: 0, kls: 'Ekonomi', c: '#3F6F94' },
    { id: 'p4', n: 'Nusa Air', k: 'NA 218', j: '15.30', t: '18.05', d: 155, h: 1465000, tr: 0, kls: 'Ekonomi', c: '#0E7C86' },
    { id: 'p5', n: 'Langit Timur', k: 'LT 126', j: '18.15', t: '22.40', d: 265, h: 910000, tr: 1, kls: 'Ekonomi', c: '#A85A28' }],
  kereta: [
    { id: 'k1', n: 'Kereta Fajar', k: 'KF 12', j: '06.45', t: '13.00', d: 375, h: 370000, kls: 'Eksekutif', sisa: 24, c: '#0E7C86' },
    { id: 'k2', n: 'Kereta Nusantara', k: 'KN 48', j: '08.30', t: '15.40', d: 430, h: 220000, kls: 'Ekonomi', sisa: 41, c: '#3F6F94' },
    { id: 'k3', n: 'Kereta Senja', k: 'KS 70', j: '17.20', t: '23.45', d: 385, h: 345000, kls: 'Eksekutif', sisa: 7, c: '#A85A28' },
    { id: 'k4', n: 'Kereta Malam', k: 'KM 92', j: '20.45', t: '04.10', d: 445, h: 265000, kls: 'Bisnis', sisa: 18, c: '#5B6E9B', esok: 1 }],
};
const PROMO = [
  { k: 'LIBURAN10', n: 'Diskon 10%, maksimal Rp150.000', min: 500000, f: t => Math.min(150000, Math.round(t * .1)), w: 'Minimal Rp500.000' },
  { k: 'HEMAT50', n: 'Potongan Rp50.000', min: 400000, f: () => 50000, w: 'Minimal Rp400.000' },
];
const METODE = [
  { id: 'qris', n: 'QRIS', d: 'Semua aplikasi bank dan e-wallet', i: 'qr' },
  { id: 'va', n: 'Virtual account', d: 'Transfer dari bank mana pun', i: 'bank' },
  { id: 'wallet', n: 'E-wallet', d: 'Lanjut di aplikasi e-wallet', i: 'dompet' },
  { id: 'kartu', n: 'Kartu kredit atau debit', d: 'Lewat halaman aman payment gateway', i: 'kartu' },
];
const FAQ = [
  ['Bagaimana cara membatalkan pesanan?', 'Buka Pesanan, pilih pesanannya, lalu tekan Batalkan. Biaya dan jumlah yang kembali tampil sebelum kamu setuju.'],
  ['Kapan refund masuk?', 'Waktunya tergantung metode bayar. Statusnya bisa dilihat di halaman detail pesanan.'],
  ['E-tiket saya di mana?', 'Buka Pesanan, pilih pesanannya, lalu tekan E-tiket.'],
  ['Apakah harga sudah termasuk pajak?', 'Ya. Harga yang tampil sejak hasil pencarian sudah termasuk pajak dan biaya.'],
];
