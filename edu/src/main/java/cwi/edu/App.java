package cwi.edu;

import static io.javalin.apibuilder.ApiBuilder.crud;

import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.staticfiles.Location;
import io.javalin.rendering.template.JavalinJte;

public class App {
    public static void main(String[] args) {
        createApp().start(7070);
    }

    static Javalin createApp() {
        UsersController usersController = new UsersController();
        OrdersController ordersController = new OrdersController();

        return Javalin.create(config -> {
            config.staticFiles.add("/public", Location.CLASSPATH);
            config.fileRenderer(new JavalinJte());

            config.routes.beforeMatched(ctx ->
                    checkRouteAccess(ctx, usersController));

            config.routes.apiBuilder(() -> {
                crud("users/{id}", usersController, AppRole.ADMIN);
                crud("orders/{orderId}", ordersController,
                        AppRole.CUSTOMER, AppRole.ADMIN);
            });

            config.routes.get("/", ctx -> ctx.redirect("/login"));
            config.routes.get("/login", ctx ->
                    ctx.render("jte/login.jte", java.util.Collections.emptyMap()));
            config.routes.get("/register", ctx ->
                    ctx.render("jte/register.jte", java.util.Collections.emptyMap()));
            config.routes.get("/unauthorized", ctx ->
                    ctx.render("jte/unauthorized.jte", java.util.Collections.emptyMap()));
            config.routes.post("/register", usersController::register);
            config.routes.post("/login", AuthController::authenticate);
            config.routes.get("/logout", AuthController::logout);
            config.routes.post("/orders/{orderId}/items", ordersController::createOrderItem,
                    AppRole.CUSTOMER, AppRole.ADMIN);
            config.routes.delete("/orders/items/{itemId}", ordersController::deleteOrderItem,
                    AppRole.CUSTOMER, AppRole.ADMIN);
        });
    }

    private static void checkRouteAccess(
            Context ctx,
            UsersController usersController) {
        if (ctx.routeRoles().isEmpty()) {
            return;
        }

        User cookieUser = AuthController.getCookieUser(ctx);
        if (cookieUser == null) {
            denyOrderAccess(ctx);
            return;
        }

        AppRole role;
        try {
            role = AppRole.valueOf(cookieUser.getRole());
        } catch (IllegalArgumentException exception) {
            denyOrderAccess(ctx);
            return;
        }
        if (!ctx.routeRoles().contains(role)) {
            denyOrderAccess(ctx);
            return;
        }

        User user = usersController.getById(cookieUser.getId());
        if (user == null || !user.getRole().equals(cookieUser.getRole())
                || !AuthController.hasOrderRole(user)) {
            denyOrderAccess(ctx);
            return;
        }

        ctx.attribute("userId", user.getId());
        ctx.attribute("userRole", user.getRole());
        ctx.attribute("user", user);
    }

    private static void denyOrderAccess(Context ctx) {
        AuthController.clearCookie(ctx);
        ctx.redirect("/unauthorized");
        ctx.skipRemainingHandlers();
    }
}
