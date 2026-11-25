package cat.esliceu.drawing.demo.repository;

import cat.esliceu.drawing.demo.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class UserRepoImpl implements UserRepo {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Override
    public User findByUserName(String username) {

        return null;
    }

    @Override
    public boolean existsByUserName(String username) {
        return false;
    }

    @Override
    public boolean register(User user) {
        return false;
    }
}