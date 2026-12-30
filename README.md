# Tax Amount Full Topping App (Smart Taxer UI — Vietnam PIT 7-Tier)

- **Student:** Nguyễn Đình Huy (`K244111403`)
- **Branch:** `tax-amount-full-topping` (Launches directly into `AmountTaxActivity`)

## Features
- **Smart Taxer Dark & Coral UI:** Jet obsidian background (`#0B0B0D`), greeting header with avatar/notification pill, Net Income & Tax Summary dark hero card with mode switcher (`Full Topping ▾` / `Simple ▾`).
- **Live Layered Coral Area Chart (`ui/TaxProgressChartView.java`):** Custom Canvas visualization with dashed guide grid (`0 / 50 / 100`), layered coral bands, green milestone dot, and floating coral tax callout pill.
- **Side-by-Side Breakdown Cards:** Signature coral PIT Tax card paired with light platinum Compulsory Insurance & Family Deductions card.
- **Complete Vietnam PIT Engine (`domain/TaxCalculator.java`):** 64-bit `long` precision (no overflow), Simple & Full Topping modes (10.5% insurance with statutory caps, 11M personal + 4.4M/dependent deductions, 7 progressive tiers), quick salary presets (`15M/30M/50M/80M`), dependent stepper, and exit confirmation dialog.
- Multi-language support (`en`, `vi`, `fr`) & JUnit unit tests in `DomainModulesTest.java`.

## Key Files
- `app/src/main/java/com/nguyendinhhuy/talent_k24411T/AmountTaxActivity.java`
- `app/src/main/java/com/nguyendinhhuy/talent_k24411T/domain/TaxCalculator.java`
- `app/src/main/java/com/nguyendinhhuy/talent_k24411T/ui/TaxProgressChartView.java`
- `app/src/main/res/layout/activity_amount_tax.xml`