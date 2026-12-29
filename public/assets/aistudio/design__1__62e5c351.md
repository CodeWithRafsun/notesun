# design.md: Black + Orange Mascot Notes UI

Visual spec measured from a 20 s reference video (720×1280). Build the UI to match this file exactly.

**Scope:** design and motion only. No sign up, login, accounts or "I already have an account" link. Do not add features because a control appears here; use a control only if the app needs it.

**Frame:** 393 × 852 dp. All units are dp (sp for text). Coordinates are from the screen's top-left, status bar included. On other widths keep the 24 dp margins and stretch the content.

**Reading this file:** everything is taken from the video unless marked **(derived)**, which means the video does not show it and it follows the same style.

**Accuracy:** colors were sampled from the video; sizes are measured (expect about ±2 dp); fonts are closest matches; timings are read from frames.

## 1. Style in one line
Pure black canvas, one loud orange, flat dark-grey cards, white text, handwritten accents, paper-sticker headlines and a living scalloped mascot. No gradients on surfaces, no drop shadows, no Material elevation.

## 2. Color tokens

| Token | Hex | Use |
|---|---|---|
| `bg` | `#000000` | every screen |
| `primary` | `#FF6B00` | mascot, FAB, sparkle, check, focus border |
| `yellow` | `#FFAC00` | first headline sticker |
| `surface` | `#191919` | search, pinned card, grid card footer |
| `surface-header` | `#242424` | grid card header |
| `surface-chip` | `#222222` | inactive chip |
| `surface-icon` | `#0A0A0A` | header icon buttons |
| `white` | `#FFFFFF` | titles, body, active chip, CTA |
| `ink` | `#000000` | text on white, pupils, smile |
| `text-muted` | `#808080` | placeholder, meta, inactive chip text |
| `text-dim` | `#666666` | section label, card time, struck text |
| `text-faint` | `#4A4A4A` | onboarding subtitle, pen doodle |
| `border` | `#262626` | resting search border |
| `border-press` | `#606060` | pressed grid card |

The app is dark only. The video shows no light theme.

## 3. Typography

| Role | Font (closest match) | Size / weight |
|---|---|---|
| Onboarding headline | Poppins | 48 sp / 600, line box 68 |
| Onboarding subtitle | Kalam | 18 sp / 300, `text-faint` |
| Screen title "Your notes" | Google Sans (original looks slightly squarer) | 24 sp / 700 |
| Pinned card title | Google Sans | 18 sp / 500 |
| Checklist item | Google Sans | 15 sp / 500 |
| Search, chips, CTA | Google Sans | 14–15 sp / 500 |
| Section label | Google Sans | 16 sp / 400, `text-dim` |
| Grid card title | Google Sans | 13 sp / 500 |
| Meta and timestamps | Google Sans | 11–12 sp / 400 |
| Grid card body | Caveat | 15 sp / 400, line height 20, centered |
| Inline handwritten word | Caveat | 18 sp, `primary` |

## 4. Shape and spacing
- Screen margin: 24. Gaps: 12 (header buttons), 16 (chips, grid columns), 24 (grid rows).
- Radius: search 16, pinned card 16, header buttons 14, chips 10, grid cards 2 (almost square), CTA and FAB fully round.

## 5. Mascot

An orange creature with tall white oval eyes, black oval pupils, a one-sided smirk and a scalloped edge. It has no nose, arms or outline.

### 5a. Large (welcome screen)
Draw in a 393 × 852 viewBox.

