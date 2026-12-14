package cl.motorsur.controller;

import cl.motorsur.db.Conexion;
import cl.motorsur.model.*;
import cl.motorsur.repository.TallerRepository;
import cl.motorsur.util.Dialogos;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.text.NumberFormat;
import java.util.Locale;

public class MainController {

    private static final NumberFormat PESOS = NumberFormat.getIntegerInstance(new Locale("es", "CL"));

    private final Stage stage;
    private final TallerRepository repo = new TallerRepository();
    private final ObservableList<Vehiculo> datos = FXCollections.observableArrayList();
    private final FilteredList<Vehiculo> filtrados = new FilteredList<>(datos, v -> true);
    private final TableView<Vehiculo> tabla = new TableView<>(filtrados);
    private final TextField buscador = new TextField();
    private final ComboBox<String> filtroTipo = new ComboBox<>();
    private final Label indicadores = new Label();

    public MainController(Stage stage) {
        this.stage = stage;
    }

    public void mostrar() {
        try {
            Conexion.inicializar();
        } catch (Exception e) {
            Dialogos.error(stage, "No se pudo conectar a la base de datos", e);
            return;
        }

        BorderPane raiz = new BorderPane();
        raiz.getStyleClass().add("raiz");

        Label titulo = new Label("Taller Mecánico MotorSur");
        titulo.getStyleClass().add("titulo");
        VBox cabecera = new VBox(4, titulo, indicadores);
        cabecera.setPadding(new Insets(12));

        buscador.setPromptText("Buscar por patente o propietario...");
        buscador.setPrefWidth(280);
        filtroTipo.getItems().add("Todos");
        for (TipoVehiculo t : TipoVehiculo.values()) filtroTipo.getItems().add(t.getEtiqueta());
        filtroTipo.setValue("Todos");

        Button nuevo = new Button("Nuevo");
        Button editar = new Button("Editar");
        Button eliminar = new Button("Eliminar");
        nuevo.setOnAction(e -> abrirFormulario(null));
        editar.setOnAction(e -> {
            Vehiculo sel = tabla.getSelectionModel().getSelectedItem();
            if (sel == null) Dialogos.aviso(stage, "Selecciona un vehículo para editar.");
            else abrirFormulario(sel);
        });
        eliminar.setOnAction(e -> eliminarSeleccionado());

        HBox barra = new HBox(10, buscador, filtroTipo, nuevo, editar, eliminar);
        barra.setAlignment(Pos.CENTER_LEFT);
        barra.setPadding(new Insets(0, 12, 12, 12));

        configurarTabla();
        buscador.textProperty().addListener((o, a, b) -> aplicarFiltro());
        filtroTipo.valueProperty().addListener((o, a, b) -> aplicarFiltro());

        raiz.setTop(new VBox(cabecera, barra));
        raiz.setCenter(tabla);
        BorderPane.setMargin(tabla, new Insets(0, 12, 12, 12));

        Scene scene = new Scene(raiz, 1000, 620);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        stage.setTitle("MotorSur");
        stage.setScene(scene);
        stage.show();

        cargar();
    }

    private void configurarTabla() {
        TableColumn<Vehiculo, String> colPatente = new TableColumn<>("Patente");
        colPatente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatente()));

        TableColumn<Vehiculo, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo().getEtiqueta()));

        TableColumn<Vehiculo, String> colProp = new TableColumn<>("Propietario");
        colProp.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPropietario().getNombre()));

        TableColumn<Vehiculo, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().toString()));

        TableColumn<Vehiculo, String> colCosto = new TableColumn<>("Costo estimado");
        colCosto.setCellValueFactory(c -> new SimpleStringProperty(
                "$" + PESOS.format(c.getValue().calcularCostoMantencion())));

        tabla.getColumns().addAll(colPatente, colTipo, colProp, colEstado, colCosto);

        tabla.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Vehiculo v, boolean vacio) {
                super.updateItem(v, vacio);
                getStyleClass().removeIf(c -> c.startsWith("estado-"));
                if (v != null && !vacio) {
                    getStyleClass().add("estado-" + v.getEstado().name().toLowerCase().replace('_', '-'));
                }
            }
        });
    }

    private void aplicarFiltro() {
        String texto = buscador.getText() == null ? "" : buscador.getText().trim().toLowerCase();
        String tipo = filtroTipo.getValue();
        filtrados.setPredicate(v -> {
            boolean coincideTipo = "Todos".equals(tipo) || v.getTipo().getEtiqueta().equals(tipo);
            boolean coincideTexto = texto.isEmpty()
                    || v.getPatente().toLowerCase().contains(texto)
                    || v.getPropietario().getRut().toLowerCase().contains(texto)
                    || v.getPropietario().getNombre().toLowerCase().contains(texto);
            return coincideTipo && coincideTexto;
        });
    }

    private void cargar() {
        try {
            datos.setAll(repo.listar());
            actualizarIndicadores();
        } catch (Exception e) {
            Dialogos.error(stage, "No se pudieron cargar los vehículos", e);
        }
    }

    private void actualizarIndicadores() {
        double suma = datos.stream().mapToDouble(Vehiculo::calcularCostoMantencion).sum();
        indicadores.setText("Registrados: " + datos.size()
                + "   |   Valor total estimado: $" + PESOS.format(suma));
    }

    private void abrirFormulario(Vehiculo existente) {
        new FormController(stage, repo, existente, this::cargar).mostrar();
    }

    private void eliminarSeleccionado() {
        Vehiculo sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            Dialogos.aviso(stage, "Selecciona un vehículo para eliminar.");
            return;
        }
        if (Dialogos.confirmar(stage, "¿Eliminar el vehículo " + sel.getPatente() + "?")) {
            try {
                repo.eliminar(sel.getPatente());
                cargar();
            } catch (Exception e) {
                Dialogos.error(stage, "No se pudo eliminar el vehículo", e);
            }
        }
    }
}
