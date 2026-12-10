export function iniciarFormularioPedido() {
    const lista = document.getElementById("lista-detalles");
    const agregar = document.getElementById("agregar-detalle");
    if (!lista || !agregar) return;

    function actualizarIndices() {
        lista.querySelectorAll("[data-detalle]").forEach((fila, indice) => {
            fila.querySelectorAll("[name]").forEach((campo) => {
                campo.name = campo.name.replace(/detalles\[\d+\]/, `detalles[${indice}]`);
                campo.id = campo.id.replace(/detalles\d+/, `detalles${indice}`);
            });
        });
    }

    agregar.addEventListener("click", () => {
        const filas = lista.querySelectorAll("[data-detalle]");
        if (filas.length >= 30) return;
        const nueva = filas[0].cloneNode(true);
        nueva.querySelectorAll("select").forEach((campo) => { campo.selectedIndex = 0; });
        nueva.querySelectorAll("input").forEach((campo) => { campo.value = "1"; });
        lista.appendChild(nueva);
        actualizarIndices();
    });

    lista.addEventListener("click", (evento) => {
        if (!evento.target.closest(".quitar-detalle") || lista.querySelectorAll("[data-detalle]").length <= 1) return;
        evento.target.closest("[data-detalle]").remove();
        actualizarIndices();
    });
}
