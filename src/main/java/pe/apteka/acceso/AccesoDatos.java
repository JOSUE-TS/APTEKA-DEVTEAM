package pe.apteka.acceso;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface AccesoDatos<T, ID> {
    List<T> listar() throws SQLException;
    Optional<T> buscarPorId(ID id) throws SQLException;
    T guardar(T elemento) throws SQLException;
    boolean eliminar(ID id) throws SQLException;
}
