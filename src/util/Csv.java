package util;

import java.util.ArrayList;
import java.util.List;

/** Tiny CSV helper that safely escapes commas, backslashes and new lines. */
public final class Csv {
    private Csv() {}

    public static String join(Object... fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(escape(String.valueOf(fields[i])));
        }
        return sb.toString();
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace(",", "\\c").replace("\n", "\\n");
    }

    public static String[] split(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\\' && i + 1 < line.length()) {
                char n = line.charAt(++i);
                if (n == 'c') cur.append(',');
                else if (n == 'n') cur.append('\n');
                else cur.append(n);
            } else if (c == ',') {
                out.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        out.add(cur.toString());
        return out.toArray(new String[0]);
    }
}
