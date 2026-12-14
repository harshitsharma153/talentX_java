
package com.talentx.resume;

import java.util.Scanner;
import java.util.List;

public class ResumeBuilder {

    private ResumeDAO resumeDAO = new ResumeDAO();

    public Resume buildResume(
            Scanner sc,
            int userId,
            String fullName,
            String email) {

        Resume resume = new Resume();

        resume.setUserId(userId);
        resume.setFullName(fullName);
        resume.setEmail(email);

        System.out.println("\n===== RESUME BUILDER =====");

        // Personal Details
        System.out.print("Enter phone number: ");
        resume.setPhone(sc.nextLine());

        System.out.print("Enter city: ");
        resume.setCity(sc.nextLine());

        System.out.print("Enter LinkedIn URL: ");
        resume.setLinkedin(sc.nextLine());

        System.out.print("Enter GitHub URL: ");
        resume.setGithub(sc.nextLine());

        System.out.print("Enter career objective: ");
        resume.setObjective(sc.nextLine());


        // Automatically Fetch Skills
        System.out.println("\n===== PROFILE SKILLS =====");

        List<String> skills = resumeDAO.fetchSkills(userId);

        if (skills.isEmpty()) {

            System.out.println("No skills found in your profile.");

        } else {

            resume.getSkills().addAll(skills);

            System.out.println("Skills fetched successfully:");

            for (String skill : skills) {
                System.out.println("- " + skill);
            }
        }


        // Education Details
        System.out.println("\n===== EDUCATION DETAILS =====");

        while (true) {

            System.out.print("Enter course (or 0 to finish): ");
            String course = sc.nextLine();

            if (course.equals("0")) {
                break;
            }

            if (course.trim().isEmpty()) {
                continue;
            }

            System.out.print("Enter institution name: ");
            String institution = sc.nextLine();

            System.out.print("Enter passing year: ");
            String year = sc.nextLine();

            System.out.print("Enter CGPA/Percentage: ");
            String cgpa = sc.nextLine();

            Education education = new Education(
                    course,
                    institution,
                    year,
                    cgpa
            );

            resume.getEducationList().add(education);
        }


        // Project Details
        System.out.println("\n===== PROJECT DETAILS =====");

        System.out.print("Enter number of projects: ");
        int numberOfProjects = Integer.parseInt(sc.nextLine());

        for (int i = 1; i <= numberOfProjects; i++) {

            System.out.println("\nProject " + i);

            System.out.print("Enter project name: ");
            String projectName = sc.nextLine();

            System.out.print("Enter project description: ");
            String description = sc.nextLine();

            System.out.print("Enter technologies used: ");
            String technologies = sc.nextLine();

            Project project = new Project(
                    projectName,
                    description,
                    technologies
            );

            resume.getProjectList().add(project);
        }


        // Template
        resume.setTemplateName("Modern");

        return resume;
    }
}