```svg
<svg viewBox="0 0 393 852" xmlns="http://www.w3.org/2000/svg">
  <path fill="#FF6B00" d="M0 484 L2 484 L5 485 L8 486 L11 486 L14 485 L17 484 L20 482 L23 479 L26 456 L29 452 L32 449 L35 448 L38 447 L41 447 L44 447 L47 448 L50 450 L53 452 L56 452 L59 452 L62 451 L65 450 L68 448 L71 444 L74 429 L77 424 L80 422 L83 421 L86 420 L89 420 L92 420 L95 421 L98 423 L101 426 L104 428 L107 429 L110 429 L113 429 L116 428 L119 426 L122 424 L125 420 L128 411 L131 406 L134 405 L137 404 L140 403 L143 404 L146 404 L149 405 L152 406 L155 411 L158 414 L161 416 L164 416 L167 417 L170 417 L173 416 L176 414 L179 412 L182 408 L185 402 L188 400 L191 398 L194 398 L197 398 L200 398 L203 398 L206 400 L209 403 L212 408 L215 412 L218 414 L221 416 L224 417 L227 417 L230 416 L233 415 L236 413 L239 410 L242 406 L245 405 L248 403 L251 403 L254 403 L257 404 L260 405 L263 407 L266 411 L269 420 L272 424 L275 426 L278 428 L281 429 L284 429 L287 428 L290 427 L293 425 L296 423 L299 421 L302 420 L305 420 L308 420 L311 421 L314 422 L317 425 L320 430 L323 444 L326 448 L329 450 L332 452 L335 452 L338 452 L341 452 L344 450 L347 448 L350 447 L353 447 L356 447 L359 448 L362 450 L365 452 L368 457 L371 480 L374 483 L377 484 L380 485 L383 486 L386 486 L389 484 L391 484 L393 484 V852 H0 Z"/>
  <g fill="#FFF">
    <ellipse cx="135" cy="554" rx="46.5" ry="77"/>
    <ellipse cx="258" cy="554" rx="46.5" ry="77"/>
  </g>
  <g fill="#000">
    <ellipse cx="133" cy="563" rx="24.5" ry="39"/>
    <ellipse cx="255" cy="563" rx="24.5" ry="39"/>
  </g>
  <path d="M221 678 C250 692 292 685 313 642" fill="none" stroke="#000" stroke-width="12" stroke-linecap="round"/>
</svg>
```

### 5b. Small (home header, peeking from behind search)
Center (196.5, 140). The search bar is drawn above it and hides everything below y = 153.

```svg
<svg viewBox="147 90 99 63" width="99" height="63" xmlns="http://www.w3.org/2000/svg">
  <path fill="#FF6B00" d="M150.0 140.0 C148.8 137.7 147 137.4 147.3 134.8 C147.5 132.2 150.5 132.9 151 130.3 C151.6 127.8 148.6 127.2 149.4 124.7 C150.2 122.2 152.9 123.5 154 121.1 C155.1 118.7 152.3 117.5 153.6 115.2 C154.9 113 157.3 114.8 158.9 112.7 C160.4 110.5 158 108.8 159.7 106.9 C161.5 104.9 163.4 107.2 165.4 105.4 C167.3 103.7 165.3 101.5 167.4 100 C169.5 98.4 171 101 173.2 99.7 C175.5 98.4 174 95.9 176.4 94.8 C178.8 93.7 179.6 96.6 182.1 95.8 C184.6 95 183.6 92.1 186.2 91.6 C188.8 91 189 94 191.6 93.8 C194.3 93.5 193.9 90.5 196.5 90.5 C199.1 90.5 198.7 93.5 201.4 93.8 C204 94 204.2 91 206.8 91.6 C209.4 92.1 208.4 95 210.9 95.8 C213.4 96.6 214.2 93.7 216.6 94.8 C219 95.9 217.5 98.4 219.8 99.7 C222 101 223.5 98.4 225.6 100 C227.7 101.5 225.7 103.7 227.6 105.4 C229.6 107.2 231.5 104.9 233.3 106.9 C235 108.8 232.6 110.5 234.1 112.7 C235.7 114.8 238.1 113 239.4 115.2 C240.7 117.5 237.9 118.7 239 121.1 C240.1 123.5 242.8 122.2 243.6 124.7 C244.4 127.2 241.4 127.8 242 130.3 C242.5 132.9 245.5 132.2 245.7 134.8 C246 137.4 243 137.4 243 140 C243 142.6 246 142.6 245.7 145.2 C245.5 147.8 242.5 147.1 242 149.7 C241.4 152.2 244.4 152.8 243.6 155.3 C242.8 157.8 240.1 156.5 239 158.9 C237.9 161.3 240.7 162.5 239.4 164.8 C238.1 167 235.7 165.2 234.1 167.3 C232.6 169.5 235 171.2 233.3 173.1 C231.5 175.1 229.6 172.8 227.6 174.6 C225.7 176.3 227.7 178.5 225.6 180 C223.5 181.6 222 179 219.8 180.3 C217.5 181.6 219 184.1 216.6 185.2 C214.2 186.3 213.4 183.4 210.9 184.2 C208.4 185 209.4 187.9 206.8 188.4 C204.2 189 204 186 201.4 186.2 C198.7 186.5 199.1 189.5 196.5 189.5 C193.9 189.5 194.3 186.5 191.6 186.2 C189 186 188.8 189 186.2 188.4 C183.6 187.9 184.6 185 182.1 184.2 C179.6 183.4 178.8 186.3 176.4 185.2 C174 184.1 175.5 181.6 173.3 180.3 C171 179 169.5 181.6 167.4 180 C165.3 178.5 167.3 176.3 165.4 174.6 C163.4 172.8 161.5 175.1 159.7 173.1 C158 171.2 160.4 169.5 158.9 167.3 C157.3 165.2 154.9 167 153.6 164.8 C152.3 162.5 155.1 161.3 154 158.9 C152.9 156.5 150.2 157.8 149.4 155.3 C148.6 152.8 151.6 152.2 151 149.7 C150.5 147.1 147.5 147.8 147.3 145.2 C147 142.6 148.8 142.3 150 140 L243 160 L150 160 Z"/>
  <g fill="#FFF">
    <ellipse cx="185.5" cy="119" rx="8" ry="13.6"/><ellipse cx="207.3" cy="119" rx="8" ry="13.6"/>
  </g>
  <g fill="#000">
    <ellipse cx="186" cy="122.5" rx="4.3" ry="6.4"/><ellipse cx="207.8" cy="123.5" rx="4.3" ry="6.4"/>
  </g>
  <path d="M201 141.5 Q208 145 217 136" fill="none" stroke="#000" stroke-width="2" stroke-linecap="round"/>
</svg>
```

