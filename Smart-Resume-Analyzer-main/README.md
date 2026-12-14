# SmartHire: Resume Analyzer and Job Matching System
**Course: Programming in Java (25CSE0202)**

---

## Project Overview

**SmartHire** is a desktop Java application (Swing GUI + interactive Console mode) engineered to automate the recruitment workflow:
- Ingest and parse candidate resumes from physical **TXT** (and optional **PDF**) files.
- Manage candidate profiles and job descriptions with permanent **SQLite** JDBC persistence (with automatic fallback to tab-separated files in `database/`).
- Evaluate candidate compatibility using a **4-pillar dynamic weighted matching algorithm**:
  - **Technical Skills**: 40%
  - **Work Experience**: 25%
  - **Educational Qualifications**: 20%
  - **Projects & Certifications**: 15%
- Identify skill gaps with **Set-based classification** (`HashSet`, `LinkedHashSet`, `TreeSet`) and generate personalized career learning roadmaps.
- Rank candidate pools using **PriorityQueue Max-Heaps**, **TreeMaps**, **Comparators**, and **Java Stream API**, plus a **Candidate x Job** `double[][]` matrix.
- Process bulk resume uploads asynchronously using a **Producer-Consumer Multithreaded Architecture** (`wait()`, `notifyAll()`, `Thread`, `Runnable`, Daemon threads).
- Import and export candidate records and matching reports in **CSV** and **TXT** formats.

---
hehhehe
## Package & Directory Architecture

```
Smart-Resume-Analyzer-main/
├── pom.xml                                      # Maven build configuration (Java 17)
├── run.bat                                      # Windows Command Prompt launcher
├── run.ps1                                      # Windows PowerShell launcher
├── database/                                    # Permanent SQLite database & fallback store
│   ├── smarthire.db                             # SQLite database
│   ├── candidates_data.txt                      # Fallback candidate store
│   ├── jobs_data.txt                            # Fallback job store
│   └── match_results_data.txt                   # Fallback match results store
├── lib/                                         # Bundled SQLite JDBC & Apache PDFBox JARs
├── resumes/                                     # Sample TXT resumes for single & bulk parsing
├── reports/                                     # Generated TXT and CSV exports
└── src/main/java/
    ├── gui/                                     # Swing GUI shell, theme, components & panels
    ├── main/                                    # Interactive 15-Option Console Menu (--console)
    ├── model/                                   # Person, Candidate, Job, Resume, MatchResult
    ├── service/                                 # Parsers, SkillExtractor, Matching, Ranking
    ├── database/                                # DatabaseManager & SampleDataSeeder
    ├── multithreading/                          # Producer-Consumer batch resume pipeline
    ├── report/                                  # ReportGenerator & CSV I/O
    ├── exceptions/                              # Custom domain exceptions
    └── util/                                    # InputValidator & DataManager<T>
```

---

## How to Run

### PowerShell (Recommended on Windows)
```powershell
cd Smart-Resume-Analyzer-main
.\run.ps1
```
Pass `--console` to launch the classic 15-option console interface:
```powershell
.\run.ps1 --console
```

### Command Prompt
```cmd
cd Smart-Resume-Analyzer-main
run.bat
```

### Direct JDK Command Line
```powershell
cd Smart-Resume-Analyzer-main
$files = (Get-ChildItem -Path src\main\java -Filter *.java -Recurse).FullName
javac --release 17 -encoding UTF-8 -cp "lib/*" -d target/classes $files
java -cp "target/classes;lib/*" gui.SmartHireGuiMain
```

### Maven (if installed)
```bash
mvn clean compile exec:java
```
