package cl.motorsur.model;

import java.util.Objects;

public class Propietario {
    private final String rut;
    private final String nombre;
    private final String telefono;

    public Propietario(String rut, String nombre, String telefono) {
        this.rut = rut;
        this.nombre = nombre;
        this.telefono = telefono;
    }

    public String getRut() { return rut; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }

    @Override
    public boolean equals(Object o) {
        return o instanceof Propietario p && Objects.equals(rut, p.rut);
    }

    @Override
    public int hashCode() { return Objects.hash(rut); }
}
