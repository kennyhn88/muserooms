# AGENTS.md

Rules for anyone (people or coding agents) changing this repository.

## What this is

The MuseRooms Android app, for an Echo Show 5 1st generation (`checkers`) on LineageOS 18.1, used as a
kiosk. A fork of nuitsjp/echo-muse.

- `main` is the working branch. `upstream` mirrors nuitsjp's `main`; never commit to it.
- The Muse Gadget SDK is muserooms/muse-gadget-android, taken from JitPack at the version `museGadget` in
  `gradle/libs.versions.toml`. Change the SDK in its own repository, tag it, then bump that version
  here (see `docs/ja/sdk.md`). Do not vendor or submodule it. Bumping it also means writing its
  SHA-256 into `gradle/verification-metadata.xml` (`--write-verification-metadata sha256`).

## Public repository

This repository is public.

- Never commit tokens (`mgst_…`, access or refresh tokens), Wi-Fi names or passwords, device serial
  numbers, local IP addresses, or e-mail addresses. Check the diff for these before every commit.
- The Muse logo (`res/drawable/ic_wave.png`), the app icon made from a picture of Jolly that Muse
  made (`res/drawable-nodpi/ic_launcher_foreground.webp`), and the earcon sounds
  (`res/raw/earcon_*.wav`) are Meta's copyrighted works. They are committed with that stated in
  `README.md` and `docs/third-party-notices.md`; keep the notice whenever they change. Add no other
  Meta files. `app/src/debug/` holds local settings only and is listed in `.git/info/exclude`.

## Behaviour rules

- Follow the official Muse Gadget SDK where the app has no reason to differ. Record each difference
  and its reason in `docs/ja/muse-sdk-gaps.md`.
- Crash reports are not sent by default.
- Muse's room videos: use the generated video as it is. Do not cut the character out and composite it
  onto a background.

## The device

The owner uses the Echo Show while you work. Before `adb install`, a restart, or anything that
touches the screen, check the last `MuseRoomsChat: call` line in logcat and go ahead only if it is an
end event (`user_hangup`, `idle_timeout`, `end_word`, `quick_action`, `remote_stop`, `remote_end`, `overall_timeout`,
`failed`, `timeout`). An empty log is not a pass: take a screenshot first.

- Never flash TEE1, LK or the Preloader.
- The owner enters Wi-Fi passwords, creates SDK tokens and pairs with the Muse phone app.
- If a step on the device fails, report the state and stop. Do not keep retrying.

## Documents

- Every document has an English and a Japanese version. `README.md` and the English documents in
  `docs/` (`docs/README.md` and the rest) are English; the Japanese ones live in `docs/ja/` under the
  same file names, with `docs/ja/README.md` as the Japanese README. Each English document links to
  its Japanese version under the title. Change both languages in the same commit.
  (`docs/muse-protocol-scope.md` is an English document from the original repository.)
- The two READMEs stay short: what it is, screenshots, devices, installing the release APK, and links.
  Details go to documents for people who use it (`install.md`, `user-guide.md`, `kiosk.md`, the topic
  pages) and for developers (`development.md`, `sdk.md`, `fork-changes.md`). Recommend the release APK
  to people who only use it.
- Write Japanese plainly, for people: short sentences, who does what. Say "バージョン", not "版", and
  "アドバタイズ" for BLE advertising, not "広告"; 「フィンガープリント」 for a key or certificate fingerprint, not 「指紋」. Write 「リポジトリ」, 「フォーク」 and 「フォーク元」 (not repo, fork, 本家),
  use です・ます調, and put no half-width space between Japanese and English words or inline code
  (「BLEで」, 「`GadgetService`が」). Use the technical term a developer expects (接続, 再接続, 応答 …).
