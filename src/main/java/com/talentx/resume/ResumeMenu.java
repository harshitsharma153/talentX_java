
package com.talentx.resume;

import com.talentx.model.User;
import java.util.Scanner;
import java.io.IOException;

public class ResumeMenu {

    private ResumeBuilder resumeBuilder = new ResumeBuilder();
    private ResumeDAO resumeDAO = new ResumeDAO();
    private ResumePDFGenerator pdfGenerator = new ResumePDFGenerator();

    public void showMenu(Scanner sc, User user) {

        while (true) {

            System.out.println("\n===== RESUME BUILDER =====");
            System.out.println("1. Create New Resume");
            System.out.println("2. Back to Dashboard");
            System.out.print("Choose option: ");

            String choice = sc.nextLine();

            switch (choice) {

                case "1":

                    Resume resume = resumeBuilder.buildResume(
                            sc,
                            user.getUserId(),
                            user.getName(),
                            user.getEmail()
                    );

                    boolean saved = resumeDAO.saveResume(resume);

                    if (saved) {

                        System.out.println("\nResume saved in database!");

                        try {
                            String path = pdfGenerator.generatePDF(resume);

                            System.out.println("PDF generated successfully!");
                            System.out.println("File location: " + path);

                        } catch (IOException e) {
                            System.out.println("Error generating PDF!");
                            e.printStackTrace();
                        }

                    } else {
                        System.out.println("Could not save resume!");
                    }

                    break;

                case "2":
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}
