# Kurukshetra — The 18-Day War

A single-player knowledge game for Android: you command any of **25 main
warriors** of the Pandava and Kaurava armies and fight the entire Mahabharata
war, one level per day, all 18 days of Kurukshetra.

## Rules (as implemented in `GameEngine.kt`)

- At login the **Hall of Fame** is shown once: the **top 5 warriors by points**
  (still playing or fallen), kept on the device.
- You **choose any of 25 commanders** (Arjuna, Bhishma, Karna, Drona, Bhima,
  Ghatotkacha, …). Each commander has their **own weapon list** covering all
  eight tactical categories (bows, fire, water, wind, serpent, thunder,
  certain-strike, supreme astra).
- Each scene shows the situation, **your commander vs the opponent's name**,
  and requires a **kind of weapon** (the tactical answer).
- **Weapon options are never shown.** Your remaining arsenal is dealt as
  **face-down cards**; you flip one — a **random draw** from your character's
  weapon list. Only after the flip do you learn what you drew.
- **Right kind of weapon:** points equal to the **complexity of the weapon
  fate dealt you** (everyday archery 550–800; elemental astras 900–1,000;
  Vajra/Gada 1,250; certain-strike weapons 1,200–1,600; supreme astras
  1,600–2,500), and the weapon is (re-)added to the arsenal.
- **Wrong draw:** 0 points and the weapon is **removed**. You're prompted to
  **restart the day** or **continue without it**.
- **A commander never dies from a first strike** — unless every weapon has
  been lost through wrong draws, in which case the wrong draw is fatal.
- **Points are lifetime points**: they carry across days and commanders until
  either (a) you complete all 18 days alive — the score enters the Hall of
  Fame and resets to zero for a fresh run — or (b) you **die on any day**, in
  which case the points are recorded once in the Hall of Fame and
  **automatically reset to zero**.
- **Every day now holds 24 encounters — 18 × 24 = 432 scenes**. There is no
  per-day cap: a player keeps fighting the day's events, accumulating points,
  until they are killed (the arsenal runs empty) or survive beyond the 18th
  day. Scores are **complexity-weighted per weapon and per opponent**, so the
  flat ceiling is gone: only the commander who fells the most opponents and
  architects the Pandava victory — **Arjuna** — can reach the game's maximum
  (**431,600**). Every other commander's ceiling is lower, and every commander
  who falls before Day 18 caps below every survivor.

### Scenes per day

| Day | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 | 11 | 12 | 13 | 14 | 15 | 16 | 17 | 18 |
|-----|---|---|---|---|---|---|---|---|---|----|----|----|----|----|----|----|----|----|
| Scenes | 24 | 24 | 24 | 24 | 24 | 24 | 24 | 24 | 24 | 24 | 24 | 24 | 24 | 24 | 24 | 24 | 24 | 24 |

### Every commander's fate (fixed by the epic)

A player may fight only up to their commander's fate day; on that day the run
ends with the commander's historical end (opponents decided by the day of the
war), the score is sung once in the Hall of Fame, and the points reset.

**Weapon complexity ladder** (points for a correct draw):

| Tier | Weapons (points) |
|---|---|
| Everyday archery | King's War Bow 550, Celestial Bow 600, Saranga 620, Vijaya 630, **Gandiva 800** |
| Elemental astras | Agneyastra 900, Vayavyastra 900, Varunastra 1,000, Nagastra 1,000 |
| Armor-breaking force | Vajra 1,250, Gada 1,250 |
| Certain strike | Bhalla 1,200, Shakti 1,300, Prasvastra 1,400, Vasavi Shakti 1,500, **Anjalika 1,600** |
| Supreme astras | Rudrastra 1,600, Narayanastra 1,800, Vaishnavastra 1,900, Bhargavastra 2,000, Brahmastra 2,100, Brahmashirsha 2,400, **Pashupatastra 2,500** |

**Highest possible score per commander** (best draw in every scene, across the
days fate allows). The ten survivors, in descending order — only Arjuna, the
war's architect, holds the maximum:

| # | Commander | Fights | Highest possible score |
|---|---|---|---|
| 1 | **Arjuna** — the architect of the victory | Days 1–18 | **431,600** |
| 2 | Bhima | Days 1–18 | 387,400 |
| 3 | Ashwatthama | Days 1–18 | 386,900 |
| 4 | Satyaki | Days 1–18 | 385,620 |
| 5 | Yudhishthira | Days 1–18 | 385,000 |
| 6 | Kripa | Days 1–18 | 384,500 |
| 7 | Kritavarma | Days 1–18 | 384,020 |
| 8 | Nakula | Days 1–18 | 383,400 |
| 8 | Sahadeva | Days 1–18 | 383,400 (the twins are equals) |
| 10 | Yuyutsu | Days 1–18 | 382,100 |

