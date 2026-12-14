package cl.motorsur.controller;

import cl.motorsur.model.*;
import cl.motorsur.repository.TallerRepository;
import cl.motorsur.util.Dialogos;
import cl.motorsur.util.ValidacionException;
import cl.motorsur.util.Validador;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.sql.SQLException;
import java.time.Year;
import java.util.LinkedHashMap;
import java.util.Map;

public class FormController {

    private final Window owner;
    private final TallerRepository repo;
    private final Vehiculo existente;
    private final Runnable alGuardar;
    private final Stage stage = new Stage();

    private final ComboBox<TipoVehiculo> tipo = new ComboBox<>(FXCollections.observableArrayList(TipoVehiculo.values()));
    private final ComboBox<EstadoVehiculo> estado = new ComboBox<>(FXCollections.observableArrayList(EstadoVehiculo.values()));
    private final TextField patente = new TextField(), marca = new TextField(), modelo = new TextField(),
            anio = new TextField(), km = new TextField(), rut = new TextField(),
            nombre = new TextField(), telefono = new TextField(),
            puertas = new TextField(), cilindrada = new TextField(),
            capacidad = new TextField(), ejes = new TextField();
    private final ComboBox<String> combustible = new ComboBox<>(FXCollections.observableArrayList(Auto.COMBUSTIBLES));
    private final ComboBox<String> tipoUso = new ComboBox<>(FXCollections.observableArrayList(Motocicleta.TIPOS_USO));

    private final Map<Node, TipoVehiculo> especificos = new LinkedHashMap<>();

    public FormController(Window owner, TallerRepository repo, Vehiculo existente, Runnable alGuardar) {
        this.owner = owner;
        this.repo = repo;
        this.existente = existente;
        this.alGuardar = alGuardar;
    }

    public void mostrar() {
        for (TextField t : new TextField[]{patente, marca, modelo, anio, km, rut, nombre, telefono,
                puertas, cilindrada, capacidad, ejes}) {
            t.setPrefWidth(260);
        }
        combustible.setPrefWidth(260);
        tipoUso.setPrefWidth(260);
        tipo.setPrefWidth(260);
        estado.setPrefWidth(260);
        tipo.setValue(TipoVehiculo.AUTO);
        estado.setValue(EstadoVehiculo.RECIBIDO);
        estado.setDisable(existente == null);

        GridPane g = new GridPane();
        g.setHgap(10);
        g.setVgap(8);
        g.setPadding(new Insets(16));
        int r = 0;
        r = fila(g, r, "Tipo", tipo);
        r = fila(g, r, "Patente", patente);
        r = fila(g, r, "Marca", marca);
        r = fila(g, r, "Modelo", modelo);
        r = fila(g, r, "Año de fabricación", anio);
        r = fila(g, r, "Kilometraje", km);
        r = fila(g, r, "RUT propietario (12345678-9)", rut);
        r = fila(g, r, "Nombre propietario", nombre);
        r = fila(g, r, "Teléfono (9 dígitos)", telefono);
        r = fila(g, r, "Estado", estado);
        r = especifico(g, r, TipoVehiculo.AUTO, "Puertas (2 a 5)", puertas);
        r = especifico(g, r, TipoVehiculo.AUTO, "Combustible", combustible);
        r = especifico(g, r, TipoVehiculo.MOTOCICLETA, "Cilindrada cc (50 a 2000)", cilindrada);
        r = especifico(g, r, TipoVehiculo.MOTOCICLETA, "Tipo de uso", tipoUso);
        r = especifico(g, r, TipoVehiculo.CAMION, "Capacidad en toneladas (0,01 a 45)", capacidad);
        r = especifico(g, r, TipoVehiculo.CAMION, "Ejes (2 a 9)", ejes);

        Button guardar = new Button("Guardar");
        Button cancelar = new Button("Cancelar");
        guardar.setOnAction(e -> guardar());
        cancelar.setOnAction(e -> stage.close());
        HBox botones = new HBox(10, cancelar, guardar);
        botones.setAlignment(Pos.CENTER_RIGHT);
        botones.setPadding(new Insets(0, 16, 16, 16));

        VBox raiz = new VBox(g, botones);
        raiz.getStyleClass().add("raiz");

        if (existente != null) {
            cargarDatos(existente);
            tipo.setDisable(true);
            patente.setDisable(true);
        }

        tipo.valueProperty().addListener((o, a, b) -> actualizarTipo());
        actualizarTipo();

        Scene scene = new Scene(raiz);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        stage.initOwner(owner);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setTitle(existente == null ? "Nuevo vehículo" : "Editar vehículo");
        stage.setScene(scene);
        stage.sizeToScene();
        stage.show();
    }

