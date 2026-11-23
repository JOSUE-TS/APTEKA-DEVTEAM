package pe.apteka.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.apteka.modelo.Producto;
import pe.apteka.servicio.ProductoServicio;

import java.sql.SQLException;

@Controller
@RequestMapping("/productos")
public class ProductoControlador {
    private final ProductoServicio productoServicio;

    public ProductoControlador(ProductoServicio productoServicio) {
        this.productoServicio = productoServicio;
    }

    @GetMapping
    public String listar(Model modelo) throws SQLException {
        modelo.addAttribute("productos", productoServicio.listarActivos());
        modelo.addAttribute("producto", new Producto());
        return "productos";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Producto producto, Model modelo,
                          RedirectAttributes redireccion) throws SQLException {
        try {
            productoServicio.registrar(producto);
            redireccion.addFlashAttribute("mensaje", "El producto se registró correctamente.");
            return "redirect:/productos";
        } catch (IllegalArgumentException e) {
            modelo.addAttribute("error", e.getMessage());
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
