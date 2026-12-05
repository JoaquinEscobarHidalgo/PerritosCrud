package cl.mjl.perritos.dao;

import cl.mjl.perritos.config.Database;
import cl.mjl.perritos.model.Genero;
import cl.mjl.perritos.model.Perrito;
import cl.mjl.perritos.model.Tamano;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementación JDBC del CRUD de perritos sobre PostgreSQL. */
public class PerritoDaoJdbc implements PerritoDao {

    private static final String COLUMNAS = "id, nombre, raza, genero, edad, tamano, adoptado, fecha_ingreso";

    private final Database database;

    public PerritoDaoJdbc(Database database) {
        this.database = database;
    }

    @Override
    public List<Perrito> listar(Filtro filtro, String busqueda) {
        StringBuilder sql = new StringBuilder("SELECT " + COLUMNAS + " FROM perritos WHERE 1=1");
        if (filtro == Filtro.EN_ADOPCION) {
            sql.append(" AND adoptado = FALSE");
        } else if (filtro == Filtro.ADOPTADOS) {
            sql.append(" AND adoptado = TRUE");
        }
        boolean conBusqueda = busqueda != null && !busqueda.isBlank();
        if (conBusqueda) {
            sql.append(" AND (nombre ILIKE ? OR raza ILIKE ?)");
        }
        sql.append(" ORDER BY id");

        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (conBusqueda) {
                String patron = "%" + busqueda.trim() + "%";
                ps.setString(1, patron);
                ps.setString(2, patron);
            }
            List<Perrito> perritos = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    perritos.add(mapear(rs));
                }
            }
            return perritos;
        } catch (SQLException e) {
            throw new DataAccessException("No se pudo obtener la lista de perritos.", e);
        }
    }

    @Override
    public Optional<Perrito> buscarPorId(int id) {
        String sql = "SELECT " + COLUMNAS + " FROM perritos WHERE id = ?";
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("No se pudo buscar el perrito con ID " + id + ".", e);
        }
    }

    @Override
    public boolean existe(int id) {
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM perritos WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("No se pudo verificar el ID " + id + ".", e);
        }
    }

    @Override
    public void insertar(Perrito p) {
        String sql = "INSERT INTO perritos (id, nombre, raza, genero, edad, tamano, adoptado) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getId());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getRaza());
            ps.setString(4, p.getGenero().name());
            ps.setInt(5, p.getEdad());
            ps.setString(6, p.getTamano().name());
            ps.setBoolean(7, p.isAdoptado());
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) { // unique_violation
                throw new DataAccessException("Ya existe un perrito con el ID " + p.getId() + ".", e);
            }
            throw new DataAccessException("No se pudo guardar el perrito.", e);
        }
    }

    @Override
    public boolean actualizar(Perrito p) {
        String sql = "UPDATE perritos SET nombre = ?, raza = ?, genero = ?, edad = ?, tamano = ?, adoptado = ? WHERE id = ?";
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getRaza());
            ps.setString(3, p.getGenero().name());
            ps.setInt(4, p.getEdad());
            ps.setString(5, p.getTamano().name());
            ps.setBoolean(6, p.isAdoptado());
            ps.setInt(7, p.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("No se pudo actualizar el perrito.", e);
        }
    }

    @Override
    public boolean eliminar(int id) {
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM perritos WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("No se pudo eliminar el perrito.", e);
        }
    }

    private Perrito mapear(ResultSet rs) throws SQLException {
        Perrito p = new Perrito(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("raza"),
                Genero.valueOf(rs.getString("genero")),
                rs.getInt("edad"),
                Tamano.valueOf(rs.getString("tamano")),
                rs.getBoolean("adoptado"));
        Timestamp ingreso = rs.getTimestamp("fecha_ingreso");
        if (ingreso != null) {
            p.setFechaIngreso(ingreso.toLocalDateTime());
        }
        return p;
    }
}