### 5c. Behavior
- **Look around:** both pupils move together inside the whites. Move 350 ms ease-in-out, hold 0.8–1.5 s. Poses, as offsets from each eye center:

| Pose | Large (dx, dy) | Small (dx, dy) |
|---|---|---|
| up-left | -15, -27 | none seen |
| straight (slightly right) | +10, 0 | none seen |
| down-left | -19, +23 | -2, +7 |
| down | -11, +25 | +0.5, +5 |
| right | none seen | +3, -0.5 |

- **Welcome order:** up-left until 2.8 s, straight 3.0–4.0 s, down-left from about 4.2 s. The small mascot looks right while the user types a search.
- **Blink:** a straight-edged orange lid wipes down over both eyes, then lifts. 200 ms total, every 3–5 s. The mouth stays.
- **Breathe:** the large body edge bobs about 11 dp (±5.5), 1.7 s loop, ease-in-out.
- **Small smirk detail:** the right tip of the smile has a short white highlight (in the SVG above, add `<path d="M215 138.5 L217.3 136" stroke="#FFF" stroke-width="1.8" stroke-linecap="round"/>` after the smile).

## 6. Welcome screen (no auth)

Layer order: background, headline, mascot, button.

- **Yellow sticker:** sharp-cornered rectangle 273 × 68, `yellow`, center about (165, 205), rotated −4.5°. Text "Your notes", white.
- **Orange sticker:** 251 × 68, `primary`, center about (240, 277), rotated +4°. Text "right here". Overlaps under the first one.
- **Paperclips:** thin 1.5 dp outline, about 8 × 30, at the top-left of the yellow and top-right of the orange sticker.
- **Dashed brackets:** 1 dp white dashed rounded outline, about 54 × 13, under the yellow's lower-left and the orange's lower-right.
- **Pen doodle:** grey line drawing of a pen writing a squiggle, about 62 × 56, top-right near (303, 134).
- **Sticker depth (only exception to "no shadows"):** the yellow sticker darkens softly where the orange one overlaps its lower edge, like lifted paper. Its white text also fades very slightly to light grey toward the bottom.
- **"En" label:** the video shows a small grey "En" at x 26, y 83. Show it only if the app really has more than one language.
- **Subtitle:** two staggered lines: "Jot things down" at x 32, y 324; "without switching apps." at x 120, y 344.
- **CTA "Get Started":** white pill at x 23, y 727, size 347 × 60. Black 15 sp text, centered.

