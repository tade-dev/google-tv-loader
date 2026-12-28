# Google TV loading animation

A Jetpack Compose rebuild of the Google TV loading animation, themed with Material 3 Expressive.

![Google TV loading animation running on an Android emulator](docs/google-tv-loader.gif)

[Screen recording](docs/google-tv-loader.mp4)

The original loop on the TV is a single colored circle that:

1. Splits upward. The next Google color emerges from the top, a periwinkle companion fills the middle, and the previous color fades at the bottom.
2. Orbits a full turn with the companion. Red and green travel clockwise. Blue and yellow travel counter-clockwise.
3. Merges back into a vertical pill, then snaps into a circle of the new color.

The cycle is yellow → red → blue → green, about 2.5 seconds per color. Colors and the slate background are matched to the TV recording.

## Use the indicator

```kotlin
GoogleTvLoadingIndicator(
    size = 128.dp,
    colors = GoogleTvLoaderDefaults.colors,
    companionColor = GoogleTvLoaderDefaults.companion,
)
```

Wrap the screen in `MaterialExpressiveTheme` with `MotionScheme.expressive()`.

## Run

```bash
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Open the app to see the loader on a TV-style grey background. Use the size chips to switch between small, TV, and large.
