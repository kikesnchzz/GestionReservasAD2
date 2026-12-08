package dev.d4nilpzz.vista;

import dev.d4nilpzz.modelo.*;
import dev.d4nilpzz.servicio.CentroEducativo;
import dev.d4nilpzz.servicio.CentroException;
import javafx.application.Application;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class MainFX extends Application {
    private final BorderPane root = new BorderPane();
    private final CentroEducativo centro = new CentroEducativo();

    @FunctionalInterface
    private interface Q<T> {
        T get() throws CentroException;
    }

    @FunctionalInterface
    private interface A {
        void run() throws CentroException;
    }

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        root.setTop(menu());
        root.setCenter(inicio());
        stage.setScene(new Scene(root, 1150, 700));
        stage.setTitle("Gestión de reservas - Centro Educativo (JDBC)");
        stage.show();
        try {
            centro.comprobarConexion();
        } catch (CentroException e) {
            error("Sin conexión", e.getMessage());
        }
    }

    private MenuBar menu() {
        Menu arch = new Menu("Archivo");
        MenuItem ini = new MenuItem("Inicio");
        ini.setOnAction(e -> root.setCenter(inicio()));
        MenuItem exit = new MenuItem("Salir");
        exit.setOnAction(e -> System.exit(0));
        arch.getItems().addAll(ini, exit);

        Menu dep = new Menu("Departamentos");
        dep.getItems().addAll(item("Listar", () -> root.setCenter(pDepartamentos())),
                item("Nuevo", () -> root.setCenter(fDepartamento(null))));

        Menu prof = new Menu("Profesores");
        prof.getItems().addAll(item("Listar", () -> root.setCenter(pProfesores(null))),
                item("Nuevo", () -> root.setCenter(fProfesor(null))));

        Menu esp = new Menu("Espacios");
        esp.getItems().addAll(item("Listar", () -> root.setCenter(pEspacios())),
                item("Nuevo", () -> root.setCenter(fEspacio(null))));

        Menu res = new Menu("Reservas");
        res.getItems().addAll(item("Listar", () -> root.setCenter(pReservas(null, null))),
                item("Nueva reserva", () -> root.setCenter(fReserva())));
        return new MenuBar(arch, dep, prof, esp, res);
    }

    private MenuItem item(String txt, Runnable r) {
        MenuItem m = new MenuItem(txt);
        m.setOnAction(e -> r.run());
        return m;
    }

    private VBox inicio() {
        VBox b = new VBox(12);
        b.setPadding(new Insets(30));
        Label t = new Label("GESTIÓN DE RESERVAS");
        t.setStyle("-fx-font-size:28px;-fx-font-weight:bold;");
        Label s = new Label("Fuente de datos: MariaDB mediante JDBC");
        s.setStyle("-fx-font-size:16px;");
        b.getChildren().addAll(t, s, new Label("Utilice el menú para gestionar departamentos, profesores, espacios y reservas."));
        return b;
    }

    private VBox pDepartamentos() {
        TableView<Departamento> tv = new TableView<>();
        tv.getColumns().add(colN("ID", Departamento::getIdDepartamento));
        tv.getColumns().add(col("Nombre", Departamento::getNombre));
        fill(tv, centro::getDepartamentos);

        Button add = new Button("Nuevo");
        add.setOnAction(e -> root.setCenter(fDepartamento(null)));
        Button edit = new Button("Modificar");
        edit.setOnAction(e -> sel(tv, "departamento", d -> root.setCenter(fDepartamento(d))));
        Button del = new Button("Eliminar");
        del.setOnAction(e -> sel(tv, "departamento", d -> {
            if (confirm("¿Eliminar el departamento '" + d.getNombre() + "'?"))
                act(() -> centro.bajaDepartamento(d.getIdDepartamento()), "Departamento eliminado",
                        () -> fill(tv, centro::getDepartamentos));
        }));
        Button profs = new Button("Ver profesores");
        profs.setOnAction(e -> sel(tv, "departamento", d -> root.setCenter(pProfesores(d))));
        return box("DEPARTAMENTOS", null, tv, add, edit, del, profs);
    }

    private VBox fDepartamento(Departamento d) {
        TextField id = field("Vacío = automático"), name = field("Nombre");
        if (d != null) {
            id.setText(String.valueOf(d.getIdDepartamento()));
            id.setDisable(true);
            name.setText(d.getNombre());
        }
        Button save = new Button("Guardar");
        save.setOnAction(e -> {
            Integer n = optInt(id, "ID");
            if (n == null) return;
            Departamento x = new Departamento(n, name.getText().trim());
            if (d == null) act(() -> centro.altaDepartamento(x), "Departamento creado", () -> root.setCenter(pDepartamentos()));
            else act(() -> centro.modificarDepartamento(x), "Departamento modificado", () -> root.setCenter(pDepartamentos()));
        });
        return form(d == null ? "NUEVO DEPARTAMENTO" : "MODIFICAR DEPARTAMENTO", save, "ID", id, "Nombre", name);
    }

    private VBox pProfesores(Departamento filter) {
        TableView<Profesor> tv = new TableView<>();
        tv.getColumns().add(colN("ID", Profesor::getIdProfesor));
        tv.getColumns().add(col("Nombre", Profesor::getNombre));
        tv.getColumns().add(col("Apellidos", Profesor::getApellidos));
        tv.getColumns().add(col("Email", Profesor::getEmail));
        tv.getColumns().add(col("Departamento", p -> p.getDepartamento().getNombre()));

        ComboBox<Departamento> cb = new ComboBox<>();
        cb.setPromptText("Todos los departamentos");
        List<Departamento> deps = load(centro::getDepartamentos);
        cb.getItems().add(null);
        cb.getItems().addAll(deps);
        Runnable reload = () -> {
            Departamento d = cb.getValue();
            if (d == null) fill(tv, centro::getProfesores);
            else fill(tv, () -> centro.getProfesoresDepartamento(d.getIdDepartamento()));
        };
        cb.setOnAction(e -> reload.run());
        if (filter != null) deps.stream().filter(d -> d.getIdDepartamento() == filter.getIdDepartamento())
                .findFirst().ifPresent(cb::setValue);
        reload.run();

        Button add = new Button("Nuevo");
        add.setOnAction(e -> root.setCenter(fProfesor(null)));
        Button edit = new Button("Modificar");
        edit.setOnAction(e -> sel(tv, "profesor", p -> root.setCenter(fProfesor(p))));
        Button del = new Button("Eliminar");
        del.setOnAction(e -> sel(tv, "profesor", p -> {
            if (confirm("¿Eliminar al profesor '" + p.getNombreCompleto() + "'?"))
                act(() -> centro.bajaProfesor(p.getIdProfesor()), "Profesor eliminado", reload);
        }));
        Button res = new Button("Ver reservas");
        res.setOnAction(e -> sel(tv, "profesor", p -> root.setCenter(pReservas(p, null))));
        Button cnt = new Button("Contar reservas activas");
        cnt.setOnAction(e -> sel(tv, "profesor", p -> {
            try {
                int n = centro.contarReservasProfesor(p.getIdProfesor());
                info("Reservas activas: " + n);
            } catch (CentroException ex) {
                error("Error", ex.getMessage());
            }
        }));
        HBox top = new HBox(10, new Label("Filtrar por departamento:"), cb);
        return box("PROFESORES", top, tv, add, edit, del, res, cnt);
    }

    private VBox fProfesor(Profesor p) {
        TextField id = field("Vacío = automático"), name = field("Nombre"), ape = field("Apellidos"), mail = field("Email");
        ComboBox<Departamento> dep = new ComboBox<>(FXCollections.observableArrayList(load(centro::getDepartamentos)));
        dep.setMaxWidth(Double.MAX_VALUE);
        if (p != null) {
            id.setText(String.valueOf(p.getIdProfesor()));
            id.setDisable(true);
            name.setText(p.getNombre());
            ape.setText(p.getApellidos());
            mail.setText(p.getEmail());
            dep.getItems().stream().filter(d -> d.getIdDepartamento() == p.getDepartamento().getIdDepartamento())
                    .findFirst().ifPresent(dep::setValue);
        }
        Button save = new Button("Guardar");
        save.setOnAction(e -> {
            Integer n = optInt(id, "ID");
            if (n == null) return;
            Profesor x = new Profesor(n, name.getText().trim(), ape.getText().trim(), mail.getText().trim(), dep.getValue());
            if (p == null) act(() -> centro.altaProfesor(x), "Profesor creado", () -> root.setCenter(pProfesores(null)));
            else act(() -> centro.modificarProfesor(x), "Profesor modificado", () -> root.setCenter(pProfesores(null)));
        });
        return form(p == null ? "NUEVO PROFESOR" : "MODIFICAR PROFESOR", save,
                "ID", id, "Nombre", name, "Apellidos", ape, "Email", mail, "Departamento", dep);
    }

    private VBox pEspacios() {
        TableView<Espacio> tv = new TableView<>();
        tv.getColumns().add(colN("ID", Espacio::getIdEspacio));
        tv.getColumns().add(col("Nombre", Espacio::getNombre));
        tv.getColumns().add(col("Tipo", Espacio::getTipo));
        tv.getColumns().add(col("Ubicación", Espacio::getUbicacion));
        tv.getColumns().add(colN("Capacidad", Espacio::getCapacidad));
        tv.getColumns().add(col("Equipamiento", Espacio::getEquipamiento));
        tv.getColumns().add(col("Disponible", x -> x.isDisponible() ? "Sí" : "No"));
        fill(tv, centro::getEspacios);

        Button add = new Button("Nuevo");
        add.setOnAction(e -> root.setCenter(fEspacio(null)));
        Button edit = new Button("Modificar");
        edit.setOnAction(e -> sel(tv, "espacio", x -> root.setCenter(fEspacio(x))));
        Button tog = new Button("Cambiar disponibilidad");
        tog.setOnAction(e -> sel(tv, "espacio", x ->
                act(() -> centro.modificarDisponibilidadEspacio(x.getIdEspacio(), !x.isDisponible()), null,
                        () -> fill(tv, centro::getEspacios))));
        Button del = new Button("Eliminar");
        del.setOnAction(e -> sel(tv, "espacio", x -> {
            if (confirm("¿Eliminar el espacio '" + x.getNombre() + "'?"))
                act(() -> centro.bajaEspacio(x.getIdEspacio()), "Espacio eliminado", () -> fill(tv, centro::getEspacios));
        }));
        Button res = new Button("Ver reservas");
        res.setOnAction(e -> sel(tv, "espacio", x -> root.setCenter(pReservas(null, x))));
        return box("ESPACIOS", null, tv, add, edit, tog, del, res);
    }

    private VBox fEspacio(Espacio x) {
        TextField id = field("Vacío = automático"), name = field("Nombre"), type = field("Tipo (AULA, LABORATORIO...)"),
                loc = field("Ubicación"), cap = field("Capacidad");
        TextArea eq = new TextArea();
        eq.setPrefRowCount(3);
        CheckBox av = new CheckBox("Disponible");
        av.setSelected(true);
        if (x != null) {
            id.setText(String.valueOf(x.getIdEspacio()));
            id.setDisable(true);
            name.setText(x.getNombre());
            type.setText(x.getTipo());
            loc.setText(x.getUbicacion());
            cap.setText(String.valueOf(x.getCapacidad()));
            eq.setText(x.getEquipamiento());
            av.setSelected(x.isDisponible());
        }
        Button save = new Button("Guardar");
        save.setOnAction(e -> {
            Integer n = optInt(id, "ID");
            Integer c = reqInt(cap, "Capacidad");
            if (n == null || c == null) return;
            Espacio s = new Espacio(n, name.getText().trim(), type.getText().trim().toUpperCase(), loc.getText().trim(),
                    c, eq.getText().trim(), av.isSelected());
            if (x == null) act(() -> centro.altaEspacio(s), "Espacio creado", () -> root.setCenter(pEspacios()));
            else act(() -> centro.modificarEspacio(s), "Espacio modificado", () -> root.setCenter(pEspacios()));
        });
        return form(x == null ? "NUEVO ESPACIO" : "MODIFICAR ESPACIO", save,
                "ID", id, "Nombre", name, "Tipo", type, "Ubicación", loc, "Capacidad", cap, "Equipamiento", eq, "", av);
    }

    private VBox pReservas(Profesor fp, Espacio fe) {
        TableView<Reserva> tv = new TableView<>();
        tv.getColumns().add(colN("ID", Reserva::getIdReserva));
        tv.getColumns().add(col("Fecha", r -> r.getFecha().toString()));
        tv.getColumns().add(col("Horario", r -> r.getHoraInicio() + " - " + r.getHoraFin()));
        tv.getColumns().add(col("Profesor", r -> r.getProfesor().getNombreCompleto()));
        tv.getColumns().add(col("Espacio", r -> r.getEspacio().getNombre()));
        tv.getColumns().add(colN("Asistentes", Reserva::getNumeroAsistentes));
        tv.getColumns().add(col("Estado", r -> r.getEstado().name()));
        tv.getColumns().add(col("Motivo", Reserva::getMotivo));

        ComboBox<Profesor> cp = new ComboBox<>();
        cp.setPromptText("Todos los profesores");
        cp.getItems().add(null);
        cp.getItems().addAll(load(centro::getProfesores));
        ComboBox<Espacio> ce = new ComboBox<>();
        ce.setPromptText("Todos los espacios");
        ce.getItems().add(null);
        ce.getItems().addAll(load(centro::getEspacios));

        Runnable reload = () -> {
            Profesor p = cp.getValue();
            Espacio s = ce.getValue();
            if (p != null) fill(tv, () -> centro.getReservasProfesor(p.getIdProfesor()));
            else if (s != null) fill(tv, () -> centro.getReservasEspacio(s.getIdEspacio()));
            else fill(tv, centro::getReservas);
        };
        cp.setOnAction(e -> {
            if (cp.getValue() != null) ce.setValue(null);
            reload.run();
        });
        ce.setOnAction(e -> {
            if (ce.getValue() != null) cp.setValue(null);
            reload.run();
        });
        if (fp != null) cp.getItems().stream().filter(p -> p != null && p.getIdProfesor() == fp.getIdProfesor())
                .findFirst().ifPresent(cp::setValue);
        if (fe != null) ce.getItems().stream().filter(s -> s != null && s.getIdEspacio() == fe.getIdEspacio())
                .findFirst().ifPresent(ce::setValue);
        reload.run();

        Button add = new Button("Nueva reserva");
        add.setOnAction(e -> root.setCenter(fReserva()));
        Button ok = new Button("Confirmar");
        ok.setOnAction(e -> sel(tv, "reserva", r ->
                act(() -> centro.confirmarReserva(r.getIdReserva()), "Reserva confirmada", reload)));
        Button cancel = new Button("Cancelar reserva");
        cancel.setOnAction(e -> sel(tv, "reserva", r -> {
            if (confirm("¿Cancelar la reserva " + r.getIdReserva() + "?"))
                act(() -> centro.cancelarReserva(r.getIdReserva()), "Reserva cancelada", reload);
        }));
        HBox top = new HBox(10, new Label("Profesor:"), cp, new Label("Espacio:"), ce);
        return box("RESERVAS", top, tv, add, ok, cancel);
    }

    private VBox fReserva() {
        TextField id = field("Vacío = automático"), ini = field("HH:mm"), end = field("HH:mm"),
                num = field("Número de asistentes"), why = field("Motivo");
        DatePicker date = new DatePicker(LocalDate.now());
        ComboBox<Profesor> prof = new ComboBox<>(FXCollections.observableArrayList(load(centro::getProfesores)));
        ComboBox<Espacio> esp = new ComboBox<>(FXCollections.observableArrayList(load(centro::getEspacios)));
        ComboBox<EstadoReserva> st = new ComboBox<>(FXCollections.observableArrayList(EstadoReserva.PENDIENTE, EstadoReserva.CONFIRMADA));
        st.setValue(EstadoReserva.CONFIRMADA);
        prof.setMaxWidth(Double.MAX_VALUE);
        esp.setMaxWidth(Double.MAX_VALUE);
        Button save = new Button("Crear reserva");
        save.setOnAction(e -> {
            Integer n = optInt(id, "ID");
            Integer a = reqInt(num, "Asistentes");
            LocalTime hi = time(ini, "Hora inicio"), hf = time(end, "Hora fin");
            if (n == null || a == null || hi == null || hf == null) return;
            Reserva r = new Reserva(n, date.getValue(), hi, hf, prof.getValue(), esp.getValue(), a, st.getValue(),
                    why.getText().trim());
            try {
                centro.crearReserva(r);
                info("Reserva creada");
                root.setCenter(pReservas(null, null));
            } catch (CentroException ex) {
                error("Error", ex.getMessage());
            }
        });
        return form("NUEVA RESERVA", save, "ID", id, "Fecha", date, "Profesor", prof, "Espacio", esp,
                "Hora inicio (HH:mm)", ini, "Hora fin (HH:mm)", end, "Asistentes", num, "Motivo", why, "Estado", st);
    }

    private <T> TableColumn<T, String> col(String title, Function<T, String> f) {
        TableColumn<T, String> c = new TableColumn<>(title);
        c.setCellValueFactory(d -> new SimpleStringProperty(f.apply(d.getValue())));
        return c;
    }

    private <T> TableColumn<T, Number> colN(String title, Function<T, Integer> f) {
        TableColumn<T, Number> c = new TableColumn<>(title);
        c.setCellValueFactory(d -> new SimpleIntegerProperty(f.apply(d.getValue())));
        return c;
    }

    private <T> List<T> load(Q<List<T>> q) {
        try {
            return q.get();
        } catch (CentroException e) {
            error("Error", e.getMessage());
            return new ArrayList<>();
        }
    }

    private <T> void fill(TableView<T> tv, Q<List<T>> q) {
        tv.setItems(FXCollections.observableArrayList(load(q)));
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }

    private <T> void sel(TableView<T> tv, String what, java.util.function.Consumer<T> c) {
        T x = tv.getSelectionModel().getSelectedItem();
        if (x == null) {
            error("Aviso", "Selecciona un " + what);
            return;
        }
        c.accept(x);
    }

    private void act(A a, String ok, Runnable after) {
        try {
            a.run();
            if (ok != null) info(ok);
            after.run();
        } catch (CentroException e) {
            error("Error", e.getMessage());
        }
    }

    private VBox box(String title, Node top, TableView<?> tv, Button... btns) {
        VBox b = new VBox(12);
        b.setPadding(new Insets(25));
        Label t = new Label(title);
        t.setStyle("-fx-font-size:22px;-fx-font-weight:bold;");
        b.getChildren().add(t);
        if (top != null) b.getChildren().add(top);
        VBox.setVgrow(tv, Priority.ALWAYS);
        b.getChildren().addAll(tv, new HBox(10, btns));
        return b;
    }

    private VBox form(String title, Button save, Object... pairs) {
        VBox b = new VBox(8);
        b.setPadding(new Insets(30));
        b.setMaxWidth(520);
        Label t = new Label(title);
        t.setStyle("-fx-font-size:22px;-fx-font-weight:bold;");
        b.getChildren().add(t);
        for (int i = 0; i < pairs.length; i += 2) {
            String lbl = (String) pairs[i];
            if (!lbl.isEmpty()) b.getChildren().add(new Label(lbl));
            b.getChildren().add((Node) pairs[i + 1]);
        }
        b.getChildren().add(save);
        ScrollPane sp = new ScrollPane(b);
        sp.setFitToWidth(true);
        return new VBox(sp);
    }

    private TextField field(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        return f;
    }

    private Integer optInt(TextField f, String name) {
        String s = f.getText().trim();
        if (s.isEmpty()) return 0;
        return parse(s, name);
    }

    private Integer reqInt(TextField f, String name) {
        String s = f.getText().trim();
        if (s.isEmpty()) {
            error("Error", name + " obligatorio");
            return null;
        }
        return parse(s, name);
    }

    private Integer parse(String s, String name) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            error("Error", name + " no es un número");
            return null;
        }
    }

    private LocalTime time(TextField f, String name) {
        try {
            return LocalTime.parse(f.getText().trim());
        } catch (DateTimeParseException e) {
            error("Error", name + " debe ser HH:mm");
            return null;
        }
    }

    private boolean confirm(String m) {
        return new Alert(Alert.AlertType.CONFIRMATION, m, ButtonType.YES, ButtonType.NO)
                .showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }

    private void info(String m) {
        new Alert(Alert.AlertType.INFORMATION, m, ButtonType.OK).showAndWait();
    }

    private void error(String title, String m) {
        Alert a = new Alert(Alert.AlertType.ERROR, m == null ? "Error desconocido" : m, ButtonType.OK);
        a.setHeaderText(title);
        a.showAndWait();
    }
}