Replace the sample copy with the app's own words; keep two short lines of similar length. The video has an account/login line under the button: leave that space empty.

## 7. Home screen

| Element | Position and size | Spec |
|---|---|---|
| Title | x 24, center y 87 | white, left aligned |
| Icon buttons (2) | 46 × 46, top 64, right edge 369 | `surface-icon`; white gear, orange four-point sparkle with a tiny second star |
| Mascot (small) | centered, y 91–153 | section 5b |
| Search | x 24, y 153, 345 × 57 | `surface`, 1 dp `#262626` border, 22 dp magnifier 18 from left, "Search your notes..." |
| Chips | y 230, height 38 | "Notes" active: white, black text, 65 wide. "Archived" inactive: `surface-chip`, muted text, 85 wide. 16 gap |
| Pinned card | x 24, y 288, 345 × 170 | see below |
| Section label + filter icon | center y 493 | "Recent note" left, outline funnel right |
| Note grid | from y 525 | 2 columns, each 165 wide |
| FAB | centered, 160 × 59, bottom 40 from edge | orange pill, white plus 22 dp, floats over the grid |

### 7a. Pinned card (signature shape)
A `surface` rounded rectangle with a black "pocket" cut into the top center, so it reads as two raised corner tabs.

- Pocket: x 59–287 inside the card (228 wide), 49 deep, bottom corners 14, with a 10 dp outward curve where it meets the top edge.
- Left tab: orange sparkle. Right tab: grey outline pencil.
- Inside pocket, centered: title, then "Today • 08:45 PM" in muted 11 sp.
- Three rows, 32 apart, first centered 77 below the card top. White 8 dp bullet centered at card x 24; text at x 41.
- A row may end with a small 16 dp emoji or app icon. A replaced word is struck in grey, followed by the new word in orange Caveat.

```
M16 0 H49 Q59 0 59 10 V35 Q59 49 73 49 H273 Q287 49 287 35 V10 Q287 0 297 0
H329 Q345 0 345 16 V154 Q345 170 329 170 H16 Q0 170 0 154 V16 Q0 0 16 0 Z
```

### 7b. Grid card (paper note)
Three stacked blocks, total 165 × 156:
1. Header, 36 high, `surface-header`: title 12 from left. A thin grey paperclip (7 × 30) sits at the top-right and sticks 4 dp above the card.
2. Body, 84 high, black: handwritten Caveat, white, centered, 3 lines.
3. Footer, 36 high, `surface`: time on the left, small pencil on the right, both `text-dim`.

The grid fades to black behind the FAB and bottom edge. **(derived)** The video never scrolls: let the whole screen below the status bar scroll, keep the FAB fixed, and give the list 120 dp of bottom padding.

### 7c. Sample content (for previews and screenshots)

| Where | Title | Body | Footer |
|---|---|---|---|
| Pinned | Things to remember, "Today • 08:45 PM" | "Buy groceries" + grocery-bag emoji; "Reply to the ~~email~~ *gmail*" + mail icon; "Finish the project proposal" + red document icon | |
| Grid 1 | Ideas for the weekend | Try that new recipe, / finish the book, and / plan a movie night. | 10:42 AM |
| Grid 2 | Things to remember | Reply to Alex, buy / groceries, and send the / project files. | Yesterday |
| Grid 3 | Project idea | partly hidden behind the FAB; write your own | not visible |
| Grid 4 | Meeting notes | partly hidden behind the FAB; write your own | not visible |

## 8. States
- **Checklist done:** the bullet becomes a 17 dp orange circle with a white check; a 1.5 dp white strike line draws left to right across the text and emoji (250 ms); text turns `text-dim`; its emoji dims. A soft grey tap ring shows around the bullet for about 300 ms. Rows can be done in any order and stay in place.
- **Search focused:** 1.5 dp `primary` border fades in (200 ms), white text, caret, white magnifier.
- **Search results:** matching card gets a 1.5 dp `primary` border; all other grid cards fade to 25 % opacity (250 ms). The pinned card, chips and title do not dim. Filtering starts about 200 ms after typing pauses.
- **Search cleared:** border and dimming fade out together (250 ms), placeholder returns.
- **Card pressed:** card scales to 0.96, 1 dp `border-press` border, soft dark ripple at the touch point. Returns after release (150 ms).
- **Archived chip selected (derived):** swap the two chip styles; cross-fade the list (200 ms).
- **Empty list / no search result (derived):** small mascot plus one line of Caveat 18 sp in `text-muted`, centered in the grid area.

