package cl.motorsur.model;

public enum EstadoVehiculo {
    RECIBIDO("Recibido"), EN_REPARACION("En reparación"), LISTO("Listo"), ENTREGADO("Entregado");

    private final String etiqueta;

    EstadoVehiculo(String etiqueta) { this.etiqueta = etiqueta; }

    @Override
    public String toString() { return etiqueta; }
}
