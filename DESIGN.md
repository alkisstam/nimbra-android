---
name: Nimbra for Android
description: Calm mail on a softly lit backdrop, with frosted glass for what floats and groups.
colors:
  accent: "#6E5CF6"
  accent-dark: "#8B7CFF"
  accent-amber: "#E58A2E"
  accent-amber-dark: "#FFB86B"
  accent-mint: "#1FAF7C"
  accent-mint-dark: "#5EE6B0"
  accent-rose: "#E4528F"
  accent-rose-dark: "#FF7AB6"
  accent-sky: "#2B93E0"
  accent-sky-dark: "#6CC4FF"
  brand-violet: "#8B7CFF"
  brand-orchid: "#C06BE0"
  brand-rose: "#FF7AB6"
  on-accent: "#FFFFFF"
  bg-app: "#E7E3DD"
  bg-app-dark: "#050508"
  bg-list: "#FFFFFF"
  bg-list-dark: "#0E0E14"
  surface-raised: "#FFFFFF"
  surface-raised-dark: "#17171F"
  surface-hover: "#0000000A"
  surface-hover-dark: "#FFFFFF0D"
  surface-glass: "#17161C06"
  surface-glass-dark: "#FFFFFF09"
  surface-card: "#FFFFFF99"
  surface-card-dark: "#FFFFFF12"
  surface-selected: "#6E5CF617"
  surface-selected-dark: "#8B7CFF21"
  border-subtle: "#00000012"
  border-subtle-dark: "#FFFFFF12"
  border-strong: "#0000001F"
  border-strong-dark: "#FFFFFF21"
  text-primary: "#17161C"
  text-primary-dark: "#F5F3EF"
  text-secondary: "#55535E"
  text-secondary-dark: "#B4B2BC"
  text-tertiary: "#6B6974"
  text-tertiary-dark: "#A8A6B0"
  text-faint: "#BCBAC3"
  text-faint-dark: "#4A4955"
  horizon: "#FFFFFF59"
  scrim: "#00000080"
typography:
  display:
    fontFamily: "Instrument Serif"
    fontSize: "64px"
    fontWeight: 400
    lineHeight: "66px"
    letterSpacing: "-0.015em"
  large-title:
    fontFamily: "Instrument Serif"
    fontSize: "36px"
    fontWeight: 400
    lineHeight: "40px"
    letterSpacing: "-0.005em"
  title:
    fontFamily: "Instrument Serif"
    fontSize: "30px"
    fontWeight: 400
    lineHeight: "36px"
    letterSpacing: "-0.005em"
  quote:
    fontFamily: "Instrument Serif"
    fontSize: "20px"
    fontWeight: 400
    lineHeight: "26px"
    letterSpacing: "0em"
  subject:
    fontFamily: "Geist"
    fontSize: "22px"
    fontWeight: 600
    lineHeight: "28px"
    letterSpacing: "0em"
  headline:
    fontFamily: "Geist"
    fontSize: "17px"
    fontWeight: 600
    lineHeight: "22px"
    letterSpacing: "-0.01em"
  body:
    fontFamily: "Geist"
    fontSize: "17px"
    fontWeight: 400
    lineHeight: "24px"
    letterSpacing: "-0.006em"
  body-medium:
    fontFamily: "Geist"
    fontSize: "17px"
    fontWeight: 500
    lineHeight: "24px"
    letterSpacing: "-0.006em"
  reading:
    fontFamily: "Geist"
    fontSize: "17px"
    fontWeight: 400
    lineHeight: "27px"
    letterSpacing: "-0.006em"
  sender:
    fontFamily: "Geist"
    fontSize: "16px"
    fontWeight: 600
    lineHeight: "21px"
    letterSpacing: "-0.008em"
  subhead:
    fontFamily: "Geist"
    fontSize: "15px"
    fontWeight: 400
    lineHeight: "20px"
    letterSpacing: "-0.004em"
  subhead-medium:
    fontFamily: "Geist"
    fontSize: "15px"
    fontWeight: 500
    lineHeight: "20px"
    letterSpacing: "-0.004em"
  footnote:
    fontFamily: "Geist"
    fontSize: "13px"
    fontWeight: 400
    lineHeight: "18px"
    letterSpacing: "-0.002em"
  caption:
    fontFamily: "Geist"
    fontSize: "12px"
    fontWeight: 500
    lineHeight: "16px"
    letterSpacing: "-0.002em"
  tab:
    fontFamily: "Geist"
    fontSize: "10px"
    fontWeight: 500
    lineHeight: "12px"
    letterSpacing: "0em"
  mono:
    fontFamily: "Geist Mono"
    fontSize: "12px"
    fontWeight: 500
    lineHeight: "16px"
    letterSpacing: "0em"
  overline:
    fontFamily: "Geist Mono"
    fontSize: "11px"
    fontWeight: 500
    lineHeight: "14px"
    letterSpacing: "0.08em"
