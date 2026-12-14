// Ikon dan ilustrasi. Semua digambar dengan SVG agar prototipe bisa dibuka tanpa internet.
const IK = {
  home: 'M4 11 12 4l8 7v9H4zM10 20v-5h4v5',
  tiket: 'M3 8a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2v2.500a1.500 1.500 0 0 0 0 3V16a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-2.500a1.500 1.500 0 0 0 0-3zM14 6v2M14 11v2M14 16v2',
  kompas: 'M12 3a9 9 0 1 0 .01 0M15.500 8.500l-2 5-5 2 2-5z',
  hati: 'M12 20C5 15 3 11.500 3 8.500A4.500 4.500 0 0 1 12 7a4.500 4.500 0 0 1 9 1.500c0 3-2 6.500-9 11.500z',
  orang: 'M12 4a4 4 0 1 0 .01 0M4.500 20c.5-4 3.500-6 7.500-6s7 2 7.500 6',
  cari: 'M10.500 4a6.500 6.500 0 1 0 .01 0M15.500 15.500 20 20',
  lonceng: 'M6 16V11a6 6 0 0 1 12 0v5l1.500 2h-15zM10 20.500h4',
  pin: 'M12 21c-5-5.500-7-8.500-7-11.500a7 7 0 0 1 14 0c0 3-2 6-7 11.500zM12 7a2.500 2.500 0 1 0 .01 0',
  kal: 'M4 6h16v14H4zM4 10.500h16M8 3.500v4M16 3.500v4',
  tamu: 'M9 5a3.500 3.500 0 1 0 .01 0M2.500 19c.5-3.500 3-5 6.500-5s6 1.500 6.500 5M16 5.300a3.300 3.300 0 0 1 0 6.400M18 14.500c2 .6 3.200 2 3.500 4.500',
  tukar: 'M7 4v15M7 19l-3-3M7 19l3-3M17 20V5M17 5l-3 3M17 5l3 3',
  hotel: 'M4 20V5h10v15M14 10h6v10M2.500 20h19M7 9h1M10.500 9h.5M7 13h1M10.500 13h.5M8 20v-3h2.500v3M17 13.500v.1M17 16.500v.1',
  pesawat: 'M21 3 3 10.500l6.500 3L13 20.500zM21 3 9.500 13.500',
  kereta: 'M7 3h10a2 2 0 0 1 2 2v9a3 3 0 0 1-3 3H8a3 3 0 0 1-3-3V5a2 2 0 0 1 2-2zM5 10.500h14M8.500 14h.1M15.500 14h.1M8 17l-2.500 4M16 17l2.500 4',
  saring: 'M4 7h9M18 7h2M4 17h2M11 17h9M15.500 4.800a2.200 2.200 0 1 0 .01 0M8.500 14.800a2.200 2.200 0 1 0 .01 0',
  urut: 'M4 7h16M4 12h11M4 17h6',
  peta: 'M9 4 3.500 6.500v13L9 17l6 2.500 5.500-2.500V4L15 6.500zM9 4v13M15 6.500v13',
  bagi: 'M12 15V4M8 7.500 12 3.500l4 4M6 11H5v9h14v-9h-1',
  kembali: 'M20 12H5M11 6l-6 6 6 6', tutup: 'M6 6l12 12M18 6 6 18',
  kanan: 'M9.500 5.500 16 12l-6.500 6.500', bawah: 'M5.500 9.500 12 16l6.500-6.500', cek: 'M5 12.500l4.500 4.500L19 7',
  bintang: 'M12 3.500l2.600 5.400 5.900.8-4.300 4.100 1 5.900L12 16.900l-5.200 2.800 1-5.900L3.500 9.700l5.900-.8z',
  wifi: 'M3 9.500a13 13 0 0 1 18 0M6 13a8.500 8.500 0 0 1 12 0M9 16.500a4.300 4.300 0 0 1 6 0M12 19.500v.1',
  kolam: 'M3 18q2.500-2 4.500 0t4.500 0 4.500 0 4.500 0M8 15V6a2 2 0 0 1 3-1.700M16 15V6a2 2 0 0 1 3-1.700M8 8.500h8M8 12h8',
  kopi: 'M5 8h11v6a5 5 0 0 1-5 5h-1a5 5 0 0 1-5-5zM16 10h1.500a2.500 2.500 0 0 1 0 5H16M8.500 3v2M12.500 3v2',
  mobil: 'M4 16v-4l2-5.500h12l2 5.500v4zM4 12h16M7 16v2.500M17 16v2.500M7.500 14v.1M16.500 14v.1',
  gym: 'M3 10v4M6 7v10M18 7v10M21 10v4M6 12h12', ac: 'M12 3v18M4.200 7.500l15.600 9M19.800 7.500l-15.600 9',
  jam: 'M12 3.500a8.500 8.500 0 1 0 .01 0M12 7.500V12l3 2', tag: 'M4 4h8l8 8-8 8-8-8zM8 8v.1',
  qr: 'M4 4h6v6H4zM14 4h6v6h-6zM4 14h6v6H4zM14 14h2.500v2.500H14zM19 14v.1M14 19.500v.1M18 18h2v2',
  bank: 'M3.500 9.500 12 4l8.500 5.500zM5.500 9.500v8M10 9.500v8M14 9.500v8M18.500 9.500v8M3.500 20h17',
  dompet: 'M4 7.500h15a1.500 1.500 0 0 1 1.500 1.500v9a1.500 1.500 0 0 1-1.500 1.500H5.500A1.500 1.500 0 0 1 4 18zM4 7.500 15 4v3.500M16.500 13.500v.1',
  kartu: 'M3 6h18v12H3zM3 10h18M6.500 14.500h4', salin: 'M8 8h12v12H8zM16 8V4H4v12h4', unduh: 'M12 4v11M8 11.500l4 4 4-4M5 20h14',
  perisai: 'M12 3l7.500 3v5.500c0 5-3.500 8-7.500 9.500-4-1.500-7.500-4.500-7.500-9.500V6zM8.500 12l2.500 2.500 4.500-5',
  hp: 'M7 2.500h10v19H7zM11 18.500h2', keluar: 'M14 4H5v16h9M10 12h10.500M17 8l4 4-4 4',
  tanya: 'M12 3.500a8.500 8.500 0 1 0 .01 0M9.500 9.500a2.600 2.600 0 1 1 3.500 2.400c-.7.3-1 .8-1 1.600M12 16.800v.1',
  ubah: 'M4 20l1-4.500L15.500 5l3.500 3.500L8.500 19z', tambah: 'M12 5v14M5 12h14', kurang: 'M5 12h14',
  hapus: 'M4.500 7h15M9 7V4.500h6V7M6.500 7l1 13h9l1-13', surat: 'M3 5.500h18v13H3zM3 6.500l9 7 9-7',
  kunci: 'M5.500 11h13v9.500h-13zM8 11V8a4 4 0 0 1 8 0v3', gerak: 'M3 8h11M3 12h7M3 16h11M17 8l4 4-4 4',
  dok: 'M6 3h8l4 4v14H6zM14 3v4h4M9 12h6M9 16h6', info: 'M12 3.500a8.500 8.500 0 1 0 .01 0M12 11v5.500M12 7.800v.1',
  awas: 'M12 4 2.500 20h19zM12 10v5M12 17.500v.1', koper: 'M6 8h12v12H6zM9 8V4h6v4M10 11.500v5M14 11.500v5',
  kursi: 'M7 4v9h8a2 2 0 0 1 2 2v5M7 13l1 7M17 20H8M10 9h5', kirim: 'M4 12 20 4l-5 16-3.500-6.500z',
  kasur: 'M3 18v-6h18v6M3 15.500h18M5 12V7h14v5M8 12v-2h3v2M13 12v-2h3v2', turun: 'M4 7l6 6 3.500-3.500L20 16M20 11v5h-5',
};
const ic = (n, c = '') => `<svg class="ic ik-${n} ${c}" viewBox="0 0 24 24" aria-hidden="true"><path pathLength="1" d="${IK[n] || IK.info}"/></svg>`;

