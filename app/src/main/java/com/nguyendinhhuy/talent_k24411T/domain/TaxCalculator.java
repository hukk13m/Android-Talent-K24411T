package com.nguyendinhhuy.talent_k24411T.domain;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Pure in-process Vietnam Personal Income Tax (PIT) & Net Salary calculation module.
 * Uses 64-bit longs throughout to prevent integer overflow on high salaries.
 */
public final class TaxCalculator {

    public static final long CAP_BHXH_BHYT = 46_800_000L;
    public static final long CAP_BHTN = 99_200_000L;
    public static final long PERSONAL_DEDUCTION = 11_000_000L;
    public static final long DEPENDENT_DEDUCTION = 4_400_000L;

    public static final class TaxResult {
        public final long grossSalary;
        public final int dependents;
        public final boolean isFullMode;
        public final long insuranceBhxhBhyt;
        public final long insuranceBhtn;
        public final long totalInsurance;
        public final long personalDeduction;
        public final long dependentDeduction;
        public final long totalFamilyDeductions;
        public final long taxableIncome;
        public final long taxAmount;
        public final long netSalary;
        public final double effectiveTaxRate;

        public TaxResult(long grossSalary,
                         int dependents,
                         boolean isFullMode,
                         long insuranceBhxhBhyt,
                         long insuranceBhtn,
                         long personalDeduction,
                         long dependentDeduction,
                         long taxableIncome,
                         long taxAmount,
                         long netSalary) {
            this.grossSalary = grossSalary;
            this.dependents = dependents;
            this.isFullMode = isFullMode;
            this.insuranceBhxhBhyt = insuranceBhxhBhyt;
            this.insuranceBhtn = insuranceBhtn;
            this.totalInsurance = insuranceBhxhBhyt + insuranceBhtn;
            this.personalDeduction = personalDeduction;
            this.dependentDeduction = dependentDeduction;
            this.totalFamilyDeductions = personalDeduction + dependentDeduction;
            this.taxableIncome = taxableIncome;
            this.taxAmount = taxAmount;
            this.netSalary = netSalary;
            this.effectiveTaxRate = grossSalary > 0 ? (taxAmount * 100.0) / grossSalary : 0.0;
        }
    }

    private TaxCalculator() {
    }

    /**
     * Simple mode: applies the 7-tier progressive PIT table directly to gross salary
     * without insurance or family deductions.
     */
    public static TaxResult calculateSimple(long grossSalary) {
        long safeGross = Math.max(0L, grossSalary);
        long tax = calculateProgressiveTax(safeGross);
        long net = Math.max(0L, safeGross - tax);
        return new TaxResult(
                safeGross,
                0,
                false,
                0L,
                0L,
                0L,
                0L,
                safeGross,
                tax,
                net
        );
    }

    /**
     * Full mode: deducts mandatory insurance (10.5% with statutory caps) and family deductions
     * (11M personal + 4.4M per dependent) before applying the progressive PIT brackets.
     */
    public static TaxResult calculateFull(long grossSalary, int dependents) {
        long safeGross = Math.max(0L, grossSalary);
        int safeDependents = Math.max(0, dependents);

        long baseBhxh = Math.min(safeGross, CAP_BHXH_BHYT);
        long baseBhtn = Math.min(safeGross, CAP_BHTN);

        long insuranceBhxhBhyt = Math.round(baseBhxh * 0.095);
        long insuranceBhtn = Math.round(baseBhtn * 0.01);
        long totalInsurance = insuranceBhxhBhyt + insuranceBhtn;

        long dependentDeduction = safeDependents * DEPENDENT_DEDUCTION;
        long totalDeductions = PERSONAL_DEDUCTION + dependentDeduction + totalInsurance;

        long taxableIncome = Math.max(0L, safeGross - totalDeductions);
        long tax = calculateProgressiveTax(taxableIncome);
        long net = Math.max(0L, safeGross - totalInsurance - tax);

        return new TaxResult(
                safeGross,
                safeDependents,
                true,
                insuranceBhxhBhyt,
                insuranceBhtn,
                PERSONAL_DEDUCTION,
                dependentDeduction,
                taxableIncome,
                tax,
                net
        );
    }

    /**
     * 7-bracket progressive Personal Income Tax schedule (VND/month).
     */
    public static long calculateProgressiveTax(long taxableIncome) {
        if (taxableIncome <= 0L) {
            return 0L;
        }
        double tax;
        if (taxableIncome <= 5_000_000L) {
            tax = taxableIncome * 0.05;
        } else if (taxableIncome <= 10_000_000L) {
            tax = taxableIncome * 0.10 - 250_000.0;
        } else if (taxableIncome <= 18_000_000L) {
            tax = taxableIncome * 0.15 - 750_000.0;
        } else if (taxableIncome <= 32_000_000L) {
            tax = taxableIncome * 0.20 - 1_650_000.0;
        } else if (taxableIncome <= 52_000_000L) {
            tax = taxableIncome * 0.25 - 3_250_000.0;
        } else if (taxableIncome <= 80_000_000L) {
            tax = taxableIncome * 0.30 - 5_850_000.0;
        } else {
            tax = taxableIncome * 0.35 - 9_850_000.0;
        }
        return Math.max(0L, Math.round(tax));
    }

    public static String formatVnd(long amount) {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.US);
        symbols.setGroupingSeparator(',');
        DecimalFormat df = new DecimalFormat("#,###", symbols);
        return df.format(amount) + " \u20AB";
    }
}
