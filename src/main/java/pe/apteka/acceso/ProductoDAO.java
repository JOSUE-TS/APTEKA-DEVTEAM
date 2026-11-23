package pe.apteka.acceso;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;


public interface ProductoDAO extends AccesoDatos<ProductoDTO, Long> {
    Optional<ProductoDTO> buscarPorCodigo(String codigo) throws SQLException;

    List<ProductoDTO> listarActivos() throws SQLException;
}
