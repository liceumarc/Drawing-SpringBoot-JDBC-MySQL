package cat.esliceu.drawing.demo.controllers;

import cat.esliceu.drawing.demo.models.Drawing;
import cat.esliceu.drawing.demo.models.DrawingVersion;
import cat.esliceu.drawing.demo.others.DrawingAccessDeniedException;
import cat.esliceu.drawing.demo.others.DrawingForm;
import cat.esliceu.drawing.demo.others.DrawingNotFoundException;
import cat.esliceu.drawing.demo.others.SessionKeys;
import cat.esliceu.drawing.demo.services.DrawingService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/drawings")
public class DrawingController {

    private final DrawingService drawingService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DrawingController(DrawingService drawingService) {
        this.drawingService = drawingService;
    }

    @GetMapping
    public String myDrawings(HttpSession session, Model model) {
        model.addAttribute("drawings", drawingService.findMine(currentUser(session)));
        return "drawings";
    }

    @GetMapping("/trash")
    public String trash(HttpSession session, Model model) {
        model.addAttribute("drawings", drawingService.findTrash(currentUser(session)));
        return "trash";
    }

    @GetMapping("/gallery")
    public String gallery(HttpSession session, Model model) {
        model.addAttribute("entries", drawingService.findGallery(currentUser(session)));
        return "gallery";
    }

    @GetMapping("/new")
    public String newDrawing(Model model) {
        model.addAttribute("mode", "new");
        model.addAttribute("isOwner", false);
        model.addAttribute("versionsJson", "[]");
        return "editor";
    }

    @GetMapping("/{id}")
    public String openDrawing(@PathVariable long id, HttpSession session, Model model) {
        Drawing drawing = drawingService.getById(id, currentUser(session));
        boolean owner = drawingService.isOwner(drawing, currentUser(session));

        model.addAttribute("drawing", drawing);
        model.addAttribute("authorName", drawingService.getAuthorName(drawing.getOwnerId()));
        model.addAttribute("isOwner", owner);
        model.addAttribute("isPublic", drawing.isPublic());
        model.addAttribute("mode", drawingService.canEdit(drawing, currentUser(session)) ? "edit" : "view");
        model.addAttribute("versionsJson", versionHistoryJson(
                drawingService.findVersions(id, currentUser(session))));
        return "editor";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute DrawingForm form,
                         BindingResult bindingResult,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", errorText(bindingResult));
            return "redirect:/drawings/new";
        }

