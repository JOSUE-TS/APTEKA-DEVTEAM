package pe.apteka.acceso;

import javax.sql.DataSource;
import org.springframework.stereotype.Repository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementación JDBC del acceso a datos del catálogo.*/
@Repository
public class ProductoDAOImpl implements ProductoDAO {
    private final DataSource fuenteDatos;

    public ProductoDAOImpl(DataSource fuenteDatos) {
        this.fuenteDatos = fuenteDatos;
    }

    @Override
    public List<ProductoDTO> listar() throws SQLException {
        String consulta = "SELECT * FROM producto ORDER BY nombre";
        try (Connection conexion = fuenteDatos.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(consulta);
             ResultSet resultados = sentencia.executeQuery()) {
            List<ProductoDTO> productos = new ArrayList<>();
            while (resultados.next()) productos.add(mapear(resultados));
            return productos;
        }
    }

    @Override
    public List<ProductoDTO> listarActivos() throws SQLException {
        String consulta = "SELECT * FROM producto WHERE activo = TRUE ORDER BY nombre";
        try (Connection conexion = fuenteDatos.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(consulta);
             ResultSet resultados = sentencia.executeQuery()) {
            List<ProductoDTO> productos = new ArrayList<>();
            while (resultados.next()) productos.add(mapear(resultados));
            return productos;
        }
    }

    @Override
    public Optional<ProductoDTO> buscarPorId(Long id) throws SQLException {
        String consulta = "SELECT * FROM producto WHERE id = ?";
        try (Connection conexion = fuenteDatos.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setLong(1, id);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? Optional.of(mapear(resultado)) : Optional.empty();
            }
        }
    }

    @Override
    public Optional<ProductoDTO> buscarPorCodigo(String codigo) throws SQLException {
        String consulta = "SELECT * FROM producto WHERE codigo = ?";
        try (Connection conexion = fuenteDatos.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setString(1, codigo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? Optional.of(mapear(resultado)) : Optional.empty();
            }
        }
    }

    @Override
    public ProductoDTO guardar(ProductoDTO producto) throws SQLException {
        if (producto.getId() == null) return insertar(producto);
        String consulta = "UPDATE producto SET codigo=?, nombre=?, descripcion=?, marca=?, presentacion=?, precio=?, stock_minimo=?, activo=? WHERE id=?";
        try (Connection conexion = fuenteDatos.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            asignarCampos(sentencia, producto);
            sentencia.setLong(9, producto.getId());
            if (sentencia.executeUpdate() == 0)
                throw new SQLException("No se encontró el producto que se desea actualizar.");
            return producto;
        }
    }

    private ProductoDTO insertar(ProductoDTO producto) throws SQLException {
        String consulta = "INSERT INTO producto (codigo, nombre, descripcion, marca, presentacion, precio, stock_minimo, activo) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexion = fuenteDatos.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(consulta, Statement.RETURN_GENERATED_KEYS)) {
            asignarCampos(sentencia, producto);
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) producto.setId(claves.getLong(1));
            }
            return producto;
        }
    }

    private void asignarCampos(PreparedStatement sentencia, ProductoDTO producto) throws SQLException {
        sentencia.setString(1, producto.getCodigo());
        sentencia.setString(2, producto.getNombre());
        sentencia.setString(3, producto.getDescripcion());
        sentencia.setString(4, producto.getMarca());
        sentencia.setString(5, producto.getPresentacion());
        sentencia.setBigDecimal(6, producto.getPrecio());
        sentencia.setInt(7, producto.getStockMinimo());
        sentencia.setBoolean(8, producto.isActivo());
    }

    @Override
    public boolean eliminar(Long id) throws SQLException {
        // Se conserva el registro para no perder referencias históricas.
        String consulta = "UPDATE producto SET activo = FALSE WHERE id = ?";
        try (Connection conexion = fuenteDatos.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setLong(1, id);
            return sentencia.executeUpdate() > 0;
        }
    }

    private ProductoDTO mapear(ResultSet fila) throws SQLException {
        ProductoDTO producto = new ProductoDTO();
        producto.setId(fila.getLong("id"));
        producto.setCodigo(fila.getString("codigo"));
        producto.setNombre(fila.getString("nombre"));
        producto.setDescripcion(fila.getString("descripcion"));
        producto.setMarca(fila.getString("marca"));
        producto.setPresentacion(fila.getString("presentacion"));
        producto.setPrecio(fila.getBigDecimal("precio"));
        producto.setStockMinimo(fila.getInt("stock_minimo"));
        producto.setActivo(fila.getBoolean("activo"));
        return producto;
    }
}