And every commander the epic claims before the last day caps strictly below
every survivor — the later the fall, the higher the ceiling:

| Commander | Fights | Highest possible score |
|---|---|---|
| Dhrishtadyumna | Days 1–18 (falls at its end) | 380,500 |
| Shikhandi | Days 1–18 (falls at its end) | 379,200 |
| Duryodhana | Days 1–18 (falls at its end) | 377,600 |
| Shalya | Days 1–18 (falls at its end) | 371,700 |
| Vikarna | Days 1–18 (falls at its end) | 370,400 |
| Karna | Days 1–17 | 369,250 |
| Duhshasana | Days 1–17 | 358,750 |
| Drona | Days 1–15 | 313,650 |
| Drupada | Days 1–15 | 312,050 |
| Virata | Days 1–15 | 304,450 |
| Ghatotkacha | Days 1–14 | 289,100 |
| Jayadratha | Days 1–14 | 281,900 |
| Abhimanyu | Days 1–13 | 268,250 |
| Bhishma | Days 1–10 (felled behind Shikhandi's shield) | 207,500 |
| Bhagadatta | Days 1–8 | 164,750 |

### Duration (Arjuna, maximum run)

432 encounters at roughly 45–60 seconds each (read the situation, flip a
face-down card, read the reveal) ≈ **6 hours of play**, naturally split across
18 war-day sittings of ≈ 20 minutes each.

## Revenue: lifetime unlock (₹299, one-time)

- **No free look.** The full 18-day war — every day, every commander — is
  unlocked by a single ₹299 purchase. Nothing renews, nothing expires.
- Product ID: `kurukshetra_lifetime_299` — **In-app product (one-time
  purchase, non-consumable), ₹299**. Create it in Play Console → Monetize →
  Products → In-app products before releasing. (The old weekly subscription
  `kurukshetra_weekly_29` is retired; no migration is needed — existing
  subscribers retain access through Play until their period lapses.)
- Purchases are acknowledged and re-verified on every app resume
  (`BillingManager.checkEntitlement()`); entitlement is authoritative from
  Google Play, with a cached flag for offline starts.

## Player accounts (device-local, device-locked)

- On first launch the player **creates an account**: email, password (min 6
  characters), and a security question + answer.
- Passwords are **never stored** — only a PBKDF2 hash (120,000 rounds,
  per-account random salt). The account lives entirely on the device; no
  server, no network, nothing leaves the phone.
- **Accounts are locked to the device they were created on.** The account is
  bound to the device's ANDROID_ID at registration; login, session
  validation, and password recovery all verify the binding and refuse on any
  other device. Auto-backup is disabled (`allowBackup=false`), so the
  preferences file cannot migrate accounts or purchases to a new phone via
  cloud backup or device-to-device transfer either.
- **Lost password:** the "Forgot password?" flow verifies the registered
  email (step 1) and the security answer (step 2), then sets a new password —
  on the original device only.
- A session persists across launches until the player taps **Sign out** on
  the day map. (A factory reset changes the device ID and retires the old
  account — inherent to device binding.)

## Payment enforcement

- **No gameplay without payment.** The character select, day map, battle,
  and day-complete screens are hard-gated: without a live entitlement the
  app immediately falls back to the paywall — including mid-session, if Play
  ever revokes the purchase (refund/chargeback).
- Entitlement is authoritative from Google Play and re-verified on every app
  resume. The offline cache flag is itself device-bound: a copied cache
  grants nothing on another device.
- One-time purchase `kurukshetra_lifetime_299` (₹299) — see Revenue above.

## AI-generated scene images

All **432 scenes** now ship with dedicated AI-generated oil-painting art
(one 1024×768 JPEG per scene, ~54–150 KB each, committed under `images/`).

- Every image is generated from the epic's **fictional combatants** with an
  explicit "fictional generic face, not resembling any living person"
  instruction — characters are deliberately non-identifiable and never
  user-supplied.
- Art matches the day's light phase (pale dawn → noon glare → red dusk →
  fading twilight → torchlit night on Day 18) and a motif per weapon
  category (arrow volleys, celestial flood, flames, dust storm, serpent
  light, thunderbolt, fated spear, colliding astras).
- Delivery uses the remote pipeline: `SceneArt` fetches
  `{IMAGE_BASE_URL}/day{d}_scene{s}.jpg` (default: this repo's `images/`
  on main; override with the `KK_IMAGE_BASE_URL` env var). Bundled
  drawables still take priority if you add them, and the procedural
  gradient art remains the offline fallback, so the game is always
  playable.
- APK size is unchanged — the ~44 MB of art is fetched from GitHub, not
  packaged.

