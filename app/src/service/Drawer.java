package app.src.service;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import core.annotations.Component;

@Component
public class Drawer {

    // ------------------ PUBLIC API ------------------

    public void drawTable(List<?> list) {
        if (list == null || list.isEmpty()) {
            System.out.println("Таблица пуста.");
            return;
        }

        Class<?> clazz = list.get(0).getClass();
        Field[] fields = clazz.getDeclaredFields();

        // Заголовки (имена полей)
        List<String> headers = new ArrayList<>();
        for (Field f : fields) {
            headers.add(f.getName());
        }

        // Значения строк
        List<List<String>> rows = new ArrayList<>();
        for (Object obj : list) {
            List<String> row = new ArrayList<>();
            for (Field f : fields) {
                f.setAccessible(true);
                try {
                    Object val = f.get(obj);
                    row.add(val == null ? "" : val.toString());
                } catch (Exception e) {
                    row.add("<err>");
                }
            }
            rows.add(row);
        }

        draw(headers, rows);
    }


    // ------------------ DRAWING LOGIC ------------------

    private void draw(List<String> headers, List<List<String>> rows) {
        int cols = headers.size();
        int[] widths = new int[cols];

        // Compute column widths
        for (int i = 0; i < cols; i++) {
            widths[i] = displayWidth(headers.get(i));
        }

        for (List<String> row : rows) {
            for (int i = 0; i < cols; i++) {
                widths[i] = Math.max(widths[i], displayWidth(row.get(i)));
            }
        }

        // Draw table
        printSeparator(widths);
        printRow(headers, widths);
        printSeparator(widths);
        for (List<String> row : rows) {
            printRow(row, widths);
        }
        printSeparator(widths);
    }

    private void printSeparator(int[] widths) {
        StringBuilder sb = new StringBuilder();
        sb.append("+");
        for (int w : widths) {
            sb.append("-".repeat(w + 2)).append("+");
        }
        System.out.println(sb);
    }

    private void printRow(List<String> cols, int[] widths) {
        StringBuilder sb = new StringBuilder();
        sb.append("|");
        for (int i = 0; i < cols.size(); i++) {
            sb.append(" ")
              .append(pad(cols.get(i), widths[i]))
              .append(" |");
        }
        System.out.println(sb);
    }

    private String pad(String text, int width) {
        int w = displayWidth(text);
        return text + " ".repeat(Math.max(width - w, 0));
    }


    // ------------------ CJK / EMOJI WIDTH SUPPORT ------------------

    private int displayWidth(String s) {
        int width = 0;
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            width += charWidth(cp);
            i += Character.charCount(cp);
        }
        return width;
    }

    private int charWidth(int cp) {
        // ASCII
        if (cp <= 0x7F) return 1;

        // CJK Unified Ideographs
        if (cp >= 0x4E00 && cp <= 0x9FFF) return 2;

        // CJK Symbols & Punctuation
        if (cp >= 0x3000 && cp <= 0x303F) return 2;

        // Hiragana / Katakana
        if (cp >= 0x3040 && cp <= 0x30FF) return 2;

        // Hangul
        if (cp >= 0xAC00 && cp <= 0xD7AF) return 2;

        // Emoji blocks
        if ((cp >= 0x1F300 && cp <= 0x1FAFF) ||
            (cp >= 0x1F000 && cp <= 0x1F6FF)) {
            return 2;
        }

        return 1;
    }
}
