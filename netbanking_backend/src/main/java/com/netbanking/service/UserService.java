package com.netbanking.service;

import com.netbanking.dao.UserDAO;
import com.netbanking.model.User;
import org.mindrot.jbcrypt.BCrypt;
import org.postgresql.util.PSQLException;

public class UserService {

    private final UserDAO userDAO = new UserDAO();

    public void register(String name, String email, String password) throws Exception {

        validatePassword(password);
        // Hash password
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
        // Save user
        try{
            userDAO.createUser(name, email, hashedPassword);
        }
        catch (PSQLException e) {

            // 🔍 Check if it's duplicate email constraint
            if (e.getMessage().contains("users_email_key")) {
                throw new IllegalArgumentException("User already exists");
            }

            // Unknown DB error
            throw new RuntimeException("Database error");

        } catch (Exception e) {
            throw new RuntimeException("Registration failed");
        }

    }
    public User loginUser(String email, String password) throws Exception {

        User user = userDAO.fetchByEmail(email);

        if (user == null) {
            return null;
        }

        if(!"USER".equals(user.getRole())) {
            return null;
        }

        boolean passwordMatches =
                BCrypt.checkpw(password, user.getPassword());

        if (!passwordMatches) {
            return null;
        }

        return user;
    }
    public User loginAdmin(String email, String password) throws Exception {

        User user = userDAO.fetchByEmail(email);

        if (user == null) return null;

        if (!"ADMIN".equals(user.getRole())) {
            return null;
        }

        if (!BCrypt.checkpw(password, user.getPassword())) {
            return null;
        }

        return user;
    }

    private void validatePassword(String password) {

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must be at least 8 characters long"
            );
        }

        if (!password.matches(".*[A-Z].*")) {
            throw new IllegalArgumentException(
                    "Password must contain at least one uppercase letter"
            );
        }

        if (!password.matches(".*[a-z].*")) {
            throw new IllegalArgumentException(
                    "Password must contain at least one lowercase letter"
            );
        }

        if (!password.matches(".*\\d.*")) {
            throw new IllegalArgumentException(
                    "Password must contain at least one digit"
            );
        }

        if (!password.matches(".*[@$!%*?&].*")) {
            throw new IllegalArgumentException(
                    "Password must contain at least one special character"
            );
        }
    }

}
