# 更新内容

[English](../whats-new.md) · [日本語](../ja/whats-new.md)

MuseRooms面向使用者的更新内容。设置中的“系统 → 更新内容”也会显示这份列表；你也可以问 Muse“有哪些新内容？”或“0.3.4 更新了什么？”。开发者可在 [CHANGELOG.md](../../CHANGELOG.md)（英文）中查看全部变更。

## 下一版本

- Muse 旁边的“上次对话”卡片可以滚动查看。点按卡片仍会开始新对话。
<!-- in development: 你可以在 Echo Show 上接听 iPhone 来电：接听或拒接、静音、挂断，或切换回 iPhone。 -->
<!-- in development: 通话中可以说“Hey Muse”。与 Muse 对话时，电话会保持通话状态，对方不能操作 Muse。“Hey Muse，挂断电话”可以结束通话。 | phone.hang_up -->
<!-- in development: 你可以让 Muse 拨打电话。每次拨号前，屏幕都会请求确认。不能拨打紧急号码。 | phone.call -->
<!-- in development: 你可以通过语音或聊天让 Muse 挂断电话，或拒接来电。 | phone.hang_up -->
<!-- in development: 你可以询问 Muse 关于 iPhone 联系人的信息。只有获得许可后才会发送给 Muse。 | phone.contacts -->
<!-- in development: Echo Show 可以录制通话，并让 Muse 生成摘要。点按通话卡片上的“录音”，或在设置中开启自动录音；通话结束后说“总结刚才的通话”。 | phone.recording, phone.delete_recording, phone.auto_record -->
<!-- in development: 通话卡片会显示对方照片，照片来自 iPhone 联系人。 -->

## 0.3.4 - 2026-12-29

- 设置中新增“更新内容”，可随时查看各版本的变化。 <!-- muserooms.history -->
- 设置中的名称和说明更加清楚。
- 停止音乐时，音量会快速平滑地降低，不再突然中断。 <!-- media.pause -->
- 电话结束后，之前播放的音乐会自动继续。
- 电话结束后，曲名和控制按钮会恢复正常；已停止的音乐也不再显示为正在播放。
- 来自仅在你所在国家或地区的 App Store 上架的应用，其图标也会显示在通知中。
- iPhone 通知和通话历史现在会在设备上加密保存。
- 对话字幕中，你说的话不再跑到 Muse 之前的回答上方。
- 与 Muse 对话时，同一聊天中 Muse 发来的内容会显示在对话里，不再重复弹出通知。
- 说“Hey Muse，显示音乐播放器”可在主屏幕左侧显示播放器。 <!-- widget.show -->
- 与 Muse 对话时也可以让 Muse 显示音乐播放器，并点按播放器控制音乐。 <!-- widget.show -->
- 音乐以 2 倍速等速度播放时，会正确显示暂停按钮和播放位置。
- 屏幕变暗时有电话打来，屏幕会亮起并显示来电信息。
- 你可以询问 Muse 通话历史。只有获得许可后才会发送给 Muse。 <!-- phone.calls -->
- 在手机或平板上，Muse 的声音会从扬声器播放。

## 0.3.3 - 2026-12-28

- 查看过往对话后，回到最新内容时，“最新”按钮会立即消失。

## 0.3.2 - 2026-12-28

- 回看对话时会停在第一行，不再滚进上方的空白区域。
- “最新”按钮的颜色和位置更加清楚。

## 0.3.1 - 2026-12-28

- Muse 来电时，可以用更多方式表达“同意”。

## 0.3.0 - 2026-12-28

- iPhone 来电和通知会显示在屏幕上。 <!-- phone.notifications -->
- Muse 可以给你打电话。回答“好”即可开始对话。 <!-- muserooms.call -->
- 对“Hey Muse”的回应会立即播放提示音。
- 设置按类别分组显示。
- Muse 创建房间所需的尝试次数减少，准备速度更快。 <!-- scene.brief -->

## 0.2.2 - 2026-12-28

- 移动小组件后，内容不再变空白。 <!-- widget.show -->
- 更换房间后，音乐和对话场景会继续播放。

## 0.2.1 - 2026-12-28

- 在明亮或昏暗的房间里，时钟都清晰易读。

## 0.2.0 - 2026-12-28

- 应用更名为 MuseRooms，并换用了新图标。
- 应用可以自动更新；更新时间可在设置中选择。 <!-- muserooms.update -->
- Muse 创建房间前，会在白色房间中等待你。 <!-- display.set_scene -->

## 0.1.2 - 2026-12-28

- 最多可以添加 100 个快捷操作。 <!-- quick.add -->

## 0.1.1 - 2026-12-28

- Muse 的长回复不再被截断。
- 每次对话最长可持续 30 分钟。

## 0.1.0 - 2026-12-27

- 首个版本：支持 Muse 房间、小组件、“Hey Muse”对话和播放手机音乐。 <!-- display.set_scene, widget.save, notice.schedule, media.play, display.open_browser -->
