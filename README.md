# Android Programming — Talent K24411T

- **Student:** Nguyễn Đình Huy (`K244111403`)
- **Major / Faculty:** E-Commerce — Faculty of Information Systems (IS)
- **Package:** `com.nguyendinhhuy.talent_k24411T`

## Submission Branches

Each assignment has its own dedicated branch with `AndroidManifest.xml` configured so the corresponding screen launches directly on app start:

| Assignment | Branch Link | Launcher Activity |
|---|---|---|
| **Calculator App** (Windows 11 Dark Standard UI) | [`calculator-app`](https://github.com/hukk13m/Android-Talent-K24411T/tree/calculator-app) | `CalculatorActivity` |
| **Tax Amount Full Topping App** (Smart Taxer Dark & Coral UI) | [`tax-amount-full-topping`](https://github.com/hukk13m/Android-Talent-K24411T/tree/tax-amount-full-topping) | `AmountTaxActivity` |
| **Login Customization** (Neon Green Dark Login & Sign Up) | [`login-customization`](https://github.com/hukk13m/Android-Talent-K24411T/tree/login-customization) | `LoginActivity` |
| **All-in-One Hub** (Main Menu) | [`main`](https://github.com/hukk13m/Android-Talent-K24411T/tree/main) | `MainFunctionActivity` |

## Highlights

- **Calculator App:** Windows 11 Dark Standard layout (`%`, `CE`, `C`, Backspace, `1/x`, `x²`, `²√x`, `÷`, `×`, `−`, `+`, `+/−`, `=`), `MC/MR/M+/M−/MS/M▾` memory stack, calculation history dialog, and pure `BigDecimal` engine (`CalculatorEngine`).
- **Tax Amount Full Topping App:** Smart Taxer Dark & Coral fintech dashboard featuring greeting header, Net Income & Tax Summary hero card, live custom layered coral area chart (`TaxProgressChartView`) with green milestone marker & callout pill, side-by-side Coral PIT & Light Platinum Insurance cards, quick salary presets, dependent stepper, and 64-bit Vietnam PIT 7-tier `TaxCalculator`.
- **Login Customization:** Minimal Neon Green Dark UI with seamless **Login ↔ Sign Up** mode switching, circular green sync emblem, top-labeled dark inputs, password eye visibility toggle, Remember Me persistence (`SharedPreferences`), full-width `#22E564` CTA button, and 4 social icon tiles (Google, Facebook, Apple, Instagram).
- **Additional Screens:** BMI Calculator (`MainActivity`), Simple Math (`SimpleMathActivity`), and About Us (`AboutUsActivity`).

## Build & Test

```bash
./gradlew testDebugUnitTest assembleDebug
```
