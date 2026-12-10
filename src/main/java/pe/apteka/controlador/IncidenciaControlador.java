package pe.apteka.controlador;

import jakarta.validation.Valid;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.apteka.modelo.IncidenciaFormulario;
import pe.apteka.servicio.OperacionServicio;

@Controller
@RequestMapping("/incidencias")
public class IncidenciaControlador {
    private final OperacionServicio operacionServicio;

    public IncidenciaControlador(OperacionServicio operacionServicio) {
        this.operacionServicio = operacionServicio;
    }

    @GetMapping
    public String listar(Model modelo) {
        prepararVista(modelo, new IncidenciaFormulario());
        return "incidencias";
    }

    @PostMapping("/registrar")
    public String registrar(@Valid @ModelAttribute("incidenciaFormulario") IncidenciaFormulario formulario,
                            BindingResult errores, Model modelo, Authentication autenticacion,
                            RedirectAttributes redireccion) {
        if (errores.hasErrors()) {
            errores.getAllErrors().stream().findFirst().ifPresent(error -> modelo.addAttribute("error", error.getDefaultMessage()));
            prepararVista(modelo, formulario);
            return "incidencias";
        }
        try {
            operacionServicio.registrarIncidencia(formulario, autenticacion.getName());
            redireccion.addFlashAttribute("mensaje", "La devolución o incidencia quedó registrada para revisión.");
            return "redirect:/incidencias";
        } catch (IllegalArgumentException e) {
            modelo.addAttribute("error", e.getMessage());
            prepararVista(modelo, formulario);
            return "incidencias";
        } catch (DataAccessException e) {
            modelo.addAttribute("error", "No se pudo registrar. Verifica el lote, el pedido y la conexión.");
            prepararVista(modelo, formulario);
            return "incidencias";
        }
    }

    @PostMapping("/{id}/resolver")
    public String resolver(@PathVariable long id, @RequestParam boolean aceptar,
                           Authentication autenticacion, RedirectAttributes redireccion) {
        try {
            operacionServicio.resolverIncidencia(id, aceptar, autenticacion.getName());
            redireccion.addFlashAttribute("mensaje", aceptar ? "El registro se aceptó y quedó resuelto." : "El registro se rechazó.");
        } catch (IllegalArgumentException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/incidencias";
    }

    private void prepararVista(Model modelo, IncidenciaFormulario formulario) {
        modelo.addAttribute("incidenciaFormulario", formulario);
        modelo.addAttribute("lotes", operacionServicio.listarLotes());
        modelo.addAttribute("pedidos", operacionServicio.listarPedidos().stream()
                .filter(pedido -> "DESPACHADO".equals(pedido.getEstado())).toList());
        modelo.addAttribute("incidencias", operacionServicio.listarIncidencias());
    }
}
