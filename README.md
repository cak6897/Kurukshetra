# Kurukshetra — The 18-Day War

A single-player knowledge game for Android: you are **Arjuna** and you fight
the entire Mahabharata war, one level per day, all 18 days of Kurukshetra.

## Rules (as implemented in `GameEngine.kt`)

- You begin with Arjuna's **full arsenal** (10 weapons: Gandiva & arrows,
  Agneyastra, Varunastra, Vayavastra, Pashupatastra, Brahmastra,
  Brahmashirsha, Anjalika, Nagastra, Vajra).
- Each scene shows the situation, **Arjuna vs the opponent's name**, and four
  weapon choices. Exactly one is right.
- **Right weapon:** +1000 points, and the weapon is (re-)added to the arsenal.
- **Wrong weapon:** 0 points and the weapon is **removed**. You're prompted to
  **restart the day** or **continue without it**.
- **Arjuna never dies from a first strike** — unless you have lost every
  weapon through wrong choices, in which case the next wrong pick is fatal
  and the day restarts with the full arsenal restored.
- 37 knowledge encounters across 18 days; 1000 points each; 37,000 maximum.

## Revenue: weekly subscription (₹29/week)

- Day 1 is free; Days 2–18 require an active subscription.
- Product ID: `kurukshetra_weekly_29` — **Subscription, auto-renewing,
  weekly base plan, ₹29**. Create it in Play Console → Monetize → Products →
  Subscriptions before releasing.
- Purchases are acknowledged and re-verified on every app resume
  (`BillingManager.checkEntitlement()`); entitlement is authoritative from
  Google Play, with a cached flag for offline starts.

## AI-generated scene images

The game ships with vivid procedural scene art and a ready image pipeline:

1. **Bundled:** add images named `day{1..18}_scene{0..n}.jpg` to
   `android/app/src/main/res/drawable-nodpi/` (generate with any AI image
   tool from the scene narrations in `GameData.kt`).
2. **Remote:** or host them at `{IMAGE_BASE_URL}/day{d}_scene{s}.jpg`
   (default: `images/` on the repo's main branch; override at build time
   with the `KK_IMAGE_BASE_URL` env var).
3. Bundled takes priority; the procedural gradient art is the final fallback,
   so the game is always playable.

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
