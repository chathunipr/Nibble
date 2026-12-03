# Nibble

Nibble is a tiny fantasy console written in Kotlin Multiplatform. It has a 128 × 128 pixel screen, 16 colours,
a 3 × 5 pixel font and six buttons, and it ships with four built-in games:

| Game      | What you do                                                                                         |
|-----------|-----------------------------------------------------------------------------------------------------|
| **PONG**  | Beat the computer at Pong. First to 7 points wins.                                                  |
| **SNAKE** | Eat the red food to grow. Don't hit the border or your own tail. The snake speeds up as you eat.    |
| **SLIDE** | A 3 × 3 sliding puzzle. Put the tiles in order from 1 to 8. Tiles turn green when they are in place.  |
| **LOOPY** | A programming puzzle. Write a short program with `MOVE`, `TURN`, `REPEAT` and `END` to guide a robot to the goal. Five levels teach sequences, loops and nested loops. |

The whole console (the game loop, the screen, the font, the input handling, the four games and the Compose UI) is
written once in `commonMain` and runs unchanged on Android, desktop and the web.

## Demo video

A short screencast of all four games running on desktop, the web and Android, and a look at how the shared code is
organised. Click the picture to watch it on YouTube.

[![Nibble demo video on YouTube](https://img.youtube.com/vi/xjnBkHeTruM/hqdefault.jpg)](https://youtu.be/xjnBkHeTruM)

**▶ Watch the demo:** https://youtu.be/xjnBkHeTruM

## Screenshots

The menu and each game running on every tested platform. Click a screenshot to see it at full size.

<table>
  <tr>
    <th></th>
    <th>Desktop (JVM)</th>
    <th>Web (Kotlin/Wasm)</th>
    <th>Web (Kotlin/JS)</th>
    <th>Android</th>
  </tr>
  <tr>
    <th>Menu</th>
    <td align="center"><a href="screenshots/desktop-menu.png"><img src="screenshots/desktop-menu.png" width="220" alt="Menu on Desktop (JVM)"></a></td>
    <td align="center"><a href="screenshots/web-wasm-menu.png"><img src="screenshots/web-wasm-menu.png" width="220" alt="Menu on Web (Kotlin/Wasm)"></a></td>
    <td align="center"><a href="screenshots/web-js-menu.png"><img src="screenshots/web-js-menu.png" width="220" alt="Menu on Web (Kotlin/JS)"></a></td>
    <td align="center"><a href="screenshots/android-menu.png"><img src="screenshots/android-menu.png" width="100" alt="Menu on Android"></a></td>
  </tr>
  <tr>
    <th>PONG</th>
    <td align="center"><a href="screenshots/desktop-pong.png"><img src="screenshots/desktop-pong.png" width="220" alt="PONG on Desktop (JVM)"></a></td>
    <td align="center"><a href="screenshots/web-wasm-pong.png"><img src="screenshots/web-wasm-pong.png" width="220" alt="PONG on Web (Kotlin/Wasm)"></a></td>
    <td align="center"><a href="screenshots/web-js-pong.png"><img src="screenshots/web-js-pong.png" width="220" alt="PONG on Web (Kotlin/JS)"></a></td>
    <td align="center"><a href="screenshots/android-pong.png"><img src="screenshots/android-pong.png" width="100" alt="PONG on Android"></a></td>
  </tr>
  <tr>
    <th>SNAKE</th>
    <td align="center"><a href="screenshots/desktop-snake.png"><img src="screenshots/desktop-snake.png" width="220" alt="SNAKE on Desktop (JVM)"></a></td>
    <td align="center"><a href="screenshots/web-wasm-snake.png"><img src="screenshots/web-wasm-snake.png" width="220" alt="SNAKE on Web (Kotlin/Wasm)"></a></td>
    <td align="center"><a href="screenshots/web-js-snake.png"><img src="screenshots/web-js-snake.png" width="220" alt="SNAKE on Web (Kotlin/JS)"></a></td>
    <td align="center"><a href="screenshots/android-snake.png"><img src="screenshots/android-snake.png" width="100" alt="SNAKE on Android"></a></td>
  </tr>
  <tr>
    <th>SLIDE</th>
    <td align="center"><a href="screenshots/desktop-slide.png"><img src="screenshots/desktop-slide.png" width="220" alt="SLIDE on Desktop (JVM)"></a></td>
    <td align="center"><a href="screenshots/web-wasm-slide.png"><img src="screenshots/web-wasm-slide.png" width="220" alt="SLIDE on Web (Kotlin/Wasm)"></a></td>
    <td align="center"><a href="screenshots/web-js-slide.png"><img src="screenshots/web-js-slide.png" width="220" alt="SLIDE on Web (Kotlin/JS)"></a></td>
    <td align="center"><a href="screenshots/android-slide.png"><img src="screenshots/android-slide.png" width="100" alt="SLIDE on Android"></a></td>
  </tr>
  <tr>
    <th>LOOPY</th>
    <td align="center"><a href="screenshots/desktop-loopy.png"><img src="screenshots/desktop-loopy.png" width="220" alt="LOOPY on Desktop (JVM)"></a></td>
    <td align="center"><a href="screenshots/web-wasm-loopy.png"><img src="screenshots/web-wasm-loopy.png" width="220" alt="LOOPY on Web (Kotlin/Wasm)"></a></td>
    <td align="center"><a href="screenshots/web-js-loopy.png"><img src="screenshots/web-js-loopy.png" width="220" alt="LOOPY on Web (Kotlin/JS)"></a></td>
    <td align="center"><a href="screenshots/android-loopy.png"><img src="screenshots/android-loopy.png" width="100" alt="LOOPY on Android"></a></td>
  </tr>
</table>

The desktop screenshots come from `./gradlew :desktopApp:run` on Windows, the Wasm screenshots from Microsoft Edge
and the Android screenshots from the Pixel 3a emulator.

## Platforms

| Platform                              | Status                                                                                                                                                                 |
|---------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Android                               | Tested on an emulator (Pixel_3a_API_34_7_x86_64, API 34 level)                                                                                                         |
| Desktop (JVM)                         | Tested on Windows. macOS and Linux use the same JVM code but have not been tested.                                                                                     |
| Web (Kotlin/Wasm)                     | Tested in desktop Chrome, Microsoft Edge, and Safari on an iPhone (iOS 27.2.1)                                                                                          |
| Web (Kotlin/JS fallback)              | Tested in desktop Chrome                                                                                                                                               |
| iOS (native app)                      | Builds from the same shared code, but **has not been built or run**: it needs macOS and Xcode, which I did not have. The web version was tested in iOS Safari instead. |

## Requirements

- **JDK 17 or newer** to start Gradle. The Gradle wrapper then downloads the JDK 21 it runs on by itself.
- **Android SDK** with API level 37, for the Android app. The easiest way to get it is to install
  [Android Studio](https://developer.android.com/studio). Point the project at it with `local.properties`
  (`sdk.dir=...`) or the `ANDROID_HOME` environment variable. Android Studio does this for you.
  The app runs on Android 7.0 (API level 24) or newer.
- A browser with WebAssembly GC support for the web app: Chrome or Edge 119+, Firefox 120+, or Safari 18.2+
  (iOS 18.2+ on iPhone).
- iOS only: a Mac with Xcode.

No other setup is needed. The first build downloads Gradle and every dependency, so it takes a few minutes.

## Running the apps

Clone the repository and run the commands from its root folder. On Windows use `gradlew.bat` instead of
`./gradlew`. In PowerShell, write `.\gradlew.bat`.

```shell
git clone https://github.com/chathunipr/Nibble.git
cd Nibble
```

### Desktop

```shell
./gradlew :desktopApp:run
```

A window opens with the Nibble menu.

### Web

```shell
./gradlew :webApp:wasmJsBrowserDevelopmentRun
```

The game opens in your browser at http://localhost:8080. Click the page once so it receives keyboard focus, or use
the on-screen buttons. If your browser is too old for WebAssembly GC, use the JavaScript build instead:

```shell
./gradlew :webApp:jsBrowserDevelopmentRun
```

To build an optimised version that you can serve from any web server (for example to open it on a phone on the same
Wi-Fi), run:

```shell
./gradlew :webApp:wasmJsBrowserDistribution
```

The files are written to `webApp/build/dist/wasmJs/productionExecutable`. Serve that folder, for example with
`python -m http.server 8080` run inside it.

### Android

Start an emulator or connect a phone with USB debugging turned on, then run:

```shell
./gradlew :androidApp:installDebug
```

Open **Nibble** from the app list. You can also open the project in Android Studio and run the `androidApp`
configuration. To only build the APK, run `./gradlew :androidApp:assembleDebug`. The file is written to
`androidApp/build/outputs/apk/debug/`.

If Android Studio's Gradle sync fails with `DefaultDecoratedConvention`, update Android Studio to the newest version
or build and install from the terminal with the commands above.

### iOS (not tested)

Open `iosApp/iosApp.xcodeproj` in Xcode and run the `iosApp` scheme on a simulator.
I could not test this, because it needs a Mac. To play on an iPhone without Xcode, open the web version in Safari
(iOS 18.2 or newer).

## How to play

Pick a game from the menu. A help screen explains the game before it starts.

| Button      | Keyboard                | On screen |
|-------------|-------------------------|-----------|
| Directions  | Arrow keys or W A S D   | `^ < > v` |
| Z (select)  | Z or Space              | `Z`       |
| X (back)    | X                       | `X`       |

**Z** starts, selects and runs things. **X** always goes back to the menu. The on-screen buttons are shown on every
platform, so you can also play with a mouse or a touch screen.

### Try the key features

1. **LOOPY, level 1.** The robot faces right and the goal is four tiles away. Use Up/Down to pick a line and
   Left/Right to change it. Enter:
   ```
   REPEAT 4
   MOVE
   END
   ```
   Then press **Z** to run it. Hold **Z** while it runs to fast-forward. A program that hits a wall shows
   `CRASH!`, a program that stops early shows `NO GOAL`, and an `END` without a `REPEAT` shows `BAD LOOP`.
   The later levels need turns and a loop inside a loop.
2. **SLIDE.** An arrow key slides the tile next to the gap in that direction. Every shuffle can be solved.
3. **SNAKE** and **PONG** test the fixed 60-updates-per-second game loop and the button handling. A tap shorter
   than one frame is still noticed.

## How it works

```
shared/src/commonMain/kotlin/io/github/chathunipr/nibble/
├── App.kt                 Compose entry point: runs the console at a fixed 60 updates per second
└── console/
    ├── Console.kt         Switches between the menu, the help screens and the games
    ├── Game.kt            The interface every game implements: update(controls) and draw(screen)
    ├── Screen.kt          The 128 × 128 frame buffer, one palette index per pixel
    ├── Palette.kt         The 16 colours
    ├── Font.kt            A 3 × 5 pixel font and text drawing helpers
    ├── Controls.kt        Six buttons, fed by the keyboard or the touch buttons
    ├── ConsoleView.kt     Draws the frame buffer on a Compose Canvas, merging runs of same-coloured pixels
    ├── TouchControls.kt   The on-screen direction pad and Z / X buttons
    ├── MenuGame.kt        The game menu
    ├── PongGame.kt
    ├── SnakeGame.kt
    ├── PuzzleGame.kt      SLIDE
    └── CodePuzzleGame.kt  LOOPY: the level maps, the program editor and a small interpreter
```

The games only know about `Screen` and `Controls`, so none of them contain any platform code. Each platform only
supplies a window to draw in:

| Module / source set          | What it contains                       | Non-blank lines of Kotlin |
|------------------------------|----------------------------------------|--------------------------:|
| `shared/src/commonMain`      | Everything above                       | 1209                      |
| `androidApp`                 | `MainActivity` that calls `App()`      | 21                        |
| `desktopApp`                 | A window that calls `App()`            | 11                        |
| `webApp`                     | `ComposeViewport` that calls `App()`   | 9                         |
| `shared/src/iosMain`         | `ComposeUIViewController` that calls `App()` | 3                   |

About **96 %** of the app's Kotlin code (tests and build scripts not counted) is shared across all targets.
There is no `expect`/`actual` code at all.

The code follows the [Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html).


## Running the tests

The tests live in `shared/src/commonTest`, so the same tests run on every platform. They check the input handling,
the frame buffer and font, the menu, and the game rules. For example, one test types a solution into every LOOPY level
with the arrow keys, as a player would, and checks that each level is solved within its line limit.

```shell
./gradlew :shared:jvmTest              # desktop (JVM)
./gradlew :shared:testAndroidHostTest  # Android
./gradlew :shared:wasmJsTest           # web, Wasm (needs Chrome installed)
./gradlew :shared:jsTest               # web, JS (needs Chrome installed)
./gradlew :shared:iosSimulatorArm64Test   # iOS, on a Mac (not run)
```

## How this project was built

I created this project for the contest between 16 September and 7 December 2026, and the git history shows how it
grew.

**The idea is mine.** The concept of a tiny fantasy console with a fixed 128 × 128 screen, 16 colours and six buttons,
the choice of the four games, and the design of LOOPY (a puzzle that teaches sequences, loops and nested loops with
`MOVE`, `TURN`, `REPEAT` and `END`) all came from me. I also decided how the project is structured: every game only
talks to `Screen` and `Controls`, so all of the code can live in `commonMain` and no platform needs its own game code.

**AI was used for part of the development.** I used an AI coding assistant as a helper along the way, for example to
discuss approaches, to suggest and review code, to track down bugs, and to help write documentation such as this
README. I did not hand the project over to it: I decided what to build, put the pieces together step by step (as the
commit history shows), and checked the results myself.

**I tested it myself.** I ran the app on the platforms listed under [Platforms](#platforms) and tried every game on
them. The screenshots above come from those runs. On top of that, the automated tests in `shared/src/commonTest`
check the game rules and the input handling on every target.

## Built with

- [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html) and
  [Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/)
- Kotlin/Wasm and Kotlin/JS for the web
- The 16 colours are the [Sweetie 16](https://lospec.com/palette-list/sweetie-16) palette by GrafxKid

## License

[MIT](LICENSE)