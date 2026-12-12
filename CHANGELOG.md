# Nimbra for Android changelog

What changes in the Android app. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/). The mail engine has its own, in [nimbra-core](https://github.com/nimbra-mail/core/blob/main/CHANGELOG.md).

## [Unreleased]

### New
- **Nimbra for Android begins.** A Kotlin and Jetpack Compose app on the same mail engine as the Mac and iOS apps (nimbra-core, through its Kotlin bindings): Welcome with Google and Microsoft sign-in in a Custom Tab, the Inbox with Gmail's split inbox and its unread counts, and threads with each message. Sign-ins are sealed by the Android Keystore, mail stays in the engine's encrypted store, and nothing goes to a backup. A debug build opens on sample mail with `--ez signedIn true`.
- **Anonymous usage counts**, as on the Mac and iOS: each time Nimbra opens, a release build sends one count to PostHog (EU) with the app version, `os: android` and the Android version, and whether it is the first open today. No ID that lasts, no address, nothing about your accounts or mail; never from debug builds. The README's Telemetry section shows the whole event.