The round white dots that move around the video are the screen recorder's touch pointer. Do not build them.

## 9. Motion

Default easing: `cubic-bezier(0.4, 0, 0.2, 1)`. Overshoot: `cubic-bezier(0.34, 1.56, 0.64, 1)`. Respect the system "remove animations" setting: show final states with simple fades, and stop looking around and breathing.

### 9a. Welcome entrance (from app start)

| Element | Animation | Time (ms) |
|---|---|---|
| Status bar | fades in | 0–300 |
| Mascot | rises from below, overshoots about 20 dp, settles | 270–750 |
| Yellow sticker | slides in from left with fade, rotation settling | 1030–1270 |
| Orange sticker | slides in from right with fade | 1330–1500 |
| CTA | slides up with fade | 1900–2150 |
| Pen doodle | draws in | 2150–2550 |
| Subtitle | writes on left to right, line 1 then line 2 | 2350–3350 |

### 9b. Welcome to Home (hero transition, about 2.6 s end to end)
Times start at the "Get Started" tap.

| Element | Animation | Time (ms) |
|---|---|---|
| CTA, subtitle, doodle | fade out | 100–350 |
| Stickers | fly off sideways with fade (yellow left, orange right) | 200–550 |
| Mascot | full-width block → rounded square → scalloped circle, shrinking and moving up; face scales with it; bottom corners round first | 350–800 |
| Search | fades in over the mascot | 800–950 |
| Title | slides in from left with fade | 850–1050 |
| Mascot | drops behind the search bar and settles | 900–1200 |
| Gear, then sparkle | fade and scale in | 1050, 1180 |
| "Notes", then "Archived" | fade in, rise 8 dp | 1280, 1380 |
| Pinned card shape and corner icons | fade in | 1380–1600 |
| Pinned title and time | fade in | 1550–1750 |
| Checklist rows | fade in, slide from left, one by one | 1750, 1850, 1950 |
| Section label and funnel | fade in | 2080 |
| Grid cards | fade in, rise 8 dp, one by one | 2180 onward, 100 apart |
| FAB | scales up from small with fade | 2350–2550 |

Each fade takes about 200 ms.

### 9c. Taps
- **Sparkle:** dim orange round halo (about 56 dp) grows behind the button and fades; the star spins about 180° (400 ms). The pinned card's sparkle spins at the same time. The mascot blinks about 450 ms after the tap.
- **FAB:** pill scales to 0.9 (width and height), held about 150 ms, then springs back. A 12 dp orange ring ripples out from the center to about 195 dp diameter and fades (600 ms). The plus rotates 90° and settles.

## 10. Screens not in the reference
The video shows only the welcome and home screens. It ends on the FAB ripple, so nothing below is from the video. Everything here is **(derived)**; build a part only if the app needs it.

Shared: black background, 24 margins, 24 sp bold title, `surface` blocks with radius 16, one orange primary action, muted grey secondary text. Back button: 46 × 46 `surface-icon`, radius 14, top 64, left 24.

- **Editor:** back button left, one icon button right. Title field 24 sp / 700 with no box. Body 15 sp white, line height 22. Checklist rows look exactly like the pinned card rows. "Save" is a 60 dp orange pill at the bottom, or autosave with no button.
- **Settings:** list rows 56 high in one `surface` block, 1 dp `#262626` dividers, white label, muted value on the right. Switch on = `primary`.
- **Menus, sheets, dialogs:** `surface`, radius 16 (top corners only for sheets), no shadow, 60 % black scrim.
- **Transitions:** new screen fades in and rises 8 dp (250 ms).

