package com.nguyendinhhuy.talent_k24411T.domain;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Pure in-process calculation module mirroring Windows 11 Standard Calculator semantics.
 * Supports chained binary operations, repeated '=', unary operations (1/x, x^2, sqrt, %, +/-),
 * memory register stack (MC, MR, M+, M-, MS), and calculation history.
 */
public final class CalculatorEngine {

    public enum Operator {
        ADD("+"),
        SUBTRACT("\u2212"),
        MULTIPLY("\u00D7"),
        DIVIDE("\u00F7");

        private final String symbol;

        Operator(String symbol) {
            this.symbol = symbol;
        }

        public String getSymbol() {
            return symbol;
        }
    }

    public static final class HistoryEntry {
        public final String expression;
        public final String formattedResult;
        public final BigDecimal rawResult;

        public HistoryEntry(String expression, String formattedResult, BigDecimal rawResult) {
            this.expression = expression;
            this.formattedResult = formattedResult;
            this.rawResult = rawResult;
        }
    }

    public static final class State {
        public final String displayText;
        public final String expressionText;
        public final boolean hasMemory;
        public final boolean isError;
        public final List<HistoryEntry> history;
        public final List<BigDecimal> memoryStack;

        public State(String displayText,
                     String expressionText,
                     boolean hasMemory,
                     boolean isError,
                     List<HistoryEntry> history,
                     List<BigDecimal> memoryStack) {
            this.displayText = displayText;
            this.expressionText = expressionText;
            this.hasMemory = hasMemory;
            this.isError = isError;
            this.history = history;
            this.memoryStack = memoryStack;
        }
    }

    private static final int MAX_INPUT_DIGITS = 16;
    private static final MathContext MC = MathContext.DECIMAL64;
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal MIN_NORMAL = new BigDecimal("0.0001");
    private static final BigDecimal MAX_NORMAL = new BigDecimal("9999999999999999");

    private String currentInput = "0";
    private boolean isTyping = false;
    private boolean justEvaluated = false;
    private boolean hasUnaryOverride = false;

    private BigDecimal accumulator = null;
    private Operator pendingOperator = null;
    private Operator lastOperator = null;
    private BigDecimal lastOperand = null;

    private String expressionText = "";
    private String errorMessage = null;

    private final List<BigDecimal> memoryStack = new ArrayList<>();
    private final List<HistoryEntry> history = new ArrayList<>();

    public State getState() {
        String display = errorMessage != null ? errorMessage : formatDisplay(currentInput, isTyping);
        return new State(
                display,
                expressionText,
                !memoryStack.isEmpty(),
                errorMessage != null,
                Collections.unmodifiableList(new ArrayList<>(history)),
                Collections.unmodifiableList(new ArrayList<>(memoryStack))
        );
    }

    public State inputDigit(int digit) {
        if (digit < 0 || digit > 9) return getState();
        if (errorMessage != null) {
            clearAll();
        }
        if (justEvaluated) {
            expressionText = "";
            accumulator = null;
            pendingOperator = null;
            justEvaluated = false;
            hasUnaryOverride = false;
        }
        if (!isTyping) {
            currentInput = String.valueOf(digit);
            isTyping = true;
            hasUnaryOverride = false;
        } else {
            if (countDigits(currentInput) >= MAX_INPUT_DIGITS) {
                return getState();
            }
            if ("0".equals(currentInput)) {
                currentInput = String.valueOf(digit);
            } else if ("-0".equals(currentInput)) {
                currentInput = "-" + digit;
            } else {
                currentInput += digit;
            }
        }
        return getState();
    }

    public State inputDecimal() {
        if (errorMessage != null) {
            clearAll();
        }
        if (justEvaluated) {
            expressionText = "";
            accumulator = null;
            pendingOperator = null;
            justEvaluated = false;
            hasUnaryOverride = false;
        }
        if (!isTyping) {
            currentInput = "0.";
            isTyping = true;
            hasUnaryOverride = false;
        } else if (!currentInput.contains(".")) {
            currentInput += ".";
        }
        return getState();
    }

