# 🐾 PouchPals

**PouchPals** is a feature-rich, beautifully animated, and artistic Jetpack Compose Android application designed to make personal finance tracking engaging, playful, and intuitive.

---

## ✨ Key Features

### 1. 🏆 PouchPals Ranker (Spending Comparison & Ranking Analyzer)
- **Multi-Scope Financial Leaderboard**: Instantly scan and rank spending across **Weeks**, **Months**, or **Years** sorted strictly from highest to lowest spending.
- **Custom Alarm Clock Loading Animation**: Features a custom vibrating alarm clock animation (`loading.png`) that wiggles left and right for 2 seconds.
- **Dynamic Year & Month Filters**: System-detected year and month chips with an "All Months" option and a "Reset to Current" shortcut.

### 2. 🎨 Artistic Onboarding & Setup Wizard
- **Welcome Landing**: An immersive introductory landing screen featuring custom background art, app logo, and minimalist navigation.
- **3-Step Setup Wizard**:
  - **Step 1**: Personal Information (Name, Age, Profession) + Starting Bank Balance & Multi-Currency selection.
  - **Step 2**: Companion Avatar Selection featuring unique mascot characters laid out in a responsive grid.
  - **Step 3**: Theme Palette Selection with instant theme switching.

### 3. 🌈 Dynamic Multi-Palette Theme Engine
- Includes **6 distinct handcrafted color palettes** (3 dark themes: *Artistic Dark, Cyber Emerald, Midnight Coral* & 3 light themes: *Pastel Spring, Sunrise Rose, Minimal Blue*).
- Instant theme-switching across all UI elements, bottom bar action buttons, and trend curves.

### 4. 🪙 Flexible Multi-Currency Support
- Supports global currencies: **₱ (Peso), $ (Dollar), € (Euro), £ (Pound), ¥ (Yen), ₹ (Rupee), C$, A$, and ₩ (Won)** formatted dynamically across all balances and transaction entries.

### 5. 📈 Interactive Visual Analytics & Sparklines
- **Home Trend Chart**: Toggle between **Spent** (Expenses) and **Income** trend lines across Weekly, Monthly, or Yearly ranges with cubic smooth Bézier curves and gradient fills.
- **Category Sparklines**: History and category detail views feature functional, smooth sparkline line diagrams starting from a bottom baseline.

### 6. 🗂️ Excel / CSV Statement Export
- Export complete transaction histories and financial summaries instantly into a formatted `.csv` statement file ready for sharing.

### 7. 🔒 Reliable Local Persistence & Clean State
- Built with robust JSON serialization for zero-crash, instant local data persistence.

---

## 🛠️ Tech Stack & Architecture

- **UI Framework**: Jetpack Compose & Material 3 (Declarative UI, Custom Canvas Drawing, AnimatedContent).
- **Architecture**: MVVM (Model-View-ViewModel) with AndroidViewModel and StateFlow reactive state management.
- **Language**: Kotlin 100% (Coroutines & Flows).
- **Storage**: Local JSON persistence via SharedPreferences.

---

## 🚀 Getting Started

1. Clone or open the project in **Android Studio**.
2. Sync project with Gradle files.
3. Run the app on an Android Emulator or physical device (`API 24+`).
