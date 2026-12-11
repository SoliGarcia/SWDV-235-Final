package cwi.edu;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface OrderMapper {
    @Select("SELECT order_id AS id, user_id, order_date, total_amount FROM orders " +
            "WHERE user_id = #{userId} ORDER BY order_date DESC, order_id DESC")
    List<Order> getUserOrders(long userId);

    @Select("SELECT order_id AS id, user_id, order_date, total_amount FROM orders " +
            "ORDER BY order_date DESC, order_id DESC")
    List<Order> getAllOrders();

    @Select("SELECT order_id AS id, user_id, order_date, total_amount " +
            "FROM orders WHERE order_id = #{orderId}")
    Order getOrder(long orderId);

    @Insert("INSERT INTO orders (user_id) VALUES (#{userId})")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "order_id")
    int insert(Order order);

    @Update("UPDATE orders SET total_amount = " +
            "(SELECT COALESCE(SUM(total), 0.00) FROM order_items WHERE order_id = #{orderId}) " +
            "WHERE order_id = #{orderId}")
    int recalculateTotal(long orderId);
}
