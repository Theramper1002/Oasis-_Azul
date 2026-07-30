// =====================================================================
// habitaciones.html: filtros de búsqueda (RF09) + modal de reservación (RF08)
// =====================================================================

let HABITACION_SELECCIONADA = null;

document.addEventListener("DOMContentLoaded", async () => {
    await poblarSelectHoteles();
    prellenarFiltrosDesdeUrl();
    inicializarFiltros();
    inicializarModalReserva();
    buscarHabitacionesConFiltros();
});

async function poblarSelectHoteles() {
    try {
        const respuesta = await fetch("/api/hoteles");
        const hoteles = await respuesta.json();
        const select = document.getElementById("filtro-hotel");

        select.innerHTML = '<option value="">Todos los hoteles</option>' +
            hoteles.map(h => `<option value="${h.id}">${escaparHtml(h.nombre)} — ${escaparHtml(h.ciudad)}</option>`).join("");

        // si llega un "texto" de destino desde el buscador del inicio, intenta
        // preseleccionar el hotel cuyo nombre/ciudad/región coincida
        const params = new URLSearchParams(window.location.search);
        const texto = params.get("texto");
        if (texto) {
            const coincidencia = hoteles.find(h =>
                (h.nombre + " " + h.ciudad + " " + h.region).toLowerCase().includes(texto.toLowerCase()));
            if (coincidencia) select.value = coincidencia.id;
            document.getElementById("filtro-texto").value = texto;
        }
    } catch (error) {
        console.error("No se pudieron cargar los hoteles para el filtro", error);
    }
}

function prellenarFiltrosDesdeUrl() {
    const params = new URLSearchParams(window.location.search);
    if (params.get("entrada")) document.getElementById("filtro-entrada").value = params.get("entrada");
    if (params.get("salida")) document.getElementById("filtro-salida").value = params.get("salida");
    if (params.get("capacidadMinima")) document.getElementById("filtro-huespedes").value = params.get("capacidadMinima");
    if (params.get("precioMaximo")) document.getElementById("filtro-precio").value = params.get("precioMaximo");
}

function inicializarFiltros() {
    document.getElementById("btn-filtrar").addEventListener("click", buscarHabitacionesConFiltros);

    document.getElementById("btn-limpiar-filtros").addEventListener("click", () => {
        document.getElementById("filtro-hotel").value = "";
        document.getElementById("filtro-entrada").value = "";
        document.getElementById("filtro-salida").value = "";
        document.getElementById("filtro-huespedes").value = "";
        document.getElementById("filtro-precio").value = "";
        document.getElementById("filtro-texto").value = "";
        buscarHabitacionesConFiltros();
    });
}

function buscarHabitacionesConFiltros() {
    const entrada = document.getElementById("filtro-entrada").value;
    const salida = document.getElementById("filtro-salida").value;

    if ((entrada && !salida) || (!entrada && salida)) {
        alert("Para filtrar por disponibilidad necesitas indicar ambas fechas (entrada y salida).");
        return;
    }
    if (entrada && salida && salida <= entrada) {
        alert("La fecha de salida debe ser posterior a la de entrada.");
        return;
    }

    const filtros = {
        hotelId: document.getElementById("filtro-hotel").value,
        capacidadMinima: document.getElementById("filtro-huespedes").value,
        precioMaximo: document.getElementById("filtro-precio").value,
        entrada: entrada,
        salida: salida,
        texto: document.getElementById("filtro-texto").value
    };

    cargarHabitaciones("grid-habitaciones", { filtros: filtros, mostrarReservar: true });
}

// =====================================================================
// MODAL DE RESERVACIÓN
// =====================================================================

function inicializarModalReserva() {
    document.getElementById("modal-reserva-cancelar").addEventListener("click", cerrarModalReserva);
    document.getElementById("modal-reserva-fondo").addEventListener("click", (evento) => {
        if (evento.target.id === "modal-reserva-fondo") cerrarModalReserva();
    });

    document.getElementById("reserva-entrada").addEventListener("change", actualizarTotalEstimado);
    document.getElementById("reserva-salida").addEventListener("change", actualizarTotalEstimado);

    document.getElementById("form-reserva").addEventListener("submit", enviarReservacion);
}

