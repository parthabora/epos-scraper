# 🧭 ePOS Scraper — A Vibe Coding Project

**ePOS Scraper** is an Android app using Kotlin + Jetpack Compose to fetch SRC data from the Assam PDS ePOS portal, compare it against a curated SRC-to-name map, and present a clear Missing Report that you can share.

---

## 🚀 Features

### 📅 Month & Year Selection
- Select a month (shown by name) and a year (from last year to 10 years ahead).
- Changing month/year automatically re-fetches and recomputes the report.
- Selection persists via `DataStore`.

### 🔍 Smart SRC Analysis
- Scrapes live SRC data from `https://epos.assam.gov.in`.
- Compares fetched SRCs with a static mapping of **SRC → List of Beneficiary Names**.
- Shows a sorted list of missing SRCs with names.

### 📊 Dashboard KPIs
- Expected, Present, Missing (counts)
- Sold percentage: present ÷ expected × 100

### 💬 Share
- Share the report via the system share sheet (WhatsApp preferred if available).

---

## 🏗️ Tech Stack

| Layer | Implementation |
|-------|----------------|
| **Language** | Kotlin |
| **UI** | Jetpack Compose |
| **State Management** | ViewModel + StateFlow |
| **Async/IO** | Coroutines (`Dispatchers.IO`) |
| **Networking** | Jsoup (HTML fetch + parse) |
| **Storage** | DataStore |
| **Share** | `Intent.ACTION_SEND` |

---

## ⚙️ Setup

### Prerequisites
- Android Studio Koala (2024.1.2)+
- Android SDK 35
- Kotlin 1.9+
- Internet access for scraping

### Permissions
Add to `AndroidManifest.xml`:
```
<uses-permission android:name="android.permission.INTERNET" />
```

### Build & Run
1. Open the project in Android Studio
2. Sync Gradle
3. Run on a device/emulator with internet access

---

## 🔧 Configuration

Scraping requires district code and FPS ID. These are currently specified where data is fetched.

- Fetch happens in `Repository.fetchSrcList(distCode, fpsId, month, year)`.
- Called from `MainViewModel.fetchAndComputeMissing(...)`.

Update these values to match your target:
```
distCode = "312"
fpsId = "131200100458"
```

If the ePOS endpoint expects zero-padded months (e.g., `"01"` for January), adjust the month formatting accordingly.

Security note: `Repository` includes a development-only TLS bypass (`trustAllCertificates()`) to simplify testing on some devices. Remove this for production.

---

## 🧩 Architecture Overview
```
MainActivity
   ↓
MainViewModel  ←→  Repository (Jsoup scraping)
   ↓
Ui State (StateFlow)
   ↓
MainScreen (Compose)
   ↓
Share (Intent)
```

---

## 📂 Key Files
```
app/src/main/java/com/partha/eposscraper/
├─ MainActivity.kt
├─ ui/
│  ├─ MainScreen.kt
│  ├─ MainViewModel.kt
│  └─ components/ReportComponents.kt
├─ repo/
│  └─ Repository.kt
├─ model/
│  ├─ SrcItem.kt
│  └─ Models.kt (includes srcNameMap)
└─ data/
   └─ DataStoreManager.kt
```

---

## 🧪 Troubleshooting
- No data / fetch not running:
  - Watch Logcat for: `📍👉 fetchSrcList:` from `Repository`.
  - Ensure `selectedMonth`/`selectedYear` in `DataStore` emit initial values.
  - Verify `distCode`/`fpsId` and network reachability.

- Empty results:
  - The site HTML may have changed. Check selector: `#Report > tbody > tr > td:nth-child(2)`.
  - Increase timeout/retries if the site is slow.

---

## 📄 License & Disclaimer
This project is open for educational and personal exploration.
Respect the ePOS site’s terms of use and rate limits. Do not bypass TLS checks in production.