        Drawing drawing = drawingService.create(currentUser(session), form);
        redirectAttributes.addFlashAttribute("message", "Dibujo enviado correctamente.");
        redirectAttributes.addFlashAttribute("createdId", drawing.getId());
        return "redirect:/drawings/new";
    }

    @PostMapping(value = "/autosave", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseBody
    public ResponseEntity<?> autoSave(@RequestParam(required = false) Long drawingId,
                                      @Valid @ModelAttribute DrawingForm form,
                                      BindingResult bindingResult,
                                      HttpSession session) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest()
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(errorText(bindingResult));
        }

        try {
            Drawing drawing = drawingService.autoSave(drawingId, currentUser(session), form);
            return ResponseEntity.ok(new AutoSaveResponse(
                    drawing.getId(),
                    drawing.getName(),
                    drawing.getVersionActual(),
                    drawing.getUpdatedAt().toString()
            ));
        } catch (DrawingAccessDeniedException e) {
            return ResponseEntity.status(403)
                    .contentType(MediaType.TEXT_PLAIN)
                    .body("No tienes permiso para editar este dibujo.");
        } catch (DrawingNotFoundException e) {
            return ResponseEntity.status(404)
                    .contentType(MediaType.TEXT_PLAIN)
                    .body("El dibujo no existe o ya no está disponible.");
        }
    }

    @PostMapping(value = "/{id}/versions/restore", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseBody
    public ResponseEntity<?> restoreVersion(@PathVariable long id,
                                            @RequestParam int version,
                                            HttpSession session) {
        try {
            Drawing drawing = drawingService.restoreVersion(id, version, currentUser(session));
            return ResponseEntity.ok(new RestoredVersionResponse(
                    drawing.getId(),
                    drawing.getName(),
                    drawing.getWidth(),
                    drawing.getHeight(),
                    drawing.getObjectCount(),
                    drawing.getJson(),
                    drawing.getVersionActual(),
                    drawing.getUpdatedAt().toString()
            ));
        } catch (DrawingAccessDeniedException e) {
            return ResponseEntity.status(403)
                    .contentType(MediaType.TEXT_PLAIN)
                    .body("No tienes permiso para restaurar versiones de este dibujo.");
        } catch (DrawingNotFoundException e) {
            return ResponseEntity.status(404)
                    .contentType(MediaType.TEXT_PLAIN)
                    .body("La versión no existe o el dibujo ya no está disponible.");
        }
    }

    @PostMapping("/{id}")
    public String update(@PathVariable long id,
                         @Valid @ModelAttribute DrawingForm form,
                         BindingResult bindingResult,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", errorText(bindingResult));
            return "redirect:/drawings/" + id;
        }

        drawingService.update(id, currentUser(session), form);
        redirectAttributes.addFlashAttribute("message", "Dibujo actualizado correctamente.");
        return "redirect:/drawings/" + id;
    }

    @PostMapping("/{id}/copy")
    public String copy(@PathVariable long id,
                       @Valid @ModelAttribute DrawingForm form,
                       BindingResult bindingResult,
                       HttpSession session,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", errorText(bindingResult));
            return "redirect:/drawings/" + id;
        }

        drawingService.getById(id, currentUser(session));
        Drawing copy = drawingService.create(currentUser(session), form);
        redirectAttributes.addFlashAttribute("message", "Copia enviada correctamente.");
        redirectAttributes.addFlashAttribute("createdId", copy.getId());
        return "redirect:/drawings/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable long id,
                         @RequestParam(defaultValue = "mine") String from,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {

        try {
            drawingService.delete(id, currentUser(session));
        } catch (DrawingAccessDeniedException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "No tienes permiso para borrar este dibujo."
            );
            return "gallery".equals(from) ? "redirect:/drawings/gallery" : "redirect:/drawings";
        }

        redirectAttributes.addFlashAttribute("message", "Dibujo borrado correctamente.");
        return "gallery".equals(from) ? "redirect:/drawings/gallery" : "redirect:/drawings";
    }

    @PostMapping("/{id}/permanent-delete")
    public String permanentlyDelete(@PathVariable long id,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        try {
            drawingService.permanentlyDelete(id, currentUser(session));
        } catch (DrawingNotFoundException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "El dibujo no está en tu papelera o ya no existe."
            );
            return "redirect:/drawings/trash";
        }

        redirectAttributes.addFlashAttribute("message", "Dibujo eliminado definitivamente.");
        return "redirect:/drawings/trash";
    }

    @PostMapping("/{id}/restore-from-trash")
    public String restoreFromTrash(@PathVariable long id,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        try {
            drawingService.restoreFromTrash(id, currentUser(session));
        } catch (DrawingNotFoundException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "El dibujo no está en tu papelera o ya no existe."
            );
            return "redirect:/drawings/trash";
        }

        redirectAttributes.addFlashAttribute("message", "Dibujo recuperado correctamente.");
        return "redirect:/drawings/trash";
    }

    @PostMapping("/{id}/share")
    public String share(@PathVariable long id,
                        @RequestParam String username,
                        @RequestParam String permission,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {

        if (!"read".equals(permission) && !"write".equals(permission)) {
            redirectAttributes.addFlashAttribute("errorMessage", "El permiso debe ser de lectura o escritura.");
            return "redirect:/drawings/" + id;
        }

        boolean shared = drawingService.shareWithUser(
                id,
                currentUser(session),
                username.trim(),
                permission
        );
        redirectAttributes.addFlashAttribute(
                shared ? "message" : "errorMessage",
                shared ? "Permiso actualizado correctamente." : "No existe ese usuario."
        );
        return "redirect:/drawings/" + id;
    }

    @PostMapping("/{id}/visibility")
    public String setVisibility(@PathVariable long id,
                                @RequestParam boolean isPublic,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        drawingService.setPublic(id, currentUser(session), isPublic);
        redirectAttributes.addFlashAttribute(
                "message",
                isPublic ? "El dibujo ahora es público." : "El dibujo ahora es privado."
        );
        return "redirect:/drawings/" + id;
    }

    private String currentUser(HttpSession session) {
        return (String) session.getAttribute(SessionKeys.AUTHENTICATED_USERNAME);
    }

    private String errorText(BindingResult bindingResult) {
        return "No se ha podido enviar el dibujo: " + bindingResult.getAllErrors().get(0).getDefaultMessage();
    }

    private String versionHistoryJson(List<DrawingVersion> versions) {
        List<VersionHistoryEntry> history = versions.stream()
                .map(version -> new VersionHistoryEntry(
                        version.getVersion(),
                        version.getCreatedAt().toString(),
                        version.getJson()))
                .toList();
        try {
            return objectMapper.writeValueAsString(history)
                    .replace("&", "\\u0026")
                    .replace("<", "\\u003c")
                    .replace(">", "\\u003e")
                    .replace("\u2028", "\\u2028")
                    .replace("\u2029", "\\u2029");
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize drawing history.", e);
        }
    }

    public record AutoSaveResponse(long id, String name, int version, String updatedAt) {
    }

    public record RestoredVersionResponse(long id, String name, int width, int height,
                                         int objectCount, String drawingJson,
                                         int version, String updatedAt) {
    }

    public record VersionHistoryEntry(int version, String createdAt, String json) {
    }
}