package hr_commander.services;

import hr_commander.models.*;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Enterprise Verification Laboratory (TestUnit).
 * Central testing sandbox verifying end-to-end statutory compliance,
 * vacation engine, organizational hierarchy, and dynamic contract generation.
 */
public class TestUnit {

    public static void main(String[] args) {

        // 0. ENCODING CONFIGURATION (Enforce UTF-8 for Serbian Latin characters)
        try {
            System.setOut(new java.io.PrintStream(System.out, true, "UTF-8"));
        } catch (java.io.UnsupportedEncodingException e) {
            System.out.println("Encoding error: " + e.getMessage());
        }

        // Initialize core data access and document services
        EmployeeDAO dao = new EmployeeDAO();
        DocumentEngine docEngine = new DocumentEngine();
        CompanyProfile company = dao.getCompanyProfileFromDB();

        // Load active workforce from MySQL into memory
        ArrayList<Employee> dbStaff = dao.getAllEmployeesFromDB();
        Supervisor supervisor = new Supervisor(dbStaff);

        // =========================================================================
        // 📋 CHAPTER 1: HR COMMANDER 360° STATUTORY SUPERVISOR AUDIT
        // =========================================================================
        System.out.println("\n========================================================");
        System.out.println("          HR COMMANDER - 360° SUPERVISOR AUDIT          ");
        System.out.println("========================================================");

        // 1.1 Expired compliance & statutory breaches (< 0 days)
        ArrayList<Employee> expired = supervisor.getExpiredComplianceAlerts();
        System.out.println("\n🚨 EXPIRED DEADLINES / COMPLIANCE BREACHES: " + expired.size());
        for (Employee emp : expired) {
            System.out.println("   [!] " + emp.getFullName() + " | Position: " + emp.getJobPosition());
        }

        // 1.2 Critical deadlines (0 to 3 days remaining)
        ArrayList<Employee> critical = supervisor.getCriticalAlerts();
        System.out.println("\n⚡ CRITICAL DEADLINES (0 - 3 DAYS): " + critical.size());
        for (Employee emp : critical) {
            System.out.println("   -> " + emp.getFullName() + " | Contract ends: " + emp.getFormattedDate(emp.getContractEndDate()));
        }

        // 1.3 Urgent deadlines for current month (4 to 30 days)
        ArrayList<Employee> urgent = supervisor.getUrgentAlerts();
        System.out.println("\n🟡 URGENT PROCESSING (4 - 30 DAYS): " + urgent.size());
        for (Employee emp : urgent) {
            System.out.println("   -> " + emp.getFullName() + " | Contract ends: " + emp.getFormattedDate(emp.getContractEndDate()));
        }

        // 1.4 Upcoming long-term planning horizon (31 to 60 days ahead)
        ArrayList<Employee> upcoming = supervisor.getUpcomingPlanningAlerts();
        System.out.println("\n🔵 UPCOMING PLANNING HORIZON (31 - 60 DAYS): " + upcoming.size());
        for (Employee emp : upcoming) {
            System.out.println("   -> " + emp.getFullName() + " | Contract ends: " + emp.getFormattedDate(emp.getContractEndDate()));
        }

        // 1.5 Incomplete personnel files diagnostic
        ArrayList<Employee> incomplete = supervisor.getEmployeesWithIncompleteFiles();
        System.out.println("\n📁 INCOMPLETE PERSONNEL DOSSIERS: " + incomplete.size());
        for (Employee emp : incomplete) {
            System.out.println("   ❌ " + emp.getFullName() + " -> MISSING: " + emp.getMissingDocumentationDetails());
        }

        // =========================================================================
        // 🏖️ CHAPTER 2: STATUTORY VACATION ENGINE & DEDUCTION
        // =========================================================================
        System.out.println("\n========================================================");
        System.out.println("          STATUTORY VACATION ENGINE & DEDUCTION         ");
        System.out.println("========================================================");

        // Select employee for vacation calculation test
        Employee testEmployee = dbStaff.get(0);

        // Schedule vacation leave in October (15 statutory working days)
        VacationRecord testVacation = new VacationRecord(
                testEmployee.getEmployeeId(),
                LocalDate.of(2026, 10, 6),
                LocalDate.of(2026, 10, 26),
                "NEW"
        );

        System.out.println("Employee: " + testEmployee.getFullName());
        System.out.println("Vacation Period: " + testVacation.getFormattedDate(testVacation.getStartDate()) + " to " + testVacation.getFormattedDate(testVacation.getEndDate()));
        System.out.println("Automated Working Days Calculated: " + testVacation.getWorkingDaysUsed() + " days");
        System.out.println("Statutory Decision Date (15 days prior): " + testVacation.getFormattedDate(testVacation.getDecisionDate()));
        System.out.println("Duty Return to Work Date: " + testVacation.getFormattedDate(testVacation.getReturnToWorkDate()));

        // Vacation deduction logic: Deplete prior-year balance before current entitlement
        testEmployee.setOldVacation(5);
        testEmployee.setNewVacation(20);
        testEmployee.setDaysOfVacationUsed(0);
        testEmployee.deductVacationDays(testVacation.getWorkingDaysUsed(), testVacation.getStartDate(), true);

        System.out.println("\nBalance after deduction:");
        System.out.println("   -> Remaining Old Vacation: " + testEmployee.getOldVacation() + " days");
        System.out.println("   -> Remaining New Vacation: " + testEmployee.getNewVacation() + " days");
        System.out.println("   -> Total Remaining for Year: " + testEmployee.calculateRemainingVacation() + " days");

        // Generate formal statutory vacation decision (.txt)
        String decisionPath = docEngine.generateVacationDecision(testEmployee, testVacation, company);
        System.out.println("📄 Vacation Decision generated at: " + decisionPath);

        // =========================================================================
        // 🌲 CHAPTER 3: ORGANIZATIONAL HIERARCHY & DELEGATION ENGINE
        // =========================================================================
        System.out.println("\n========================================================");
        System.out.println("          ORGANIZATIONAL HIERARCHY & DELEGATION         ");
        System.out.println("========================================================");

        Employee directManager = supervisor.getDirectBoss(testEmployee);
        Employee ultimateBoss = supervisor.getUltimateBoss(testEmployee);

        System.out.println("Employee: " + testEmployee.getFullName() + " (" + testEmployee.getJobPosition() + ")");
        System.out.println("   -> 1. Direct Manager (via Systematization): " + directManager.getFullName() + " (" + directManager.getJobPosition() + ")");
        System.out.println("   -> 2. Ultimate Operational Head (Top of Pyramid): " + ultimateBoss.getFullName() + " (" + ultimateBoss.getJobPosition() + ")");

        // Test dynamic delegation during manager sick leave/absence
        directManager.setOnLeave(true); // Simulate direct manager absence
        Employee actingManager = supervisor.getActingBoss(testEmployee);
        System.out.println("   -> 3. Manager is on leave! Request routed to: " + actingManager.getFullName() + " (" + actingManager.getJobPosition() + ")");
        directManager.setOnLeave(false); // Reset status

        // =========================================================================
        // 📜 CHAPTER 4: APACHE POI WORD CONTRACT GENERATION & LEDGER
        // =========================================================================
        System.out.println("\n========================================================");
        System.out.println("          APACHE POI WORD CONTRACT GENERATION           ");
        System.out.println("========================================================");

        // Generate populated Microsoft Word contract (.docx)
        String contractPath = docEngine.generateEmploymentContractDocx(testEmployee, company);
        System.out.println("📄 Word Contract successfully generated: " + contractPath);

        // Record generated document metadata in MySQL ledger
        boolean documentPersisted = dao.insertDocumentRecord(
                testEmployee.getEmployeeId(),
                "UGOVOR",
                testEmployee.getActiveContractNumber(),
                contractPath
        );

        if (documentPersisted) {
            System.out.println("✅ Document status successfully persisted in MySQL ledger ('CEKA_POTPIS')!");
        }

        System.out.println("\n========================================================");
        System.out.println("          TEST PROTOCOL SUCCESSFULLY COMPLETED          ");
        System.out.println("========================================================");

    } // end main
}     // end TestUnit