    public State toggleSign() {
        if (errorMessage != null) {
            clearAll();
            return getState();
        }
        BigDecimal current = parseCurrent();
        if (current.compareTo(BigDecimal.ZERO) == 0) {
            return getState();
        }
        if (isTyping) {
            if (currentInput.startsWith("-")) {
                currentInput = currentInput.substring(1);
            } else {
                currentInput = "-" + currentInput;
            }
        } else {
            BigDecimal negated = current.negate();
            currentInput = toPlainCanonical(negated);
            if (justEvaluated) {
                expressionText = "negate(" + formatNumber(current) + ")";
                accumulator = negated;
                hasUnaryOverride = true;
            }
        }
        return getState();
    }

    public State backspace() {
        if (errorMessage != null) {
            return clearAll();
        }
        if (justEvaluated) {
            expressionText = "";
            return getState();
        }
        if (!isTyping) {
            return getState();
        }
        if (currentInput.length() <= 1 || (currentInput.length() == 2 && currentInput.startsWith("-"))) {
            currentInput = "0";
            isTyping = false;
        } else {
            currentInput = currentInput.substring(0, currentInput.length() - 1);
            if ("-0".equals(currentInput) || "-".equals(currentInput)) {
                currentInput = "0";
                isTyping = false;
            }
        }
        return getState();
    }

    public State clearEntry() {
        if (errorMessage != null) {
            return clearAll();
        }
        currentInput = "0";
        isTyping = false;
        if (justEvaluated) {
            expressionText = "";
            accumulator = null;
            pendingOperator = null;
            justEvaluated = false;
        }
        hasUnaryOverride = false;
        return getState();
    }

    public State clearAll() {
        currentInput = "0";
        isTyping = false;
        justEvaluated = false;
        hasUnaryOverride = false;
        accumulator = null;
        pendingOperator = null;
        lastOperator = null;
        lastOperand = null;
        expressionText = "";
        errorMessage = null;
        return getState();
    }

    public State applyOperator(Operator operator) {
        if (errorMessage != null) {
            return getState();
        }

        BigDecimal current = parseCurrent();

        if (pendingOperator != null && (isTyping || hasUnaryOverride) && !justEvaluated) {
            BigDecimal computed = computeBinary(accumulator, current, pendingOperator);
            if (errorMessage != null) {
                return getState();
            }
            accumulator = computed;
            currentInput = toPlainCanonical(computed);
        } else {
            accumulator = current;
        }

        pendingOperator = operator;
        isTyping = false;
        justEvaluated = false;
        hasUnaryOverride = false;
        expressionText = formatNumber(accumulator) + " " + operator.getSymbol();
        return getState();
    }

    public State applyPercent() {
        if (errorMessage != null) {
            return getState();
        }
        BigDecimal current = parseCurrent();
        BigDecimal result;
        if (pendingOperator == null || accumulator == null) {
            result = BigDecimal.ZERO;
            expressionText = "0";
        } else if (pendingOperator == Operator.ADD || pendingOperator == Operator.SUBTRACT) {
            result = accumulator.multiply(current, MC).divide(HUNDRED, MC);
            expressionText = formatNumber(accumulator) + " " + pendingOperator.getSymbol() + " " + formatNumber(result);
        } else {
            result = current.divide(HUNDRED, MC);
            expressionText = formatNumber(accumulator) + " " + pendingOperator.getSymbol() + " " + formatNumber(result);
        }
        currentInput = toPlainCanonical(result);
        isTyping = false;
        hasUnaryOverride = true;
        return getState();
    }

    public State applyReciprocal() {
        if (errorMessage != null) {
            return getState();
        }
        BigDecimal current = parseCurrent();
        String label = "1/(" + formatNumber(current) + ")";
        if (current.compareTo(BigDecimal.ZERO) == 0) {
            triggerError("Cannot divide by zero", label);
            return getState();
        }
        BigDecimal result = BigDecimal.ONE.divide(current, MC);
        applyUnaryResult(result, label);
        return getState();
    }

