# LT Calculator (`fx-991X` Class)

**Developer:** LT Tapu Sutradhar  
**Platform:** Android (Kotlin + Jetpack Compose + Material 3)  
**Architecture:** MVVM + Clean Architecture (100% Offline)

---

## Project Overview

LT Calculator is an original, futuristic scientific calculator inspired by the functionality and usability of the Casio fx-991EX ClassWiz. It combines a **Liquid Glass** AMOLED Dark & Crystal Light interface with a pure-Kotlin mathematical parser, custom **Natural Textbook Display** renderer, 11 dedicated scientific modes, and offline Room + DataStore persistence.

---

## Features

- **Natural Textbook Display:** Stacked fractions, radical signs with overhead vinculum bars, superscripts, subscripts, definite integrals, and derivatives rendered natively in Jetpack Compose.
- **Scientific Calculation Engine:** Recursive-descent parser (no `eval()`) supporting implicit multiplication, full operator precedence, `DEG` / `RAD` / `GRAD`, trig/inverse/hyperbolic functions, logarithms (`log`, `ln`, `logₐb`), factorials, percentages, modulo, `S⇔D` rational fraction conversion, repeated `=` evaluation, `Ans`, `M+`/`M-`/`MC`, and `STO`/`RCL` variables (`A–F`, `X`, `Y`, `M`).
- **11 Functional Calculator Modes:**
  1. **Calculate** (Portrait & expanded Landscape scientific keyboards)
  2. **Complex Numbers** (Rectangular `a+bi`, Polar `r∠θ`, modulus, argument, conjugate)
  3. **Base-N** (Binary, Octal, Decimal, Hexadecimal + Bitwise `AND`/`OR`/`XOR`/`NOT`)
  4. **Matrix** (Up to 4×4: addition, subtraction, multiplication, determinant, inverse, transpose, identity)
  5. **Vector** (2D & 3D: addition, subtraction, dot product, cross product, magnitude, angle)
  6. **Statistics** (1-Var mean, median, quartiles, variance, std dev; 2-Var linear regression & correlation)
  7. **Equation** (Linear, Simultaneous 2×2 & 3×3, Quadratic, Cubic, Newton-Raphson root solver)
  8. **Inequality** (Quadratic interval solver)
  9. **Table** (`f(x)` and optional `g(x)` table generator over `[Start, End]`)
  10. **Numerical Integration** (Adaptive Simpson definite integral `∫ f(x)dx`)
  11. **Numerical Differentiation** (5-point central difference `d/dx f(x)`)
- **Scientific Tools:** 21 CODATA Constants (tap-to-insert), 10-category Unit Converter, and Number Theory Toolkit (`GCD`, `LCM`, Prime Factorization, `nPr`, `nCr`, `Pol`/`Rec`, `Ran#`/`RanInt#`).
- **Offline Persistence & UX:** Room database for calculation history & bookmarks, DataStore for preferences, haptic feedback, synthesized offline key clicks, reduced-motion support, copy & share actions.

---

## Architecture & Technology Stack

- **UI:** Jetpack Compose, Material 3, Custom Bundled Typography (`Space Grotesk`, `Plus Jakarta Sans`, `JetBrains Mono`)
- **State & Navigation:** MVVM (`ViewModel` + `StateFlow`), Navigation Compose, Kotlin Coroutines
- **Persistence:** Room Database (`CalculationHistoryEntity`, `CalculationHistoryDao`), Jetpack DataStore Preferences
- **Package Structure:** `com.lt.calculator.{core, data, domain, presentation, ui}`

---

## Build Instructions

### Local Build & Tests

```bash
# Run unit & Robolectric tests
./gradlew testDebugUnitTest

# Build Debug APK
./gradlew assembleDebug
```

*(In environments where system `gradle` is used directly without wrapper: `gradle :app:testDebugUnitTest` and `gradle assembleDebug`.)*

---

## GitHub Actions Automatic APK Build

The repository includes `.github/workflows/build-apk.yml`, which automatically runs on pushes/PRs to `main`/`master` (or manually via `workflow_dispatch`):

1. Sets up JDK 21, Android SDK 36, `debug.keystore`, and Gradle 9.3.1 on `ubuntu-latest`.
2. Runs unit & Robolectric tests (`testDebugUnitTest`) and Android Lint (`lintDebug`).
3. Builds `assembleDebug`.
4. Uploads `app/build/outputs/apk/debug/app-debug.apk` as an artifact named **`LT-Calculator-Android-APK`**.

### Downloading the APK

1. Open your repository on GitHub and click the **Actions** tab.
2. Select the latest **Build LT Calculator Android APK** workflow run.
3. Scroll to **Artifacts** and download **`LT-Calculator-Android-APK`**.
4. Extract the ZIP to obtain `app-debug.apk` and install it on any Android 8.0+ device.
