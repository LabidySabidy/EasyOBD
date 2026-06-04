# Design Concept — Instrument Cluster Skin

## Goal
Rebuild every EasyOBD screen to match the 10-screen design spec directive — machined graphite surfaces, signal-amber accent, system sans-serif 700 display, JetBrains Mono data face, notched panels, telltale health dots.

## Decisions from Grill

### Font
**System sans-serif weight 700** for display headings (not Archivo). APK size + Compose R8 issues deferred. JetBrains Mono for data readouts (already bundled).

### Module structure
Three new feature modules: `:feature:recording`, `:feature:channels`, `:feature:dtc`. Follow existing module pattern.

### Build order
Screen-by-screen, no phased scrum. Build one, grill it, move to next. Start with design system foundation (tokens + reusable components), then Garage, then Sessions → Recording → Channel Set, then Session Detail → Charts, then DTC → Trends → Rules → Settings.

### Existing states
Loading/error/empty state patterns preserved and adapted visually. Never throw away resilience.

## Risks (ranked)
- **CRITICAL: None** — no data integrity changes, no auth, no payments
- **HIGH: Notched panel in Compose** — CSS clip-path has no direct Compose equivalent. Canvas clipPath with drawBehind is the path. → Spike the NotchedPanel component in Phase 0 before committing to it everywhere.
- **MEDIUM: Custom tab bar** — replacing M3 NavigationBar with hand-rolled pill-on-amber tabs means we lose accessibility (contentDescription, semantics). → Keep M3 NavigationBar and style it as close as possible; only go custom if M3 can't reach the look.
- **LOW: Sparklines in session cards** — the design shows SVG polyline sparklines. Vico can render miniature charts but may be heavy for a list of cards. → Use Compose Canvas for simple sparkline paths; skip Vico in list items.

## Out of scope
- Archivo font (system sans-serif 700 instead)
- Chart Explorer live cursor scrubbing (needs spike)
- Session overlay/compare logic
- DTC code library completeness
- Clear Codes ECU wiring
- Onboarding / pair-adapter flow
- RPM×Load heatmap refinement

## Ready to implement?
Yes — start with design system foundation (token translation + reusable components).
