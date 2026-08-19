# TESSERA — Design Specification: Home Screen & Core Architecture
**Target Application:** Native Mobile (iOS / Android)  
**System Role:** Tessera Chief Product Designer & UX Architect  
**Output Context:** Production-grade `design.md` spec optimized for Stitch generation & developer implementation.

---

## 1. STRATEGIC ANALYSIS & INTENT

### The Problem
Teenagers face high friction and cognitive fatigue every morning answering: *"What am I wearing today?"* Existing apps fail because they treat wardrobes as static inventory databases (spreadsheets) or social showcases (comparison feeds). This causes decision paralysis, friction, and eventual abandon.

### The Questioned Assumption
* **Traditional Assumption:** A home screen should be a dashboard summarizing metrics, wardrobe stats, and menu shortcuts.
* **Tessera Paradigm Shift:** The home screen **is** today’s fit. When a teenager opens Tessera at 7:15 AM, they should not be forced to navigate, filter, or assemble. The answer must already be assembled, high-fidelity, and ready to lock in.

### The Friction Reduction (Streamlined Architecture)
1. **Zero-Click Immediate Value:** Opening the app instantly renders the assembled hero outfit with matching hair.
2. **Context-Aware Vibe Switching:** A single 1-tap horizontal selector switches the daily persona (`Drippy`, `Attractive`, `Serious`, `Normal`) without reloading or breaking spatial context.
3. **Ember Habit Loop:** The streak is built into the header—visualized as an organic warm ember, not a punitive gamified chain.

---

## 2. SYSTEM ARCHITECTURE & STATE MATRIX

### Screen Purpose
Provide an effortless, single-screen decision engine for the user’s daily outfit and hairstyle, calibrated against real inventory, current local weather, and user-selected energy.

### Core User Goal
Walk out the door in under 15 seconds feeling 100% confident, drippy, and locked in.

### Comprehensive State Matrix

| State | Visual Manifestation & UI Behavior | Microcopy / Trigger |
| :--- | :--- | :--- |
| **Loading** | Skeleton cards with subtle pulse in `#17141A` / `#101815`. Header loaded immediately. | *"Assembling today's fit..."* |
| **Success (Primary)** | Full Hero Outfit assembly card, Hairstyle pairing pill, Vibe selector active, Ember streak warm. | *"Locked in."* / *"Solid fit."* |
| **Empty (New User)** | Hero card shows initial 3-item capsule baseline with upload prompt overlay. | *"Your closet's still filling in. Add 2 items to unlock."* |
| **Error (API/Sync)** | Soft fallback to last locally cached daily combination. Non-intrusive warning tag. | *"Offline mode. Today's fit drawn from cached closet."* |
| **Offline** | Local storage cache renders current day's generated fit seamlessly without network block. | *"Local Vault Active"* |

---

## 3. STRUCTURAL WIREFRAME (ASCII LAYOUT)

```
+-------------------------------------------------------+
| [Ember 🔥 12]       TESSERA         [Weather 72° ☀️] | <- Header (28px spacing)
+-------------------------------------------------------+
|  [ Drippy ]   [ Attractive ]   [ Serious ]  [ Normal ] | <- Vibe Selector Chips
+-------------------------------------------------------+
|                                                       |
| +---------------------------------------------------+ |
| | [HERO OUTFIT CARD]                                | |
| | Layer 1: Oversized Black Graphic Hoodie           | |
| | Layer 2: Raw Denim Cargo Pants                    | |
| | Layer 3: Vintage Dunks (Parchment/Black)          | |
| |                                                   | |
| | [ ⚡ Today's Hair: Textured Taper Crop ]          | |
| |                                                   | |
| |  [ Primary Action Button: LOCK IT IN ⚡ ]          | |
| +---------------------------------------------------+ |
|                                                       |
+-------------------------------------------------------+
|  [ 🔄 Swap Piece ]                   [ 🎲 Wildcard ] | <- Fast Override Controls
+-------------------------------------------------------+
```

---

## 4. DESIGN TOKENS MATRIX

### Color Palette Enforcement

| Token | Obsidian Rose (Bold, Warm) | Emerald Eclipse (Sharp, Grounded) | Application |
| :--- | :--- | :--- | :--- |
| **`bg`** | `#0B0A0C` | `#060B08` | Canvas Root Background |
| **`surface`** | `#17141A` | `#101815` | Hero Fit Card, Vibe Chip Base |
| **`surface-alt`** | `#1F1A21` | `#16211C` | Secondary Controls, Inactive Chips |
| **`accent`** | `#E8B4C8` | `#2ED9A0` | Focus States, Active Vibe Accent |
| **`accent-strong`** | `#D98FAA` | `#1FB582` | Lock-In Button Gradient / Glow |
| **`text-primary`** | `#F5F0F0` | `#EFF7F1` | Titles, Primary Callouts |
| **`text-secondary`**| `#B8AEB2` | `#A9BDB2` | Weather metadata, Hair subtext |
| **`divider`** | `rgba(255,255,255,0.08)` | `rgba(255,255,255,0.08)` | Card Borders, Separators |

### Typography Scale (Strict Sans-Serif / Inter / SF Pro System)
* **Display (`34/40, Semibold`):** Hero Fit Title / Outfit Name (`"Dark Linen Minimal"`)
* **Title (`22/28, Medium`):** Module Section Titles (`"Today's Hair"`, `"Closet Archive"`)
* **Body (`15/22, Regular`):** Garment Descriptions, Microcopy Notes
* **Caption (`12/16, Medium`):** Tags, Formality Index, Weather Details
* **Numeral (`28/32, Semibold, Tabular`):** Ember Streak Counter (`14`), Temp (`74°`)

