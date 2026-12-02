package hr_commander.services;

import hr_commander.models.Employee;

import java.util.ArrayList;

/**
 * Enterprise supervisor engine monitoring legal compliance, deadlines, and documentation.
 */
public class Supervisor {

    private ArrayList<Employee> staffList;

    /**
     * Constructor accepts live employee collection from the database via DAO.
     *
     * @param staffList populated list of active employees
     */
    public Supervisor(ArrayList<Employee> staffList) {
        this.staffList = staffList;
    }

    // =========================================================================
    // 1. DEFAULT ACTIVE RADAR
    // =========================================================================

    /**
     * Returns all active compliance breaches (Expired contracts, expired medicals, expired BZR).
     *
     * @return list of non-compliant employees
     */
    public ArrayList<Employee> getExpiredComplianceAlerts() {
        ArrayList<Employee> list = new ArrayList<>();
        for (Employee e : this.staffList) {
            if (e.isActive() && (e.isContractExpired() || e.isMedicalExpired() || e.isBzrExpired() || e.isDriverLicenseExpired() || e.isIdCardExpired())) {
                list.add(e);

            }
        }
        return list;
    }

    /**
     * Returns all critical deadlines (0 to 3 days remaining) across all documents.
     *
     * @return list of critical alerts
     */

    public ArrayList<Employee> getCriticalAlerts() {
        ArrayList<Employee> list = new ArrayList<>();
        for (Employee e : this.staffList) {
            if (e.isActive() && (e.isContractCritical() || e.isMedicalCritical() || e.isBzrCritical() || e.isDriverLicenseCritical() || e.isIdCardCritical())) {
                list.add(e);

            }

        }
        return list;
    }

    /**
     * Returns urgent deadlines (4 to 30 days remaining) across all documents.
     *
     * @return list of urgent alerts
     */
    public ArrayList<Employee> getUrgentAlerts() {
        ArrayList<Employee> list = new ArrayList<>();
        for (Employee e : this.staffList) {
            if (e.isActive() && (e.isContractUrgent() || e.isMedicalUrgent() || e.isBzrUrgent() || e.isDriverLicenseUrgent() || e.isIdCardUrgent())) {
                list.add(e);
            }
        }
        return list;
    }
    // =========================================================================
    // 2. PLANNING RADAR (31 to 60 days) - CHECKBOX
    // =========================================================================

    /**
     * Returns upcoming deadlines for long-term monthly planning (31 to 60 days ahead).
     *
     * @return list of upcoming planning alerts
     */
    public ArrayList<Employee> getUpcomingPlanningAlerts() {
        ArrayList<Employee> list = new ArrayList<>();
        for (Employee e : this.staffList) {
            if (e.isActive() && (e.isContractUpcoming() || e.isMedicalUpcoming() || e.isBzrUpcoming() || e.isDriverLicenseUpcoming() || e.isIdCardUpcoming())) {
                list.add(e);
            }
        }
        return list;

    }
    // =========================================================================
    // 3. STATUTORY 24-MONTH RULE & INCOMPLETE DOCUMENTATION
    // =========================================================================

    /**
     * Filters employees requiring permanent contract transition (Labor Law Art. 37).
     *
     * @return list of candidates for permanent status
     */
    public ArrayList<Employee> getCandidatesForPermanent() {
        ArrayList<Employee> list = new ArrayList<>();
        for (Employee e : this.staffList) {
            if (e.isActive() && !e.isPermanent() && e.isTimeForPermanentContract()) {
                list.add(e);
            }
        }
        return list;
    }

    /**
     * Returns employees with incomplete personnel files (missing bank account, medical, BZR, etc.).
     *
     * @return list of employees with missing files
     */
    public ArrayList<Employee> getEmployeesWithIncompleteFiles() {
        ArrayList<Employee> list = new ArrayList<>();
        for (Employee e : this.staffList) {
            if (e.isActive() && e.hasIncompleteDocumentation()) {
                list.add(e);
            }
        }
        return list;
    }
    /**
     * Filters active employees who still have unused OLD vacation days approaching June 30th.
     *
     * @return list of employees with pending old vacation
     */

    public ArrayList<Employee> getEmployeesWithExpiringOldVacation(){
        ArrayList<Employee> list = new ArrayList<>();

        for (Employee emp : this.staffList){
            if (emp.isActive() && emp.getOldVacation() > 0){

            }
        }
        return list;
    }

    // ===============================
    // HIERARCHY & CHAIN OF COMMAND
    // ===============================

    /**
     * Resolves the direct manager using enterprise systematization (job roles)
     * with manual override support.
     * @param targetEmployee employee for whom we resolve the direct manager
     * @return direct manager
     */

public Employee getDirectBoss(Employee targetEmployee){

    if (targetEmployee.getManagerId() != null){
        for (Employee potentialBoss : this.staffList){
            if (potentialBoss.getEmployeeId() == targetEmployee.getManagerId()){
                return potentialBoss;
            }
        }
    }
    if (targetEmployee.getReportsToPositionId() != null){
        for (Employee potentialBoss : this.staffList){
            if (potentialBoss.getJobId() != null && potentialBoss.getJobId().equals(targetEmployee.getReportsToPositionId())){
                return potentialBoss;
            }
        }
    }
    return targetEmployee;
}
    /**
     * Finds the ultimate operational head (top of the company pyramid).
     *
     * @param current employee from whom we climb the ladder
     * @return ultimate boss at the very top
     */

    public Employee getUltimateBoss(Employee current){
        Employee boss = getDirectBoss(current);


        // If the employee is their own boss, we reached the ceiling
        if (boss.getEmployeeId() == current.getEmployeeId()){
            return current;
        }

       // Climb to the next step
        return getUltimateBoss(boss);
    }
    /**
     * Resolves the active acting manager. If the direct manager is on sick leave
     * or vacation, automatically routes approval to their designated deputy or climbs up.
     *
     * @param targetEmployee employee requesting approval
     * @return active acting manager
     */

    public Employee getActingBoss(Employee targetEmployee){
        //Find direct boss through our clean systematizatiion
        Employee directBoss = getDirectBoss(targetEmployee);

        if (!directBoss.isOnLeave()){
            return directBoss;
        }
        System.out.println("INFO: Šef [" + directBoss.getFullName() + "] je na odsustvu/bolovanju! Trazim zamenu...");

        //Check if there is an active deputy assigned
        if (directBoss.getDeputyId() != null){
            for (Employee deputy :this.staffList){
                if (deputy.getEmployeeId() == directBoss.getDeputyId() && !deputy.isOnLeave()){
                    return deputy;
                }
            }
        }
        //Fallback: If no deputy available, climb to the ultimate boss
        return getUltimateBoss(directBoss);
    }


}