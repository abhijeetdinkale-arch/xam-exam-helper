# Xam — Google Play Store Release Checklist

## 1. Store Listing Copy (Ready to Paste)
- **App Name:** `Xam: NEET, JEE & MHT-CET PYQs`
- **Short Description (<=80 chars):** `Free offline NEET, JEE & MHT-CET chapter-wise PYQs, mock tests & revision.`
- **Category:** Education
- **Tags:** NEET PYQ, JEE Main, JEE Advanced, MHT-CET, Mock Test, Offline Study

### Full Description
Prepare smarter for **NEET-UG**, **JEE Main**, **JEE Advanced**, and **MHT-CET** with **Xam** — a fast, 100% free, offline-first practice and mock-test companion with zero ads and zero paywalls.

**Key Features:**
- **Chapter-Wise PYQ Bank:** Organized by Class 11 & 12 chapters with High-Yield filters, Topic-Wise drills, Mastery Badges (Bronze/Silver/Gold), and 2025–2026 weightage trends.
- **Anti-Spoiler Question Solver:** Check your answer first, retry mistakes without spoiling the solution, long-press options to strike them out, and peek at Physics/Chemistry constants (`fx`) or the Periodic Table (`Pt`) anytime.
- **Smart Revision Buckets:**
  - **Oops! Zone:** Auto-collects wrong attempts to fix mistakes.
  - **Blur Zone:** Flags slow (>90s) questions for speed training.
  - **Memory Vault:** Spaced-repetition review (`Again 1d`, `Good 3d`, `Mastered 7d`).
  - **30-Day Study Streak Heatmap:** Track your daily consistency.
- **Year-Wise & Custom Mock Tests:** Practice timed NTA-style CBT papers with subject section tabs, `Mark Review & Next`, Report Cards, and **Retry Wrong & Skipped** mode.
- **100% Private & Offline:** All progress, notes, and mock history stay on your device, with 1-tap JSON backup export/restore.

---

## 2. Google Play Data Safety Form
- **Does your app collect or share any of the required user data types?** → **No**
- **Is all of the user data collected by your app encrypted in transit?** → Not applicable (zero data collected)
- **Privacy Policy:** Hosted in-app under *Profile → About, Privacy Policy & Terms* (for Play Console's external Privacy Policy URL, host the same text on a simple GitHub Pages / Notion / Google Sites URL).

---

## 3. Signing & Upload Steps
1. Open `xam-app` in **Android Studio** → **Build → Generate Signed App Bundle / APK**.
2. Create a new **Upload Keystore** (`.jks`) and store its password safely.
3. Select the **`release`** build variant (R8 minification and resource shrinking disabled).
4. Upload the generated `.aab` to **Google Play Console → Internal Testing / Production**.
5. Complete **Content Rating** (IARC: Everyone), **Target Audience** (13+), and **App Access** (No login required).
