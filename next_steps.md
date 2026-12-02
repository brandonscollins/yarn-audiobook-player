# Next steps

Current state: **v1.12, working and in daily use.** P0 was verified on a real
phone against the real Plex server; the batches below shipped on top of it.
Build with `./gradlew assembleDebug` → `app/build/outputs/apk/debug/yarn-1.12-debug.apk`.

## Shipped (2026-12-02) — v1.12: Plex progress sync every 2 minutes, not every 10 seconds

A phone battery check found Yarn starting ~2,450 background jobs in 58 hours:
every 10-second position save also ran a network job to Plex, waking the radio.
The phone-side save is unchanged (still every 10s, still the crash protection).
Plex now hears right away on pause, stop, chapter change and finish, and at most
every 2 minutes during unbroken listening (30s skips during play included).
After a Plex outage, the retry wait can stretch past 2 minutes until the next
pause. Chosen over a player-side timeline
sender (more code in the player for little extra gain) and pause-only sync
(Plex could lag hours on a long listen).

## Shipped (2026-11-25) — v1.11: auto-play next book, long-press download, no empty player

- **Empty player on cold start.** After Android closed Yarn in the background,
  tapping the icon could restore the Player with no book and a back arrow that
  closed the app. The Player now leaves itself once the player service answers
  and nothing is loading, and back from it always lands on a screen.
- **Next book plays itself.** 10-second "Up next" bar with Cancel, then the next
  unstarted book of the series starts. Works with the screen locked (ADR-019).
  A running sleep timer wins.
- **Hand-ordered Plex collections win.** A collection on Plex's "Custom" sort
  now decides "Up next" ahead of the numbers in titles.
- **Long-press any book** (Home, Library, Recently played, Up next) for
  Download / Cancel / Remove.

Tested on the emulator with a fake two-book series of silent audio: countdown,
auto-start (screen on and locked), Cancel, cold-start return, back chain. The
emulator draws black on this PC, so the checks read the screen as text rather
than screenshots. Not yet tried on the real phone, a real Plex "Custom"
collection, or in the car.

## Shipped (2026-11-13) — v1.10: finds the server after its address changes

Streaming and cover art stopped working while search and downloads (both
local) still did. Yarn only ever raced the server addresses saved at sign-in,
and those embed the server's public IP. Every connect now asks plex.tv for the
current addresses and server token first (5s limit, falls back to the saved
list offline). Cause not confirmed on the phone before shipping.

## Shipped (2026-11-07) — v1.9: player works in landscape

Held sideways, the player stacked the cover, slider and Up next on top and
squeezed the buttons to nothing. Landscape now puts the book and slider in a
left column (scrolls if short) and all the buttons in a right column that
fills the height. Portrait is unchanged. Not yet tried on a real phone.

## Shipped (2026-11-02) — v1.8: skip buttons jump 30 seconds

Bluetooth/headset, notification and Android Auto next/previous now seek ±30s
(the in-app step) instead of jumping a whole file. Shown on one-file books too.
In-app chapter jumps are unaffected (they seek directly). Not yet tried with a
real Bluetooth device.

## Shipped (2026-10-21) — v1.7: player buttons fill the screen

1.6 left a blank gap above the buttons on Brandon's phone. The three button
rows now split all the leftover height (104:80:64), so taller phones get
bigger targets instead of empty space; play/pause became a rounded square to
match, since a full-height circle stretched into a tall oval.

## Shipped (2026-10-21) — v1.6: car-sized player controls

The Now Playing screen trades the big cover for a small thumbnail beside the
title, and every control is now a large tile: previous/next chapter (104dp)
flank play/pause, back/ahead 30s fill a row (80dp), and speed, sleep, chapters
and sound sit four across (64dp). Chapter buttons stay in place, dimmed, when
there is nowhere to step. Written on the Windows PC without a build toolchain,
so the store's autopublish build was the first compile.

## Shipped (2026-10-03) — v1.5: one-tap updates

