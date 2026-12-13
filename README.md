# Seca — Experimental Fork

```text
     .------.
    | .----. |     S E C A
    | |    | |
    | |    | |     Contacts, Phone and Messages
    | |    | |     for Android
    | '----' |
    |   ()   |     no account, no server, no Google.
     '------'
```

*Three apps that mind their own business.*

<div align="center">

[![Release](https://img.shields.io/github/v/release/saneclacibos19/Seca?label=release&color=2b4c6f)](https://github.com/saneclacibos19/Seca/releases/latest)
[![Upstream F-Droid](https://img.shields.io/f-droid/v/com.seca.contacts?label=upstream%20F-Droid&color=4a90a4)](https://f-droid.org/packages/com.seca.contacts/)
[![Android](https://img.shields.io/badge/android-12%2B-3f7f6f)](#-which-phone)
[![Status](https://img.shields.io/badge/status-experimental-orange)](#experimental-fork)
[![License](https://img.shields.io/badge/license-GPL--3.0--or--later-4a90a4)](LICENSE)
[![Google](https://img.shields.io/badge/google-none-5a6b7c)](#-what-stays-on-the-phone)

</div>

---

## Experimental fork

> [!WARNING]
> This is an unofficial experimental fork of [Seca by arditore](https://github.com/arditore/Seca), intended for testing and development. It is not an official Seca release. Stability, reliability and compatibility are not guaranteed. Bugs, crashes, regressions and data loss are possible. Back up your data before installing. Do not rely on these builds as your only means of calling or messaging.

This fork explores changes to the appearance, theme system and shared behaviour of Seca Contacts, Phone and Messages. Changes need further testing on real devices. Feedback and reproducible bug reports are welcome.

All credit for the original project goes to its upstream author and contributors. For the official project, visit [arditore/Seca](https://github.com/arditore/Seca).

## Changes in this fork

The following changes are described in [v0.1.0-beta16](https://github.com/saneclacibos19/Seca/releases/tag/v0.1.0-beta16). They are experimental and have not been independently verified here.

- Five-colour themes with individual colour controls and a colour picker.
- Up to six custom themes alongside four built-in palettes, with deletion confirmation.
- Twenty-four launcher icon colour options and theme-aware launch screens.
- Consistent accent colours across Contacts, Phone and Messages, with secondary and tertiary colours used independently.
- Exact selected accent colours and contrast-aware text.
- Shared launcher icon colour updates across all three apps.
- Consistent avatar shapes in notifications, including messages and missed calls.
- Scrollable palette selector.
- Fixes for theme application and removal crashes, older saved themes, missing launcher entries and a German translation placeholder.
- String completeness and placeholder checks reported for all nine supported languages.

## О форке (RU)

Это неофициальный экспериментальный форк оригинального проекта [Seca](https://github.com/arditore/Seca). Он создан для тестирования изменений и дальнейших экспериментов, прежде всего с оформлением приложений.

**Стабильность не гарантируется.** Возможны ошибки, вылеты, регрессии, проблемы совместимости и потеря данных. Перед установкой сделайте резервную копию. Не рекомендуется использовать тестовые сборки как единственное средство связи.

Основные изменения: переработанная система тем из пяти цветов, до шести пользовательских тем, 24 варианта цвета значков, синхронизация оформления между тремя приложениями, улучшения отображения аватаров в уведомлениях, исправления ошибок тем и локализации.

Изменения требуют дополнительного тестирования. Сообщения об ошибках и предложения приветствуются. APK подписаны собственным ключом форка и не могут обновлять оригинальные сборки Seca с другой подписью.

[Релизы форка](https://github.com/saneclacibos19/Seca/releases) · [Оригинальный проект](https://github.com/arditore/Seca) · [Сообщить об ошибке](https://github.com/saneclacibos19/Seca/issues)

## About Seca

Seca is an address book, a dialer and a messaging app for Android, designed to work together with Material 3 Expressive styling, shared coloured profiles and a suite backup. The original project is designed without accounts, a developer-operated server or Google dependencies.

The following feature descriptions and screenshots are inherited from upstream and may not fully reflect the current experimental builds. Privacy and security properties have not been independently audited for this fork.

## 📱 The three apps

<table>
<tr>
<td width="33%" valign="top" align="center">
<img src="apps/contacts/fastlane/metadata/android/en-US/images/icon.png" width="64"><br>
<b>Seca Contacts</b><br>
<sub>the address book</sub>
</td>
<td width="33%" valign="top" align="center">
<img src="apps/phone/fastlane/metadata/android/en-US/images/icon.png" width="64"><br>
<b>Seca Phone</b><br>
<sub>calls</sub>
</td>
<td width="33%" valign="top" align="center">
<img src="apps/messages/fastlane/metadata/android/en-US/images/icon.png" width="64"><br>
<b>Seca Messages</b><br>
<sub>texts, pictures, Seca Link</sub>
</td>
</tr>
<tr>
<td valign="top"><img src="docs/screenshots/contacts-home.png"></td>
<td valign="top"><img src="docs/screenshots/phone-home.png"></td>
<td valign="top"><img src="docs/screenshots/messages-conversations.png"></td>
</tr>
<tr>
<td valign="top">

Coloured profiles (Family, Work, whatever you make) shared with the other two
apps. Favourites you can arrange by hand, search, duplicate merging, your own
card handed over by QR code, a default number and e-mail per contact, birthdays
that open your calendar, vCard import and export that keeps each contact's
profile, encrypted backup.

</td>
<td valign="top">

A call screen showing the caller's profile, T9 search, the number ranges France
reserves for telemarketing blocked, unknown callers silenced, a profile muted
for a chosen time, a whole contact blocked in one act, a remembered SIM per
contact, declining with a message, several calls deleted at once.

</td>
<td valign="top">

Texts and picture messages, up to four pictures at a time, GIFs that move,
photos you can zoom and keep. Conversations in the colours of the contact's
profile, scheduled messages, verification codes erased after a delay,
advertising filed away, conversations archived or deleted in bulk, encrypted
backup. And, between Seca phones, Seca Link.

</td>
</tr>
</table>

From any of the three, a **suite backup** gathers contacts and profiles, call
history and filtering, texts, conversations and settings into one encrypted
file, to carry to a new phone. Point it at a folder and it writes itself in the
small hours, every day or every week, keeping as many as you ask it to.

## 🖼️ Screens

> *One design, three apps, and you can tell which one you are in.*

| One profile at a time | The dialer | Who called |
|---|---|---|
| <img src="docs/screenshots/contacts-home-family.png" width="240"> | <img src="docs/screenshots/phone-dialer.png" width="240"> | <img src="docs/screenshots/phone-call-detail.png" width="240"> |

| A conversation | Phone, settings | Messages, settings |
|---|---|---|
| <img src="docs/screenshots/messages-conversation.png" width="240"> | <img src="docs/screenshots/phone-settings.png" width="240"> | <img src="docs/screenshots/messages-settings.png" width="240"> |

| Contacts, dark | Phone, dark | Conversations, dark |
|---|---|---|
| <img src="docs/screenshots/contacts-home-dark.png" width="240"> | <img src="docs/screenshots/phone-home-dark.png" width="240"> | <img src="docs/screenshots/messages-conversations-dark.png" width="240"> |

The appearance can be shared across all three apps. This fork expands the original palette system with five-colour themes, custom palettes and launcher icon colours. Other inherited options include avatar shapes, per-contact colours, navigation order and launcher names.

There is a **Pure black** switch as well, for OLED screens: in the dark theme the
backgrounds drop to black, with four steps just out of it so a card still reads
as depth, while accents, text and outlines keep the contrast the palette set.

## 🔒 Privacy design inherited from upstream

> *An address book is not a social network with a worse interface.*

- **No analytics, no crash reporting, no trackers.** None. There is nowhere for
  them to send anything to.
- **Seca Contacts and Seca Phone have no `INTERNET` permission.** This is
  enforced by the system.
- **No Google anything.** Each app checks at build time that no
  `com.google.android.gms`, `com.google.firebase` or `com.google.android.play`
  artifact reaches its runtime: the `verifyReleaseNoProprietaryDependencies`
  task is wired into `check` and fails the build otherwise.
- **Contacts live in Android's own contacts store**, not in a private app database,
  so nothing is locked in and nothing is duplicated.
- **Seca Contacts' profiles can only be read by apps signed with the same key.**
- **Seca Messages uses the Internet only for Seca Link**, and only once Seca
  Link has been turned on. Off, it does not use the network at all.

## 🔗 Seca Link (upstream design)

End-to-end encrypted messaging between Seca phones, with no account and no
developer-operated server.

- The encryption is Signal's: [libsignal](https://github.com/signalapp/libsignal),
  with the post-quantum PQXDH key agreement.
- Encrypted messages travel through public [Nostr](https://nostr.com) relays.
  Each envelope is signed by a throwaway key: a relay sees who receives, when
  and roughly how much. Never who writes, nor what is written.
- Two phones that both have Seca Link find each other on their own, through a
  data SMS a phone without Seca never displays, sent when a conversation opens.
  The conversation then says so and turns encrypted. Scanning each other's code
  in person works too.
- Read receipts, typing, reactions, quoted replies, encrypted photos and voice
  messages, disappearing messages, and a safety number to compare.
- A contact who turns Seca Link off tells your phone at once: the lock goes and
  what you write leaves as an ordinary SMS. One who removes Seca says nothing,
  because nothing runs there any more, so their keys stop being refreshed and
  expire within a day. That ends the conversation the same way.
- A contact's new phone brings a new key. Only your side is told, and the safety
  number is there to compare.
- A Tor option with [Orbot](https://orbot.app): relays no longer see the phone's
  address.
- **Off by default.**

## 🌍 Languages

English, French, Spanish, Polish, German, Turkish, Russian, Simplified Chinese
and Persian, following the phone's own language, or the per-app language
Android 13 offers.
Upstream aims to ship complete translations. Translation quality in the experimental fork still needs testing.

Translations are welcome. The strings are in each app's
`src/main/res/values-<language>/strings.xml`.

## 📲 Install

Download experimental APKs from the [fork's GitHub releases](https://github.com/saneclacibos19/Seca/releases/latest).

| App | APK filename prefix / Obtainium filter | Official upstream F-Droid |
|---|---|---|
| Seca Contacts | `seca-contacts` | [F-Droid](https://f-droid.org/packages/com.seca.contacts/) |
| Seca Phone | `seca-phone` | [F-Droid](https://f-droid.org/packages/com.seca.phone/) |
| Seca Messages | `seca-messages` | [F-Droid](https://f-droid.org/packages/com.seca.messages/) |

> [!IMPORTANT]
> The fork's APKs are signed with its own signing key. They cannot update installations signed by upstream Seca, F-Droid or a debug key. Switching between differently signed builds may require uninstalling the existing apps. Back up your data first. Use all three apps from the same signing source for shared features.

The F-Droid links above point to upstream Seca, not this fork. Reproducibility of this fork's builds has not been independently established.

For Obtainium, add `https://github.com/saneclacibos19/Seca` separately for each app and use the corresponding filename prefix above under **APK selection → Filter links by regex**.

After installing, choose Seca Phone as the Phone app and Seca Messages as the SMS app in Android's default-apps settings if you wish to test them.

## Testing and feedback

Please test theme creation, editing and removal, migration of older themes, icon synchronisation, light and dark modes, notification avatars, translations and ordinary calling and messaging behaviour. Backup and restore should also be checked using non-critical data.

Report fork-specific problems in the [fork's issue tracker](https://github.com/saneclacibos19/Seca/issues). Include the release version, device model, Android version, affected app, reproduction steps and expected versus actual behaviour. Remove personal information from screenshots and logs.

## 📶 Which phone?

Any phone running Android 12 or newer: Samsung, Xiaomi, OnePlus, Fairphone,
Pixel… Seca needs neither Google Play nor Google services, and uses neither when
they are there.

[GrapheneOS](https://grapheneos.org) is **recommended, not required**. Seca keeps
what it handles on the phone whatever the system, but only a system without
Google keeps the rest of the phone as discreet. GrapheneOS also brings things
Seca makes use of: Contact Scopes, a network permission per app, and a hardened
system.

On other phones, Seca Link listens to its relays through its own connection
rather than a push service. Let Seca Messages run in the background when it
asks. Some brands (Xiaomi, Huawei, Oppo, Samsung…) add their own battery or
autostart restrictions on top: [dontkillmyapp.com](https://dontkillmyapp.com)
explains them brand by brand.

## 🚫 What Seca does not do

- **No RCS.** Google keeps its RCS API to a closed list of apps. This is a limitation of the upstream implementation.
- **No Wi-Fi calling as such.** VoWiFi belongs to the system's IMS stack and
  works whatever the dialer; Seca Phone shows its state.
- **No group conversations over MMS, yet.** A group text arrives and is readable,
  but the thread is named after whoever wrote last and a reply goes to them
  rather than to everyone. Upstream tracking:
  [issue #48](https://github.com/arditore/Seca/issues/48).
- **No profiles backed by address books, yet.** Profiles are assigned by hand;
  deriving them from the DAVx⁵ account a contact syncs from is
  [issue #44](https://github.com/arditore/Seca/issues/44).
- **No GIF button on the keyboard, yet.** A GIF picked from the gallery sends,
  and one that arrives plays, but the keyboard's own GIF key is not listened
  for: [issue #54](https://github.com/arditore/Seca/issues/54).

## 🧱 Build

Requirements: JDK 17 and the Android SDK (platform `android-37`, build-tools
36.0.0). The Seca Link tests also need a JDK 25, which Gradle finds by itself.

```sh
./gradlew :apps:contacts:assembleDebug :apps:phone:assembleDebug :apps:messages:assembleDebug
./gradlew test
./gradlew check
```

To draw the main screens with made-up data, which is where the screenshots in
this README and in the F-Droid listings come from:

```sh
SECA_SCREENSHOTS=build/captures SECA_SCREENSHOTS_LANGUAGE=en-rUS \
  ./gradlew testDebugUnitTest --tests "*ScreenshotsTest"
```

`SECA_SCREENSHOTS_LANGUAGE` takes an Android qualifier (`en-rUS`, `fr-rFR`,
`es-rES`, `tr-rTR`) and draws every screen in that language, words and dates alike. Each
listing's images are generated this way, one language at a time.

## Upstream and credits

This repository is a fork of [arditore/Seca](https://github.com/arditore/Seca). The original design, applications, documentation and inherited features are credited to the upstream author and contributors. This fork is maintained separately and is not endorsed by upstream unless explicitly stated by its maintainers.

## 📜 License

[GPL-3.0-or-later](LICENSE), except Seca Messages.

Seca Messages is [AGPL-3.0-or-later](apps/messages/LICENSE). It links libsignal,
which Signal publishes under the AGPL, and the AGPL asks the whole work to be
offered under its own terms. Seca Contacts, Seca Phone and every shared module
stay GPL-3.0-or-later.