- `docs/whats-new.md` and `docs/ja/whats-new.md` tell the people who use the app what changed, and are shown in the
  app, to Muse and in the releases. Add a line under "Next version" / 「次のバージョン」 in both for a change they
  notice: one plain sentence on what they can do or see now, without technical words, commands or causes. When Muse does it
  with a command, name that in a comment at the end of the line in both (`<!-- phone.calls -->`): people do not see it,
  Muse gets it with `muserooms.history`. What works only on an Echo Show set up to take calls is a comment as a whole
  (`<!-- in development: text | phone.call -->`): only Muse gets it, and only there. It stays under "Next version" until it is finished. The rest goes only to `CHANGELOG.md`.
- Keep the documents true to the code. A change that alters behaviour, a setting, a command, a
  script, a default or a version updates every document that describes it in the same commit:
  `README.md` and `docs/ja/README.md`, `docs/ja/user-guide.md`, `docs/ja/install.md`, `docs/ja/kiosk.md`,
  `docs/ja/development.md`, `docs/ja/security.md`, the topic page in `docs/ja/`, and `CHANGELOG.md`. Before committing, search the documents for the old wording
  (`grep -rn`) and fix every hit, in `docs/` and `docs/ja/`. When you find a document that no longer matches
  the code, fix it even if your change did not cause it.

## Cards on the room

- Every card that sits over the room (widgets, the now-playing card, the talk card, the call's card,
  and any card added later) has frosted glass behind it: build it with `frosted(radius, tint)` in
  `ui/MainActivity.kt`, which blurs the part of the scene behind the card. The talk card and the
  call's card share one window (`cardGlass`), so a call started from the talk card keeps it. Do not give a card a flat
  fill instead. Widget pages are told to keep their own background transparent or lightly tinted.

## Setup screens

- The setup is a short series of screens (`renderSetup` in `ui/MainActivity.kt`). When a change adds
  something the owner must set up, add a numbered screen, give it the next number in
  `SETUP_STEP_SINCE`, and raise `SETUP_VERSION`. Devices set up before then see only the new screen,
  once, after the update. Keep each screen to a title, one or two lines, and at most three steps.

## Code and commits

- Code, comments and commit messages are in English. On-screen text has English, Japanese
  (`res/values-ja/`) and Simplified Chinese (`res/values-zh-rCN/`), changed together, in the standard wording of an app (アクセス, 送信, 確認, 削除). How to write
  them is under "Languages" in `docs/development.md`; lint fails on a missing or mismatched text.
- Add or update unit tests with each change. Run before committing:

  ```sh
  ./gradlew :app:testDebugUnitTest :app:assembleDebug
  ```

- Push with the GitHub CLI's credentials (a plain `git push` waits for a password):

  ```sh
  git -c credential.helper= -c 'credential.helper=!gh auth git-credential' push origin main
  ```

## GitHub Actions and Dependabot

- `.github/workflows/ci.yml` builds, tests and lints on every push to `main` and every pull request.
- `.github/workflows/release.yml` runs on a `vX.Y.Z` tag: it checks that `versionName` and a
  `## [X.Y.Z]` section of CHANGELOG.md match the tag, builds the release APK signed with the key in
  the `RELEASE_KEYSTORE_BASE64` and `RELEASE_KEY_PASSWORD` secrets, and publishes a GitHub Release.
  To release: raise `versionCode` and `versionName`, move Unreleased into a dated section, name the
  next version in both `whats-new.md`, commit,
  then push the tag. The key is never committed.
- Workflows name actions by major version only (`actions/checkout@v7`). The commit each one runs is
  pinned in `.github/workflows/actions.lock`. After changing any `uses:` line, run
  `gh actions-lock --no-narrow` (extension `github/gh-actions-lock`) and commit the lockfile with it.
  `--no-narrow` keeps the major-version tags; without it the tool rewrites them to full versions.
- To move to a newer commit of the same major version, run `gh actions-lock --no-narrow --relock`.
- GitHub Actions itself checks the locked commits when a job starts; there is no separate verify workflow.
- Dependabot (`.github/dependabot.yml`) opens weekly grouped pull requests for actions and Gradle
  dependencies, and updates the lockfile in the same pull request. It leaves the SDK alone (its hashes are
  updated by hand).
