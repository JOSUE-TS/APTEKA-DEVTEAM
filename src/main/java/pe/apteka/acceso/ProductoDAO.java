package pe.apteka.acceso;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;


public interface ProductoDAO extends AccesoDatos<ProductoDTO, Long> {
    record Imagen(String tipo, byte[] contenido) {}
    List<String> categorias() throws SQLException;
    Optional<Imagen> imagen(long id) throws SQLException;
    boolean asignarPrecio(long id, java.math.BigDecimal precio) throws SQLException;

    Optional<ProductoDTO> buscarPorCodigo(String codigo) throws SQLException;

    List<ProductoDTO> listarActivos() throws SQLException;
}
