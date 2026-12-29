/*
 * Improved Slimes: a tiny pixel-art engine shared by every branding page.
 *
 * Art is drawn on small canvases (1 canvas pixel = 1 art pixel) and scaled up
 * with nearest-neighbour sampling, so every output image stays crisp.
 * Everything is deterministic: random scenery uses a seeded generator.
 */
(function (global) {
  'use strict';

  // ---------------------------------------------------------------- palette
  const C = {
    ink: '#08130f',        // outlines, the deepest swamp night
    n0: '#0a1713',
    n1: '#0e1f1a',
    n2: '#132a22',
    n3: '#19362b',
    n4: '#204335',
    n5: '#285240',
    n6: '#31624c',
    n7: '#3c7458',

    slimeDeep: '#25611f',
    slimeDark: '#3d8c2f',
    slimeCore: '#3f8c31',
    slimeCoreEdge: '#2b6a24',
    slimeMid: '#5fb342',
    slime: '#72c74d',
    slimeLight: '#9ee26c',
    slimeGlow: '#d4f9ab',
    face: '#173a1b',

    mist: '#ebfbe2',
    mistDim: '#b5d8aa',
    haze: '#6f977d',

    lime: '#a8ec5e',
    limeLight: '#d4ff98',
    limeDark: '#6fb83a',

    gold: '#ffcf3f',
    goldLight: '#fff0a0',
    goldDark: '#c98a1e',
    goldDeep: '#7d4c12',

    flame: '#ff8a3d',
    flameHot: '#ffcf4a',
    flameCore: '#fff3c0',

    magic: '#b56cff',
    magicLight: '#e0bcff',
    magicDark: '#7434c4',

    steel: '#b8c3cd',
    steelLight: '#eef3f6',
    steelDark: '#6b7987',
    iron: '#5b6470',
    ironLight: '#8a95a3',
    ironDark: '#363c45',

    wood: '#9a6436',
    woodLight: '#c08550',
    woodDark: '#653a1f',
    woodDeep: '#3f2414',

    red: '#e04450',
    redLight: '#ff7f87',
    redDark: '#9a2433',

    water: '#113634',
    waterLight: '#1c4f4b',
    waterDeep: '#0a2423',

    lily: '#3f8f3a',
    lilyLight: '#62b04f',
    lilyDark: '#27602a',

    mud: '#3a2d1e',
    mudDark: '#251c13',

    glass: '#d8eef7',
    glassDark: '#8fb0c2',
  };

  // ----------------------------------------------------------------- random
  function rng(seed) {
    let a = seed >>> 0;
    return function () {
      a = (a + 0x6d2b79f5) >>> 0;
      let t = a;
      t = Math.imul(t ^ (t >>> 15), t | 1);
      t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
      return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
    };
  }

  // ---------------------------------------------------------------- canvas
  function canvas(w, h) {
    const c = document.createElement('canvas');
    c.width = w;
    c.height = h;
    const ctx = c.getContext('2d');
    ctx.imageSmoothingEnabled = false;
    return c;
  }

  function px(ctx, x, y, color) {
    if (!color) return;
    ctx.fillStyle = color;
    ctx.fillRect(x, y, 1, 1);
  }

  function rect(ctx, x, y, w, h, color) {
    ctx.fillStyle = color;
    ctx.fillRect(x, y, w, h);
  }

  /** Nearest-neighbour upscale of an art canvas into a new canvas. */
  function scaled(src, s) {
    const c = canvas(src.width * s, src.height * s);
    const ctx = c.getContext('2d');
    ctx.imageSmoothingEnabled = false;
    ctx.drawImage(src, 0, 0, c.width, c.height);
    return c;
  }

  /** Lightens (f > 1) or darkens (f < 1) a hex colour. */
  function shade(hex, f) {
    return '#' + [0, 2, 4].map((i) => Math.max(0, Math.min(255, Math.round(parseInt(hex.slice(1 + i, 3 + i), 16) * f))).toString(16).padStart(2, '0')).join('');
  }

  // ------------------------------------------------------------- dithering
  const BAYER4 = [
    [0, 8, 2, 10],
    [12, 4, 14, 6],
    [3, 11, 1, 9],
    [15, 7, 13, 5],
  ];

  /** Picks between two colours using an ordered dither (t in 0..1). */
  function dither(x, y, t, a, b) {
    return (BAYER4[y & 3][x & 3] + 0.5) / 16 < t ? b : a;
  }

  /** Vertical gradient through `stops` (array of colours) with ordered dithering. */
  function vGradient(ctx, x0, y0, w, h, stops) {
    const n = stops.length - 1;
    for (let y = 0; y < h; y++) {
      const f = (y / Math.max(1, h - 1)) * n;
      const i = Math.min(n - 1, Math.floor(f));
      const t = f - i;
      for (let x = 0; x < w; x++) {
        px(ctx, x0 + x, y0 + y, dither(x0 + x, y0 + y, t, stops[i], stops[i + 1]));
      }
    }
  }

  /** Soft circular glow made of dithered rings, drawn only where `mask` allows. */
  function glow(ctx, cx, cy, radius, colors, mask) {
    const n = colors.length;
    for (let y = Math.floor(cy - radius); y <= cy + radius; y++) {
      for (let x = Math.floor(cx - radius); x <= cx + radius; x++) {
        if (mask && !mask(x, y)) continue;
        const d = Math.hypot(x + 0.5 - cx, y + 0.5 - cy) / radius;
        if (d >= 1) continue;
        const f = (1 - d) * n; // 0 at the rim, n at the centre
        const i = Math.floor(f);
        const t = f - i;
        if (i === 0) {
          if ((BAYER4[y & 3][x & 3] + 0.5) / 16 < t) px(ctx, x, y, colors[0]);
        } else {
          px(ctx, x, y, dither(x, y, t, colors[i - 1], colors[Math.min(i, n - 1)]));
        }
      }
    }
  }

  // ---------------------------------------------------------------- sprites
  /**
   * A sprite from an ASCII map. `.` and space are transparent; every other
   * character is looked up in `pal`.
   */
  function sprite(rows, pal) {
    const w = rows[0].length;
    rows.forEach((r, i) => {
      if (r.length !== w) throw new Error(`sprite row ${i} is ${r.length} wide, expected ${w}`);
      [...r].forEach((ch) => {
        if (ch !== '.' && ch !== ' ' && !(ch in pal)) throw new Error(`no colour for '${ch}'`);
      });
    });
    const data = rows.map((r) => [...r].map((ch) => (ch === '.' || ch === ' ' ? null : pal[ch])));
    return { w, h: rows.length, data };
  }

  /** Adds a one-pixel outline around every filled pixel (the sprite grows by 2). */
  function outlined(spr, color = C.ink) {
    const w = spr.w + 2, h = spr.h + 2;
    const at = (x, y) => (x >= 0 && y >= 0 && x < spr.w && y < spr.h ? spr.data[y][x] : null);
    const data = [];
    for (let y = -1; y < h - 1; y++) {
      const row = [];
      for (let x = -1; x < w - 1; x++) {
        const c = at(x, y);
        if (c) row.push(c);
        else if (at(x - 1, y) || at(x + 1, y) || at(x, y - 1) || at(x, y + 1)) row.push(color);
        else row.push(null);
      }
      data.push(row);
    }
    return { w, h, data };
  }

  /**
   * A shaded sprite from an inside-test: pixels touching the outside on the top
   * or left get the light shade, on the bottom or right the dark shade, and a
   * one-pixel outline is added around the shape (so the sprite grows by 2).
   */
  function bevel(w, h, inside, col) {
    const ins = (x, y) => x >= 0 && y >= 0 && x < w && y < h && inside(x, y);
    const data = [];
    for (let y = -1; y <= h; y++) {
      const row = [];
      for (let x = -1; x <= w; x++) {
        let c = null;
        if (ins(x, y)) {
          if (!ins(x, y - 1) || !ins(x - 1, y)) c = col.light || col.fill;
          else if (!ins(x, y + 1) || !ins(x + 1, y)) c = col.dark || col.fill;
          else c = col.fill;
          if (col.paint) c = col.paint(x, y, c) || c;
        } else if (col.outline && (ins(x - 1, y) || ins(x + 1, y) || ins(x, y - 1) || ins(x, y + 1))) {
          c = col.outline;
        }
        row.push(c);
      }
      data.push(row);
    }
    return { w: w + 2, h: h + 2, data };
  }

  /** Shaded sprite from a mask drawn with `#` (inside) and `.` (outside). */
  function mask(rows, col) {
    const w = rows[0].length;
    return bevel(w, rows.length, (x, y) => rows[y][x] === '#', col);
  }

  function draw(ctx, spr, x, y, opts = {}) {
    for (let j = 0; j < spr.h; j++) {
      for (let i = 0; i < spr.w; i++) {
        const c = spr.data[opts.flipY ? spr.h - 1 - j : j][opts.flip ? spr.w - 1 - i : i];
        if (c) px(ctx, x + i, y + j, opts.tint || c);
      }
    }
  }

  /** Puts several sprites into one, later ones on top. `parts` is [[sprite, x, y], ...]. */
  function compose(w, h, parts) {
    const data = Array.from({ length: h }, () => Array(w).fill(null));
    parts.forEach(([spr, ox, oy]) => spr.data.forEach((row, j) => row.forEach((c, i) => {
      const x = ox + i, y = oy + j;
      if (c && x >= 0 && y >= 0 && x < w && y < h) data[y][x] = c;
    })));
    return { w, h, data };
  }

  /** Draws a sprite onto its own canvas, scaled by `s`. */
  function spriteCanvas(spr, s) {
    const c = canvas(spr.w, spr.h);
    draw(c.getContext('2d'), spr, 0, 0);
    return scaled(c, s);
  }

  // -------------------------------------------------------- sprite library
  const S = {};

  /**
   * A slime: a squishy translucent cube with a darker core and a face.
   * `w` and `h` are the body size without the outline, so a slime can be
   * squashed (wide and low) or stretched mid-bounce.
   * opts.mood: 'happy' (default), 'grumpy', 'scared' or 'sleepy'.
   */
  S.slime = (w = 12, h = w, opts = {}) => {
    const r = Math.min(w, h) >= 14 ? 3 : Math.min(w, h) >= 8 ? 2 : 1;
    const inside = (x, y) => {
      if (x < 0 || y < 0 || x >= w || y >= h) return false;
      const cx = x < r ? r : x >= w - r ? w - r - 1 : x;
      const cy = y < r ? r : y >= h - r ? h - r - 1 : y;
      return Math.hypot(x - cx, y - cy) <= r - 0.25;
    };
    const tint = opts.tint || {};
    const col = {
      glow: tint.glow || C.slimeGlow, light: tint.light || C.slimeLight, fill: tint.fill || C.slime,
      core: tint.core || C.slimeCore, coreEdge: tint.coreEdge || C.slimeCoreEdge, dark: tint.dark || C.slimeDark,
      mid: tint.mid || C.slimeMid,
      deep: tint.deep || C.slimeDeep, face: tint.face || C.face,
    };

    // Inner core: a darker cube floating inside the translucent shell.
    const big = Math.min(w, h) >= 12;
    const cw = Math.max(3, Math.round(w * (big ? 0.62 : 0.64))), ch = Math.max(2, Math.round(h * (big ? 0.5 : 0.6)));
    const cx0 = Math.floor((w - cw) / 2), cy0 = Math.max(1, Math.round(h * 0.3));
    const inCore = (x, y) => x >= cx0 && x < cx0 + cw && y >= cy0 && y < cy0 + ch;

    const body = bevel(w, h, inside, {
      fill: col.fill, light: col.light, dark: col.dark, outline: C.ink,
      paint: (x, y, c) => {
        let out = c;
        // Shell gets darker towards the bottom.
        if (c === col.fill) out = dither(x, y, (y / h) * 1.3 - 0.3, col.fill, col.mid);
        if (y === h - 1 && c === col.dark) out = col.deep;
        if (inCore(x, y)) {
          const top = y === cy0, left = x === cx0, right = x === cx0 + cw - 1, bottom = y === cy0 + ch - 1;
          out = big && (top || left || right || bottom) ? col.coreEdge : col.core;
          if (big && (top || left) && !(top && left)) out = dither(x, y, 0.5, col.core, col.coreEdge);
        }
        return out;
      },
    });

    const set = (x, y, c) => {
      if (x >= 0 && y >= 0 && x < w && y < h && inside(x, y)) body.data[y + 1][x + 1] = c;
    };

    // Shine in the top-left corner of the shell.
    if (w >= 6) {
      set(r, 1, col.glow); set(r + 1, 1, col.glow); set(1, r, col.glow);
      if (w >= 12) { set(r + 2, 1, col.light); set(1, r + 1, col.light); set(r, 2, col.glow); set(1, r + 2, col.light); }
      if (w >= 18) { set(r + 3, 1, col.glow); set(r + 4, 1, col.light); }
    } else {
      set(1, 1, col.glow);
    }

    // Face, sitting on the core.
    const mood = opts.mood || 'happy';
    const eyeW = cw >= 17 ? 3 : cw >= 11 ? 2 : 1;
    const eyeH = ch >= 11 ? 4 : ch >= 7 ? 3 : ch >= 5 ? 2 : 1;
    const eyeY = cy0 + (ch >= 7 ? 2 : ch >= 4 ? 1 : 0);
    const inset = cw >= 17 ? 3 : cw >= 11 ? 2 : 1;
    const eyeL = cx0 + inset;                 // left eye, leftmost column
    const eyeR = cx0 + cw - inset - eyeW;     // right eye, leftmost column
    const eye = (x0) => {
      if (mood === 'sleepy') {
        for (let i = -1; i <= eyeW; i++) if (i >= 0 || eyeW > 1) set(x0 + i, eyeY + eyeH - 1, col.face);
        return;
      }
      for (let j = 0; j < eyeH; j++) for (let i = 0; i < eyeW; i++) set(x0 + i, eyeY + j, col.face);
      if (eyeW > 1 && eyeH > 1) set(x0 + eyeW - 1, eyeY, '#ffffff');
    };
    eye(eyeL); eye(eyeR);
    if (mood === 'grumpy') {
      set(eyeL - 1, eyeY - 1, col.face); set(eyeL, eyeY - 1, col.face);
      set(eyeR + eyeW, eyeY - 1, col.face); set(eyeR + eyeW - 1, eyeY - 1, col.face);
    }
    const mouthY = Math.min(cy0 + ch - 1, eyeY + eyeH + (ch >= 6 ? 1 : 0));
    if (ch < 4) return body; // too small for a mouth
    const mid = cx0 + Math.floor(cw / 2);
    if (mood === 'scared') {
      set(mid - 1, mouthY, col.face); set(mid, mouthY, col.face);
      if (ch >= 7) { set(mid - 1, mouthY + 1, col.face); set(mid, mouthY + 1, col.face); }
    } else if (mood === 'grumpy') {
      set(mid - 1, mouthY + 1, col.face); set(mid, mouthY, col.face); set(mid - 2, mouthY + 1, col.face); set(mid + 1, mouthY + 1, col.face);
    } else if (cw >= 9) {
      set(mid - 2, mouthY, col.face); set(mid - 1, mouthY + 1, col.face); set(mid, mouthY + 1, col.face); set(mid + 1, mouthY, col.face);
    } else if (cw >= 5) {
      set(mid - 1, mouthY, col.face); set(mid, mouthY, col.face);
    } else {
      set(mid, mouthY, col.face);
    }
    if (mood === 'scared' && w >= 8) {
      // A drop of sweat on the forehead.
      set(w - 3, 1, '#dff6ff'); set(w - 3, 2, '#9fd3ef');
    }
    return body;
  };

  /** Bob's gold crown; 'big' is the one he wears on the banner and icon. */
  S.crown = (big = false) => outlined(big ? sprite([
    'y.....y.....y',
    'yy...yyy...yy',
    'ygy.yggGy.ygy',
    'gggggggggggGg',
    'ggrrggbbggrrg',
    'ggRrggBbggRrg',
    'ddddddddddddd',
  ], { y: C.goldLight, g: C.gold, G: C.goldLight, d: C.goldDark, r: C.red, R: C.redLight, b: '#3fb8ef', B: '#a8ecff' })
    : sprite([
      'y...y...y',
      'yg.ygy.gy',
      'ggggggggg',
      'ggrgbgrgg',
      'ddddddddd',
    ], { y: C.goldLight, g: C.gold, d: C.goldDark, r: C.red, b: '#3fb8ef' }));

  // A sword pointing up and to the right.
  S.sword = () => outlined(sprite([
    '..........ls',
    '.........lsd',
    '........lsd.',
    '.......lsd..',
    '......lsd...',
    '.....lsd....',
    '.g..lsd.....',
    '..glsd......',
    '...gg.......',
    '..wggg......',
    '.wd...g.....',
    'pp..........',
  ], { l: C.steelLight, s: C.steel, d: C.steelDark, g: C.gold, w: C.wood, p: C.goldDark }));

  S.flame = () => outlined(sprite([
    '...a...',
    '..aba..',
    '.abba..',
    '.abcba.',
    'abcdcba',
    'abcdcba',
    '.bcdcb.',
    '..bbb..',
  ], { a: C.flame, b: C.flameHot, c: C.flameCore, d: '#ffffff' }));

  S.potion = () => outlined(sprite([
    '..www..',
    '..ggg..',
    '..gmg..',
    '.gmmmg.',
    'gMmmmmg',
    'gMmmmmg',
    'gmmmmdg',
    '.gmddg.',
    '..ggg..',
  ], { w: C.wood, g: C.glass, m: C.magic, M: C.magicLight, d: C.magicDark }));

  S.heart = (big = false) => outlined(big ? sprite([
    '.rrr...rrr.',
    'rWRrr.rrrrr',
    'rRrrrrrrrrr',
    'rRrrrrrrrrd',
    '.rrrrrrrrd.',
    '..rrrrrrd..',
    '...rrrrd...',
    '....rdd....',
    '.....d.....',
  ], { r: C.red, R: C.redLight, W: '#ffffff', d: C.redDark }) : sprite([
    '.rr.rr.',
    'rRrrrrr',
    'rRrrrrr',
    '.rrrrd.',
    '..rrd..',
    '...d...',
  ], { r: C.red, R: C.redLight, d: C.redDark }));

  S.shield = () => mask([
    '#########',
    '#########',
    '#########',
    '#########',
    '#########',
    '.#######.',
    '.#######.',
    '..#####..',
    '...###...',
  ], {
    fill: C.steel, light: C.steelLight, dark: C.steelDark, outline: C.ink,
    paint: (x, y) => (x >= 3 && x <= 5 && y >= 1 && y <= 6 && !(y === 6 && x !== 4) ? (y === 1 || x === 3 ? C.slimeLight : C.slime) : null),
  });

  S.anvil = () => mask([
    '############',
    '.##########.',
    '....####....',
    '....####....',
    '...######...',
    '..########..',
  ], { fill: C.iron, light: C.ironLight, dark: C.ironDark, outline: C.ink });

  S.star = () => mask([
    '....#....',
    '....#....',
    '...###...',
    '..#####..',
    '#########',
    '..#####..',
    '...###...',
    '....#....',
    '....#....',
  ], { fill: C.lime, light: C.limeLight, dark: C.limeDark, outline: C.ink });

  S.sparkle = (color = C.lime, core = '#ffffff') => sprite([
    '..a..',
    '..b..',
    'abcba',
    '..b..',
    '..a..',
  ], { a: C.n7, b: color, c: core });

  /** A rising bubble of slime, radius 1 to 3. */
  S.bubble = (r = 2) => {
    const d = r * 2 + 1;
    const data = Array.from({ length: d }, () => Array(d).fill(null));
    for (let y = 0; y < d; y++) for (let x = 0; x < d; x++) {
      const dist = Math.hypot(x - r, y - r);
      if (dist <= r + 0.3 && dist > r - 0.8) data[y][x] = (x + y < d - 1) ? C.slimeLight : C.slimeDark;
    }
    if (r >= 2) data[1][1] = C.slimeGlow; else data[0][1] = C.slimeGlow;
    return { w: d, h: d, data };
  };

  S.arrow = () => mask([
    '..#####..',
    '..#####..',
    '..#####..',
    '..#####..',
    '#########',
    '.#######.',
    '..#####..',
    '...###...',
    '....#....',
  ], { fill: C.lime, light: C.limeLight, dark: C.limeDark, outline: C.ink });

  S.tray = () => mask([
    '#.........#',
    '#.........#',
    '###########',
  ], { fill: C.mist, light: '#ffffff', dark: C.mistDim, outline: C.ink });

  S.question = () => mask([
    '.#####.',
    '###.###',
    '##...##',
    '....###',
    '...###.',
    '..###..',
    '..##...',
    '.......',
    '..##...',
    '..##...',
  ], { fill: C.gold, light: C.goldLight, dark: C.goldDark, outline: C.ink });

  S.gear = (d = 13) => {
    const c = d / 2;
    const inside = (x, y) => {
      const dx = x + 0.5 - c, dy = y + 0.5 - c;
      const r = Math.hypot(dx, dy);
      const a = Math.atan2(dy, dx) + Math.PI / 8;
      const tooth = ((a / (Math.PI / 4)) % 1 + 1) % 1 < 0.5;
      if (r < d * 0.16) return false;
      return r <= d * 0.36 || (r <= d * 0.5 && tooth);
    };
    return bevel(d, d, inside, { fill: C.steel, light: C.steelLight, dark: C.steelDark, outline: C.ink });
  };

  S.puzzle = () => mask([
    '....####........',
    '...######.......',
    '...######.......',
    '....####........',
    '############....',
    '############....',
    '############....',
    '############.##.',
    '..##############',
    '..##############',
    '..##############',
    '..##############',
    '############.##.',
    '############....',
    '############....',
    '############....',
  ], { fill: C.slime, light: C.slimeLight, dark: C.slimeDark, outline: C.ink });

  S.speech = () => {
    const inside = (x, y) => {
      const X = x + 0.5, Y = y + 0.5;
      const inRect = (X >= 1 && X <= 14 && Y >= 0 && Y <= 9) && !(
        (X < 2 && Y < 1) || (X > 13 && Y < 1) || (X < 2 && Y > 8) || (X > 13 && Y > 8));
      const tail = Y > 9 && Y <= 12 && X >= 3 && X <= 3 + (12 - Y) * 1.4 + 0.5;
      return inRect || tail;
    };
    const dots = [[4, 4], [5, 4], [7, 4], [8, 4], [10, 4], [11, 4], [4, 5], [5, 5], [7, 5], [8, 5], [10, 5], [11, 5]];
    return bevel(15, 12, inside, {
      fill: C.mist, light: '#ffffff', dark: C.mistDim, outline: C.ink,
      paint: (x, y) => (dots.some(([a, b]) => a === x && b === y) ? C.n3 : null),
    });
  };

  S.hammer = () => {
    const head = mask([
      '.##########.',
      '############',
      '############',
      '.##########.',
    ], { fill: C.steel, light: C.steelLight, dark: C.steelDark, outline: C.ink });
    const handle = mask(['##', '##', '##', '##', '##', '##', '##', '##'],
      { fill: C.wood, light: C.woodLight, dark: C.woodDark, outline: C.ink });
    return compose(head.w, head.h + handle.h - 1, [[handle, 5, head.h - 1], [head, 0, 0]]);
  };

  S.book = () => mask([
    '############',
    '############',
    '############',
    '############',
    '############',
    '############',
    '############',
    '############',
    '############',
    '############',
  ], {
    fill: C.slimeDark, light: C.slime, dark: C.slimeDeep, outline: C.ink,
    paint: (x, y) => (x === 1 ? C.slimeDeep : (x >= 3 && x <= 9 && (y === 2 || y === 4) ? C.slimeGlow : y === 9 && x > 1 ? C.mist : null)),
  });

  // Swamp scenery.
  /** A lily pad seen from the side, floating on the water line. */
  S.lilyPad = (w = 9) => {
    const notch = Math.floor(w * 0.62);
    const data = [
      [...Array(w)].map((_, x) => (x === 0 || x === w - 1 || x === notch ? null : x < 3 ? C.lilyLight : C.lily)),
      [...Array(w)].map((_, x) => (x === notch ? C.lilyDark : x < 2 ? C.lily : C.lily)),
      [...Array(w)].map((_, x) => (x === 0 || x === w - 1 ? null : C.lilyDark)),
    ];
    return outlined({ w, h: 3, data }, C.ink);
  };

  S.cattail = (h = 9) => {
    const data = Array.from({ length: h }, () => Array(3).fill(null));
    data[0][1] = C.mudDark;
    for (let y = 1; y < 4; y++) { data[y][0] = C.woodDeep; data[y][1] = C.woodDark; data[y][2] = C.woodDeep; }
    for (let y = 4; y < h; y++) data[y][1] = y % 3 === 0 ? C.lilyDark : C.lily;
    return { w: 3, h, data };
  };

  S.mushroom = () => outlined(sprite([
    '.rrrr.',
    'rwrrwr',
    'rrrrrr',
    '..ss..',
    '..ss..',
  ], { r: C.red, w: '#ffe9e9', s: '#e8dcc2' }));

  /** Rising bubbles and fireflies scattered over a region, avoiding `avoid(x, y)`. */
  function fireflies(ctx, x0, y0, w, h, count, seed, avoid) {
    const rand = rng(seed);
    const colors = [C.n6, C.n7, C.haze, C.limeDark, C.lime];
    for (let i = 0; i < count; i++) {
      const x = x0 + Math.floor(rand() * w);
      const y = y0 + Math.floor(rand() * h);
      const k = rand();
      if (avoid && avoid(x, y)) continue;
      if (k > 0.95) draw(ctx, S.sparkle(k > 0.975 ? C.gold : C.lime), x - 2, y - 2);
      else if (k > 0.88) draw(ctx, S.bubble(1), x - 1, y - 1);
      else px(ctx, x, y, colors[Math.floor(k * k * colors.length)]);
    }
  }

  /** Rounded-rectangle frame: clears the corners and draws a 1px outline. */
  function frame(ctx, w, h, r, outline, inner) {
    const inside = (x, y) => {
      if (x < 0 || y < 0 || x >= w || y >= h) return false;
      const cx = x < r ? r : x >= w - r ? w - r : x + 0.5;
      const cy = y < r ? r : y >= h - r ? h - r : y + 0.5;
      return Math.hypot(x + 0.5 - cx, y + 0.5 - cy) <= r;
    };
    for (let y = 0; y < h; y++) {
      for (let x = 0; x < w; x++) {
        if (!inside(x, y)) ctx.clearRect(x, y, 1, 1);
        else if (!inside(x - 1, y) || !inside(x + 1, y) || !inside(x, y - 1) || !inside(x, y + 1)) px(ctx, x, y, outline);
        else if (inner && (!inside(x, y - 2) || !inside(x - 2, y) || !inside(x + 2, y))) px(ctx, x, y, inner);
      }
    }
    return inside;
  }

  /** A soft shadow under something standing on the ground. */
  function shadow(ctx, cx, y, w, color = C.n0) {
    for (let x = Math.round(cx - w / 2); x < Math.round(cx + w / 2); x++) {
      const t = Math.abs(x + 0.5 - cx) / (w / 2);
      if (t < 0.8 || (x + y) % 2 === 0) px(ctx, x, y, color);
    }
  }

  /** The icon moves in icon.gif: this many frames, then it starts over. The first frame is icon.png. */
  const ICON_FRAMES = 24;

  /** A sparkle that shrinks to its core and grows back. It is full on the first frame. */
  function twinkle(ctx, spr, x, y, f, times = 1) {
    const reach = Math.round(1 + 1.4 * Math.cos(2 * Math.PI * f * times / ICON_FRAMES));
    const m = (spr.w - 1) / 2;
    for (let j = 0; j < spr.h; j++) for (let i = 0; i < spr.w; i++) {
      if (Math.hypot(i - m, j - m) <= reach) px(ctx, x + i, y + j, spr.data[j][i]);
    }
  }

  /** Bob's hop in the icon: for each of his poses, the frame it starts at, his width and height, and how far he and his crown are up. */
  const HOP = [[0, 20, 17, 0, 0], [6, 22, 16, 0, 0], [8, 20, 18, 0, 0], [9, 20, 18, 1, 1], [10, 20, 17, 2, 2], [13, 20, 17, 1, 2], [14, 22, 16, 0, 1], [16, 20, 17, 0, 0]];

  /** The 32×32 mod icon: Bob, the rare slime, wearing his crown in the swamp. */
  function icon(f = 0) {
    const W = 32, H = 32;
    const sub = canvas(W, H);
    const c = sub.getContext('2d');

    vGradient(c, 0, 0, W, H, [C.n6, C.n5, C.n4, C.n3, C.n2]);
    const inside = frame(c, W, H, 3, C.ink, null);
    const inner = (x, y) => inside(x, y) && x > 0 && y > 0 && x < W - 1 && y < H - 1;
    glow(c, 16, 17, 15, [C.n5, C.n6, C.n7], inner);

    // Fireflies, wandering around where they started and going out now and then.
    [[4, 5, C.limeDark], [27, 4, C.lime], [3, 14, C.haze], [28, 13, C.limeDark], [25, 8, C.haze], [6, 9, C.n7]]
      .forEach(([x, y, col], i) => {
        const turn = 2 * Math.PI * f / ICON_FRAMES, way = i % 2 ? 1 : -1;
        if ((f + i * 4) % ICON_FRAMES > 20 && f) return;
        px(c, Math.max(1, Math.min(30, x + way * Math.round(1.6 * Math.sin(turn)))), y + Math.round(1.6 * (Math.cos(turn) - 1)), col);
      });
    twinkle(c, S.sparkle(C.gold), 24, 2, f);

    // Water and a lily pad at the bottom. The light runs over the water.
    const flow = Math.floor(f * 5 / ICON_FRAMES);
    for (let x = 1; x < W - 1; x++) {
      px(c, x, 27, C.lilyDark);
      px(c, x, 28, C.waterLight);
      for (let y = 29; y < H - 1; y++) px(c, x, y, (x + y + flow) % 5 === 0 ? C.waterLight : C.water);
    }

    // Bob.
    const [, w, h, up, crown] = HOP.filter(([from]) => from <= f).pop();
    shadow(c, 16, 27, 20 - up * 2, C.lilyDark);
    draw(c, S.slime(w, h, { mood: f > 18 && f < 22 ? 'sleepy' : 'happy' }), 16 - w / 2, 27 - h - up);
    draw(c, S.crown(true), 9, 20 - h - crown);

    frame(c, W, H, 3, C.ink, null);
    return sub;
  }

  /** Marks the page as finished once fonts are loaded (the renderer waits on this). */
  function ready() {
    document.fonts.ready.then(() => requestAnimationFrame(() => { document.body.dataset.ready = '1'; }));
  }

  function param(name, fallback) {
    const v = new URLSearchParams(location.search).get(name);
    return v === null ? fallback : v;
  }

  global.PX = {
    C, rng, canvas, px, rect, scaled, shade, dither, vGradient, glow, sprite, outlined, bevel, mask, draw, compose,
    spriteCanvas, S, fireflies, frame, shadow, icon, ready, param,
  };
})(window);
