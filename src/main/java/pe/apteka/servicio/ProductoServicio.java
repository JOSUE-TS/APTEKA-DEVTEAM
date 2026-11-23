package pe.apteka.servicio;

import pe.apteka.acceso.ProductoDAO;
import pe.apteka.acceso.ProductoDTO;
import pe.apteka.modelo.Producto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

/** Reglas de validación y coordinación del catálogo. */
@Service
public class ProductoServicio {
    private final ProductoDAO productoDAO;

    public ProductoServicio(ProductoDAO productoDAO) {
        this.productoDAO = productoDAO;
    }

    public List<Producto> listarActivos() throws SQLException {
        return productoDAO.listarActivos().stream().map(this::aModelo).collect(Collectors.toList());
    }

    public void registrar(Producto producto) throws SQLException {
        validar(producto);
        if (productoDAO.buscarPorCodigo(producto.getCodigo().trim()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un producto con ese código.");
        }
        productoDAO.guardar(aDTO(producto));
    }

    public void desactivar(long id) throws SQLException {
        if (!productoDAO.eliminar(id)) throw new IllegalArgumentException("No se encontró el producto seleccionado.");
    }

    private void validar(Producto producto) {
        if (producto.getCodigo() == null || producto.getCodigo().trim().isEmpty())
            throw new IllegalArgumentException("Ingresa el código del producto.");
        if (producto.getNombre() == null || producto.getNombre().trim().isEmpty())
            throw new IllegalArgumentException("Ingresa el nombre del producto.");
        if (producto.getPrecio() == null || producto.getPrecio().compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("El precio debe ser igual o mayor que cero.");
        if (producto.getStockMinimo() < 0) throw new IllegalArgumentException("El stock mínimo no puede ser negativo.");
    }

    private ProductoDTO aDTO(Producto origen) {
        ProductoDTO destino = new ProductoDTO();
        destino.setCodigo(origen.getCodigo().trim());
        destino.setNombre(origen.getNombre().trim());
        destino.setDescripcion(origen.getDescripcion());
        destino.setMarca(origen.getMarca());
        destino.setPresentacion(origen.getPresentacion());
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
        destino.setPrecio(origen.getPrecio());
        destino.setStockMinimo(origen.getStockMinimo());
        destino.setActivo(origen.isActivo());
        return destino;
    }
}
