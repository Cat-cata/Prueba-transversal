package cl.motorsur.model;

public abstract class Vehiculo implements Mantenible {
    private final String patente;
    private final String marca;
    private final String modelo;
    private final int anio;
    private final int kilometraje;
    private final EstadoVehiculo estado;
    private final Propietario propietario;

    protected Vehiculo(String patente, String marca, String modelo, int anio,
                       int kilometraje, EstadoVehiculo estado, Propietario propietario) {
        this.patente = patente;
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
        this.kilometraje = kilometraje;
        this.estado = estado;
        this.propietario = propietario;
    }

    public abstract TipoVehiculo getTipo();

    public String getPatente() { return patente; }
    public String getMarca() { return marca; }
    public String getModelo() { return modelo; }
    public int getAnio() { return anio; }
    public int getKilometraje() { return kilometraje; }
    public EstadoVehiculo getEstado() { return estado; }
    public Propietario getPropietario() { return propietario; }

    @Override
    public String describirServicio() {
        return getTipo().getEtiqueta() + " " + marca + " " + modelo + " (" + anio + ")";
    }
}
