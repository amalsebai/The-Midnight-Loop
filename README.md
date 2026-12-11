# The Midnight Loop

![The Midnight Loop logo](docs/logo.png)

**3rd place at the MiniGames Exhibit, Alfaisal University.**

A time-loop mystery game built with JavaFX for SE220 (Java 2). Your best friend Lana never makes it home at midnight. You wake up at 8:00 PM the same night, and you're the only one who remembers. Find out how someone keeps finding her, and stop them before midnight.

It's a "game for good": each level teaches players how to recognize a real online threat.

| Level | Time | Threat |
|---|---|---|
| 1 | 8:00 PM | Phishing: a fake scholarship email |
| 2 | 9:00 PM | Spyware: a "phone cleaner" app recording her screen |
| 3 | 10:00 PM | A hidden Bluetooth tracker inside a gift |

![Level screen](docs/screenshot.png)

## Features

- Login, registration and player profiles (picture, phone, scores), with profile editing
- Start screen, levels map with locked levels, menu bar with keyboard shortcuts
- 3 levels, each with a chat story, a laptop to investigate, an Evidence Board and a mini-game
- 3 rewinds (lives) per level, game over and success screens
- Scores and score history saved to files with I/O streams
- Settings (sound, volume, game speed, skip the opening), a tutorial and a trailer
- Animations, sound effects and a custom CSS theme

## How to run

1. Open the project in NetBeans with JavaFX (JDK 17 or newer) set up.
2. Clean and Build, then Run. The main class is `midnightloop.MidnightLoopApp`.
3. The first time, click **No account? Create one** and register.

Saved data (accounts, scores, settings) goes to a `MidnightLoopData` folder in your home folder.

## Controls

- Mouse: click the glowing objects in each level
- Keys: `1` phone, `2` laptop, `3` Evidence Board, `4` Case File, `Esc` pause
- Menu: `Ctrl+N` start game, `Ctrl+M` levels map, `Ctrl+P` profile, `Ctrl+G` settings, `F1` how to play

## Team

- [TEAMMATE 1]
- [TEAMMATE 2]
- [TEAMMATE 3]
- [TEAMMATE 4]