    private void cargarDatos(Vehiculo v) {
        patente.setText(v.getPatente());
        marca.setText(v.getMarca());
        modelo.setText(v.getModelo());
        anio.setText(String.valueOf(v.getAnio()));
        km.setText(String.valueOf(v.getKilometraje()));
        rut.setText(v.getPropietario().getRut());
        nombre.setText(v.getPropietario().getNombre());
        telefono.setText(v.getPropietario().getTelefono());
        estado.setValue(v.getEstado());
        tipo.setValue(v.getTipo());
        if (v instanceof Auto a) {
            puertas.setText(String.valueOf(a.getPuertas()));
            combustible.setValue(a.getCombustible());
        } else if (v instanceof Motocicleta m) {
            cilindrada.setText(String.valueOf(m.getCilindrada()));
            tipoUso.setValue(m.getTipoUso());
        } else if (v instanceof Camion c) {
            capacidad.setText(String.valueOf(c.getCapacidadToneladas()));
            ejes.setText(String.valueOf(c.getEjes()));
        }
    }

    private int fila(GridPane g, int r, String etiqueta, Node control) {
        g.add(new Label(etiqueta), 0, r);
        g.add(control, 1, r);
        return r + 1;
    }

    private int especifico(GridPane g, int r, TipoVehiculo t, String etiqueta, Node control) {
        Label l = new Label(etiqueta);
        g.add(l, 0, r);
        g.add(control, 1, r);
        especificos.put(l, t);
        especificos.put(control, t);
        return r + 1;
    }

    private void actualizarTipo() {
        TipoVehiculo sel = tipo.getValue();
        especificos.forEach((nodo, t) -> nodo.setDisable(t != sel));
    }

    private void guardar() {
        try {
            TipoVehiculo t = Validador.obligatorio(tipo.getValue(), "el tipo de vehículo");
            String pat = Validador.patente(patente.getText(), t);
            String mar = Validador.texto(marca.getText(), "la marca");
            String mod = Validador.texto(modelo.getText(), "el modelo");
            int an = Validador.entero(anio.getText(), "El año de fabricación", 1980, Year.now().getValue());
            int kilometros = Validador.entero(km.getText(), "El kilometraje", 0, 9_999_999);
            String rutProp = Validador.rut(rut.getText());
            String nomProp = Validador.texto(nombre.getText(), "el nombre del propietario");
            String tel = Validador.telefono(telefono.getText());
            EstadoVehiculo est = Validador.obligatorio(estado.getValue(), "el estado");
            Propietario prop = new Propietario(rutProp, nomProp, tel);

            Vehiculo v;
            switch (t) {
                case AUTO -> v = new Auto(pat, mar, mod, an, kilometros, est, prop,
                        Validador.entero(puertas.getText(), "Las puertas", 2, 5),
                        Validador.opcion(combustible.getValue(), "el combustible", Auto.COMBUSTIBLES));
                case MOTOCICLETA -> v = new Motocicleta(pat, mar, mod, an, kilometros, est, prop,
                        Validador.entero(cilindrada.getText(), "La cilindrada", 50, 2000),
                        Validador.opcion(tipoUso.getValue(), "el tipo de uso", Motocicleta.TIPOS_USO));
                default -> v = new Camion(pat, mar, mod, an, kilometros, est, prop,
                        Validador.decimal(capacidad.getText(), "La capacidad de carga", 0.01, 45),
                        Validador.entero(ejes.getText(), "Los ejes", 2, 9));
            }

            if (existente == null) repo.registrar(v);
            else repo.actualizar(v);

            stage.close();
            alGuardar.run();
        } catch (ValidacionException e) {
            Dialogos.aviso(stage, e.getMessage());
        } catch (SQLException e) {
            Dialogos.error(stage, "No se pudo guardar el vehículo", e);
        }
    }
}
