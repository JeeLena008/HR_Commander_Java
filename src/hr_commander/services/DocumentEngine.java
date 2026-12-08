package hr_commander.services;

import hr_commander.models.CompanyProfile;
import hr_commander.models.Employee;
import hr_commander.models.VacationRecord;
import org.apache.poi.xwpf.usermodel.*;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;


/**
 * Service engine responsible for assembling official legal documents, contracts, and decisions.
 */
public class DocumentEngine {

    /**
     * Reads the external vacation template, populates placeholders, and saves the final document.
     *
     * @param emp     employee taking leave
     * @param vac     vacation record details
     * @param company employer legal profile
     * @return Path to generated file or null if failed
     */
    public String generateVacationDecision(Employee emp, VacationRecord vac, CompanyProfile company) {

        Path templatePath = Path.of("templates/resenje_odmor_sablon.txt");

        try {
            String content = Files.readString(templatePath);

            content = content.replace("{{BROJ_UGOVORA}}", emp.getActiveContractNumber());
            content = content.replace("{{NAZIV_FIRME}}", company.getCompanyName());
            content = content.replace("{{GRAD}}", company.getCity());
            content = content.replace("{{ADRESA}}", company.getAddress());
            content = content.replace("{{DIREKTOR}}", company.getDirectorName());
            content = content.replace("{{DATUM_REŠENJA}}", vac.getFormattedDate(vac.getDecisionDate()));
            content = content.replace("{{IME_RADNIKA}}", emp.getFullName());
            content = content.replace("{{POZICIJA}}", emp.getJobPosition());
            content = content.replace("{{BROJ_DANA}}", String.valueOf(vac.getWorkingDaysUsed()));
            content = content.replace("{{DATUM_OD}}", vac.getFormattedDate(vac.getStartDate()));
            content = content.replace("{{DATUM_DO}}", vac.getFormattedDate(vac.getEndDate()));
            content = content.replace("{{DATUM_POVRATKA}}", vac.getFormattedDate(vac.getReturnToWorkDate()));

            String safeFileName = emp.getFullName().replace(" ", "_");
            Path outputPath = Path.of("generated_docs/Rešenje_" + safeFileName + ".txt");

            Files.writeString(outputPath, content);

            System.out.println("USPEH: Rešenje uspešno kreirano na putanji: " + outputPath);
            return outputPath.toString();
        } catch (IOException e) {
            System.out.println(" GREŠKA pri generisanju rešenja: " + e.getMessage());
            return null;


        }
    }

    /**
     * Reads a real Word (.docx) template, replaces all placeholders across paragraphs
     * and tables, and saves a completed statutory employment contract.
     *
     * @param emp     employee data
     * @param company employer profile
     * @return Path to generated Word document
     */

    public String generateEmploymentContractDocx(Employee emp, CompanyProfile company) {
        String templatePath = "templates/ugovor_o_radu_sablon.docx";
        String safeFileName = emp.getFullName().replace(" ", "_");
        String outputPath = "generated_docs/Ugovor_" + safeFileName + ".docx";

        try (FileInputStream fis = new FileInputStream(templatePath);
             XWPFDocument document = new XWPFDocument(fis);
             FileOutputStream fos = new FileOutputStream(outputPath)) {

            for (XWPFParagraph p : document.getParagraphs()) {
                replacePlaceholdersInParagraph(p, emp, company);
            }
            for (XWPFTable tbl : document.getTables()) {
                for (XWPFTableRow row : tbl.getRows()) {
                    for (XWPFTableCell cell : row.getTableCells()) {
                        for (XWPFParagraph p : cell.getParagraphs()) {
                            replacePlaceholdersInParagraph(p, emp, company);
                        }
                    }
                }
            }
            document.write(fos);
            System.out.println("USPEH: Pravi Word ugovor kreiran na putanji: " + outputPath);
            return outputPath;
        } catch (IOException e) {
            System.out.println("GREŠKA pri radu sa Word fajlom: " + e.getMessage());
            return null;
        }
    }

    /**
     * Helper method to replace all placeholders in a single paragraph.
     */

    private void replacePlaceholdersInParagraph(XWPFParagraph p, Employee emp, CompanyProfile company) {
        for (XWPFRun r : p.getRuns()) {
            String text = r.getText(0);
            if (text != null) {
                text = text.replace("{{NAZIV_FIRME}}", company.getCompanyName());
                text = text.replace("{{GRAD_FIRME}}", company.getCity());
                text = text.replace("{{ADRESA_FIRME}}", company.getAddress());
                text = text.replace("{{DIREKTOR}}", company.getDirectorName());
                text = text.replace("{{MATIČNI_BROJ}}", company.getMb());
                text = text.replace("{{PIB}}", company.getPib());

                text = text.replace("{{IME_RADNIKA}}", emp.getFullName());
                text = text.replace("{{JMBG}}", emp.getPersonalId());
                text = text.replace("{{ADRESA_RADNIKA}}", emp.getAddress() != null ? emp.getAddress() : "");
                text = text.replace("{{GRAD_RADNIKA}}", emp.getCity() != null ? emp.getCity() : "");
                text = text.replace("{{POZICIJA}}", emp.getJobPosition() != null ? emp.getJobPosition() : "");
                text = text.replace("{{PLATA}}", String.format("%,.2f", emp.getIndividualSalary()));
                text = text.replace("{{BROJ_UGOVORA}}", emp.getActiveContractNumber() != null ? emp.getActiveContractNumber() : "");

                if (emp.getContractStartDate() != null) {
                    text = text.replace("{{DATUM_POCETKA}}", emp.getFormattedDate(emp.getContractStartDate()));
                }
                if (emp.getContractEndDate() != null) {
                    text = text.replace("{{DATUM_KRAJA}}", emp.getFormattedDate(emp.getContractEndDate()));
                }

                r.setText(text, 0);
            }
        }
    }
}
