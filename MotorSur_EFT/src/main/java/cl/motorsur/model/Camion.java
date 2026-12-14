package cl.motorsur.model;

public class Camion extends Vehiculo {
    public static final double COSTO_BASE = 80000;
    public static final double COSTO_POR_EJE = 15000;

    private final double capacidadToneladas;
    private final int ejes;

    public Camion(String patente, String marca, String modelo, int anio, int kilometraje,
                  EstadoVehiculo estado, Propietario propietario, double capacidadToneladas, int ejes) {
        super(patente, marca, modelo, anio, kilometraje, estado, propietario);
        this.capacidadToneladas = capacidadToneladas;
        this.ejes = ejes;
    }

    public double getCapacidadToneladas() { return capacidadToneladas; }
    public int getEjes() { return ejes; }

    @Override
    public TipoVehiculo getTipo() { return TipoVehiculo.CAMION; }

    @Override
    public double calcularCostoMantencion() {
        return COSTO_BASE + COSTO_POR_EJE * ejes;
    }
}
