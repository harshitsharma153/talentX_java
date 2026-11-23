
package com.talentx.service;

import com.talentx.model.User;
import com.talentx.dao.UserDAO;
import com.talentx.util.PasswordUtil;

public class AuthService {

    private UserDAO userDAO = new UserDAO();

    // Register user
    public boolean registerUser(User user) {

        // Check if username or email already exists
        if (userDAO.userExists(user.getUsername(), user.getEmail())) {
            System.out.println("Username or email already exists!");
            return false;
        }

        // Save user in MySQL
        if (userDAO.saveUser(user)) {
            System.out.println("Signup successful!");
            return true;
        }

        System.out.println("Signup failed!");
        return false;
    }

    // Login user
    public User loginUser(String username, String password) {

        // Find user in MySQL
        User user = userDAO.findByUsername(username);

        // Check user and password
        if (user != null &&
            PasswordUtil.verifyPassword(password, user.getPasswordHash())) {

            System.out.println("Login successful!");
            return user;
        }

        System.out.println("Invalid username or password!");
        return null;
    }
}
