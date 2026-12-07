# Worktap

Personal Android app. A keypad of workout tiles: tap one to log it and it lights up in its
colour, then fades a little each day until it is black after 14 days (or never done).

- Tap a tile: log it now (Undo in the snackbar if it was a misclick)
- Long-press a tile: the tiles wiggle; drag to rearrange, tap one to rename, re-icon, recolour or
  delete it. Back, or a tap on the background, finishes.
- Long-press the background: add a workout. Typing a name suggests gym exercise names and icons; pick one of 16 colours to group
  workouts (by body part, area of the gym, anything).
- Data is stored on the phone only (SharedPreferences, included in Android's normal app backup)

## Install and update with Obtainium

1. Every push to `main` builds and tests the app, then publishes a GitHub release `v1.0.<n>` with the APK attached.
2. In Obtainium: Add app -> paste this repo's URL -> Add. It offers each new release as an update.

## Notes

- Built with Kotlin and Jetpack Compose. Needs Android 8.0 (API 26) or newer.
- `release.keystore` is committed on purpose. Android only accepts an update signed with the same key
  as the installed app, so it must stay the same. It is a personal-use key; if the repo is public,
  anyone could sign an APK with it, so keep the repo private or move the key into GitHub secrets
  if that matters to you.
- Icons are [Phosphor](https://phosphoricons.com) (MIT), [UIX Icons](https://uixicons.com) Solid (MIT) for
  gym equipment, and the kettlebell from [Material Design Icons](https://pictogrammers.com) (Apache 2.0);
  licences in `ICONS-LICENSE-*.txt`. The icon picker is searchable by name, keyword and UIX's synonyms.
  To add icons or keywords, edit `tools/gen_icons.py` and re-run it (instructions in the file header).
- Exercise name suggestions come from [free-exercise-db](https://github.com/yuhonas/free-exercise-db)
  (Unlicense, public domain), bundled as `app/src/main/assets/exercises.txt`. To refresh it or add your own
  names, see `tools/gen_exercises.py`.
- Local build with Android Studio, or `gradle assembleRelease` with the Android SDK installed.
- Colour logic lives in `data/Heat.kt` (`FADE_DAYS`, the blue) and is unit tested.
