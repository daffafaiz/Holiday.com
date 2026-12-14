// Layar masuk, beranda, jelajah, pencarian, hasil, dan detail produk.

/* ---------- Masuk ---------- */
L.splash = () => `<div class="body" style="display:grid;place-items:center;background:var(--teal);color:#fff"><div class="tc"><div class="logo">${[...'Holiday.com'].map((c, i) => `<span style="animation-delay:${i * 45}ms">${c}</span>`).join('')}</div><p class="sm" style="margin-top:8px">Hotel, pesawat, dan kereta</p></div></div>`;
SETELAH.splash = () => { const di = kini(); if (!window.MODE_GALERI) setTimeout(() => { if (kini() === di) reset([S.user ? 'beranda' : S.sudahKenal ? 'login' : { n: 'kenal', p: { i: 0 } }], 'naik'); }, tenang() ? 500 : 1500); };

const KENAL = [['laut', 'Cari sekali, pergi ke mana saja', 'Hotel, pesawat, dan kereta ada di satu aplikasi.'], ['sawah', 'Harga yang tampil, harga yang dibayar', 'Pajak dan biaya sudah dihitung sejak hasil pencarian.'], ['gunung', 'Batal tanpa bingung', 'Biaya dan jumlah yang kembali terlihat sebelum kamu setuju.']];
L.kenal = ({ i = 0 }) => `<div class="foto" style="height:56%;flex:none">${adegan(KENAL[i][0], i)}</div><button class="ib w" data-a="lewatiKenal" style="position:absolute;right:14px;top:16px;width:auto;padding:0 18px;border-radius:24px;font-weight:600">Lewati</button>
<div class="bawahp" style="display:flex;flex-direction:column"><h1 class="u">${KENAL[i][1]}</h1><p class="mut mt u" style="--i:1">${KENAL[i][2]}</p><div style="flex:1"></div><div class="row mb" style="gap:6px" aria-label="Halaman ${i + 1} dari 3">${KENAL.map((_, k) => `<span style="height:8px;border-radius:4px;width:${k === i ? 28 : 8}px;background:${k === i ? 'var(--teal)' : '#B9CDD0'}"></span>`).join('')}</div><button class="btn" data-a="lanjutKenal" data-v="${i}">${i < 2 ? 'Lanjut' : 'Mulai'}</button></div>`;
A.lanjutKenal = v => +v < 2 ? ganti('kenal', { i: +v + 1 }) : A.lewatiKenal();
A.lewatiKenal = () => { S.sudahKenal = true; reset(['login'], 'naik'); };

L.login = ({ sesi } = {}) => `<div class="foto" style="height:210px;flex:none">${adegan('laut', 0)}${tumpuk.length > 1 ? `<button class="ib w" data-a="kembali" aria-label="Kembali" style="position:absolute;left:14px;top:16px">${ic('kembali')}</button>` : ''}</div>
<div class="bawahp body"><h1>Selamat datang</h1><p class="mut" style="margin:4px 0 18px">Masuk atau daftar untuk memesan perjalananmu.</p>${sesi ? `<div class="catatan mb">${ic('info', 's')}Sesi kamu sudah berakhir. Masuk lagi untuk melanjutkan.</div>` : ''}
<label class="fld"><span>Email</span><input class="in" id="email" type="email" autocomplete="email" placeholder="nama@email.com" data-i="email" data-enter="#kirimOtp"></label><p class="err" id="eEmail"></p>
<button class="btn" id="kirimOtp" data-a="kirimOtp" disabled>Kirim kode</button>
<p class="tc mut sm" style="margin:14px 0">atau</p>
<button class="btn k2 mb" data-a="masukSosial" data-v="Google">Lanjut dengan Google</button><button class="btn k2" data-a="masukSosial" data-v="Apple">Lanjut dengan Apple</button>
<div class="tc" style="margin-top:8px"><button class="link" data-a="tamu">Lihat-lihat dulu</button></div><p class="tc mut xs">Dengan masuk, kamu setuju dengan <button class="b" style="text-decoration:underline;min-height:24px" data-a="legal" data-v="syarat">syarat layanan</button> dan <button class="b" style="text-decoration:underline;min-height:24px" data-a="legal" data-v="privasi">kebijakan privasi</button>.</p></div>`;
const emailOk = v => /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(v);
I.email = v => { $('#kirimOtp').disabled = !emailOk(v); };
A.kirimOtp = (v, b) => { const em = $('#email').value.trim(); if (!emailOk(em)) return; muat(b, 900, () => go('otp', { em, sisa: 3 })); };
A.masukSosial = (v, b) => { b.style.setProperty('color', 'transparent'); muat(b, 900, () => masukkan({ nama: 'Rani Putri', email: 'rani@contoh.id', hp: '0812 0000 0000' }, true)); };
A.tamu = () => { setelahLogin = null; S.sudahKenal = true; reset(['beranda'], 'naik'); };

