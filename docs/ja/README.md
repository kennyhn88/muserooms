# MuseRooms

[English](../../README.md)

MuseRoomsは、画面付きのスマートスピーカーをMuseのスマートディスプレイにするアプリです。「Hey Muse」と言うか画面をタップすると、手を使わずに[Muse](https://muse.ai/)と話せます。待機画面ではMuseが部屋の中にいて、会話は字幕で表示されます。

| | |
| --- | --- |
| ![アバターの部屋が流れる待機画面](images/home.jpg) | ![スマートフォンの音楽の再生カード](images/music.jpg) |
| 待機画面。アバターの部屋と時計 | スマートフォンの音楽を流している画面。アバターは音楽用の動画になります |
| ![字幕が出ている会話の画面](images/call.jpg) | ![Museの横に出る前回の会話](images/talk.jpg) |
| 会話の画面。話した内容が字幕で出ます | 前回の会話。タップすると話せます |
| ![時計の場所に出るiPhoneの通知](images/notices.jpg) | ![iPhoneへの着信](images/incoming-call.jpg) |
| iPhoneの通知。アプリのアイコン付きで出ます | iPhoneへの着信。Museの横に出ます |

画面の時刻、曲、会話の内容、通知、着信の相手は見本です。

## Echo Showに入れる

**Echo Show 5をお持ちなら、[muserooms/echo](https://github.com/muserooms/echo/blob/main/docs/ja/README.md)から始めてください。** 買ってきたままのEcho Showで、Museと話せるようになるまでを順番に説明しています。使える機種、LineageOSの入れ方、MuseRoomsの入れ方、ペアリング、Muse専用の機械（キオスク）にする方法があります。

| したいこと | ページ |
| --- | --- |
| Echo Showをはじめて設定する | [はじめて設定する](https://github.com/muserooms/echo/blob/main/docs/ja/setup.md) |
| Muse専用の機械にする | [キオスクにする](https://github.com/muserooms/echo/blob/main/docs/ja/kiosk.md) |
| 新しいバージョンにする | [アップデートする](https://github.com/muserooms/echo/blob/main/docs/ja/update.md) |

Android 10（API 29）以降が動いていて、アプリだけを入れたいときは、[GitHub Releases](https://github.com/kennyhn88/muserooms/releases)の署名済みAPKを使い、[install.md](install.md)の手順で入れてください。このブランチには簡体字中国語の画面表示があり、Huawei Xiaojinglingの横向き2000×1200画面を対象にしています。MuseRoomsはAndroidが報告する画面サイズを読み取ります。表示モードは端末のシステム設定で指定してください。アプリからは変更しません。

## できること

| 機能 | 内容 |
| --- | --- |
| [アバターの部屋](rooms.md) | 待機画面に、あなたのアバターがいる部屋を表示します。部屋はMuseと一緒に作って変えます。 |
| [ウィジェット](widgets.md)と[お知らせ](notices.md) | Museが作り、待機画面に表示する小さなパネルです。毎朝のニュースのまとめなどにも使えます。 |
| [Bluetoothで流す音楽](bluetooth-music.md) | スマートフォンの音楽を、再生カードに表示します。Museから再生、一時停止、曲送りができます。 |
| [クイックアクション](quick-actions.md) | 「Hey Muse」のあとに「次の曲」「音量下げて」のような短い言葉を言うと、会話を開かずに操作します。 |
| [設定した端末がつながっているときだけ話す](phone-gate.md) | 設定した端末がBluetoothで接続している間だけ、会話を始められるようにできます。iPhoneの着信と通知も画面に表示します。 |
| [キオスク](kiosk.md)（[設定する](https://github.com/muserooms/echo/blob/main/docs/ja/kiosk.md)） | システムバーを消し、設定を1つの画面にまとめます。しばらく操作しないと休みます。 |

アプリをアップデートしたときや設定を変えたとき、Museが機能を知らないようなときや覚え違いをしているようなときは、まず「MuseRoomsの機能を確認して」と頼んでください。Museが端末の説明を読み直すので、今の端末に合った答えになります。

## 文書

使う人向け：

| 文書 | 内容 |
| --- | --- |
| [install.md](install.md) | APKのインストール、ペアリング、アップデート |
| [whats-new.md](whats-new.md) | 使う人に向けた、バージョンごとの更新内容 |
| [user-guide.md](user-guide.md) | 話しかけ方、部屋、ウィジェット、音楽、設定 |
| [rooms.md](rooms.md) | Museに部屋を作ってもらう流れ、例の画像、動画 |
| [kiosk.md](kiosk.md) | キオスクのときのアプリの動きと、止め方 |
| [security.md](security.md) | 送るもの、保存するもの、分かっている弱点 |
| [top-button.md](top-button.md) | 上のボタン |
| [phone-gate.md](phone-gate.md) | 設定した端末がつながっているときだけ話す |
| [bluetooth-music.md](bluetooth-music.md) | Bluetoothで流す音楽 |
| [quick-actions.md](quick-actions.md) | クイックアクション |
| [widgets.md](widgets.md)、[notices.md](notices.md) | ウィジェットとお知らせ |

開発する人向け：

| 文書 | 内容 |
| --- | --- |
| [development.md](development.md) | ビルド、フォルダ構成、デバッグ用のコマンド、リリースの出し方 |
| [CHANGELOG.md](../../CHANGELOG.md) | リリースごとの変更（英語） |
| [fork-changes.md](fork-changes.md) | フォーク元からの変更の一覧 |
| [sdk.md](sdk.md) | SDKの取り込み方と更新の手順 |
| [muse-sdk-gaps.md](muse-sdk-gaps.md) | 公式のSDKと違うところ |
| [AGENTS.md](../../AGENTS.md) | このリポジトリで作業するときの決まり（英語） |

このリポジトリは、第2世代（`cronos`）向けの[nuitsjp/echo-muse](https://github.com/nuitsjp/echo-muse)のフォークです。フォーク元の[echo-muse.dev](https://echo-muse.dev/)も参照してください。Museとの接続には、Metaの[Muse Gadget SDK](https://github.com/meta/muse-gadget-sdk)のフォークである[muserooms/muse-gadget-android](https://github.com/muserooms/muse-gadget-android)を使います。

## 注意

アプリはクラッシュレポートを送りません。

## ライセンス

[MIT](../../LICENSE)です。フォーク元の[nuitsjp/echo-muse](https://github.com/nuitsjp/echo-muse)のコード（MIT）とGradle Wrapper（Apache-2.0）も含みます。Museとその名前、アイコン、声、アバター、音はMetaのものです。このアプリはMetaが作ったものでも、Metaが認めたものでもありません。このリポジトリに含むMuseのロゴと、接続時と切断時の音は、Meta Platforms, Inc.の著作物です。MITライセンスの対象ではありません。詳しくは[third-party-notices.md](../third-party-notices.md)を参照してください。