rounded:
  thumbnail: "9px"
  tile: "12px"
  control: "14px"
  row: "16px"
  card: "18px"
  menu: "22px"
  sidebar: "26px"
  full: "9999px"
spacing:
  hairline-gap: "2px"
  label-gap: "4px"
  inline-gap: "6px"
  chip-gap: "8px"
  item-gap: "12px"
  card-inset: "16px"
  screen-margin: "20px"
components:
  button-primary:
    textColor: "{colors.on-accent}"
    typography: "{typography.headline}"
    rounded: "{rounded.control}"
    height: "52px"
  button-provider:
    backgroundColor: "{colors.surface-raised}"
    textColor: "{colors.text-primary}"
    typography: "{typography.headline}"
    rounded: "{rounded.control}"
    height: "52px"
  button-glass:
    backgroundColor: "{colors.surface-raised}"
    textColor: "{colors.text-primary}"
    rounded: "{rounded.full}"
    size: "44px"
  button-compose:
    textColor: "{colors.on-accent}"
    rounded: "{rounded.full}"
    size: "62px"
  chip:
    backgroundColor: "{colors.surface-card}"
    textColor: "{colors.text-secondary}"
    typography: "{typography.subhead-medium}"
    rounded: "{rounded.full}"
    padding: "8px 14px"
  chip-selected:
    backgroundColor: "{colors.surface-selected}"
    textColor: "{colors.text-primary}"
  label-pill:
    backgroundColor: "{colors.surface-hover}"
    textColor: "{colors.text-secondary}"
    typography: "{typography.caption}"
    rounded: "{rounded.full}"
    padding: "4px 8px"
  thread-row:
    backgroundColor: "{colors.bg-list}"
    textColor: "{colors.text-primary}"
    typography: "{typography.sender}"
    padding: "12px 20px"
  thread-row-selected:
    backgroundColor: "{colors.surface-selected}"
    rounded: "{rounded.row}"
  group-card:
    backgroundColor: "{colors.surface-card}"
    rounded: "{rounded.card}"
  list-row:
    textColor: "{colors.text-primary}"
    typography: "{typography.body}"
    padding: "13px 16px"
    height: "50px"
  search-field:
    backgroundColor: "{colors.surface-card}"
    textColor: "{colors.text-primary}"
    typography: "{typography.body}"
    rounded: "{rounded.full}"
    height: "44px"
  tab-bar:
    backgroundColor: "{colors.surface-raised}"
    textColor: "{colors.text-primary}"
    typography: "{typography.tab}"
    rounded: "{rounded.full}"
    height: "62px"
  tab-bar-item-selected:
    backgroundColor: "{colors.surface-selected}"
    textColor: "{colors.accent}"
  toast:
    backgroundColor: "{colors.surface-raised}"
    textColor: "{colors.text-primary}"
    typography: "{typography.subhead-medium}"
    rounded: "{rounded.full}"
    height: "56px"
---

# Design System: Nimbra for Android

