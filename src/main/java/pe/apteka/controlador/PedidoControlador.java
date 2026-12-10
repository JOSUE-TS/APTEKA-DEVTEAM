package pe.apteka.controlador;

import jakarta.validation.Valid;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.apteka.modelo.EntidadComercial;
import pe.apteka.modelo.PedidoFormulario;
import pe.apteka.modelo.TipoDirectorio;
import pe.apteka.servicio.DirectorioServicio;
import pe.apteka.servicio.OperacionServicio;
import pe.apteka.servicio.ProductoServicio;

import java.sql.SQLException;
import java.util.List;

@Controller
@RequestMapping("/pedidos")
public class PedidoControlador {
    private final OperacionServicio operacionServicio;
    private final ProductoServicio productoServicio;
    private final DirectorioServicio directorioServicio;

    public PedidoControlador(OperacionServicio operacionServicio,
                             ProductoServicio productoServicio,
                             DirectorioServicio directorioServicio) {
        this.operacionServicio = operacionServicio;
        this.productoServicio = productoServicio;
        this.directorioServicio = directorioServicio;
    }

    @GetMapping
    public String listar(@RequestParam(defaultValue = "pedidos") String vista, Model modelo) throws SQLException {
        if (!List.of("pedidos", "despachos").contains(vista)) vista = "pedidos";
        prepararVista(modelo, new PedidoFormulario(), vista);
        return "pedidos";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("pedidoFormulario") PedidoFormulario formulario,
                          BindingResult errores, Model modelo, Authentication autenticacion,
                          RedirectAttributes redireccion) throws SQLException {
        if (errores.hasErrors()) {
            errores.getAllErrors().stream().findFirst().ifPresent(error -> modelo.addAttribute("error", error.getDefaultMessage()));
            prepararVista(modelo, formulario, "pedidos");
            return "pedidos";
        }
        try {
            operacionServicio.registrarPedido(formulario, autenticacion.getName());
            redireccion.addFlashAttribute("mensaje", "El pedido quedó registrado y pendiente de preparación.");
            return "redirect:/pedidos";
        } catch (IllegalArgumentException e) {
            modelo.addAttribute("error", e.getMessage());
            prepararVista(modelo, formulario, "pedidos");
            return "pedidos";
        } catch (DataAccessException e) {
            modelo.addAttribute("error", "No se pudo registrar el pedido. Revisa el cliente y los productos seleccionados.");
            prepararVista(modelo, formulario, "pedidos");
            return "pedidos";
        }
    }

    @PostMapping("/{id}/preparar")
    public String preparar(@PathVariable long id, @RequestParam(defaultValue = "pedidos") String vista,
                           RedirectAttributes redireccion) {
        ejecutar(() -> operacionServicio.prepararPedido(id), "El pedido está listo para despacho.", redireccion);
        return volverAlListado(vista);
    }

    @PostMapping("/{id}/despachar")
    public String despachar(@PathVariable long id, @RequestParam(defaultValue = "pedidos") String vista,
                            Authentication autenticacion, RedirectAttributes redireccion) {
        ejecutar(() -> operacionServicio.despacharPedido(id, autenticacion.getName()), "El pedido se despachó y se actualizó el inventario.", redireccion);
        return volverAlListado(vista);
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable long id, @RequestParam(defaultValue = "pedidos") String vista,
                           RedirectAttributes redireccion) {
        ejecutar(() -> operacionServicio.cancelarPedido(id), "El pedido se canceló.", redireccion);
        return volverAlListado(vista);
    }

    private String volverAlListado(String vista) {
        return "despachos".equals(vista) ? "redirect:/pedidos?vista=despachos" : "redirect:/pedidos";
    }

    private void prepararVista(Model modelo, PedidoFormulario formulario, String vista) throws SQLException {
        modelo.addAttribute("vista", vista);
        var pedidos = operacionServicio.listarPedidos();
        if ("despachos".equals(vista)) {
            modelo.addAttribute("pedidos", pedidos.stream()
                    .filter(pedido -> "PENDIENTE".equals(pedido.getEstado()) || "PREPARADO".equals(pedido.getEstado()))
                    .toList());
            return;
        }
        modelo.addAttribute("pedidos", pedidos);
        modelo.addAttribute("pedidoFormulario", formulario);
        modelo.addAttribute("clientes", directorioServicio.listar(TipoDirectorio.CLIENTES).stream()
                .filter(EntidadComercial::isActivo).toList());
        var productos = productoServicio.listarActivos();
        modelo.addAttribute("productos", productos);
        java.util.Map<Long, Long> disponibilidad = new java.util.LinkedHashMap<>();
        for (var producto : productos) disponibilidad.put(producto.getId(), operacionServicio.stockDisponible(producto.getId()));
        modelo.addAttribute("disponibilidad", disponibilidad);
    }

    private void ejecutar(Runnable accion, String mensaje, RedirectAttributes redireccion) {
        try {
            accion.run();
            redireccion.addFlashAttribute("mensaje", mensaje);
        } catch (IllegalArgumentException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
    }
}
