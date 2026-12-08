package com.dino.calculator;

public class ExprParser {
    private final String expr;
    private final int base;
    private int pos = -1;
    private int ch;

    public ExprParser(String expr, int base) {
        this.expr = expr;
        this.base = base;
    }

    public long parse() {
        nextChar();
        long result = parseOr();
        if (pos < expr.length()) {
            throw new RuntimeException("Unexpected: " + (char) ch);
        }
        return result;
    }

    private void nextChar() {
        ch = (++pos < expr.length()) ? expr.charAt(pos) : -1;
    }

    private boolean eat(int charToEat) {
        if (ch == charToEat) {
            nextChar();
            return true;
        }
        return false;
    }

    // | (най-нисък приоритет)
    private long parseOr() {
        long x = parseXor();
        while (eat('|')) {
            x |= parseXor();
        }
        return x;
    }

    // ^
    private long parseXor() {
        long x = parseAnd();
        while (eat('^')) {
            x ^= parseAnd();
        }
        return x;
    }

    // &
    private long parseAnd() {
        long x = parseShift();
        while (eat('&')) {
            x &= parseShift();
        }
        return x;
    }

    // << >>
    private long parseShift() {
        long x = parseExpression();
        for (;;) {
            if (eat('<')) {
                eat('<');   // вторият '<'
                x <<= parseExpression();
            } else if (eat('>')) {
                eat('>');
                x >>>= parseExpression();   // логическо надясно
            } else {
                return x;
            }
        }
    }

    // + -
    private long parseExpression() {
        long x = parseTerm();
        for (;;) {
            if (eat('+')) x += parseTerm();
            else if (eat('-')) x -= parseTerm();
            else return x;
        }
    }

    // * /
    private long parseTerm() {
        long x = parseFactor();
        for (;;) {
            if (eat('*')) {
                x *= parseFactor();
            } else if (eat('/')) {
                long divisor = parseFactor();
                if (divisor == 0) {
                    throw new ArithmeticException("Division by zero");
                }
                x /= divisor;
            } else {
                return x;
            }
        }
    }

    // число
    private long parseFactor() {
        int startPos = this.pos;
        while (isDigitForBase((char) ch, base)) {
            nextChar();
        }
        if (startPos == this.pos) {
            throw new RuntimeException("Number expected");
        }
        String numStr = expr.substring(startPos, this.pos);
        return Long.parseLong(numStr, base);
    }

    private static boolean isDigitForBase(char c, int base) {
        int val;
        if (c >= '0' && c <= '9') val = c - '0';
        else if (c >= 'A' && c <= 'F') val = c - 'A' + 10;
        else if (c >= 'a' && c <= 'f') val = c - 'a' + 10;
        else return false;
        return val < base;
    }
}
