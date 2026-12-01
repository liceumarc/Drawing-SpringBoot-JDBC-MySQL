package cat.esliceu.drawing.demo.repository;

import cat.esliceu.drawing.demo.models.Drawing;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Objects;

@Repository
public class DrawingRepoImpl implements DrawingRepo {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Override
    public Long create(Drawing drawing) {
        try {
            jdbcTemplate.update(
                    "INSERT INTO drawings (name, owner_id, width, height, object_count, `json`) " +
                            "VALUES (?, ?, ?, ?, ?, ?)",
                    drawing.getName(),
                    drawing.getOwnerId(),
                    drawing.getWidth(),
                    drawing.getHeight(),
                    drawing.getObjectCount(),
                    drawing.getJson()
            );

            return jdbcTemplate.queryForObject(
                    "SELECT LAST_INSERT_ID()",
                    Long.class
            );

        } catch (Exception e) {
            throw new RuntimeException("Error creating drawing", e);
        }
    }

    @Override
    public Drawing findVisibleById(Long id, Long userId) {
        List<Drawing> drawings = jdbcTemplate.query(
                "SELECT * FROM drawings WHERE id = ? AND `bin` = FALSE AND (owner_id = ? OR `public` = TRUE)",
                (rs, rowNumber) -> mapDrawing(rs),
                id,
                userId
        );
        return drawings.isEmpty() ? null : drawings.get(0);
    }

    @Override
    public List<Drawing> findByOwner(Long userId) {
        return jdbcTemplate.query(
                "SELECT * FROM drawings WHERE owner_id = ? AND `bin` = FALSE ORDER BY updated_at DESC",
                (rs, rowNumber) -> mapDrawing(rs),
                userId
        );
    }

    @Override
    public List<Drawing> findVisibleTo(Long userId) {
        return jdbcTemplate.query(
                "SELECT * FROM drawings " +
                        "WHERE `bin` = FALSE AND (owner_id = ? OR `public` = TRUE) " +
                        "ORDER BY updated_at DESC",
                (rs, rowNumber) -> mapDrawing(rs),
                userId
        );
    }

    @Override
    public String findAuthorName(Long ownerId) {
        List<String> names = jdbcTemplate.query(
                "SELECT name FROM users WHERE id = ?",
                (rs, rowNumber) -> rs.getString("name"),
                ownerId
        );
        return names.isEmpty() ? null : names.get(0);
    }

    @Override
    public boolean update(Drawing drawing, Long ownerId) {
        return jdbcTemplate.update(
                "UPDATE drawings SET name = ?, width = ?, height = ?, object_count = ?, `json` = ? " +
                        "WHERE id = ? AND owner_id = ? AND `bin` = FALSE",
                drawing.getName(),
                drawing.getWidth(),
                drawing.getHeight(),
                drawing.getObjectCount(),
                drawing.getJson(),
                drawing.getId(),
                ownerId
        ) == 1;
    }

    @Override
    public boolean moveToTrash(Long drawingId, Long ownerId) {
        return jdbcTemplate.update(
                "UPDATE drawings SET `bin` = TRUE WHERE id = ? AND owner_id = ? AND `bin` = FALSE",
                drawingId,
                ownerId
        ) == 1;
    }

    private Drawing mapDrawing(java.sql.ResultSet resultSet) throws java.sql.SQLException {
        return new Drawing(
                resultSet.getLong("id"),
                resultSet.getString("name"),
                resultSet.getLong("owner_id"),
                resultSet.getInt("width"),
                resultSet.getInt("height"),
                resultSet.getInt("object_count"),
                resultSet.getString("json"),
                resultSet.getInt("version_actual"),
                resultSet.getBoolean("public"),
                resultSet.getBoolean("bin"),
                Objects.requireNonNull(resultSet.getTimestamp("created_at")).toLocalDateTime(),
                Objects.requireNonNull(resultSet.getTimestamp("updated_at")).toLocalDateTime()
        );
    }
}
