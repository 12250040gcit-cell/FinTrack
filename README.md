# FinTrack — Spring Boot + Java

A student-level personal finance tracker using Java data structures and a responsive HTML dashboard. It stores all transactions in one CSV file shared by the web app and the original console program.

## Requirements
- Java 17 or newer
- Maven 3.8+

## Run the web app
From the `FinTrackSpringBoot` project folder:

```bash
mvn spring-boot:run
```

Then open <http://localhost:8080>.

## Features
- Add, edit, delete and list income/expense transactions
- CSV persistence in `data/transactions.csv`
- Search by text, category, type, date range, and minimum/maximum amount
- Sort by date (merge sort), amount (quicksort), category, description, type, and ID
- Find a transaction by ID using the binary-search algorithm
- Income/expense/balance summary and savings rate
- Monthly savings history with monthly and cumulative savings
- Category spending totals using a custom hash table and top-category ranking using a max-heap
- **Category management:** add new income/expense categories and rename existing ones from the Categories page. Renaming also updates every transaction that uses the old name. Categories are saved in `data/categories.csv`, and all dropdowns (add income, add expense, edit, filter) are filled from this list.
- **Top spending (3–5):** the dashboard shows the top 3, 4 or 5 spending categories (default 5) with rank, amount and share of total spending; Insights & Savings shows the full ranked breakdown.
- Cleaner interface: ranked spending list, dedicated Categories page, clearer empty states and messages, and a Quick actions panel
- Sign-up and log-in with session-based authentication; passwords are stored as salted PBKDF2 hashes, not plain text
- Profile page showing the account name, email, and join date, plus logout
- Responsive dashboard for desktop and mobile screens
- The `original-console/` program uses the same `data/transactions.csv` file when launched from this project root. To compile and run it from the project root, use `javac -d console-classes original-console/*.java` and then `java -cp console-classes FinTrack`. Stop one interface before editing data in the other to avoid concurrent writes.

## Verify 500 transactions
Start Spring Boot in one terminal. In a second terminal, from this project folder run:

```bash
python3 scripts/smoke-test-500.py
```

The script creates 500 uniquely named temporary transactions, checks searching, all six sort options, ID lookup, summary and savings history, and then deletes the temporary records. Keep the app running for the full test. If interrupted, search for descriptions starting with `FINTRACK_SMOKE_` and remove any remaining test records from the dashboard.

## Account features
- New users can sign up with name, email, and a password of at least 8 characters.
- Existing users can log in, view their profile, and log out.
- Account records are saved in `data/users.csv` (created automatically).
- This coursework version follows the proposal's local-storage scope: transactions remain in the shared `data/transactions.csv` file rather than being separated by account. Do not use real financial information or deploy this demo publicly without adding per-user transaction isolation, HTTPS, and production security settings.

## Main API routes
- `POST /api/auth/signup`
- `POST /api/auth/login`
- `GET /api/auth/me`
- `POST /api/auth/logout`
- `GET /api/transactions`
- `GET /api/transactions/{id}` — binary-search ID lookup
- `GET /api/transactions/search?q=food&dateFrom=2026-01-01&dateTo=2026-12-31&minAmount=10&maxAmount=100&category=Food%20%26%20Dining&type=Expense`
- `GET /api/transactions/sorted?by=date|amount|category|title|type|id`
- `POST /api/transactions`
- `PUT /api/transactions/{id}`
- `DELETE /api/transactions/{id}`
- `GET /api/summary`
- `GET /api/categories` — list categories (`?type=Income|Expense`) with usage count and total
- `POST /api/categories` — add a category, body `{"name":"Pets","type":"Expense"}`
- `PUT /api/categories/{id}` — rename a category, body `{"name":"New name"}` (updates its transactions)
- `DELETE /api/categories/{id}` — delete a category. If transactions use it, add `?moveTo=<other category id>` to move them first (otherwise 409)
- `GET /api/categories/top?limit=5` — expense categories ranked highest-first; omit `limit` for all
- `GET /api/savings/history`

Transaction JSON example:

```json
{
  "title": "Lunch",
  "category": "Food & Dining",
  "date": "2026-10-28",
  "type": "Expense",
  "amount": 120.00
}
```

## Shared CSV notes
The file format is `id,title,category,date,type,amount`. Both interfaces read and write this format. Always close the console app before using the web app (and vice versa) to prevent one process from overwriting the other's latest changes.

## Proposal scope checklist

| Proposal requirement | Where to check it |
|---|---|
| Add, edit, delete transactions | Dashboard / Transactions; add a transaction, then edit and delete it |
| Record income and expenses | Add Income / Add Expense; transaction form type |
| Categorise expenses | Transaction category field; use Food, Transport, Utilities, Education or another suitable category |
| Track savings and view history | Insights & Savings; monthly and cumulative savings table |
| Search and sort by date, amount or category | Transactions; search/filter controls and Sort dropdown |
| Rank top-spending categories | Dashboard (top 3–5, selectable) and Insights & Savings (full breakdown) |
| Add and edit categories | Categories page; add a category, rename it, then check the dropdowns and transaction list |
| Income, expense and savings summaries | Dashboard cards and Insights & Savings summary cards |
| Mobile and desktop access | Responsive layout; resize browser or test on a phone |
| Local storage / use without internet | Transaction CSV is stored locally in `data/transactions.csv`; run the Spring Boot app on the same computer. The app must already be installed and running, so this is not a hosted website that works while the computer/server is off. |

## Suggested acceptance test before presentation

1. Sign up with a new account and confirm it returns to Login; log in separately.
2. Add one income and two expenses in different categories.
3. Confirm dashboard totals, balance, and savings rate update.
4. Edit one transaction and delete another; confirm the list and totals update.
5. Search by keyword, category, type, date range and amount range.
6. Sort by date, amount and category.
7. Check that top-spending categories are ranked by expense total, and switch the dashboard between top 3, 4 and 5.
7a. Open Categories, add a new expense category, use it in a new expense, then rename it and confirm the transaction shows the new name.
8. Open Insights & Savings and verify the monthly and cumulative savings rows.
9. Restart Spring Boot and confirm transactions remain in `data/transactions.csv`.
10. Run the 500-transaction test below.

**Important scope note:** The proposal excludes multi-user accounts and cloud synchronisation. The requested sign-up/login/profile pages are included as an extra UI feature, but transaction data remains in one local CSV file and is not isolated per account. Treat this as a coursework demo, not a production finance service.

### Account profile updates
- Users can edit their display name and profile photo.
- Users can change their password after confirming their current password.


## Profile fixes (latest update)
- Profile photos are resized/compressed in the browser and saved immediately through `PUT /api/auth/photo`; users no longer need to click Save profile just to keep a photo.
- The profile shows a success or error message after photo upload.
- Profile images are stored in `data/users.csv` with the account record. Keep this file with the project data if you want to retain local account details.
