package cl.motorsur.dao;

import cl.motorsur.model.Propietario;

import java.sql.SQLException;
import java.util.Optional;

public interface PropietarioDao {
    Optional<Propietario> buscarPorRut(String rut) throws SQLException;
    void insertar(Propietario p) throws SQLException;
    void actualizar(Propietario p) throws SQLException;
}
