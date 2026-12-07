# 🐾 PouchPals

**PouchPals** is a feature-rich, beautifully animated, and artistic Jetpack Compose Android application designed to make personal finance tracking engaging, playful, and intuitive.

---

## ✨ Key Features

### 1. 🎨 Artistic Onboarding & Setup Wizard
- **Welcome Landing**: An immersive introductory landing screen featuring the custom cartoon background, app logo, and minimalist arrow navigation.
- **3-Step Setup Wizard**:
  - **Step 1**: Personal Information (Name, Age, Profession) + Starting Bank Balance (automatically recorded as an **Initial Deposit** income transaction) & Multi-Currency selection.
  - **Step 2**: Companion Avatar Selection featuring unique mascot characters (Kuma the Shiba Dog, Mochi the Calico Cat, Bandit the Skunk, Truffle the Pig, Bao the Panda, Ember the Red Panda, Acorn the Squirrel, and Fenn the Fox) laid out in a responsive grid.
  - **Step 3**: Theme Palette Selection with **Live & Immediate Preview** enabling instant theme switching.

### 2. 🌈 Dynamic Multi-Palette Theme Engine
- Includes **6 distinct handcrafted color palettes** (3 dark themes: *Artistic Dark, Cyber Emerald, Midnight Coral* & 3 light themes: *Pastel Spring, Sunrise Rose, Minimal Blue*).
- Instant theme-switching across all UI elements, bottom bar action buttons (FABs), trend canvas curves, and dialogs.

### 3. 🪙 Flexible Multi-Currency Support
- Supports global currencies: **₱ (Peso), $ (Dollar), € (Euro), £ (Pound), ¥ (Yen), ₹ (Rupee), C$, A$, and ₩ (Won)** formatted dynamically across all balances and transaction entries.

### 4. 📈 Interactive Visual Analytics & Sparklines
- **Home Trend Chart**: Toggle between **Spent** (Expenses) and **Income** trend lines across Weekly, Monthly, or Yearly ranges with cubic smooth Bézier curves and gradient fills.
- **Category Sparklines**: History and category detail views feature functional, smooth sparkline line diagrams starting from a bottom baseline.

### 5. 🗂️ Excel / CSV Statement Export
- Export complete transaction histories and financial summaries instantly into a formatted `.csv` statement file (with UTF-8 BOM encoding for seamless Excel compatibility) ready for sharing.

### 6. 🔒 Reliable Local Persistence & Clean State
- Built with **SharedPreferences** and robust JSON serialization for zero-crash, instant local data persistence.
- Supports data resetting with confirmation dialogs and pristine empty-slate initialization.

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
