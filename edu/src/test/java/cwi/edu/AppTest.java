package cwi.edu;

import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Map;

import io.javalin.Javalin;
import io.javalin.rendering.template.JavalinJte;
import io.javalin.testtools.JavalinTest;
import org.junit.Test;

/**
 * Unit test for simple App.
 */
public class AppTest 
{
    /**
     * Rigorous Test :-)
     */
    @Test
    public void shouldAnswerWithTrue()
    {
        assertTrue( true );
    }

    @Test
    public void rendersPublicPagesWithJteLayout() {
        JavalinTest.test(App.createApp(), (server, client) -> {
            assertTrue(client.get("/login").body().string().contains("Online Orders"));
            assertTrue(client.get("/register").body().string().contains("Create account"));
            assertTrue(client.get("/unauthorized").body().string().contains("Access denied"));
            assertTrue(client.get("/login.html").body().string().contains("Online Orders"));
            assertTrue(client.get("/login.html").body().string().contains("name=\"password\""));
            assertTrue(client.get("/orders.html").body().string().contains("Your Online Orders Account"));
            assertTrue(client.get("/unauthorized.html").body().string().contains("Access denied"));
            assertTrue(client.get("/unauthorized.html").body().string().contains("Return to login"));
        });
    }

    @Test
    public void rendersOrderPagesWithJteLayout() {
        User user = new User();
        user.setUsername("sample");
        user.setRole("CUSTOMER");

        Order order = new Order();
        order.setId(12L);
        order.setOrderDate(LocalDateTime.of(2026, 12, 12, 12, 0));
        order.setTotalAmount(new BigDecimal("19.99"));

        OrderItem item = new OrderItem();
        item.setId(1L);
        item.setItemName("Notebook");
        item.setItemPrice(new BigDecimal("19.99"));
        item.setQuantity(1L);
        item.setTotal(new BigDecimal("19.99"));

        Javalin app = Javalin.create(config -> {
            config.fileRenderer(new JavalinJte());
            config.routes.get("/test/orders", ctx -> ctx.render("jte/orders.jte", Map.of(
                    "user", user,
                    "orders", Collections.singletonList(order),
                    "isAdmin", false)));
            config.routes.get("/test/order", ctx -> ctx.render("jte/order.jte", Map.of(
                    "user", user,
                    "order", order,
                    "items", Collections.singletonList(item),
                    "isAdmin", false)));
        });

        JavalinTest.test(app, (server, client) -> {
            assertTrue(client.get("/test/orders").body().string().contains("View order"));
            assertTrue(client.get("/test/order").body().string().contains("Notebook"));
        });
    }
}
