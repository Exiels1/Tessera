---
name: Tessera
colors:
  surface: '#141315'
  surface-dim: '#141315'
  surface-bright: '#3a383b'
  surface-container-lowest: '#0f0e10'
  surface-container-low: '#1c1b1d'
  surface-container: '#201f21'
  surface-container-high: '#2b292c'
  surface-container-highest: '#363436'
  on-surface: '#e6e1e4'
  on-surface-variant: '#d3c2c7'
  inverse-surface: '#e6e1e4'
  inverse-on-surface: '#313032'
  outline: '#9c8d91'
  outline-variant: '#4f4448'
  surface-tint: '#edb8cc'
  primary: '#ffd2e2'
  on-primary: '#482535'
  primary-container: '#e8b4c8'
  on-primary-container: '#6b4455'
  inverse-primary: '#7c5264'
  secondary: '#41e5ab'
  on-secondary: '#003826'
  secondary-container: '#00c991'
  on-secondary-container: '#004e36'
  tertiary: '#cbe6bd'
  on-tertiary: '#203619'
  tertiary-container: '#afcaa2'
  on-tertiary-container: '#3e5636'
  error: '#ffb4ab'
  on-error: '#690005'
  error-container: '#93000a'
  on-error-container: '#ffdad6'
  primary-fixed: '#ffd8e6'
  primary-fixed-dim: '#edb8cc'
  on-primary-fixed: '#301120'
  on-primary-fixed-variant: '#623b4c'
  secondary-fixed: '#5ffdc1'
  secondary-fixed-dim: '#39e0a6'
  on-secondary-fixed: '#002115'
  on-secondary-fixed-variant: '#005139'
  tertiary-fixed: '#cfebc1'
  tertiary-fixed-dim: '#b3cea6'
  on-tertiary-fixed: '#0b2006'
  on-tertiary-fixed-variant: '#364d2e'
  background: '#141315'
  on-background: '#e6e1e4'
  surface-variant: '#363436'
  obsidian-rose-bg: '#0B0A0C'
  obsidian-rose-surface: '#17141A'
  obsidian-rose-surface-alt: '#1F1A21'
  obsidian-rose-accent-strong: '#D98FAA'
  emerald-eclipse-bg: '#060B08'
  emerald-eclipse-surface: '#101815'
  emerald-eclipse-surface-alt: '#16211C'
  emerald-eclipse-accent-strong: '#1FB582'
  text-primary: '#F5F0F0'
  text-secondary: '#B8AEB2'
  divider: rgba(255,255,255,0.08)
typography:
  display:
    fontFamily: Inter
    fontSize: 34px
    fontWeight: '600'
    lineHeight: 40px
  title:
    fontFamily: Inter
    fontSize: 22px
    fontWeight: '500'
    lineHeight: 28px
  body:
    fontFamily: Inter
    fontSize: 15px
    fontWeight: '400'
    lineHeight: 22px
  caption:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '500'
    lineHeight: 16px
  numeral:
    fontFamily: Inter
    fontSize: 28px
    fontWeight: '600'
    lineHeight: 32px
    letterSpacing: 0px
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  header-gap: 28px
  card-padding: 24px
  vibe-gap: 8px
  stack-overlap: -12px
---

## Brand & Style

The design system is engineered for a confident, fast, and empowering user experience. It moves away from the "inventory spreadsheet" approach of wardrobe apps, shifting toward a "daily fit engine" that provides immediate, high-fidelity answers.

The aesthetic is **Modern/Minimalist** with a focus on deep, immersive backgrounds and high-contrast accents. It prioritizes zero-click value, using spatial context and rapid motion to make the morning routine effortless. The tone is supportive rather than punitive, replacing aggressive gamification with organic "Ember" habit loops that feel warm and encouraging.

## Colors

The system utilizes two distinct color modes that users can transition between, both built on a "dark mode" foundation to reduce morning eye strain.

