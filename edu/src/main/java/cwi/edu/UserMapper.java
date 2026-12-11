package cwi.edu;

import org.apache.ibatis.annotations.*;
import java.util.List;

public interface UserMapper {
    @Select("SELECT user_id AS id, username, email, first_name, last_name, role " +
            "FROM users ORDER BY user_id")
    List<User> getAllUsers();

    @Select("SELECT user_id AS id, username, email, first_name, last_name, role " +
            "FROM users WHERE role = 'CUSTOMER' ORDER BY username")
    List<User> getCustomers();

    @Select("SELECT user_id AS id, username, password AS passwordHash, email, " +
            "first_name, last_name, role " +
            "FROM users WHERE user_id = #{id}")
    User getById(long id);

    @Select("SELECT user_id AS id, username, password AS passwordHash, email, " +
            "first_name, last_name, role " +
            "FROM users WHERE username = #{username}")
    User getByUsername(String username);

    @Select("SELECT user_id FROM users WHERE email = #{email}")
    Long getIdByEmail(String email);

    @Insert("INSERT INTO users (username, password, email, first_name, last_name, role) " +
            "VALUES (#{username}, #{passwordHash}, #{email}, #{firstName}, #{lastName}, #{role})")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "user_id")
    int insert(User user);

    @Update("UPDATE users SET username = #{username}, password = #{passwordHash}, " +
            "email = #{email}, first_name = #{firstName}, last_name = #{lastName}, " +
            "role = #{role} WHERE user_id = #{id}")
    int update(User user);

    @Delete("DELETE FROM users WHERE user_id = #{id}")
    int delete(long id);
}
