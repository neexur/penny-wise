package pennywise;

import java.time.LocalDate;

/** One money movement: an expense or an income. */
public class Transaction {
    public enum Type { EXPENSE, INCOME }

    public final long id;
    public LocalDate date;
    public Type type;
    public String category;
    public String description;
    public double amount; // always positive; type decides the sign

    public Transaction(long id, LocalDate date, Type type, String category,
                       String description, double amount) {
        this.id = id;
        this.date = date;
        this.type = type;
        this.category = category;
        this.description = description;
        this.amount = amount;
    }

    public String toCsv() {
        return id + "," + date + "," + type + "," + esc(category) + "," + esc(description)
                + "," + String.format(java.util.Locale.ROOT, "%.2f", amount);
    }

    public static Transaction fromCsv(String line) {
        String[] f = split(line);
        if (f.length < 6) return null;
        try {
            long id = Long.parseLong(f[0].trim());
            LocalDate d = LocalDate.parse(f[1].trim());
            Type t = f[2].trim().equalsIgnoreCase("INCOME") ? Type.INCOME : Type.EXPENSE;
            double a = Double.parseDouble(f[5].trim());
            return new Transaction(id, d, t, f[3].trim(), f[4].trim(), a);
        } catch (Exception e) {
            return null;
        }
    }

    static String esc(String s) {
        return s == null ? "" : s.replace(",", ";").replace("\"", "'");
    }

    static String[] split(String line) {
        java.util.List<String> out = new java.util.ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQ = false;
        for (char c : line.toCharArray()) {
            if (c == '"') { inQ = !inQ; continue; }
            if (c == ',' && !inQ) { out.add(cur.toString()); cur.setLength(0); }
            else cur.append(c);
        }
        out.add(cur.toString());
        return out.toArray(new String[0]);
    }
}
