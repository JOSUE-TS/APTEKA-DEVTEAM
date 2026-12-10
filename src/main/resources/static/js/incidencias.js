export function iniciarFormularioIncidencia() {
    const tipo = document.getElementById("tipo-incidencia");
    const campoPedido = document.getElementById("campo-pedido");
    const pedido = document.getElementById("pedido-incidencia");
    if (!tipo || !campoPedido || !pedido) return;

    function sincronizar() {
        const esDevolucion = tipo.value === "DEVOLUCION";
        campoPedido.hidden = !esDevolucion;
        pedido.required = esDevolucion;
        if (!esDevolucion) pedido.value = "";
    }

    tipo.addEventListener("change", sincronizar);
    sincronizar();
}
