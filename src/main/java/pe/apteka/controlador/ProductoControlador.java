package pe.apteka.controlador;

import org.springframework.stereotype.Controller;
import jakarta.validation.Valid;
import org.springframework.dao.DataAccessException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.validation.BindingResult;
import pe.apteka.modelo.Producto;
import pe.apteka.servicio.ProductoServicio;

import java.sql.SQLException;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import javax.imageio.ImageIO;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

@Controller
@RequestMapping("/productos")
public class ProductoControlador {
    private final ProductoServicio productoServicio;

    public ProductoControlador(ProductoServicio productoServicio ) {
        this.productoServicio = productoServicio;
    }

    @ModelAttribute("categorias")
    public List<String> categorias() throws SQLException {
        return productoServicio.categorias();
    }

    @GetMapping("/{id}/imagen")
    public ResponseEntity<byte[]> imagen(@PathVariable long id) throws SQLException {
        return productoServicio.imagen(id)
                .map(foto -> ResponseEntity.ok().contentType(MediaType.parseMediaType(foto.tipo())).body(foto.contenido()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/precio")
    public String precio(@PathVariable long id, @RequestParam BigDecimal precio, RedirectAttributes redireccion) throws SQLException {
        try {
            boolean guardado = productoServicio.asignarPrecio(id, precio);
            redireccion.addFlashAttribute(guardado ? "mensaje" : "error",
                    guardado ? "Precio registrado." : "El producto ya no está pendiente de precio.");
        } catch (IllegalArgumentException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/productos";
    }

    @GetMapping
    public String listar(Model modelo) throws SQLException {
        modelo.addAttribute("productos", productoServicio.listarActivos());
        modelo.addAttribute("producto", new Producto());
        return "productos";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable long id, Model modelo, RedirectAttributes redireccion) throws SQLException {
        var producto = productoServicio.buscarActivo(id);
        if (producto.isEmpty()) {
            redireccion.addFlashAttribute("error", "El producto ya no está disponible.");
            return "redirect:/productos";
        }
        modelo.addAttribute("producto", producto.get());
        modelo.addAttribute("productos", productoServicio.listarActivos());
        return "productos";
    }

    @PostMapping({"/guardar", "/{id}/editar"})
    public String guardar(@Valid @ModelAttribute("producto") Producto producto, BindingResult errores, @RequestParam(required=false) MultipartFile foto,
                          @PathVariable(required = false) Long id, Model modelo, RedirectAttributes redireccion) throws SQLException {
        producto.setId(id);
        if (errores.hasErrors()) {
            errores.getAllErrors().stream().findFirst()
                    .ifPresent(error -> modelo.addAttribute("error", error.getDefaultMessage()));
            modelo.addAttribute("productos", productoServicio.listarActivos());
            return "productos";
        }
        try {
            byte[] contenido = null;
            String tipo = null;
            if (!categorias().contains(producto.getCategoria())) throw new IllegalArgumentException("Selecciona una categoría válida.");
            if (foto != null && !foto.isEmpty()) {
                if (foto.getSize() > 4 * 1024 * 1024) throw new IllegalArgumentException("La imagen debe pesar como máximo 4 MB.");
                try (var entrada = ImageIO.createImageInputStream(foto.getInputStream())) {
                    var lectores = ImageIO.getImageReaders(entrada);
                    if (!lectores.hasNext()) throw new IllegalArgumentException("Selecciona un archivo JPG o PNG válido.");
                    var lector = lectores.next();
                    try {
                        lector.setInput(entrada);
                        String formato = lector.getFormatName().toLowerCase(java.util.Locale.ROOT);
                        if (!List.of("png", "jpeg").contains(formato)) throw new IllegalArgumentException("Solo se admiten JPG y PNG.");
                        if ((long) lector.getWidth(0) * lector.getHeight(0) > 16000000)
                            throw new IllegalArgumentException("La imagen supera los 16 megapíxeles.");
                        lector.read(0);
                        contenido = foto.getBytes();
                        tipo = "image/" + formato;
                    } finally { lector.dispose(); }
                } catch (IOException e) { throw new IllegalArgumentException("No se pudo leer la imagen."); }
            }
            productoServicio.guardar(producto, contenido, tipo);
            redireccion.addFlashAttribute("mensaje", id == null ? "Producto registrado." : "Producto actualizado.");
            return "redirect:/productos";
        } catch (IllegalArgumentException e) {
            modelo.addAttribute("error", e.getMessage());
            modelo.addAttribute("productos", productoServicio.listarActivos());
            modelo.addAttribute("producto", producto);
            return "productos";
        } catch (DataAccessException e) {
            modelo.addAttribute("error", "No se pudo guardar el producto. Revisa la conexión o los datos registrados.");
            modelo.addAttribute("productos", productoServicio.listarActivos());
            modelo.addAttribute("producto", producto);
            return "productos";
        } catch (SQLException e) {
            modelo.addAttribute("error", "No se pudo guardar el producto por un problema de almacenamiento.");
            modelo.addAttribute("productos", productoServicio.listarActivos());
            modelo.addAttribute("producto", producto);
            return "productos";
        }
    }

    @PostMapping("/desactivar/{id}")
    public String desactivar(@PathVariable long id, RedirectAttributes redireccion) throws SQLException {
        try {
            productoServicio.desactivar(id);
            redireccion.addFlashAttribute("mensaje", "El producto se desactivó correctamente.");
        } catch (IllegalArgumentException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/productos";
    }
}
