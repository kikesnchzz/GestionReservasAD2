package dev.d4nilpzz.dao;

import dev.d4nilpzz.modelo.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAOJDBC implements ReservaDAO {
    private static final String SELECT =
            "SELECT r.id_reserva, r.fecha, r.hora_inicio, r.hora_fin, r.numero_asistentes, r.estado, r.motivo, " +
            "p.id_profesor, p.nombre AS p_nombre, p.apellidos, p.email, " +
            "d.id_departamento, d.nombre AS d_nombre, " +
            "e.id_espacio, e.nombre AS e_nombre, e.tipo, e.ubicacion, e.capacidad, e.equipamiento, e.disponible " +
            "FROM reservas r " +
            "INNER JOIN profesores p ON r.id_profesor = p.id_profesor " +
            "INNER JOIN departamentos d ON p.id_departamento = d.id_departamento " +
            "INNER JOIN espacios e ON r.id_espacio = e.id_espacio ";
    private static final String ORDER = " ORDER BY r.fecha, r.hora_inicio";

    @Override
    public List<Reserva> listar() throws SQLException {
        return query(SELECT + ORDER);
    }

    @Override
    public List<Reserva> listarPorProfesor(int idProf) throws SQLException {
        return query(SELECT + "WHERE p.id_profesor = ?" + ORDER, idProf);
    }

    @Override
    public List<Reserva> listarPorEspacio(int idEsp) throws SQLException {
        return query(SELECT + "WHERE e.id_espacio = ?" + ORDER, idEsp);
    }

    @Override
    public List<Reserva> listarPorEspacioYFecha(int idEsp, LocalDate f) throws SQLException {
        return query(SELECT + "WHERE e.id_espacio = ? AND r.fecha = ?" + ORDER, idEsp, Date.valueOf(f));
    }

    @Override
    public List<Reserva> listarPorProfesorYFecha(int idProf, LocalDate f) throws SQLException {
        return query(SELECT + "WHERE p.id_profesor = ? AND r.fecha = ?" + ORDER, idProf, Date.valueOf(f));
    }

    @Override
    public Reserva buscar(int id) throws SQLException {
        List<Reserva> list = query(SELECT + "WHERE r.id_reserva = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public void insertar(Reserva r) throws SQLException {
        String sql = "INSERT INTO reservas (id_reserva, fecha, hora_inicio, hora_fin, id_profesor, id_espacio, " +
                "numero_asistentes, estado, motivo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (r.getIdReserva() > 0) ps.setInt(1, r.getIdReserva());
            else ps.setNull(1, Types.INTEGER);
            ps.setDate(2, Date.valueOf(r.getFecha()));
            ps.setTime(3, Time.valueOf(r.getHoraInicio()));
            ps.setTime(4, Time.valueOf(r.getHoraFin()));
            ps.setInt(5, r.getProfesor().getIdProfesor());
            ps.setInt(6, r.getEspacio().getIdEspacio());
            ps.setInt(7, r.getNumeroAsistentes());
            ps.setString(8, r.getEstado().name());
            ps.setString(9, r.getMotivo());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) r.setIdReserva(keys.getInt(1));
            }
        }
    }

    @Override
    public void cambiarEstado(int id, EstadoReserva st) throws SQLException {
        String sql = "UPDATE reservas SET estado = ? WHERE id_reserva = ?";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, st.name());
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    @Override
    public int contarActivasProfesor(int idProf) throws SQLException {
        String sql = "{? = call fn_contar_reservas_profesor(?)}";
        try (Connection c = ConexionBD.getConexion();
             CallableStatement cs = c.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.INTEGER);
            cs.setInt(2, idProf);
            cs.execute();
            return cs.getInt(1);
        }
    }

    private List<Reserva> query(String sql, Object... params) throws SQLException {
        List<Reserva> list = new ArrayList<>();
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    private Reserva map(ResultSet rs) throws SQLException {
        Departamento d = new Departamento(rs.getInt("id_departamento"), rs.getString("d_nombre"));
        Profesor p = new Profesor(rs.getInt("id_profesor"), rs.getString("p_nombre"),
                rs.getString("apellidos"), rs.getString("email"), d);
        Espacio e = new Espacio(rs.getInt("id_espacio"), rs.getString("e_nombre"), rs.getString("tipo"),
                rs.getString("ubicacion"), rs.getInt("capacidad"), rs.getString("equipamiento"),
                rs.getBoolean("disponible"));
        return new Reserva(rs.getInt("id_reserva"), rs.getDate("fecha").toLocalDate(),
                rs.getTime("hora_inicio").toLocalTime(), rs.getTime("hora_fin").toLocalTime(),
                p, e, rs.getInt("numero_asistentes"), EstadoReserva.valueOf(rs.getString("estado")),
                rs.getString("motivo"));
    }
}
