package dev.d4nilpzz.dao;

import dev.d4nilpzz.modelo.Espacio;

import java.sql.SQLException;
import java.util.List;

public interface EspacioDAO {
    List<Espacio> listar() throws SQLException;
    Espacio buscar(int id) throws SQLException;
    void insertar(Espacio e) throws SQLException;
    void actualizar(Espacio e) throws SQLException;
    void cambiarDisponibilidad(int id, boolean disp) throws SQLException;
    void eliminar(int id) throws SQLException;
}
