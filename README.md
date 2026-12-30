# Android Programming — Talent K24411T

- **Student:** Nguyễn Đình Huy (`K244111403`)
- **Major / Faculty:** E-Commerce — Faculty of Information Systems (IS)
- **Package:** `com.nguyendinhhuy.talent_k24411T`

## Submission Branches

Each assignment has its own dedicated branch with `AndroidManifest.xml` configured so the corresponding screen launches directly on app start:

| Assignment | Branch Link | Launcher Activity |
|---|---|---|
| **Calculator App** (Windows 11 Dark Standard UI) | [`calculator-app`](https://github.com/hukk13m/Android-Talent-K24411T/tree/calculator-app) | `CalculatorActivity` |
| **Tax Amount Full Topping App** (Vietnam PIT 7-Tier) | [`tax-amount-full-topping`](https://github.com/hukk13m/Android-Talent-K24411T/tree/tax-amount-full-topping) | `AmountTaxActivity` |
| **Login Customization** (Luxury Obsidian & Gold) | [`login-customization`](https://github.com/hukk13m/Android-Talent-K24411T/tree/login-customization) | `LoginActivity` |
| **All-in-One Hub** (Main Menu) | [`main`](https://github.com/hukk13m/Android-Talent-K24411T/tree/main) | `MainFunctionActivity` |

## Highlights

- **Calculator App:** Windows 11 Dark Standard layout (`%`, `CE`, `C`, Backspace, `1/x`, `x²`, `²√x`, `÷`, `×`, `−`, `+`, `+/−`, `=`), `MC/MR/M+/M−/MS/M▾` memory stack, calculation history dialog, and pure `BigDecimal` engine (`CalculatorEngine`).
- **Tax Amount Full Topping App:** Obsidian & Gold fintech UI with Gross/Net summary, effective tax rate, quick salary presets, dependent stepper, and complete Vietnam PIT breakdown (BHXH/BHYT/BHTN 10.5% with statutory caps, 11M personal + 4.4M/dependent deductions, 7 progressive tiers) powered by `TaxCalculator`.
- **Login Customization:** Dark glassmorphism UI with floating aurora orbs, breathing logo halo, metallic gold shimmer CTA, tactile press feedback, Remember Me persistence (`SharedPreferences`), and shared `LuxuryMotionController`.
- **Additional Screens:** BMI Calculator (`MainActivity`), Simple Math (`SimpleMathActivity`), and About Us (`AboutUsActivity`).

## Build & Test

```bash
./gradlew testDebugUnitTest assembleDebug
```
