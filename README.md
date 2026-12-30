# Calculator App (Windows 11 Standard Dark Mode)

- **Student:** Nguyễn Đình Huy (`K244111403`)
- **Branch:** `calculator-app` (Launches directly into `CalculatorActivity`)

## Features
- Windows 11 Standard Dark Mode UI (`#202020` matte surface, `#3B3B3B` number keys, `#323232` function keys, `#4CC2FF` equals key, auto-sizing display, expression preview).
- Complete calculation engine (`domain/CalculatorEngine.java`) built with `BigDecimal` precision:
  - Basic operations (`+`, `−`, `×`, `÷`, `=`, repeat `=`, chained operations).
  - Unary & utility keys (`%`, `CE`, `C`, Backspace, `1/x`, `x²`, `²√x`, `+/−`, `.`).
  - Memory register stack (`MC`, `MR`, `M+`, `M−`, `MS`, `M▾`) with active/disabled visual states.
  - Calculation History dialog & Keep-Screen-On toggle.
- JUnit unit tests in `app/src/test/java/com/nguyendinhhuy/talent_k24411T/DomainModulesTest.java`.

## Key Files
- `app/src/main/java/com/nguyendinhhuy/talent_k24411T/CalculatorActivity.java`
- `app/src/main/java/com/nguyendinhhuy/talent_k24411T/domain/CalculatorEngine.java`
- `app/src/main/res/layout/activity_calculator.xml`