    public State applySquare() {
        if (errorMessage != null) {
            return getState();
        }
        BigDecimal current = parseCurrent();
        String label = "sqr(" + formatNumber(current) + ")";
        BigDecimal result = current.multiply(current, MC);
        applyUnaryResult(result, label);
        return getState();
    }

    public State applySqrt() {
        if (errorMessage != null) {
            return getState();
        }
        BigDecimal current = parseCurrent();
        String label = "\u221A(" + formatNumber(current) + ")";
        if (current.compareTo(BigDecimal.ZERO) < 0) {
            triggerError("Invalid input", label);
            return getState();
        }
        double sqrtVal = Math.sqrt(current.doubleValue());
        if (Double.isNaN(sqrtVal) || Double.isInfinite(sqrtVal)) {
            triggerError("Invalid input", label);
            return getState();
        }
        BigDecimal result = new BigDecimal(sqrtVal, MC);
        applyUnaryResult(result, label);
        return getState();
    }

    public State evaluate() {
        if (errorMessage != null) {
            return clearAll();
        }

        BigDecimal current = parseCurrent();

        if (pendingOperator != null && accumulator != null) {
            BigDecimal left = accumulator;
            Operator op = pendingOperator;
            BigDecimal right = current;
            String expr = formatNumber(left) + " " + op.getSymbol() + " " + formatNumber(right) + " =";
            BigDecimal result = computeBinary(left, right, op);
            if (errorMessage != null) {
                expressionText = expr;
                return getState();
            }
            lastOperator = op;
            lastOperand = right;
            pendingOperator = null;
            accumulator = result;
            currentInput = toPlainCanonical(result);
            expressionText = expr;
            isTyping = false;
            justEvaluated = true;
            hasUnaryOverride = false;
            recordHistory(expr, result);
            return getState();
        }

        if (justEvaluated && lastOperator != null && lastOperand != null) {
            BigDecimal left = current;
            BigDecimal result = computeBinary(left, lastOperand, lastOperator);
            if (errorMessage != null) {
                return getState();
            }
            String expr = formatNumber(left) + " " + lastOperator.getSymbol() + " " + formatNumber(lastOperand) + " =";
            accumulator = result;
            currentInput = toPlainCanonical(result);
            expressionText = expr;
            isTyping = false;
            recordHistory(expr, result);
            return getState();
        }

        String expr = formatNumber(current) + " =";
        expressionText = expr;
        currentInput = toPlainCanonical(current);
        isTyping = false;
        justEvaluated = true;
        recordHistory(expr, current);
        return getState();
    }

    public State memoryClear() {
        memoryStack.clear();
        return getState();
    }

    public State memoryRecall() {
        if (memoryStack.isEmpty()) return getState();
        if (errorMessage != null) {
            clearAll();
        }
        BigDecimal top = memoryStack.get(0);
        currentInput = toPlainCanonical(top);
        isTyping = false;
        hasUnaryOverride = true;
        if (justEvaluated) {
            expressionText = "";
            justEvaluated = false;
        }
        return getState();
    }

    public State memoryAdd() {
        if (errorMessage != null) return getState();
        BigDecimal current = parseCurrent();
        if (memoryStack.isEmpty()) {
            memoryStack.add(0, current);
        } else {
            memoryStack.set(0, memoryStack.get(0).add(current, MC));
        }
        isTyping = false;
        return getState();
    }

    public State memorySubtract() {
        if (errorMessage != null) return getState();
        BigDecimal current = parseCurrent();
        if (memoryStack.isEmpty()) {
            memoryStack.add(0, current.negate());
        } else {
            memoryStack.set(0, memoryStack.get(0).subtract(current, MC));
        }
        isTyping = false;
        return getState();
    }

    public State memoryStore() {
        if (errorMessage != null) return getState();
        memoryStack.add(0, parseCurrent());
        isTyping = false;
        return getState();
    }

    public State clearHistory() {
        history.clear();
        return getState();
    }

