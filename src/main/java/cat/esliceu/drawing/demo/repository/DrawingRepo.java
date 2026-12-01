package cat.esliceu.drawing.demo.repository;

import cat.esliceu.drawing.demo.models.Drawing;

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

    /* Lists active drawings the user may see so the gallery
    does not expose private drawings. */
    List<Drawing> findVisibleTo(Long userId);

    /* Returns the owner's display name for gallery entries,
    or null if that user is missing. */
    String findAuthorName(Long ownerId);

    /* Saves changes only when the drawing belongs to the owner;
    true means one row was updated. */
    boolean update(Drawing drawing, Long ownerId);

    /* Marks the owner's active drawing as trashed
    without deleting it; true means one row changed. */
    boolean moveToTrash(Long drawingId, Long ownerId);
}