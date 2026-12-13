
package com.talentx.resume;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ResumePDFGenerator {

    private static final float MARGIN = 50;
    private static final float LINE_HEIGHT = 16;

    private final PDType1Font regular =
            new PDType1Font(Standard14Fonts.FontName.HELVETICA);

    private final PDType1Font bold =
            new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

    private final PDType1Font italic =
            new PDType1Font(Standard14Fonts.FontName.HELVETICA_OBLIQUE);

    public String generatePDF(Resume resume) throws IOException {

        File folder = new File("resumes");
        folder.mkdirs();

        String filePath = "resumes/Resume_" + resume.getUserId() + ".pdf";

        try (PDDocument document = new PDDocument()) {

            PDFWriter writer = new PDFWriter(document);

            // NAME
            writer.addText(
                    resume.getFullName().toUpperCase(),
                    bold, 25, true
            );

            writer.addSpace(8);

            // CONTACT DETAILS
            String contact = resume.getEmail()
                    + " | " + resume.getPhone()
                    + " | " + resume.getCity();

            writer.addText(contact, regular, 9, true);

            // SOCIAL LINKS
            List<String> links = new ArrayList<>();

            if (resume.getLinkedin() != null &&
                    !resume.getLinkedin().trim().isEmpty()) {
                links.add("LinkedIn profile: " + resume.getLinkedin());
            }

            if (resume.getGithub() != null &&
                    !resume.getGithub().trim().isEmpty()) {
                links.add("GitHub profile: " + resume.getGithub());
            }

            if (!links.isEmpty()) {
                writer.addText(
                        String.join(" | ", links),
                        regular, 9, true
                );
            }

            writer.addSpace(12);
            writer.addLine();

            // CAREER OBJECTIVE
            if (resume.getObjective() != null &&
                    !resume.getObjective().trim().isEmpty()) {

                writer.addSection("CAREER OBJECTIVE");
                writer.addParagraph(resume.getObjective());
            }

            // SKILLS
            if (!resume.getSkills().isEmpty()) {

                writer.addSection("TECHNICAL SKILLS");

                StringBuilder skills = new StringBuilder();

                for (String skill : resume.getSkills()) {

                    if (skills.length() > 0) {
                        skills.append("  |  ");
                    }

                    skills.append(skill);
                }

                writer.addParagraph(skills.toString());
            }

            // EDUCATION
            if (!resume.getEducationList().isEmpty()) {

                writer.addSection("EDUCATION");

                for (Education education : resume.getEducationList()) {

                    writer.addText(
                            education.getDegree(),
                            bold, 11, false
                    );

                    writer.addText(
                            education.getUniversity(),
                            regular, 10, false
                    );

                    writer.addText(
                            "Passing Year: " + education.getPassingYear()
                                    + "    CGPA/Percentage: "
                                    + education.getCgpa(),
                            italic, 9, false
                    );

                    writer.addSpace(8);
                }
            }

            // PROJECTS
            if (!resume.getProjectList().isEmpty()) {

                writer.addSection("PROJECTS : ");

                for (Project project : resume.getProjectList()) {

                    writer.addText(
                            project.getProjectName(),
                            bold, 11, false
                    );

                    writer.addParagraph(
                            project.getDescription()
                    );

                    writer.addText(
                            "Technologies: " + project.getTechnologies(),
                            italic, 9, false
                    );

                    writer.addSpace(8);
                }
            }

            writer.closeCurrentPage();

            document.save(filePath);
        }

        return filePath;
    }


    // PDF WRITER
    private class PDFWriter {

        private final PDDocument document;

        private PDPage page;
        private PDPageContentStream content;

        private float y;
        private int pageNumber = 0;

        PDFWriter(PDDocument document) throws IOException {

            this.document = document;
            createNewPage();
        }

        private void createNewPage() throws IOException {

            page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            pageNumber++;

            content = new PDPageContentStream(document, page);

            float pageWidth = page.getMediaBox().getWidth();
            float pageHeight = page.getMediaBox().getHeight();

            // HEADER BACKGROUND
            if (pageNumber == 1) {

                content.setNonStrokingColor(
                        0.08f, 0.17f, 0.32f
                );

                content.addRect(
                        0,
                        pageHeight - 145,
                        pageWidth,
                        145
                );

                content.fill();

                y = pageHeight - 60;

            } else {

                y = pageHeight - MARGIN;
            }
        }

        void addText(
                String text,
                PDType1Font font,
                float size,
                boolean header) throws IOException {

            if (text == null || text.trim().isEmpty()) {
                return;
            }

            checkSpace(size + LINE_HEIGHT);

            // HEADER TEXT COLOR
            if (header) {
                content.setNonStrokingColor(1, 1, 1);
            } else {
                content.setNonStrokingColor(
                        0.15f, 0.17f, 0.20f
                );
            }

            content.beginText();
            content.setFont(font, size);
            content.newLineAtOffset(MARGIN, y);
            content.showText(cleanText(text));
            content.endText();

            y -= size + 7;
        }

        void addParagraph(String text) throws IOException {

            if (text == null || text.trim().isEmpty()) {
                return;
            }

            String[] words = text.split("\\s+");

            StringBuilder line = new StringBuilder();

            float fontSize = 10;

            for (String word : words) {

                String testLine = line.length() == 0
                        ? word
                        : line + " " + word;

                float width = regular.getStringWidth(
                        cleanText(testLine)
                ) / 1000 * fontSize;

                float availableWidth =
                        page.getMediaBox().getWidth() - 2 * MARGIN;

                if (width > availableWidth && line.length() > 0) {

                    addText(line.toString(), regular, fontSize, false);

                    line = new StringBuilder(word);

                } else {

                    line = new StringBuilder(testLine);
                }
            }

            if (line.length() > 0) {
                addText(line.toString(), regular, fontSize, false);
            }

            addSpace(4);
        }

        void addSection(String heading) throws IOException {

            addSpace(8);

            checkSpace(35);

            // SECTION HEADING
            content.setNonStrokingColor(
                    0.10f, 0.24f, 0.43f
            );

            content.beginText();
            content.setFont(bold, 13);
            content.newLineAtOffset(MARGIN, y);
            content.showText(heading);
            content.endText();

            y -= 7;

            // DIVIDER LINE
            content.setStrokingColor(
                    0.25f, 0.43f, 0.65f
            );

            content.setLineWidth(1);

            content.moveTo(MARGIN, y);

            content.lineTo(
                    page.getMediaBox().getWidth() - MARGIN,
                    y
            );

            content.stroke();

            y -= 17;
        }

        void addLine() throws IOException {

            content.setStrokingColor(
                    0.65f, 0.70f, 0.78f
            );

            content.setLineWidth(1);

            content.moveTo(MARGIN, y);

            content.lineTo(
                    page.getMediaBox().getWidth() - MARGIN,
                    y
            );

            content.stroke();

            y -= 15;
        }

        void addSpace(float space) {
            y -= space;
        }

        private void checkSpace(float required) throws IOException {

            if (y - required < MARGIN + 20) {

                content.close();

                createNewPage();
            }
        }

        void closeCurrentPage() throws IOException {

            // FOOTER
            content.setNonStrokingColor(
                    0.45f, 0.45f, 0.45f
            );

            content.beginText();
            content.setFont(regular, 8);
            content.newLineAtOffset(
                    page.getMediaBox().getWidth() / 2 - 20,
                    25
            );

            content.showText("Page " + pageNumber);
            content.endText();

            content.close();
        }

        private String cleanText(String text) {

            return text
                    .replace("\u2013", "-")
                    .replace("\u2014", "-")
                    .replace("\u2018", "'")
                    .replace("\u2019", "'")
                    .replace("\u201C", "\"")
                    .replace("\u201D", "\"")
                    .replace("\u2022", "-");
        }
    }
}
