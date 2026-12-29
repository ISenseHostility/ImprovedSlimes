<img src="logo.gif" alt="Improved Slimes" width="520">

# Branding

The logo, banner, section headers, badges and infographic for Improved Slimes.
They are all drawn in code, from the HTML pages in [`src/`](src), and rendered to
GIF and PNG with Chromium, so they stay crisp and can be re-rendered when
something changes (for example when the default config values change).

## Assets

| File | Size | Used for |
| --- | --- | --- |
| [`icon.gif`](icon.gif) | 512 × 512 | Project avatar on CurseForge |
| [`logo.gif`](logo.gif) | 1180 × 300 | Icon and wordmark, transparent background |
| [`banner.gif`](banner.gif) | 1600 × 512 | Hero banner at the top of the README and the CurseForge page |
| [`stats.gif`](stats.gif) | 1600 × 432 | "How it works" infographic with the default values |
| [`footer.gif`](footer.gif) | 1600 × 208 | Closing banner |
| [`headers/`](headers) | 1600 × 160 | Section headers |
| [`badges/`](badges) | 80 px high | Download, loader, version and dependency badges. Show them at `height="40"` |
| [`../common/src/main/resources/improved_slimes.png`](../common/src/main/resources/improved_slimes.png) | 256 × 256 | The in-game mod icon (mod list, Mod Menu) |

Every GIF has a PNG of the same name next to it: its first frame, for places that
don't show GIFs. Don't delete those, because older versions of the CurseForge
page load them.

The full-width images share the same width, so they line up when shown at 100%.
The badges are rendered at twice their display size so they stay sharp on
high-density screens.

## Where they're used

- [`README.md`](../README.md) uses relative paths.
- [`curseforge.html`](../curseforge.html) (pasted into CurseForge's description
  editor in source mode) loads the images from
  `https://raw.githubusercontent.com/ISenseHostility/ImprovedSlimes/master/branding/…`,
  so they only show up once this folder is on the `master` branch.

## Rendering

```bash
cd branding
npm install
npx playwright install chromium
npm run render              # everything
npm run render -- headers/  # only outputs whose path contains "headers/"
npm run render -- .gif      # only what moves
```

[`render.js`](render.js) lists every output: to add a section header or badge,
add a line to its `headers` or `badges` list and run the render again.

### Movement

A page that moves hands its drawing to `show` in [`pixel.js`](src/lib/pixel.js),
which draws one frame at a time. `clock` holds the current frame, and everything
that moves reads it, mostly through `sway`, `loop` and `hopper` (a hopping
slime). A frame takes 80 ms.

- The first frame has to be the picture without any movement, because it's also
  the PNG.
- Use a multiple of 24 frames, so that everything is back in its place at the end
  of the loop.
- To add movement to a page, list it with `moving` in [`render.js`](render.js).

### Sources

| Source | What it draws |
| --- | --- |
| [`src/lib/pixel.js`](src/lib/pixel.js) | Palette, sprites (slimes, crown, sword, flame, potion, swamp scenery, section icons) and helpers for dithered gradients, glows, frames and movement. The 32 × 32 mod icon is `PX.icon()` |
| [`src/lib/base.css`](src/lib/base.css) | Fonts, the wordmark style and chips |
| [`src/icon.html`](src/icon.html) | The mod icon, `?scale=` sets the size |
| [`src/logo.html`](src/logo.html) | Icon and wordmark |
| [`src/banner.html`](src/banner.html) | The hero banner (200 × 64 pixel scene at 8×) |
| [`src/stats.html`](src/stats.html) | The stat cards. Update the values here if the config defaults change |
| [`src/header.html`](src/header.html) | Section headers, `?title=…&icon=…` |
| [`src/badge.html`](src/badge.html) | Badges, `?kind=platform\|loader\|requires\|minecraft` |
| [`src/footer.html`](src/footer.html) | The footer |
| [`src/sheet.html`](src/sheet.html) | Every sprite on one sheet, for checking them while drawing (not rendered) |

## Palette

| Name | Hex | Use |
| --- | --- | --- |
| Ink | `#08130f` | Outlines, the deepest swamp night |
| Swamp | `#132a22` → `#3c7458` | Backgrounds, panels, chips |
| Slime | `#72c74d` | Slime bodies, the "Slimes" wordmark |
| Slime core | `#3f8c31` | The darker cube inside every slime |
| Glow | `#d4f9ab` | Slime shine, highlights |
| Mist | `#ebfbe2` | Text |
| Gold | `#ffcf3f` | Bob's crown, the "Improved" wordmark, rare things |
| Fire | `#ff8a3d` | Fire, the slimes' first weakness |
| Magic | `#b56cff` | Magic, their second weakness |
| Steel | `#b8c3cd` | Swords, shields, things that bounce off |

## Credits

- Fonts: [Jersey 10](https://fonts.google.com/specimen/Jersey+10),
  [Silkscreen](https://fonts.google.com/specimen/Silkscreen) and
  [Pixelify Sans](https://fonts.google.com/specimen/Pixelify+Sans), under the
  SIL Open Font License 1.1 (see [`src/fonts/OFL.txt`](src/fonts/OFL.txt)).
- CurseForge and GitHub glyphs: [Simple Icons](https://simpleicons.org/) (CC0).
  The names and logos belong to their owners.
- Everything else (pixel art, layouts) is part of Improved Slimes.
