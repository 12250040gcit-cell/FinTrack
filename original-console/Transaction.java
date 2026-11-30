public class Transaction {
    int id;
    String date;        // "yyyy-MM-dd" (text dates sort correctly)
    double amount;
    String type;        // "INCOME" or "EXPENSE"
    String category;
    String description;

    public Transaction(int id, String date, double amount, String type,
                       String category, String description) {
        this.id = id;
        this.date = date;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.description = description;
    }

    public String toCsv() {
        return id + "," + date + "," + Util.money(amount) + "," + type + "," + category + "," + description;
    }

    public String toString() {
        return Util.padRight("" + id, 5) + " " + Util.padRight(date, 11) + " "
                + Util.padRight(type, 8) + " " + Util.padRight(category, 14) + " "
                + Util.padLeft(Util.money(amount), 10) + "  " + description;
    }
}
