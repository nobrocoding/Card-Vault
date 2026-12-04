# CardVault In-App Interactive Tour Specification

> **Visual Reference:** `cardvault_inapp_tour_reference.mp4`
> **Target Codebase:** `E:\Card-Vault\code\Card-Vault-repo` (`com.example.ui`)

---

## 1. Overview & Goals

Integrate a 7-step interactive, animated onboarding tour directly into **CardVault** using Jetpack Compose. The tour guides first-time users (and returning users who trigger **"Replay App Tour"** from `SettingsScreen`) through every core workflow of the app using a neo-brutalist spotlight overlay that matches CardVault's exact visual language.

### Exact Codebase Alignment

- **Root Host:** `CardVaultApp` (`app/src/main/java/com/example/ui/CardVaultApp.kt`)
- **ViewModel:** `CardVaultViewModel` (`app/src/main/java/com/example/ui/CardVaultViewModel.kt`)
- **Screens (`com.example.ui.screens`):**
  1. `HomeScreen` — shown when `showWelcomeScreen == true`
  2. `BrowseScreen` — shown when `showWelcomeScreen == false`
  3. `ExpandedCardModal` — shown when `!showWelcomeScreen && selectedCard != null && !isAddEditOpen && !isSettingsOpen`
  4. `AddEditCardScreen` — shown when `!showWelcomeScreen && isAddEditOpen && !isSettingsOpen`
  5. `SettingsScreen` — shown when `!showWelcomeScreen && isSettingsOpen`
- **Theme Tokens (`com.example.ui.theme.Color.kt`):**
  - Background: `VaultBackground = Color(0xFFF5F5F3)` (Dark: `VaultDarkBackground = Color(0xFF101114)`)
  - Surface: `VaultSurface = Color(0xFFFFFFFF)` (Dark: `VaultDarkSurface = Color(0xFF1B1D22)`)
  - Primary Ink / Border / Hard Shadow: `VaultTextPrimary`, `VaultBorder`, `VaultShadow = Color(0xFF111111)` (Dark: `VaultDarkTextPrimary = Color(0xFFF4F4F2)`, `VaultDarkBorder = Color(0xFF3E434F)`)
  - Primary Accent: `AccentOrange = Color(0xFFFF5A2B)`
  - Secondary Accent: `CardSkyBlue = Color(0xFF91C8FC)`
- **Reusable Primitive:** `NeubrutalistBox` (`com.example.ui.components.NeubrutalistCard.kt`) — 2dp–3dp `#111111` border with solid offset `#111111` drop shadow.

---

## 2. The 7 Tour Steps

Each step maps to a specific screen state in `CardVaultApp` and highlights a specific UI target (or centers cleanly when introducing a full screen).

| Step | `TourStep` ID | Screen State | Target Element / Anchor | Title & Copy |
| :--- | :--- | :--- | :--- | :--- |
| **1** | `WELCOME_AES256` | `HomeScreen` (`showWelcomeScreen = true`) | Center / AES-256 Security Badge | **Offline-First AES-256 Vault** — Your cards stay on-device, encrypted with hardware-backed AES-256-GCM. Zero cloud, zero tracking. |
| **2** | `UNLOCK_VAULT` | `HomeScreen` (`showWelcomeScreen = true`) | `Get Started` / Unlock CTA button | **Biometric Gatekeeper** — Tap to unlock your vault with fingerprint, face, or device PIN. |
| **3** | `CARD_STACK_SWIPE` | `BrowseScreen` (`showWelcomeScreen = false`) | Stacked card deck (`focusedIndex`) | **Swipeable Card Deck** — Flick vertically or tap any card to bring it into focus. |
| **4** | `BANK_AZ_SORT` | `BrowseScreen` (`showWelcomeScreen = false`) | Bank A–Z sort toggle (`isSortedByBank`) | **Instant Bank A–Z Sort** — Toggle between custom order and alphabetical grouping by issuing bank. |
| **5** | `EXPANDED_CVV_SHIELD` | `ExpandedCardModal` (`selectedCard != null`) | CVV reveal toggle (`isCvvRevealed`) & copy actions | **CVV Shield & Auto-Clear Clipboard** — CVV stays masked until biometric verification, and copied fields auto-clear from your clipboard. |
| **6** | `LIVE_CARD_BUILDER` | `AddEditCardScreen` (`isAddEditOpen = true`) | Live card preview & color/network selectors | **Live Card Builder** — Watch your card update in real time as you pick bank colors, card network, and virtual/physical type. |
| **7** | `SETTINGS_BACKUP_AUTOLOCK` | `SettingsScreen` (`isSettingsOpen = true`) | Auto-Lock & JSON Backup sections | **Auto-Lock & JSON Backup** — Tune inactivity auto-lock (Instant to 2 mins) and export/import encrypted JSON backups anytime. |

