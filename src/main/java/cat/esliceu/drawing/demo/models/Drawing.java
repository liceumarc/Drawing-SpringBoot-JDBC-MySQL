package cat.esliceu.drawing.demo.models;

import java.time.LocalDateTime;

public class Drawing {

    private Long id; 
    private String name;
    private final Long ownerId;
    private int width;
    private int height;
    private int objectCount;
    private String json;
    private int versionActual;
    private boolean isPublic;
    private boolean bin;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructor para poner un dibujo nuevo sin los campos que añade mysql directamente
    public Drawing(String name, Long ownerId, int width, int height, int objectCount, String json) {
        this.name = name;
        this.ownerId = ownerId;
        this.width = width;
        this.height = height;
        this.objectCount = objectCount;
        this.json = json;
    }

    // Constructor para recuperar todos los datos de un dibujo
    public Drawing(Long id, String name, Long ownerId, int width, int height,
                   int objectCount, String json, int versionActual,
                   boolean isPublic, boolean bin,
                   LocalDateTime createdAt, LocalDateTime updatedAt) {

        this.id = id;
        this.name = name;
        this.ownerId = ownerId;
        this.width = width;
        this.height = height;
        this.objectCount = objectCount;
        this.json = json;
        this.versionActual = versionActual;
        this.isPublic = isPublic;
        this.bin = bin;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Funcion que permite modificar un drawing sin necesidad de añadirlo a mysql
    // alomejor sería bueno idea eliminar
    public void update(String name, int width, int height, int objectCount, String json) {
        this.name = name;
        this.width = width;
        this.height = height;
        this.objectCount = objectCount;
        this.json = json;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public void setObjectCount(int objectCount) {
        this.objectCount = objectCount;
    }

    public void setJson(String json) {
        this.json = json;
    }

    public int getVersionActual() {
        return versionActual;
    }

    public void setVersionActual(int versionActual) {
        this.versionActual = versionActual;
    }

    public boolean isPublic() {
        return isPublic;
    }

    public void setPublic(boolean aPublic) {
        isPublic = aPublic;
    }

    public boolean isBin() {
        return bin;
    }

    public void setBin(boolean bin) {
        this.bin = bin;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getObjectCount() {
        return objectCount;
    }

    public String getJson() {
        return json;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    @Override
    public String toString() {
        return "Drawing{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", owner='" + ownerId + '\'' +
                ", width=" + width +
                ", height=" + height +
                ", objectCount=" + objectCount +
                ", json='" + json + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}