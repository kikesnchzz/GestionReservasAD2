package dev.d4nilpzz.dao;

import dev.d4nilpzz.modelo.Espacio;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EspacioDAOJDBC implements EspacioDAO {
    private static final String SELECT =
            "SELECT id_espacio, nombre, tipo, ubicacion, capacidad, equipamiento, disponible FROM espacios ";

    @Override
    public List<Espacio> listar() throws SQLException {
        List<Espacio> list = new ArrayList<>();
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(SELECT + "ORDER BY id_espacio");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    @Override
    public Espacio buscar(int id) throws SQLException {
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(SELECT + "WHERE id_espacio = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    @Override
    public void insertar(Espacio e) throws SQLException {
        String sql = "INSERT INTO espacios (id_espacio, nombre, tipo, ubicacion, capacidad, equipamiento, disponible) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (e.getIdEspacio() > 0) ps.setInt(1, e.getIdEspacio());
            else ps.setNull(1, Types.INTEGER);
            ps.setString(2, e.getNombre());
            ps.setString(3, e.getTipo());
            ps.setString(4, e.getUbicacion());
            ps.setInt(5, e.getCapacidad());
            ps.setString(6, e.getEquipamiento());
            ps.setBoolean(7, e.isDisponible());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) e.setIdEspacio(keys.getInt(1));
            }
        }
    }

    @Override
    public void actualizar(Espacio e) throws SQLException {
        String sql = "UPDATE espacios SET nombre = ?, tipo = ?, ubicacion = ?, capacidad = ?, equipamiento = ?, disponible = ? " +
                "WHERE id_espacio = ?";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.setString(2, e.getTipo());
            ps.setString(3, e.getUbicacion());
            ps.setInt(4, e.getCapacidad());
            ps.setString(5, e.getEquipamiento());
            ps.setBoolean(6, e.isDisponible());
            ps.setInt(7, e.getIdEspacio());
            ps.executeUpdate();
        }
    }

    @Override
    public void cambiarDisponibilidad(int id, boolean disp) throws SQLException {
        String sql = "UPDATE espacios SET disponible = ? WHERE id_espacio = ?";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBoolean(1, disp);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM espacios WHERE id_espacio = ?";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Espacio map(ResultSet rs) throws SQLException {
        return new Espacio(rs.getInt("id_espacio"), rs.getString("nombre"), rs.getString("tipo"),
                rs.getString("ubicacion"), rs.getInt("capacidad"), rs.getString("equipamiento"),
                rs.getBoolean("disponible"));
    }
}
