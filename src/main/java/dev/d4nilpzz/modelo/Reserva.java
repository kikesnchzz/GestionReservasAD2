package dev.d4nilpzz.modelo;

import java.time.LocalDate;
import java.time.LocalTime;

public class Reserva {
    private int idReserva;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private Profesor profesor;
    private Espacio espacio;
    private int numeroAsistentes;
    private EstadoReserva estado;
    private String motivo;

    public Reserva(int idReserva, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, Profesor profesor,
                   Espacio espacio, int numeroAsistentes, EstadoReserva estado, String motivo) {
        this.idReserva = idReserva;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.profesor = profesor;
        this.espacio = espacio;
        this.numeroAsistentes = numeroAsistentes;
        this.estado = estado;
        this.motivo = motivo;
    }

    public int getIdReserva() { return idReserva; }
    public void setIdReserva(int idReserva) { this.idReserva = idReserva; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
    public void setHoraFin(LocalTime horaFin) { this.horaFin = horaFin; }
    public Profesor getProfesor() { return profesor; }
    public void setProfesor(Profesor profesor) { this.profesor = profesor; }
    public Espacio getEspacio() { return espacio; }
    public void setEspacio(Espacio espacio) { this.espacio = espacio; }
    public int getNumeroAsistentes() { return numeroAsistentes; }
    public void setNumeroAsistentes(int numeroAsistentes) { this.numeroAsistentes = numeroAsistentes; }
    public EstadoReserva getEstado() { return estado; }
    public void setEstado(EstadoReserva estado) { this.estado = estado; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public boolean solapa(LocalTime ini, LocalTime fin) {
        return horaInicio.isBefore(fin) && ini.isBefore(horaFin);
    }
}
