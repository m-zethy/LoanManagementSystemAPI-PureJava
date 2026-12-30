# Loan Management System API (Pure Java)

> **Trial project, unfinished.** I built this to understand what an API is by making one by hand, without a web framework. The server accepts requests but does **not** return loan data yet.

## Project Series

1. [Java Swing with file storage](https://github.com/m-zethy/JavaSwingProjectOOP)
2. [Java Swing with MySQL](https://github.com/m-zethy/LoanManagementSystem-IntegratedSQL)
3. [**API in pure Java**](https://github.com/m-zethy/LoanManagementSystemAPI-PureJava) (you are here, unfinished)
4. [REST API with Spring Boot](https://github.com/m-zethy/LoanManagementSystemAPI-SpringBoot)
5. [Java Swing client application](https://github.com/m-zethy/LoanManagementSystemAPI-ClientSide)

Where version 2 is a desktop app that talks to the database directly, this trial explores putting a server between the client and the database.

## Current Status

| Part | State |
|---|---|
| TCP server on port 8080 | Implemented |
| Passing requests between threads with queues | Implemented |
| Reading the HTTP request line and headers | Implemented, with a bug (see below) |
| Building resource relationships from database foreign keys | Implemented |
| Working out nested routes and fetching IDs for `GET` | Written, not connected to the server |
| Building JSON responses | Partly written, not connected to the server |
| `POST`, `PUT`, `PATCH`, `DELETE` | Empty placeholders |

At the moment, an accepted request gets a `200 OK` with no body.

## Technologies Used

- Java (sockets, threads, `BlockingQueue`)
- MySQL 8.4 and JDBC with MySQL Connector/J
- NetBeans (Apache Ant project)

No web framework or JSON library is used.

## Architecture

```
Client → ReceivingServer → ManagementServer → RespondingServer → Client
          (read request)     (process)          (send response)
              └─ queue ─────────┘└──── queue ───────┘
```

`MainServer` starts each stage on its own thread.

**Design decisions**

- **Separate stages joined by bounded queues**, so reading, processing and responding have their own places to grow.
- **Routes come from the database's foreign keys.** The relationships between `borrowers`, `loans` and `payments` are read from JDBC metadata instead of being typed into the code.
- **A shared interface for data classes** lets the routing code ask any resource for its IDs.

## Database Structure

`borrowers` → `loans` → `payments`

Each of the three has a change-set table and an audit-log table for recording edits. The full structure is in [`database.sql`](database.sql).

## Setup

**Prerequisites:** JDK 26, MySQL 8.4 and [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/).

```bash
git clone https://github.com/m-zethy/LoanManagementSystemAPI-PureJava.git
cd LoanManagementSystemAPI-PureJava
mysql -u root -p -e "source database.sql"
```

**Configuration:** edit `src/DatabaseConnection/MainDatabaseConnection.java` with your own database URL, username and password.

> The password that appears in this repository's source or history has been changed and no longer works.

## How to Run

In NetBeans, add your copy of Connector/J under **Libraries**, then right-click `CentralServer/MainServer.java` and choose **Run File**. (The project's default main class is not the right entry point.)

Press Enter in the console to stop the server.

To send a test request that gets past the current header checks (in PowerShell, type `curl.exe` instead of `curl`):

```bash
curl -i --http1.0 -H "User-Agent:" http://localhost:8080/borrowers
```

The `Client.java` class is an early socket experiment. It sends plain text rather than HTTP, so the current server rejects it.

## What I Learned

To me, an API is what connects the client and the server. In this challenge I saw that data travels as bytes in both directions, and both sides have to read it and act on it, with the server also responding. The bytes become text, such as JSON, which each side serializes or deserializes.

The hardest part was the architecture. I designed it entirely myself so it could scale if needed, but making it flexible is where I still struggle. When I later used Spring Boot, I noticed how different its architecture is from mine. I found pros and cons in both.

## Known Issues

- Requests using `HTTP/1.1` are rejected, so browsers can't connect.
- Headers outside a short fixed list, such as `User-Agent`, are rejected.
- A header line without a colon is not handled and can stop the receiving thread.
- Database credentials are written in the source code.

## Future Improvements

I plan to come back and finish this architecture:

- Connect the parser, routing and responses to the server
- Fix the request checks
- Implement the remaining HTTP methods
- Make the design more flexible
- Move credentials to environment variables