L.otp = ({ em }) => atas('Kode verifikasi') + `<div class="body pad"><h1 style="margin:8px 0">Cek email kamu</h1><p class="mut mb">Kode 6 angka sudah dikirim ke <b class="b" style="color:var(--ink)">${esc(em)}</b>.</p><div class="otp" id="otp">${[0, 1, 2, 3, 4, 5].map(i => `<input inputmode="numeric" maxlength="6" data-i="otp" data-k="${i}" aria-label="Angka ke-${i + 1}" ${i ? '' : 'autocomplete="one-time-code"'}>`).join('')}</div><p class="err" id="eOtp" style="margin:10px 0"></p><button class="link" id="ulangOtp" data-a="ulangOtp" disabled style="color:var(--mut)">Kirim ulang dalam <span class="num" id="dtk">60</span> detik</button><div class="sim"><p class="sm"><b class="b">Mode prototipe.</b> Email tidak benar-benar dikirim. Pakai kode <b class="bb">123456</b>.</p></div></div>`;
SETELAH.otp = (el, p, ulang) => {
  $('input', el).focus({ preventScroll: true });
  $$('.otp input', el).forEach((x, i, arr) => x.addEventListener('keydown', e => { if (e.key === 'Backspace' && !x.value && i) { arr[i - 1].value = ''; arr[i - 1].classList.remove('ada'); arr[i - 1].focus(); } }));
  let s = 60; const tm = setInterval(() => { const d = $('#dtk', el); if (!d || !el.isConnected) return clearInterval(tm); d.textContent = --s; if (s <= 0) { clearInterval(tm); const b = $('#ulangOtp', el); b.disabled = false; b.style.color = ''; b.textContent = 'Kirim ulang kode'; } }, 1000);
};
A.ulangOtp = () => { toast('Kode baru dikirim'); segar(); };
I.otp = (v, el) => {
  const kotak = $$('#otp input'), k = +el.dataset.k, angka = v.replace(/\D/g, '');
  [...(angka || ' ')].forEach((c, j) => { const x = kotak[k + j]; if (x) { x.value = c.trim(); x.classList.toggle('ada', !!c.trim()); } });
  if (angka) kotak[Math.min(5, k + angka.length)].focus();
  const kode = kotak.map(x => x.value).join('');
  if (kode.length < 6) return;
  const p = kini().p;
  if (kode !== '123456') {
    p.sisa--; $('#otp').classList.add('goyang'); getar([30, 40, 30]);
    $('#eOtp').textContent = p.sisa > 0 ? `Kode salah. Sisa ${p.sisa} percobaan.` : 'Percobaan habis. Minta kode baru.';
    setTimeout(() => { $('#otp')?.classList.remove('goyang'); kotak.forEach(x => { x.value = ''; x.classList.remove('ada'); x.disabled = p.sisa <= 0; }); if (p.sisa > 0) kotak[0].focus(); else { const b = $('#ulangOtp'); p.sisa = 3; if (b) { b.disabled = false; b.style.color = ''; b.textContent = 'Kirim ulang kode'; } } }, 320);
    return;
  }
  getar(20); $('#eOtp').textContent = '';
  if (p.em === S.akunLama?.email) masukkan(S.akunLama); else if (p.em === 'rani@contoh.id') masukkan({ nama: 'Rani Putri', email: p.em, hp: '0812 0000 0000' }, true); else setTimeout(() => ganti('lengkapi', { em: p.em }), 250);
};
L.lengkapi = ({ em }) => atas('Lengkapi profil') + `<div class="body pad"><p class="mut mb">Nama ini dipakai sebagai kontak pemesan. Bisa diubah kapan saja.</p><label class="fld"><span>Nama lengkap</span><input class="in" id="nNama" autocomplete="name" placeholder="Nama kamu" data-enter="#simpanN"></label><label class="fld"><span>Nomor HP</span><input class="in" id="nHp" inputmode="tel" autocomplete="tel" placeholder="08xx xxxx xxxx" data-enter="#simpanN"></label><p class="err" id="eN" role="alert"></p></div><div class="bar"><button class="btn" id="simpanN" data-a="simpanN" data-v="${esc(em)}">Selesai</button></div>`;
A.simpanN = (em, b) => { const nama = $('#nNama').value.trim(), hp = $('#nHp').value.trim(); if (nama.length < 2) return $('#eN').textContent = 'Isi nama lengkap kamu.'; if (hp.replace(/\D/g, '').length < 9) return $('#eN').textContent = 'Nomor HP minimal 9 angka.'; muat(b, 700, () => masukkan({ nama, email: em, hp })); };
function masukkan(u, contoh) {
  if (S.akunLama && S.akunLama.email !== u.email) { S.order = []; S.penumpang = []; S.simpan = [{ n: 'Favorit', items: [] }]; S.alert = []; S.bantuan = []; S.saldo = 50000; }
  S.user = u; S.akunLama = u; S.sudahKenal = true;
  if (contoh && !S.order.length) isiContoh();
  if (!S.penumpang.length) S.penumpang.push({ nama: u.nama, jenis: 'Dewasa' });
  getar([15, 30, 15]);
  const f = setelahLogin; setelahLogin = null;
  if (f) f(); else reset(['beranda'], 'naik');
  toast(`Halo, ${esc(u.nama.split(' ')[0])}`);
}

