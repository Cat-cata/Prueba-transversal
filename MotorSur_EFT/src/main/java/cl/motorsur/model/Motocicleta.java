package cl.motorsur.model;

import java.util.List;

public class Motocicleta extends Vehiculo {
    public static final double COSTO_BASE = 28000;
    public static final List<String> TIPOS_USO = List.of("Urbana", "Deportiva", "Todoterreno");

    private final int cilindrada;
    private final String tipoUso;

    public Motocicleta(String patente, String marca, String modelo, int anio, int kilometraje,
                       EstadoVehiculo estado, Propietario propietario, int cilindrada, String tipoUso) {
        super(patente, marca, modelo, anio, kilometraje, estado, propietario);
        this.cilindrada = cilindrada;
        this.tipoUso = tipoUso;
    }

    public int getCilindrada() { return cilindrada; }
    public String getTipoUso() { return tipoUso; }

    @Override
    public TipoVehiculo getTipo() { return TipoVehiculo.MOTOCICLETA; }

    @Override
    public double calcularCostoMantencion() {
        double costo = COSTO_BASE;
        if (cilindrada > 250) costo += 7000;
        return costo;
    }
}
