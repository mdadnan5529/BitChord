<div align="center">

<br/>
<br/>

<img src="Logo.png" alt="BitChord Play Music app icon" width="200" />

# BitChord Play Music

### Classic Google Play Music (Material 1.0) Fork of [BitChord](https://github.com/kushagrasinghx/BitChord)

<br/>

[![Latest release](https://img.shields.io/github/v/release/mdadnan5529/BitChord?include_prereleases&style=for-the-badge&labelColor=0d1117)](https://github.com/mdadnan5529/BitChord/releases)
[![License](https://img.shields.io/github/license/mdadnan5529/BitChord?style=for-the-badge&labelColor=0d1117)](https://github.com/mdadnan5529/BitChord/blob/gpm-phone-ui/LICENSE)
[![Upstream BitChord](https://img.shields.io/badge/Upstream-kushagrasinghx%2FBitChord-orange?style=for-the-badge&labelColor=0d1117)](https://github.com/kushagrasinghx/BitChord)

<br/>

[**About This Fork**](#about-this-fork) · [**What's New**](#whats-new-in-this-fork) · [**Core Features**](#features) · [**Download**](#download) · [**Credits**](#credits) · [**Disclaimer**](#disclaimer)

</div>

> [!IMPORTANT]
> **BitChord Play Music** is an unofficial fork of [**BitChord**](https://github.com/kushagrasinghx/BitChord). **Full credit for the base app, core playback engine, audio pipeline, and architecture goes to [kushagrasinghx](https://github.com/kushagrasinghx) and the upstream BitChord contributors.**
>
> This project is not affiliated with, endorsed by, or connected to YouTube or Google in any way. Use it at your own discretion.

---

## <a id="about-this-fork"></a>About This Fork

This repository (`gpm-phone-ui` branch) transforms [BitChord](https://github.com/kushagrasinghx/BitChord) into **BitChord Play Music**, combining BitChord's powerful Hi-Res playback engine with a nostalgic **Google Play Music (Material 1.0)** phone interface, enhanced local music management, offline mode, and optional Home launcher support.

---

## <a id="whats-new-in-this-fork"></a>What's New in This Fork

- **Classic Google Play Music UI Overhaul** — Material 1.0-inspired phone shell, refined navigation spacing, status bar tinting, and consistently themed context/popup menus.
- **Refreshed Identity & Launcher Support** — Renamed to **BitChord Play Music** with an updated launcher icon, plus optional Android **Home Launcher** support and an in-app launcher setting.
- **Redesigned Now Playing Screen**
  - **Classic seek bar** and **mini-player progress bar**.
  - **Swipeable synced lyrics** directly inside the **PLAYER** tab with a **split-header lyrics view**.
  - **Interactive Queue** with working drag-and-drop reordering, drag handles, and **Save queue as playlist**.
  - **INFO tab** featuring a **DAC / audio output routing card** placed at the bottom for easy inspection.
- **Local Music & Offline Mode**
  - Dedicated **LOCAL** music tab with simplified rows and a **GENRES** tab for browsing your device library.
  - **Offline Mode** toggle that streamlines the UI (including hiding the Downloads tab when offline).
- **Automated APK Builds** — GitHub Actions workflow (`.github/workflows/gpm-apk.yml`) builds the `devDebug` APK and publishes pre-releases automatically.

---

<div align="center">

<img src="Banner.png" alt="BitChord banner" width="100%" />

<h1><a id="features"></a>Core BitChord Features</h1>

<table>
  <tr>
    <td width="50%" valign="top">

#### Playback
- **Search, browse and play** anything available on YouTube Music.
- **Hi-Res lossless audio** — FLAC/ALAC from a configured module source, with YouTube Music as fallback.
- **Gapless playback with true crossfade**, adjustable 0–12s.
- **Automix [Beta]** — DJ-style transitions with beat-matching and tempo-stretching.
- **Offline downloads** — save tracks with embedded metadata.
- **Local music library** integration.
- **Background playback** via a proper foreground media session.
- **Apple-like lyrics animation** — credit to [binimum](https://github.com/binimum/am-lyrics).

#### Connectivity & Accounts
- **Sign in with your Google account** for personalized content.
- **Spotify integration** — connect your account to play your playlists and Liked Songs.
- **Discord Rich Presence** — in-app login, live track/artist/album and progress.
- **Scrobbling** to Last.fm and ListenBrainz.
- **Pluggable sources** — add, edit, test and health-check module/addon sources.
- **Proxy support** — HTTP and SOCKS5 proxies with optional authentication, plus per-source overrides. [Details](docs/PROXY.md).

    </td>
    <td width="50%" valign="top">

#### Experience
- **Animated album canvas** — motion artwork on the now-playing screen.
- **Word-synced lyrics** — word/syllable-level highlighting from multiple sources.
- **Lyrics providers** — credit to [lrc.red](https://lrc.red), [BiniLyrics](https://github.com/binimum), [BetterLyrics](https://github.com/better-lyrics/better-lyrics), [LyricsPlus](https://github.com/ibratabian17/YouLyPlus), [SimpMusic](https://github.com/maxrave-dev/SimpMusic), [Unison](https://unison.boidu.dev), [Megalobiz](https://www.megalobiz.com), [KuGou](https://www.kugou.com), [LRCLIB](https://lrclib.net) and [Genius](https://genius.com).
- **Dynamic, artwork-driven theming** — Material palette extracted from album art.
- **Frosted-glass UI** — translucent bars via Haze, alongside the classic GPM Material 1.0 phone UI in this fork.

#### Controls & Tweaks
- **Per-network audio quality** — separate quality ceilings for Wi-Fi and mobile data.
- **Playback speed control** (0.5×–2.0×) and **skip silence**.
- **Sleep timer** — fixed presets or "stop after this track".
- **System equalizer** integration.
- **Bit-perfect USB exclusive output** — sends lossless tracks to a USB DAC unchanged, at each track's own rate and bit depth. Thanks to [Mornye](https://github.com/mornyeapp/Mornye) for the reference.
- **Stats for nerds** — codec, bit depth, sample rate, and more on the now-playing screen.

    </td>
  </tr>
</table>

</div>

---

<div align="center">

<h1><a id="download"></a>Download</h1>

<a href="https://github.com/mdadnan5529/BitChord/releases" target="_blank" rel="noopener noreferrer"><img src="https://cdn.jsdelivr.net/gh/JMcrafter26/badges@main/src/assets/supported/android/cozy.svg" alt="Download for Android" height="55"/></a>

Grab the latest **BitChord Play Music** pre-release APK from this fork's [Releases](https://github.com/mdadnan5529/BitChord/releases) page. Sideloading requires enabling "Install unknown apps" for whichever app you download it with.

Looking for the original **BitChord**? Visit the [upstream releases](https://github.com/kushagrasinghx/BitChord/releases) or [BitChord for PC](https://github.com/TeamBitChord/BitChord-PC).

</div>

---

<div align="center">

<h1><a id="credits"></a>Credits & Support Upstream</h1>

All credit for the original **BitChord** app goes to [**kushagrasinghx**](https://github.com/kushagrasinghx) and the upstream BitChord contributors.

### Thanks to all contributors ❤

<a href="https://github.com/mdadnan5529/BitChord/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=mdadnan5529/BitChord" alt="BitChord Play Music contributors" />
</a>

<br/>

<sub>Upstream BitChord contributors: [kushagrasinghx/BitChord contributors](https://github.com/kushagrasinghx/BitChord/graphs/contributors)</sub>

### Support

BitChord is free and always will be. If you enjoy this fork, please consider starring the repo and supporting the original BitChord creator:

<a href="https://ko-fi.com/kushagrasinghx" target="_blank" rel="noopener noreferrer"><img src="https://cdn.jsdelivr.net/gh/JMcrafter26/badges@main/src/assets/donate/kofi-singular-alt/cozy.svg" alt="Support BitChord creator on Ko-fi" height="55"/></a>
<a href="https://paypal.me/kuxhagrasingh" target="_blank" rel="noopener noreferrer"><img src="https://cdn.jsdelivr.net/gh/JMcrafter26/badges@main/src/assets/donate/paypal-plural/cozy.svg" alt="Support BitChord on PayPal" height="55"/></a>

<br/>

[**Upstream BitChord**](https://github.com/kushagrasinghx/BitChord) · [**Contributing Guide**](CONTRIBUTING.md) · [**Code of Conduct**](CODE_OF_CONDUCT.md) · [**Additional Docs**](ADDITIONAL.md)

</div>

---

<div align="center">

<h1><a id="disclaimer"></a>Disclaimer & Legal Notice</h1>

BitChord Play Music and upstream BitChord are independent, community-driven third-party audio players and clients. They are **not** associated with Google LLC, YouTube Music, Deezer, Telegram, or any of their parent companies.

* **No Media Hosting:** This app does not host, upload, or store copyrighted music files. It operates strictly as an interface to scan local device storage or stream media directly from public, public-facing, or user-authenticated APIs.
* **Fair Use & API Usage:** This software is created solely for personal research, educational, and fair-use purposes. The user is entirely responsible for ensuring their usage aligns with their local copyright laws and YouTube Terms of Service.
* **No Ad-Blocking Guarantee:** While the app focuses on providing a clean listening environment, it does not guarantee permanent bypasses or modifications to commercial third-party platform conditions.
* **Copyleft:** This project is free software under the GPLv3. The license does not let anyone forbid others from selling or redistributing copies, but any distribution must come with the Corresponding Source under the same license.

</div>

---

<div align="center">

<h1><a id="license"></a>License</h1>

This project is licensed under the **GNU General Public License v3.0 (GPLv3)**. See the [LICENSE](LICENSE) file for details.

</div>