/* ---------- Beranda ---------- */
const KAT = [['hotel', 'Hotel', 'hotel'], ['pesawat', 'Pesawat', 'pesawat'], ['kereta', 'Kereta', 'kereta']];
const fbaris = (i, l, v, a, d = '') => `<button class="fbaris" data-a="${a}" data-v="${d}">${ic(i)}<span class="f1"><small>${l}</small><b>${v}</b></span></button>`;
const teksTamu = q => `${q.tamu} tamu, ${q.kamar} kamar`;
const teksPax = (q, t) => [`${q.dewasa} dewasa`, t === 'pesawat' && q.anak ? `${q.anak} anak` : '', q.bayi ? `${q.bayi} bayi` : ''].filter(Boolean).join(', ');
const namaT = (t, id) => { const x = tempat(t, id); return `${x.n} (${id})`; };
function formCari() {
  const t = S.cat, q = S.q[t];
  if (t === 'hotel') return fbaris('pin', 'Tujuan', kota(q.kota).n + ', ' + kota(q.kota).p, 'lokasi', 'hotel.kota') + fbaris('kal', 'Tanggal menginap', `${fmt(q.in)} – ${fmt(q.out)}`, 'kalender', 'hotel') + fbaris('tamu', 'Tamu dan kamar', teksTamu(q), 'tamuSheet', 'hotel');
  return (t === 'pesawat' ? `<div style="padding:4px 0 8px">${seg('pp', [['0', 'Sekali jalan'], ['1', 'Pulang-pergi']], q.pp ? '1' : '0').replace('class="seg"', 'class="seg" style="background:var(--bg)"')}</div>` : '') +
    `<div class="row" style="gap:0"><div class="f1">${fbaris(t === 'kereta' ? 'kereta' : 'pesawat', 'Dari', namaT(t, q.dari), 'lokasi', t + '.dari')}<hr class="hr" style="margin:0">${fbaris('pin', 'Ke', namaT(t, q.ke), 'lokasi', t + '.ke')}</div><button class="ib" data-a="tukar" aria-label="Tukar asal dan tujuan" style="background:var(--aq);color:var(--teal2)">${ic('tukar')}</button></div><hr class="hr" style="margin:0">` +
    fbaris('kal', q.pp ? 'Berangkat dan pulang' : 'Berangkat', q.pp ? `${fmt(q.tgl)} – ${fmt(q.pulang)}` : fmt(q.tgl), 'kalender', t) + fbaris('tamu', 'Penumpang', teksPax(q, t), 'tamuSheet', t);
}
const kartuHotel = (h, mini = false, i = 0) => { const q = S.q.hotel, n = malam(q.in, q.out), tot = h.h * n * q.kamar; return `<div class="hk u ${mini ? 'mini' : ''}" style="--i:${i}"><button class="buka tap" data-a="hotel" data-v="${h.id}"><span class="foto" style="display:block">${adegan(h.s, h.seed)}</span><span class="isi"><span class="row sb" style="align-items:flex-start"><b class="bb f1" style="display:block">${h.n}</b>${mini ? '' : skor(h)}</span><span class="sm mut" style="display:block;margin:2px 0 8px">${mini ? skor(h) + ' ' : ''}${mini ? kota(h.k).n : `${h.tipe} di ${h.area}, ${h.ul} ulasan`}</span>${mini ? '' : `<span class="badge ok" style="margin-bottom:10px">Ada kamar batal gratis</span><br>`}<span class="harga num">${rp(mini ? h.h : tot)}</span><span class="xs mut" style="display:block">${mini ? 'per malam, termasuk pajak' : `${n} malam, ${q.kamar} kamar, termasuk pajak`}</span></span></button>${hati('h', h.id)}</div>`; };
const kartuKota = (k, kelas = '') => { const m = Math.min(...HOTEL.filter(h => h.k === k.id).map(h => h.h)); return `<div class="wrapd"><button class="dest tap ${kelas}" data-a="keKota" data-v="${k.id}">${adegan(k.s, k.seed)}<span class="lb"><b>${k.n}</b><span>mulai ${rp(m)}</span></span></button>${hati('k', k.id)}</div>`; };
L.beranda = () => {
  const lanjut = orderAktif()[0], u = S.user;
  return `<div class="body"><div class="hero"><div class="foto">${adegan('laut', 3)}</div><div class="isi"><div class="row sb" style="gap:8px"><div class="f1"><p class="sm mut" style="line-height:1.2">${u ? 'Selamat datang' : 'Holiday.com'}</p><b class="bb">${u ? 'Halo, ' + esc(u.nama.split(' ')[0]) : 'Halo, pelancong'}</b></div><button class="ib w" data-a="notif" aria-label="Notifikasi">${ic('lonceng')}${u && S.notif.some(n => n.baru) ? '<span class="titik"></span>' : ''}</button>${u ? `<button data-a="tab" data-v="akun" class="ava tap" style="width:48px;height:48px" aria-label="Buka akun">${inisial(u.nama)}</button>` : `<button class="btn auto kecil" data-a="kelogin">Masuk</button>`}</div><h1>Mau liburan<br>ke mana?</h1></div></div>
  <div class="pad" style="padding-top:8px"><button class="scari tap" data-a="lokasi" data-v="semua">${ic('cari')}Cari kota, hotel, atau stasiun</button>
  <div style="margin:12px 0">${seg('cat', KAT, S.cat)}</div>
  <div class="card" style="padding:6px 16px 16px"><div class="ganti">${formCari()}</div><button class="btn" style="margin-top:10px" data-a="cari">Cari ${KAT.find(x => x[0] === S.cat)[1].toLowerCase()}</button></div>
  ${lanjut && u ? `<div class="sec"><h2>Perjalanan berikutnya</h2></div>${kartuOrder(lanjut)}` : ''}
  ${S.riwayat.length ? `<div class="sec"><h2>Lanjutkan pencarian</h2></div><div class="gs">${S.riwayat.slice(0, 3).map((r, i) => `<button class="card tap" style="width:220px;margin:0" data-a="ulangi" data-v="${i}"><span class="row">${ic(r.t === 'hotel' ? 'hotel' : r.t)}<span class="f1"><b class="b" style="display:block">${r.j}</b><span class="xs mut">${r.x}</span></span></span></button>`).join('')}</div>` : ''}
  <div class="sec"><h2>Destinasi populer</h2><button class="link" data-a="tab" data-v="jelajah">Lihat semua</button></div><div class="gs">${KOTA.slice(0, 5).map(k => kartuKota(k)).join('')}</div>
  <div class="sec"><h2>Promo</h2></div><div class="gs">${PROMO.map(p => `<button class="promo tap" data-a="promoInfo" data-v="${p.k}">${ic('tag')}<span class="f1"><b class="bb" style="display:block">${p.k}</b><span class="sm">${p.n}</span></span></button>`).join('')}</div>
  <div class="sec"><h2>Hotel pilihan di ${kota(S.q.hotel.kota).n}</h2></div>${HOTEL.filter(h => h.k === S.q.hotel.kota).sort((a, b) => b.sk - a.sk).slice(0, 3).map((h, i) => kartuHotel(h, true, i)).join('')}</div></div>${menu('beranda')}`;
};
A.cat = v => { const d = KAT.findIndex(x => x[0] === S.cat), k = KAT.findIndex(x => x[0] === v); S.cat = v; getar(8); segar(); geserPil($('.seg'), d, k); };
A.pp = v => { S.q.pesawat.pp = v === '1'; const q = S.q.pesawat; if (q.pp && q.pulang <= q.tgl) q.pulang = tambahHari(q.tgl, 3); segar(); };
A.tukar = () => { const q = S.q[S.cat]; [q.dari, q.ke] = [q.ke, q.dari]; getar(10); segar(); $('[data-a=tukar]').classList.add('putar180'); };
A.notif = () => perlu(() => go('notif'), 'melihat notifikasi');
A.promoInfo = v => { const p = PROMO.find(x => x.k === v); sheet(p.k, `<p class="mb">${p.n}. ${p.w}. Masukkan kodenya saat checkout.</p><button class="btn" data-a="salinPromo" data-v="${v}">Salin kode</button>`); };
A.salinPromo = v => { tutupSheet(); A.salin(v); };
A.keKota = v => { S.cat = 'hotel'; S.q.hotel.kota = v; S.f = filterAwal(); go('hasil'); };
A.ulangi = v => { const r = S.riwayat[+v]; S.cat = r.t; Object.assign(S.q[r.t], r.q); go(r.t === 'hotel' ? 'hasil' : 'hasilT', { t: r.t, leg: 0 }); };
A.cari = (v, b) => {
  const t = S.cat, q = S.q[t];
  if (t !== 'hotel' && q.dari === q.ke) { $('.card').classList.add('goyang'); setTimeout(() => $('.card')?.classList.remove('goyang'), 320); return toast('Asal dan tujuan tidak boleh sama'); }
  const r = t === 'hotel' ? { t, j: kota(q.kota).n, x: `${fmt(q.in)} – ${fmt(q.out)}`, q: { ...q } } : { t, j: `${tempat(t, q.dari).n} ke ${tempat(t, q.ke).n}`, x: fmt(q.tgl), q: { ...q } };
  S.riwayat = [r, ...S.riwayat.filter(x => x.j !== r.j || x.t !== t)].slice(0, 5); S.f = filterAwal();
  getar(20); const k = b.getBoundingClientRect(); titikKlik = { x: k.left + k.width / 2, y: k.top + k.height / 2 };
  b.classList.add('bulat'); muat(b, tenang() ? 300 : 800, () => go(t === 'hotel' ? 'hasil' : 'hasilT', { t, leg: 0, baru: true }, 'iris'));
};

/* ---------- Jelajah ---------- */
let tema = 'Semua';
L.jelajah = () => { const d = KOTA.filter(k => tema === 'Semua' || k.t === tema), hs = HOTEL.filter(h => d.some(k => k.id === h.k)).sort((a, b) => b.sk - a.sk).slice(0, 4); return `<header class="top tab"><h1>Jelajah</h1><button class="ib w" data-a="go" data-v="petaKota" aria-label="Lihat peta Indonesia">${ic('peta')}</button></header><div class="body pad"><button class="scari tap mb" data-a="lokasi" data-v="semua">${ic('cari')}Cari kota, hotel, atau stasiun</button><div class="chips mb">${['Semua', 'Pantai', 'Alam', 'Budaya', 'Kota'].map(x => `<button class="chip ${x === tema ? 'on' : ''}" data-a="tema" data-v="${x}" aria-pressed="${x === tema}">${x}</button>`).join('')}</div>
<div class="duak">${d.map((k, i) => `<div class="u" style="--i:${i};${i === 0 ? 'grid-column:1/-1' : ''}">${kartuKota(k, 'lebar')}</div>`).join('')}</div><div class="sec"><h2>Skor tertinggi</h2></div>${hs.map((h, i) => kartuHotel(h, true, i)).join('')}</div>${menu('jelajah')}`; };
A.tema = v => { tema = v; segar(); $('.scr:not([inert])').classList.add('enter'); };
const petaLatar = `<svg viewBox="0 0 390 700" preserveAspectRatio="xMidYMid slice" style="position:absolute;inset:0;width:100%;height:100%" aria-hidden="true"><rect width="390" height="700" fill="#CDE3DA"/><path d="M0 0h150q-30 120 10 190T60 420q-30 60 10 280H0z" fill="#A9D8DF"/><path d="M210 90q60-30 110 20t30 130-70 60-80-90 10-120zM230 430q70-20 110 30t-10 110-110-20-40-90z" fill="#BAD8C6"/><path d="M120 0q60 160 20 260t80 190 60 250M390 120Q240 190 160 280T70 560M200 330l190 60" stroke="#fff" stroke-width="9" fill="none"/><path d="M300 0q-30 150 20 260t-40 440M390 560q-120-30-230 30" stroke="#fff" stroke-width="5" fill="none" opacity=".8"/></svg>`;
const POSK = { lbj: [84, 66], ubd: [60, 62], yog: [42, 50], bdg: [26, 42], jkt: [20, 30], mlg: [74, 51], sby: [60, 38] };
L.petaKota = () => atas('Peta destinasi') + `<div class="body" style="position:relative">${petaLatar}${KOTA.map((k, i) => `<button class="pin" style="left:${POSK[k.id][0]}%;top:${POSK[k.id][1] + 6}%;animation-delay:${i * 60}ms" data-a="keKota" data-v="${k.id}">${k.n}</button>`).join('')}<span class="badge abu" style="position:absolute;left:14px;bottom:14px">Peta contoh</span></div>`;