## 11. Do not
- Add login, sign up or account UI.
- Use a second accent color (yellow is for the headline sticker only).
- Use navy or charcoal backgrounds, shadows, gradients (except the sticker depth in section 6) or a bottom navigation bar.
- Redraw the mascot with outlines, shading or extra features.

## 12. Icons
24 × 24 viewBox unless noted. Traced by eye from the video; a close icon-library match is fine.

```svg
<!-- gear: white, draw at 22 dp (visible shape 18 dp) -->
<svg viewBox="0 0 24 24"><path fill="#FFF" fill-rule="evenodd" d="M10 3 L12 4.5 L14 3 L18 5.3 L17.7 7.8 L20 9 V15 L17.7 16.2 L18 18.7 L14 21 L12 19.5 L10 21 L6 18.7 L6.3 16.2 L4 15 V9 L6.3 7.8 L6 5.3 Z M12 8.3 a3.7 3.7 0 1 0 0.01 0 Z"/></svg>

<!-- sparkle: draw at 24 dp -->
<svg viewBox="0 0 24 24"><path fill="#FF6B00" d="M11 3 C12 9 14 11 21 13 C14 14.5 12.5 17 11 23 C9.5 17 8 14.5 1 13 C8 11 10 9 11 3 Z M19 3 C19.4 5 20 5.6 22 6 C20 6.4 19.4 7 19 9 C18.6 7 18 6.4 16 6 C18 5.6 18.6 5 19 3 Z"/></svg>

<!-- magnifier: 22 dp, white -->
<svg viewBox="0 0 24 24" fill="none" stroke="#FFF" stroke-width="2" stroke-linecap="round"><circle cx="10.5" cy="10" r="8"/><path d="M16.5 16 L21.5 21.5"/></svg>

<!-- funnel: 22 dp, text-muted -->
<svg viewBox="0 0 24 24" fill="none" stroke="#808080" stroke-width="1.7" stroke-linejoin="round"><path d="M3 3 H21 V7 L14.5 14 V20 L9.5 22 V14 L3 7 Z"/></svg>

<!-- pencil: 20 dp on pinned card, 14 dp in grid footer; text-dim -->
<svg viewBox="0 0 24 24" fill="none" stroke="#666" stroke-width="1.7" stroke-linejoin="round"><path d="M4 16 L16 4 L21 9 L9 21 H4 Z M4 21 H21"/></svg>

<!-- paperclip: 7 x 30 on grid cards (#808080), 8 x 30 on stickers (white) -->
<svg viewBox="0 0 8 30" fill="none" stroke="#808080" stroke-width="1.2" stroke-linecap="round"><path d="M2.5 8 V25 A1.75 1.75 0 0 0 6 25 V4 A2.75 2.75 0 0 0 0.8 4 V22"/></svg>

<!-- check: inside the 17 dp orange circle -->
<svg viewBox="0 0 17 17"><circle cx="8.5" cy="8.5" r="8.5" fill="#FF6B00"/><path d="M5 9 L7.5 11.2 L12 6" fill="none" stroke="#FFF" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>

<!-- FAB plus: 22 dp -->
<svg viewBox="0 0 22 22" stroke="#FFF" stroke-width="2.5" stroke-linecap="round"><path d="M11 3 V19 M3 11 H19"/></svg>

<!-- pen doodle: 62 x 56, text-faint, animate with stroke-dashoffset -->
<svg viewBox="0 0 62 56" fill="none" stroke="#4A4A4A" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round">
  <path d="M9 34 C11 29 14 27 18 24 L50 3 L57 10 L24 32 C19 35 14 37 9 34 Z"/>
  <path d="M29 17 L35 26 M55 9 L59 13 L55 17 L52 26 L39 33"/>
  <path d="M7 37 C0 40 2 47 13 47 C22 47 24 37 36 39 C47 41 46 49 36 49 C31 49 27 48 27 46 C30 53 42 55 53 54"/>
</svg>
```

## 13. Done when
- Welcome and home match the video at 393 × 852 within about 2 dp.
- The mascot blinks, looks around, breathes, and makes the welcome-to-home morph as one continuous shape (no cross-fade between two images).
- Checklist, search, card press, sparkle and FAB behave as in sections 8 and 9.
- Turning on "remove animations" leaves every screen fully usable.
- No item from section 11 is present.
