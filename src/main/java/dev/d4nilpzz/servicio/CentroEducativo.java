package dev.d4nilpzz.servicio;

import dev.d4nilpzz.dao.*;
import dev.d4nilpzz.modelo.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class CentroEducativo {
    private final DepartamentoDAO depDao;
    private final ProfesorDAO profDao;
    private final EspacioDAO espDao;
    private final ReservaDAO resDao;

    public CentroEducativo() {
        this(new DepartamentoDAOJDBC(), new ProfesorDAOJDBC(), new EspacioDAOJDBC(), new ReservaDAOJDBC());
    }

    public CentroEducativo(DepartamentoDAO depDao, ProfesorDAO profDao, EspacioDAO espDao, ReservaDAO resDao) {
        this.depDao = depDao;
        this.profDao = profDao;
        this.espDao = espDao;
        this.resDao = resDao;
    }

    @FunctionalInterface
    private interface Op<T> {
        T run() throws SQLException;
    }

    @FunctionalInterface
    private interface VoidOp {
        void run() throws SQLException;
    }

    private <T> T db(Op<T> op) throws CentroException {
        try {
            return op.run();
        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
            throw new CentroException(traducir(e), e);
        }
    }

    private void dbv(VoidOp op) throws CentroException {
        db(() -> {
            op.run();
            return null;
        });
    }

    private String traducir(SQLException e) {
        String st = e.getSQLState() == null ? "" : e.getSQLState();
        if (st.startsWith("08")) return "Sin conexion con la BD";
        if (e.getErrorCode() == 1062) return "Valor duplicado";
        if (e.getErrorCode() == 1451) return "Tiene datos relacionados";
        if (e.getErrorCode() == 1452) return "Referencia no valida";
        return "Error en la BD";
    }

    public void comprobarConexion() throws CentroException {
        dbv(ConexionBD::probar);
    }

    private void requerido(String v, String campo) throws CentroException {
        if (v == null || v.isBlank()) throw new CentroException(campo + " obligatorio");
    }

    public List<Departamento> getDepartamentos() throws CentroException {
        return db(depDao::listar);
    }

    public void altaDepartamento(Departamento d) throws CentroException {
        requerido(d.getNombre(), "Nombre");
        if (d.getIdDepartamento() > 0 && db(() -> depDao.buscar(d.getIdDepartamento())) != null)
            throw new CentroException("ID ya existe");
        dbv(() -> depDao.insertar(d));
    }

    public void modificarDepartamento(Departamento d) throws CentroException {
        requerido(d.getNombre(), "Nombre");
        if (db(() -> depDao.buscar(d.getIdDepartamento())) == null)
            throw new CentroException("Departamento no existe");
        dbv(() -> depDao.actualizar(d));
    }

    public void bajaDepartamento(int id) throws CentroException {
        if (db(() -> depDao.buscar(id)) == null) throw new CentroException("Departamento no existe");
        if (!db(() -> profDao.listarPorDepartamento(id)).isEmpty())
            throw new CentroException("Departamento con profesores");
        dbv(() -> depDao.eliminar(id));
    }

    public List<Profesor> getProfesores() throws CentroException {
        return db(profDao::listar);
    }

    public List<Profesor> getProfesoresDepartamento(int idDep) throws CentroException {
        return db(() -> profDao.listarPorDepartamento(idDep));
    }

    private void validarProfesor(Profesor p) throws CentroException {
        requerido(p.getNombre(), "Nombre");
        requerido(p.getApellidos(), "Apellidos");
        requerido(p.getEmail(), "Email");
        if (!p.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))
            throw new CentroException("Email no valido");
        if (p.getDepartamento() == null || db(() -> depDao.buscar(p.getDepartamento().getIdDepartamento())) == null)
            throw new CentroException("Departamento no existe");
    }

    public void altaProfesor(Profesor p) throws CentroException {
        validarProfesor(p);
        if (p.getIdProfesor() > 0 && db(() -> profDao.buscar(p.getIdProfesor())) != null)
            throw new CentroException("ID ya existe");
        dbv(() -> profDao.insertar(p));
    }

    public void modificarProfesor(Profesor p) throws CentroException {
        validarProfesor(p);
        if (db(() -> profDao.buscar(p.getIdProfesor())) == null) throw new CentroException("Profesor no existe");
        dbv(() -> profDao.actualizar(p));
    }

    public void bajaProfesor(int id) throws CentroException {
        if (db(() -> profDao.buscar(id)) == null) throw new CentroException("Profesor no existe");
        if (!db(() -> resDao.listarPorProfesor(id)).isEmpty())
            throw new CentroException("Profesor con reservas");
        dbv(() -> profDao.eliminar(id));
    }

    public List<Espacio> getEspacios() throws CentroException {
        return db(espDao::listar);
    }

    private void validarEspacio(Espacio e) throws CentroException {
        requerido(e.getNombre(), "Nombre");
        requerido(e.getTipo(), "Tipo");
        requerido(e.getUbicacion(), "Ubicacion");
        if (e.getCapacidad() <= 0) throw new CentroException("Capacidad no valida");
    }

    public void altaEspacio(Espacio e) throws CentroException {
        validarEspacio(e);
        if (e.getIdEspacio() > 0 && db(() -> espDao.buscar(e.getIdEspacio())) != null)
            throw new CentroException("ID ya existe");
        dbv(() -> espDao.insertar(e));
    }

    public void modificarEspacio(Espacio e) throws CentroException {
        validarEspacio(e);
        if (db(() -> espDao.buscar(e.getIdEspacio())) == null) throw new CentroException("Espacio no existe");
        dbv(() -> espDao.actualizar(e));
    }

    public void modificarDisponibilidadEspacio(int id, boolean disp) throws CentroException {
        if (db(() -> espDao.buscar(id)) == null) throw new CentroException("Espacio no existe");
        dbv(() -> espDao.cambiarDisponibilidad(id, disp));
    }

    public void bajaEspacio(int id) throws CentroException {
        if (db(() -> espDao.buscar(id)) == null) throw new CentroException("Espacio no existe");
        if (!db(() -> resDao.listarPorEspacio(id)).isEmpty())
            throw new CentroException("Espacio con reservas");
        dbv(() -> espDao.eliminar(id));
    }

    public List<Reserva> getReservas() throws CentroException {
        return db(resDao::listar);
    }

    public List<Reserva> getReservasProfesor(int idProf) throws CentroException {
        return db(() -> resDao.listarPorProfesor(idProf));
    }

    public List<Reserva> getReservasEspacio(int idEsp) throws CentroException {
        return db(() -> resDao.listarPorEspacio(idEsp));
    }

    public int contarReservasProfesor(int idProf) throws CentroException {
        return db(() -> resDao.contarActivasProfesor(idProf));
    }

    public void crearReserva(Reserva r) throws CentroException {
        if (r.getFecha() == null || r.getHoraInicio() == null || r.getHoraFin() == null)
            throw new CentroException("Fecha y horas obligatorias");
        requerido(r.getMotivo(), "Motivo");
        if (r.getProfesor() == null || r.getEspacio() == null)
            throw new CentroException("Falta profesor o espacio");
        if (r.getIdReserva() > 0 && db(() -> resDao.buscar(r.getIdReserva())) != null)
            throw new CentroException("ID ya existe");

        Profesor p = db(() -> profDao.buscar(r.getProfesor().getIdProfesor()));
        if (p == null) throw new CentroException("Profesor no existe");
        Espacio e = db(() -> espDao.buscar(r.getEspacio().getIdEspacio()));
        if (e == null) throw new CentroException("Espacio no existe");

        if (!e.isDisponible())
            throw new CentroException("Espacio no disponible");
        if (!r.getHoraFin().isAfter(r.getHoraInicio()))
            throw new CentroException("Hora fin anterior a inicio");
        if (r.getNumeroAsistentes() <= 0)
            throw new CentroException("Asistentes no validos");
        if (r.getNumeroAsistentes() > e.getCapacidad())
            throw new CentroException("Supera la capacidad");

        LocalDate f = r.getFecha();
        LocalTime ini = r.getHoraInicio(), fin = r.getHoraFin();
        for (Reserva x : db(() -> resDao.listarPorEspacioYFecha(e.getIdEspacio(), f))) {
            if (x.getEstado() != EstadoReserva.CANCELADA && x.solapa(ini, fin))
                throw new CentroException("Espacio ocupado en ese horario");
        }
        for (Reserva x : db(() -> resDao.listarPorProfesorYFecha(p.getIdProfesor(), f))) {
            if (x.getEstado() != EstadoReserva.CANCELADA && x.solapa(ini, fin))
                throw new CentroException("Profesor ocupado en ese horario");
        }
        if (r.getEstado() == null || r.getEstado() == EstadoReserva.CANCELADA) r.setEstado(EstadoReserva.PENDIENTE);
        dbv(() -> resDao.insertar(r));
    }

    public void confirmarReserva(int id) throws CentroException {
        Reserva r = db(() -> resDao.buscar(id));
        if (r == null) throw new CentroException("Reserva no existe");
        if (r.getEstado() != EstadoReserva.PENDIENTE)
            throw new CentroException("No esta pendiente");
        dbv(() -> resDao.cambiarEstado(id, EstadoReserva.CONFIRMADA));
    }

    public void cancelarReserva(int id) throws CentroException {
        Reserva r = db(() -> resDao.buscar(id));
        if (r == null) throw new CentroException("Reserva no existe");
        if (r.getEstado() == EstadoReserva.CANCELADA) throw new CentroException("Ya cancelada");
        dbv(() -> resDao.cambiarEstado(id, EstadoReserva.CANCELADA));
    }
}