- **Obsidian Rose:** A bold, warm palette utilizing deep purples and soft pinks. Use `obsidian-rose-accent-strong` for high-intensity actions like the "Lock In" button.
- **Emerald Eclipse:** A sharp, grounded palette focused on deep greens and vibrant mint accents. 

**Application Rules:**
- **Backgrounds:** Use the `bg` tokens for the root canvas.
- **Surfaces:** Use `surface` for cards and `surface-alt` for secondary controls or inactive states.
- **Accents:** Use primary/secondary accents for active vibe chips and focus states. 
- **Typography:** Apply `text-primary` for high-priority information and `text-secondary` for metadata and subtext.

## Typography

The system relies on a strict sans-serif scale using **Inter** (or SF Pro on iOS) to maintain a technical yet approachable feel.

- **Display:** Reserved for the Hero Fit Title and outfit names.
- **Title:** Used for module sections like "Today's Hair."
- **Body:** The standard for garment descriptions and instructional microcopy.
- **Caption:** Used for tags, weather details, and metadata.
- **Numeral:** Specifically optimized with tabular figures for the Ember streak counter and temperature readings to prevent layout jitter during updates.
- **Wordmark:** The brand name should be set at 15px with +2px tracking for a refined, premium feel.

## Layout & Spacing

The layout follows a **Fixed Grid** model optimized for mobile viewport constraints, prioritizing a single-screen decision engine.

- **Header:** Maintains a 28px horizontal spacing between elements.
- **Hero Card:** The centerpiece of the UI. It uses generous 24px internal padding to frame the garment stack.
- **Layering:** Garment images should use a negative `stack-overlap` to create a natural, "tossed" look rather than a rigid list.
- **Vibe Selector:** A horizontal kinetic segment at the top of the screen allows for 1-tap switching between personas without a page reload.

## Elevation & Depth

Hierarchy is established through **Tonal Layers** and **Ambient Shadows** to create a sense of physical garments resting on a surface.

- **Level 1 (Outfit Cards):** Use a diffused shadow (`0 4px 16px rgba(0,0,0,0.24)`) to lift the main content from the canvas.
- **Level 2 (Lock Confirmation):** Use a more aggressive shadow (`0 8px 32px rgba(0,0,0,0.32)`) for active sheets and high-priority interactions.
- **Dynamic Overlap:** Individual garment items within the Hero Card should cast a `0 12px 24px rgba(0,0,0,0.5)` shadow onto the layer beneath them to provide depth and realism.
- **Borders:** Use a subtle 1px solid `divider` border on cards and chips to maintain definition on deep black backgrounds.

## Shapes

The shape language is sophisticated and varied, moving from soft rectangles to full pills to distinguish between different interaction types.

- **Small (12px):** Used for Vibe Selector chips and metadata tags.
- **Medium (20px):** Used for sub-modules like the Hair Pairing card.
- **Large (28px):** Reserved for the Main Hero Outfit container, giving the app its signature soft-yet-structured look.
- **Pill (999px):** Used exclusively for the "LOCK IT IN" primary CTA and the Ember Streak badge to denote high-interactivity or status.

## Components

### Buttons
The **Primary CTA (LOCK IT IN)** is the most prominent element. It must be pill-shaped and utilize a linear gradient from `accent` to `accent-strong`. Upon interaction, it should scale `0.98x` and trigger a haptic pulse.

### Vibe Selector Chips
Horizontal chips with `sm` roundedness. Active states use the `accent` background with dark text, while inactive states use `surface-alt` with a subtle 1px border.

### Hero Outfit Card
A flagship container with `lg` roundedness and `level-1` elevation. It hosts the garment image stack and the integrated Hair Match slot.

### Ember Streak Badge
A pill-shaped badge in the header. If a streak is active, it glows with the current theme's accent color. If "dimmed" (missed 24hrs), reduce opacity to 50% rather than using error colors.

### Input Fields & Controls
Secondary controls like "Swap Piece" or "Wildcard" should use `surface-alt` backgrounds to remain secondary to the main "Lock In" action.