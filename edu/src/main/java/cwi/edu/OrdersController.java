package cwi.edu;

import io.javalin.apibuilder.CrudHandler;
import io.javalin.http.Context;
import io.javalin.http.UnauthorizedResponse;
import org.apache.ibatis.session.SqlSession;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrdersController implements CrudHandler {
    private static final long MAX_UNSIGNED_INT = 4294967295L;

    @Override
    public void getAll(Context ctx) {
        getOrders(ctx);
    }

    @Override
    public void getOne(Context ctx, String resourceId) {
        getOrderDetail(ctx);
    }

    @Override
    public void create(Context ctx) {
        createOrder(ctx);
    }

    @Override
    public void update(Context ctx, String resourceId) {
        ctx.status(405).result("Order updates are not supported.");
    }

    @Override
    public void delete(Context ctx, String resourceId) {
        ctx.status(405).result("Orders cannot be deleted here.");
    }

    public void getOrders(Context ctx) {
        User user = getCurrentUser(ctx);

        try (SqlSession session = openSession()) {
            OrderMapper orders = session.getMapper(OrderMapper.class);
            List<Order> userOrders = "ADMIN".equals(user.getRole())
                    ? orders.getAllOrders()
                    : orders.getUserOrders(user.getId());

            Map<String, Object> model = new HashMap<>();
            model.put("user", user);
            model.put("orders", userOrders);
            model.put("isAdmin", "ADMIN".equals(user.getRole()));
            ctx.render("jte/orders.jte", model);
        }
    }

    public void createOrder(Context ctx) {
        User user = getCurrentUser(ctx);

        try (SqlSession session = openSession()) {
            Order order = new Order();
            order.setUserId(user.getId());

            int created = session.getMapper(OrderMapper.class).insert(order);
            if (created != 1 || order.getId() < 1L) {
                throw new IllegalStateException("The new order could not be created.");
            }

            session.commit();
            ctx.redirect("/orders/" + order.getId());
        }
    }

    public void getOrderDetail(Context ctx) {
        User user = getCurrentUser(ctx);
        long orderId = getOrderId(ctx);
        if (orderId < 1L) {
            ctx.status(400).result("Invalid order number.");
            return;
        }

        try (SqlSession session = openSession()) {
            Order order = findAccessibleOrder(session, user, orderId);
            if (order == null) {
                ctx.status(404).result("Order not found.");
                return;
            }

            List<OrderItem> items = session.getMapper(OrderItemMapper.class)
                    .getOrderItems(orderId);
            renderOrder(ctx, user, order, items);
        }
    }

    public void createOrderItem(Context ctx) {
        User user = getCurrentUser(ctx);
        long orderId = getOrderId(ctx);
        if (orderId < 1L) {
            ctx.status(400).result("Invalid order number.");
            return;
        }

        OrderItem item = readOrderItem(ctx, orderId);
        if (item == null) {
            return;
        }

        try (SqlSession session = openSession()) {
            Order order = findAccessibleOrder(session, user, orderId);
            if (order == null) {
                ctx.status(404).result("Order not found.");
                return;
            }

            OrderMapper orders = session.getMapper(OrderMapper.class);
            int created = session.getMapper(OrderItemMapper.class).insert(item);
            if (created != 1 || item.getId() < 1L) {
                throw new IllegalStateException("The new order item could not be created.");
            }
            if (orders.recalculateTotal(orderId) != 1) {
                throw new IllegalStateException("The order total could not be updated.");
            }

            session.commit();
        }

        ctx.redirect("/orders/" + orderId);
    }

    public void deleteOrderItem(Context ctx) {
        User user = getCurrentUser(ctx);
        long itemId = getItemId(ctx);
        if (itemId < 1L) {
            ctx.status(400).result("Invalid item number.");
            return;
        }

        try (SqlSession session = openSession()) {
            OrderItemMapper items = session.getMapper(OrderItemMapper.class);
            OrderItem item = items.getById(itemId);
            if (item == null) {
                ctx.status(404).result("Order item not found.");
                return;
            }

            Order order = findAccessibleOrder(session, user, item.getOrderId());
            if (order == null || items.delete(itemId) != 1) {
                ctx.status(404).result("Order item not found.");
                return;
            }

            int updated = session.getMapper(OrderMapper.class)
                    .recalculateTotal(order.getId());
            if (updated != 1) {
                throw new IllegalStateException("The order total could not be updated.");
            }

            session.commit();
            ctx.redirect("/orders/" + order.getId());
        }
    }

    private OrderItem readOrderItem(Context ctx, long orderId) {
        String priceText = ctx.formParam("itemPrice");
        if (priceText == null) {
            ctx.status(400).result("Enter a valid item price and quantity.");
            return null;
        }

        long quantity;
        BigDecimal price;
        try {
            quantity = Long.parseLong(ctx.formParam("quantity"));
            price = new BigDecimal(priceText).setScale(2, RoundingMode.UNNECESSARY);
        } catch (NumberFormatException exception) {
            ctx.status(400).result("Enter a valid item price and quantity.");
            return null;
        } catch (ArithmeticException exception) {
            ctx.status(400).result("Item price must have no more than two decimal places.");
            return null;
        }

        String name = trimToNull(ctx.formParam("itemName"));
        String description = trimToNull(ctx.formParam("itemDescription"));
        if (name == null || name.length() > 255 || quantity < 1L
                || quantity > MAX_UNSIGNED_INT || tooLongForText(description)
                || price.signum() <= 0 || price.precision() > 15) {
            ctx.status(400).result("Enter an item name, a positive price, and a valid quantity.");
            return null;
        }

        BigDecimal total = price.multiply(BigDecimal.valueOf(quantity));
        if (total.precision() > 15) {
            ctx.status(400).result("The item total exceeds the supported order amount.");
            return null;
        }

        OrderItem item = new OrderItem();
        item.setOrderId(orderId);
        item.setItemName(name);
        item.setItemDescription(description);
        item.setItemPrice(price);
        item.setQuantity(quantity);
        item.setTotal(total);
        return item;
    }

    private boolean tooLongForText(String value) {
        return value != null
                && value.getBytes(StandardCharsets.UTF_8).length > 65535;
    }

    private String trimToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    private Order findAccessibleOrder(SqlSession session, User user, long orderId) {
        Order order = session.getMapper(OrderMapper.class).getOrder(orderId);
        if (order == null || !canAccessOrder(user, order)) {
            return null;
        }
        return order;
    }

    private SqlSession openSession() {
        return MyBatisConfiguration.getSqlSessionFactory().openSession();
    }

    private User getCurrentUser(Context ctx) {
        User user = ctx.attribute("user");
        if (user == null) {
            throw new UnauthorizedResponse();
        }
        return user;
    }

    private void renderOrder(Context ctx, User user, Order order, List<OrderItem> items) {
        Map<String, Object> model = new HashMap<>();
        model.put("user", user);
        model.put("order", order);
        model.put("items", items);
        model.put("isAdmin", "ADMIN".equals(user.getRole()));
        ctx.render("jte/order.jte", model);
    }

    private boolean canAccessOrder(User user, Order order) {
        return "ADMIN".equals(user.getRole()) || order.getUserId() == user.getId();
    }

    private long getOrderId(Context ctx) {
        return parseUnsignedInt(ctx.pathParam("orderId"));
    }

    private long getItemId(Context ctx) {
        return parseUnsignedInt(ctx.pathParam("itemId"));
    }

    private long parseUnsignedInt(String value) {
        try {
            long id = Long.parseLong(value);
            return id > 0L && id <= MAX_UNSIGNED_INT ? id : -1L;
        } catch (NumberFormatException exception) {
            return -1L;
        }
    }
}