Units: 1px here is 1dp for sizes and 1sp for type. An unsuffixed color is the light side of the default Nimbra theme, and `-dark` is its dark side. Component entries name the light token; the dark side swaps in its pair. The code is the source: `Colors.kt`, `ThemeColors.kt`, `Brand.kt` and `Typography.kt` in `app/src/main/java/com/riangle/nimbra/design/`. The Figma file named in `PRODUCT.md` is where the design starts.

The glass look (backdrop, blur, cards and tertiary text) is Android's own for now: iOS and Figma don't have it yet.

## Overview

**Creative North Star: "The Quiet Horizon"**

Nimbra is a calm surface with light at its edge. The mail list has no boxes and is nearly colorless, on a backdrop lit faintly by the theme's own gradient, so the words and the people carry it. Color appears where something needs attention or can be done: an unread dot, a selected chip, a swipe, the button that sends you onward.

The light gathers in a few places. A violet to rose gradient marks primary actions and Compose. A soft radial glow sits behind Welcome and sign-in. At Inbox zero the horizon opens: an aurora or daylight, a rising sun or moon, and a serif headline. That is the reward for an empty inbox, and it stays there.

The system rejects dashboard clutter, where stacked cards, badges and banners compete with the mail. It also rejects loud or playful chrome.

**Key Characteristics:**

- Rows straight on a softly lit backdrop, separated by space.
- Blurred glass for controls that float over a list; see-through cards for groups.
- Open messages on a solid background.
- Geist for the interface, Instrument Serif for a few arrival moments, Geist Mono for overlines.
- One accent for state and selection; four more colors with fixed jobs.
- Six color themes, each with a light and a dark side.
- Capsules and circles for controls, soft rectangles for containers.

## Colors

Neutral surfaces with a violet accent, a violet to rose brand gradient, and four signal colors.

### Primary

- **Horizon Violet** (`accent`): the unread dot, the selected tab, chip counts, settings icons, switches, text actions, the cursor and progress bars.
- **Afterglow gradient** (`brand-violet` at 0%, `brand-orchid` at 55%, `brand-rose` at 100%, left to right): the primary button, Compose, and brand moments such as the notification prompt. It keeps the same values in light and dark in the default theme.

### Secondary

- **Signal Amber** (`accent-amber`): Snooze, being offline, and warnings the person can act on.
- **Signal Rose** (`accent-rose`): trash, delete, remove, failures and the Draft pill.
- **Signal Mint** (`accent-mint`): Done.
- **Signal Sky** (`accent-sky`): marking read or unread, and image attachments.

Labels also take these tints in order: violet, amber, rose, sky, mint. Mono tints every label with secondary text.

### Neutral

- **List Ground** (`bg-list`): the background of lists and screens. The dark side is a blue-black, not pure black.
- **App Ground** (`bg-app`): the ground behind the app's columns.
- **Raised** (`surface-raised`): provider buttons and the base of glass.
- **Card** (`surface-card`): group cards, chips and fields at rest, white at 60% in light and 7% in dark.
- **Sheet** (`surfaceSheet` in code): sheets, menus and dialogs, the raised surface with 7% of the brand's violet, at 95% opacity. Full-height sheets and pop-up menus are opaque.
- **Wash** (`surface-hover`): pills, attachments and loading shapes.
- **Selected Wash** (`surface-selected`): the accent at about 9% in light and 13% in dark.
- **Hairlines** (`border-subtle`, `border-strong`): subtle for cards, dividers and glass; strong for provider buttons, segmented controls and empty selection circles.
- **Ink steps** (`text-primary`, `text-secondary`, `text-tertiary`, `text-faint`): sender and subject; supporting text; time and message preview; section overlines, field placeholders and chevrons.

### Named Rules

**The Readable Glass Rule.** Secondary and tertiary text keep at least 4.5:1 on every ground, in every theme: `NimbraColors` moves them toward the step above until they do, and `GlassColorsTest` checks it.

