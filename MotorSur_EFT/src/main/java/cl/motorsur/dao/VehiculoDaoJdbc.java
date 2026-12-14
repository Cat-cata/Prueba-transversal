package cl.motorsur.dao;

import cl.motorsur.db.Conexion;
import cl.motorsur.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VehiculoDaoJdbc implements VehiculoDao {

    private static final String SELECT = """
        SELECT v.patente, v.tipo, v.marca, v.modelo, v.anio, v.kilometraje, v.estado,
               v.puertas, v.combustible, v.cilindrada, v.tipo_uso, v.capacidad, v.ejes,
               p.rut, p.nombre, p.telefono
        FROM vehiculos v JOIN propietarios p ON p.rut = v.rut
        """;

    @Override
    public List<Vehiculo> listar() throws SQLException {
        List<Vehiculo> lista = new ArrayList<>();
        try (Connection c = Conexion.obtener();
             PreparedStatement ps = c.prepareStatement(SELECT + " ORDER BY v.patente");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    @Override
    public Optional<Vehiculo> buscarPorPatente(String patente) throws SQLException {
        try (Connection c = Conexion.obtener();
             PreparedStatement ps = c.prepareStatement(SELECT + " WHERE v.patente = ?")) {
            ps.setString(1, patente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public void insertar(Vehiculo v) throws SQLException {
        String sql = "INSERT INTO vehiculos (patente, tipo, marca, modelo, anio, kilometraje, estado, rut, "
                   + "puertas, combustible, cilindrada, tipo_uso, capacidad, ejes) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = Conexion.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, v.getPatente());
            bindCampos(ps, v, 2);
            ps.executeUpdate();
        }
    }

    @Override
    public void actualizar(Vehiculo v) throws SQLException {
        String sql = "UPDATE vehiculos SET tipo=?, marca=?, modelo=?, anio=?, kilometraje=?, estado=?, rut=?, "
                   + "puertas=?, combustible=?, cilindrada=?, tipo_uso=?, capacidad=?, ejes=? WHERE patente=?";
        try (Connection c = Conexion.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            bindCampos(ps, v, 1);
            ps.setString(14, v.getPatente());
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(String patente) throws SQLException {
        try (Connection c = Conexion.obtener();
             PreparedStatement ps = c.prepareStatement("DELETE FROM vehiculos WHERE patente = ?")) {
            ps.setString(1, patente);
            ps.executeUpdate();
        }
    }

    @Override
    public int contarPorPropietario(String rut) throws SQLException {
        try (Connection c = Conexion.obtener();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM vehiculos WHERE rut = ?")) {
            ps.setString(1, rut);
            return contar(ps);
        }
    }

    @Override
    public int contarActivosPorTipo(TipoVehiculo tipo) throws SQLException {
        try (Connection c = Conexion.obtener();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM vehiculos WHERE tipo = ? AND estado <> ?")) {
            ps.setString(1, tipo.name());
            ps.setString(2, EstadoVehiculo.ENTREGADO.name());
            return contar(ps);
        }
    }

    private int contar(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private void bindCampos(PreparedStatement ps, Vehiculo v, int i) throws SQLException {
        ps.setString(i++, v.getTipo().name());
        ps.setString(i++, v.getMarca());
        ps.setString(i++, v.getModelo());
        ps.setInt(i++, v.getAnio());
        ps.setInt(i++, v.getKilometraje());
        ps.setString(i++, v.getEstado().name());
        ps.setString(i++, v.getPropietario().getRut());

        Integer puertas = null, cilindrada = null, ejes = null;
        String combustible = null, tipoUso = null;
        Double capacidad = null;
        if (v instanceof Auto a) {
            puertas = a.getPuertas();
            combustible = a.getCombustible();
        } else if (v instanceof Motocicleta m) {
            cilindrada = m.getCilindrada();
            tipoUso = m.getTipoUso();
        } else if (v instanceof Camion c) {
            capacidad = c.getCapacidadToneladas();
            ejes = c.getEjes();
        }
        ps.setObject(i++, puertas);
        ps.setObject(i++, combustible);
        ps.setObject(i++, cilindrada);
        ps.setObject(i++, tipoUso);
        ps.setObject(i++, capacidad);
        ps.setObject(i, ejes);
    }

    private Vehiculo mapear(ResultSet rs) throws SQLException {
        Propietario p = new Propietario(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));
        String patente = rs.getString("patente");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int anio = rs.getInt("anio");
        int km = rs.getInt("kilometraje");
        EstadoVehiculo estado = EstadoVehiculo.valueOf(rs.getString("estado"));

        switch (TipoVehiculo.valueOf(rs.getString("tipo"))) {
            case AUTO -> {
                return new Auto(patente, marca, modelo, anio, km, estado, p,
                        rs.getInt("puertas"), rs.getString("combustible"));
            }
            case MOTOCICLETA -> {
                return new Motocicleta(patente, marca, modelo, anio, km, estado, p,
                        rs.getInt("cilindrada"), rs.getString("tipo_uso"));
            }
            case CAMION -> {
                return new Camion(patente, marca, modelo, anio, km, estado, p,
                        rs.getDouble("capacidad"), rs.getInt("ejes"));
            }
        }
        throw new SQLException("Tipo de vehículo desconocido en la base de datos");
    }
}