## War audio (original, synthesized)

Every scene now plays with a complete audio bed — all sounds are bundled in
`res/raw` and work fully offline.

- **All audio is original, procedurally synthesized work** (`tools/gen_sounds.py`,
  committed in the repo): pure oscillators and filtered noise rendered to WAV
  by our own pipeline. No samples, no third-party libraries, no AI-service
  terms — **nothing is copyrighted and no attribution is required**.
- Conch-shell battle call opens every war day; a seamless ambience loop
  follows the day's light phase (Days 1–4 dawn birdsong, 5–10 noon battle
  din, 11–13 dusk war drums, 14–17 twilight drone, 18 campfire night).
- Every weapon draw plays a strike matching its nature — bowstring twang and
  arrow whoosh (BOW), roaring crackle (FIRE), flood and bubbles (WATER),
  gust (WIND), hiss and rattle (SERPENT), vajra crack with clang and rumble
  (THUNDER), spear whoosh with impact (CERTAIN), divine shimmer and boom
  (SUPREME).
- Feedback and fate stings: victory bell on a correct draw, dull thud on a
  wrong one, the fall of a commander, day-won horn, and an 18-day victory
  fanfare.
- Sound can be muted with the 🔊/🔇 toggle on the day map or in battle; the
  choice persists. (~2.8 MB added to the APK.)

## Robustness & store-readiness (v1.9.0)

- **Score integrity:** the day-complete screen no longer double-counts the
  day's points (banking zeroes `dayScore`; `lastDayScore` keeps the display).
- **Every commander renders correctly** in the offline fallback art (the
  label was hardcoded to Arjuna).
- **Crash-proof day map:** the persisted commander name is resolved with a
  guarded lookup — stale preferences can never crash the app.
- **Scene art is cached on disk** (`cacheDir/kk_art`): each scene downloads
  once per install, then plays offline instantly — no re-fetching, no
  fallback flash.
- **Mid-run persistence:** the live day/scene/score/arsenal snapshot is
  saved at every scene; a process death mid-battle resumes exactly where
  the war left off instead of restarting the day.
- **R8 minification + resource shrinking** on release builds (with keep
  rules for Play Billing), hardening the paywall against tampering.
- **Real launcher icon:** adaptive icon (golden dharma chakra on crimson)
  across all densities + `docs/play-store-icon-512.png` for the listing.
- **Unit tests in CI:** JVM tests lock the game contract (18 days × 432
  scenes, arsenal category coverage, Arjuna's unique maximum, survivors >
  fallers, fate-day, death-on-disarm, snapshot round-trip) —
  `gradle testDebugUnitTest` gates every push.
- **Audio focus:** ambience ducks for phone calls and pauses on permanent
  focus loss; a ⚙️ Settings dialog on the day map centralizes war audio,
  sign-out, and version info.
- **The quiver stays blind everywhere:** character select shows only the
  weapon count — names are never revealed, in or out of battle.

## Hardening & polish (v1.10.0)

- **One mute toggle, everywhere in sync:** the 🔊/🔇 state is a single
  Compose-observable in `GameAudio`, so the map header, the settings dialog,
  and the battle header can never disagree. Unmuting on the battlefield now
  brings the ambience loop straight back (previously it stayed silent until
  the day was re-entered).
- **Auth off the main thread:** the 120,000-round PBKDF2 hashing runs on
  `Dispatchers.Default` behind a busy state — no more UI jank (or ANR risk)
  on register, sign-in, and password reset.
- **Brute-force lockout:** 5 failed password or security-answer attempts
  lock sign-in and recovery for 30 seconds (device-local, no network).
- **Billing hardened:** the entitlement query is scoped to the
  `kurukshetra_lifetime_299` product only (no other in-app purchase can
  unlock the war), and the client auto-reconnects after Play drops the
  billing service — the paywall no longer stays broken until app restart.
- **No leaked sockets:** scene-art downloads release the connection and
  stream on every path, success or failure.
- **Peak-glory memoized:** `maxPossibleFor` (a walk over up to 432 scenes ×
  the arsenal) is computed once per commander, not on every recomposition.
- **Accessibility & input:** locked and fate-locked day cards are properly
  disabled (not silent no-ops) and the sound toggle carries a spoken label.

## Build

```bash
gradle -p android assembleDebug        # or assembleRelease (unsigned)
```

CI (`.github/workflows/android-apk.yml`) builds debug + release APKs on every
push and uploads them as artifacts (`kurukshetra-debug-apk`,
`kurukshetra-release-apk-unsigned`).

## Source of truth

All 18 days, opponents, and correct answers live in
`android/app/src/main/java/com/kurukshetra/game/GameData.kt` — edit there to
add scenes or re-tune the knowledge base.
