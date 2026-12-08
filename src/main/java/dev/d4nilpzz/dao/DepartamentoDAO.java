package dev.d4nilpzz.dao;

import dev.d4nilpzz.modelo.Departamento;

import java.sql.SQLException;
import java.util.List;

public interface DepartamentoDAO {
    List<Departamento> listar() throws SQLException;
    Departamento buscar(int id) throws SQLException;
    void insertar(Departamento d) throws SQLException;
    void actualizar(Departamento d) throws SQLException;
    void eliminar(int id) throws SQLException;
}
