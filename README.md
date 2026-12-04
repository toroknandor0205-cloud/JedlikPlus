# Jedlik+

Győri Jedlik stílusú, Jetpack Compose (Material 3) Android alkalmazás diákoknak: órarend, digitális ebédjegy (QR), beállítások.

## Technológia

- Kotlin + Jetpack Compose + Material 3
- Room adatbázis (órarend + ebédjegy mintaadatokkal)
- DataStore Preferences (diák adatok)
- ZXing core (QR generálás)
- Saját Liquid Glass UI (külső glass könyvtár nélkül)
- GitHub Actions → debug APK artifact

## Build (CI)

A `.github/workflows/build-apk.yml` minden push/PR esetén:

- JDK 17 + Android SDK
- `./gradlew assembleDebug` (vagy `gradle assembleDebug` ha nincs wrapper jar)
- Feltölti az `app-debug.apk`-t artifactként (`jedlik-plus-debug-apk`)

## Helyi build

```bash
gradle wrapper --gradle-version 8.9
./gradlew assembleDebug
```

APK: `app/build/outputs/apk/debug/`

## QR formátum

```
JEDLIK+|{studentCode}|{date}|{menuCode}|{signatureHash}
```

## Színek

| Szerep | Hex |
|--------|-----|
| Primary | `#0B2240` |
| Accent | `#B81D24` |
| Fehér | `#FFFFFF` |
| Másodlagos szöveg | `#CBD5E1` |
