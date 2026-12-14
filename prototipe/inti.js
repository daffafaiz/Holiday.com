// Inti: keadaan aplikasi, navigasi, lapisan, dan alat bantu.
const $ = (s, r = document) => r.querySelector(s), $$ = (s, r = document) => [...r.querySelectorAll(s)];
const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const rp = n => (n < 0 ? '-' : '') + 'Rp' + Math.abs(Math.round(n)).toLocaleString('id-ID');
const rbk = n => n >= 1e6 ? (n / 1e6).toFixed(1).replace('.', ',') + 'jt' : Math.round(n / 1000) + 'rb';
const iso = d => `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
const hariIni = () => { const d = new Date(); d.setHours(0, 0, 0, 0); return d; };
const lusa = n => { const d = hariIni(); d.setDate(d.getDate() + n); return iso(d); };
const tgl = s => new Date(s + 'T00:00:00');
const tambahHari = (s, n) => { const d = tgl(s); d.setDate(d.getDate() + n); return iso(d); };
const fmt = s => tgl(s).toLocaleDateString('id-ID', { weekday: 'short', day: 'numeric', month: 'short' });
const fmtp = s => tgl(s).toLocaleDateString('id-ID', { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' });
const malam = (a, b) => Math.max(1, Math.round((tgl(b) - tgl(a)) / 864e5));
const durasi = m => `${Math.floor(m / 60)}j ${m % 60 ? m % 60 + 'm' : ''}`.trim();
const acak = s => { let h = 7; for (const c of s) h = (h * 31 + c.charCodeAt(0)) >>> 0; return h; };
const inisial = n => n.split(/\s+/).map(x => x[0]).slice(0, 2).join('').toUpperCase();
const getar = ms => { try { navigator.vibrate && navigator.vibrate(ms); } catch {} };
const tenang = () => S.pref.tenang || matchMedia('(prefers-reduced-motion: reduce)').matches;

const KUNCI = 'holiday-proto-1';
const awal = () => ({
  sudahKenal: false, user: null, akunLama: null, cat: 'hotel',
  q: {
    hotel: { kota: 'lbj', in: lusa(7), out: lusa(9), tamu: 2, kamar: 1 },
    pesawat: { dari: 'CGK', ke: 'LBJ', tgl: lusa(7), pulang: lusa(10), pp: false, dewasa: 1, anak: 0, bayi: 0 },
    kereta: { dari: 'GMR', ke: 'YK', tgl: lusa(5), dewasa: 1, bayi: 0 },
  },
  riwayat: [], f: filterAwal(), urut: 'rek', ft: { langsung: false, urut: 'murah' },
  simpan: [{ n: 'Favorit', items: [] }], order: [], saldo: 50000, penumpang: [], alert: [], bantuan: [],
  notif: [{ i: 'perisai', t: 'Selamat datang', x: 'Akunmu siap dipakai untuk memesan.', baru: true, w: 'Hari ini' }, { i: 'tag', t: 'Promo LIBURAN10', x: 'Diskon 10% sampai Rp150.000.', baru: true, w: 'Hari ini', ke: 'keuntungan' }],
  pref: { trip: true, promo: false, tenang: false }, sesi: [{ id: 1, n: 'Perangkat ini', d: 'Sedang dipakai' }, { id: 2, n: 'Tablet', d: 'Terakhir aktif kemarin' }],
});
const filterAwal = () => ({ maks: 1500000, bt: 0, sk: 0, f: [], batal: false });
let S = awal();
try { const x = JSON.parse(localStorage.getItem(KUNCI)); if (x && x.q && x.q.hotel.in >= lusa(0)) S = { ...S, ...x }; } catch {}
const simpanS = () => { if (window.MODE_GALERI) return; try { localStorage.setItem(KUNCI, JSON.stringify(S)); } catch {} };

// Draf pesanan yang sedang dibuat, hilang setelah dibayar.
let C = null;

/* ---------- Navigasi ---------- */
const L = {};            // L[nama](param) -> HTML layar
const SETELAH = {};      // SETELAH[nama](el, param) -> dijalankan setelah layar tampil
const TAB = ['beranda', 'pesanan', 'jelajah', 'tersimpan', 'akun'];
let tumpuk = [];
const kini = () => tumpuk[tumpuk.length - 1];
let titikKlik = { x: 195, y: 420 }, fotoKlik = null;

function gambar(gaya = 'maju') {
  const { n, p } = kini(), view = $('#view'), lama = $$('.scr', view);
  const el = document.createElement('section');
  el.className = 'scr enter'; el.dataset.n = n; el.innerHTML = L[n](p || {});
  view.append(el);
  lama.forEach(o => { o.inert = true; });
  const t = tenang(), o = { duration: t ? 120 : 380, easing: 'cubic-bezier(.22,.8,.3,1)' };
  const mati = gaya === 'mundur' ? 260 : t ? 130 : 400;
  if (gaya === 'mundur') { lama.forEach(x => { view.append(x); x.animate([{}, { transform: t ? 'none' : 'translateX(26%)', opacity: 0 }], { duration: 250, easing: 'ease-in', fill: 'forwards' }); }); }
  else if (t || gaya === 'tab') el.animate([{ opacity: 0 }, {}], { duration: 180 });
  else if (gaya === 'iris') { const r = $('#phone').getBoundingClientRect(), x = titikKlik.x - r.left, y = titikKlik.y - r.top; el.animate([{ clipPath: `circle(26px at ${x}px ${y}px)` }, { clipPath: `circle(1000px at ${x}px ${y}px)` }], { ...o, duration: 520 }); }
  else if (gaya === 'foto' && fotoKlik && $('.dfoto', el)) {
    el.animate([{ opacity: 0 }, { opacity: 1 }], { duration: 160 });
    const a = fotoKlik, b = $('.dfoto', el).getBoundingClientRect();
    $('.dfoto', el).animate([{ transformOrigin: 'top left', transform: `translate(${a.left - b.left}px,${a.top - b.top}px) scale(${a.width / b.width},${a.height / b.height})` }, { transformOrigin: 'top left', transform: 'none' }], { ...o, duration: 440 });
    $('.dpanel', el)?.animate([{ transform: 'translateY(200px)', opacity: 0 }, {}], { ...o, duration: 480 });
  }
  else if (gaya === 'naik') el.animate([{ transform: 'translateY(60px)', opacity: 0 }, {}], o);
  else if (lama.length) el.animate([{ transform: 'translateX(34px)', opacity: 0 }, {}], o);
  setTimeout(() => lama.forEach(x => x.remove()), mati);
  setTimeout(() => el.classList.remove('enter'), 1400);
  fotoKlik = null;
  SETELAH[n]?.(el, p || {});
  el.tabIndex = -1; el.style.outline = 'none'; if (!el.contains(document.activeElement)) el.focus({ preventScroll: true });
  simpanS();
}
const go = (n, p, gaya) => { tutupSheet(true); tumpuk.push({ n, p }); gambar(gaya); };
const ganti = (n, p, gaya) => { tutupSheet(true); tumpuk[tumpuk.length - 1] = { n, p }; gambar(gaya); };
const reset = (arr, gaya = 'tab') => { tutupSheet(true); tumpuk = arr.map(x => typeof x === 'string' ? { n: x } : x); gambar(gaya); };
function kembali() {
  if ($('#layer').classList.contains('on')) return tutupSheet();
  const n = kini().n;
  if (KEMBALI[n]) return KEMBALI[n]();
  if (tumpuk.length > 1) { tumpuk.pop(); gambar('mundur'); } else if (!TAB.includes(n)) reset(['beranda'], 'mundur');
}
const KEMBALI = {};
// Gambar ulang di tempat: posisi gulir dan fokus dipertahankan.
function segar() {
  const el = $('.scr:not([inert])'); if (!el) return;
  const { n, p } = kini(), b = $('.body', el), y = b ? b.scrollTop : 0, xs = $$('.chips,.gs', el).map(x => x.scrollLeft);
  const f = document.activeElement, kunci = f && el.contains(f) && f.dataset.a ? `[data-a="${f.dataset.a}"]${f.dataset.v ? `[data-v="${CSS.escape(f.dataset.v)}"]` : ''}` : null;
  el.classList.remove('enter'); el.innerHTML = L[n](p || {});
  if ($('.body', el)) $('.body', el).scrollTop = y;
  $$('.chips,.gs', el).forEach((x, i) => { x.scrollLeft = xs[i] || 0; });
  if (kunci) $(kunci, el)?.focus({ preventScroll: true });
  SETELAH[n]?.(el, p || {}, true); simpanS();
}

/* ---------- Lapisan ---------- */
let fokusLama = null, sheetFn = null;
function sheet(judul, isi) {
  $('#toast').innerHTML = '';
  fokusLama = $('#layer').classList.contains('on') ? fokusLama : document.activeElement;
  const ly = $('#layer'), baru = !ly.classList.contains('on');
  ly.className = 'on';
  ly.innerHTML = `<div class="tirai" data-a="tutup"></div><div class="sheet" role="dialog" aria-modal="true" aria-label="${esc(judul)}" tabindex="-1"><div class="hd"><h2>${judul}</h2><button class="ib" data-a="tutup" aria-label="Tutup">${ic('tutup')}</button></div><div class="is">${isi}</div></div>`;
  if (!baru) $$('.tirai,.sheet', ly).forEach(x => { x.style.animation = 'none'; });
  $('#view').inert = true; $('.sheet', ly).focus({ preventScroll: true });
}
const sheetUlang = fn => { sheetFn = fn; fn(); };
function tutupSheet(langsung) {
  const ly = $('#layer'); if (!ly.classList.contains('on')) return;
  $('#view').inert = false;
  const beres = () => { ly.className = ''; ly.innerHTML = ''; };
  if (langsung) beres(); else { ly.className = 'tutupan'; setTimeout(() => { if (ly.className === 'tutupan') beres(); }, 220); if (fokusLama?.isConnected) fokusLama.focus({ preventScroll: true }); }
}
let tmToast;
function toast(x, label, fn) {
  const t = $('#toast'); t.innerHTML = `<div><span>${x}</span>${label ? `<button>${label}</button>` : ''}</div>`;
  if (label) $('button', t).onclick = () => { t.innerHTML = ''; fn(); };
  clearTimeout(tmToast); tmToast = setTimeout(() => { t.innerHTML = ''; }, label ? 4500 : 2600);
}
const muat = (btn, ms, fn) => { if (!btn || btn.classList.contains('load')) return; btn.classList.add('load'); const di = kini(); setTimeout(() => { btn.classList.remove('load', 'bulat'); if (kini() === di) fn(); }, ms); };

/* ---------- Login ---------- */
let setelahLogin = null;
function perlu(fn, alasan = 'melanjutkan') {
  if (S.user) return fn();
  sheetUlang(() => sheet('Masuk dulu, ya', `<p class="mut mb">Masuk untuk ${alasan}. Pilihanmu tidak akan hilang.</p><button class="btn" data-a="kelogin">Masuk atau daftar</button>`));
  const simpanan = tumpuk.slice();
  setelahLogin = () => { tumpuk = simpanan.slice(); gambar('mundur'); fn(); };
}

/* ---------- Potongan tampilan ---------- */
const atas = (j, sub = '', kanan = '') => `<header class="top"><button class="ib" data-a="kembali" aria-label="Kembali">${ic('kembali')}</button><h1>${j}${sub ? `<p>${sub}</p>` : ''}</h1>${kanan}</header>`;
const menu = on => `<nav class="nav" aria-label="Menu utama">${[['beranda', 'home', 'Beranda'], ['pesanan', 'tiket', 'Pesanan'], ['jelajah', 'kompas', 'Jelajah'], ['tersimpan', 'hati', 'Tersimpan'], ['akun', 'orang', 'Akun']].map(([n, i, l]) => `<button data-a="tab" data-v="${n}" class="${n === 'jelajah' ? 'mid' : ''} ${n === on ? 'on' : ''}" ${n === on ? 'aria-current="page"' : ''} ${n === 'jelajah' ? 'aria-label="Jelajah"' : ''}><i>${ic(i)}</i>${n === 'jelajah' ? '' : l}</button>`).join('')}</nav>`;
const tersimpanKah = (t, id) => !!S.user && S.simpan.some(l => l.items.some(x => x.t === t && x.id === id));
const hati = (t, id) => `<button class="hati ${tersimpanKah(t, id) ? 'on' : ''}" data-a="hati" data-v="${t}:${id}" aria-label="Simpan ke favorit" aria-pressed="${tersimpanKah(t, id)}"><i>${ic('hati', 's')}</i></button>`;
const skor = h => `<span class="skor">${ic('bintang')}${h.sk.toFixed(1).replace('.', ',')}</span>`;
const kosong = (s, j, x, tombol = '') => `<div class="kosong"><div class="foto">${adegan(s, 1)}</div><h2>${j}</h2><p class="mut">${x}</p>${tombol}</div>`;
const item = (i, l, a, v = '', kanan = ic('kanan', 's mut'), sub = '') => `<button class="item" data-a="${a}" data-v="${v}"><span class="bx">${ic(i)}</span><span class="f1"><span class="b">${l}</span>${sub ? `<span class="sm mut" style="display:block">${sub}</span>` : ''}</span>${kanan}</button>`;
const sakelar = (l, a, v, on, sub = '') => `<button class="item" role="switch" aria-checked="${on}" data-a="${a}" data-v="${v}"><span class="f1"><span class="b">${l}</span>${sub ? `<span class="sm mut" style="display:block">${sub}</span>` : ''}</span><span class="sw"></span></button>`;
const seg = (a, arr, on) => `<div class="seg"><span class="pil" style="width:${100 / arr.length}%;transform:translateX(${Math.max(0, arr.findIndex(x => x[0] === on)) * 100}%)"></span>${arr.map(([v, l, i]) => `<button data-a="${a}" data-v="${v}" class="${v === on ? 'on' : ''}" aria-pressed="${v === on}">${i ? ic(i, 's') : ''}${l}</button>`).join('')}</div>`;
// Pil kategori digeser dari posisi lama supaya animasinya terlihat walau layar digambar ulang.
function geserPil(el, dari, ke, jml) { const p = $('.pil', el); if (p && !tenang()) p.animate([{ transform: `translateX(${dari * 100}%)` }, { transform: `translateX(${ke * 100}%)` }], { duration: 300, easing: 'cubic-bezier(.22,.8,.3,1)' }); }
function odometer(el) {
  $$('[data-odo]', el).forEach(x => {
    const akhir = +x.dataset.odo; if (tenang()) return; const t0 = performance.now();
    const f = t => { if (!x.isConnected) return; const k = Math.min(1, (t - t0) / 600), v = akhir * (1 - Math.pow(1 - k, 3)); x.textContent = x.dataset.jenis === 'skor' ? v.toFixed(1).replace('.', ',') : rp(v); if (k < 1) requestAnimationFrame(f); else x.textContent = x.dataset.jenis === 'skor' ? akhir.toFixed(1).replace('.', ',') : rp(akhir); };
    requestAnimationFrame(f);
    setTimeout(() => { x.textContent = x.dataset.jenis === 'skor' ? akhir.toFixed(1).replace('.', ',') : rp(akhir); }, 800);
  });
}
const qr = s => { const n = 25; let h = acak(s), o = ''; const m = (x, y) => `M${x} ${y}h7v7h-7zM${x + 1} ${y + 1}v5h5v-5zM${x + 2} ${y + 2}h3v3h-3z`; for (let y = 0; y < n; y++) for (let x = 0; x < n; x++) { h = (h * 1103515245 + 12345) >>> 0; if ((x < 8 && y < 8) || (x > 16 && y < 8) || (x < 8 && y > 16)) continue; if ((h >> 16) & 1) o += `M${x} ${y}h1v1h-1z`; } return `<div class="qr" role="img" aria-label="Contoh kode QR"><svg viewBox="0 0 25 25"><path fill-rule="evenodd" fill="#16323A" d="${o}${m(0, 0)}${m(18, 0)}${m(0, 18)}"/></svg><b>CONTOH</b></div>`; };

/* ---------- Aksi umum ---------- */
const A = {
  kembali, tutup: () => tutupSheet(), tab: v => { if (kini().n !== v) reset([v]); },
  go: v => go(v), salin: v => { try { navigator.clipboard?.writeText(v).catch(() => {}); } catch {} getar(10); toast('Disalin'); },
  kelogin: () => go('login', null, 'naik'),
  hati(v, b) {
    perlu(() => {
      const [t, id] = v.split(':'); getar(10);
      if (tersimpanKah(t, id)) { S.simpan.forEach(l => { l.items = l.items.filter(x => !(x.t === t && x.id === id)); }); toast('Dihapus dari favorit', 'Urungkan', () => { S.simpan[0].items.push({ t, id }); segar(); }); }
      else { S.simpan[0].items.push({ t, id }); toast(`Disimpan ke ${esc(S.simpan[0].n)}`, 'Pindah', () => A.pindahDaftar(v)); }
      const on = tersimpanKah(t, id), y = kini().n;
      if (y === 'tersimpan' || y === 'daftarSimpan') return segar();
      $$(`[data-a=hati][data-v="${v}"]`).forEach(x => { x.classList.toggle('on', on); x.setAttribute('aria-pressed', on); });
      if (on && b?.isConnected && !tenang()) { b.classList.add('pop'); for (let i = 0; i < 6; i++) { const p = document.createElement('b'); p.style.setProperty('--x', Math.cos(i * 1.05) * 24 + 'px'); p.style.setProperty('--y', Math.sin(i * 1.05) * 24 + 'px'); b.append(p); setTimeout(() => p.remove(), 520); } setTimeout(() => b.classList.remove('pop'), 450); }
      simpanS();
    }, 'menyimpan favorit');
  },
  bagikan(v) { const x = { title: v, text: v }; if (navigator.share) navigator.share(x).catch(() => {}); else A.salin(v); },
};
const I = {}; // aksi untuk input: I[nama](nilai, el)

document.addEventListener('click', e => {
  const b = e.target.closest('[data-a]'); if (!b || b.disabled) return;
  if (b.tagName === 'A') e.preventDefault();
  titikKlik = { x: e.clientX || titikKlik.x, y: e.clientY || titikKlik.y };
  const f = b.querySelector?.('.foto'); if (f) fotoKlik = f.getBoundingClientRect();
  const fn = A[b.dataset.a]; if (!fn) return console.error('Aksi tidak ada:', b.dataset.a);
  fn(b.dataset.v || '', b, e);
});
document.addEventListener('input', e => { const k = e.target.dataset?.i; if (k && I[k]) I[k](e.target.value, e.target); });
document.addEventListener('keydown', e => {
  if (e.key === 'Escape') return kembali();
  if (e.key === 'Enter' && e.target.dataset?.enter) { e.preventDefault(); $(e.target.dataset.enter)?.click(); }
});
