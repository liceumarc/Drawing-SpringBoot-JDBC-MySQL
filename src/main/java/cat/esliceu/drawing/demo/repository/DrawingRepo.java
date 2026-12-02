package cat.esliceu.drawing.demo.repository;

import cat.esliceu.drawing.demo.models.Drawing;
import cat.esliceu.drawing.demo.models.DrawingVersion;

import java.util.List;

public interface DrawingRepo {

    /* Persists a new drawing and returns its
    MySQL-generated id for later operations. */
    Long create(Drawing drawing);

    /* Finds a drawing visible to this user;
    null means it does not exist or is not accessible. */
    Drawing findVisibleById(Long id, Long userId);

    /* Lists this user's active drawings so
    the personal drawings page can display them. */
    List<Drawing> findByOwner(Long userId);

    /* Lists only this owner's trashed drawings for the trash page. */
    List<Drawing> findTrashedByOwner(Long userId);

    /* Restores a trashed drawing only when it belongs to the owner. */
    boolean restoreFromTrash(Long drawingId, Long ownerId);

    /* Permanently deletes a drawing only when it belongs to the owner and is in trash. */
    boolean deleteFromTrash(Long drawingId, Long ownerId);

    /* Lists active drawings the user may see so the gallery
    does not expose private drawings. */
    List<Drawing> findVisibleTo(Long userId);

    /* Returns the owner's display name for gallery entries,
    or null if that user is missing. */
    String findAuthorName(Long ownerId);

    /* Saves changes for the owner or a write collaborator; true means one row was updated. */
    boolean update(Drawing drawing, Long userId);

    /* Marks the owner's active drawing as trashed
    without deleting it; true means one row changed. */
    boolean moveToTrash(Long drawingId, Long ownerId);

    /* Returns owner, write, read, or null when the user has no access to the active drawing. */
    String findPermission(Long drawingId, Long userId);

    /* Changes visibility for the owner; true means the database updated one drawing row. */
    boolean setPublic(Long drawingId, Long ownerId, boolean isPublic);

    /* Grants or updates read/write access; no value is needed because SQL errors signal failure. */
    void shareWithUser(Long drawingId, Long userId, String permission);

    /* Stores a previous complete drawing state for history and restoration. */
    void createVersion(Long drawingId, String json, int version, java.time.LocalDateTime createdAt);

    /* Lists saved historical states for a drawing, newest version first. */
    List<DrawingVersion> findVersions(Long drawingId);

    /* Returns one saved historical state, or null when that version does not exist. */
    DrawingVersion findVersion(Long drawingId, int version);
}