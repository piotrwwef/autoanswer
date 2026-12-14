package pl.autoanswer;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Czysta logika bez zaleznosci od Minecrafta: z tekstu ogloszenia wyciaga odpowiedz. */
public final class Solver {
    private Solver() {}

    // "Przepisz ten kod: IBFWBD" / "Przepisz JGOLRI"
    private static final Pattern CODE = Pattern.compile("(?i)przepisz[^:\\n]*?:?\\s+([A-Za-z0-9]{3,})\\s*$");
    // wyrazenie: cyfry + operatory + - * / : x ( )
    private static final Pattern EXPR = Pattern.compile("([\\d(][\\d\\s.,+\\-*/:x×÷()]*[\\d)]|\\d)");

    /** Zwraca odpowiedz albo null, gdy to nie jest ogloszenie z zadaniem. */
    public static String solve(String raw) {
        if (raw == null) return null;
        String text = raw.trim();
        String lower = text.toLowerCase(Locale.ROOT);

        // tylko ogloszenia serwera, nie wiadomosci graczy ("nick » odpowiedz")
        if (!lower.contains("szybkie palce") && !lower.contains("szybka matma")) return null;
        if (text.contains("»")) return null;

        Matcher c = CODE.matcher(text);
        if (lower.contains("przepisz") && c.find()) return c.group(1);

        if (lower.contains("pytanie") || lower.contains("ile to") || lower.contains("oblicz") || lower.contains("policz")
                || lower.contains("wynik") || lower.contains("rozwiaz") || lower.contains("rozwiąż")) {
            // bierzemy tekst po dwukropku/"to", zeby nie lapac cyfr z prefiksu
            String tail = text;
            int idx = Math.max(Math.max(lower.lastIndexOf("pytanie"), lower.lastIndexOf("ile to")), Math.max(lower.lastIndexOf("oblicz"), lower.lastIndexOf("policz")));
            if (idx >= 0) tail = text.substring(idx);
            Matcher m = EXPR.matcher(tail);
            String best = null;
            while (m.find()) {
                String g = m.group(1).trim();
                if (g.matches(".*[+\\-*/:x×÷].*") && (best == null || g.length() > best.length())) best = g;
            }
            if (best == null) return null;
            try {
                double v = eval(best.replace(',', '.'));
                if (Double.isNaN(v) || Double.isInfinite(v)) return null;
                if (Math.abs(v - Math.rint(v)) < 1e-9) return String.valueOf((long) Math.rint(v));
                return String.valueOf(Math.round(v * 100.0) / 100.0).replaceAll("0+$", "");
            } catch (RuntimeException e) {
                return null;
            }
        }
        return null;
    }

    /** Parser: + - * / : x ( ) z kolejnoscia dzialan. */
    static double eval(String s) {
        return new Object() {
            int pos = -1, ch;
            void next() { ch = ++pos < s.length() ? s.charAt(pos) : -1; }
            boolean eat(int c) {
                while (ch == ' ') next();
                if (ch == c) { next(); return true; }
                return false;
            }
            double parse() {
                next();
                double x = expr();
                if (pos < s.length()) throw new RuntimeException("nieoczekiwany znak");
                return x;
            }
            double expr() {
                double x = term();
                for (;;) {
                    if (eat('+')) x += term();
                    else if (eat('-')) x -= term();
                    else return x;
                }
            }
            double term() {
                double x = factor();
                for (;;) {
                    if (eat('*') || eat('x') || eat('×')) x *= factor();
                    else if (eat('/') || eat(':') || eat('÷')) x /= factor();
                    else return x;
                }
            }
            double factor() {
                if (eat('-')) return -factor();
                if (eat('+')) return factor();
                double x;
                if (eat('(')) {
                    x = expr();
                    if (!eat(')')) throw new RuntimeException("brak )");
                } else {
                    while (ch == ' ') next();
                    int st = pos;
                    while ((ch >= '0' && ch <= '9') || ch == '.') next();
                    if (st == pos) throw new RuntimeException("brak liczby");
                    x = Double.parseDouble(s.substring(st, pos));
                }
                return x;
            }
        }.parse();
    }
}