/* ---------- Pilih lokasi ---------- */
A.lokasi = v => go('lokasi', { v }, 'naik');
function saranLokasi(v, k) {
  const c = x => x.toLowerCase().includes(k.toLowerCase());
  const hk = KOTA.filter(x => c(x.n + x.p)).map(x => item('pin', x.n, 'pilihL', 'hotel:' + x.id, '', x.p));
  const hh = HOTEL.filter(x => k.length > 1 && c(x.n)).map(x => item('hotel', x.n, 'hotel', x.id, '', kota(x.k).n));
  const tr = (t, l) => l.filter(x => c(x.n + x.b + x.id)).map(x => item(t, `${x.n} (${x.id})`, 'pilihL', t + ':' + x.id, '', x.b));
  if (v === 'semua') return [...hk, ...hh, ...(k.length > 1 ? [...tr('pesawat', BANDARA), ...tr('kereta', STASIUN)] : [])];
  return v.startsWith('hotel') ? [...hk, ...hh] : tr(v.split('.')[0], v.startsWith('kereta') ? STASIUN : BANDARA);
}
L.lokasi = ({ v }) => atas(v.endsWith('dari') ? 'Berangkat dari' : v.endsWith('ke') ? 'Pergi ke' : 'Cari tujuan') + `<div class="pad" style="padding-bottom:12px;flex:none"><input class="in" data-i="lokasi" placeholder="${v.startsWith('kereta') ? 'Kota atau stasiun' : v.startsWith('pesawat') ? 'Kota atau bandara' : 'Kota, hotel, atau stasiun'}" aria-label="Cari lokasi" autocomplete="off"></div><div class="body pad" id="saran">${isiSaran(v, '')}</div>`;
const isiSaran = (v, k) => { const x = saranLokasi(v, k); return x.length ? `${k ? '' : '<p class="sm mut" style="margin-bottom:8px">Populer</p>'}<div class="grup">${x.join('')}</div>` : kosong('kota', 'Tidak ketemu', `Tidak ada hasil untuk "${esc(k)}". Coba nama kota lain.`); };
SETELAH.lokasi = el => $('input', el).focus({ preventScroll: true });
I.lokasi = v => { $('#saran').innerHTML = isiSaran(kini().p.v, v.trim()); };
A.pilihL = x => {
  const { v } = kini().p, [t, id] = x.split(':');
  if (v === 'semua') { S.cat = t; if (t === 'hotel') { S.q.hotel.kota = id; tumpuk.pop(); return go('hasil'); } const q = S.q[t]; if (q.dari === id) q.dari = q.ke; q.ke = id; tumpuk.pop(); return reset(['beranda'], 'mundur'); }
  const [c, f] = v.split('.'), q = S.q[c]; const lain = f === 'dari' ? 'ke' : 'dari';
  if (c !== 'hotel' && q[lain] === id) q[lain] = q[f]; q[f] = id; kembali();
};

/* ---------- Kalender ---------- */
A.kalender = v => { const q = S.q[v]; go('kalender', { v, a: v === 'hotel' ? q.in : q.tgl, b: v === 'hotel' ? q.out : q.pp ? q.pulang : null, rentang: v === 'hotel' || !!q.pp }, 'naik'); };
const hargaTgl = (v, d) => { const q = S.q[v === 'ubah' ? 'hotel' : v], dasar = v === 'hotel' ? Math.min(...HOTEL.filter(h => h.k === q.kota).map(h => h.h)) : v === 'pesawat' ? 910000 : v === 'kereta' ? 220000 : 0; const w = tgl(d).getDay(); return Math.round(dasar * (.92 + (acak(v + d) % 20) / 100 + ([5, 6].includes(w) ? .18 : 0)) / 1000) * 1000; };
const penuh = d => acak('penuh' + d) % 19 === 0;
L.kalender = ({ v, a, b, rentang }) => {
  const m0 = hariIni(); let bl = '';
  for (let m = 0; m < 4; m++) {
    const p = new Date(m0.getFullYear(), m0.getMonth() + m, 1), jml = new Date(p.getFullYear(), p.getMonth() + 1, 0).getDate(), geser = (p.getDay() + 6) % 7;
    const hr = Array.from({ length: jml }, (_, i) => iso(new Date(p.getFullYear(), p.getMonth(), i + 1))), tampil = hr.filter(d => d >= lusa(0) && !penuh(d)), min = v !== 'ubah' && tampil.length ? Math.min(...tampil.map(d => hargaTgl(v, d))) : 0;
    if (!hr.some(d => d >= lusa(0))) continue;
    bl += `<h2 style="margin:20px 0 10px">${p.toLocaleDateString('id-ID', { month: 'long', year: 'numeric' })}</h2><div class="kl">${'Sen Sel Rab Kam Jum Sab Min'.split(' ').map(x => `<span class="hari">${x}</span>`).join('')}${'<span></span>'.repeat(geser)}${hr.map(d => { const mati = d < lusa(0) || penuh(d), h = v === 'ubah' ? 0 : hargaTgl(v, d); return `<button data-a="tglPilih" data-v="${d}" ${mati ? 'disabled' : ''} class="${d === a || d === b ? 'uj' : b && d > a && d < b ? 'dl' : ''}" aria-label="${fmtp(d)}${penuh(d) && d >= lusa(0) ? ', penuh' : ''}" aria-pressed="${d === a || d === b}">${+d.slice(8)}<small class="${h === min && h ? 'mur' : ''}">${d < lusa(0) ? '' : penuh(d) ? 'penuh' : h ? rbk(h) : ''}</small></button>`; }).join('')}</div>`;
  }
  const lbl = v === 'hotel' ? ['Masuk', 'Keluar'] : ['Berangkat', 'Pulang'];
  return atas(v === 'ubah' ? 'Pilih tanggal baru' : 'Pilih tanggal', rentang ? 'Ketuk tanggal awal, lalu tanggal akhir' : v === 'ubah' ? 'Lama perjalanan tetap sama' : 'Harga termurah berwarna hijau') + `<div class="body pad">${bl}</div><div class="bar"><div class="f1 sm">${rentang ? `<b class="b">${a ? fmt(a) : lbl[0]}</b> – <b class="b">${b ? fmt(b) : lbl[1]}</b>${v === 'hotel' && a && b ? `<br><span class="mut">${malam(a, b)} malam</span>` : ''}` : `<b class="b">${fmt(a)}</b>`}</div><button class="btn" style="flex:none;width:150px" data-a="tglSimpan" ${rentang && !b ? 'disabled' : ''}>Pilih</button></div>`;
};
A.tglPilih = d => { const p = kini().p; getar(8); if (!p.rentang) p.a = d; else if (!p.a || p.b || d <= p.a) { p.a = d; p.b = null; } else p.b = d; segar(); };
A.tglSimpan = () => { const { v, a, b, fn } = kini().p; if (fn) { tumpuk.pop(); return AKSI_TGL[fn](a); } const q = S.q[v]; if (v === 'hotel') { q.in = a; q.out = b; } else { q.tgl = a; if (b) q.pulang = b; } kembali(); };
const AKSI_TGL = {};

