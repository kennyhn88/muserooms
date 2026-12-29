# MuseRooms

[日本語](docs/ja/README.md)

MuseRooms turns a smart speaker with a screen into a Muse smart display. Say "Hey Muse" or tap the screen to talk to [Muse](https://muse.ai/) hands-free. Muse lives in a room on the standby screen, and the conversation shows as captions.

| | |
| --- | --- |
| ![Standby screen with the avatar's room](docs/images/home.jpg) | ![Now-playing card for music from a phone](docs/images/music.jpg) |
| Standby: the avatar's room and the clock | Music from your phone, with the avatar's music clip |
| ![A conversation with captions](docs/images/call.jpg) | ![The last conversation beside Muse](docs/images/talk.jpg) |
| A conversation with live captions | The last conversation; tap to talk |
| ![iPhone notifications over the clock](docs/images/notices.jpg) | ![An incoming call on the iPhone](docs/images/incoming-call.jpg) |
| The iPhone's notifications, with the app's icon | An incoming call on the iPhone, beside Muse |

The time, track, conversation, notifications and caller in these screenshots are samples.

## Install it on an Echo Show

**If you have an Echo Show 5, start with [muserooms/echo](https://github.com/muserooms/echo).** It guides you from an Echo Show as you buy it to talking with Muse: which models work, installing LineageOS, installing MuseRooms, pairing, and making it a machine only for Muse (a kiosk).

| What you want to do | Page |
| --- | --- |
| Set up an Echo Show for the first time | [Set it up for the first time](https://github.com/muserooms/echo/blob/main/docs/setup.md) |
| Make it a machine only for Muse | [Make it a kiosk](https://github.com/muserooms/echo/blob/main/docs/kiosk.md) |
| Move to a new version | [Update](https://github.com/muserooms/echo/blob/main/docs/update.md) |

If the device already runs Android 10 or later and you only need the app, get the signed APK from [GitHub Releases](https://github.com/kennyhn88/muserooms/releases) and follow [docs/install.md](docs/install.md). This branch includes a Simplified Chinese interface and targets Huawei Xiaojingling at 2000×1200 in landscape. MuseRooms reads the screen size Android reports; set the display mode in the device's system settings, because the app does not change it.

## What it does

| Feature | What it does |
| --- | --- |
| [The avatar's room](docs/rooms.md) | The standby screen shows your avatar in a room that Muse makes and changes with you. |
| [Widgets](docs/widgets.md) and [notices](docs/notices.md) | Small panels that Muse makes for the standby screen, such as a morning news summary. |
| [Bluetooth music](docs/bluetooth-music.md) | Music from your phone shows on a now-playing card; Muse can play, pause and skip. |
| [Quick actions](docs/quick-actions.md) | "Hey Muse" and a short request ("next song", "volume down") runs on the device without opening a conversation. |
| [Talk only while your phone is connected](docs/phone-gate.md) | An optional switch: calls start only while the device you set is connected over Bluetooth. An iPhone's incoming calls and notifications show on the screen. |
| [Kiosk](docs/kiosk.md) ([set it up](https://github.com/muserooms/echo/blob/main/docs/kiosk.md)) | No system bars, all settings on one screen, sleep after idle time. |

After you update the app or change the settings, or when Muse does not seem to know a feature or remembers it wrongly, ask it to "check what MuseRooms can do" first (「MuseRoomsの機能を確認して」). Muse then reads the device's guides again, and its answers match the device as it is now.

## Documents

For people who use it:

| Document | Contents |
| --- | --- |
| [docs/install.md](docs/install.md) | Installing the APK, pairing, updating |
| [docs/whats-new.md](docs/whats-new.md) | What changed in each version, for people who use it |
| [docs/user-guide.md](docs/user-guide.md) | Talking, the room, widgets, music, settings |
| [docs/rooms.md](docs/rooms.md) | Having Muse make its room: steps, example pictures, videos |
| [docs/kiosk.md](docs/kiosk.md) | What the app does as a kiosk, and stopping it |
| [docs/security.md](docs/security.md) | What is sent, what is stored, known gaps |

For developers:

| Document | Contents |
| --- | --- |
| [docs/development.md](docs/development.md) | Building, the repository layout, debug commands, releases |
| [CHANGELOG.md](CHANGELOG.md) | Changes, by release |
| [docs/fork-changes.md](docs/fork-changes.md) | Every change from [nuitsjp/echo-muse](https://github.com/nuitsjp/echo-muse) |
| [AGENTS.md](AGENTS.md) | Rules for working on this repository |

This repository is a fork of [nuitsjp/echo-muse](https://github.com/nuitsjp/echo-muse), which targets the 2nd generation (`cronos`); see also [echo-muse.dev](https://echo-muse.dev/en/). The Muse connection uses [muserooms/muse-gadget-android](https://github.com/muserooms/muse-gadget-android), a fork of Meta's [Muse Gadget SDK](https://github.com/meta/muse-gadget-sdk).

## Notes

The app does not send crash reports.

## License

[MIT](LICENSE). The repository also contains code from [nuitsjp/echo-muse](https://github.com/nuitsjp/echo-muse) (MIT) and the Gradle Wrapper (Apache-2.0). Muse and its name, icon, voice, avatar and sounds belong to Meta; this app is not made or endorsed by Meta. The Muse logo and the connect and disconnect sounds included in this repository are copyrighted works of Meta Platforms, Inc., and are not under the MIT License. See [docs/third-party-notices.md](docs/third-party-notices.md).
