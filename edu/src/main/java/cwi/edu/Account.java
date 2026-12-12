package cwi.edu;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.ibatis.session.SqlSession;

public class Account {
    private static final int MAX_USERNAME_LENGTH = 50;
    private static final int MAX_EMAIL_LENGTH = 255;
    private static final int MAX_NAME_LENGTH = 100;

    public List<User> getAllUsers() {
        try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
            return session.getMapper(UserMapper.class).getAllUsers();
        }
    }

    public User getById(long id) {
        try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
            return session.getMapper(UserMapper.class).getById(id);
        }
    }

    public User createUser(User user) {
        String role = user.getRole();
        if (role == null) {
            role = "CUSTOMER";
        }
        return saveNewUser(user, role, null);
    }

    public User registerUser(User user, Order firstOrder) {
        return saveNewUser(user, "CUSTOMER", firstOrder);
    }

    public User updateUser(long id, User changes) {
        String username = cleanUsername(changes.getUsername());
        String email = cleanEmail(changes.getEmail());
        String firstName = cleanRequired(changes.getFirstName(), MAX_NAME_LENGTH);
        String lastName = cleanRequired(changes.getLastName(), MAX_NAME_LENGTH);
        if (username == null || email == null || firstName == null || lastName == null
                || !validRole(changes.getRole())) {
            throw new AccountException(400,
                    "Enter a valid username, email, first name, last name, and role.");
        }

        try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
            UserMapper users = session.getMapper(UserMapper.class);
            User user = users.getById(id);
            if (user == null) {
                throw new AccountException(404, "User not found.");
            }

            User usernameOwner = users.getByUsername(username);
            if (usernameOwner != null && usernameOwner.getId() != id) {
                throw new AccountException(409, "That username is already registered.");
            }
            Long emailOwnerId = users.getIdByEmail(email);
            if (emailOwnerId != null && emailOwnerId != id) {
                throw new AccountException(409, "That email address is already registered.");
            }

            user.setUsername(username);
            user.setEmail(email);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setRole(changes.getRole());
            if (changes.getPassword() != null && !changes.getPassword().isEmpty()) {
                if (changes.getPassword().length() < 8) {
                    throw new AccountException(400, "Password must have at least 8 characters.");
                }
                user.setPasswordHash(AuthController.hashPassword(changes.getPassword()));
            }

            users.update(user);
            session.commit();
            user.setPassword(null);
            user.setPasswordHash(null);
            return user;
        }
    }

    public void deleteUser(long id) {
        try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
            int deleted = session.getMapper(UserMapper.class).delete(id);
            if (deleted == 0) {
                throw new AccountException(404, "User not found.");
            }
            session.commit();
        }
    }

    private User saveNewUser(User user, String role, Order firstOrder) {
        String username = cleanUsername(user.getUsername());
        String password = user.getPassword();
        String email = cleanEmail(user.getEmail());
        String firstName = cleanRequired(user.getFirstName(), MAX_NAME_LENGTH);
        String lastName = cleanRequired(user.getLastName(), MAX_NAME_LENGTH);
        if (username == null || email == null || firstName == null || lastName == null
                || password == null || password.length() < 8 || !validRole(role)) {
            throw new AccountException(400,
                    "Enter a valid username, email, first name, last name, " +
                    "password with at least 8 characters, and valid role.");
        }

        try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
            UserMapper users = session.getMapper(UserMapper.class);
            if (users.getByUsername(username) != null) {
                throw new AccountException(409, "That username is already registered.");
            }
            if (users.getIdByEmail(email) != null) {
                throw new AccountException(409, "That email address is already registered.");
            }

            user.setId(0L);
            user.setUsername(username);
            user.setEmail(email);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setRole(role);
            user.setPasswordHash(AuthController.hashPassword(password));
            user.setPassword(null);

            try {
                int inserted = users.insert(user);
                if (inserted != 1 || user.getId() < 1L) {
                    throw new IllegalStateException("The new user could not be created.");
                }
            } catch (PersistenceException exception) {
                if (isDuplicateKey(exception)) {
                    throw new AccountException(
                            409, "That username or email address is already registered.");
                }
                throw exception;
            }

            if (firstOrder != null) {
                firstOrder.setUserId(user.getId());
                int orderCreated = session.getMapper(OrderMapper.class).insert(firstOrder);
                if (orderCreated != 1 || firstOrder.getId() < 1L) {
                    throw new IllegalStateException("The initial order could not be created.");
                }
            }

            session.commit();
            user = users.getById(user.getId());
            if (user == null) {
                throw new IllegalStateException("The new user could not be loaded.");
            }
            user.setPassword(null);
            user.setPasswordHash(null);
            return user;
        }
    }

    private boolean isDuplicateKey(PersistenceException exception) {
        Throwable cause = exception;
        while (cause != null) {
            if (cause instanceof SQLException
                    && ((SQLException) cause).getErrorCode() == 1062) {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }

    private boolean validRole(String role) {
        return "CUSTOMER".equals(role) || "ADMIN".equals(role);
    }

    private String cleanUsername(String username) {
        if (username == null) {
            return null;
        }
        String cleaned = username.trim().toLowerCase(Locale.ROOT);
        if (cleaned.isEmpty() || cleaned.length() > MAX_USERNAME_LENGTH) {
            return null;
        }
        return cleaned;
    }

    private String cleanEmail(String email) {
        if (email == null) {
            return null;
        }
        String cleaned = email.trim().toLowerCase(Locale.ROOT);
        int at = cleaned.indexOf('@');
        if (at <= 0) {
            return null;
        }
        if (at != cleaned.lastIndexOf('@')) {
            return null;
        }
        if (at == cleaned.length() - 1) {
            return null;
        }
        if (cleaned.length() > MAX_EMAIL_LENGTH) {
            return null;
        }
        if (cleaned.contains(" ")) {
            return null;
        }
        return cleaned;
    }

    private String cleanRequired(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        String cleaned = value.trim();
        if (cleaned.isEmpty() || cleaned.length() > maxLength) {
            return null;
        }
        return cleaned;
    }

    public static class AccountException extends RuntimeException {
        private static final long serialVersionUID = 1L;
        private final int status;

        public AccountException(int status, String message) {
            super(message);
            this.status = status;
        }

        public int getStatus() {
            return status;
        }
    }
}