/* ---------- Tamu ---------- */
A.tamuSheet = t => sheetUlang(() => {
  const q = S.q[t], br = t === 'hotel' ? [['tamu', 'Tamu', 'Dewasa dan anak', 1, 12], ['kamar', 'Kamar', '', 1, 6]] : t === 'pesawat' ? [['dewasa', 'Dewasa', '12 tahun ke atas', 1, 7], ['anak', 'Anak', '2 sampai 11 tahun', 0, 6], ['bayi', 'Bayi', 'Di bawah 2 tahun', 0, q.dewasa]] : [['dewasa', 'Dewasa', '3 tahun ke atas', 1, 4], ['bayi', 'Bayi', 'Di bawah 3 tahun, tanpa kursi', 0, q.dewasa]];
  sheet(t === 'hotel' ? 'Tamu dan kamar' : 'Penumpang', br.map(([k, l, x, mn, mx]) => `<div class="card row"><div class="f1"><b class="b">${l}</b><p class="sm mut">${x}</p></div><div class="step"><button data-a="pax" data-v="${t}:${k}:-1" ${q[k] <= mn ? 'disabled' : ''} aria-label="Kurangi ${l}">${ic('kurang')}</button><b class="bb num naik">${q[k]}</b><button data-a="pax" data-v="${t}:${k}:1" ${q[k] >= mx ? 'disabled' : ''} aria-label="Tambah ${l}">${ic('tambah')}</button></div></div>`).join('') + `<button class="btn mt" data-a="tutup">Selesai</button>`);
});
A.pax = v => { const [t, k, d] = v.split(':'), q = S.q[t]; q[k] += +d; if (k === 'dewasa' && q.bayi > q.dewasa) q.bayi = q.dewasa; getar(8); A.tamuSheet(t); segar(); $('#view').inert = true; $(`[data-v="${v}"]`)?.focus(); };

/* ---------- Hasil hotel ---------- */
const URUT = { rek: 'Rekomendasi', murah: 'Harga terendah', skor: 'Skor tertinggi', bintang: 'Bintang terbanyak' };
const jumlahFilter = () => { const f = S.f; return (f.maks < 1500000) + (f.bt > 0) + (f.sk > 0) + f.f.length + (f.batal ? 1 : 0); };
function saringHotel() {
  const f = S.f; const l = HOTEL.filter(h => h.k === S.q.hotel.kota && h.h <= f.maks && h.bt >= f.bt && h.sk >= f.sk && f.f.every(x => h.f.includes(x)));
  return l.sort({ rek: (a, b) => b.sk * b.ul - a.sk * a.ul, murah: (a, b) => a.h - b.h, skor: (a, b) => b.sk - a.sk, bintang: (a, b) => b.bt - a.bt }[S.urut]);
}
const barHasil = () => { const n = jumlahFilter(), f = S.f; return `<div class="chips" style="margin:0;padding:0 20px 12px"><button class="chip ${n ? 'on' : ''}" data-a="filter">${ic('saring', 's')}Filter${n ? ' (' + n + ')' : ''}</button><button class="chip" data-a="urutan">${ic('urut', 's')}${URUT[S.urut]}</button><button class="chip ${f.sk >= 8.5 ? 'on' : ''}" data-a="fcepat" data-v="sk">Skor 8,5+</button><button class="chip ${f.f.includes('kolam') ? 'on' : ''}" data-a="fcepat" data-v="kolam">Kolam</button><button class="chip ${f.f.includes('sarapan') ? 'on' : ''}" data-a="fcepat" data-v="sarapan">Sarapan</button></div>`; };
L.hasil = p => { const q = S.q.hotel, l = saringHotel(); return atas(kota(q.kota).n, `${fmt(q.in)} – ${fmt(q.out)}<br>${teksTamu(q)}`, `<button class="ib" data-a="buatAlert" aria-label="Ingatkan jika harga turun">${ic('lonceng')}</button><button class="ib" data-a="ubahCari" aria-label="Ubah pencarian">${ic('ubah')}</button>`) + barHasil() + `<div class="body pad">${p.baru ? [1, 2].map(() => '<div class="sk mb" style="height:280px"></div>').join('') : l.length ? `<p class="sm mut mb">${l.length} penginapan</p>${l.map((h, i) => kartuHotel(h, false, Math.min(i, 5))).join('')}` : kosong('sawah', 'Belum ada yang cocok', 'Coba longgarkan filter atau ganti tanggal.', '<button class="btn" data-a="hapusFilter">Hapus filter</button>')}</div>${l.length && !p.baru ? `<button class="btn auto kecil" data-a="go" data-v="peta" style="position:absolute;bottom:22px;left:50%;margin-left:-52px;width:104px;background:var(--ink);z-index:4">${ic('peta', 's')}Peta</button>` : ''}`; };
SETELAH.hasil = (el, p) => { if (p.baru && !window.MODE_GALERI) setTimeout(() => { p.baru = false; if (kini().p === p) { segar(); $('.scr:not([inert])').classList.add('enter'); } }, 750); };
A.fcepat = v => { const f = S.f; if (v === 'sk') f.sk = f.sk >= 8.5 ? 0 : 8.5; else f.f = f.f.includes(v) ? f.f.filter(x => x !== v) : [...f.f, v]; segar(); $('.scr:not([inert])').classList.add('enter'); };
A.hapusFilter = () => { S.f = filterAwal(); tutupSheet(); segar(); };
A.ubahCari = () => sheetUlang(() => { const s = S.cat; S.cat = 'hotel'; sheet('Ubah pencarian', `<div class="card" style="padding:4px 16px">${formCari()}</div>`); S.cat = s; });
A.urutan = () => sheet('Urutkan', `<div class="grup">${Object.entries(URUT).map(([k, l]) => `<button class="item" data-a="setUrut" data-v="${k}"><span class="f1 ${S.urut === k ? 'bb' : ''}">${l}</span>${S.urut === k ? ic('cek') : ''}</button>`).join('')}</div>`);
A.setUrut = v => { S.urut = v; tutupSheet(); segar(); $('.scr:not([inert])').classList.add('enter'); };
A.filter = () => sheetUlang(() => { const f = S.f; sheet('Filter', `<h3>Harga per malam</h3><div class="row sb sm"><span class="mut">Sampai</span><b class="b num" id="vMaks">${f.maks >= 1500000 ? 'Semua harga' : rp(f.maks)}</b></div><input type="range" min="250000" max="1500000" step="50000" value="${f.maks}" data-i="maks" aria-label="Harga tertinggi">
<h3 style="margin:8px 0 10px">Bintang minimal</h3><div class="chips">${[0, 2, 3, 4, 5].map(x => `<button class="chip ${f.bt === x ? 'on' : ''}" data-a="fset" data-v="bt:${x}">${x ? x + ' bintang' : 'Semua'}</button>`).join('')}</div>
<h3 style="margin:20px 0 10px">Skor ulasan</h3><div class="chips">${[0, 8, 8.5, 9].map(x => `<button class="chip ${f.sk === x ? 'on' : ''}" data-a="fset" data-v="sk:${x}">${x ? String(x).replace('.', ',') + '+' : 'Semua'}</button>`).join('')}</div>
<h3 style="margin:20px 0 10px">Fasilitas</h3><div style="display:flex;flex-wrap:wrap;gap:8px">${Object.entries(FAS).map(([k, [i, l]]) => `<button class="chip ${f.f.includes(k) ? 'on' : ''}" data-a="fset" data-v="f:${k}" aria-pressed="${f.f.includes(k)}">${ic(i, 's')}${l}</button>`).join('')}</div>
<div class="row mt"><button class="btn k2" data-a="hapusFilter">Hapus</button><button class="btn" data-a="pakaiFilter" id="nFilter">Lihat ${saringHotel().length} hotel</button></div>`); });
A.fset = v => { const [k, x] = v.split(':'), f = S.f, y = $('.sheet .is').scrollTop; if (k === 'f') f.f = f.f.includes(x) ? f.f.filter(z => z !== x) : [...f.f, x]; else if (k === 'batal') f.batal = !f.batal; else f[k] = +x; A.filter(); $('.sheet .is').scrollTop = y; };
I.maks = v => { S.f.maks = +v; $('#vMaks').textContent = +v >= 1500000 ? 'Semua harga' : rp(+v); $('#nFilter').textContent = `Lihat ${saringHotel().length} hotel`; };
A.pakaiFilter = () => { tutupSheet(); segar(); $('.scr:not([inert])').classList.add('enter'); };
let pinPilih = null;
L.peta = () => { const l = saringHotel(), h = l.find(x => x.id === pinPilih) || l[0], q = S.q.hotel, n = malam(q.in, q.out) * q.kamar; return atas('Peta ' + kota(q.kota).n, `${l.length} penginapan`) + `<div class="body" style="position:relative">${petaLatar}${l.map((x, i) => `<button class="pin num ${x.id === h?.id ? 'on' : ''}" style="left:${x.x}%;top:${x.y}%;animation-delay:${i * 70}ms" data-a="pilihPin" data-v="${x.id}" aria-label="${x.n}, ${rp(x.h * n)}">${rbk(x.h * n)}</button>`).join('')}<span class="badge abu" style="position:absolute;left:14px;top:10px">Peta contoh</span></div>${h ? `<div style="padding:12px 16px 8px;flex:none">${kartuHotel(h, true)}</div>` : ''}`; };
A.pilihPin = v => { pinPilih = v; getar(8); segar(); };

