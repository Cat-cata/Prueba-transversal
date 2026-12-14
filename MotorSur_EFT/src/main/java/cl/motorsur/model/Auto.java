package cl.motorsur.model;

import java.util.List;

public class Auto extends Vehiculo {
    public static final double COSTO_BASE = 45000;
    public static final List<String> COMBUSTIBLES = List.of("Bencina", "Diésel", "Eléctrico");

    private final int puertas;
    private final String combustible;

    public Auto(String patente, String marca, String modelo, int anio, int kilometraje,
                EstadoVehiculo estado, Propietario propietario, int puertas, String combustible) {
        super(patente, marca, modelo, anio, kilometraje, estado, propietario);
        this.puertas = puertas;
        this.combustible = combustible;
    }

    public int getPuertas() { return puertas; }
    public String getCombustible() { return combustible; }

    @Override
    public TipoVehiculo getTipo() { return TipoVehiculo.AUTO; }

    @Override
    public double calcularCostoMantencion() {
        double costo = COSTO_BASE;
        if ("Diésel".equals(combustible)) costo += 12000;
        else if ("Eléctrico".equals(combustible)) costo -= 10000;
        return costo;
    }
}
