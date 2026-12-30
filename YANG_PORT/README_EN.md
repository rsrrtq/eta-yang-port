# Eta × Yang 3.3 — Selected Feature Ports (Fork of Official Eta 3.4.4)

> This repository is a **fork** of official [Eta](https://github.com/Mangi-11/Eta). The default branch `yang-port-3.4.4` is based on upstream **v3.4.4** (tag `v3.4.4`, commit `83a25e7`) and adds API 27 compatibility fixes plus selected feature ports from the *Yang modified 3.3.0* patch stack. The latest result is the layer 06 **Feature Self-Check** page.

The repository root is the Eta source tree (buildable as-is); port documentation, patches and acceptance evidence live in [`YANG_PORT/`](.).

- Baseline: official Eta `v3.4.4`, commit `83a25e7` (`io.github.mangi.eta`, minSdk 27, targetSdk/compileSdk 37, Room schema 26), GPL-3.0.
- Latest result (2026-12-30): layer 06 Feature Self-Check implemented, tested, built and accepted on an Android 8.1 / API 27 device.

## Latest result: Feature Self-Check (layer 06)

Entry: **Settings → About → Feature self-check**. Dual UI style (COUI / MIUIX), a *Run check again* action, and actionable items that open the relevant system settings (Root opens *System Enhance*).

20 checks in 3 groups:

- **① Permissions and environment (7)**: overlay, notifications, notification access, accessibility service, background running, usage access, Root.
- **② Data and storage (4)**: database (schema v26 against expected 26, conversation/message counts), crash records, memory auto-compact (hot/cold sizes), shared folders.
- **③ Built-in features confirmed in this package (9)**: tool serialization lock, attach replay deduplication, context compaction, hot/cold memory archive, chat draft persistence, crash recording, metadata-only chunked text reads, corrupt-record tolerance, multi-session concurrency.

Implementation: [FeatureSelfCheckUiState.kt](../app/src/main/kotlin/io/github/mangi/eta/ui/model/FeatureSelfCheckUiState.kt), [FeatureSelfCheckCollector.kt](../app/src/main/kotlin/io/github/mangi/eta/ui/screens/selfcheck/FeatureSelfCheckCollector.kt), [FeatureSelfCheckScreen.kt](../app/src/main/kotlin/io/github/mangi/eta/ui/screens/selfcheck/FeatureSelfCheckScreen.kt); wired into `AppRoute.FeatureSelfCheck`, route titles, the Settings entry and zh-Hans / zh-Hant / en strings.

Not imported: the old recent-session capsule list and static claims for Yang-only features absent from 3.4.4 (automatic backup, usage statistics, virtual screen). Room schema stays at 26 and the build identity is unchanged.

## Other ports in this branch

| Layer | Implementation on Eta 3.4.4 |
| --- | --- |
| 04, 08 | Crash recording subset (`CrashRecorder`, up to 10 records kept 7 days). |
| 05 | Runtime attach replay deduplication and global mutating-tool serialization (`AgentToolGate`). |
| **06** | **Feature Self-Check subset** (latest result). |
| 09, 27–29 | Memory auto-compact switch and hot/cold `MEMORY.md` archive (48 KB threshold, read-only cold archive). |
| 17, 19 | Metadata-only chunked text reads; corrupt transcript becomes a diagnostic empty view without rewriting data. |
| 22–23 | Per-conversation chat draft persistence (startup and backup-reload restore). |
| 26 | Interrupted tool recovery tolerates malformed `toolCallsJson`. |
| 30 | Collapsed runtime capsule long-press / expanded "Open Eta" action. |

The branch also carries API 27 compatibility fixes from earlier work (minSdk 33 → 27, API-level guards, debug acceptance components). The remaining Yang layers (virtual screen, automation, automatic backup, diagnostics, vivo integration) are not imported; see [YANG_PORT_ETA_3.4.4.md](YANG_PORT_ETA_3.4.4.md).

## Verification (2026-12-30)

- Targeted host tests: **13/13 passed** (`FeatureSelfCheckUiStateTest` 7, `AppRouteSerializationTest` 2, `LocaleResourcesTest` 2, `UiStyleThemeAndScreensTest` 2); integration contract tests **4/4 passed**.
- `:app:assembleDebug` succeeded; APK SHA-256 `1B89A3DE79821E869FB8E384D3E54D993BA6B7EDD78290E4AE34B9EC81C1898B`, 35,492,990 bytes.
- Source lock: 1,162 files verified; manifest SHA-256 `4910ADBC238E01278E6F0C0527D2F27C230FF86418EDAC4ABE59B3847D457A47`.
- API 27 device (Meizu Note 8): covered install over retained data; page showed 20 items with 2 pending (accessibility, background); database v26 / 13 conversations / 1,135 messages, 2 crash records, `MEMORY.md` 5.6 KB; refresh, jump to Accessibility settings and back navigation worked; no Eta FATAL in logcat.
- The full Debug suite was not rerun for this port; the 2026-12-22 2 GiB baseline remains 2,175 tests (2,093 passed, 26 failed, 56 skipped). See [baseline-full-suite-20261222/summary.md](baseline-full-suite-20261222/summary.md).

Evidence: [evidence/selfcheck-20261230/](evidence/selfcheck-20261230/) (device serial redacted).

## Repository layout

```text
(repository root)            Official Eta source tree + branch changes (1,162 files)
README.md / README_EN.md     Upstream README with a fork note at top
LICENSE                      GPL-3.0 (inherited from Eta)
YANG_PORT/                   Port overview, records, patches and evidence
  README.md / README_EN.md   This overview
  CREDITS.md                 Sources, references and credits
  RELEASE_NOTES.md           Release notes
  YANG_PORT_ETA_3.4.4.md     Port record and compatibility dispositions
  acceptance-status.md / remaining-issues-20261219.md / integration-inventory-20261219.json / SOURCE_LOCK.json
  patches/                   Diff patch from upstream v3.4.4 with apply instructions
  evidence/selfcheck-20261230/   Test/build logs, device JSON, UI XML dumps, logcat
  evidence/verification/         Source-lock and integration verification scripts
```

## Build

Requires JDK 25 and Android SDK (compileSdk 37, NDK `30.0.16248370`). From the repository root:

```bash
./gradlew :app:assembleDebug
```

Or apply [patches/eta-3.4.4-yang-port.patch](patches/eta-3.4.4-yang-port.patch) to upstream v3.4.4 (see [patches/README.md](patches/README.md)).

## References

- Official Eta — <https://github.com/Mangi-11/Eta> (release `v3.4.4`: <https://github.com/Mangi-11/Eta/releases/tag/v3.4.4>), author 蛮吉 / Mangi-11, GPL-3.0.
- Yang modified 3.3.0 patch pack — 31 layered patches and feature commits, based on the Eta PR #142 feature set (<https://github.com/Mangi-11/Eta/pull/142>); original features were developed on 3.2.0 (`d840f06`) and adapted to 3.3.0 (`9de3a3f`). The old patches are not replayed; selected behavior is re-implemented for 3.4.4.
- Origin session — DeepSeek Harness session `session-79f8e294-60d5-4e9f-adc2-b6c73ab8daf8` (continuing `session-2d66e2c9-8058-4b98-bfe0-1dfd3628a6c2`).

See [CREDITS.md](CREDITS.md) for details. Licensed under GPL-3.0 (root [LICENSE](../LICENSE)).