/* ---------- Detail hotel ---------- */
A.hotel = v => go('hotelD', { id: v }, 'foto');
const kataSkor = s => s >= 9 ? 'Istimewa' : s >= 8.5 ? 'Sangat baik' : s >= 8 ? 'Baik' : 'Cukup';
L.hotelD = ({ id, kmr }) => {
  const h = hotel(id), q = S.q.hotel, n = malam(q.in, q.out), r = KAMAR.find(x => x.id === kmr), hg = x => Math.round(h.h * x.m / 1000) * 1000;
  return `<div class="datas"><button class="ib w" data-a="kembali" aria-label="Kembali">${ic('kembali')}</button><span class="f1"></span><button class="ib w" data-a="bagikan" data-v="${h.n} di Holiday.com" aria-label="Bagikan">${ic('bagi')}</button><button class="hati ${tersimpanKah('h', id) ? 'on' : ''}" style="background:#fff" data-a="hati" data-v="h:${id}" aria-label="Simpan ke favorit" aria-pressed="${tersimpanKah('h', id)}">${ic('hati')}</button></div>
<div class="body" id="dbody"><button class="dfoto foto" style="display:block;width:100%" data-a="galeri" data-v="${id}" aria-label="Lihat semua foto">${adegan(h.s, h.seed)}<span class="badge" style="position:absolute;right:16px;bottom:44px;background:rgba(16,44,52,.78);color:#fff">1 dari 5 foto</span></button>
<div class="dpanel"><div class="row sb" style="align-items:flex-start"><h1 class="f1">${h.n}</h1><span class="badge">${'★'.repeat(h.bt)}</span></div><p class="mut row sm" style="gap:6px;margin-top:6px">${ic('pin', 's')}${h.area}, ${kota(h.k).n}</p>
<button class="row sb" style="width:100%;min-height:52px;margin-top:8px" data-a="go" data-v="ulasanH"><span class="row" style="gap:8px"><span class="skor">${ic('bintang')}<b class="bb" data-odo="${h.sk}" data-jenis="skor">${h.sk.toFixed(1).replace('.', ',')}</b></span><span class="mut sm">${h.ul} ulasan</span></span><span class="badge">${kataSkor(h.sk)}</span></button>
<div class="row sb" style="margin:10px 0 18px"><div><span class="harga num" style="font-size:26px" data-odo="${(r ? hg(r) : h.h) * n * q.kamar}">${rp((r ? hg(r) : h.h) * n * q.kamar)}</span><p class="sm mut">${n} malam, ${q.kamar} kamar, termasuk pajak</p></div></div>
<div class="fas">${h.f.slice(0, 4).map(f => `<div><i>${ic(FAS[f][0])}</i>${FAS[f][1]}</div>`).join('')}</div>
<button class="card row mt" style="width:100%;margin-top:20px" data-a="kalender" data-v="hotel">${ic('kal')}<span class="f1"><b class="b" style="display:block">${fmt(q.in)} – ${fmt(q.out)}</b><span class="sm mut">${teksTamu(q)}</span></span><span class="link">Ubah</span></button>
<div class="sec"><h2>Pilih kamar</h2></div>${KAMAR.map(k => { const muatkah = k.max * q.kamar >= q.tamu; return `<button class="kmr tap ${kmr === k.id ? 'on' : ''}" data-a="pilihKamar" data-v="${k.id}" ${muatkah ? '' : 'disabled style="opacity:.6"'} aria-pressed="${kmr === k.id}"><span class="pc">${ic('cek')}</span><span class="foto">${adegan('kamar', k.seed)}</span><span class="f1"><b class="bb">${k.n}</b><span class="sm mut" style="display:block">${k.max} tamu, ${k.kasur}</span><span class="sm b ${k.batal ? 'ok' : 'mut'}" style="display:block;margin-top:4px">${k.batal ? `Batal gratis s.d. ${fmt(tambahHari(q.in, -2))}` : 'Tidak bisa refund'}</span><span class="sm mut" style="display:block">${muatkah ? (k.sarapan ? 'Termasuk sarapan' : 'Tanpa sarapan') : 'Tidak cukup untuk jumlah tamu'}</span><span class="b num" style="display:block;margin-top:4px">${rp(hg(k))} <span class="xs mut">/ malam</span></span></span></button>`; }).join('')}
<div class="sec"><h2>Lokasi</h2></div><div class="card" style="height:150px;position:relative;overflow:hidden">${petaLatar}<span class="pin on" style="left:50%;top:60%">${h.n}</span></div>
<div class="sec"><h2>Ulasan tamu</h2><button class="link" data-a="go" data-v="ulasanH">Lihat semua</button></div><div class="card"><div class="row sb"><b class="b">${ULASAN[0].n}</b><span class="badge">${String(ULASAN[0].sk).replace('.', ',')}</span></div><p class="mt sm">${ULASAN[0].x}</p></div>
<div class="sec"><h2>Aturan menginap</h2></div><div class="card sm"><div class="row sb"><span class="mut">Masuk</span><b class="b">mulai 14.00</b></div><hr class="hr"><div class="row sb"><span class="mut">Keluar</span><b class="b">sebelum 12.00</b></div></div></div></div>
<div class="bar"><div class="f1"><b class="harga num">${rp((r ? hg(r) : h.h) * n * q.kamar)}</b><p class="xs mut">${r ? r.n : 'mulai dari'}, ${n} malam</p></div><button class="btn" style="flex:none;width:150px" data-a="pesanHotel" data-v="${id}">${r ? 'Pesan' : 'Pilih kamar'}</button></div>`;
};
SETELAH.hotelD = (el, p, ulang) => {
  if (!ulang) odometer(el);
  const b = $('#dbody', el), f = $('.dfoto', el); let y0 = null;
  b.addEventListener('scroll', () => { f.style.transform = `translateY(${b.scrollTop * .35}px)`; }, { passive: true });
  // Panel ditarik ke bawah: foto ikut meregang.
  b.addEventListener('touchstart', e => { y0 = b.scrollTop <= 0 ? e.touches[0].clientY : null; }, { passive: true });
  b.addEventListener('touchmove', e => { if (y0 === null) return; const d = Math.max(0, Math.min(140, (e.touches[0].clientY - y0) * .5)); f.style.height = 300 + d + 'px'; }, { passive: true });
  b.addEventListener('touchend', () => { f.animate([{}, { height: '300px' }], { duration: 260, easing: 'ease-out' }); f.style.height = ''; y0 = null; });
};
A.pilihKamar = v => { kini().p.kmr = v; getar(8); segar(); };
A.pesanHotel = id => {
  const p = kini().p; if (!p.kmr) { const x = $('.kmr'); x.scrollIntoView({ behavior: tenang() ? 'auto' : 'smooth', block: 'center' }); return toast('Pilih kamar dulu'); }
  const h = hotel(id), k = KAMAR.find(x => x.id === p.kmr), q = { ...S.q.hotel };
  perlu(() => { const n = malam(q.in, q.out), hg = Math.round(h.h * k.m / 1000) * 1000; C = { t: 'hotel', h: id, k: k.id, q, judul: h.n, sub: `${k.n}, ${n} malam`, s: h.s, seed: h.seed, mulai: q.in, akhir: q.out, baris: [[`${rp(hg)} × ${n} malam${q.kamar > 1 ? ` × ${q.kamar} kamar` : ''}`, hg * n * q.kamar]], batal: k.batal ? { gratis: tambahHari(q.in, -2) } : { pct: 100 }, slot: ['Tamu utama'], orang: [], kontak: null, kursi: [], metode: 'qris' }; go('dataPesan'); }, 'memesan');
};
A.galeri = v => go('galeri', { id: v }, 'naik');
L.galeri = ({ id }) => { const h = hotel(id); return atas('Foto', h.n) + `<div class="body pad">${[[h.s, h.seed, 'Tampak luar'], ['kamar', h.seed, 'Kamar'], ['kolam', h.seed + 1, 'Area bersama'], ['resto', 0, 'Ruang makan'], [kota(h.k).s, h.seed + 2, 'Sekitar hotel']].map(([s, x, l], i) => `<figure class="mb u" style="--i:${i}"><div class="foto" style="height:220px;border-radius:20px">${adegan(s, x)}</div><figcaption class="sm mut" style="margin-top:6px">${l}</figcaption></figure>`).join('')}<p class="xs mut">Gambar ilustrasi untuk prototipe.</p></div>`; };
L.ulasanH = () => { const id = [...tumpuk].reverse().find(x => x.n === 'hotelD')?.p.id || 'h1', h = hotel(id); return atas('Ulasan', h.n) + `<div class="body pad"><div class="card row mb" style="gap:18px"><b style="font-size:40px;line-height:1" class="bb num">${h.sk.toFixed(1).replace('.', ',')}</b><div class="f1"><b class="b">${kataSkor(h.sk)}</b>${[['Kebersihan', .3], ['Lokasi', -.2], ['Pelayanan', .1]].map(([l, d]) => `<div class="row xs" style="gap:8px;margin-top:6px"><span style="width:76px" class="mut">${l}</span><span class="f1" style="height:6px;border-radius:3px;background:var(--bg)"><span style="display:block;height:6px;border-radius:3px;background:var(--teal);width:${Math.min(98, (h.sk + d) * 10)}%"></span></span></div>`).join('')}</div></div>${ULASAN.map(u => `<div class="card"><div class="row sb"><b class="b">${u.n}</b><span class="badge">${String(u.sk.toFixed(1)).replace('.', ',')}</span></div><p class="sm" style="margin-top:8px">${u.x}</p></div>`).join('')}<p class="xs mut mt">Ulasan contoh untuk prototipe.</p></div>`; };

