
package com.talentx.service;

import com.talentx.model.User;
import com.talentx.dao.UserDAO;
import com.talentx.dao.SkillDAO;
import com.talentx.util.PasswordUtil;

import java.util.List;

public class AuthService {

    private UserDAO userDAO = new UserDAO();
    private SkillDAO skillDAO = new SkillDAO();

    // Register user with selected skills
    public boolean registerUser(User user, List<String> skills) {

        if (userDAO.userExists(user.getUsername(), user.getEmail())) {
            System.out.println("Username or email already exists!");
            return false;
        }

        if (skills == null || skills.isEmpty()) {
            System.out.println("Please select at least one skill!");
            return false;
        }

        int userId = userDAO.saveUser(user);

        if (userId == -1) {
            System.out.println("Signup failed!");
            return false;
        }

        if (skillDAO.saveSkills(userId, skills)) {
            System.out.println("Signup successful!");
            return true;
        }

        System.out.println("Account created, but skills could not be saved.");
        return false;
    }

    // Keep existing signup compatible temporarily
    public boolean registerUser(User user) {

        if (userDAO.userExists(user.getUsername(), user.getEmail())) {
            System.out.println("Username or email already exists!");
            return false;
        }

        int userId = userDAO.saveUser(user);

        if (userId != -1) {
            System.out.println("Signup successful!");
            return true;
        }

        System.out.println("Signup failed!");
        return false;
    }

    // Login user
    public User loginUser(String username, String password) {

        User user = userDAO.findByUsername(username);

        if (user != null &&
            PasswordUtil.verifyPassword(password, user.getPasswordHash())) {

            System.out.println("Login successful!");
            return user;
        }

        System.out.println("Invalid username or password!");
        return null;
    }
}
