package cl.motorsur.repository;

import cl.motorsur.dao.*;
import cl.motorsur.model.*;
import cl.motorsur.util.ValidacionException;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class TallerRepository {

    public static final int MAX_VEHICULOS_POR_PROPIETARIO = 3;

    private static final Map<TipoVehiculo, Integer> CAPACIDAD = Map.of(
            TipoVehiculo.AUTO, 10,
            TipoVehiculo.MOTOCICLETA, 6,
            TipoVehiculo.CAMION, 3);

    private final VehiculoDao vehiculos;
    private final PropietarioDao propietarios;

    public TallerRepository() {
        this(new VehiculoDaoJdbc(), new PropietarioDaoJdbc());
    }

    public TallerRepository(VehiculoDao vehiculos, PropietarioDao propietarios) {
        this.vehiculos = vehiculos;
        this.propietarios = propietarios;
    }

    public List<Vehiculo> listar() throws SQLException {
        return vehiculos.listar();
    }

    public void registrar(Vehiculo v) throws ValidacionException, SQLException {
        if (vehiculos.buscarPorPatente(v.getPatente()).isPresent()) {
            throw new ValidacionException("La patente " + v.getPatente() + " ya está registrada.");
        }
        validarR2(v.getPropietario().getRut());
        if (v.getEstado() != EstadoVehiculo.ENTREGADO) validarR3(v.getTipo());

        guardarPropietario(v.getPropietario(), false);
        vehiculos.insertar(v);
    }

    public void actualizar(Vehiculo v) throws ValidacionException, SQLException {
        Vehiculo actual = vehiculos.buscarPorPatente(v.getPatente())
                .orElseThrow(() -> new ValidacionException("El vehículo ya no existe en la base de datos."));

        if (!actual.getPropietario().getRut().equals(v.getPropietario().getRut())) {
            validarR2(v.getPropietario().getRut());
        }
        if (actual.getEstado() == EstadoVehiculo.ENTREGADO && v.getEstado() != EstadoVehiculo.ENTREGADO) {
            validarR3(v.getTipo());
        }

        guardarPropietario(v.getPropietario(), true);
        vehiculos.actualizar(v);
    }

    public void eliminar(String patente) throws SQLException {
        vehiculos.eliminar(patente);
    }

    private void validarR2(String rut) throws ValidacionException, SQLException {
        if (vehiculos.contarPorPropietario(rut) >= MAX_VEHICULOS_POR_PROPIETARIO) {
            throw new ValidacionException("El propietario ya tiene el máximo de "
                    + MAX_VEHICULOS_POR_PROPIETARIO + " vehículos permitido.");
        }
    }

    private void validarR3(TipoVehiculo tipo) throws ValidacionException, SQLException {
        int max = CAPACIDAD.get(tipo);
        if (vehiculos.contarActivosPorTipo(tipo) >= max) {
            throw new ValidacionException("Capacidad alcanzada para " + tipo.getEtiqueta()
                    + ": máximo " + max + " sin entregar. Entrega alguno antes de registrar otro.");
        }
    }

    private void guardarPropietario(Propietario p, boolean actualizarSiExiste) throws SQLException {
        Optional<Propietario> existente = propietarios.buscarPorRut(p.getRut());
        if (existente.isEmpty()) propietarios.insertar(p);
        else if (actualizarSiExiste) propietarios.actualizar(p);
    }
}
