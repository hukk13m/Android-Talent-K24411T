package com.nguyendinhhuy.talent_k24411T.domain;

import java.math.BigDecimal;

/**
 * Pure in-process binary arithmetic module for SimpleMathActivity.
 */
public final class SimpleMathCalculator {

    public enum Operation {
        ADD("+"),
        SUBTRACT("-"),
        MULTIPLY("\u00D7"),
        DIVIDE("\u00F7");

        private final String symbol;

        Operation(String symbol) {
            this.symbol = symbol;
        }

        public String getSymbol() {
            return symbol;
        }
    }

    public static final class MathResult {
        public final boolean success;
        public final double value;
        public final String formatted;
        public final String errorKey;

        private MathResult(boolean success, double value, String formatted, String errorKey) {
            this.success = success;
            this.value = value;
            this.formatted = formatted;
            this.errorKey = errorKey;
        }

        public static MathResult ok(double value) {
            BigDecimal bd = BigDecimal.valueOf(value);
            return new MathResult(true, value, CalculatorEngine.formatNumber(bd), null);
        }

        public static MathResult error(String errorKey) {
            return new MathResult(false, 0.0, "", errorKey);
        }
    }

    private SimpleMathCalculator() {
    }

    public static MathResult compute(double a, double b, Operation op) {
        switch (op) {
            case ADD:
                return MathResult.ok(a + b);
            case SUBTRACT:
                return MathResult.ok(a - b);
            case MULTIPLY:
                return MathResult.ok(a * b);
            case DIVIDE:
                if (b == 0.0) {
                    return MathResult.error("DIVIDE_BY_ZERO");
                }
                return MathResult.ok(a / b);
            default:
                return MathResult.error("UNKNOWN");
        }
    }
}
