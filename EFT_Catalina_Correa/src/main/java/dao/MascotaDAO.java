package main.java.dao;

import java.sql.SQLException;
import java.util.List;
import main.java.model.Mascota;

public interface MascotaDAO {
    void insertar(Mascota mascota) throws SQLException;
    List<Mascota> listar() throws SQLException;
    void actualizar(Mascota mascota) throws SQLException;
    void eliminar(int id) throws SQLException;
}
