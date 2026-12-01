package cat.esliceu.drawing.demo.services;

import cat.esliceu.drawing.demo.models.Drawing;
import cat.esliceu.drawing.demo.models.GalleryEntry;
import cat.esliceu.drawing.demo.models.User;
import cat.esliceu.drawing.demo.others.DrawingAccessDeniedException;
import cat.esliceu.drawing.demo.others.DrawingForm;
import cat.esliceu.drawing.demo.others.DrawingNotFoundException;
import cat.esliceu.drawing.demo.repository.DrawingRepo;
import cat.esliceu.drawing.demo.repository.UserRepo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DrawingService {

    private final DrawingRepo drawingRepo;
    private final UserRepo userRepo;

    public DrawingService(DrawingRepo drawingRepo, UserRepo userRepo) {
        this.drawingRepo = drawingRepo;
        this.userRepo = userRepo;
    }

    public List<Drawing> findMine(String username) {
        return drawingRepo.findByOwner(getUserId(username));
    }

    public List<GalleryEntry> findGallery(String currentUsername) {
        Long currentUserId = getUserId(currentUsername);

        return drawingRepo.findVisibleTo(currentUserId)
                .stream()
                .map(drawing -> new GalleryEntry(
                        drawing,
                        getAuthorName(drawing.getOwnerId()),
                        isOwner(drawing, currentUserId)))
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

    public String getAuthorName(Long ownerId) {
        String authorName = drawingRepo.findAuthorName(ownerId);
        if (authorName == null) {
            throw new IllegalStateException("Drawing owner does not exist: " + ownerId);
        }
        return authorName;
    }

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
        return drawing;
    }

    public Drawing update(long id, String username, DrawingForm form) {
        Drawing drawing = getOwnedDrawing(id, username);
        drawing.update(
                resolveName(form.getName()),
                form.getWidth(),
                form.getHeight(),
                form.getObjectCount(),
                form.getDrawingJson());
        if (!drawingRepo.update(drawing, drawing.getOwnerId())) {
            throw new DrawingNotFoundException(id);
        }
        return drawing;
    }

    public void delete(long id, String username) {
        getOwnedDrawing(id, username);
        if (!drawingRepo.moveToTrash(id, getUserId(username))) {
            throw new DrawingNotFoundException(id);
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

    private String resolveName(String name) {
        if (name == null || name.trim().isEmpty()) {
            int numero = (int) (Math.random() * 10000);
            return "dibujo-" + numero;
        }

        return name.trim();
    }
}
