import java.util.Scanner;

public class FinTrack {
    static Scanner sc = new Scanner(System.in);
    static MyList list = new MyList();
    static CategoryTable table = new CategoryTable();
    static int nextId = 1;

    public static void main(String[] args) {
        Storage.load(list, table);
        Transaction[] loaded = list.toArray();
        for (int i = 0; i < loaded.length; i++)
            if (loaded[i].id >= nextId) nextId = loaded[i].id + 1;

        int choice = -1;
        while (choice != 0) {
            System.out.println();
            System.out.println("FinTrack");
            System.out.println("1. Add transaction");
            System.out.println("2. View all transactions");
            System.out.println("3. Edit transaction");
            System.out.println("4. Delete transaction");
            System.out.println("5. Sort transactions");
            System.out.println("6. Search by date or amount (binary search)");
            System.out.println("7. View by category (hash table)");
            System.out.println("8. Top spending categories (max-heap)");
            System.out.println("9. Summary");
            System.out.println("10. Generate 500 sample transactions");
            System.out.println("11. Search by keyword");
            System.out.println("12. Summary for a date range");
            System.out.println("13. Monthly savings tracker");
            System.out.println("0. Save and exit");
            choice = readInt("Choose: ");

            if (choice == 1) addTransaction();
            else if (choice == 2) printAll(list.toArray());
            else if (choice == 3) editTransaction();
            else if (choice == 4) deleteTransaction();
            else if (choice == 5) sortMenu();
            else if (choice == 6) searchMenu();
            else if (choice == 7) categoryMenu();
            else if (choice == 8) topSpending();
            else if (choice == 9) summary();
            else if (choice == 10) generateSample();
            else if (choice == 11) keywordSearch();
            else if (choice == 12) periodSummary();
            else if (choice == 13) monthlySavings();
            else if (choice == 0) Storage.save(list);
            else System.out.println("Invalid choice.");
        }
        System.out.println("Saved. Goodbye!");
    }

    static void addTransaction() {
        String date = readDate("Date (yyyy-MM-dd): ");
        String type = readType();
        String category = readRequired("Category: ");
        double amount = readDouble("Amount: ");
        String desc = readText("Description: ");
        Transaction t = new Transaction(nextId++, date, amount, type, category, desc);
        list.add(t);
        table.add(t);
        System.out.println("Added.");
    }

    static void editTransaction() {
        Transaction t = list.find(readInt("ID to edit: "));
        if (t == null) { System.out.println("Not found."); return; }
        table.remove(t);                       // remove using the OLD category
        t.date = readDate("New date (yyyy-MM-dd): ");
        t.type = readType();
        t.category = readRequired("New category: ");
        t.amount = readDouble("New amount: ");
        t.description = readText("New description: ");
        table.add(t);                          // add back using the NEW category
        System.out.println("Updated.");
    }

    static void deleteTransaction() {
        Transaction t = list.find(readInt("ID to delete: "));
        if (t == null) { System.out.println("Not found."); return; }
        table.remove(t);
        list.remove(t.id);
        System.out.println("Deleted.");
    }

    static void sortMenu() {
        int field = readInt("Sort by (1=date, 2=amount, 3=category): ");
        int algo = readInt("Algorithm (1=merge sort, 2=quicksort): ");
        if (field < 1 || field > 3 || algo < 1 || algo > 2) {
            System.out.println("Invalid choice.");
            return;
        }
        Transaction[] arr = list.toArray();
        long start = System.nanoTime();
        if (algo == 1) Sorter.mergeSort(arr, field);
        else Sorter.quickSort(arr, field);
        long micros = (System.nanoTime() - start) / 1000;
        printAll(arr);
        System.out.println("Sorted in " + micros + " microseconds.");
    }

    static void searchMenu() {
        int field = readInt("Search by (1=date, 2=amount): ");
        if (field != 1 && field != 2) { System.out.println("Invalid choice."); return; }
        Transaction key = new Transaction(0, "", 0, "", "", "");
        if (field == 1) key.date = readDate("Date to find: ");
        else key.amount = readDouble("Amount to find: ");

        Transaction[] arr = list.toArray();
        Sorter.mergeSort(arr, field);            // binary search needs a sorted array
        int i = Searcher.firstIndex(arr, key, field);
        int found = 0;
        while (i < arr.length && Sorter.compare(arr[i], key, field) == 0) {
            System.out.println(arr[i]);
            found++;
            i++;
        }
        System.out.println(found + " transaction(s) found.");
    }

    static void categoryMenu() {
        String[] names = table.categories();
        System.out.print("Categories: ");
        for (int i = 0; i < names.length; i++) System.out.print(names[i] + "  ");
        System.out.println();
        MyList result = table.get(readText("Category to view: "));
        if (result == null || result.size == 0) System.out.println("No transactions.");
        else printAll(result.toArray());
    }

    static void topSpending() {
        String[] names = table.categories();
        MaxHeap heap = new MaxHeap(names.length + 1);
        for (int i = 0; i < names.length; i++) {
            Transaction[] txs = table.get(names[i]).toArray();
            double total = 0;
            for (int j = 0; j < txs.length; j++)
                if (Util.same(txs[j].type, "EXPENSE")) total += txs[j].amount;
            if (total > 0) heap.insert(names[i], total);
        }
        System.out.println("Top spending categories:");
        int rank = 1;
        while (!heap.isEmpty() && rank <= 5) {
            heap.extractMax();
            System.out.println(rank + ". " + Util.padRight(heap.maxName, 14) + " "
                    + Util.padLeft(Util.money(heap.maxTotal), 10));
            rank++;
        }
        if (rank == 1) System.out.println("No expenses yet.");
    }