/* ---------- Pesawat dan kereta ---------- */
const hOp = (o, d) => Math.round(o.h * (.94 + (acak(o.id + d) % 16) / 100) / 1000) * 1000;
const jalur = (o, a, b) => `<div class="jalur"><div><b class="num">${o.j}</b><span class="sm mut">${a}</span></div><div class="g"><span>${durasi(o.d)}</span><em>${o.tr ? o.tr + ' transit' : 'langsung'}</em></div><div class="tr"><b class="num">${o.t}${o.esok ? '<sup class="xs">+1</sup>' : ''}</b><span class="sm mut">${b}</span></div></div>`;
const opKepala = (o, t) => `<div class="row"><span class="op" style="background:${o.c}">${ic(t)}</span><div class="f1"><b class="b">${o.n}</b><p class="xs mut">${o.k}, ${o.kls}</p></div></div>`;
L.hasilT = p => {
  const { t, leg } = p, q = S.q[t], [a, b] = leg ? [q.ke, q.dari] : [q.dari, q.ke], d = leg ? q.pulang : q.tgl;
  let l = OPS[t].slice(); if (t === 'pesawat' && S.ft.langsung) l = l.filter(o => !o.tr);
  l.sort(S.ft.urut === 'murah' ? (x, y) => hOp(x, d) - hOp(y, d) : S.ft.urut === 'cepat' ? (x, y) => x.d - y.d : (x, y) => x.j.localeCompare(y.j));
  const min = Math.min(...l.map(o => hOp(o, d)));
  const hari = [-2, -1, 0, 1, 2, 3].map(n => tambahHari(d, n)).filter(x => x >= lusa(0) && (!leg || x >= q.tgl));
  return atas(`${tempat(t, a).n} ke ${tempat(t, b).n}`, `${q.pp ? (leg ? 'Pulang, ' : 'Pergi, ') : ''}${fmt(d)}, ${teksPax(q, t)}`) + `<div class="chips" style="margin:0;padding:0 20px 10px">${hari.map(x => `<button class="chip ${x === d ? 'on' : ''}" style="flex-direction:column;gap:0;padding:6px 14px;min-height:52px;justify-content:center;border-radius:16px" data-a="tglT" data-v="${x}"><span class="sm">${fmt(x)}</span><span class="xs mut num">${rbk(Math.min(...OPS[t].map(o => hOp(o, x))))}</span></button>`).join('')}</div><div class="chips" style="margin:0;padding:0 20px 12px">${t === 'pesawat' ? `<button class="chip ${S.ft.langsung ? 'on' : ''}" data-a="langsung" aria-pressed="${S.ft.langsung}">Langsung saja</button>` : ''}${[['murah', 'Termurah'], ['cepat', 'Tercepat'], ['pagi', 'Paling pagi']].map(([k, x]) => `<button class="chip ${S.ft.urut === k ? 'on' : ''}" data-a="urutT" data-v="${k}" aria-pressed="${S.ft.urut === k}">${x}</button>`).join('')}</div>
<div class="body pad">${p.baru ? '<div class="sk mb" style="height:160px"></div>'.repeat(4) : l.map((o, i) => `<button class="tk tap u" style="--i:${i}" data-a="opsi" data-v="${o.id}">${opKepala(o, t)}${jalur(o, a, b)}<div class="row sb"><span>${hOp(o, d) === min ? '<span class="badge ok">Termurah hari ini</span>' : t === 'kereta' && o.sisa < 10 ? `<span class="badge warn">Sisa ${o.sisa} kursi</span>` : ''}</span><span class="tr"><b class="harga num">${rp(hOp(o, d))}</b><span class="xs mut" style="display:block">per orang, termasuk pajak</span></span></div></button>`).join('')}</div>`;
};
SETELAH.hasilT = SETELAH.hasil;
A.tglT = d => { const p = kini().p, q = S.q[p.t]; if (p.leg) q.pulang = d; else { q.tgl = d; if (q.pp && q.pulang < d) q.pulang = tambahHari(d, 2); } segar(); $('.scr:not([inert])').classList.add('enter'); };
A.langsung = () => { S.ft.langsung = !S.ft.langsung; segar(); $('.scr:not([inert])').classList.add('enter'); };
A.urutT = v => { S.ft.urut = v; segar(); $('.scr:not([inert])').classList.add('enter'); };
A.opsi = id => { const p = kini().p; go('detailT', { t: p.t, leg: p.leg, id, pergi: p.pergi }); };
L.detailT = ({ t, leg, id }) => {
  const q = S.q[t], o = OPS[t].find(x => x.id === id), [a, b] = leg ? [q.ke, q.dari] : [q.dari, q.ke], d = leg ? q.pulang : q.tgl, h = hOp(o, d);
  const ttk = (j, n, x) => `<div class="row" style="align-items:flex-start;gap:14px"><b class="bb num" style="width:50px">${j}</b><span style="width:14px;height:14px;border-radius:50%;background:var(--teal);margin-top:4px;flex:none"></span><div class="f1"><b class="b">${n}</b><p class="sm mut">${x}</p></div></div>`;
  return atas(t === 'kereta' ? 'Detail kereta' : 'Detail penerbangan', fmtp(d)) + `<div class="body pad"><div class="card u">${opKepala(o, t)}<hr class="hr">${ttk(o.j, namaT(t, a), tempat(t, a).b)}<div style="margin:6px 0 6px 70px;border-left:2px dashed #8FB0B6;padding:10px 0 10px 20px" class="sm mut">${durasi(o.d)}${o.tr ? ', transit 1 kali' : ', langsung'}</div>${ttk(o.t + (o.esok ? '*' : ''), namaT(t, b), tempat(t, b).b + (o.esok ? ', tiba esok hari' : ''))}</div>
<div class="card u" style="--i:1"><h3 class="mb">Termasuk di tiket</h3>${(t === 'kereta' ? [['koper', 'Bagasi 20 kg'], ['kursi', 'Pilih kursi gratis']] : [['koper', 'Bagasi 20 kg, kabin 7 kg'], ['kursi', 'Pilih kursi gratis']]).map(([i, x]) => `<div class="row" style="min-height:44px"><span class="bx">${ic(i)}</span>${x}</div>`).join('')}</div>
<div class="card u" style="--i:2"><h3 style="margin-bottom:8px">Ubah dan batal</h3><p class="sm">Ubah jadwal lewat aplikasi sampai 24 jam sebelum berangkat.</p><p class="sm" style="margin-top:6px">Biaya batal <b class="b">${t === 'kereta' ? '25%' : '30%'}</b> dari harga tiket.</p></div></div><div class="bar"><div class="f1"><b class="harga num">${rp(h)}</b><p class="xs mut">per orang, termasuk pajak</p></div><button class="btn" style="flex:none;width:150px" data-a="pilihOp">${t === 'pesawat' && q.pp && !leg ? 'Pilih pulang' : 'Pesan'}</button></div>`;
};
A.pilihOp = () => {
  const { t, leg, id, pergi } = kini().p, q = { ...S.q[t] };
  if (t === 'pesawat' && q.pp && !leg) return go('hasilT', { t, leg: 1, pergi: id });
  perlu(() => {
    const legs = [{ o: OPS[t].find(x => x.id === (leg ? pergi : id)), d: q.tgl, a: q.dari, b: q.ke }]; if (leg) legs.push({ o: OPS[t].find(x => x.id === id), d: q.pulang, a: q.ke, b: q.dari });
    const per = legs.reduce((s, x) => s + hOp(x.o, x.d), 0), br = [[`Dewasa × ${q.dewasa}`, per * q.dewasa]]; if (t === 'pesawat' && q.anak) br.push([`Anak × ${q.anak}`, Math.round(per * .75) * q.anak]); if (q.bayi) br.push([`Bayi × ${q.bayi}`, t === 'kereta' ? 0 : Math.round(per * .1) * q.bayi]);
    C = { t, q, legs: legs.map(x => ({ ...x, o: { ...x.o } })), judul: `${tempat(t, q.dari).n} ke ${tempat(t, q.ke).n}`, sub: legs.map(x => x.o.n + ' ' + x.o.k).join(', '), s: t === 'kereta' ? 'sawah' : 'laut', seed: 1, mulai: q.tgl, akhir: leg ? q.pulang : q.tgl, jam: legs[0].o.j, baris: br, batal: { pct: t === 'kereta' ? 25 : 30 }, slot: [...Array.from({ length: q.dewasa }, (_, i) => `Dewasa ${i + 1}`), ...Array.from({ length: t === 'pesawat' ? q.anak : 0 }, (_, i) => `Anak ${i + 1}`), ...Array.from({ length: q.bayi }, (_, i) => `Bayi ${i + 1}`)], orang: [], kontak: null, kursi: [], metode: 'qris' };
    go('dataPesan');
  }, 'memesan');
};