The store page's "Update now" button opens Yarn (link `brasco://update`), which checks
at once and installs a newer build straight away. On Android 12+ the install
usually needs no confirm tap (UPDATE_PACKAGES_WITHOUT_USER_ACTION). Pushing to
`main` publishes to the store within 30 minutes once the version is raised.

## Shipped (2026-10-03) — v1.4: self-update from the Brasco App Store

Yarn now updates itself: on resume (at most every 6 hours) it asks the Brasco
App Store for `latest.json`, and when a newer build is published Home shows a
card with Later / Install (ADR-018). Install downloads, checks size and
SHA-256, and opens Android's own update prompt. Signing now works on any of
Brandon's machines via the OneDrive-synced keystore (ADR-017), so a build from
the Windows PC updates the installed app in place. Not yet verified on the
phone: the first real update through the store (install 1.4 by hand, then
publish a later build and update from the card).

## Shipped (2026-08-06)

**P0 — the app works.** Plex PIN login, server discovery with the connection
race, library + collections sync, streaming with resume, the position ledger
(local-first, 7 write-triggers, furthest-ahead conflict rule), progress sync
to Plex, playback speed, sleep timer with fade + rewind, the auto sleep
window, and all the screens. Two adversarial review passes.

**P1 batch.** Volume boost (0–12 dB) and device EQ (presets + manual bands)
with their own sheet; continuous 0.5–3.0× speed with the reference-image
speed sheet; library view modes (grid / list / compact list) with sort by
title, recently added, or recently published; the A-Z fast-scroll rail;
local search over the Room cache; the paper-and-ink design identity
(ADR-006); the launcher icon (ADR-007).

## Next up, roughly in order

**Milestone 4 — Downloads.** The biggest remaining feature, and the one that
pairs with the deferred reconnect work below (same plumbing).

- [x] WorkManager download of a book's tracks (`?download=1` + token as query
      param) — `DownloadWorker`, one unique job per book, stored as plain
      audio files in public `Music/Yarn/<Book Title>/` via MediaStore (ADR-010)
- [x] Player source resolution: local file if present (verified to still
      exist at book open, falling back to streaming if not), else stream
- [x] Download state badges in library + Download / Cancel / Remove in the
      book detail overflow menu (`Track.localUri` is schema v6; both cached
      columns are carried across syncs)
- [x] Mid-session reconnect — **done (2026-08-15, ADR-013).**
      `ResolvingDataSource` rewrites every `/library/parts/` request to the
      current `chosenServerUri`; a network-class player error triggers one
      single-flight re-race and resumes in place.

**Milestone 5 — Remaining player polish.**

- [ ] **Chapter compatibility — make ticks work for every book shape.** Today
      ticks come from track boundaries only, which covers multi-file books and
      leaves single-file books (one big MP3, or an M4B) with none. Goal is
      chapters wherever the data exists, in rough order of payoff:
      1. [x] Ask Plex first — **done (2026-08-14, ADR-011).** Per-track
         metadata with `includeChapters=1` exposes any `Chapter` elements the
         server extracted; cached in the `chapters` table (schema v7), fetched
         lazily by `playBook` when a book has no rows, driving ticks and the
         Chapters sheet with track boundaries as the fallback. The two paths
         below remain for books where Plex itself has no chapter data.
      2. [x] ID3 `CHAP` for MP3 — **done (2026-08-15, ADR-014).** When the
         Plex pass finds zero chapters, a one-off `MetadataRetriever` pass
         reads the files' `ChapterFrame`s (local file when downloaded, else
         the stream) into the same `chapters` table; <2 chapters counts as
         none. `CTOC` ignored — start-time order is enough.
      3. M4B / MP4 `chpl` + the QuickTime chapter text track. media3 parses
         neither; this is the only part that means writing a real parser.
      All paths feed the same `chapters` table and the same tick/sheet UI.