**The Six Skies Rule.** Read every color from `NimbraTheme.colors`. Nimbra, Mono, One, Nord, JetBrains and Meridian each replace the accents, grounds, text and gradient, so a raw hex value is wrong in at least five of them.

**The Fixed Job Rule.** Mint is Done, amber is Snooze, rose is destructive and sky is read state, on every list. A swipe color never changes meaning between screens.

**The Second Signal Rule.** Selection and unread are never shown by color alone. They also set a semantic state for TalkBack.

## Typography

**Display Font:** Instrument Serif, regular and italic
**Body Font:** Geist, regular, medium and semibold
**Label/Mono Font:** Geist Mono, medium

Geist keeps the interface plain and compact. Instrument Serif, often with one word in italic, gives arrival moments a human voice. All type is set in sp and follows the phone's font size.

### Hierarchy

- **Display** (400, 64/66): the Inbox zero headline, sized down when it has to fit.
- **Large Title** (400, 36/40): Welcome and Add account headlines.
- **Title** (400, 30/36): the sidebar's title, the notification prompt and About.
- **Quote** (400 italic, 20/26): the day's line under Inbox zero.
- **Subject** (600, 22/28): an open thread's subject, a tablet list's title and empty Spaces, in Geist.
- **Headline** (600, 17/22): top bar titles and full-width button titles.
- **Body** and **Body Medium** (400 and 500, 17/24): rows, fields and menus.
- **Reading** (400, 17/27): message text, with more room between lines.
- **Sender** (600, 16/21): a thread row's sender.
- **Subhead** and **Subhead Medium** (400 and 500, 15/20): message previews, subjects in rows, chips, toasts.
- **Footnote** (400, 13/18): times and details.
- **Caption** (500, 12/16): pills, counts and swipe labels.
- **Tab** (500, 10/12): tab bar names only.
- **Mono** (500, 12/16): fixed-width text.
- **Overline** (500, 11/14, wide tracking, uppercase): section headers such as TODAY, and the date or OFFLINE under a title.

### Named Rules

**The Arrival Rule.** Serif is for arriving somewhere: Welcome, a prompt, the sidebar's title, Inbox zero. Working text, including a thread's subject, is Geist.

**The Named Style Rule.** Text uses a `NimbraTextStyle` entry. A size chosen for one screen is a mistake.

## Layout

The phone shows one column with a 20px screen margin. Rows run edge to edge, with controls floating above them. The tab bar sits 20px from the sides and 8px above the system navigation bar.

Layout follows window width alone:

- **Compact, under 600dp:** the phone's tabs. A foldable's cover screen and narrow split windows use it too.
- **Duo, 600dp to under 900dp:** list and thread side by side, respecting the hinge.
- **Regular, 900dp and wider:** sidebar (320dp), list (384dp, down to 300dp) and thread. The sidebar docks only in landscape when the thread keeps at least 400dp; otherwise it floats.

Spacing has no named scale in code. The values in use most are 8, 12, 16, 4, 20, 10 and 6. Use 20px for screen margins, 16px inside cards, 12px between an avatar or icon and its text, and 2px between a row's lines.

Copy runs in 25 languages. Controls set a minimum size and grow, as tab items do past 88px.

## Elevation & Depth

Three layers. The **backdrop** (`Modifier.backdrop`) is the page's ground with three still radial glows in the theme's gradient colors, 14% at most in light and 16% in dark. **Cards** are see-through on it, with no blur of their own, so scrolling stays fast. **Glass** (`Modifier.glass`) floats over both.

Glass over a list is what is under it blurred by 20dp, then `surface-raised` at 72% in light or 80% in dark, then `surface-glass`. Where it can't blur, `surface-raised` is at 94% instead. Glass and cards share their light (`glassLight`): a sheen from above and a 1px edge that catches it.

### Shadow Vocabulary

