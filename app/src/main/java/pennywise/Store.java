package pennywise;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

/** All the user's data: transactions, saved settings, and the next free ID. */
public class Store {
    public static final List<String> CATEGORIES = List.of(
            "Food", "Transport", "Utilities", "Groceries", "Rent", "Entertainment",
            "Health", "Education", "Shopping", "Salary", "Investment", "Other");

    private final Path txFile;
    private final Path settingsFile;
    private long nextId = 1;
    public final List<Transaction> tx = new ArrayList<>();

    public int themeIndex = 0;
    public double savingsGoal = 5000;
    public String userName = "Guest";
    public String currency = "RM";

    public Store(Path home) {
        txFile = home.resolve("transactions.csv");
        settingsFile = home.resolve("settings.txt");
        loadAll();
    }

    private void loadAll() {
        try {
            List<String> lines = Files.readAllLines(txFile, StandardCharsets.UTF_8);
            for (String l : lines) {
                Transaction t = Transaction.fromCsv(l);
                if (t != null) {
                    tx.add(t);
                    nextId = Math.max(nextId, t.id + 1);
                }
            }
        } catch (IOException ignored) {}

        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(settingsFile, StandardCharsets.UTF_8)) {
            p.load(r);
            themeIndex = Integer.parseInt(p.getProperty("theme", "0"));
            savingsGoal = Double.parseDouble(p.getProperty("goal", "5000"));
            userName = p.getProperty("name", "Guest");
            currency = p.getProperty("currency", "RM");
        } catch (Exception ignored) {}
    }

    public void save() {
        try {
            StringBuilder sb = new StringBuilder();
            for (Transaction t : tx) sb.append(t.toCsv()).append('\n');
            Files.write(txFile, sb.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException ignored) {}

        Properties p = new Properties();
        p.setProperty("theme", String.valueOf(themeIndex));
        p.setProperty("goal", String.valueOf(savingsGoal));
        p.setProperty("name", userName);
        p.setProperty("currency", currency);
        try (Writer w = Files.newBufferedWriter(settingsFile, StandardCharsets.UTF_8)) {
            p.store(w, "PennyWise settings");
        } catch (IOException ignored) {}
    }

    public Transaction add(LocalDate date, Transaction.Type type, String category,
                           String description, double amount) {
        Transaction t = new Transaction(nextId++, date, type, category, description, amount);
        tx.add(t);
        save();
        return t;
    }

    /** Adds an imported statement line; returns null if a duplicate was skipped. */
    public Transaction importLine(LocalDate date, Transaction.Type type, String category,
                                  String description, double amount) {
        for (Transaction t : tx) {
            if (t.date.equals(date) && t.description.equalsIgnoreCase(description)
                    && Math.abs(t.amount - amount) < 0.005) {
                return null; // already recorded
            }
        }
        return add(date, type, category, description, amount);
    }

    public void delete(long id) {
        tx.removeIf(t -> t.id == id);
        save();
    }

    // ----- summary helpers -----

    public double net() { return income() - expenses(); }
    public double income() { return total(Transaction.Type.INCOME); }
    public double expenses() { return total(Transaction.Type.EXPENSE); }

    public double total(Transaction.Type type) {
        double s = 0;
        for (Transaction t : tx) if (t.type == type) s += t.amount;
        return s;
    }

    /** Expenses per category, largest first. */
    public LinkedHashMap<String, Double> expensesByCategory() {
        LinkedHashMap<String, Double> m = new LinkedHashMap<>();
        for (Transaction t : tx) {
            if (t.type == Transaction.Type.EXPENSE)
                m.merge(t.category, t.amount, Double::sum);
        }
        List<String> keys = new ArrayList<>(m.keySet());
        keys.sort((a, b) -> Double.compare(m.get(b), m.get(a)));
        LinkedHashMap<String, Double> out = new LinkedHashMap<>();
        for (String k : keys) out.put(k, m.get(k));
        return out;
    }

    /** Running balance over time, from oldest to newest transaction. */
    public List<double[]> balanceTimeline() {
        List<Transaction> sorted = new ArrayList<>(tx);
        sorted.sort(Comparator.comparing(t -> t.date));
        double run = 0;
        List<double[]> pts = new ArrayList<>();
        for (Transaction t : sorted) {
            run += t.type == Transaction.Type.INCOME ? t.amount : -t.amount;
            pts.add(new double[]{ toEpochDay(t.date), run });
        }
        return pts;
    }

    static long toEpochDay(LocalDate d) { return d == null ? 0 : d.toEpochDay(); }

    public double dailyBurn() {
        if (tx.isEmpty()) return 0;
        LocalDate min = null, max = null;
        for (Transaction t : tx) {
            if (t.date == null) continue;
            if (min == null || t.date.isBefore(min)) min = t.date;
            if (max == null || t.date.isAfter(max)) max = t.date;
        }
        if (min == null || max == null) return 0;
        long days = Math.max(1, max.toEpochDay() - min.toEpochDay() + 1);
        return expenses() / days;
    }
}
