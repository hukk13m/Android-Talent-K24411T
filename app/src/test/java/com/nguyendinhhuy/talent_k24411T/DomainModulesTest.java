package com.nguyendinhhuy.talent_k24411T;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.nguyendinhhuy.talent_k24411T.domain.CalculatorEngine;
import com.nguyendinhhuy.talent_k24411T.domain.CalculatorEngine.Operator;
import com.nguyendinhhuy.talent_k24411T.domain.SimpleMathCalculator;
import com.nguyendinhhuy.talent_k24411T.domain.TaxCalculator;

import org.junit.Test;

public class DomainModulesTest {

    @Test
    public void calculator_basicAdditionAndRepeatEquals() {
        CalculatorEngine calc = new CalculatorEngine();
        calc.inputDigit(5);
        calc.applyOperator(Operator.ADD);
        calc.inputDigit(8);
        CalculatorEngine.State s1 = calc.evaluate();
        assertEquals("13", s1.displayText);
        assertEquals("5 + 8 =", s1.expressionText);
        assertEquals(1, s1.history.size());

        // Repeat '=' adds 8 again like Windows 11 Calculator
        CalculatorEngine.State s2 = calc.evaluate();
        assertEquals("21", s2.displayText);
        assertEquals("13 + 8 =", s2.expressionText);
    }

    @Test
    public void calculator_decimalPrecisionAndUnaryOps() {
        CalculatorEngine calc = new CalculatorEngine();
        calc.inputDigit(0);
        calc.inputDecimal();
        calc.inputDigit(1);
        calc.applyOperator(Operator.ADD);
        calc.inputDigit(0);
        calc.inputDecimal();
        calc.inputDigit(2);
        assertEquals("0.3", calc.evaluate().displayText);

        calc.clearAll();
        calc.inputDigit(9);
        assertEquals("81", calc.applySquare().displayText);
        assertEquals("9", calc.applySqrt().displayText);
        assertEquals("0.25", calc.clearAll().displayText.equals("0")
                ? runReciprocal(calc, 4).displayText : "");
    }

    private CalculatorEngine.State runReciprocal(CalculatorEngine calc, int digit) {
        calc.inputDigit(digit);
        return calc.applyReciprocal();
    }

    @Test
    public void calculator_percentAndDivideByZeroAndMemory() {
        CalculatorEngine calc = new CalculatorEngine();
        // 200 + 10% = 220
        calc.inputDigit(2);
        calc.inputDigit(0);
        calc.inputDigit(0);
        calc.applyOperator(Operator.ADD);
        calc.inputDigit(1);
        calc.inputDigit(0);
        assertEquals("20", calc.applyPercent().displayText);
        assertEquals("220", calc.evaluate().displayText);

        // Memory MS, M+, M-, MR, MC
        assertFalse(calc.getState().hasMemory);
        calc.memoryStore();
        assertTrue(calc.getState().hasMemory);
        calc.clearEntry();
        calc.inputDigit(5);
        calc.memoryAdd();
        calc.clearAll();
        assertEquals("225", calc.memoryRecall().displayText);
        calc.memoryClear();
        assertFalse(calc.getState().hasMemory);

        // Division by zero recovers cleanly on next digit
        calc.clearAll();
        calc.inputDigit(7);
        calc.applyOperator(Operator.DIVIDE);
        calc.inputDigit(0);
        CalculatorEngine.State err = calc.evaluate();
        assertTrue(err.isError);
        assertEquals("Cannot divide by zero", err.displayText);

        CalculatorEngine.State recovered = calc.inputDigit(4);
        assertFalse(recovered.isError);
        assertEquals("4", recovered.displayText);
    }

    @Test
    public void taxCalculator_simpleAndFullAndHighSalaryNoOverflow() {
        // Simple progressive tier test: 10M -> 10M * 10% - 250k = 750k
        TaxCalculator.TaxResult simple = TaxCalculator.calculateSimple(10_000_000L);
        assertEquals(750_000L, simple.taxAmount);
        assertEquals(9_250_000L, simple.netSalary);

        // Full test: 80M gross, 6 dependents
        // BHXH/BHYT: 46.8M * 9.5% = 4,446,000; BHTN: 80M * 1% = 800,000 -> total ins = 5,246,000
        // Family: 11M + 6 * 4.4M = 37,400,000
        // Taxable: 80,000,000 - 42,646,000 = 37,354,000 (tier 25%: *0.25 - 3,250,000 = 6,088,500)
        TaxCalculator.TaxResult full = TaxCalculator.calculateFull(80_000_000L, 6);
        assertEquals(5_246_000L, full.totalInsurance);
        assertEquals(37_400_000L, full.totalFamilyDeductions);
        assertEquals(37_354_000L, full.taxableIncome);
        assertEquals(6_088_500L, full.taxAmount);
        assertEquals(80_000_000L - 5_246_000L - 6_088_500L, full.netSalary);

        // Very high salary > Integer.MAX_VALUE (3 billion VND) does not overflow
        TaxCalculator.TaxResult billionaire = TaxCalculator.calculateFull(3_000_000_000L, 0);
        assertTrue(billionaire.taxAmount > 0L);
        assertTrue(billionaire.netSalary > 0L);
        assertEquals(3_000_000_000L, billionaire.netSalary + billionaire.taxAmount + billionaire.totalInsurance);
    }

    @Test
    public void simpleMathCalculator_allOpsAndDivideByZero() {
        assertEquals("12", SimpleMathCalculator.compute(7, 5, SimpleMathCalculator.Operation.ADD).formatted);
        assertEquals("2", SimpleMathCalculator.compute(7, 5, SimpleMathCalculator.Operation.SUBTRACT).formatted);
        assertEquals("35", SimpleMathCalculator.compute(7, 5, SimpleMathCalculator.Operation.MULTIPLY).formatted);
        assertEquals("2.5", SimpleMathCalculator.compute(5, 2, SimpleMathCalculator.Operation.DIVIDE).formatted);
        assertFalse(SimpleMathCalculator.compute(5, 0, SimpleMathCalculator.Operation.DIVIDE).success);
    }
}
