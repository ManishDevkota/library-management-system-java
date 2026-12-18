# Library Management System (Java)

A Swing-based desktop app for managing books, members, and book
issue/return, with file-based persistence, a generic repository layer,
custom exceptions, and a background auto-save thread.

See **NOTES.md** for a full concept-by-concept breakdown (useful for
viva/report writing) and for ideas on how to extend this project.

## Requirements
- JDK 17+ (tested on JDK 21)

## Build & Run
```bash
cd src
javac -d ../out *.java
java -cp ../out Main
```

## Features
- Add / remove / search books
- Add / remove members
- Issue a book to a member (14-day loan period, checks availability)
- Return a book (auto-calculates late fines)
- View all / active / overdue transactions
- Data auto-saved every 30 seconds in the background, and on exit

## Tech highlights
OOP • Interfaces • Generics • Custom checked exceptions •
Collections & Streams • Object serialization (File I/O) •
Multithreading • Swing GUI • `java.time` API