let _g = 0;
const LANGIT = [['#9BD6DF', '#FFE6CF'], ['#A9D3EA', '#EAF6FA'], ['#F3B68E', '#FFE9D2'], ['#8CC9D6', '#F9EBD9']];
const palem = (x, y, s, c = '#2F6F62') => `<g transform="translate(${x} ${y}) scale(${s})"><path d="M0 0c2-20 0-38 6-58" stroke="#7B6A56" stroke-width="4.500" fill="none" stroke-linecap="round"/>${[-150, -115, -65, -30, 10, -185].map(r => `<path transform="translate(6 -58) rotate(${r})" d="M0 0q16-11 34 1-17-3-34-1z" fill="${c}" stroke="${c}" stroke-width="2"/>`).join('')}</g>`;

const ADEGAN = {
  laut: (seed, sun) => sun() + `<path d="M-10 170Q50 110 110 150T240 140 420 168V210H-10z" fill="#8FBFC2"/><path d="M${150 + seed % 3 * 20} 190Q230 100 290 150T420 178V215H140z" fill="#5E9D8C"/><rect y="186" width="400" height="120" fill="#2FA8B1"/><path d="M0 206q50-8 100 0t100 0 100 0 100 0v100H0z" fill="#1F949F"/><path d="M0 240q50-9 100 0t100 0 100 0 100 0v70H0z" fill="#15828D"/><g transform="translate(${110 + seed % 4 * 22} 196)"><path d="M0 14h54l-9 12H9z" fill="#F7F2E8"/><path d="M26 12V-30l26 38zM22 10V-22L4 8z" fill="#FFFDF8"/></g><path d="M0 300V272q90-22 190 10 60 14 120 18z" fill="#F3DDB8"/>${palem(42, 290, 1)}${palem(74, 296, .75, '#3B8071')}`,
  gunung: (seed, sun) => sun(90) + `<path d="M-10 210 70 130l40 34 70-92 14 8 16-10 14 9 90 100 60-30 60 46V300H-10z" fill="#8FB0BA"/><path d="M180 72l14 8 16-10 14 9 20 22q-34-14-82 4z" fill="#C9D9DB"/><path d="M196 74q-12-22 6-36t-2-34q26 12 18 34t4 34z" fill="#fff" opacity=".65"/><path d="M-10 226q110-40 210-8t220-14v96H-10z" fill="#6A9C8E"/><path d="M-10 226q110-40 210-8t220-14v10q-120 2-220 22t-210-2z" fill="#fff" opacity=".35"/><path d="M-10 262q120-36 230-6t200-16v70H-10z" fill="#3F7A6B"/>${[20, 48, 330, 358, 384].map((x, i) => `<path d="M${x} ${286 - i % 2 * 8}l10-34 10 34z" fill="#2C6154"/>`).join('')}`,
  kota: (seed, sun) => sun(96, 26) + [[0, 60, 120], [50, 44, 170], [96, 50, 104], [150, 40, 196], [196, 56, 140], [258, 46, 178], [310, 44, 120], [350, 60, 158]].map(([x, w, h], i) => `<rect x="${x}" y="${262 - h}" width="${w}" height="${h + 40}" rx="3" fill="${['#8DB3BD', '#6E9BA8', '#A3C4CB'][i % 3]}"/>${Array.from({ length: Math.floor(h / 24) }, (_, r) => `<path d="M${x + 8} ${276 - h + r * 24}h${w - 16}" stroke="${(r + i + seed) % 3 ? '#CFE2E6' : '#FFE3BD'}" stroke-width="5" stroke-dasharray="7 6"/>`).join('')}`).join('') + `<path d="M-5 252q100-26 205-8t210-8v70H-5z" fill="#4E8D7C"/><path d="M-5 276q120-18 210-2t200-8v40H-5z" fill="#2F6F62"/>`,
  candi: (seed, sun) => sun(88, 34) + `<path d="M-10 190q100-50 200-20t220-20v60H-10z" fill="#9DBFB6"/><path d="M-10 214q110-26 210-8t220-10v40H-10z" fill="#fff" opacity=".4"/>${[[60, .75], [130, .95], [200, 1.3], [270, .95], [340, .75]].map(([x, z]) => `<g transform="translate(${x} 244) scale(${z})"><path d="M-30 0c0-38 14-58 30-62 16 4 30 24 30 62z" fill="#7C8B85"/><path d="M0-62V-84" stroke="#7C8B85" stroke-width="6"/><path d="M-14-22l7-8 7 8-7 8zM3-22l7-8 7 8-7 8z" fill="#5C6C67"/></g>`).join('')}<path d="M0 240h400v22H0z" fill="#8F9C95"/><path d="M0 260h400v40H0z" fill="#66766F"/>`,
  sawah: (seed, sun) => sun(84) + `<path d="M-10 170Q80 90 170 140T420 130v80H-10z" fill="#86B3A6"/>${['#A5CC8B', '#8CBD7C', '#74AD73', '#5B9A69', '#47875E'].map((c, i) => `<path d="M-10 ${178 + i * 25}q90 ${-24 + i * 9} 200 ${2 - i}t220 ${-10 + i * 4}V310H-10z" fill="${c}"/><path d="M-10 ${178 + i * 25}q90 ${-24 + i * 9} 200 ${2 - i}t220 ${-10 + i * 4}" fill="none" stroke="#DDEFD0" stroke-width="2.500" opacity=".7"/>`).join('')}<g transform="translate(292 176)"><path d="M-30 0 0-26 30 0z" fill="#A57C52"/><path d="M-18 0h36v20h-36z" fill="#E7CFA6"/></g>${palem(350, 206, 1.15)}${palem(40, 200, .8, '#3B8071')}`,
  kolam: (seed, sun) => sun(80, 26) + `<path d="M-10 190q110-30 220-6t210-10v40H-10z" fill="#7FB5A6"/><path d="M150 96h250v112H150z" fill="#F4EADB"/><path d="M130 100 280 62l140 34v12H130z" fill="#A97E58"/><path d="M176 126h60v82h-60zM252 126h60v82h-60zM328 126h60v82h-60z" fill="#FFD9A3"/><path d="M206 126v82M282 126v82M358 126v82" stroke="#A97E58" stroke-width="3"/><path d="M0 206h400v26H0z" fill="#D8C3A0"/><path d="M0 230h400v70H0z" fill="#33B0B9"/><path d="M20 250h70M130 264h90M260 248h70M60 284h60M300 280h70" stroke="#A6E3E5" stroke-width="4" stroke-linecap="round"/><path d="M28 208l34-14h26l-8 14z" fill="#fff"/>${palem(116, 222, 1.25)}${palem(22, 214, .95, '#3B8071')}`,
  kamar: seed => `<rect width="400" height="300" fill="${['#EFE3D2', '#E3ECEA', '#F1E4DA', '#E6EBEF'][seed % 4]}"/><path d="M0 236h400v64H0z" fill="#C9A983"/><path d="M236 30h140v130H236z" fill="#BFE3EA"/><path d="M236 112q36-18 70-4t70-8v60H236z" fill="#3AA9B2"/><circle cx="340" cy="66" r="16" fill="#FFF4DF"/><path d="M236 30h140v130H236zM306 30v130" fill="none" stroke="#fff" stroke-width="7"/><path d="M222 24h22v146h-22zM368 24h22v146h-22z" fill="#F8F2E8"/><path d="M24 92h186v90H24z" fill="#8C6A4C"/><path d="M34 168h166v60H34z" fill="#fff"/><path d="M34 190h166q30 2 44 48H22q2-30 12-48z" fill="#F9F6F0"/><path d="M22 212h224l4 30H18z" fill="${['#0E7C86', '#D98A57', '#5B9A86', '#6C8FA3'][seed % 4]}"/><rect x="46" y="142" width="62" height="36" rx="10" fill="#FFFDF8"/><rect x="126" y="142" width="62" height="36" rx="10" fill="#FFFDF8"/><path d="M0 178h22v60H0z" fill="#8C6A4C"/><path d="M2 150h20l6 26H-2z" fill="#FFE0A8"/>`,
  resto: () => `<rect width="400" height="300" fill="#E9DFCF"/><path d="M20 250V130a50 50 0 0 1 100 0v120zM150 250V130a50 50 0 0 1 100 0v120zM280 250V130a50 50 0 0 1 100 0v120z" fill="#BFE3EA"/><path d="M20 200q50-20 100 0v50H20zM150 196q50-14 100 0v54H150zM280 200q50-20 100 0v50H280z" fill="#4FB2B6"/><path d="M0 248h400v52H0z" fill="#C39A6E"/><ellipse cx="110" cy="250" rx="62" ry="13" fill="#fff"/><path d="M106 256h8v40h-8zM296 256h8v40h-8z" fill="#8C6A4C"/><ellipse cx="300" cy="250" rx="62" ry="13" fill="#fff"/><circle cx="96" cy="242" r="8" fill="#FFB27A"/><circle cx="124" cy="243" r="6" fill="#0E7C86"/><circle cx="290" cy="242" r="8" fill="#5B9A69"/><path d="M196 0v46" stroke="#8C6A4C" stroke-width="3"/><path d="M180 62a16 16 0 0 1 32 0z" fill="#FFD9A3"/>`,
};
function adegan(k, seed = 0) {
  const id = 'a' + (++_g), [a, b] = LANGIT[seed % 4], mx = 90 + (seed * 67) % 220;
  const sun = (y = 110, r = 30) => `<circle cx="${mx}" cy="${y}" r="${r}" fill="#FFF6E8" opacity=".9"/>`;
  const dasar = `<defs><linearGradient id="${id}" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="${a}"/><stop offset=".75" stop-color="${b}"/></linearGradient></defs><rect width="400" height="300" fill="url(#${id})"/>`;
  return `<svg class="adegan" viewBox="0 0 400 300" preserveAspectRatio="xMidYMid slice" aria-hidden="true">${dasar}${(ADEGAN[k] || ADEGAN.resto)(seed, sun)}</svg>`;
}
