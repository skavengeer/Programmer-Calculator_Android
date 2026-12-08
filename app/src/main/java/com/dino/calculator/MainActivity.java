package com.dino.calculator;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity implements View.OnClickListener{

    TextView resultTv,solutionTv,hexTv,decTv,octTv,binTv;
    MaterialButton buttonDelete,buttonBrackOpen,buttonBrackClose;
    MaterialButton buttonHEX,buttonDEC,buttonOCT,buttonBIN;
    MaterialButton buttonNOT,buttonAND,buttonOR,buttonXOR,buttonSLeft,buttonSRight;
    MaterialButton buttonA,buttonB,buttonC,buttonD,buttonE,buttonF;
    MaterialButton buttonDivide,buttonMultiply,buttonPlus,buttonMinus,buttonEquals;
    MaterialButton button0,button1,button2,button3,button4,button5,button6,button7,button8,button9;
    MaterialButton button64,buttonBS;

    int bitMode = 64;   // 64 / 32 / 16 / 8 — текущ режим на числото
    int activeBase = 16;
    boolean Tvhexdec;
    boolean errorState = false;
    boolean justEvaluated = false;
    String lastValidExpression = "";

    private static final int COLOR_GREEN = Color.parseColor("#8BC34A");
    private static final int COLOR_GRAY  = Color.parseColor("#777777");
    private static final int COLOR_BLACK = Color.parseColor("#000000");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        resultTv = findViewById(R.id.result);
        solutionTv=findViewById(R.id.solution);
        hexTv = findViewById(R.id.hex);
        decTv = findViewById(R.id.dec);
        octTv = findViewById(R.id.oct);
        binTv = findViewById(R.id.bin);

        assignId( R.id.button_DEL);
        assignId( R.id.button_open_bracket);
        assignId( R.id.button_close_bracket);
        assignId( R.id.button_divide);
        assignId( R.id.button_multiply);
        assignId( R.id.button_plus);
        assignId( R.id.button_minus);
        assignId( R.id.button_equals);
        assignId( R.id.button_NOT);
        assignId( R.id.button_AND);
        assignId(R.id.button_OR);
        assignId( R.id.button_XOR);
        assignId( R.id.button_sl);
        assignId(R.id.button_sr);
        buttonA = assignId(R.id.button_A);
        buttonB = assignId(R.id.button_B);
        buttonC = assignId(R.id.button_C);
        buttonD = assignId(R.id.button_D);
        buttonE = assignId(R.id.button_E);
        buttonF = assignId(R.id.button_F);
        button0 = assignId(R.id.button_0);
        button1 = assignId(R.id.button_1);
        button2 = assignId(R.id.button_2);
        button3 = assignId(R.id.button_3);
        button4 = assignId(R.id.button_4);
        button5 = assignId(R.id.button_5);
        button6 = assignId(R.id.button_6);
        button7 = assignId(R.id.button_7);
        button8 = assignId(R.id.button_8);
        button9 = assignId(R.id.button_9);
        buttonHEX = assignId(R.id.texthex);
        buttonDEC = assignId(R.id.textdec);
        buttonOCT = assignId(R.id.textoct);
        buttonBIN = assignId(R.id.textbin);
        button64 = assignId(R.id.button_64);
        assignId(R.id.button_BS);
        solutionTv.setText("");
        button64.setText(bitMode + "bit");   // "64bit"
        setActiveBase(16);
        setTvhexdec();
    }

    MaterialButton assignId(int id){
        MaterialButton btn = findViewById(id);
        btn.setOnClickListener(this);
        return btn;
    }

    private void setTvhexdec(){
        hexTv.setText("0");
        decTv.setText("0");
        octTv.setText("0");
        binTv.setText("0");
    }

    private void setActiveBase(int base) {
        setTvhexdec();
        Tvhexdec = true;
        solutionTv.setText("");
        resultTv.setText("0");
        activeBase = base;

        buttonHEX.setTextColor(base == 16 ? COLOR_GREEN : COLOR_GRAY);
        buttonDEC.setTextColor(base == 10 ? COLOR_GREEN : COLOR_GRAY);
        buttonOCT.setTextColor(base == 8  ? COLOR_GREEN : COLOR_GRAY);
        buttonBIN.setTextColor(base == 2  ? COLOR_GREEN : COLOR_GRAY);

        applyBaseLocks();
    }

    private void applyBaseLocks() {
        // 0–9
        button0.setEnabled(true);
        button1.setEnabled(true);
        button2.setEnabled(activeBase > 2);
        button3.setEnabled(activeBase > 2);
        button4.setEnabled(activeBase > 2);
        button5.setEnabled(activeBase > 2);
        button6.setEnabled(activeBase > 2);
        button7.setEnabled(activeBase > 2);
        button8.setEnabled(activeBase > 8);
        button9.setEnabled(activeBase > 8);

        // A–F
        boolean hex = (activeBase == 16);
        buttonA.setEnabled(hex);
        buttonB.setEnabled(hex);
        buttonC.setEnabled(hex);
        buttonD.setEnabled(hex);
        buttonE.setEnabled(hex);
        buttonF.setEnabled(hex);

        // цветове на 0–9: черен ако е активен, сив ако е заключен
        button0.setTextColor(COLOR_BLACK);
        button1.setTextColor(COLOR_BLACK);
        button2.setTextColor(activeBase > 2 ? COLOR_BLACK : COLOR_GRAY);
        button3.setTextColor(activeBase > 2 ? COLOR_BLACK : COLOR_GRAY);
        button4.setTextColor(activeBase > 2 ? COLOR_BLACK : COLOR_GRAY);
        button5.setTextColor(activeBase > 2 ? COLOR_BLACK : COLOR_GRAY);
        button6.setTextColor(activeBase > 2 ? COLOR_BLACK : COLOR_GRAY);
        button7.setTextColor(activeBase > 2 ? COLOR_BLACK : COLOR_GRAY);
        button8.setTextColor(activeBase > 8 ? COLOR_BLACK : COLOR_GRAY);
        button9.setTextColor(activeBase > 8 ? COLOR_BLACK : COLOR_GRAY);

        // цветове на A–F: черен при HEX, сив иначе
        int afColor = hex ? COLOR_BLACK : COLOR_GRAY;
        buttonA.setTextColor(afColor);
        buttonB.setTextColor(afColor);
        buttonC.setTextColor(afColor);
        buttonD.setTextColor(afColor);
        buttonE.setTextColor(afColor);
        buttonF.setTextColor(afColor);
    }

    private void updateHexDecViews(String text) {
        if (text.isEmpty()) {
            hexTv.setText("");
            decTv.setText("");
            octTv.setText("");
            binTv.setText("");
            return;
        }
        try {
            long value;
            if (activeBase == 16) {
                value = Long.parseLong(text, 16);
            } else if (activeBase == 10) {
                value = Long.parseLong(text, 10);
            } else if (activeBase == 8) {
                value = Long.parseLong(text, 8);
            } else { // 2
                value = Long.parseLong(text, 2);
            }

            if (activeBase == 16) {
                // оригиналът е HEX → decTv е преизчислено
                hexTv.setText(text.toUpperCase());
                decTv.setText(String.valueOf(value));
                octTv.setText(Long.toOctalString(value).toUpperCase());
                binTv.setText(Long.toBinaryString(value).toUpperCase());
            } else if (activeBase == 10) {
                // оригиналът е DEC → hexTv е преизчислено
                decTv.setText(text);
                hexTv.setText(Long.toHexString(value).toUpperCase());
                octTv.setText(Long.toOctalString(value).toUpperCase());
                binTv.setText(Long.toBinaryString(value).toUpperCase());
            } else {
                // OCT/BIN — за сега само изчистваме (по-късна стъпка)
                hexTv.setText("");
                decTv.setText("");
                octTv.setText("");
                binTv.setText("");
            }
        } catch (NumberFormatException e) {
            hexTv.setText("");
            decTv.setText("");
            octTv.setText("");
            binTv.setText("");
        }
    }

    private boolean isOperator(String s) {
        return s.equals("+") || s.equals("-") || s.equals("*") || s.equals("/")
                || s.equals("÷") || s.equals("×")
                || s.equals("&") || s.equals("^") || s.equals("|")
                || s.equals("<<") || s.equals(">>")
                || s.equals("ROL") || s.equals("ROR")
                || s.equals("(") || s.equals(")");
    }

    private boolean isPureNumber(String s) {
        if (s.isEmpty()) return false;
        for (char c : s.toCharArray()) {
            boolean ok;
            if (c >= '0' && c <= '9') ok = true;
            else if (c >= 'A' && c <= 'F') ok = (activeBase == 16);
            else if (c >= 'a' && c <= 'f') ok = (activeBase == 16);
            else ok = false;
            if (!ok) return false;
        }
        return true;
    }

    private boolean fitsInBitMode(long value) {
        switch (bitMode) {
            case 8:  return value >= 0 && value <= 0xFFL;          // 255
            case 16: return value >= 0 && value <= 0xFFFFL;        // 65535
            case 32: return value >= 0 && value <= 0xFFFFFFFFL;    // 4294967295
            case 64: return true;                                   // всичко, което се побира в long
            default: return false;
        }
    }

    private void updateHexDecViewsFromLong(long value) {
        hexTv.setText(Long.toHexString(value).toUpperCase());
        decTv.setText(String.valueOf(value));
        octTv.setText(Long.toOctalString(value).toUpperCase());
        binTv.setText(Long.toBinaryString(value).toUpperCase());
    }

    @Override
    public void onClick(View view) {
        MaterialButton button = (MaterialButton) view;
        String buttonText = button.getText().toString();
        String dataToCalculate = solutionTv.getText().toString();

        if (justEvaluated) {
            // ако бутонът е цифра/оператор → изчисти и започни нов израз
            if (!buttonText.equals("DEL") && !buttonText.equals("⌫")
                    && !buttonText.equals("HEX") && !buttonText.equals("DEC")
                    && !buttonText.equals("OCT") && !buttonText.equals("BIN")
                    && !buttonText.equals("64bit") && !buttonText.equals("32bit")
                    && !buttonText.equals("16bit") && !buttonText.equals("8bit")
                    && !buttonText.equals("=")) {
                solutionTv.setText("");
                resultTv.setText("0");
                Tvhexdec = true;
                justEvaluated = false;
                dataToCalculate = "";          // ← добави това
            }
        }
        if (isOperator(buttonText) && dataToCalculate.isEmpty()) {
            return;   // игнорирай оператор в началото
        }

        if (errorState) {
            if (buttonText.equals("DEL")) {
                errorState = false;
                lastValidExpression = "";
                setTvhexdec();
                solutionTv.setText("");
                resultTv.setText("0");
                Tvhexdec = true;
                return;
            }
            if (buttonText.equals("⌫")) {
                // връщаме последното валидно и махаме още един символ
                errorState = false;
                String recovered = lastValidExpression;
                solutionTv.setText(recovered);
                resultTv.setText("0");                     // ← добави това
                lastValidExpression = recovered;

                if (isPureNumber(recovered)) {
                    Tvhexdec = true;
                    updateHexDecViews(recovered);
                } else {
                    Tvhexdec = false;
                    hexTv.setText("");
                    decTv.setText("");
                    octTv.setText("");
                    binTv.setText("");
                }
                return;
            }
            // други бутони → игнорирай
            return;
        }

        if (buttonText.equals("HEX")) { setActiveBase(16); return; }
        if (buttonText.equals("DEC")) { setActiveBase(10); return; }
        if (buttonText.equals("OCT")) { setActiveBase(8);  return; }
        if (buttonText.equals("BIN")) { setActiveBase(2);  return; }

        if (buttonText.equals("DEL")) {
            setTvhexdec();
            solutionTv.setText("");
            resultTv.setText("0");
            return;
        }

        if (buttonText.equals("64bit")) {
            setTvhexdec();
            solutionTv.setText("");
            resultTv.setText("0");
            button64.setText("32bit");
            bitMode = 32;
            return;
        }

        if (buttonText.equals("32bit")) {
            setTvhexdec();
            solutionTv.setText("");
            resultTv.setText("0");
            button64.setText("16bit");
            bitMode = 16;
            return;
        }

        if (buttonText.equals("16bit")) {
            setTvhexdec();
            solutionTv.setText("");
            resultTv.setText("0");
            button64.setText("8bit");
            bitMode = 8;
            return;
        }

        if (buttonText.equals("8bit")) {
            setTvhexdec();
            solutionTv.setText("");
            resultTv.setText("0");
            button64.setText("64bit");
            bitMode = 64;
            return;
        }

        if(buttonText.equals("=")){

            String expr = solutionTv.getText().toString()
                    .replace('÷', '/').replace('×', '*');

            try {
                long result = new ExprParser(expr, activeBase).parse();

                // проверка за overflow спрямо bitMode
                if (!fitsInBitMode(result)) {
                    resultTv.setText("ERROR");
                    solutionTv.setText("ERROR");
                    hexTv.setText("");
                    decTv.setText("");
                    octTv.setText("");
                    binTv.setText("");
                    errorState = true;
                    return;
                }
                resultTv.setText(String.valueOf(result));
                Tvhexdec = true;
                justEvaluated = true;
                updateHexDecViewsFromLong(result);
            } catch (Exception e) {
                resultTv.setText("ERROR");
                solutionTv.setText("ERROR");
                hexTv.setText("");
                decTv.setText("");
                octTv.setText("");
                binTv.setText("");
                errorState = true;
            }
            return;
        }


        if(buttonText.equals("⌫")) {
            if (!dataToCalculate.isEmpty()) {
                dataToCalculate = dataToCalculate.substring(0, dataToCalculate.length() - 1);
            }
            // ако след изтриването няма оператор → обновяваме hexTv/decTv
            if (isPureNumber(dataToCalculate)) {
                Tvhexdec = true;
                updateHexDecViews(dataToCalculate);
            } else {
                Tvhexdec = false;
                hexTv.setText("");
                decTv.setText("");
                octTv.setText("");
                binTv.setText("");
            }
        }else {
            if (isOperator(buttonText)) {
                dataToCalculate = dataToCalculate + buttonText;
                dataToCalculate = dataToCalculate.replace('÷', '/').replace('×', '*');
                Tvhexdec = false;
                hexTv.setText("");
                decTv.setText("");
                octTv.setText("");
                binTv.setText("");
            } else {

                // цифра/буква → проверка за разредност ПРЕДИ да добавим
                String candidate = dataToCalculate + buttonText;
                if (isPureNumber(dataToCalculate)) {
                    try {
                        long value = Long.parseLong(candidate, activeBase);
                        if (!fitsInBitMode(value)) {
                            // ERROR
                            solutionTv.setText("ERROR");
                            resultTv.setText("ERROR");
                            hexTv.setText("");
                            decTv.setText("");
                            binTv.setText("");
                            octTv.setText("");
                            errorState = true;
                            return;
                        }
                    } catch (NumberFormatException e) {
                        // невалидно число за activeBase → ERROR
                        solutionTv.setText("ERROR");
                        resultTv.setText("ERROR");
                        hexTv.setText("");
                        decTv.setText("");
                        octTv.setText("");
                        binTv.setText("");
                        errorState = true;
                        return;
                    }
                }

                // OK → добавяме символа
                dataToCalculate = candidate;
                dataToCalculate = dataToCalculate.replace('÷', '/').replace('×', '*');
                lastValidExpression = dataToCalculate;
                if (Tvhexdec) {
                    updateHexDecViews(dataToCalculate);
                }
            }
        }
        solutionTv.setText(dataToCalculate);
    }




}