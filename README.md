 #               **LEFT Music**

**One player. Two experiences.**

LEFT Music is an independent Android music player developed under **NEVER LEFT™**. Built around a single shared playback foundation, it lets you switch between two distinct visual experiences—an Apple Music-inspired Liquid Glass interface and a Spotify-inspired dark interface—inside one application.

---

## Overview

Most music apps lock you into one visual language. LEFT Music separates how your player looks from how it plays:

- **One application, two distinct interfaces**—switch visual experiences without installing separate apps or sacrificing consistency.
- **Shared playback core**—your queue, playback state, and audio engine stay independent from the active UI.
- **Independent identity**—visual inspiration meets original polish, performance, and customization under NEVER LEFT™.

---

## Two Experiences

Each interface maintains its own visual identity and navigation language rather than blending styles into a mixed UI.

| Dimension | Apple Music-Inspired Experience | Spotify-Inspired Experience |
| :--- | :--- | :--- |
| **Visual Language** | Liquid Glass-inspired, translucent & layered surfaces | Dark-themed identity with green accents |
| **Layout Focus** | Artwork-first presentation & refined typography | Playlist-focused browsing & discovery cards |
| **Navigation** | Minimalist navigation & clear visual hierarchy | Familiar streaming-oriented navigation patterns |
| **Now Playing** | Dynamic, fluid, and immersive artwork-led view | Clean, dark, and immersive streaming player view |
| **Motion** | Smooth, fluid transitions and animations | Snappy, modern card-based interactions |

---

## Features & Capabilities

> **Note on availability:** The capabilities below reflect the project's design scope. Availability may vary depending on the specific build, configuration, device, or third-party service—not every feature is guaranteed to be implemented or active in every release.

### Discovery & Library
- YouTube Music integration
- Music search and discovery
- Artist, album, and playlist browsing
- Spotify library importing

### Playback & Audio
- Media3 / ExoPlayer-based playback engine
- Background playback
- Media notifications and lock-screen controls
- Queue management, shuffle, and repeat
- Equalizer and audio-processing controls
- Automix functionality

### Lyrics & Offline
- Synchronized lyrics support
- Multiple lyrics providers
- Downloading and offline caching

### Social & Ecosystem Integrations
- Listen Together for synchronized listening
- Android Auto integration
- Discord Rich Presence

---

## Architecture & Tech Stack

LEFT Music is built for Android using modern tooling and a modular structure designed to keep playback independent from UI presentation:

- **Language:** Kotlin
- **UI Toolkit:** Jetpack Compose
- **Playback Engine:** AndroidX Media3 / ExoPlayer
- **Streaming Integration:** YouTube Music via third-party components
- **Architecture:** Modular design separating UI experiences from shared media and playback logic

```text
┌─────────────────────────────────────────────────────────┐
│                     UI Layer (Compose)                  │
│  ┌─────────────────────────┐ ┌───────────────────────┐  │
│  │  Apple Music-Inspired   │ │   Spotify-Inspired    │  │
│  │  (Liquid Glass UI)      │ │   (Dark / Green UI)   │  │
│  └────────────┬────────────┘ └───────────┬───────────┘  │
└───────────────┼──────────────────────────┼──────────────┘
                └────────────┬─────────────┘
                             ▼
┌─────────────────────────────────────────────────────────┐
│          Shared Playback & Media Core (Media3)          │
│   Playback • Queue • Audio FX • Lyrics • Cache • Sync   │
└─────────────────────────────────────────────────────────┘
```

---

## Design Philosophy

- **Visual craft without compromise:** Thoughtful spacing, typography, motion, and hierarchy across both interfaces.
- **No unnecessary duplication:** One playback engine powers every experience.
- **Strict interface separation:** Each UI stays true to its own aesthetic instead of mixing conflicting design languages.
- **Performance first:** Fast, responsive, and reliable during everyday playback.

---

## Getting Started

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd <repository-directory>
   ```
2. Open the project in **Android Studio**.
3. Let Gradle sync project dependencies.
4. Build and run on an Android device or emulator.

---
## Credits & Acknowledgments

LEFT Music would not be possible without the open-source community:

- [**BitChord**](<https://github.com/kushagrasinghx/BitChord>) — LEFT Music is forked from BitChord. Full credit and appreciation go to the BitChord developer(s) and contributors for creating and maintaining the upstream foundation that this project builds upon.
- **Upstream & Open-Source Libraries** — Thanks to the maintainers of Kotlin, Jetpack Compose, AndroidX Media3 / ExoPlayer, and all third-party libraries and lyrics/streaming components used across the project.

> **Support note:** LEFT Music is developed and maintained independently by **NEVER LEFT™**. Please open bug reports, feature requests, or support issues in this repository—not on the upstream BitChord repository.

---

## License

This project retains and respects the license of its upstream project, **BitChord**. See the [LICENSE](LICENSE) file for full details.

---
## Disclaimer

LEFT Music is an independent project by **NEVER LEFT™**. It is not affiliated with, endorsed by, or sponsored by Apple Inc., Spotify AB, Google LLC / YouTube, or Discord Inc. All trademarks, brand names, and visual references belong to their respective owners and are referenced solely as design or integration context.

---

<p align="center">
  <strong>LEFT Music</strong> — <em>One player. Two experiences.</em><br />
  © NEVER LEFT™
</p>
