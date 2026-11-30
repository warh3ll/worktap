# Workout Pad

Personal Android app. A keypad of workout tiles: tap one to log it and it turns bright blue,
then fades a little each day until it is black after 14 days (or never done).

- Tap a tile: log it now (Undo in the snackbar if it was a misclick)
- Pencil icon: add, rename, re-icon, reorder and delete workouts
- Data is stored on the phone only (SharedPreferences, included in Android's normal app backup)

## Install and update with Obtainium

1. Push a tag: `git tag v1.0.0 && git push origin v1.0.0`
2. GitHub Actions builds the APK and attaches it to a release (a few minutes).
3. In Obtainium: Add app -> paste this repo's URL -> Add. Updates arrive whenever you push a newer tag
   (`v1.0.1`, `v1.1.0`, ...).

## Notes

- Built with Kotlin and Jetpack Compose. Needs Android 8.0 (API 26) or newer.
- `release.keystore` is committed on purpose. Android only accepts an update signed with the same key
  as the installed app, so it must stay the same. It is a personal-use key; if the repo is public,
  anyone could sign an APK with it, so keep the repo private or move the key into GitHub secrets
  if that matters to you.
- Icons are [Phosphor](https://phosphoricons.com) (MIT, see `ICONS-LICENSE-phosphor.txt`). To add more,
  edit `tools/gen_icons.py` and re-run it (instructions in the file header).
- Local build with Android Studio, or `gradle assembleRelease` with the Android SDK installed.
- Colour logic lives in `data/Heat.kt` (`FADE_DAYS`, the blue) and is unit tested.
