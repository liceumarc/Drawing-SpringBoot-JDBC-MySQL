package cat.esliceu.drawing.demo.models;

import java.time.LocalDateTime;

public class DrawingVersion {

    private Long id;
    private Long drawingId;
    private String json;
    private int version;
    private LocalDateTime createdAt;

    public DrawingVersion(Long id, Long drawingId, String json,
                          int version, LocalDateTime createdAt) {
        this.id = id;
        this.drawingId = drawingId;
        this.json = json;
        this.version = version;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getDrawingId() {
        return drawingId;
    }

    public String getJson() {
        return json;
    }

    public int getVersion() {
        return version;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