async function abrirModalReserva(habitacion) {
    HABITACION_SELECCIONADA = habitacion;

    document.getElementById("modal-reserva-titulo").textContent = "Reservar " + habitacion.tipo;
    document.getElementById("modal-reserva-subtitulo").textContent = `${habitacion.hotelNombre} · hasta ${habitacion.capacidad} huésped(es) · $${Number(habitacion.precio).toLocaleString("es-MX")} MXN / noche`;
    document.getElementById("reserva-huespedes").max = habitacion.capacidad;
    document.getElementById("reserva-huespedes").value = Math.min(2, habitacion.capacidad);
    ocultarMensajeReserva();

    const hoy = new Date().toISOString().slice(0, 10);
    document.getElementById("reserva-entrada").min = hoy;
    document.getElementById("reserva-salida").min = hoy;

    // Revisa si hay sesion de cliente activa antes de mostrar el formulario
    const sesion = await (await fetch("/api/auth/sesion")).json();
    const necesitaLogin = document.getElementById("modal-reserva-necesita-login");
    const formulario = document.getElementById("form-reserva");

    if (sesion.autenticado && sesion.tipoUsuario === "cliente") {
        necesitaLogin.classList.add("oculto");
        formulario.classList.remove("oculto");
    } else {
        necesitaLogin.classList.remove("oculto");
        formulario.classList.add("oculto");
    }

    document.getElementById("modal-reserva-fondo").classList.add("abierto");
}

function cerrarModalReserva() {
    document.getElementById("modal-reserva-fondo").classList.remove("abierto");
    document.getElementById("form-reserva").reset();
    HABITACION_SELECCIONADA = null;
}

function actualizarTotalEstimado() {
    const entrada = document.getElementById("reserva-entrada").value;
    const salida = document.getElementById("reserva-salida").value;
    const totalEl = document.getElementById("reserva-total");

    if (!entrada || !salida || !HABITACION_SELECCIONADA) {
        totalEl.textContent = "$0 MXN";
        return;
    }

    const noches = Math.round((new Date(salida) - new Date(entrada)) / (1000 * 60 * 60 * 24));
    if (noches <= 0) {
        totalEl.textContent = "Fechas inválidas";
        return;
    }

    const total = noches * Number(HABITACION_SELECCIONADA.precio);
    totalEl.textContent = `$${total.toLocaleString("es-MX")} MXN (${noches} noche${noches > 1 ? "s" : ""})`;
}

async function enviarReservacion(evento) {
    evento.preventDefault();

    const cuerpo = {
        habitacionId: HABITACION_SELECCIONADA.id,
        fechaEntrada: document.getElementById("reserva-entrada").value,
        fechaSalida: document.getElementById("reserva-salida").value,
        huespedes: document.getElementById("reserva-huespedes").value
    };

    try {
        const respuesta = await fetch("/api/reservaciones", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(cuerpo)
        });
        const datos = await respuesta.json();

        if (!respuesta.ok || !datos.ok) {
            mostrarMensajeReserva(datos.mensaje || "No se pudo crear la reservación", "error");
            return;
        }

        mostrarMensajeReserva(datos.mensaje + " Puedes verla en tu perfil.", "exito");
        setTimeout(() => { window.location.href = "/perfil.html"; }, 1200);
    } catch (error) {
        console.error(error);
        mostrarMensajeReserva("Error de conexión con el servidor", "error");
    }
}

function mostrarMensajeReserva(texto, tipo) {
    const el = document.getElementById("modal-reserva-mensaje");
    el.textContent = texto;
    el.className = `mensaje-formulario visible ${tipo}`;
}

function ocultarMensajeReserva() {
    document.getElementById("modal-reserva-mensaje").className = "mensaje-formulario";
}
