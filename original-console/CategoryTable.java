public class CategoryTable {
    class Entry {
        String category;
        MyList list = new MyList();   // all transactions of this category
        Entry next;                   // chaining for collisions
        Entry(String category) { this.category = category; }
    }

    Entry[] table = new Entry[31];
    int count = 0;                    // number of different categories

    private String makeKey(String category) {
        return Util.toLower(Util.trim(category));
    }

    private int hash(String key) {
        int h = 0;
        for (int i = 0; i < key.length(); i++) {
            h = (h * 31 + key.charAt(i)) % table.length;
        }
        return h;
    }

    private Entry findEntry(String key) {
        Entry e = table[hash(key)];
        while (e != null) {
            if (Util.same(e.category, key)) return e;
            e = e.next;
        }
        return null;
    }

    public void add(Transaction t) {
        String key = makeKey(t.category);
        Entry e = findEntry(key);
        if (e == null) {
            e = new Entry(key);
            int slot = hash(key);
            e.next = table[slot];
            table[slot] = e;
            count++;
        }
        e.list.add(t);
    }

    public void remove(Transaction t) {
        Entry e = findEntry(makeKey(t.category));
        if (e != null) e.list.remove(t.id);
    }

    public MyList get(String category) {
        Entry e = findEntry(makeKey(category));
        if (e == null) return null;
        return e.list;
    }

    public String[] categories() {
        String[] names = new String[count];
        int i = 0;
        for (int s = 0; s < table.length; s++) {
            Entry e = table[s];
            while (e != null) {
                names[i++] = e.category;
                e = e.next;
            }
        }
        return names;
    }
}
