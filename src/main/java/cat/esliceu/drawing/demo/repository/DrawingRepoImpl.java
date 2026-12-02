package cat.esliceu.drawing.demo.repository;

import cat.esliceu.drawing.demo.models.Drawing;
import cat.esliceu.drawing.demo.models.DrawingVersion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.sql.Timestamp;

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
                "SELECT * FROM drawings d WHERE d.id = ? AND d.`bin` = FALSE " +
                        "AND (d.owner_id = ? OR d.`public` = TRUE OR EXISTS (" +
                        "SELECT 1 FROM images_shared s WHERE s.drawing_id = d.id AND s.user_id = ?))",
                (rs, rowNumber) -> mapDrawing(rs),
                id,
                userId,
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
    public List<Drawing> findTrashedByOwner(Long userId) {
        return jdbcTemplate.query(
                "SELECT * FROM drawings WHERE owner_id = ? AND `bin` = TRUE ORDER BY updated_at DESC",
                (rs, rowNumber) -> mapDrawing(rs),
                userId
        );
    }

    @Override
    public boolean restoreFromTrash(Long drawingId, Long ownerId) {
        return jdbcTemplate.update(
                "UPDATE drawings SET `bin` = FALSE WHERE id = ? AND owner_id = ? AND `bin` = TRUE",
                drawingId,
                ownerId
        ) == 1;
    }

    @Override
    public boolean deleteFromTrash(Long drawingId, Long ownerId) {
        return jdbcTemplate.update(
                "DELETE FROM drawings WHERE id = ? AND owner_id = ? AND `bin` = TRUE",
                drawingId,
                ownerId
        ) == 1;
    }

    @Override
    public List<Drawing> findVisibleTo(Long userId) {
        return jdbcTemplate.query(
                "SELECT d.* FROM drawings d " +
                        "WHERE d.`bin` = FALSE AND (d.owner_id = ? OR d.`public` = TRUE OR EXISTS (" +
                        "SELECT 1 FROM images_shared s WHERE s.drawing_id = d.id AND s.user_id = ?)) " +
                        "ORDER BY d.updated_at DESC",
                (rs, rowNumber) -> mapDrawing(rs),
                userId,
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
    public boolean update(Drawing drawing, Long userId) {
        return jdbcTemplate.update(
                "UPDATE drawings SET name = ?, width = ?, height = ?, object_count = ?, `json` = ?, " +
                        "version_actual = version_actual + 1 " +
                        "WHERE id = ? AND `bin` = FALSE AND (owner_id = ? OR EXISTS (" +
                        "SELECT 1 FROM images_shared s WHERE s.drawing_id = drawings.id " +
                        "AND s.user_id = ? AND s.permission = 'write'))",
                drawing.getName(),
                drawing.getWidth(),
                drawing.getHeight(),
                drawing.getObjectCount(),
                drawing.getJson(),
                drawing.getId(),
                userId,
                userId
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

    @Override
    public String findPermission(Long drawingId, Long userId) {
        List<String> permissions = jdbcTemplate.query(
                "SELECT CASE " +
                        "WHEN d.owner_id = ? THEN 'owner' " +
                        "WHEN EXISTS (SELECT 1 FROM images_shared s WHERE s.drawing_id = d.id " +
                        "AND s.user_id = ? AND s.permission = 'write') THEN 'write' " +
                        "WHEN d.`public` = TRUE OR EXISTS (SELECT 1 FROM images_shared s " +
                        "WHERE s.drawing_id = d.id AND s.user_id = ?) THEN 'read' " +
                        "ELSE NULL END AS permission " +
                        "FROM drawings d WHERE d.id = ? AND d.`bin` = FALSE " +
                        "AND (d.owner_id = ? OR d.`public` = TRUE OR EXISTS (" +
                        "SELECT 1 FROM images_shared s WHERE s.drawing_id = d.id AND s.user_id = ?))",
                (rs, rowNumber) -> rs.getString("permission"),
                userId,
                userId,
                userId,
                drawingId,
                userId,
                userId
        );
        return permissions.isEmpty() ? null : permissions.get(0);
    }

    @Override
    public boolean setPublic(Long drawingId, Long ownerId, boolean isPublic) {
        return jdbcTemplate.update(
                "UPDATE drawings SET `public` = ? WHERE id = ? AND owner_id = ? AND `bin` = FALSE",
                isPublic,
                drawingId,
                ownerId
        ) == 1;
    }

    @Override
    public void shareWithUser(Long drawingId, Long userId, String permission) {
        Integer existingShares = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM images_shared WHERE drawing_id = ? AND user_id = ?",
                Integer.class,
                drawingId,
                userId
        );
        if (existingShares != null && existingShares > 0) {
            jdbcTemplate.update(
                    "UPDATE images_shared SET permission = ? WHERE drawing_id = ? AND user_id = ?",
                    permission,
                    drawingId,
                    userId
            );
            return;
        }

        jdbcTemplate.update(
                "INSERT INTO images_shared (drawing_id, user_id, permission) VALUES (?, ?, ?)",
                drawingId,
                userId,
                permission
        );
    }

    @Override
    public void createVersion(Long drawingId, String json, int version,
                              java.time.LocalDateTime createdAt) {
        jdbcTemplate.update(
                "INSERT INTO drawings_versions (drawing_id, `json`, version, created_at) " +
                        "VALUES (?, ?, ?, ?)",
                drawingId,
                json,
                version,
                Timestamp.valueOf(createdAt)
        );
    }

    @Override
    public List<DrawingVersion> findVersions(Long drawingId) {
        return jdbcTemplate.query(
                "SELECT id, drawing_id, `json`, version, created_at " +
                        "FROM drawings_versions WHERE drawing_id = ? ORDER BY version DESC",
                (rs, rowNumber) -> new DrawingVersion(
                        rs.getLong("id"),
                        rs.getLong("drawing_id"),
                        rs.getString("json"),
                        rs.getInt("version"),
                        Objects.requireNonNull(rs.getTimestamp("created_at")).toLocalDateTime()
                ),
                drawingId
        );
    }

    @Override
    public DrawingVersion findVersion(Long drawingId, int version) {
        List<DrawingVersion> versions = jdbcTemplate.query(
                "SELECT id, drawing_id, `json`, version, created_at " +
                        "FROM drawings_versions WHERE drawing_id = ? AND version = ?",
                (rs, rowNumber) -> new DrawingVersion(
                        rs.getLong("id"),
                        rs.getLong("drawing_id"),
                        rs.getString("json"),
                        rs.getInt("version"),
                        Objects.requireNonNull(rs.getTimestamp("created_at")).toLocalDateTime()
                ),
                drawingId,
                version
        );
        return versions.isEmpty() ? null : versions.get(0);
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
