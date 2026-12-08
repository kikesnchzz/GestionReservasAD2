package dev.d4nilpzz.dao;

import dev.d4nilpzz.modelo.Profesor;

import java.sql.SQLException;
import java.util.List;

public interface ProfesorDAO {
    List<Profesor> listar() throws SQLException;
    List<Profesor> listarPorDepartamento(int idDep) throws SQLException;
    Profesor buscar(int id) throws SQLException;
    void insertar(Profesor p) throws SQLException;
    void actualizar(Profesor p) throws SQLException;
    void eliminar(int id) throws SQLException;
}
