<div align="center">

<br/>
<br/>

<img src="Logo.png" alt="SHEEN Music app icon" width="200" />

# SHEEN Music

### One player. Two experiences.

<br/>

[![Latest release](https://img.shields.io/github/v/release/kushagrasinghx/BitChord?style=for-the-badge&labelColor=0d1117)](https://github.com/kushagrasinghx/BitChord/releases)
[![License](https://img.shields.io/github/license/kushagrasinghx/BitChord?style=for-the-badge&labelColor=0d1117)](https://github.com/kushagrasinghx/BitChord/blob/main/LICENSE)
[![Downloads](https://img.shields.io/github/downloads/kushagrasinghx/BitChord/total?style=for-the-badge&labelColor=0d1117)](https://github.com/kushagrasinghx/BitChord/releases)

<br/>

[**Overview**](#overview) · [**Interfaces**](#interfaces) · [**Features**](#features) · [**Roadmap**](#roadmap) · [**Building**](#building) · [**Disclaimer**](#disclaimer)

<br/>

<a href="https://trendshift.io/repositories/177639?utm_source=repository-badge&amp;utm_medium=badge&amp;utm_campaign=badge-repository-177639" target="_blank" rel="noopener noreferrer"><img src="https://trendshift.io/api/badge/repositories/177639" alt="kushagrasinghx%2FBitChord | Trendshift" width="250" height="55"/></a>

</div>

> [!IMPORTANT]
> SHEEN Music is not affiliated with, endorsed by, or connected to YouTube, Google, Apple, or Spotify in any way. Use it at your own discretion.

---

<div align="center">

<img src="Banner.png" alt="SHEEN Music banner" width="100%" />

<h1><a id="overview"></a>Overview</h1>

</div>

**SHEEN Music** is an advanced Android music player offering two distinct visual experiences: an Apple Music-inspired Liquid Glass interface and a Spotify-inspired interface, powered by one shared music engine.

---

<div align="center">

<h1><a id="interfaces"></a>Two Distinct Interfaces</h1>

<table>
  <tr>
    <td width="50%" valign="top">

### 🍎 Apple Music-Inspired Experience
- **Liquid Glass Aesthetic** — Frosted translucent glass panels via Haze, immersive dynamic blur, and mesh gradients driven by real-time artwork colour extraction.
- **Motion Artwork & Canvas** — Animated sleeve covers and video backgrounds.
- **Synchronized Lyrics** — Apple Music-style syllable and word-level timed lyrics animation.

    </td>
    <td width="50%" valign="top">

### 🟩 Spotify-Inspired Experience
- **Sleek Dark Vibe** — High-contrast dark surfaces, compact track rows, and quick-access filters.
- **Playlist & Liked Songs Sync** — Seamless integration with your Spotify account and liked library.
- **Rich Social & Presence** — Discord Rich Presence integration and Last.fm/ListenBrainz scrobbling.

    </td>
  </tr>
</table>

</div>

---

<div align="center">

<h1><a id="features"></a>Feature Matrix</h1>

<table>
  <tr>
    <td width="50%" valign="top">

#### Implemented Features (Production)
- **Search, browse and play** YouTube Music catalogue.
- **Hi-Res Lossless Audio** — FLAC/ALAC from modular sources with YouTube Music fallback.
- **True Crossfade & Gapless** — Adjustable 0–12s smooth crossfading.
- **Automix [Beta]** — DJ-style beat-matched transitions and tempo-stretching.
- **Offline Downloads** — Save tracks with embedded metadata and lyrics tags.
- **Local Music Library** — Full device media scanning.
- **Google Sign-In** — Authenticate securely to sync personalized feeds.
- **Bit-Perfect USB Exclusive Output** — Send lossless audio directly to USB DACs.
- **Per-Network Quality Settings** — Distinct Wi-Fi and mobile data ceilings.

    </td>
    <td width="50%" valign="top">

#### Planned Features (Roadmap)
- **Multi-Device Cloud Sync** — Real-time playback synchronization across trusted devices.
- **Advanced DSP Equalizer Profiles** — Custom parametric EQ presets and binaural spatial audio renderers.
- **Cloud Backup & Restore** — Automated encrypted backups of user stats, playlists, and preferences to personal cloud storage.
- **Enhanced Tablet Canonical Layouts** — Multi-pane side-by-side library and playback navigation.

    </td>
  </tr>
</table>

</div>

---

<div align="center">

<h1><a id="roadmap"></a>Development Roadmap</h1>

- [x] **v1.0** — Core playback engine, modular source registry, and media3 session integration.
- [x] **v1.1** — Dual interface architecture (Liquid Glass and Spotify-inspired layouts), word-synced lyrics, and USB exclusive output.
- [ ] **v1.2** — Canonical tablet layouts, advanced parametric equalizer, and offline backup export.
- [ ] **v2.0** — Multi-device synchronization and community plugin repository enhancements.

</div>

---

<div align="center">

<h1><a id="building"></a>Building & Installation</h1>

### Prerequisites
- Android Studio Ladybug or newer
- JDK 17
- Android SDK (Compile SDK 36, Min SDK 26)

### Compilation
Clone the repository and run gradle from the project root:

```bash
git clone https://github.com/kushagrasinghx/BitChord.git
cd BitChord
gradle :app:assembleDebug
```

</div>

---

<div align="center">

<h1><a id="contributing"></a>Contributing & Attribution</h1>

SHEEN Music builds upon the solid foundation and architecture of **BitChord** (originally created by Kushagra Singh under the GPLv3 license). We welcome contributions! Please review our [Contributing Guide](CONTRIBUTING.md) and [Code of Conduct](CODE_OF_CONDUCT.md).

[**Contributing Guide**](CONTRIBUTING.md) · [**Code of Conduct**](CODE_OF_CONDUCT.md) · [**Maintainers**](MAINTAINERS.md) · [**Additional Docs**](ADDITIONAL.md)

</div>

---

<div align="center">

<h1><a id="disclaimer"></a>Disclaimer & Legal Notice</h1>

SHEEN Music is an independent, community-driven third-party audio player and client. It is **not** associated with Google LLC, YouTube Music, Apple Inc., Spotify AB, or any of their parent companies.

* **No Media Hosting:** SHEEN Music does not host, upload, or store copyrighted music files. It operates strictly as an interface to scan local device storage or stream media directly from public or user-authenticated APIs.
* **Fair Use & API Usage:** This software is created solely for personal research, educational, and fair-use purposes.
* **Copyleft:** Distributed under the **GNU General Public License v3.0 (GPLv3)**. See the [LICENSE](LICENSE) file for details.

</div>
