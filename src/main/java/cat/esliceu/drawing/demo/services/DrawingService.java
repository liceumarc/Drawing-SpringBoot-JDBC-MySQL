package cat.esliceu.drawing.demo.services;

import cat.esliceu.drawing.demo.models.Drawing;
import cat.esliceu.drawing.demo.models.DrawingSnapshot;
import cat.esliceu.drawing.demo.models.GalleryEntry;
import cat.esliceu.drawing.demo.models.DrawingVersion;
import cat.esliceu.drawing.demo.models.User;
import cat.esliceu.drawing.demo.others.DrawingAccessDeniedException;
import cat.esliceu.drawing.demo.others.DrawingForm;
import cat.esliceu.drawing.demo.others.DrawingNotFoundException;
import cat.esliceu.drawing.demo.repository.DrawingRepo;
import cat.esliceu.drawing.demo.repository.UserRepo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DrawingService {

    private static final String OWNER_PERMISSION = "owner";
    private static final String WRITE_PERMISSION = "write";
    private static final String READ_PERMISSION = "read";

    private final DrawingRepo drawingRepo;
    private final UserRepo userRepo;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DrawingService(DrawingRepo drawingRepo, UserRepo userRepo) {
        this.drawingRepo = drawingRepo;
        this.userRepo = userRepo;
    }

    public List<Drawing> findMine(String username) {
        return drawingRepo.findByOwner(getUserId(username));
    }

    public List<Drawing> findTrash(String username) {
        return drawingRepo.findTrashedByOwner(getUserId(username));
    }

    public List<GalleryEntry> findGallery(String currentUsername) {
        Long currentUserId = getUserId(currentUsername);

        return drawingRepo.findVisibleTo(currentUserId)
                .stream()
                .map(drawing -> new GalleryEntry(
                        drawing,
                        getAuthorName(drawing.getOwnerId()),
                        isOwner(drawing, currentUserId),
                        canEdit(drawing.getId(), currentUserId)))
                .toList();
    }

    public Drawing getById(long id, String username) {
        Drawing drawing = drawingRepo.findVisibleById(id, getUserId(username));
        if (drawing == null) {
            throw new DrawingNotFoundException(id);
        }
        return drawing;
    }

    public boolean isOwner(Drawing drawing, String username) {
        return isOwner(drawing, getUserId(username));
    }

    public boolean canEdit(Drawing drawing, String username) {
        return canEdit(drawing.getId(), getUserId(username));
    }

    public String getAuthorName(Long ownerId) {
        String authorName = drawingRepo.findAuthorName(ownerId);
        if (authorName == null) {
            throw new IllegalStateException("Drawing owner does not exist: " + ownerId);
        }
        return authorName;
    }

    public List<DrawingVersion> findVersions(long drawingId, String username) {
        Drawing drawing = getById(drawingId, username);
        return drawingRepo.findVersions(drawing.getId());
    }

    @Transactional
    public Drawing create(String username, DrawingForm form) {
        Long ownerId = getUserId(username);
        Drawing drawing = new Drawing(
                resolveName(form.getName()),
                ownerId,
                form.getWidth(),
                form.getHeight(),
                form.getObjectCount(),
                form.getDrawingJson());

        drawing.setId(drawingRepo.create(drawing));
        return getById(drawing.getId(), username);
    }

    @Transactional
    public Drawing autoSave(Long drawingId, String username, DrawingForm form) {
        return drawingId == null
                ? create(username, form)
                : update(drawingId, username, form);
    }

    @Transactional
    public Drawing update(long id, String username, DrawingForm form) {
        Drawing drawing = getById(id, username);
        Long userId = getUserId(username);

        if (!canEdit(drawing.getId(), userId)) {
            throw new DrawingAccessDeniedException(id, username);
        }

        storeVersion(drawing);
        drawing.update(
                resolveName(form.getName()),
                form.getWidth(),
                form.getHeight(),
                form.getObjectCount(),
                form.getDrawingJson());

        if (!drawingRepo.update(drawing, userId)) {
            throw new DrawingNotFoundException(id);
        }
        return getById(id, username);
    }

    @Transactional
    public Drawing restoreVersion(long id, int version, String username) {
        Drawing drawing = getById(id, username);
        Long userId = getUserId(username);
        if (!canEdit(id, userId)) {
            throw new DrawingAccessDeniedException(id, username);
        }

        DrawingVersion oldVersion = drawingRepo.findVersion(id, version);
        if (oldVersion == null) {
            throw new DrawingNotFoundException(id);
        }

        DrawingSnapshot snapshot = readSnapshot(oldVersion.getJson());
        storeVersion(drawing);
        drawing.update(
                snapshot.name(),
                snapshot.width(),
                snapshot.height(),
                snapshot.objectCount(),
                snapshot.drawingJson()
        );
        if (!drawingRepo.update(drawing, userId)) {
            throw new DrawingNotFoundException(id);
        }
        return getById(id, username);
    }

    public void delete(long id, String username) {
        Drawing drawing = getById(id, username);
        Long userId = getUserId(username);
        if (!isOwner(drawing, userId)) {
            throw new DrawingAccessDeniedException(id, username);
        }
        if (!drawingRepo.moveToTrash(id, drawing.getOwnerId())) {
            throw new DrawingNotFoundException(id);
        }
    }

    @Transactional
    public void permanentlyDelete(long id, String username) {
        Long ownerId = getUserId(username);
        if (!drawingRepo.deleteFromTrash(id, ownerId)) {
            throw new DrawingNotFoundException(id);
        }
    }

    @Transactional
    public void restoreFromTrash(long id, String username) {
        Long ownerId = getUserId(username);
        if (!drawingRepo.restoreFromTrash(id, ownerId)) {
            throw new DrawingNotFoundException(id);
        }
    }

    @Transactional
    public boolean shareWithUser(long drawingId, String ownerUsername,
                                 String targetUsername, String permission) {
        Drawing drawing = getOwnedDrawing(drawingId, ownerUsername);
        if (!READ_PERMISSION.equals(permission) && !WRITE_PERMISSION.equals(permission)) {
            throw new IllegalArgumentException("Permission must be read or write.");
        }

        User targetUser = userRepo.findByUserName(targetUsername);
        if (targetUser == null) {
            return false;
        }

        drawingRepo.shareWithUser(drawing.getId(), (long) targetUser.getId(), permission);
        return true;
    }

    public void setPublic(long drawingId, String ownerUsername, boolean isPublic) {
        Drawing drawing = getOwnedDrawing(drawingId, ownerUsername);

        if (drawing.isPublic() != isPublic
                && !drawingRepo.setPublic(drawingId, drawing.getOwnerId(), isPublic)) {
            throw new DrawingNotFoundException(drawingId);
        }
    }

    private Drawing getOwnedDrawing(long id, String username) {
        Drawing drawing = getById(id, username);

        if (!isOwner(drawing, username)) {
            throw new DrawingAccessDeniedException(id, username);
        }
        return drawing;
    }

    private Long getUserId(String username) {
        User user = userRepo.findByUserName(username);

        if (user == null) {
            throw new IllegalStateException("Authenticated user does not exist: " + username);
        }

        return (long) user.getId();
    }

    private boolean isOwner(Drawing drawing, Long userId) {
        return drawing.getOwnerId().equals(userId);
    }

    private boolean canEdit(long drawingId, Long userId) {
        String permission = drawingRepo.findPermission(drawingId, userId);
        return OWNER_PERMISSION.equals(permission) || WRITE_PERMISSION.equals(permission);
    }

    private void storeVersion(Drawing drawing) {
        DrawingSnapshot snapshot = new DrawingSnapshot(
                drawing.getName(),
                drawing.getWidth(),
                drawing.getHeight(),
                drawing.getObjectCount(),
                drawing.getJson()
        );
        try {
            String json = objectMapper.writeValueAsString(snapshot);
            drawingRepo.createVersion(
                    drawing.getId(),
                    json,
                    drawing.getVersionActual(),
                    drawing.getUpdatedAt()
            );
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize drawing version.", e);
        }
    }

    private DrawingSnapshot readSnapshot(String json) {
        try {
            return objectMapper.readValue(json, DrawingSnapshot.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not read the stored drawing version.", e);
        }
    }

    private String resolveName(String name) {
        if (name == null || name.trim().isEmpty()) {
            int numero = (int) (Math.random() * 10000);
            return "dibujo-" + numero;
        }

        return name.trim();
    }
}
