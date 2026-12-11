package cwi.edu;

import java.util.Optional;

import org.mindrot.jbcrypt.BCrypt;

import io.javalin.http.Context;

public class AuthController {
    private static final int MAX_USERNAME_LENGTH = 50;
    private static final String AUTH_COOKIE = "online_orders_auth";
    private static final byte[] COOKIE_KEY = new byte[32];

    static {
        new java.security.SecureRandom().nextBytes(COOKIE_KEY);
    }


    public static void authenticate(Context ctx) {
        Optional<User> user = authenticateUser(
                ctx.formParam("username"),
                ctx.formParam("password"));
        if (user.isPresent()) {
            setCookie(ctx, user.get());
            ctx.redirect("/orders");
            return;
        }

        clearCookie(ctx);
        ctx.redirect("/unauthorized.html");
    }

    public static void setCookie(Context ctx, User user) {
        String value = createCookieValue(user.getId(), user.getRole());
        ctx.header("Set-Cookie", AUTH_COOKIE + "=" + value
                + "; Path=/; HttpOnly; SameSite=Lax; Max-Age=28800");
    }

    public static void clearCookie(Context ctx) {
        ctx.header("Set-Cookie", AUTH_COOKIE + "=; Path=/; HttpOnly; SameSite=Lax; Max-Age=0");
    }

    public static User getCookieUser(Context ctx) {
        return readCookieValue(ctx.cookie(AUTH_COOKIE));
    }

    public static boolean hasOrderRole(User user) {
        return user != null && ("CUSTOMER".equals(user.getRole()) || "ADMIN".equals(user.getRole()));
    }

    public static String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    private static Optional<User> authenticateUser(String username, String password) {
        if (username == null || password == null) {
            return Optional.empty();
        }

        username = username.trim().toLowerCase(java.util.Locale.ROOT);
        if (username.isEmpty() || username.length() > MAX_USERNAME_LENGTH) {
            return Optional.empty();
        }

        try (org.apache.ibatis.session.SqlSession session =
                     MyBatisConfiguration.getSqlSessionFactory().openSession()) {
            User user = session.getMapper(UserMapper.class).getByUsername(username);
            if (user == null || !BCrypt.checkpw(password, user.getPasswordHash())) {
                return Optional.empty();
            }
            return Optional.of(user);
        }
    }

    public static void logout(Context ctx) {
        clearCookie(ctx);
        ctx.redirect("/");
    }

    private static String createCookieValue(long userId, String role) {
        String userData = userId + ":" + role;
        return java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString(userData.getBytes(java.nio.charset.StandardCharsets.UTF_8))
                + "." + sign(userData);
    }

    private static User readCookieValue(String cookieValue) {
        if (cookieValue == null) {
            return null;
        }

        String[] parts = cookieValue.split("\\.", -1);
        if (parts.length != 2) {
            return null;
        }

        try {
            String userData = new String(
                    java.util.Base64.getUrlDecoder().decode(parts[0]),
                    java.nio.charset.StandardCharsets.UTF_8);
            if (!java.security.MessageDigest.isEqual(
                    sign(userData).getBytes(java.nio.charset.StandardCharsets.US_ASCII),
                    parts[1].getBytes(java.nio.charset.StandardCharsets.US_ASCII))) {
                return null;
            }

            String[] fields = userData.split(":", -1);
            if (fields.length != 2 || (!"CUSTOMER".equals(fields[1]) && !"ADMIN".equals(fields[1]))) {
                return null;
            }

            User user = new User();
            user.setId(Long.parseLong(fields[0]));
            user.setRole(fields[1]);
            return user.getId() > 0 ? user : null;
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private static String sign(String value) {
        try {
            javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
            mac.init(new javax.crypto.spec.SecretKeySpec(COOKIE_KEY, "HmacSHA256"));
            return java.util.Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(value.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        } catch (java.security.GeneralSecurityException exception) {
            throw new IllegalStateException("Could not sign the login cookie.", exception);
        }
    }
}