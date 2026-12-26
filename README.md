# Library Management System (LMS)

SENG 12233 Object-Oriented Programming final release (**v1.0**) — a Swing desktop Library Management System backed by SQLite and JDBC.

## Author
- **Name:** T.M. Dulan Sasindu Muhandhiram
- **Module:** SENG 12233 (University of Kelaniya)

## Features
- Add books, DVDs, and magazines; search and view availability status
- Add members (`Student` / `Staff`), borrow/return items, view Loan Report and JOIN-backed Loan History
- Background sample book import (`ImportWorker` / `SwingWorker`) with live progress bar
- Daemon `overdue-checker` thread updating overdue counts via `SwingUtilities.invokeLater`
- Synchronized repository and controller compound operations

## Architecture (MVC & Packages)
- `lms.model`: `Book`, `DVD`, `Magazine`, `Member`, `Staff`, `Student`, `LibraryItem`, `Loanable`, `Reservable`
- `lms.dao`: `Database`, `ItemDAO`, `MemberDAO`, `LoanDAO`
- `lms.service`: `Library`, `LibraryController`, `Repository`, `OverdueChecker`
- `lms.ui`: `MainFrame`
- `lms`: `GuiMain`, `ImportWorker`, `DaoDemo`, `RaceDemo`
- `lms.exception`: `DataAccessException`, `ItemNotAvailableException`, `MemberNotFoundException`

## How to Run
```bash
mvn package
java -Dlms.loan.days=0 -jar target/lms-1.0.jar