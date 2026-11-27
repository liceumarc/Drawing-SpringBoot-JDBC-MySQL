package cat.esliceu.drawing.demo.repository;

import cat.esliceu.drawing.demo.models.Drawing;
import cat.esliceu.drawing.demo.models.DrawingElement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class DrawingRepoImpl implements DrawingRepo {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    Drawing drawings = new HashMap<Drawing, >();
    private long nextId = 1;

    private final ObjectMapper objectMapper;
    public DrawingRepoImpl(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public Drawing save(Drawing drawing) {
        try {
            jdbcTemplate.update(
                    "INSERT INTO drawings (name, width, height, object_count, json) VALUES (?,?,?,?,?)",
                    drawing.getName(),
                    drawing.getWidth(),
                    drawing.getHeight(),
                    drawing.getObjectCount(),
                    drawing.getJson()
            );
            return null;
        } catch (Exception e) {
            return null;
        }

    }

    @Override
    public Drawing findById(long id) {
        return drawings.get(id);
    }

    @Override
    public List<Drawing> findByOwner(String owner) {
        return drawings.values().stream()
                .filter(drawing -> drawing.getOwner().equals(owner))
                .sorted(NEWEST_FIRST)
                .toList();
    }

    @Override
    public List<Drawing> findAll() {
        return drawings.values().stream()
                .sorted(NEWEST_FIRST)
                .toList();
    }

    @Override
    public boolean deleteById(long id) {
        return drawings.remove(id) != null;
    }

    @Override
    public List<DrawingElement> mapJsonToElements(String json) {
        return objectMapper.readValue(
                json,
                new TypeReference<List<DrawingElement>>() {}
        );
    }

}