package cl.motorsur.model;

public enum TipoVehiculo {
    AUTO("Auto"), MOTOCICLETA("Motocicleta"), CAMION("Camión");

    private final String etiqueta;

    TipoVehiculo(String etiqueta) { this.etiqueta = etiqueta; }

    public String getEtiqueta() { return etiqueta; }

    @Override
    public String toString() { return etiqueta; }
}
