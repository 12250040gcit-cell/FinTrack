#!/usr/bin/env python3
"""Create 500 temporary transactions, verify key FinTrack APIs, then remove them.
Run while Spring Boot is running: python3 scripts/smoke-test-500.py
Only records with the unique FINTRACK_SMOKE_ prefix are created and removed.
"""
import json
import urllib.error
import urllib.request
from datetime import date

BASE = "http://localhost:8080/api"
PREFIX = "FINTRACK_SMOKE_"
created_ids = []

def request(path, method="GET", payload=None):
    data = None if payload is None else json.dumps(payload).encode()
    req = urllib.request.Request(BASE + path, data=data, method=method,
                                 headers={"Content-Type": "application/json"})
    try:
        with urllib.request.urlopen(req, timeout=20) as response:
            raw = response.read()
            return None if not raw else json.loads(raw.decode())
    except urllib.error.HTTPError as exc:
        detail = exc.read().decode(errors="replace")
        raise RuntimeError(f"{method} {path} returned HTTP {exc.code}: {detail}") from exc

def main():
    today = date.today().isoformat()
    try:
        print("Creating 500 temporary transactions...")
        for i in range(500):
            t = request("/transactions", "POST", {
                "title": f"{PREFIX}{i:03d}",
                "category": ["Food & Dining", "Transport", "Education", "Other"][i % 4],
                "date": today,
                "type": "Income" if i % 5 == 0 else "Expense",
                "amount": round(10 + (i % 97) * 1.25, 2)
            })
            created_ids.append(t["id"])
        assert len(created_ids) == 500
        found = request("/transactions/search?q=" + PREFIX)
        assert len(found) == 500, f"Expected 500 search results, got {len(found)}"
        for field in ("date", "amount", "category", "title", "type", "id"):
            sorted_rows = request("/transactions/sorted?by=" + field)
            assert len(sorted_rows) >= 500, f"Sort by {field} lost records"
        one = request("/transactions/" + str(created_ids[250]))
        assert one["id"] == created_ids[250], "ID lookup did not return expected transaction"
        history = request("/savings/history")
        assert isinstance(history, list), "Savings history endpoint did not return a list"
        summary = request("/summary")
        assert summary["transactionCount"] >= 500, "Summary count is too low"
        print("PASS: add, 500-record search, all six sort fields, binary-search ID lookup, summary and savings history.")
    finally:
        print(f"Cleaning up {len(created_ids)} temporary records...")
        failures = 0
        for transaction_id in created_ids:
            try:
                request("/transactions/" + str(transaction_id), "DELETE")
            except Exception as exc:
                failures += 1
                print(f"Could not remove temporary transaction {transaction_id}: {exc}")
        if failures:
            print("WARNING: some temporary test records may remain; delete descriptions starting with " + PREFIX)
        else:
            print("Cleanup complete.")

if __name__ == "__main__":
    main()