    public State restoreFromHistory(HistoryEntry entry) {
        if (entry == null) return getState();
        clearAll();
        currentInput = toPlainCanonical(entry.rawResult);
        expressionText = entry.expression;
        justEvaluated = true;
        return getState();
    }

    private void applyUnaryResult(BigDecimal result, String label) {
        if (pendingOperator != null && accumulator != null) {
            expressionText = formatNumber(accumulator) + " " + pendingOperator.getSymbol() + " " + label;
        } else {
            expressionText = label;
            justEvaluated = true;
        }
        currentInput = toPlainCanonical(result);
        isTyping = false;
        hasUnaryOverride = true;
    }

    private BigDecimal computeBinary(BigDecimal left, BigDecimal right, Operator op) {
        switch (op) {
            case ADD:
                return left.add(right, MC);
            case SUBTRACT:
                return left.subtract(right, MC);
            case MULTIPLY:
                return left.multiply(right, MC);
            case DIVIDE:
                if (right.compareTo(BigDecimal.ZERO) == 0) {
                    triggerError("Cannot divide by zero", expressionText);
                    return BigDecimal.ZERO;
                }
                return left.divide(right, MC);
            default:
                return right;
        }
    }

    private void triggerError(String message, String expr) {
        errorMessage = message;
        expressionText = expr;
        isTyping = false;
        justEvaluated = false;
        pendingOperator = null;
        accumulator = null;
    }

    private void recordHistory(String expr, BigDecimal result) {
        history.add(0, new HistoryEntry(expr, formatNumber(result), result));
        if (history.size() > 30) {
            history.remove(history.size() - 1);
        }
    }

    private BigDecimal parseCurrent() {
        try {
            if (currentInput == null || currentInput.isEmpty() || "-".equals(currentInput) || ".".equals(currentInput)) {
                return BigDecimal.ZERO;
            }
            return new BigDecimal(currentInput);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    private static int countDigits(String s) {
        int count = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') count++;
        }
        return count;
    }

    private static String toPlainCanonical(BigDecimal value) {
        if (value.compareTo(BigDecimal.ZERO) == 0) {
            return "0";
        }
        return value.stripTrailingZeros().toPlainString();
    }

    public static String formatNumber(BigDecimal value) {
        if (value == null || value.compareTo(BigDecimal.ZERO) == 0) {
            return "0";
        }
        BigDecimal normalized = value.round(MC).stripTrailingZeros();
        BigDecimal abs = normalized.abs();

        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.US);
        if (abs.compareTo(MAX_NORMAL) > 0 || (abs.compareTo(BigDecimal.ZERO) > 0 && abs.compareTo(MIN_NORMAL) < 0)) {
            DecimalFormat sci = new DecimalFormat("0.##########E0", symbols);
            sci.setRoundingMode(RoundingMode.HALF_UP);
            return sci.format(normalized).replace("E", "e");
        }

        String plain = normalized.toPlainString();
        return addGroupingToPlainString(plain);
    }

    private static String formatDisplay(String raw, boolean preserveRawTyping) {
        if (raw == null || raw.isEmpty()) return "0";
        if (!preserveRawTyping) {
            try {
                return formatNumber(new BigDecimal(raw));
            } catch (NumberFormatException ignored) {
                return raw;
            }
        }
        return addGroupingToPlainString(raw);
    }

    private static String addGroupingToPlainString(String plain) {
        boolean negative = plain.startsWith("-");
        String unsigned = negative ? plain.substring(1) : plain;

        int dotIndex = unsigned.indexOf('.');
        String intPart = dotIndex >= 0 ? unsigned.substring(0, dotIndex) : unsigned;
        String fracPart = dotIndex >= 0 ? unsigned.substring(dotIndex) : "";

        StringBuilder grouped = new StringBuilder();
        int len = intPart.length();
        for (int i = 0; i < len; i++) {
            if (i > 0 && (len - i) % 3 == 0) {
                grouped.append(',');
            }
            grouped.append(intPart.charAt(i));
        }
        if (negative) {
            grouped.insert(0, '-');
        }
        grouped.append(fracPart);
        return grouped.toString();
    }
}
