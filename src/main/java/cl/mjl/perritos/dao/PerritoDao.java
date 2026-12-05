package cl.mjl.perritos.dao;

import cl.mjl.perritos.model.Perrito;

import java.util.List;
import java.util.Optional;

public interface PerritoDao {

    enum Filtro { TODOS, EN_ADOPCION, ADOPTADOS }

    /** Read: lista los perritos según el filtro y un texto de búsqueda (nombre o raza). */
    List<Perrito> listar(Filtro filtro, String busqueda);

    Optional<Perrito> buscarPorId(int id);

    boolean existe(int id);

    /** Create */
    void insertar(Perrito perrito);

    /** Update. Devuelve false si el perrito ya no existe. */
    boolean actualizar(Perrito perrito);

    /** Delete. Devuelve false si el perrito ya no existe. */
    boolean eliminar(int id);
}
