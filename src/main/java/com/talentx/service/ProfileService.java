
package com.talentx.service;

import com.talentx.dao.SkillDAO;
import com.talentx.model.User;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class ProfileService {

    private SkillDAO skillDAO = new SkillDAO();

    private final List<String> availableSkills = Arrays.asList(
        "Java",
        "Python",
        "C",
        "C++",
        "JavaScript",
        "HTML",
        "CSS",
        "React",
        "Node.js",
        "Express.js",
        "MySQL",
        "MongoDB",
        "PostgreSQL",
        "DSA",
        "OOP",
        "DBMS",
        "Operating Systems"
    );

    // Profile menu
    public void manageProfile(Scanner sc, User user) {

        while (true) {

            displayProfile(user);

            System.out.println("\n1. Add More Skills");
            System.out.println("2. Back to Dashboard");
            System.out.print("Choose option: ");

            String choice = sc.nextLine();

            switch (choice) {

                case "1":
                    selectAndAddSkills(sc, user);
                    break;

                case "2":
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // Display student profile
    public void displayProfile(User user) {

        System.out.println("\n========== MY PROFILE ==========");

        System.out.println("Name     : " + user.getName());
        System.out.println("Email    : " + user.getEmail());
        System.out.println("Username : " + user.getUsername());

        System.out.println("\n---------- MY SKILLS ----------");

        List<String> skills = skillDAO.getSkills(user.getUserId());

        if (skills.isEmpty()) {
            System.out.println("No skills added yet.");
        } else {
            for (String skill : skills) {
                System.out.println("- " + skill);
            }
        }

        System.out.println("--------------------------------");
    }

    // Display skills and take multiple selections
    private void selectAndAddSkills(Scanner sc, User user) {

        List<String> existingSkills =
                skillDAO.getSkills(user.getUserId());

        System.out.println("\n===== AVAILABLE SKILLS =====");

        for (int i = 0; i < availableSkills.size(); i++) {

            String skill = availableSkills.get(i);

            String status = existingSkills.contains(skill)
                    ? " (Already Added)"
                    : "";

            System.out.println((i + 1) + ". " + skill + status);
        }

        System.out.println("\nEnter skill numbers separated by commas.");
        System.out.println("Example: 2, 5, 14");

        System.out.print("Select skills: ");

        String input = sc.nextLine();

        List<String> selectedSkills = new ArrayList<>();

        try {

            String[] choices = input.split(",");

            for (String choice : choices) {

                int number = Integer.parseInt(choice.trim());

                if (number < 1 || number > availableSkills.size()) {
                    System.out.println("Invalid skill number!");
                    return;
                }

                String skill = availableSkills.get(number - 1);

                if (!selectedSkills.contains(skill)) {
                    selectedSkills.add(skill);
                }
            }

            if (selectedSkills.isEmpty()) {
                System.out.println("Please select at least one skill!");
                return;
            }

            addSkills(user, selectedSkills);

        } catch (IllegalArgumentException e) {
            System.out.println("Invalid input! Please enter valid numbers.");
        }
    }

    // Add selected skills
    public boolean addSkills(User user, List<String> selectedSkills) {

        List<String> existingSkills =
                skillDAO.getSkills(user.getUserId());

        List<String> newSkills = new ArrayList<>();

        for (String skill : selectedSkills) {

            if (availableSkills.contains(skill)
                    && !existingSkills.contains(skill)
                    && !newSkills.contains(skill)) {

                newSkills.add(skill);
            }
        }

        if (newSkills.isEmpty()) {
            System.out.println("No new skills to add.");
            return false;
        }

        boolean saved = skillDAO.addSkills(
                user.getUserId(),
                newSkills
        );

        if (saved) {
            System.out.println("New skills added successfully!");
        }

        return saved;
    }
}
