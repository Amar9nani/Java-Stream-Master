# Deloitte API Reliability Analyzer

## Candidate Details

| Field | Value |
|---|---|
| **Full Name** | Nanduri Venkata Durga Amarnadh |
| **Email** | namarnadh.9@gmail.com |
| **College** | Bharath Institution of Higher Education and Research |
| **Skill Track** | Java & API Development |

---

## Project Description

Enterprise consulting environments often suffer from API reliability problems such as poor performance, integration failures, memory leaks, and concurrency issues.

This project simulates an **AI-Inspired API Reliability Analyzer** that detects such problems using Java Streams and structured log analysis.

The system processes simulated API logs from 10 enterprise endpoints and produces a professional diagnostic report highlighting:

- Performance bottlenecks (slow APIs breaching SLO thresholds)
- Failure rates per endpoint (HTTP 4xx / 5xx detection)
- Suspicious user request spikes (credential abuse / retry loops)
- Concurrency risks (thread contention patterns)
- Memory leak indicators (heap growth anomalies)

---

## Problem Statement

In real consulting engagements at firms like Deloitte, enterprise Java/API systems commonly suffer from:

| Problem | Impact |
|---|---|
| Memory leaks | OOM crashes in production, unplanned restarts |
| API latency | SLO breaches, cascading service failures |
| Concurrency overload | Thread pool exhaustion, request queuing |
| High failure rates | Revenue loss, poor user experience |
| Vague requirements | Integration contract mismatches (4xx errors) |

Traditional monitoring tools surface these problems **after** users experience them. A proactive analyzer — like this project — detects them from log patterns **before** they impact production.

---

## My Approach

1. **Data Modeling** — Designed `ApiLog` to capture the 5 most diagnostically valuable fields from a production API call (response time, status code, user, memory, endpoint name).

2. **Stream-Based Processing** — Used Java Streams for all analysis: grouping by endpoint, computing averages, filtering by thresholds, and counting anomalies. This mirrors how real APM tools process log streams efficiently.

3. **Threshold-Based Alerting** — Applied engineering-reasonable thresholds:
   - Slow API: >1000ms average response
   - High error rate: >10% of calls returning 4xx/5xx
   - User spike: >15 requests in the log window
   - Concurrency risk: >40% of calls slow AND >20 slow calls
   - Memory leak: >150MB avg AND >2x cluster baseline

4. **Separated Concerns** — Split analysis into three focused classes (`ApiAnalyzer`, `ConcurrencyRiskDetector`, `MemoryLeakDetector`) so each responsibility is independently testable and maintainable.

5. **Realistic Simulation** — Generated log data with intentional reliability problems embedded (one high-error endpoint, one memory-growing endpoint, one high-concurrency endpoint, one spike user) to validate the detection logic.

---

## Project Structure

```
java-api-analyzer/
├── Main.java                   # Entry point — generates logs, runs all analyzers
├── ApiLog.java                 # Data model for a single API call log entry
├── ApiAnalyzer.java            # Core analysis: slow APIs, error rates, user spikes
├── ConcurrencyRiskDetector.java  # Thread contention risk detection
├── MemoryLeakDetector.java     # Heap memory growth pattern detection
└── README.md                   # This file
```

---

## Key Features

- API performance monitoring (latency SLO breach detection)
- Failure rate detection per endpoint (4xx and 5xx breakdown)
- Suspicious user request spike analysis
- Concurrency overload detection via slow-call ratio analysis
- Memory leak pattern analysis using heap growth heuristics
- Java Stream-based data processing throughout
- Structured, professional console report output

---

## Technologies

| Technology | Purpose |
|---|---|
| **Java** (JDK 17+) | Core language |
| **Java Streams API** | Log data processing and aggregation |
| **Java Collections Framework** | Data grouping and aggregation (Map, List) |
| No external frameworks or dependencies | Pure Java only |

---

## How to Run the Project

### Prerequisites

- Java JDK 8 or higher installed
- No external dependencies or build tools required

### Compile

```bash
javac *.java
```

### Run

```bash
java Main
```

### Expected Output

The program will simulate a window of API log data across 10 enterprise endpoints and print a structured reliability analysis report:

```
=================================================================
     DELOITTE API RELIABILITY ANALYZER
     AI-Inspired Diagnostic Report
=================================================================
  Candidate : Nanduri Venkata Durga Amarnadh
  Email     : namarnadh.9@gmail.com
  College   : Bharath Institution of Higher Education and Research
  Track     : Java & API Development
=================================================================

Log window summary: 454 API call records analyzed

--- API Performance Analysis ---
--- Failure Rate Analysis ---
--- Suspicious User Request Spikes ---
--- Concurrency Risk Detection ---
--- Memory Leak Indicators ---

=================================================================
  Reliability analysis complete.
  Recommend immediate review of flagged endpoints.
  Next steps: heap profiling + thread dump analysis.
=================================================================
```

---

## Code Quality

- Clean, readable, logically structured code with engineering comments
- No runtime errors — compiles and runs successfully on standard JDK
- No external dependencies — pure Java only
- Simple console output formatting for readability
- Fixed random seed (42) ensures reproducible output across runs
