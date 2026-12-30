package com.nguyendinhhuy.utils;

public class AppUtils {
    /**
     * Calculates basic arithmetic operation between two numbers.
     *
     * @param a  First number
     * @param b  Second number
     * @param op Operator string ("+", "-", "*", "/")
     * @return Calculation result as double
     * @throws ArithmeticException if division by zero occurs
     */
    public static double doSimpleMath(double a, double b, String op) {
        switch (op) {
            case "+":
                return a + b;
            case "-":
                return a - b;
            case "*":
                return a * b;
            case "/":
                if (b == 0) {
                    throw new ArithmeticException("Không thể chia cho 0");
                }
                return a / b;
            default:
                throw new IllegalArgumentException("Phép tính không hợp lệ: " + op);
        }
    }
}