### Radius & Elevation
* **Radius `sm` (12px):** Tags, Vibe Selector Chips
* **Radius `md` (20px):** Hair Pairing Module, Sub-cards
* **Radius `lg` (28px):** Main Hero Outfit Container Sheet
* **Radius `pill` (999px):** `"LOCK IT IN"` Primary CTA, Streak Badge
* **Elevation `level-1`:** `0 4px 16px rgba(0,0,0,0.24)` (Outfit Cards)
* **Elevation `level-2`:** `0 8px 32px rgba(0,0,0,0.32)` (Active Lock Confirmation Sheet)

---

## 5. HIGH-FIDELITY COMPONENT SPECIFICATIONS

### A. Top Header Engine
* **Left:** Ember Streak Badge (`radius: pill`, `bg: surface-alt`).
  * Icon: Ember Warm Flame SVG.
  * Numeral: `14` (`28/32 Semibold Tabular`). Color: `#E8B4C8` / `#2ED9A0`.
* **Center:** Wordmark **TESSERA** (`15/22 Medium`, Tracking: +2px, `#F5F0F0`).
* **Right:** Weather Widget (`12/16 Medium`, `#B8AEB2`).
  * Text: `72° Sunny • Lagos`.

### B. Vibe Selector (Horizontal Kinetic Segment)
* **Options:** `[ Drippy ⚡ ]` `[ Attractive 🔥 ]` `[ Serious 🎯 ]` `[ Normal ☁️ ]`
* **Default Active:** `Drippy ⚡` (`bg: accent`, Text: `#0B0A0C`, `font-weight: Semibold`).
* **Inactive:** (`bg: surface-alt`, Text: `#B8AEB2`, `border: 1px solid divider`).
* **Interaction:** Tapping any vibe immediately re-assembles the Hero Card using the `assemble` motion token without reloading the page.

### C. Hero Outfit Module (The Flagship Card)
* **Container:** Background `#17141A`, Radius `28px`, Padding `24px`, Border `1px solid rgba(255,255,255,0.08)`.
* **Visual Layer Stack:** Real high-res cropped images of user’s uploaded items layered with dynamic overlap shadow (`0 12px 24px rgba(0,0,0,0.5)`).
* **Garment Breakdown List:**
  * Top: *Vintage Washed Heavyweight Tee (Black)*
  * Layer: *Utility Overshirt (Sage)*
  * Bottom: *Relaxed Wide Fit Trousers (Charcoal)*
  * Footwear: *Salomon XT-6 (White/Silver)*
* **Hairstyle Integration Slot:**
  * Background: `#1F1A21`, Radius `12px`, Padding `12px`.
  * Title: `⚡ Hair Match: Textured Taper Crop`
  * Action: `1-Tap Simulation Preview`.

### D. Primary CTA — "LOCK IT IN"
* **Placement:** Bottom of Hero Card / Sticky Base.
* **Style:** Radius `pill`, Background: Linear Gradient (`#E8B4C8` -> `#D98FAA`) / (`#2ED9A0` -> `#1FB582`).
* **Text:** `"LOCK IT IN ⚡"` (`15/22 Semibold`, Text: `#0B0A0C`).

---

## 6. MOTION & INTERACTION SPECIFICATION

```css
/* Tessera Fixed Motion Tokens Engine */

/* Snap: Rapid tactile responses */
.token-motion-snap {
  transition: transform 120ms cubic-bezier(0.0, 0.0, 0.2, 1),
              background-color 120ms ease-out;
}

/* Assemble: Dynamic spring for card layout transitions */
.token-motion-assemble {
  transition: transform 240ms cubic-bezier(0.175, 0.885, 0.32, 1.275),
              opacity 240ms ease-out;
}

/* Reveal: Key emotional moments (Today's Fit Hero Reveal) */
.token-motion-reveal {
  transition: all 400ms cubic-bezier(0.4, 0.0, 0.2, 1);
}
```

### Micro-Interactions
1. **Vibe Switching:** Tapping a vibe chip executes `token-motion-snap` on the chip, triggering an immediate `token-motion-assemble` stack shift on the outfit layers.
2. **Lock-In Action:** On tap, the main card scales down `0.98x`, triggers an haptic pulse, glows with `accent-strong`, and transitions to `"Locked in. Walk out confident."`

---

## 7. HABIT MECHANICS & MICROCOPY ENFORCEMENT

* **Ember Streak Logic:** If a user misses 24 hours, the ember badge does NOT break or display a red alert. It drops opacity to `50%` with the subtext: *"Ember's a little dim — light it back up today."*
* **Zero Scored Language:** No "8/10 Fit", no "Style Score", no "Match 92%".
* **Tone Rule:** Confident, fast, empowering. 

---

## 8. DEVELOPER & STITCH IMPLEMENTATION NOTES

* **State Persistence:** Local storage caches current daily assemble payload keyed by `YYYY-MM-DD`.
* **Accessibility:** All garment visuals carry dynamic `aria-label` tags (e.g., `aria-label="Today's top: Vintage Washed Heavyweight Tee"`).
* **Theme Switching:** Managed via standard CSS custom properties at root level. Dynamic theme morph strictly limited to `500ms ease-in-out`.
