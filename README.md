# Keyboard

**This is a modified version of [FUTO Keyboard](https://github.com/futo-org/android-keyboard). It is not made,
supported or endorsed by FUTO.** It is a personal, free and non-commercial fork, made to look as one with
[Escale](https://github.com/CommanderSouza/escale), a launcher. If you want the real thing, get
[FUTO Keyboard](https://keyboard.futo.tech/), and pay for it if you like it.

Typing, swiping, predictions, voice input and languages are FUTO's, unchanged. It does not use the network.

## What differs from FUTO Keyboard

- **One theme.** The colors are the launcher's palette, light or dark with the system, and the keys and buttons have
  its roundness: square at 0. Without Escale, it has the phone's dynamic colors. The theme picker, the theme editor
  and the built-in themes are gone; key borders moved to the typing settings.
- **Settings** drawn as Escale draws its own. There is no launcher icon: open them from Escale's
  settings, or from Android's own keyboard settings.
- **Three actions**, one at each end of the suggestion bar and one left of the space bar, each chosen in the settings.
- **Voice input in Portuguese and most other languages** out of the box, with FUTO's multilingual model.
- **Its own name, icon and app ID**, so it installs beside FUTO Keyboard.
- **No crash reports or update checks**: both went to FUTO, who should not get them from a fork.

## Moving from FUTO Keyboard

Export the settings there, and open the file with this app: it reads FUTO's backups.

## Build

```sh
git clone --recurse-submodules https://github.com/CommanderSouza/keyboard-android.git
cd keyboard-android
mise exec -- git -C java/assets/futo-swipe lfs pull --include='*.pte'   # the swipe models
mise exec -- ./gradlew assembleStableDebug
```

It needs the Android SDK with NDK 28.2.13676358 and CMake. The first build downloads the voice
model (82 MB) and checks it. `fish tools/release.fish` publishes the version in
`build.gradle`, signed with the key in `~/.secrets/`.

## License

[FUTO Source First License 1.1-kb](LICENSE.md), as FUTO Keyboard: free to use, change and share for non-commercial
purposes. Swipe typing is powered by FUTO Swipe, whose model has
[its own license](https://huggingface.co/futo-org/futo-swipe/blob/main/LICENSE.md). Parts from the Android Open Source
Project are Apache-2.0, see [NOTICE](NOTICE).

## Credits

- [FUTO Keyboard](https://github.com/futo-org/android-keyboard) by FUTO and its contributors: nearly all of this app.
- [LatinIME](https://android.googlesource.com/platform/packages/inputmethods/LatinIME) (Apache-2.0) by the Android
  Open Source Project: where FUTO's began.
- [FUTO's Whisper models](https://huggingface.co/futo-org/acft-whisper-base) (Apache-2.0), made from OpenAI's
  [Whisper](https://github.com/openai/whisper) (MIT): voice input.
- Everyone listed in the app under Credits.