> **Navigation Sync:** Advancing or going back in the tour must automatically transition `CardVaultViewModel` state to the screen required for that step (e.g., Step 2 -> 3 calls `dismissWelcomeScreen()` or enters tour preview mode; Step 4 -> 5 selects the first card or a temporary demo card if the vault is empty; Step 5 -> 6 calls `openAddCard()`; Step 6 -> 7 calls `dismissAddEditScreen()` + `openSettings()`).

---

## 3. Compose Architecture

### 3.1 Data Model (`com.example.ui.tour.TourModels.kt`)

```kotlin
enum class TourStep(
    val index: Int,
    val title: String,
    val description: String,
    val badgeText: String,
    val anchorKey: String?
) {
    WELCOME_AES256(
        index = 0,
        title = "Offline-First AES-256 Vault",
        description = "Your payment cards never leave this device. Everything is encrypted locally with AES-256-GCM.",
        badgeText = "STEP 1 OF 7 • SECURITY",
        anchorKey = "home_security_badge"
    ),
    UNLOCK_VAULT(
        index = 1,
        title = "Biometric Gatekeeper",
        description = "Unlock your vault in one tap using biometrics or your device PIN.",
        badgeText = "STEP 2 OF 7 • UNLOCK",
        anchorKey = "home_unlock_cta"
    ),
    CARD_STACK_SWIPE(
        index = 2,
        title = "Swipeable Card Deck",
        description = "Flick through your cards in a tactile stack, or tap any card to inspect and copy.",
        badgeText = "STEP 3 OF 7 • DECK",
        anchorKey = "browse_card_stack"
    ),
    BANK_AZ_SORT(
        index = 3,
        title = "Bank A–Z Sort",
        description = "Organize your wallet in one tap by grouping cards alphabetically by issuing bank.",
        badgeText = "STEP 4 OF 7 • SORT",
        anchorKey = "browse_sort_toggle"
    ),
    EXPANDED_CVV_SHIELD(
        index = 4,
        title = "CVV Shield & Secure Copy",
        description = "CVV stays hidden behind a biometric check. Copied numbers auto-clear from your clipboard.",
        badgeText = "STEP 5 OF 7 • CVV SHIELD",
        anchorKey = "expanded_cvv_row"
    ),
    LIVE_CARD_BUILDER(
        index = 5,
        title = "Live Card Builder",
        description = "Preview your card live as you customize bank colors, network badges, and card details.",
        badgeText = "STEP 6 OF 7 • BUILDER",
        anchorKey = "add_edit_live_preview"
    ),
    SETTINGS_BACKUP_AUTOLOCK(
        index = 6,
        title = "Auto-Lock & JSON Backup",
        description = "Configure inactivity auto-lock timers and export or restore your vault as JSON.",
        badgeText = "STEP 7 OF 7 • SETTINGS",
        anchorKey = "settings_security_backup"
    );

    companion object {
        val totalSteps: Int get() = entries.size
        fun fromIndex(index: Int): TourStep = entries[index.coerceIn(0, entries.lastIndex)]
    }
}
```

### 3.2 Anchor Bounds Registry

Use a lightweight `TourAnchorRegistry` (a `SnapshotStateMap<String, Rect>` provided via `CompositionLocalProvider(LocalTourAnchors provides registry)`) plus a `Modifier.tourAnchor(key: String)` helper:

```kotlin
fun Modifier.tourAnchor(key: String, registry: SnapshotStateMap<String, Rect>): Modifier =
    onGloballyPositioned { coordinates ->
        registry[key] = coordinates.boundsInRoot()
    }
```

- Attach `Modifier.tourAnchor(...)` to the 7 target composables in `HomeScreen`, `BrowseScreen`, `ExpandedCardModal`, `AddEditCardScreen`, and `SettingsScreen`.
- If an anchor `Rect` is not yet measured or `null`, fall back to a centered tooltip without a cutout so the overlay never crashes.

### 3.3 `InAppTourOverlay` (`com.example.ui.tour.InAppTourOverlay.kt`)

