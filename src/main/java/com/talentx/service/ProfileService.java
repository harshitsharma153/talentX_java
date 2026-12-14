
package com.talentx.service;

import com.talentx.dao.SkillDAO;
import com.talentx.model.User;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class ProfileService {

    // Object to handle skill-related database operations
    private final SkillDAO skillDAO = new SkillDAO();

    // List of skills available for students to add to their profiles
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

    // Main profile menu
    public void manageProfile(Scanner sc, User user) {

        while (true) {

            // Display the user's profile and existing skills
            displayProfile(user);

            System.out.println("\n1. Add More Skills");
            System.out.println("2. Back to Dashboard");
            System.out.print("Choose option: ");

            String choice = sc.nextLine();

            switch (choice) {

                case "1":
                    // Allow the user to select and add new skills
                    selectAndAddSkills(sc, user);
                    break;

                case "2":
                    // Return to the dashboard
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // Display student details and saved skills
    public void displayProfile(User user) {

        System.out.println("\n========== MY PROFILE ==========");

        System.out.println("Name     : " + user.getName());
        System.out.println("Email    : " + user.getEmail());
        System.out.println("Username : " + user.getUsername());

        System.out.println("\n---------- MY SKILLS ----------");

        // Fetch the user's skills from the database
        List<String> skills = skillDAO.getSkills(user.getUserId());

        if (skills.isEmpty()) {
            System.out.println("No skills added yet.");
        } else {
            // Display all saved skills
            for (String skill : skills) {
                System.out.println("- " + skill);
            }
        }

        System.out.println("--------------------------------");
    }

    // Display available skills and take multiple selections from the user
    private void selectAndAddSkills(Scanner sc, User user) {

        // Fetch skills that the user has already added
        List<String> existingSkills =
                skillDAO.getSkills(user.getUserId());

        System.out.println("\n===== AVAILABLE SKILLS =====");

        // Display all available skills with their selection numbers
        for (int i = 0; i < availableSkills.size(); i++) {

            String skill = availableSkills.get(i);

            // Mark skills that are already present in the profile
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

            // Split comma-separated input into individual choices
            String[] choices = input.split(",");

            for (String choice : choices) {

                int number = Integer.parseInt(choice.trim());

                // Validate the selected skill number
                if (number < 1 || number > availableSkills.size()) {
                    System.out.println("Invalid skill number!");
                    return;
                }

                // Get the skill corresponding to the selected number
                String skill = availableSkills.get(number - 1);

                // Avoid adding the same skill multiple times
                if (!selectedSkills.contains(skill)) {
                    selectedSkills.add(skill);
                }
            }

            if (selectedSkills.isEmpty()) {
                System.out.println("Please select at least one skill!");
                return;
            }

            // Save the selected skills
            addSkills(user, selectedSkills);

        } catch (IllegalArgumentException e) {
            // Handle invalid input such as alphabets or special characters
            System.out.println("Invalid input! Please enter valid numbers.");
        }
    }

    // Add selected skills to the user's profile
    public boolean addSkills(User user, List<String> selectedSkills) {

        // Fetch existing skills to prevent duplicate entries
        List<String> existingSkills =
                skillDAO.getSkills(user.getUserId());

        List<String> newSkills = new ArrayList<>();

        // Keep only valid skills that are not already saved
        for (String skill : selectedSkills) {

            if (availableSkills.contains(skill)
                    && !existingSkills.contains(skill)
                    && !newSkills.contains(skill)) {

                newSkills.add(skill);
            }
        }

        // Stop if there are no new skills to save
        if (newSkills.isEmpty()) {
            System.out.println("No new skills to add.");
            return false;
        }

        // Store the new skills in the database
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
