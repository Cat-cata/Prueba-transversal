package cl.motorsur.dao;

import cl.motorsur.db.Conexion;
import cl.motorsur.model.Propietario;

import java.sql.*;
import java.util.Optional;

public class PropietarioDaoJdbc implements PropietarioDao {

    @Override
    public Optional<Propietario> buscarPorRut(String rut) throws SQLException {
        try (Connection c = Conexion.obtener();
             PreparedStatement ps = c.prepareStatement("SELECT rut, nombre, telefono FROM propietarios WHERE rut = ?")) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                return Optional.of(new Propietario(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono")));
            }
        }
    }

    @Override
    public void insertar(Propietario p) throws SQLException {
        try (Connection c = Conexion.obtener();
             PreparedStatement ps = c.prepareStatement("INSERT INTO propietarios (rut, nombre, telefono) VALUES (?,?,?)")) {
            ps.setString(1, p.getRut());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getTelefono());
            ps.executeUpdate();
        }
    }

    @Override
    public void actualizar(Propietario p) throws SQLException {
        try (Connection c = Conexion.obtener();
             PreparedStatement ps = c.prepareStatement("UPDATE propietarios SET nombre = ?, telefono = ? WHERE rut = ?")) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getTelefono());
            ps.setString(3, p.getRut());
            ps.executeUpdate();
        }
    }
}
