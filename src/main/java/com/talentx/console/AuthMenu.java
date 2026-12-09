
package com.talentx.console;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

import com.talentx.model.User;
import com.talentx.service.AuthService;
import com.talentx.util.PasswordUtil;

public class AuthMenu {

    private Scanner sc;
    private AuthService auth;
    private Terminal terminal;
    private LineReader reader;

    private final List<String> availableSkills = Arrays.asList(
        "Java", "Python", "C", "C++", "JavaScript",
        "HTML", "CSS", "React", "Node.js", "Express.js",
        "MySQL", "MongoDB", "PostgreSQL", "DSA",
        "OOP", "DBMS", "Operating Systems"
    );

    public AuthMenu(Scanner sc, AuthService auth) {
        this.sc = sc;
        this.auth = auth;

        try {
            terminal = TerminalBuilder.builder()
                    .system(true)
                    .build();

            reader = LineReaderBuilder.builder()
                    .terminal(terminal)
                    .build();

        } catch (IOException e) {
            throw new RuntimeException("Unable to initialize terminal", e);
        }
    }

    // Read normal input
    private String readInput(String prompt) {
        return reader.readLine(prompt);
    }

    // Read password with asterisk masking
    private String readPassword(String prompt) {
        return reader.readLine(prompt, '*');
    }

    // Validate Gmail address
    private String readValidEmail() {

        while (true) {

            String email = readInput("Enter Email: ").trim();

            if (email.matches(
                    "^[A-Za-z0-9._%+-]+@gmail\\.com$")) {

                return email;
            }

            System.out.println(
                "Invalid email! Please enter a valid @gmail.com address."
            );
        }
    }

    public void signup() {

        System.out.println("\n===== TALENTX SIGNUP =====");

        String name = readInput("Enter Name: ");
        String email = readValidEmail();
        String username = readInput("Enter Username: ");
        String password = readPassword("Enter Password: ");

        System.out.println("\n===== SELECT YOUR SKILLS =====");

        for (int i = 0; i < availableSkills.size(); i++) {
            System.out.println(
                (i + 1) + ". " + availableSkills.get(i)
            );
        }

        System.out.println("\nEnter skill numbers separated by commas.");
        System.out.println("Example: 1, 5, 11, 14");

        List<String> selectedSkills = new ArrayList<>();

        while (selectedSkills.isEmpty()) {

            String input = readInput("Select your skills: ");

            try {

                String[] choices = input.split(",");

                for (String choice : choices) {

                    int number = Integer.parseInt(choice.trim());

                    if (number < 1 || number > availableSkills.size()) {
                        throw new IllegalArgumentException();
                    }

                    String skill = availableSkills.get(number - 1);

                    if (!selectedSkills.contains(skill)) {
                        selectedSkills.add(skill);
                    }
                }

                if (selectedSkills.isEmpty()) {
                    System.out.println("Select at least one skill!");
                }

            } catch (IllegalArgumentException e) {
                selectedSkills.clear();
                System.out.println("Invalid selection! Enter valid skill numbers.");
            }
        }

        String hashedPassword = PasswordUtil.hashPassword(password);

        User user = new User(
            1,
            name,
            email,
            username,
            hashedPassword
        );

        auth.registerUser(user, selectedSkills);
    }

    public User login() {

        System.out.println("\n===== TALENTX LOGIN =====");

        String username = readInput("Enter Username: ");
        String password = readPassword("Enter Password: ");

        User user = auth.loginUser(username, password);

        if (user != null) {
            System.out.println("Welcome, " + user.getName() + "!");
        }

        return user;
    }
}