- **Primary glow** (`0 8px 12px`, accent at 35%, or 17.5% when disabled): under the primary button.
- **Floating card** (16dp elevation, scrim color): the first-sync card.
- **Floating menu** (20dp elevation, scrim color): Compose's From picker.
- **Dragged row** (8dp elevation on `surface-raised`): a row being reordered.
- **Arrival tile** (`0 8px 28px`, black at 22%): the tiles on Add account.

### Named Rules

**The Float Rule.** Blur and shadow are for what floats over content. The primary button's glow is the one exception.

**The Web View Rule.** Never put a web view inside a `glassSource`: drawing one blurred crashes Android's renderer. So glass over an open thread, and over a tablet's columns, is the 94% kind.

## Shapes

Controls are round and containers are soft. Glass buttons, Compose, chips, pills, the search field, the tab bar, the thread action bar, toasts and swipe buttons are all circles or capsules (`full`).

Rectangles step up with size: attachment thumbnails (9px), sidebar rows and theme tiles (12px), full-width buttons, attachments and recipient chips (14px), the selected thread row (16px), group cards (18px), floating menus (22px) and the glass sidebar (26px).

Borders are 1px. Dividers inside settings cards are device hairlines. Icons are the kit's Lucide glyphs with a 2.25 stroke and round ends, from 11px in pills to 24px in Compose.

## Components

Components are quiet and tactile: still at rest, clear when touched. Press feedback is the system ripple, kept inside the shape. Hover has no custom styling, and no custom focus ring is defined.

### Buttons

- **Primary** (`PrimaryButton`): the Afterglow gradient, full width, at least 52px tall, with the violet glow. Disabled drops to 50% opacity and halves the glow.
- **Provider** (`ProviderButton`): raised surface, strong hairline, a 20px logo and 10px gap. Disabled drops to 50% opacity.
- **Glass icon button** (`GlassIconButton`): a 44px glass circle with a 20px glyph, always with a content description. A tint and a selected state are optional, as with Star.
- **Compose** (`ComposeButton`): a 62px circle filled with the gradient at 82% opacity and a 24px glyph.
- **Text action:** the accent in Body Medium or Subhead Medium, with padding around it.

### Chips and Pills

- **Chip** (`ChipLabel`): a capsule for the split inbox and search filters. Selected uses the selected wash, an accent edge at 45% and an accent count. Changes animate.
- **Label pill** (`LabelPill`): a 6px color dot or an 11px glyph, then the name. A row shows one at most.
- **Attachment pill** (`AttachmentPill`): a 20px capsule holding a 12px paperclip, with no color of its own.

### Thread Row

The signature component (`ThreadRowView`). A 40px avatar, then sender, message count and pill, with the time at the far side. Below are the subject and two lines of preview, or both on one line if the person chose that in Settings.

- **Unread:** a 7px accent dot in the left margin. Text weight does not change.
- **Selected:** the selected wash with 16px corners. While selecting, a 24px check slides in before the avatar.
- **Account stripe:** an optional 3px bar at the left edge when a list mixes accounts.
- **TalkBack:** one element, with swipes and menu items as its custom actions.

### Swipe Actions

Capsules grow from the edge behind a row (72px wide, 6px apart), each with a 20px glyph over a Caption label. Glyph and label are black or white, whichever reads better on the fill (`onSwipeTint`), so they keep at least 4.5:1 in every theme. A full swipe runs the outermost action past about 60% of the row, with a haptic at the threshold. One row is open at a time.

### Cards and Lists

- **Group card** (`GroupCard`): the card fill, glass's light and 18px corners. No shadow.
- **List row** (`ListRow`): at least 50px tall, with an accent icon, a Body title, and a value, switch, check or chevron. Every row but the first has a hairline above. Destructive rows use rose for icon and title.
- **Section header** (`SectionHeader`): a faint overline, read as a heading.

### Inputs

- **Field row** (`FieldRow`): the label sits inside the field at a shared width (96px plus a 12px gap, growing with font size), so the values in a card line up. The cursor is the accent. Errors appear as a notice row with an alert glyph, not as a red outline.
- **Search field** (`SearchField`): a 44px capsule in the card fill, with a clear button once there is text.
- **Segmented control and switch:** the system's own, in Nimbra's colors.

