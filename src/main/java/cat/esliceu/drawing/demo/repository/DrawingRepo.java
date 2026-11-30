package cat.esliceu.drawing.demo.repository;

import cat.esliceu.drawing.demo.models.Drawing;
import cat.esliceu.drawing.demo.models.DrawingVersion;

import java.util.List;

public interface DrawingRepo {

    /*
        Dibujos : crear un dibujo, encontrar un dibujo,
        encontrar la lista de dibujos de un usuario, modificar el dibujo
    */
    Long create(Drawing drawing);
    Drawing findById(Long id, Long UserId);
    List<Drawing> findByUser(Long userId);
    boolean update(Drawing drawing, Long UserId);

    /*
        Papelera : La papelera es una lista de dibujos en un estado
    */
    List<Drawing> findTrash(Long userId);
    boolean moveToTrash(Long drawingId, Long userId);
    boolean restore(Long drawingId, Long userId);
    boolean deletePermanent(Long drawingId, Long userId);

    /*
        Versiones : Lista de versiones de los dibujos
    */

    List<DrawingVersion> findVersions(Long drawingId, Long userId);
    DrawingVersion findVersion(Long drawingId, int version, Long userId);
    boolean restoreVersion(Long drawingId, int version, Long userId);

    /*
        Compartir : Compartir dibujos
    */

    boolean share(Long drawingId, Long userId, String permission);
    boolean removeSharing(Long drawingId, Long userId);
    List<Drawing> findSharedWithUser(Long userId);
    List<Drawing> findPublic();

    /*
        Copiar
    */
    Long copy(Long drawingId, Long newOwnerId);
}