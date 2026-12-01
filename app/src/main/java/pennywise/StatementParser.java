package pennywise;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Reads a bank e-statement (CSV or fixed-width text) and turns its lines
 * into transactions. If the file has a header row (Date, Description,
 * Withdrawal/Debit, Deposit/Credit, Amount, Type...) the columns are used
 * by name; otherwise each line is read heuristically. Money leaving the
 * account is an expense, money arriving is income.
 */
public class StatementParser {

    public static class ImportReport {
        public int added = 0, skipped = 0, unreadable = 0;
    }

    public static ImportReport importFile(Store store, Path file) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        if (looksBinary(lines)) lines = Files.readAllLines(file);
        return importLines(store, lines);
    }

    private static boolean looksBinary(List<String> lines) {
        for (String l : lines) {
            for (int i = 0; i < l.length() && i < 400; i++) {
                char c = l.charAt(i);
                if (c > 0 && c < 9) return true;
            }
        }
        return false;
    }

    public static ImportReport importLines(Store store, List<String> lines) {
        ImportReport r = new ImportReport();
        int start = findHeader(lines);
        Map<String, Integer> cols = start >= 0 ? columnMap(Transaction.split(lines.get(start)))
                                               : Map.of();
        for (int i = start >= 0 ? start + 1 : 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;
            ParsedLine p = cols.isEmpty() ? parseFree(line) : parseMapped(line, cols);
            if (p == null) { r.unreadable++; continue; }
            Transaction t = store.importLine(p.date, p.type, p.category, p.description, p.amount);
            if (t == null) r.skipped++;
            else r.added++;
        }
        return r;
    }

    /** Returns the index of the header row, or -1 when there isn't one. */
    private static int findHeader(List<String> lines) {
        for (int i = 0; i < Math.min(10, lines.size()); i++) {
            String[] f = Transaction.split(lines.get(i));
            boolean hasDate = false, hasMoney = false;
            for (String x : f) {
                String s = x.toLowerCase().trim();
                if (s.equals("date") || s.equals("transaction date") || s.equals("post date")) hasDate = true;
                if (s.equals("amount") || s.equals("withdrawal") || s.equals("deposit")
                        || s.equals("debit") || s.equals("credit")) hasMoney = true;
            }
            if (hasDate && hasMoney) return i;
        }
        return -1;
    }

    private static Map<String, Integer> columnMap(String[] header) {
        Map<String, Integer> m = new HashMap<>();
        for (int i = 0; i < header.length; i++) {
            String s = header[i].toLowerCase().trim().replace("_", " ");
            if (s.contains("date")) m.putIfAbsent("date", i);
            else if (s.contains("description") || s.contains("details")
                    || s.contains("narration") || s.contains("particulars")
                    || s.contains("remarks") || s.contains("memo"))
                m.putIfAbsent("desc", i);
            else if (s.equals("withdrawal") || s.equals("debit") || s.equals("dr")
                    || s.contains("money out") || s.contains("paid out"))
                m.putIfAbsent("out", i);
            else if (s.equals("deposit") || s.equals("credit") || s.equals("cr")
                    || s.contains("money in") || s.contains("paid in"))
                m.putIfAbsent("in", i);
            else if (s.contains("amount") && !s.contains("balance"))
                m.putIfAbsent("amount", i);
            else if (s.contains("balance")) { /* ignored: running balance column */ }
            else if (s.contains("type") || s.contains("dr/cr"))
                m.putIfAbsent("type", i);
            else if (s.contains("category")) m.putIfAbsent("category", i);
        }
        return m;
    }

    private static final DateTimeFormatter[] FORMATS = {
            DateTimeFormatter.ofPattern("d/M/yyyy"), DateTimeFormatter.ofPattern("d-M-yyyy"),
            DateTimeFormatter.ofPattern("yyyy-M-d"), DateTimeFormatter.ofPattern("d MMM yyyy"),
            DateTimeFormatter.ofPattern("d MMMM yyyy"), DateTimeFormatter.ofPattern("M/d/yyyy"),
            DateTimeFormatter.ofPattern("d/M/yy"),
    };

    private static LocalDate tryDate(String s) {
        s = s.trim().replaceAll("^\"|\"$", "");
        for (DateTimeFormatter f : FORMATS) {
            try { return LocalDate.parse(s, f); } catch (Exception ignored) {}
        }
        return null;
    }

    private static Double tryAmount(String s) {
        s = s.trim().replaceAll("^\"|\"$", "");
        s = s.replace("RM", "").replace("MYR", "").replace("$", "").replace("USD", "")
             .replace("SGD", "").replace(" ", "");
        boolean parens = s.startsWith("(") && s.endsWith(")");
        if (parens) s = s.substring(1, s.length() - 1);
        if (s.startsWith("+")) s = s.substring(1);
        if (s.isEmpty()) return null;
        if (s.matches("\\d{1,3}([,.]\\d{3})+([.,]\\d{2})?")) {
            s = s.lastIndexOf(',') > s.lastIndexOf('.')
                    ? s.replace(".", "").replace(',', '.')
                    : s.replace(",", "");
        }
        try {
            double v = Double.parseDouble(s);
            if (parens) v = -v;
            return v;
        } catch (Exception e) { return null; }
    }

    private static Transaction.Type typeFromWord(String w) {
        if (w == null) return null;
        String s = w.toLowerCase().trim();
        if (s.equals("expense") || s.equals("debit") || s.equals("dr")
                || s.startsWith("withdraw") || s.equals("out") || s.equals("purchase")) {
            return Transaction.Type.EXPENSE;
        }
        if (s.equals("income") || s.equals("credit") || s.equals("cr")
                || s.startsWith("deposit") || s.equals("in")) {
            return Transaction.Type.INCOME;
        }
        return null;
    }

    private static boolean isIncomeWord(String desc) {
        String s = desc.toLowerCase();
        return s.contains("salary") || s.contains("payroll") || s.contains("wage")
                || s.contains("dividend") || s.contains("interest paid")
                || s.contains("refund") || s.contains("cash deposit")
                || s.contains("transfer in") || s.contains("bonus");
    }

    /** Parse a data row using the header's column positions. */
    private static ParsedLine parseMapped(String line, Map<String, Integer> cols) {
        String[] f = Transaction.split(line);
        ParsedLine p = baseFields(f, cols);
        if (p == null) return null;

        Double out = numAt(f, cols, "out");
        Double in = numAt(f, cols, "in");
        Double amt = numAt(f, cols, "amount");

        Double v;
        if (out != null && out != 0) { p.type = Transaction.Type.EXPENSE; v = out; }
        else if (in != null && in != 0) { p.type = Transaction.Type.INCOME; v = in; }
        else if (amt != null) {
            Transaction.Type tw = typeFromWord(wordAt(f, cols, "type"));
            if (amt < 0) { p.type = Transaction.Type.EXPENSE; v = -amt; }
            else if (tw != null) { p.type = tw; v = amt; }
            else if (isIncomeWord(p.description)) { p.type = Transaction.Type.INCOME; v = amt; }
            else { p.type = Transaction.Type.EXPENSE; v = amt; }
        } else {
            return null;
        }
        p.amount = Math.abs(v);
        if (p.description.isEmpty()) p.description = "Statement item";
        p.category = categoryAt(f, cols, p.type, p.description);
        return p;
    }

    private static ParsedLine baseFields(String[] f, Map<String, Integer> cols) {
        ParsedLine p = new ParsedLine();
        Integer di = cols.get("date");
        if (di == null || di >= f.length) return null;
        p.date = tryDate(f[di]);
        if (p.date == null) return null;
        p.description = "";
        Integer xi = cols.get("desc");
        if (xi != null && xi < f.length) p.description = f[xi].trim();
        return p;
    }

    private static Double numAt(String[] f, Map<String, Integer> cols, String key) {
        Integer i = cols.get(key);
        if (i == null || i >= f.length) return null;
        return tryAmount(f[i]);
    }

    private static String wordAt(String[] f, Map<String, Integer> cols, String key) {
        Integer i = cols.get(key);
        if (i == null || i >= f.length) return null;
        return f[i];
    }

    private static String categoryAt(String[] f, Map<String, Integer> cols,
                                     Transaction.Type type, String desc) {
        Integer i = cols.get("category");
        if (i != null && i < f.length && !f[i].trim().isEmpty()
                && !f[i].trim().equalsIgnoreCase("type")) {
            return f[i].trim();
        }
        return guessCategory(desc, type);
    }

    /** No header: read each line by shape alone. */
    private static ParsedLine parseFree(String line) {
        String[] fields = Transaction.split(line);
        // a line without commas but with several words: split on whitespace
        if (fields.length == 1 && line.contains(" ")) {
            fields = line.trim().split("\\s{1,}");
        }
        if (fields.length < 3) return null;

        LocalDate date = null;
        Double amount = null;
        Transaction.Type type = null;
        boolean typeKnown = false;
        List<String> descParts = new ArrayList<>();

        for (String field : fields) {
            String s = field.trim();
            if (s.isEmpty()) continue;
            Transaction.Type tw = typeFromWord(s);
            if (tw != null && !typeKnown && !(s.matches("\\d+"))) {
                // a lone word like "debit"/"credit"
                if (s.split("\\s+").length == 1) { type = tw; typeKnown = true; continue; }
            }
            if (date == null) {
                LocalDate d = tryDate(s);
                if (d != null) { date = d; continue; }
            }
            if (amount == null) {
                Double a = tryAmount(s);
                if (a != null && (fields.length < 4 || Math.abs(a) > 0.009)) {
                    amount = a;
                    continue;
                }
            }
            descParts.add(s);
        }

        if (date == null || amount == null) return null;
        if (!typeKnown) {
            if (amount < 0) type = Transaction.Type.EXPENSE;
            else {
                String desc = String.join(" ", descParts);
                type = isIncomeWord(desc) ? Transaction.Type.INCOME : Transaction.Type.EXPENSE;
            }
        } else if (descParts.size() > 1) {
            // the trailing type word (DR/CR) is not part of the description
            String last = descParts.get(descParts.size() - 1).trim().toLowerCase();
            if (last.equals("dr") || last.equals("cr") || last.equals("debit")
                    || last.equals("credit")) {
                descParts.remove(descParts.size() - 1);
            }
        }
        String desc = String.join(" ", descParts).trim();
        if (desc.isEmpty()) desc = "Statement item";

        ParsedLine p = new ParsedLine();
        p.date = date;
        p.type = type;
        p.category = guessCategory(desc, type);
        p.description = desc;
        p.amount = Math.abs(amount);
        return p;
    }

    private static class ParsedLine {
        LocalDate date; Transaction.Type type; String category;
        String description; double amount;
    }

    static String guessCategory(String desc, Transaction.Type type) {
        String s = desc == null ? "" : desc.toLowerCase();
        if (s.contains("salary") || s.contains("payroll") || s.contains("wage")
                || s.contains("bonus")) return "Salary";
        if (s.contains("dividend") || s.contains("interest") || s.contains("investment"))
            return "Investment";
        if (s.contains("mrt") || s.contains("grab") || s.contains("petrol") || s.contains("uber")
                || s.contains("toll") || s.contains("taxi") || s.contains("transit")) return "Transport";
        if (s.contains("electric") || s.contains("water bill") || s.contains("internet")
                || s.contains("unifi") || s.contains("tm bill") || s.contains("utility")
                || s.contains("bill")) return "Utilities";
        if (s.contains("rent")) return "Rent";
        if (s.contains("grocer") || s.contains("market") || s.contains("supermarket")) return "Groceries";
        if (s.contains("rest") || s.contains("cafe") || s.contains("coffee") || s.contains("food")
                || s.contains("mcd") || s.contains("kfc")) return "Food";
        if (s.contains("movie") || s.contains("netflix") || s.contains("spotify")
                || s.contains("game") || s.contains("cinema")) return "Entertainment";
        if (s.contains("pharmacy") || s.contains("clinic") || s.contains("hospital")) return "Health";
        if (s.contains("tuition") || s.contains("book") || s.contains("university")) return "Education";
        if (s.contains("shopee") || s.contains("lazada") || s.contains("amazon")) return "Shopping";
        return "Other";
    }
}