### Navigation

- **Top bar** (`ChromeRow`): a 44px row with glass buttons or the account's picture at the sides and a centered title. The title is Headline over an optional overline.
- **Tab bar** (`TabBar`): a 62px glass capsule at the left with Inbox and Mailboxes, and Compose at the right. Compose is an action, never a tab. The selected tab gets the wash and an accent glyph and name.
- **Thread action bar** (`ThreadActionBar`): Done, Snooze, Delete, Reply and Forward in one glass capsule that takes the tab bar's place. Each target is 64 by 48px.
- **Pop-up menu** (`GlassMenu`): Material's menu in the opaque sheet fill, with 22px corners and glass's edge. Never use `DropdownMenu` directly.
- **Sheets:** Material's bottom sheets, with a glass back or close button and a centered title.

### Toast

A glass capsule over the tab bar (`ToastView`), at least 56px tall: a glyph, one sentence and a main action. Undo send runs a 3px accent bar along its foot. A bulk action swaps the glyph for a progress ring and can add a quieter Cancel. TalkBack announces it politely.

### Inbox Zero

The one expressive screen: aurora or daylight, a sun or moon rising from the horizon, stars at night, the Display headline and the day's Quote. Tablets add a hairline horizon in `horizon`, brightest at its middle.

### Motion

Motion says where things come from and go to. All of it is in `design/Motion.kt`: use its speeds, curves and transitions rather than a `tween` or `spring` of your own.

- **Speeds:** 200ms for leaving and small changes in place, 300ms for arriving, 400ms for a whole page or sheet. What arrives slows into its place (`Motion.arrive`); what leaves speeds up and takes less time (`Motion.leave`).
- **Springs:** `Motion.glide` (damping 1, stiffness 400) for bars and moving rows, `Motion.firm` (0.85, 500) for what a finger moves or presses. Nothing bounces more than that.
- **Pages:** a page opens from the end while the one under it drifts a quarter of the way and dims to 40%, and closes the way it came. Tabs take a short step toward each other. Back dragged keeps Android's own motion (`PredictiveBack.kt`).
- **Bars, toasts and sheets:** up from the foot of the screen, and back down.
- **Lists:** the first rows fade in 40ms apart, up to eight. Rows glide to new places.
- **Tab bar:** the selected capsule slides from one tab to the other.
- **Buttons:** glass, primary, provider and bar buttons shrink to 95% while pressed (`Modifier.pressScale`), without moving what is around them.
- **Welcome and Add account:** each part rises into place after the one above it (`Modifier.arrival`).
- **Animations off:** Compose ends all of these at once. An endless animation needs its own still version, and so does a `delay`.

Inbox zero keeps its own arrival of 1200ms, or 300ms with animations off.

## Do's and Don'ts

### Do:

- **Do** read colors from `NimbraTheme.colors` and check changes in light and dark.
- **Do** use a `NimbraTextStyle` and an existing piece from `design/` before making a new one.
- **Do** use the kit's glyphs through `Icon(NimbraIcon.Name)`.
- **Do** put rows straight on the backdrop, and groups in a `GroupCard`.
- **Do** put glass on controls that float over content.
- **Do** keep swipe colors to their jobs: mint Done, amber Snooze, rose delete, sky read state.
- **Do** animate state changes with `Motion`, and respect the system's animation setting.
- **Do** give every icon-only control a content description, and set selection as a state as well as a color.
- **Do** check the largest font sizes and longer languages.

### Don't:

- **Don't** build dashboard clutter: no stacked cards, badges and banners competing with the mail list.
- **Don't** add loud or playful chrome: no bouncy decoration, mascots or celebratory effects outside Inbox zero.
- **Don't** put a shadow or a blur on a resting card or row.
- **Don't** use raw hex values, one-off text sizes or hand-drawn icons.
- **Don't** make Compose a tab.
