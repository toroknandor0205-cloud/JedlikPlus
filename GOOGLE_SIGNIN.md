# Google Sign-In beállítás (Jedlik+)

Az app **valódi Google fiókválasztót** használ. A domain-szűrés után csak:

- `@students.jedlik.eu` → Jedlik Diák kód + QR
- `@jedlik.eu` → Jedlik Tanár kód + QR

## Google Cloud Console (egyszeri)

1. https://console.cloud.google.com/ → új projekt vagy meglévő
2. **APIs & Services → Credentials → Create credentials → OAuth client ID**
3. Application type: **Android**
4. Package name: `com.jedlik.plus`
5. SHA-1 certificate fingerprint:

```
2F:4A:38:D1:02:DD:E7:21:1A:58:52:27:10:43:CC:57:0A:B2:CA:3D
```

6. Mentés. Néhány perc után a Google Sign-In működik a CI / debug APK-n.

SHA-256 (ha kéri):

```
94:FC:60:C9:0E:A3:9D:66:65:94:37:4C:3E:54:62:C5:41:6C:F0:B5:BE:9E:6E:48:44:F2:A1:52:67:8A:72:3F
```

OAuth consent screen: External vagy Internal (Workspace). Internal esetén csak a Workspace domain felhasználói látják.

## Miért kell ez?

Google biztonsági okból ellenőrzi az APK aláírás SHA-1-jét. Enélkül a fiókválasztó azonnal bezárul („megszakítva” / hibakód 10).
