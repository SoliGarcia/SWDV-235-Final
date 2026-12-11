package cwi.edu;

import java.util.Map;

import io.javalin.apibuilder.CrudHandler;
import io.javalin.http.Context;

public class UsersController implements CrudHandler {
    private static final long MAX_UNSIGNED_INT = 4294967295L;
    private final Account account = new Account();

    @Override
    public void getAll(Context ctx) {
        ctx.json(account.getAllUsers());
    }

    @Override
    public void getOne(Context ctx, String resourceId) {
        long id = parseId(ctx, resourceId);
        if (id < 1L) {
            return;
        }

        User user = account.getById(id);
        if (user == null) {
            ctx.status(404).result("User not found.");
        } else {
            ctx.json(user);
        }
    }

    @Override
    public void create(Context ctx) {
        try {
            ctx.json(account.createUser(ctx.bodyAsClass(User.class)));
        } catch (Account.AccountException exception) {
            sendError(ctx, exception);
        }
    }

    public void register(Context ctx) {
        Order firstOrder = new Order();
        try {
            User user = account.registerUser(ctx.bodyAsClass(User.class), firstOrder);
            AuthController.setCookie(ctx, user);
            ctx.header("Location", "/orders/" + firstOrder.getId());
            ctx.status(201).result("Registration successful.");
        } catch (Account.AccountException exception) {
            sendError(ctx, exception);
        }
    }

    @Override
    public void update(Context ctx, String resourceId) {
        long id = parseId(ctx, resourceId);
        if (id < 1L) {
            return;
        }

        try {
            User user = account.updateUser(id, ctx.bodyAsClass(User.class));
            ctx.json(user);
        } catch (Account.AccountException exception) {
            sendError(ctx, exception);
        }
    }

    @Override
    public void delete(Context ctx, String resourceId) {
        long id = parseId(ctx, resourceId);
        if (id < 1L) {
            return;
        }

        try {
            account.deleteUser(id);
            Map<String, Object> result = new java.util.HashMap<>();
            result.put("id", id);
            result.put("deleted", true);
            ctx.json(result);
        } catch (Account.AccountException exception) {
            sendError(ctx, exception);
        }
    }

    public User getById(long id) {
        return account.getById(id);
    }

    private void sendError(Context ctx, Account.AccountException exception) {
        ctx.status(exception.getStatus()).result(exception.getMessage());
    }

    private long parseId(Context ctx, String resourceId) {
        try {
            long id = Long.parseLong(resourceId);
            if (id > 0L && id <= MAX_UNSIGNED_INT) {
                return id;
            }
        } catch (NumberFormatException exception) {
            ctx.status(400).result("Invalid user id.");
            return -1L;
        }

        ctx.status(400).result("Invalid user id.");
        return -1L;
    }
}
