package pe.apteka.servicio;

import pe.apteka.acceso.ProductoDAO;
import pe.apteka.acceso.ProductoDTO;
import pe.apteka.modelo.Producto;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

/** Reglas de validación y coordinación del catálogo. */
@Service
public class ProductoServicio {
    private final ProductoDAO productoDAO;
    private final Validator validador;

    public ProductoServicio(ProductoDAO productoDAO, Validator validador) {
        this.productoDAO = productoDAO;
        this.validador = validador;
    }

    public List<String> categorias() throws SQLException { return productoDAO.categorias(); }
    public java.util.Optional<ProductoDAO.Imagen> imagen(long id) throws SQLException { return productoDAO.imagen(id); }
    public boolean asignarPrecio(long id, java.math.BigDecimal precio) throws SQLException {
        if (precio.signum() < 0 || precio.scale() > 2 || precio.precision() - precio.scale() > 8)
            throw new IllegalArgumentException("Ingresa un precio válido con hasta dos decimales.");
        return productoDAO.asignarPrecio(id, precio);
    }

    public List<Producto> listarActivos() throws SQLException {
        return productoDAO.listarActivos().stream().map(this::aModelo).collect(Collectors.toList());
    }

    public java.util.Optional<Producto> buscarActivo(long id) throws SQLException {
        return productoDAO.buscarPorId(id).filter(ProductoDTO::isActivo).map(this::aModelo);
    }

    public void guardar(Producto producto, byte[] imagen, String tipoImagen) throws SQLException {
        if (producto == null) throw new IllegalArgumentException("No se recibieron los datos del producto.");
        normalizar(producto);
        validar(producto);
        if (productoDAO.buscarPorCodigo(producto.getCodigo()).filter(otro -> !otro.getId().equals(producto.getId())).isPresent()) {
            throw new IllegalArgumentException("Ya existe un producto con ese código.");
        }
        try {
            ProductoDTO registro = aDTO(producto);
            registro.setId(producto.getId());
            registro.setImagen(imagen);
            registro.setTipoImagen(tipoImagen);
            productoDAO.guardar(registro);
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException("Ya existe un producto con ese código.");
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException("Ya existe un producto con ese código.");
            }
            throw e;
        }
    }

    public void desactivar(long id) throws SQLException {
        if (!productoDAO.eliminar(id)) throw new IllegalArgumentException("No se encontró el producto seleccionado.");
    }

    private void normalizar(Producto producto) {
        producto.setCodigo(limpiar(producto.getCodigo()));
        if (producto.getCodigo() != null) producto.setCodigo(producto.getCodigo().toUpperCase(java.util.Locale.ROOT));
        producto.setNombre(limpiar(producto.getNombre()));
        producto.setDescripcion(limpiar(producto.getDescripcion()));
        producto.setMarca(limpiar(producto.getMarca()));
        producto.setPresentacion(limpiar(producto.getPresentacion()));
    }

    private String limpiar(String valor) {
        if (valor == null) return null;
        String limpio = valor.trim().replaceAll("\\s+", " ");
        return limpio.isEmpty() ? null : limpio;
    }

    private void validar(Producto producto) {
        java.util.Set<ConstraintViolation<Producto>> errores = validador.validate(producto);
        if (!errores.isEmpty()) throw new IllegalArgumentException(errores.iterator().next().getMessage());
    }

    private ProductoDTO aDTO(Producto origen) {
        ProductoDTO destino = new ProductoDTO();
        destino.setCodigo(origen.getCodigo().trim());
        destino.setNombre(origen.getNombre().trim());
        destino.setDescripcion(origen.getDescripcion());
        destino.setMarca(origen.getMarca());
        destino.setPresentacion(origen.getPresentacion());
        destino.setCategoria(origen.getCategoria());
        destino.setTipoImagen(origen.getTipoImagen());
        destino.setPrecio(origen.getPrecio());
        destino.setStockMinimo(origen.getStockMinimo());
        destino.setActivo(true);
        return destino;
    }

    private Producto aModelo(ProductoDTO origen) {
        Producto destino = new Producto();
        destino.setId(origen.getId());
        destino.setCodigo(origen.getCodigo());
        destino.setNombre(origen.getNombre());
        destino.setDescripcion(origen.getDescripcion());
        destino.setMarca(origen.getMarca());
        destino.setPresentacion(origen.getPresentacion());
        destino.setCategoria(origen.getCategoria());
        destino.setTipoImagen(origen.getTipoImagen());
        destino.setPrecio(origen.getPrecio());
        destino.setStockMinimo(origen.getStockMinimo());
        destino.setActivo(origen.isActivo());
        return destino;
    }
}
