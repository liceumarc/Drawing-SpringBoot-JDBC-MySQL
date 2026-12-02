package cat.esliceu.drawing.demo.repository;

import cat.esliceu.drawing.demo.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepoImpl implements UserRepo {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Override
    public User findByUserName(String username) {
        try {
            return jdbcTemplate.queryForObject("SELECT * FROM users WHERE username = ?",
                    (rs, rn) -> new User(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("username"),
                            rs.getString("password")
                    ), username
            );
        } catch (EmptyResultDataAccessException e){
            return null;
        }
    }

    @Override
    public boolean existsByUserName(String username) {
        try {
             jdbcTemplate.queryForObject("SELECT * FROM users WHERE username = ?",
                    (rs, rn) -> new User(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("username"),
                            rs.getString("password")
                    ), username
            );
             return true;
        } catch (EmptyResultDataAccessException e){
            return false;
        }
    }

    @Override
    public boolean register(User user) {
        try {
            jdbcTemplate.update(
                    "INSERT INTO users (username, name, password) VALUES (?, ?, ?)",
                    user.getUsername(),
                    user.getName(),
                    user.getPassword()
            );
            return true;
        } catch (DuplicateKeyException e){
            return false;
        }

    }
}