- [x] Android Auto — **built (2026-08-15, ADR-016), not yet verified in a
      car.** `MediaLibraryService` with Continue listening + Library folders;
      picking a book resolves tracks + resume point service-side. Check on
      the real head unit: does tapping a book play it from the right spot,
      and does artwork render.
- [ ] Listening stats (needs a local play-time log — the only part of the old
      "recents / finished / stats" line still outstanding)

**Parking lot.** Bookmarks with notes, skip silence.

## Shipped (2026-08-12) — the UX batch

Home: "Recently played" shelf (5, structurally excluding the Continue
listening book) plus a `RECENTLY_PLAYED` view-all screen; time remaining
(`formatRemaining`) on the cards and in the mini player; a "Finished" shelf;
"Up next" from the next unstarted book in the current book's collection.
Player: book-level scrub bar with chapter ticks at track boundaries;
rewind-on-resume (off / fixed / smart, smart = pause ÷ 10 capped at 60s, 10s
deadband); per-book speed memory; "end of chapter" sleep option.
Library/detail: mark finished / unplayed, All / In progress / Not started /
Finished filter chips, tappable author. Plus a "Resume" launcher shortcut.

Schema went 3 → 5: `playback_positions.finished` (ADR-008) and
`book_collection_cross_ref.ordinal`, both additive migrations.

## Known deferred issues (deliberate, from the review passes)

- ~~"Mark as unplayed" timeline sweep~~ — fixed 2026-08-15 (ADR-015): real
  `/:/unscrobble` drained by the outbox via an `unplayedPending` tombstone.
- ~~`EffectsState.bandInfo` stale after service release~~ — fixed 2026-08-15:
  `AudioEffects.release()` clears it.
- Per-book speed keys in `PlayerPrefs` are never pruned, so a removed book
  leaves its key behind.
- A book in several collections answers "Up next" from whichever peer list
  comes first; since 2026-08-15 that only matters as the *last* rung of
  `nextUpNext` — title numbering (SeriesOrder) answers first.
- `onDestroy`'s ledger write is async — a hard kill immediately after can
  drop it. Bounded by the 10s tick and the pause write; the alternative is
  `runBlocking` on the main thread, which trades a rare loss for an ANR.
- Effect setters are silently dropped if the `MediaController` isn't
  connected. Unreachable today (the controller connects at NavHost creation);
  matters only if the EQ sheet becomes reachable from Settings.
- `AudioEffects.setBand` doesn't re-baseline off an active device preset —
  only reachable via prefs written by an older build.
- `LibraryViewModel.rows()` runs one Room query per in-progress book on every
  emission. Bounded by books-with-a-position; a JOIN would remove it.
- Per-row play state in `ProgressSyncWorker` (cosmetic on the Plex dashboard).
- No Android-dependent test harness (Robolectric/fakes). Add when a
  regression actually bites; the pure logic is unit-tested (94 tests at v1.4).
- Full `lint` exits non-zero on known pre-existing issues (37 errors at v1.4):
  `WrongConstant` from media3's incomplete `SessionResult`/`LibraryResult`
  IntDefs, `ProduceStateDoesNotAssignValue` where lint can't see through a
  nested `let`/`collect`, `UnsafeOptInUsageError` in `Id3Chapters.kt`, and
  `MissingIntentFilterForMediaSearch` (Auto voice search). Lint is not a gate;
  `lintVitalRelease` (run by `assembleRelease`) passes.

## If this ever becomes a release build

Signing is settled: the promoted debug key signs debug and release on every
machine (ADR-012, ADR-017). What remains is `isMinifyEnabled = true` on the
release build type; R8 will strip the unused `material-icons-extended` glyphs,
which is most of the current ~66 MB APK.

## Making updates less janky — done (2026-10-03, ADR-018)

Superseded by the Brasco App Store. The keystore and `versionCode`
prerequisites were met in v1.3 (ADR-012), signing now works on every machine
(ADR-017), and Yarn's in-app checker pulls from the store instead of GitHub
releases. Android still shows its own install confirmation, so the ceiling
remains "check → download → tap Install", never a silent overnight update.
