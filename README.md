# 🚀 HR Commander - Java & SQL Automation Tool

![Views](https://komarev.com/ghpvc/?username=JeeLena008&repo=HR_Commander_Java&label=Project%20Views&color=green&style=flat-square)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-Connect-blue?style=for-the-badge&logo=linkedin)](https://www.linkedin.com/in/jelena-krstic-b077a8220)

## 📋 Project Overview
**HR Commander** is an internal ERP and automation system built in Java, designed to replace manual, complex Excel spreadsheets in human resources departments. The system enforces strict compliance with the **Serbian Labor Law (Zakon o radu)**, automates contract lifecycles, and manages personnel documentation across a normalized MySQL backend.

---

### 💻 Technical Stack & Architecture
* **Core Language:** Java Core (JDK 17 / JDK 24)
* **Database:** MySQL 8.0 (Normalized Relational Schema via JDBC)
* **Architecture Patterns:**
    * **OOP Inheritance & Polymorphism:** Abstract `Employee` base class with specialized roles (`TruckDriver`, `OfficeWorker`, `Engineer`, `MachineryOperator`).
    * **Service & DAO Layer:** Decoupled data access (`EmployeeDAO`) and business rule supervision (`Supervisor`).
    * **Security:** Externalized configuration (`config.properties`) isolated via `.gitignore`.
    * **Localization:** Native Serbian Latin (Š, Đ, Č, Ć, Ž) encoding via UTF-8 database and runtime streams.


---

## 💻 Enterprise Runtime & Technology Stack

```mermaid
flowchart LR
    subgraph APP [HR Commander Application Layer]
        direction TB
        UI["Main Entry / Test Sandbox\n(HR_Commander.java / TestUnit.java)"]
        Services["Service Engines\n(Supervisor, DocumentEngine)"]
        Models["Domain Models & Entities\n(Employee Hierarchy, Contractor, Company)"]
        DAO["Data Access Layer\n(EmployeeDAO.java)"]
        Utils["Statutory Utilities\n(SerbianHolidays, DatabaseConnection)"]
        
        UI --> Services
        Services --> Models
        Services --> DAO
        DAO --> Utils
    end

    subgraph RUNTIME [Java & External Libraries]
        direction TB
        JDK["Java Core Platform\n(JDK 17 / JDK 24)"]
        POI["Apache POI 5.2.5\n(OpenXML Word .docx Engine)"]
        JDBC["MySQL Connector/J\n(JDBC 8.0 Driver)"]
    end

    subgraph INFRA [Infrastructure & Storage]
        direction TB
        MySQL_DB[("MySQL 8.0 Server\n(hr_commander_db)")]
        Disk[("File System Storage\n(/templates/ & /generated_docs/)")]
    end

    DAO --> JDBC --> MySQL_DB
    Services --> POI --> Disk
    Models --> JDK
```

---

## 🏛️ System Architecture & Statutory Data Flow

```mermaid
flowchart TD
    %% 1. PERSISTENCE LAYER
    subgraph Data_Layer [Data & Persistence Tier]
        Config["config.properties\n(Isolated DB Credentials)"] -.-> DBConn["DatabaseConnection\n(Secure JDBC Singleton)"]
        DBConn --> MySQL[("MySQL Database\n(hr_commander_db)")]
        MySQL <--> DAO["EmployeeDAO\n(Direct Relational Mapping)"]
    end

    %% 2. BUSINESS SUPERVISION & CALENDAR
    subgraph Service_Layer [Business Logic & Supervision Tier]
        DAO --> StaffList["In-Memory Staff Collection\n(ArrayList&lt;Employee&gt;)"]
        Holidays["SerbianHolidays\n(Statutory Calendar 2026/2027)"] -.-> StaffList
        StaffList --> Supervisor["Supervisor Engine\n- Multi-tier Deadline Sensors\n- Chain of Command & Delegation\n- Statutory 24-Month Monitor"]
    end

    %% 3. STATUTORY DOCUMENT FACTORY
    subgraph Document_Factory [Statutory Document Factory Tier]
        Templates[("External Templates\n(/templates/)\n- resenje_odmor_sablon.txt\n- ugovor_o_radu_sablon.docx")] --> DocEngine["DocumentEngine\n(Apache POI & NIO Parser)"]
        StaffList --> DocEngine
        DocEngine --> GenDocs[("Generated Dossier Archive\n(/generated_docs/)\n- Rešenje_*.txt\n- Ugovor_*.docx")]
    end
```

---

## 📐 Domain Class Hierarchy & Statutory Blueprint (UML)

```mermaid
classDiagram
    %% 1. FORMAL STATUTORY INTERFACES
    class Drivable {
        <<interface>>
        +getLicenseExpiryDate() LocalDate
        +getTachographExpiryDate() LocalDate
    }
    class Licensable {
        <<interface>>
        +workWithLicense() void
        +getLicenseNumber() String
    }
    class MachineOperatable {
        <<interface>>
        +getMachineCertificateExpiry() LocalDate
    }

    %% 2. INDEPENDENT DOMAIN ENTITIES
    class CompanyProfile {
        -int id
        -String companyName
        -String city
        -String address
        -String directorName
        -String pib
        -String mb
        +getCompanyName() String
        +getDirectorName() String
        +getPib() String
        +getMb() String
    }

    class VacationRecord {
        -int id
        -int employeeId
        -LocalDate startDate
        -LocalDate endDate
        -int workingDaysUsed
        -String vacationType
        -LocalDate decisionDate
        -LocalDate returnToWorkDate
        -String note
        +getWorkingDaysUsed() int
        +getFormattedDate(date) String
    }

    class Contractor {
        -String fullName
        -String personalId
        -String profession
        -String jobPosition
        -double contractAmount
        -LocalDate medicalExamDate
        -LocalDate safetyTrainingDate
        +getMedicalExamDate() LocalDate
        +getSafetyTrainingDate() LocalDate
    }

    %% 3. MASTER ABSTRACT ROOT (Employee - 27 Domain Attributes)
    class Employee {
        <<abstract>>
        #String fullName
        #String personalId
        #String address
        #String city
        #String phone
        #String profession
        #Integer managerId
        #Integer deputyId
        #boolean isLegalSignatory
        #Integer jobId
        #Integer reportsToPositionId
        #String activeContractNumber
        #LocalDate contractStartDate
        #LocalDate contractEndDate
        #boolean isPermanent
        #boolean isActive
        #LocalDate medicalExamDate
        #LocalDate safetyTrainingDate
        #LocalDate idCardExpiry
        #LocalDate drivingLicenseExpiry
        #LocalDate tachographCardExpiry
        #double individual_salary
        #int oldVacation
        #int newVacation
        #int daysOfVacationUsed
        +calculateFinalSalary()* double
        +calculateCurrentVacation() double
        +calculateRemainingVacation() int
        +deductVacationDays(days, startDate, allowGracePeriod) void
        +isReadyForEmploymentContract() boolean
        +isTimeForPermanentContract() boolean
        +generateContractNumber() String
        +getFormattedDate(date) String
        +getProbationEndDate() LocalDate
        +getProfession() String
        +isContractExpired() boolean
        +isContractCritical() boolean
        +isContractUrgent() boolean
        +isMedicalExpired() boolean
        +isBzrExpired() boolean
        +isDriverLicenseExpired() boolean
        +isTachographExpired() boolean
    }

    %% 4. SPECIALIZED SUBCLASSES (Actual System Hierarchy)
    class TruckDriver {
        -double perDiemAmount
        -LocalDate licenseExpiryDate
        -LocalDate tachographExpiryDate
        +calculateFinalSalary() double
        +getLicenseExpiryDate() LocalDate
        +getTachographExpiryDate() LocalDate
    }
    class OfficeWorker {
        -LocalDate licenseExpiryDate
        +calculateFinalSalary() double
        +getLicenseExpiryDate() LocalDate
        +getTachographExpiryDate() LocalDate
    }
    class FleetManager {
        -LocalDate licenseExpiryDate
        +calculateFinalSalary() double
        +getLicenseExpiryDate() LocalDate
        +getTachographExpiryDate() LocalDate
    }
    class TransportManager {
        +calculateFinalSalary() double
    }
    class Engineer {
        -double projectBonus
        +calculateFinalSalary() double
        +calculateCurrentVacation() double
    }
    class MachineryOperator {
        -double perDiemAmount
        +calculateFinalSalary() double
    }
    class Management {
        -double managementBonus
        +calculateFinalSalary() double
    }

    %% 5. SERVICES & DATA ACCESS
    class HR_Commander {
        +main(args) void
    }
    class Supervisor {
        -ArrayList~Employee~ staffList
        +getDirectBoss(emp) Employee
        +getUltimateBoss(emp) Employee
        +getActingBoss(emp) Employee
        +getExpiredComplianceAlerts() ArrayList
        +getCriticalAlerts() ArrayList
    }
    class DocumentEngine {
        +generateVacationDecision(emp, vac, company) String
        +generateEmploymentContractDocx(emp, company) String
    }
    class EmployeeDAO {
        +getAllEmployeesFromDB() ArrayList
        +updateEmployeeVacationBalance(emp) boolean
        +insertEmployee(emp) boolean
        +getCompanyProfileFromDB() CompanyProfile
        +getVacationHistoryByEmployeeId(id) ArrayList
    }

    %% INHERITANCE
    Employee <|-- TruckDriver : Extends
    Employee <|-- OfficeWorker : Extends
    Employee <|-- FleetManager : Extends
    Employee <|-- TransportManager : Extends
    Employee <|-- Engineer : Extends
    Employee <|-- MachineryOperator : Extends
    Employee <|-- Management : Extends

    %% INTERFACE IMPLEMENTATIONS (Exact match to Java code)
    Drivable <|.. TruckDriver : Implements
    Drivable <|.. OfficeWorker : Implements
    Drivable <|.. FleetManager : Implements

    %% ASSOCIATIONS
    Employee o-- VacationRecord : Aggregates
    Supervisor ..> Employee : Audits
    DocumentEngine ..> Employee : Populates Acts
    DocumentEngine ..> CompanyProfile : Pulls Legal Head
    EmployeeDAO ..> Employee : Maps Records
    HR_Commander --> Supervisor : Coordinates
    HR_Commander --> DocumentEngine : Dispatches
```
## 🗺️ Master Roadmap & Development Backlog

### 🟢 PHASE 1: Core Foundation & Infrastructure (Completed)
- [x] **Abstract Domain Model:** Base `Employee` class encapsulating 27 real-world HR attributes.
- [x] **Subclass Hierarchy:** Role-specific logic for daily allowances (Per Diems), project bonuses, and overtime.
- [x] **Relational Database Integration:** Normalized `employees` and `job_positions` tables in MySQL.
- [x] **Statutory Date Logic:** Automated contract date assignment bypassing weekends and official Serbian holidays.
- [x] **Tooling & Build System:** Full transition to IntelliJ IDEA with Maven dependencies (`mysql-connector-j`).

### 🟡 PHASE 2: Live Supervisor & Deadline Monitoring (Completed)
- [x] **In-Memory Collection Engine:** DAO mapping SQL result sets into dynamic `ArrayList<Employee>`.
- [x] **Multi-Tier Contract Expiry Sensors:**
    - [x] `Upcoming` (31–60 days ahead / Planning stage)
    - [x] `Urgent` (4–30 days ahead / Immediate action)
    - [x] `Critical` (0–3 days ahead / Imminent breach alert)
- [x] **Statutory Limit Monitor:** Enforcing the 24-month cap on fixed-term contracts (Labor Law Article 37).
- [x] **Health & Licensing Monitoring:**
    - [x] Periodic Medical Exam expirations (annual cycle).
    - [x] Professional Driving License & Tachograph Card tracking.
    - [x] Identification Card (Lična karta) expiry dates.

### 🔵 PHASE 3: Vacation Accrual & Usage Engine (Completed)
- [x] **Relational Vacation Schema:** Create `vacation_records` table to track fragmented leaves (*seckanje odmora*).
- [x] **Accrual Logic:** Automated entitlement calculation based on months worked (1.66 days/month).
- [x] **Company Exception Engine:** Legal tracking vs. internal agreement allowing old vacation usage past June 30th.
- [x] **Automated Vacation Decisions:** Instant legal draft generation (*Rešenje o godišnjem odmoru*) replacing manual Word templates.

### 🟣 PHASE 4: Contract & Annex Generation Engine (Current)
- [x] **Dynamic Document Generator:** Replacing multi-template Word Mail Merge with single-source templates.
- [ ] **Supported Contracts:** Fixed-term, Permanent, and Addendums (Aneksi ugovora).
- [x] **Smart Date Formatter:** Native Serbian date formatting (`dd.MM.yyyy.`) eliminating redundant spreadsheet text columns.

### 🟠 PHASE 5: Monthly Payroll Addendum & Event Log
- [ ] **Monthly Variations Log:** Tracking wage garnishments (*Izvršitelji*), sick leaves (*Bolovanja*), and mutual terminations (*Sporazumni raskidi*).
- [ ] **Accounting Data Export:** Clean CSV/Excel hand-off reports for payroll calculation.

### 🚀 PHASE 6: Advanced Expansions ("Šlag na torti")
- [ ] **Modern Dashboard Interface:** Interactive desktop or web UI with real-time status badges.
- [ ] **Role-Based Access Control (RBAC):** Admin, HR Legal, and Accounting permission tiers.
- [ ] **Mobile & QR Time Tracking:** Shift check-in with offline capability and driver telematics integration.

---

## 📬 Contact
[![LinkedIn](https://img.shields.io/badge/LinkedIn-0077B5?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/jelena-krstic-b077a8220)

---
*Generated & Maintained by HR Commander System*