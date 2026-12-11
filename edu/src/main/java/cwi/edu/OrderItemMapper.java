package cwi.edu;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

public interface OrderItemMapper {
    @Select("SELECT order_item_id AS id, order_id, item_name, item_description, item_price, " +
            "quantity, total, created_at FROM order_items WHERE order_id = #{orderId} " +
            "ORDER BY created_at, order_item_id")
    List<OrderItem> getOrderItems(long orderId);

    @Select("SELECT order_item_id AS id, order_id, item_name, item_description, item_price, " +
            "quantity, total, created_at FROM order_items WHERE order_item_id = #{itemId}")
    OrderItem getById(long itemId);

    @Insert("INSERT INTO order_items " +
            "(order_id, item_name, item_description, item_price, quantity, total) " +
            "VALUES (#{orderId}, #{itemName}, #{itemDescription}, #{itemPrice}, #{quantity}, #{total})")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "order_item_id")
    int insert(OrderItem item);

    @Delete("DELETE FROM order_items WHERE order_item_id = #{itemId}")
    int delete(long itemId);
}
