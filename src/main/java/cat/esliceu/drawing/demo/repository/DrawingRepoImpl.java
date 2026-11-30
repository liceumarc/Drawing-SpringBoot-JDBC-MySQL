package cat.esliceu.drawing.demo.repository;

import cat.esliceu.drawing.demo.models.Drawing;
import cat.esliceu.drawing.demo.models.DrawingVersion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class DrawingRepoImpl implements DrawingRepo {

    @Autowired
    JdbcTemplate jdbcTemplate;


    @Override
    public Long create(Drawing drawing) {

        return 0L;
    }

    @Override
    public Drawing findById(Long id, Long UserId) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT * FROM drawings WHERE id = ?",
                    (rs, rn) -> new Drawing(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getLong("owner_id"),
                            rs.getInt("width"),
                            rs.getInt("height"),
                            rs.getInt("object_count"),
                            rs.getString("json"),
                            rs.getInt("version_actual"),
                            rs.getBoolean("public"),
                            rs.getBoolean("bin"),
                            rs.getTimestamp("created_at").toLocalDateTime(),
                            rs.getTimestamp("update_at").toLocalDateTime()
                    ),
                    id
            );
    } catch (EmptyResultDataAccessException e){
        return null;
        }
    }

    @Override
    public List<Drawing> findByUser(Long userId) {
        try {
            return jdbcTemplate.query(
                    "SELECT * FROM drawings WHERE owner_id = ?",
                    (rs, rn) -> new Drawing(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getInt("owner_id"),
                            rs.getInt("width"),
                            rs.getInt("height"),
                            rs.getInt("object_count")
                    )
            )
        }
        return List.of();
    }

    @Override
    public boolean update(Drawing drawing, Long UserId) {
        return false;
    }

    @Override
    public List<Drawing> findTrash(Long userId) {
        return List.of();
    }

    @Override
    public boolean moveToTrash(Long drawingId, Long userId) {
        return false;
    }

    @Override
    public boolean restore(Long drawingId, Long userId) {
        return false;
    }

    @Override
    public boolean deletePermanent(Long drawingId, Long userId) {
        return false;
    }

    @Override
    public List<DrawingVersion> findVersions(Long drawingId, Long userId) {
        return List.of();
    }

    @Override
    public DrawingVersion findVersion(Long drawingId, int version, Long userId) {
        return null;
    }

    @Override
    public boolean restoreVersion(Long drawingId, int version, Long userId) {
        return false;
    }

    @Override
    public boolean share(Long drawingId, Long userId, String permission) {
        return false;
    }

    @Override
    public boolean removeSharing(Long drawingId, Long userId) {
        return false;
    }

    @Override
    public List<Drawing> findSharedWithUser(Long userId) {
        return List.of();
    }

    @Override
    public List<Drawing> findPublic() {
        return List.of();
    }

    @Override
    public Long copy(Long drawingId, Long newOwnerId) {
        return 0L;
    }
}