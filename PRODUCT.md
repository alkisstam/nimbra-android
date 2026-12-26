# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

Primary: people leaving the Gmail or Outlook app because they want their mail kept on their phone, with no extra server between them and their provider. They still expect the everyday jobs to work: read, reply, clear, snooze and find mail, often across several accounts.

## Product Purpose

A native email app for Android phones, tablets and foldables, and the companion to Nimbra for Mac and Nimbra for iOS. It exists to give people fast mail without bloat, and without handing that mail to another company.

Success metrics are undecided.

## Positioning

"Blazing fast mail. No bloat." Nimbra talks straight to the user's mail provider, with no server of its own in between. The app is free software under GPL-3.0 or later, and runs the same mail engine as the Mac and iOS apps.

## Operating Context

- Works with Gmail and Google Workspace, Outlook.com and Microsoft 365, IMAP and SMTP, and JMAP accounts, several at once.
- Runs on Android 14 or newer. Tablets show sidebar, list and thread side by side; foldables use two columns across the hinge; keyboard shortcuts are supported.
- Speaks 25 languages, so copy length varies.
- Status is early. It is not on Google Play; people build it themselves.
- Bug fixes are welcome. Features, settings, gestures and restyles need a discussion first (`CONTRIBUTING.md`).

## Capabilities and Constraints

- Core workflows: split inbox, threads, Done, Snooze, reminders, Send later, search, labels, blocking, notifications, spaces, themes and backup. `README.md` holds the full feature list.
- **iOS parity is binding.** Same features, copy and look as the iOS app and its Figma frames. Only system pieces are Android's: Material sheets, predictive back, system bars and keyboard. Where generic Material guidance conflicts with this, parity wins.
- New mail arrives while the app is open, and every 15 minutes in the background. Instant new mail is opt-in and does not cover accounts signed in with Google. Push while closed does not exist yet.
- Email HTML is untrusted: no scripts, and remote images only when the user allows them.
- Secrets stay in the Keystore-sealed store, and mail in the engine's encrypted store. Neither enters a backup.
- No accounts, servers or sync of Nimbra's own, no AI features in the base app, and no third-party packages or new network calls without a discussion.
- Every setting a user can change travels in the backup.
- Terminology: Done, Snooze, Split inbox, All inboxes, Spaces, Inbox zero, Instant new mail.

## Brand Commitments

- Name: Nimbra. Line: "Blazing fast mail. No bloat."
- Figma is the design source: https://www.figma.com/design/s6tsR2l2X4MKmoA1dNlm4I/Nimbra?node-id=7409-376
- Icons are the Figma kit's Lucide glyphs, never Material icons in their place.
- Existing theme colors, text styles and building blocks in `design/` are used before any new value.
- User-visible copy lives in `res/values/strings.xml` and has no em dashes.

## Evidence on Hand

- Showcase image: `.github/assets/showcase.png`. App icons: `.github/assets/icon-light.png` and `.github/assets/icon-dark.png`.
- Sample mail in the debug build, the only mail allowed in public screenshots: `adb shell am start -n com.riangle.nimbra/.MainActivity --ez signedIn true`
- No testimonials, user numbers, press or speed benchmarks were found in the repo. Do not invent them.

## Product Principles

1. **Mail stays between the user and their provider.** No feature may add a Nimbra server to that path.
2. **Speed is a feature.** Nothing adds work to launch or the main thread without a very good reason.
3. **Small on purpose.** Leave out what users did not ask for, and prefer the change that removes code.
4. **One Nimbra.** A feature works here the way it works on iOS.
5. **Be plain about limits.** Say what is sent, what is delayed and what is not supported yet.

## Accessibility & Inclusion

The rules in `CONTRIBUTING.md` apply; no formal standard such as WCAG has been adopted.

- Every icon-only control has a content description, and rows read as one element.
- Selection is a state as well as a color.
- Text is in sp and is checked at the largest font sizes, in light and dark.
- State changes animate and respect the system's animation setting.
