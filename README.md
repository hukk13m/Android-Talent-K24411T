# Tax Amount Full Topping App (Vietnam PIT 7-Tier)

- **Student:** Nguyễn Đình Huy (`K244111403`)
- **Branch:** `tax-amount-full-topping` (Launches directly into `AmountTaxActivity`)

## Features
- Luxury Obsidian & Gold Fintech UI with quick salary presets (`15M`, `30M`, `50M`, `80M`), dependent stepper (`−`/`+`), animated result highlight card, and exit confirmation dialog.
- Two calculation modes via `domain/TaxCalculator.java` (64-bit `long`, no integer overflow):
  - **Simple Mode:** Direct 7-tier progressive PIT table.
  - **Full Topping Mode:** Compulsory insurance 10.5% (BHXH+BHYT 9.5% capped at 46.8M, BHTN 1% capped at 99.2M), family deductions (11M personal + 4.4M/dependent), taxable income (TNTT), PIT payable, effective tax rate, and Net salary received.
- Detailed tax & deduction breakdown card with formatted VND currency (`#,### ₫`).
- Multi-language support (`en`, `vi`, `fr`) & JUnit unit tests in `DomainModulesTest.java`.

## Key Files
- `app/src/main/java/com/nguyendinhhuy/talent_k24411T/AmountTaxActivity.java`
- `app/src/main/java/com/nguyendinhhuy/talent_k24411T/domain/TaxCalculator.java`
- `app/src/main/res/layout/activity_amount_tax.xml`