- **Host Placement:** Rendered as the top-most child inside the root `Box(modifier = Modifier.fillMaxSize())` in `CardVaultApp.kt` when `isTourActive == true`.
- **Spotlight Cutout `Canvas`:**
  - Use `Modifier.fillMaxSize().graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)` on the `Canvas`.
  - Draw a semi-transparent scrim: `Color(0xFF111111).copy(alpha = 0.72f)`.
  - Animate the cutout `Rect` (`animateRectAsState` with `spring(stiffness = Spring.StiffnessMediumLow)`) padded by `10.dp` and rounded with `CornerRadius(16.dp)`.
  - Punch the hole using `drawRoundRect(..., blendMode = BlendMode.Clear)`.
  - Draw a crisp `2.5.dp` `#FF5A2B` (`AccentOrange`) or `#91C8FC` (`CardSkyBlue`) neo-brutalist highlight stroke around the punched cutout.
- **Animated Neo-Brutalist Tooltip Card:**
  - Position dynamically **below** the spotlight `Rect` if the target is in the upper 55% of the screen, or **above** the spotlight `Rect` if in the lower 45% (with safe `16.dp` horizontal padding and status/navigation bar insets).
  - Style using `NeubrutalistBox` (or matching `VaultSurface` `#FFFFFF` fill, `2.5.dp` `VaultBorder` `#111111` border, `4.dp` offset `VaultShadow` `#111111` hard shadow, `16.dp` corner radius).
  - Animate content transitions with `AnimatedContent(targetState = currentStep)` using `fadeIn() + slideInVertically()` / `fadeOut()`.
  - **Header:** Pill badge (`CardSkyBlue` `#91C8FC` background, `#111111` border & bold uppercase text) showing `step.badgeText`, plus a segmented 7-dot/bar progress indicator (`AccentOrange` `#FF5A2B` for completed/active, `#E0E0DC` for remaining).
  - **Body:** Bold `step.title` (`VaultTextPrimary` `#111111`) and concise `step.description`.
  - **Controls Row:**
    - `Skip` text button (left-aligned, muted ink) — calls `onSkipTour()`
    - `Back` outlined neo-brutalist button (hidden or disabled on Step 1) — calls `onPreviousStep()`
    - `Next` / `Done` primary neo-brutalist button (`AccentOrange` `#FF5A2B` fill, `#111111` border & hard shadow; label switches to `"Done"` on Step 7) — calls `onNextStep()` / `onCompleteTour()`.

### 3.4 Persistence & ViewModel Integration

- **Storage (`SharedPreferences` or `DataStore`):**
  - Match the existing persistence pattern in `CardRepository` / `CardVaultViewModel` (`SharedPreferences` key `"has_completed_tour"`, default `false`).
  - Expose in `CardVaultViewModel`:
    - `val isTourActive: StateFlow<Boolean>`
    - `val currentTourStep: StateFlow<TourStep>`
    - `fun startTour(fromReplay: Boolean = false)`
    - `fun nextTourStep()`
    - `fun previousTourStep()`
    - `fun skipOrCompleteTour()`
- **First-Launch Auto-Trigger:**
  - When `hasCompletedTour == false`, initialize `isTourActive = true` at `TourStep.WELCOME_AES256`.
  - On `skipOrCompleteTour()`, persist `hasCompletedTour = true`, set `isTourActive = false`, and restore clean screen state (e.g., return to `BrowseScreen` if unlocked, or `HomeScreen` if locked).
- **Replay Button in `SettingsScreen`:**
  - Add a neo-brutalist **"Replay App Tour"** row/button in `SettingsScreen` (under General or Help/About).
  - Tapping it calls `viewModel.startTour(fromReplay = true)`, closes Settings, and starts at `TourStep.WELCOME_AES256` (or `CARD_STACK_SWIPE` if already unlocked — recommended: start at `WELCOME_AES256` so all 7 steps are experienced).
- **Edge Cases:**
  - **Back Button:** Add `BackHandler(enabled = isTourActive)` in `CardVaultApp.kt`: goes to previous step if `index > 0`, or skips/dismisses tour on Step 1.
  - **Auto-Lock During Tour:** Suppress inactivity auto-lock while `isTourActive == true` so the tour isn't interrupted mid-walkthrough.
  - **Empty Vault:** If `cards.isEmpty()` when reaching Step 3 (`CARD_STACK_SWIPE`) or Step 5 (`EXPANDED_CVV_SHIELD`), temporarily supply an in-memory sample `CreditCard` (never persisted to Room) for the tour preview and clear it when the tour ends.

