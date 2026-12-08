package dev.d4nilpzz.dao;

import dev.d4nilpzz.modelo.EstadoReserva;
import dev.d4nilpzz.modelo.Reserva;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface ReservaDAO {
    List<Reserva> listar() throws SQLException;
    List<Reserva> listarPorProfesor(int idProf) throws SQLException;
    List<Reserva> listarPorEspacio(int idEsp) throws SQLException;
    List<Reserva> listarPorEspacioYFecha(int idEsp, LocalDate f) throws SQLException;
    List<Reserva> listarPorProfesorYFecha(int idProf, LocalDate f) throws SQLException;
    Reserva buscar(int id) throws SQLException;
    void insertar(Reserva r) throws SQLException;
    void cambiarEstado(int id, EstadoReserva st) throws SQLException;
    int contarActivasProfesor(int idProf) throws SQLException;
}
