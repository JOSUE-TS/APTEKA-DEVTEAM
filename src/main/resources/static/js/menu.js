import { iniciarFormularioPedido } from "./pedidos.js";
import { iniciarFormularioIncidencia } from "./incidencias.js";

function iniciarFormularios() {
    iniciarFormularioPedido();
    iniciarFormularioIncidencia();
}

function iniciarMenu() {
    const barra = document.getElementById("barra-lateral");
    const boton = document.getElementById("boton-menu");
    const contenido = document.getElementById("contenido-lateral");
    const icono = boton?.querySelector("path");

    if (!barra || !boton || !contenido) return;

    const vistaMovil = window.matchMedia("(max-width: 840px)");

    function cambiarEstado(abierto, devolverFoco = false) {
        barra.classList.toggle("menu-abierto", abierto);
        boton.setAttribute("aria-expanded", String(abierto));
        boton.setAttribute("aria-label", abierto ? "Cerrar menú de navegación" : "Abrir menú de navegación");
        if (icono) {
            icono.setAttribute("d", abierto
                ? "M6 6l12 12M18 6 6 18"
                : "M4 6h16M4 12h16M4 18h16");
        }
        if (devolverFoco) boton.focus();
    }

    boton.addEventListener("click", () => {
        cambiarEstado(boton.getAttribute("aria-expanded") !== "true");
    });

    document.addEventListener("click", (evento) => {
        if (vistaMovil.matches && boton.getAttribute("aria-expanded") === "true"
                && !barra.contains(evento.target)) {
            cambiarEstado(false);
        }
    });

    document.addEventListener("keydown", (evento) => {
        if (evento.key === "Escape" && boton.getAttribute("aria-expanded") === "true") {
            cambiarEstado(false, true);
        }
    });

    vistaMovil.addEventListener("change", (evento) => {
        if (!evento.matches) cambiarEstado(false);
    });
    const area = document.querySelector(".area-trabajo");
    if (!area) return;

    let solicitud;
    // Si cambia la sesión o el rol, cargar también el menú que autorizó Spring.
    function firmaMenu(lateral) {
        const usuario = lateral.querySelector(".texto-usuario")?.textContent.trim();
        const rutas = Array.from(lateral.querySelectorAll("a.opcion-menu"), a => a.getAttribute("href"));
        return JSON.stringify([usuario, rutas]);
    }

    async function navegar(url, desdeHistorial = false) {
        solicitud?.abort();
        const actual = new AbortController();
        solicitud = actual;
        area.setAttribute("aria-busy", "true");

        try {
            const respuesta = await fetch(url, {
                signal: actual.signal,
                headers: { Accept: "text/html" }
            });
            if (!respuesta.ok || !respuesta.headers.get("Content-Type")?.includes("text/html")) {
                throw new Error("Se requiere navegación completa");
            }
            const pagina = new DOMParser().parseFromString(await respuesta.text(), "text/html");
            if (actual.signal.aborted) return;
            const nuevaArea = pagina.querySelector(".area-trabajo");
            const nuevaBarra = pagina.getElementById("barra-lateral");
            if (!nuevaArea || !nuevaBarra || firmaMenu(barra) !== firmaMenu(nuevaBarra)) {
                location.assign(respuesta.url);
                return;
            }

            if (desdeHistorial) {
                if (location.href !== respuesta.url) history.replaceState(null, "", respuesta.url);
            } else if (location.href !== respuesta.url) {
                history.pushState(null, "", respuesta.url);
            }
            area.replaceChildren(...nuevaArea.childNodes);
            document.title = pagina.title;
            const opcionActiva = nuevaBarra.querySelector(".opcion-menu.seleccionado");
            for (const enlace of barra.querySelectorAll(".opcion-menu")) {
                const activo = enlace.getAttribute("href") === opcionActiva?.getAttribute("href");
                enlace.classList.toggle("seleccionado", activo);
                if (activo) enlace.setAttribute("aria-current", opcionActiva.getAttribute("aria-current") || "page");
                else enlace.removeAttribute("aria-current");
            }
            iniciarFormularios();
            cambiarEstado(false);
            const titulo = area.querySelector("h1");
            if (titulo) {
                titulo.tabIndex = -1;
                titulo.focus({ preventScroll: true });
            }
            window.scrollTo(0, 0);
        } catch (error) {
            if (!actual.signal.aborted) location.assign(url);
        } finally {
            if (solicitud === actual) area.removeAttribute("aria-busy");
        }
    }

    document.addEventListener("click", (evento) => {
        if (evento.defaultPrevented || evento.button !== 0 || evento.ctrlKey || evento.metaKey
                || evento.shiftKey || evento.altKey) return;
        const enlace = evento.target.closest("a[href]");
        if (!enlace || enlace.hasAttribute("download") || enlace.target || enlace.origin !== location.origin
                || enlace.hash || /\.(xlsx|csv)$/i.test(enlace.pathname)) return;
        if (!barra.contains(enlace) && !area.contains(enlace)) return;
        evento.preventDefault();
        navegar(enlace.href);
    });
    window.addEventListener("popstate", () => navegar(location.href, true));
    // Un envío de formulario sigue su redirección y validación normal en el servidor.
    document.addEventListener("submit", () => solicitud?.abort());
    window.addEventListener("pagehide", () => solicitud?.abort());
}

iniciarMenu();
iniciarFormularios();
