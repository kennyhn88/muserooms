# MuseRooms

[日本語](ja/README.md)

MuseRooms is an app that turns a smart speaker with a screen into a Muse smart display. Say "Hey Muse" or tap the screen, and you can talk to [Muse](https://muse.ai/) hands-free. On the standby screen, Muse is in a room. The conversation shows as captions.

| | |
| --- | --- |
| ![Standby screen with the avatar's room](images/home.jpg) | ![Now-playing card for music from a phone](images/music.jpg) |
| Standby screen: the avatar's room and the clock | Playing music from a phone. The avatar switches to a music video |
| ![A conversation with captions](images/call.jpg) | ![The last conversation beside Muse](images/talk.jpg) |
| A conversation. What is said shows as captions | The last conversation. Tap it to talk |
| ![iPhone notifications over the clock](images/notices.jpg) | ![An incoming call on the iPhone](images/incoming-call.jpg) |
| The iPhone's notifications, with the app's icon | An incoming call on the iPhone, beside Muse |

The time, track, conversation, notifications and caller on these screens are samples.

## Devices

The app's minimum is Android 10 (API 29). This branch includes a Simplified Chinese interface and targets Huawei Xiaojingling at 2000×1200 in landscape. MuseRooms reads the screen size Android reports; set the display mode in the device's system settings, because the app does not change it. The original fork was tested on an Echo Show 5, 1st generation, running LineageOS 18.1; the upstream repository targets the 2nd generation. This repository does not cover how to unlock the Echo Show.

## Install

We recommend installing the signed APK from [GitHub Releases](https://github.com/kennyhn88/muserooms/releases).

1. Download `muse-rooms-vX.Y.Z.apk` and `SHA256SUMS`, and check the file with `shasum -a 256 -c SHA256SUMS`.
2. Install it with `adb install -r -g muse-rooms-vX.Y.Z.apk`.
3. Follow the steps on the screen. Register your SDK token (made at [gadgets.muse.ai](https://gadgets.muse.ai/settings/sdk-tokens)), and pair with the Muse app on your phone.

[install.md](install.md) has the full steps, updating, and the certificate that signs releases. To make the device a machine only for Muse, see [kiosk.md](kiosk.md).

## Features

| Feature | What it does |
| --- | --- |
| [The avatar's room](rooms.md) | Shows your avatar in a room on the standby screen. Muse makes and changes it with you. |
| [Widgets](widgets.md) and [notices](notices.md) | Small panels that Muse makes and shows on the standby screen. You can also use them for a news summary every morning. |
| [Music over Bluetooth](bluetooth-music.md) | Shows music from your phone on a now-playing card. Muse can play, pause and skip tracks. |
| [Quick actions](quick-actions.md) | Say a short phrase after "Hey Muse", such as "next track" or "volume down", and it acts without opening a conversation. |
| [Talk only while the device you set is connected](phone-gate.md) | You can allow conversations only while the device you set is connected over Bluetooth. |
| [Kiosk](kiosk.md) | Hides the system bars and puts the settings on one screen. The screen sleeps after a while with no use. |

## Documents

For people who use it:

| Document | Contents |
| --- | --- |
| [install.md](install.md) | Installing the APK, pairing, updating |
| [whats-new.md](whats-new.md) | What changed in each version, for people who use it |
| [user-guide.md](user-guide.md) | How to talk to Muse, the room, widgets, music, settings |
| [rooms.md](rooms.md) | Having Muse make its room: steps, example pictures, videos |
| [kiosk.md](kiosk.md) | Making the device a dedicated machine |
| [security.md](security.md) | What is sent, what is stored, known weak points |
| [top-button.md](top-button.md) | The top button |
| [phone-gate.md](phone-gate.md) | Talk only while the device you set is connected |
| [bluetooth-music.md](bluetooth-music.md) | Music over Bluetooth |
| [quick-actions.md](quick-actions.md) | Quick actions |
| [widgets.md](widgets.md), [notices.md](notices.md) | Widgets and notices |

For developers:

| Document | Contents |
| --- | --- |
| [development.md](development.md) | Building, folder layout, debug commands, making a release |
| [CHANGELOG.md](../CHANGELOG.md) | Changes in each release |
| [fork-changes.md](fork-changes.md) | List of changes from the upstream repository |
| [sdk.md](sdk.md) | How the SDK is brought in and how to update it |
| [muse-sdk-gaps.md](muse-sdk-gaps.md) | Where the app differs from the official SDK |
| [AGENTS.md](../AGENTS.md) | Rules for working in this repository |

This repository is a fork of [nuitsjp/echo-muse](https://github.com/nuitsjp/echo-muse), which targets the 2nd generation (`cronos`). See also the upstream repository's site, [echo-muse.dev](https://echo-muse.dev/). To connect to Muse, the app uses [muserooms/muse-gadget-android](https://github.com/muserooms/muse-gadget-android), a fork of Meta's [Muse Gadget SDK](https://github.com/meta/muse-gadget-sdk).

## Notes

The app does not send crash reports.

## License

[MIT](../LICENSE). It also includes code from the upstream repository [nuitsjp/echo-muse](https://github.com/nuitsjp/echo-muse) (MIT) and the Gradle Wrapper (Apache-2.0). Muse and its name, icon, voice, avatar and sounds belong to Meta. Meta did not make or endorse this app. The Muse logo and the connect and disconnect sounds included in this repository are copyrighted works of Meta Platforms, Inc., and are not under the MIT License. See [third-party-notices.md](third-party-notices.md) for details.
