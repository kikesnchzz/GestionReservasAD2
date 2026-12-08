package dev.d4nilpzz.modelo;

public class Profesor {
    private int idProfesor;
    private String nombre;
    private String apellidos;
    private String email;
    private Departamento departamento;

    public Profesor(int idProfesor, String nombre, String apellidos, String email, Departamento departamento) {
        this.idProfesor = idProfesor;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.email = email;
        this.departamento = departamento;
    }

    public int getIdProfesor() { return idProfesor; }
    public void setIdProfesor(int idProfesor) { this.idProfesor = idProfesor; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Departamento getDepartamento() { return departamento; }
    public void setDepartamento(Departamento departamento) { this.departamento = departamento; }

    public String getNombreCompleto() { return nombre + " " + apellidos; }

    @Override
    public String toString() { return getNombreCompleto(); }
}