---

## 4. Copy-Pasteable Builder Agent Prompt

Paste the prompt below into an AI coding agent with access to `E:\Card-Vault\code\Card-Vault-repo`:

```text
You are integrating an interactive 7-step animated in-app tour into the CardVault Android Jetpack Compose app at `E:\Card-Vault\code\Card-Vault-repo`.
Use `cardvault_inapp_tour_reference.mp4` as the visual and pacing reference.

Codebase context:
- Root composable: `CardVaultApp` in `app/src/main/java/com/example/ui/CardVaultApp.kt`
- ViewModel: `CardVaultViewModel` in `app/src/main/java/com/example/ui/CardVaultViewModel.kt`
- Theme colors (`app/src/main/java/com/example/ui/theme/Color.kt`):
  - `VaultBackground` (#F5F5F3), `VaultSurface` (#FFFFFF), `VaultTextPrimary` (#111111), `VaultBorder` (#111111), `VaultShadow` (#111111)
  - `AccentOrange` (#FF5A2B), `CardSkyBlue` (#91C8FC)
  - Dark mode equivalents: `VaultDarkBackground` (#101114), `VaultDarkSurface` (#1B1D22), `VaultDarkTextPrimary` (#F4F4F2), `VaultDarkBorder` (#3E434F)
- Reusable neo-brutalist container: `NeubrutalistBox` in `app/src/main/java/com/example/ui/components/NeubrutalistCard.kt`

Implement the following:
1. Create `com.example.ui.tour.TourStep` enum with 7 steps:
   - `WELCOME_AES256` (HomeScreen: AES-256 offline vault badge)
   - `UNLOCK_VAULT` (HomeScreen: Get Started / biometric unlock button)
   - `CARD_STACK_SWIPE` (BrowseScreen: swipeable card stack)
   - `BANK_AZ_SORT` (BrowseScreen: `isSortedByBank` A-Z sort toggle)
   - `EXPANDED_CVV_SHIELD` (ExpandedCardModal: CVV reveal shield & copy actions)
   - `LIVE_CARD_BUILDER` (AddEditCardScreen: live card preview & customization)
   - `SETTINGS_BACKUP_AUTOLOCK` (SettingsScreen: Auto-Lock & JSON Backup)
2. Add a `TourAnchorRegistry` (`SnapshotStateMap<String, Rect>` via `CompositionLocalProvider`) and a `Modifier.tourAnchor(key)` extension using `onGloballyPositioned { it.boundsInRoot() }`. Attach anchors to the 7 target elements across `HomeScreen`, `BrowseScreen`, `ExpandedCardModal`, `AddEditCardScreen`, and `SettingsScreen`.
3. Build `InAppTourOverlay` in `com.example.ui.tour.InAppTourOverlay.kt`:
   - Full-screen `Canvas` with `CompositingStrategy.Offscreen`, `#111111` 72% scrim, animated `BlendMode.Clear` rounded-rect spotlight cutout (`animateRectAsState`), and `#FF5A2B` neo-brutalist border around the cutout.
   - Animated neo-brutalist tooltip card (`#FFFFFF` surface, `2.5.dp` `#111111` border, `4.dp` hard shadow) positioned smartly above or below the cutout.
   - `CardSkyBlue` (#91C8FC) step pill badge, 7-segment progress bar, title, description, and `Skip` / `Back` / `Next` / `Done` controls (`AccentOrange` #FF5A2B primary button).
4. Wire tour state into `CardVaultViewModel`:
   - Persist `hasCompletedTour` in `SharedPreferences` (default `false`, auto-starts tour on first launch).
   - Sync screen transitions automatically as the user steps forward/backward (including providing a temporary non-persisted sample card if `cards.isEmpty()` during Steps 3–5, and suppressing inactivity auto-lock while `isTourActive` is true).
   - Handle system back presses in `CardVaultApp` via `BackHandler(enabled = isTourActive)`.
5. Add a neo-brutalist "Replay App Tour" button in `SettingsScreen` that resets/launches `viewModel.startTour(fromReplay = true)` from Step 1.

After implementing, run `./gradlew assembleDebug` (or unit tests) to verify everything compiles cleanly with zero errors.
```
