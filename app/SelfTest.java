import pennywise.*;
import java.nio.file.*;
import java.util.List;

/** Quick self-test of the logic (no window). Run: java -cp build SelfTest */
public class SelfTest {
    public static void main(String[] args) throws Exception {
        Path tmp = Files.createTempDirectory("pw");
        Store s = new Store(tmp);
        System.out.println("start: " + s.tx.size() + " tx");

        s.add(java.time.LocalDate.of(2026, 1, 5), Transaction.Type.EXPENSE,
                "Food", "Lunch", 12.50);
        s.add(java.time.LocalDate.of(2026, 1, 6), Transaction.Type.INCOME,
                "Salary", "Pay", 1000);
        System.out.println("after add: " + s.tx.size() + " net=" + s.net());

        Store s2 = new Store(tmp);
        System.out.println("reload: " + s2.tx.size() + " net=" + s2.net());

        // header: Date, Description, Withdrawal, Deposit (Maybank-style)
        List<String> stmt = List.of(
                "Date,Description,Withdrawal,Deposit,Balance",
                "05/01/2026,GRAB RIDE,18.20,,1000.00",
                "06/01/2026,SALARY,,2000.00,2000.00",
                "07/01/2026,TM INTERNET BILL,120.00,,1880.00");
        StatementParser.ImportReport r = StatementParser.importLines(s2, stmt);
        System.out.println("import: added=" + r.added + " skipped=" + r.skipped
                + " unreadable=" + r.unreadable);
        for (Transaction t : s2.tx.subList(2, s2.tx.size())) {
            System.out.println("  " + t.date + " " + t.type + " " + t.category
                    + " '" + t.description + "' " + t.amount);
        }

        // single Amount column, negative = expense
        Store s3 = new Store(Files.createTempDirectory("pw2"));
        StatementParser.ImportReport r3 = StatementParser.importLines(s3, List.of(
                "Date,Description,Amount",
                "05/01/2026,GRAB RIDE,-18.20",
                "06/01/2026,SALARY,2000.00",
                "07/01/2026,TM INTERNET BILL,120.00"));
        System.out.println("amountcol: added=" + r3.added);
        for (Transaction t : s3.tx) {
            System.out.println("  " + t.date + " " + t.type + " " + t.category
                    + " '" + t.description + "' " + t.amount);
        }

        // headerless lines
        Store s4 = new Store(Files.createTempDirectory("pw3"));
        StatementParser.ImportReport r4 = StatementParser.importLines(s4, List.of(
                "05/01/2026 GRAB RIDE 18.20 DR",
                "06/01/2026 SALARY 2000.00 CR",
                "garbage line"));
        System.out.println("free: added=" + r4.added + " unreadable=" + r4.unreadable);
        for (Transaction t : s4.tx) {
            System.out.println("  " + t.date + " " + t.type + " " + t.category
                    + " '" + t.description + "' " + t.amount);
        }

        // duplicates are skipped
        StatementParser.ImportReport r5 = StatementParser.importLines(s2, stmt);
        System.out.println("dup: added=" + r5.added + " skipped=" + r5.skipped);

        System.out.println("byCat: " + s2.expensesByCategory());
        System.out.println("timeline: " + s2.balanceTimeline().size() + " pts");
        System.out.println("SELFTEST OK");
    }
}
