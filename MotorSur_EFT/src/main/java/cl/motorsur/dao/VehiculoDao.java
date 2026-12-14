package cl.motorsur.dao;

import cl.motorsur.model.TipoVehiculo;
import cl.motorsur.model.Vehiculo;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface VehiculoDao {
    List<Vehiculo> listar() throws SQLException;
    Optional<Vehiculo> buscarPorPatente(String patente) throws SQLException;
    void insertar(Vehiculo v) throws SQLException;
    void actualizar(Vehiculo v) throws SQLException;
    void eliminar(String patente) throws SQLException;
    int contarPorPropietario(String rut) throws SQLException;
    int contarActivosPorTipo(TipoVehiculo tipo) throws SQLException;
}
