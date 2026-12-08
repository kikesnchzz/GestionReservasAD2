package dev.d4nilpzz.dao;

import dev.d4nilpzz.modelo.Departamento;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DepartamentoDAOJDBC implements DepartamentoDAO {

    @Override
    public List<Departamento> listar() throws SQLException {
        String sql = "SELECT id_departamento, nombre FROM departamentos ORDER BY id_departamento";
        List<Departamento> list = new ArrayList<>();
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    @Override
    public Departamento buscar(int id) throws SQLException {
        String sql = "SELECT id_departamento, nombre FROM departamentos WHERE id_departamento = ?";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    @Override
    public void insertar(Departamento d) throws SQLException {
        String sql = "INSERT INTO departamentos (id_departamento, nombre) VALUES (?, ?)";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (d.getIdDepartamento() > 0) ps.setInt(1, d.getIdDepartamento());
            else ps.setNull(1, Types.INTEGER);
            ps.setString(2, d.getNombre());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) d.setIdDepartamento(keys.getInt(1));
            }
        }
    }

    @Override
    public void actualizar(Departamento d) throws SQLException {
        String sql = "UPDATE departamentos SET nombre = ? WHERE id_departamento = ?";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, d.getNombre());
            ps.setInt(2, d.getIdDepartamento());
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM departamentos WHERE id_departamento = ?";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Departamento map(ResultSet rs) throws SQLException {
        return new Departamento(rs.getInt("id_departamento"), rs.getString("nombre"));
    }
}
