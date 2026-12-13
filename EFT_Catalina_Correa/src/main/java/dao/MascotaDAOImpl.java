package main.java.dao;

import com.veterinaria.config.Conexion;
import com.veterinaria.model.Gato;
import com.veterinaria.model.Mascota;
import com.veterinaria.model.Perro;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MascotaDAOImpl implements MascotaDAO {
    @Override public void insertar(Mascota mascota) throws SQLException {
        String sql = "INSERT INTO mascotas(nombre, edad, tipo, propietario_id) VALUES (?, ?, ?, ?)";
        try (Connection cn = Conexion.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, mascota.getNombre()); ps.setInt(2, mascota.getEdad());
            ps.setString(3, mascota.getTipo()); ps.setInt(4, mascota.getPropietarioId()); ps.executeUpdate();
        }
    }

    @Override public List<Mascota> listar() throws SQLException {
        List<Mascota> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, edad, tipo, propietario_id FROM mascotas ORDER BY id";
        try (Connection cn = Conexion.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String tipo = rs.getString("tipo");
                Mascota mascota;
                if ("Perro".equalsIgnoreCase(tipo)) mascota = new Perro(rs.getInt("id"), rs.getString("nombre"), rs.getInt("edad"), rs.getInt("propietario_id"));
                else mascota = new Gato(rs.getInt("id"), rs.getString("nombre"), rs.getInt("edad"), rs.getInt("propietario_id"));
                lista.add(mascota);
            }
        }
        return lista;
    }

    @Override public void actualizar(Mascota mascota) throws SQLException {
        String sql = "UPDATE mascotas SET nombre = ?, edad = ?, tipo = ?, propietario_id = ? WHERE id = ?";
        try (Connection cn = Conexion.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, mascota.getNombre()); ps.setInt(2, mascota.getEdad());
            ps.setString(3, mascota.getTipo()); ps.setInt(4, mascota.getPropietarioId()); ps.setInt(5, mascota.getId()); ps.executeUpdate();
        }
    }

    @Override public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM mascotas WHERE id = ?";
        try (Connection cn = Conexion.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }
}
