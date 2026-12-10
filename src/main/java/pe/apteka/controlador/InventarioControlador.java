package pe.apteka.controlador;

import jakarta.validation.Valid;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.apteka.modelo.EntidadComercial;
import pe.apteka.modelo.LoteEntrada;
import pe.apteka.modelo.TipoDirectorio;
import pe.apteka.servicio.DirectorioServicio;
import pe.apteka.servicio.OperacionServicio;
import pe.apteka.servicio.ProductoServicio;

import java.sql.SQLException;

@Controller
public class InventarioControlador {
    private final OperacionServicio operacionServicio;
    private final ProductoServicio productoServicio;
    private final DirectorioServicio directorioServicio;

    public InventarioControlador(OperacionServicio operacionServicio,
                                 ProductoServicio productoServicio,
                                 DirectorioServicio directorioServicio) {
        this.operacionServicio = operacionServicio;
        this.productoServicio = productoServicio;
        this.directorioServicio = directorioServicio;
    }

    @GetMapping("/inventario")
    public String inventario(Model modelo) throws SQLException {
        prepararVista("inventario", modelo, new LoteEntrada());
        return "inventario";
    }

    @GetMapping("/entradas")
    public String accesoAnteriorEntradas() {
        return "redirect:/inventario/entradas";
    }

    @GetMapping("/inventario/entradas")
    public String entradas(Model modelo) throws SQLException {
        prepararVista("entradas", modelo, new LoteEntrada());
        return "inventario";
    }

    @PostMapping({"/inventario/entradas/registrar", "/entradas/registrar"})
    public String registrar(@Valid @ModelAttribute("loteEntrada") LoteEntrada entrada,
                            BindingResult errores, Model modelo,
                            org.springframework.security.core.Authentication autenticacion,
                            RedirectAttributes redireccion) throws SQLException {
        if (errores.hasErrors()) {
            errores.getAllErrors().stream().findFirst().ifPresent(error -> modelo.addAttribute("error", error.getDefaultMessage()));
            prepararVista("entradas", modelo, entrada);
            return "inventario";
        }
        try {
            operacionServicio.registrarEntrada(entrada, autenticacion.getName());
            redireccion.addFlashAttribute("mensaje", "La entrada y el lote se registraron correctamente.");
            return "redirect:/inventario/entradas";
        } catch (IllegalArgumentException e) {
            modelo.addAttribute("error", e.getMessage());
            prepararVista("entradas", modelo, entrada);
            return "inventario";
        } catch (DataAccessException e) {
            modelo.addAttribute("error", "No se pudo registrar la entrada. Verifica el código de lote y los datos seleccionados.");
            prepararVista("entradas", modelo, entrada);
            return "inventario";
        }
    }

    private void prepararVista(String modo, Model modelo, LoteEntrada entrada) throws SQLException {
        modelo.addAttribute("modo", modo);
        modelo.addAttribute("lotes", operacionServicio.listarLotes());
        if (!"entradas".equals(modo)) return;
        modelo.addAttribute("fechaHoy", java.time.LocalDate.now());
        modelo.addAttribute("loteEntrada", entrada);
        modelo.addAttribute("productos", productoServicio.listarActivos());
        modelo.addAttribute("proveedores", directorioServicio.listar(TipoDirectorio.PROVEEDORES).stream()
                .filter(EntidadComercial::isActivo).toList());
    }
}