    static void summary() {
        Transaction[] arr = list.toArray();
        double income = 0, expense = 0;
        for (int i = 0; i < arr.length; i++) {
            if (Util.same(arr[i].type, "INCOME")) income += arr[i].amount;
            else expense += arr[i].amount;
        }
        printTotals(income, expense);
    }

    static void keywordSearch() {
        String keyword = Util.toLower(readText("Keyword: "));
        Transaction[] arr = list.toArray();
        int found = 0;
        for (int i = 0; i < arr.length; i++) {
            if (Util.contains(Util.toLower(arr[i].description), keyword)
                    || Util.contains(Util.toLower(arr[i].category), keyword)) {
                System.out.println(arr[i]);
                found++;
            }
        }
        System.out.println(found + " transaction(s) found.");
    }

    static void periodSummary() {
        String from = readDate("From (yyyy-MM-dd): ");
        String to = readDate("To (yyyy-MM-dd): ");
        if (Util.compare(from, to) > 0) {
            System.out.println("The start date must not be after the end date.");
            return;
        }
        Transaction[] arr = list.toArray();
        double income = 0, expense = 0;
        int count = 0;
        for (int i = 0; i < arr.length; i++) {
            if (Util.compare(arr[i].date, from) >= 0 && Util.compare(arr[i].date, to) <= 0) {
                count++;
                if (Util.same(arr[i].type, "INCOME")) income += arr[i].amount;
                else expense += arr[i].amount;
            }
        }
        System.out.println("Period " + from + " to " + to + " (" + count + " transactions)");
        printTotals(income, expense);
    }

    static void monthlySavings() {
        Transaction[] arr = list.toArray();
        if (arr.length == 0) { System.out.println("No transactions."); return; }
        Sorter.mergeSort(arr, 1);                    // sort by date so months come in order
        System.out.println("Month      Income    Expenses       Saved   Total saved");
        String month = Util.substring(arr[0].date, 0, 7);   // "yyyy-MM"
        double income = 0, expense = 0, running = 0;
        for (int i = 0; i < arr.length; i++) {
            String m = Util.substring(arr[i].date, 0, 7);
            if (!Util.same(m, month)) {
                running += income - expense;
                printMonthRow(month, income, expense, running);
                month = m;
                income = 0;
                expense = 0;
            }
            if (Util.same(arr[i].type, "INCOME")) income += arr[i].amount;
            else expense += arr[i].amount;
        }
        running += income - expense;                 // last month
        printMonthRow(month, income, expense, running);
    }

    static void printMonthRow(String month, double income, double expense, double running) {
        System.out.println(Util.padRight(month, 8) + " "
                + Util.padLeft(Util.money(income), 9) + " "
                + Util.padLeft(Util.money(expense), 11) + " "
                + Util.padLeft(Util.money(income - expense), 11) + " "
                + Util.padLeft(Util.money(running), 13));
    }

    static void generateSample() {
        String[] cats = {"Food", "Transport", "Housing", "Utilities", "Entertainment", "Education", "Salary"};
        MyRandom r = new MyRandom(System.nanoTime() % 2147483648L);
        for (int i = 0; i < 500; i++) {
            String cat = cats[r.nextInt(cats.length)];
            String type = "EXPENSE";
            if (Util.same(cat, "Salary")) type = "INCOME";
            int month = 1 + r.nextInt(10);
            int day = 1 + r.nextInt(28);
            String date = "2026-" + (month < 10 ? "0" : "") + month + "-" + (day < 10 ? "0" : "") + day;
            double amount = (1000 + r.nextInt(30000)) / 100.0;
            Transaction t = new Transaction(nextId++, date, amount, type, cat, "sample " + i);
            list.add(t);
            table.add(t);
        }
        System.out.println("500 sample transactions added.");
    }

    static void printTotals(double income, double expense) {
        System.out.println("Income:   " + Util.money(income));
        System.out.println("Expenses: " + Util.money(expense));
        System.out.println("Savings:  " + Util.money(income - expense));
    }

    static void printAll(Transaction[] arr) {
        if (arr.length == 0) { System.out.println("No transactions."); return; }
        System.out.println("ID    Date        Type     Category         Amount  Description");
        for (int i = 0; i < arr.length; i++) System.out.println(arr[i]);
        System.out.println(arr.length + " transaction(s).");
    }

    // ---------- input helpers (only Scanner.nextLine is used) ----------
    static String readText(String prompt) {
        System.out.print(prompt);
        return Util.commasToSemicolons(Util.trim(sc.nextLine()));   // commas would break the CSV
    }

    static String readRequired(String prompt) {
        while (true) {
            String s = readText(prompt);
            if (s.length() > 0) return s;
            System.out.println("This cannot be empty.");
        }
    }

    static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = Util.trim(sc.nextLine());
            if (Util.isInt(s)) return Util.toInt(s);
            System.out.println("Please enter a whole number.");
        }
    }

    static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = Util.trim(sc.nextLine());
            if (Util.isNumber(s)) return Util.toNumber(s);
            System.out.println("Please enter a valid positive number.");
        }
    }

    static String readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = Util.trim(sc.nextLine());
            if (Util.isDate(s)) return s;
            System.out.println("Use the format yyyy-MM-dd, e.g. 2026-09-15.");
        }
    }

    static String readType() {
        while (true) {
            int t = readInt("Type (1=Income, 2=Expense): ");
            if (t == 1) return "INCOME";
            if (t == 2) return "EXPENSE";
        }
    }
}
