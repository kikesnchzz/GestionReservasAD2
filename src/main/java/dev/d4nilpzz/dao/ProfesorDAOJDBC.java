package dev.d4nilpzz.dao;

import dev.d4nilpzz.modelo.Departamento;
import dev.d4nilpzz.modelo.Profesor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProfesorDAOJDBC implements ProfesorDAO {
    private static final String SELECT =
            "SELECT p.id_profesor, p.nombre, p.apellidos, p.email, d.id_departamento, d.nombre AS nombre_dep " +
            "FROM profesores p INNER JOIN departamentos d ON p.id_departamento = d.id_departamento ";

    @Override
    public List<Profesor> listar() throws SQLException {
        return query(SELECT + "ORDER BY p.id_profesor", -1);
    }

    @Override
    public List<Profesor> listarPorDepartamento(int idDep) throws SQLException {
        return query(SELECT + "WHERE d.id_departamento = ? ORDER BY p.apellidos", idDep);
    }

    @Override
    public Profesor buscar(int id) throws SQLException {
        List<Profesor> list = query(SELECT + "WHERE p.id_profesor = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public void insertar(Profesor p) throws SQLException {
        String sql = "INSERT INTO profesores (id_profesor, nombre, apellidos, email, id_departamento) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (p.getIdProfesor() > 0) ps.setInt(1, p.getIdProfesor());
            else ps.setNull(1, Types.INTEGER);
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getApellidos());
            ps.setString(4, p.getEmail());
            ps.setInt(5, p.getDepartamento().getIdDepartamento());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) p.setIdProfesor(keys.getInt(1));
            }
        }
    }

    @Override
    public void actualizar(Profesor p) throws SQLException {
        String sql = "UPDATE profesores SET nombre = ?, apellidos = ?, email = ?, id_departamento = ? WHERE id_profesor = ?";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getApellidos());
            ps.setString(3, p.getEmail());
            ps.setInt(4, p.getDepartamento().getIdDepartamento());
            ps.setInt(5, p.getIdProfesor());
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM profesores WHERE id_profesor = ?";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private List<Profesor> query(String sql, int param) throws SQLException {
        List<Profesor> list = new ArrayList<>();
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (param >= 0) ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Departamento d = new Departamento(rs.getInt("id_departamento"), rs.getString("nombre_dep"));
                    list.add(new Profesor(rs.getInt("id_profesor"), rs.getString("nombre"),
                            rs.getString("apellidos"), rs.getString("email"), d));
                }
            }
        }
        return list;
    }
}
