// =====================================================================
// Panel de administración — Oasis Azul
// CRUD genérico para: clientes, destinos, hoteles, habitaciones, servicios
// =====================================================================

let CACHE_HOTELES = [];

const ENTIDADES = {
    clientes: {
        titulo: "cliente",
        tituloPlural: "Clientes",
        endpoint: "/api/clientes",
        columnas: (c) => [c.nombre, c.email, c.pais, c.telefono],
        campos: [
            { id: "nombre", etiqueta: "Nombre completo", tipo: "text", requerido: true },
            { id: "email", etiqueta: "Correo electrónico", tipo: "email", requerido: true },
            { id: "pais", etiqueta: "País", tipo: "text", requerido: true },
            { id: "telefono", etiqueta: "Teléfono", tipo: "text", requerido: true },
            { id: "password", etiqueta: "Contraseña (solo al crear)", tipo: "password", requerido: false, soloAlCrear: true }
        ]
    },
    destinos: {
        titulo: "destino",
        tituloPlural: "Destinos",
        endpoint: "/api/destinos",
        columnas: (d) => [d.nombre, d.region, d.categoria, d.temporada],
        campos: [
            { id: "nombre", etiqueta: "Nombre del destino", tipo: "text", requerido: true },
            { id: "region", etiqueta: "Región / Estado", tipo: "text", requerido: true },
            { id: "categoria", etiqueta: "Categoría (ej. Oasis natural, Desierto, Montaña)", tipo: "text", requerido: true },
            { id: "temporada", etiqueta: "Mejor temporada", tipo: "text", requerido: false },
            { id: "descripcion", etiqueta: "Descripción", tipo: "textarea", requerido: true },
            { id: "imagen", etiqueta: "Nombre de la foto sin extensión, ej: poza-turquesa (archivo .jpg en static/img/)", tipo: "text", requerido: false }
        ]
    },
    hoteles: {
        titulo: "hotel",
        tituloPlural: "Hoteles",
        endpoint: "/api/hoteles",
        columnas: (h) => [h.nombre, h.ciudad, h.region, h.telefono],
        campos: [
            { id: "nombre", etiqueta: "Nombre del hotel", tipo: "text", requerido: true },
            { id: "ciudad", etiqueta: "Ciudad", tipo: "text", requerido: true },
            { id: "region", etiqueta: "Región / Estado", tipo: "text", requerido: true },
            { id: "direccion", etiqueta: "Dirección", tipo: "text", requerido: false },
            { id: "telefono", etiqueta: "Teléfono", tipo: "text", requerido: true },
            { id: "descripcion", etiqueta: "Descripción", tipo: "textarea", requerido: false },
            { id: "imagen", etiqueta: "Nombre de la foto sin extensión, ej: poza-turquesa (archivo .jpg en static/img/)", tipo: "text", requerido: false }
        ]
    },
    habitaciones: {
        titulo: "habitación",
        tituloPlural: "Habitaciones",
        endpoint: "/api/habitaciones",
        columnas: (h) => [h.hotelNombre || "—", h.tipo, h.capacidad, h.camas, "$" + Number(h.precio).toLocaleString("es-MX")],
        campos: [
            { id: "hotelId", etiqueta: "Hotel", tipo: "select-hotel", requerido: true },
            { id: "tipo", etiqueta: "Tipo de habitación", tipo: "text", requerido: true },
            { id: "capacidad", etiqueta: "Capacidad (huéspedes)", tipo: "number", requerido: true },
            { id: "camas", etiqueta: "Número de camas", tipo: "number", requerido: true },
            { id: "precio", etiqueta: "Precio por noche (MXN)", tipo: "number", requerido: true, paso: "0.01" },
            { id: "descripcion", etiqueta: "Descripción", tipo: "textarea", requerido: false },
            { id: "imagen", etiqueta: "Nombre de la foto sin extensión, ej: poza-turquesa (archivo .jpg en static/img/)", tipo: "text", requerido: false }
        ]
    },
    servicios: {
        titulo: "servicio",
        tituloPlural: "Servicios",
        endpoint: "/api/servicios",
        columnas: (s) => [s.hotelNombre || "—", s.nombre, s.descripcion || "—"],
        campos: [
            { id: "hotelId", etiqueta: "Hotel", tipo: "select-hotel", requerido: true },
            { id: "nombre", etiqueta: "Nombre del servicio", tipo: "text", requerido: true },
            { id: "descripcion", etiqueta: "Descripción", tipo: "textarea", requerido: false },
            { id: "icono", etiqueta: "Ícono (palabra clave, opcional)", tipo: "text", requerido: false }
        ]
    },
    empleados: {
        titulo: "empleado",
        tituloPlural: "Empleados",
        endpoint: "/api/empleados",
        columnas: (e) => [e.nombre, e.puesto, e.hotelNombre || "—", e.telefono],
        campos: [
            { id: "nombre", etiqueta: "Nombre completo", tipo: "text", requerido: true },
            { id: "puesto", etiqueta: "Puesto (ej. Recepcionista, Guía)", tipo: "text", requerido: true },
            { id: "hotelId", etiqueta: "Hotel", tipo: "select-hotel", requerido: true },
            { id: "telefono", etiqueta: "Teléfono", tipo: "text", requerido: true },
            { id: "email", etiqueta: "Correo (opcional)", tipo: "email", requerido: false },
            { id: "fechaContratacion", etiqueta: "Fecha de contratación", tipo: "date", requerido: false }
        ]
    }
};

// Secciones que no usan el CRUD genérico (tienen su propia lógica más abajo)
const TITULOS_EXTRA = {
    resumen: "Resumen",
    reservaciones: "Reservaciones"
};

let entidadModalActual = null;
let idEdicionActual = null;

document.addEventListener("DOMContentLoaded", async () => {
    await verificarSesionAdmin();
    await precargarHoteles();

    inicializarNavegacion();
    inicializarModal();

    Object.keys(ENTIDADES).forEach(cargarTabla);
    cargarResumen();
    cargarReservaciones();

    document.getElementById("btn-logout").addEventListener("click", async () => {
        await fetch("/api/auth/logout", { method: "POST" });
        window.location.href = "/index.html";
    });
});

// =====================================================================
// SESIÓN
// =====================================================================

async function verificarSesionAdmin() {
    try {
        const respuesta = await fetch("/api/auth/sesion");
        const datos = await respuesta.json();
        if (!datos.autenticado || datos.tipoUsuario !== "admin") {
            window.location.href = "/cuenta.html";
            return;
        }
        document.getElementById("admin-nombre").textContent = "Hola, " + datos.nombreUsuario;
    } catch (error) {
        window.location.href = "/cuenta.html";
    }
}

// =====================================================================
// NAVEGACIÓN (sidebar + hamburguesa móvil)
// =====================================================================

function inicializarNavegacion() {
    const nav = document.getElementById("admin-nav");
    const sidebar = document.getElementById("admin-sidebar");
    const hamburger = document.getElementById("admin-hamburger");
    const titulo = document.getElementById("admin-titulo");

    nav.addEventListener("click", (evento) => {
        const boton = evento.target.closest("button[data-seccion]");
        if (!boton) return;

        nav.querySelectorAll("button").forEach(b => b.classList.remove("activo"));
        boton.classList.add("activo");

        const seccion = boton.dataset.seccion;
        document.querySelectorAll(".admin-seccion").forEach(s => s.classList.remove("activa"));
        document.getElementById("seccion-" + seccion).classList.add("activa");
        titulo.textContent = ENTIDADES[seccion] ? ENTIDADES[seccion].tituloPlural : TITULOS_EXTRA[seccion];

        if (seccion === "resumen") cargarResumen();
        if (seccion === "reservaciones") cargarReservaciones();

        sidebar.classList.remove("abierto");
    });

    hamburger.addEventListener("click", () => sidebar.classList.toggle("abierto"));

    document.querySelectorAll("[data-agregar]").forEach(boton => {
        boton.addEventListener("click", () => abrirModal(boton.dataset.agregar, null));
    });
}

// =====================================================================
// CARGA Y RENDERIZADO DE TABLAS
// =====================================================================

async function cargarTabla(entidadKey) {
    const config = ENTIDADES[entidadKey];
    const tbody = document.getElementById("tabla-" + entidadKey);

    try {
        const respuesta = await fetch(config.endpoint);
        if (!respuesta.ok) throw new Error("Respuesta no válida");
        const datos = await respuesta.json();

        if (datos.length === 0) {
            tbody.innerHTML = `<tr><td colspan="6" class="estado-vacio">Todavía no hay registros.</td></tr>`;
            return;
        }

        tbody.innerHTML = datos.map((item) => `
            <tr>
                ${config.columnas(item).map(valor => `<td>${escaparHtmlAdmin(valor)}</td>`).join("")}
                <td class="acciones-fila">
                    <button class="editar" onclick='abrirModal("${entidadKey}", ${item.id})'>Editar</button>
                    <button class="eliminar" onclick='eliminarRegistro("${entidadKey}", ${item.id})'>Eliminar</button>
                </td>
            </tr>
        `).join("");
    } catch (error) {
        console.error("Error al cargar " + entidadKey, error);
        tbody.innerHTML = `<tr><td colspan="6" class="estado-vacio">No se pudo cargar la información. Verifica el servidor y la base de datos.</td></tr>`;
    }
}

async function precargarHoteles() {
    try {
        const respuesta = await fetch("/api/hoteles");
        CACHE_HOTELES = await respuesta.json();
    } catch (error) {
        console.error("No se pudieron cargar los hoteles para los selectores", error);
    }
}

// =====================================================================
// MODAL: agregar / editar
// =====================================================================

function inicializarModal() {
    document.getElementById("modal-cancelar").addEventListener("click", cerrarModal);
    document.getElementById("modal-fondo").addEventListener("click", (evento) => {
        if (evento.target.id === "modal-fondo") cerrarModal();
    });
    document.getElementById("modal-form").addEventListener("submit", guardarRegistro);
}

async function abrirModal(entidadKey, id) {
    entidadModalActual = entidadKey;
    idEdicionActual = id;

    const config = ENTIDADES[entidadKey];
    const esEdicion = id !== null;

    document.getElementById("modal-titulo").textContent = (esEdicion ? "Editar " : "Agregar ") + config.titulo;
    ocultarMensajeModal();

    let registro = {};
    if (esEdicion) {
        const respuesta = await fetch(`${config.endpoint}/${id}`);
        registro = await respuesta.json();
    }

    const contenedorCampos = document.getElementById("modal-campos");
    contenedorCampos.innerHTML = config.campos.map(campo => construirCampo(campo, registro, esEdicion)).join("");

    document.getElementById("modal-fondo").classList.add("abierto");
}

function construirCampo(campo, registro, esEdicion) {
    const valorActual = registro[campo.id] !== undefined && registro[campo.id] !== null ? registro[campo.id] : "";
    const requerido = campo.requerido && !(campo.soloAlCrear && esEdicion) ? "required" : "";

    if (campo.tipo === "select-hotel") {
        const opciones = CACHE_HOTELES.map(h =>
            `<option value="${h.id}" ${Number(valorActual) === h.id ? "selected" : ""}>${escaparHtmlAdmin(h.nombre)} — ${escaparHtmlAdmin(h.ciudad)}</option>`
        ).join("");
        return `
            <div class="campo">
                <label for="campo-${campo.id}">${campo.etiqueta}</label>
                <select id="campo-${campo.id}" ${requerido}>
                    <option value="">Selecciona un hotel…</option>
                    ${opciones}
                </select>
            </div>`;
    }

    if (campo.tipo === "textarea") {
        return `
            <div class="campo">
                <label for="campo-${campo.id}">${campo.etiqueta}</label>
                <textarea id="campo-${campo.id}" ${requerido}>${escaparHtmlAdmin(valorActual)}</textarea>
            </div>`;
    }

    const placeholderPassword = campo.soloAlCrear && esEdicion ? 'placeholder="Dejar en blanco para no cambiar"' : "";

    return `
        <div class="campo">
            <label for="campo-${campo.id}">${campo.etiqueta}</label>
            <input type="${campo.tipo}" id="campo-${campo.id}" value="${campo.tipo === 'password' ? '' : escaparHtmlAdmin(valorActual)}"
                   ${campo.paso ? `step="${campo.paso}"` : ""} ${requerido} ${placeholderPassword}>
        </div>`;
}

function cerrarModal() {
    document.getElementById("modal-fondo").classList.remove("abierto");
    entidadModalActual = null;
    idEdicionActual = null;
}

async function guardarRegistro(evento) {
    evento.preventDefault();
    const config = ENTIDADES[entidadModalActual];
    const esEdicion = idEdicionActual !== null;

    const cuerpo = {};
    config.campos.forEach(campo => {
        const elemento = document.getElementById("campo-" + campo.id);
        let valor = elemento.value;

        if (campo.soloAlCrear && esEdicion && valor === "") return; // no enviar password vacío al editar
        if (campo.tipo === "number") valor = valor === "" ? null : Number(valor);
        if (campo.tipo === "select-hotel") valor = valor === "" ? null : Number(valor);

        cuerpo[campo.id] = valor;
    });

    try {
        const respuesta = await fetch(
            esEdicion ? `${config.endpoint}/${idEdicionActual}` : config.endpoint,
            {
                method: esEdicion ? "PUT" : "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(cuerpo)
            }
        );
        const datos = await respuesta.json();

        if (!respuesta.ok || !datos.ok) {
            mostrarMensajeModal(datos.mensaje || "No se pudo guardar el registro", "error");
            return;
        }

        cerrarModal();
        cargarTabla(entidadModalActual);
        if (entidadModalActual === "hoteles") precargarHoteles();
    } catch (error) {
        console.error(error);
        mostrarMensajeModal("Error de conexión con el servidor", "error");
    }
}

async function eliminarRegistro(entidadKey, id) {
    const config = ENTIDADES[entidadKey];
    const confirmado = confirm(`¿Seguro que quieres eliminar este ${config.titulo}? Esta acción no se puede deshacer.`);
    if (!confirmado) return;

    try {
        const respuesta = await fetch(`${config.endpoint}/${id}`, { method: "DELETE" });
        const datos = await respuesta.json();

        if (!respuesta.ok || !datos.ok) {
            alert(datos.mensaje || "No se pudo eliminar el registro");
            return;
        }

        cargarTabla(entidadKey);
        if (entidadKey === "hoteles") precargarHoteles();
    } catch (error) {
        console.error(error);
        alert("Error de conexión con el servidor");
    }
}

function mostrarMensajeModal(texto, tipo) {
    const el = document.getElementById("modal-mensaje");
    el.textContent = texto;
    el.className = `mensaje-formulario visible ${tipo}`;
}

function ocultarMensajeModal() {
    document.getElementById("modal-mensaje").className = "mensaje-formulario";
}

function escaparHtmlAdmin(texto) {
    if (texto === null || texto === undefined) return "";
    return String(texto)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;");
}

// =====================================================================
// RESUMEN (dashboard / RF09 - Consulta)
// =====================================================================

async function cargarResumen() {
    const grid = document.getElementById("grid-resumen");
    const tbody = document.getElementById("tabla-resumen-reservaciones");

    try {
        const respuesta = await fetch("/api/reportes/resumen");
        if (!respuesta.ok) throw new Error("No se pudo obtener el resumen");
        const r = await respuesta.json();

        const tarjetas = [
            { etiqueta: "Clientes", valor: r.totalClientes, color: "var(--turquesa)" },
            { etiqueta: "Hoteles", valor: r.totalHoteles, color: "var(--terracota)" },
            { etiqueta: "Habitaciones", valor: r.totalHabitaciones, color: "var(--dorado)" },
            { etiqueta: "Destinos", valor: r.totalDestinos, color: "var(--palma)" },
            { etiqueta: "Empleados", valor: r.totalEmpleados, color: "var(--turquesa-oscura)" },
            { etiqueta: "Reservas pendientes", valor: r.reservacionesPendientes, color: "var(--terracota)" },
            { etiqueta: "Reservas confirmadas", valor: r.reservacionesConfirmadas, color: "var(--palma)" },
            { etiqueta: "Ingresos confirmados", valor: "$" + Number(r.ingresosConfirmados).toLocaleString("es-MX"), color: "var(--terracota-oscura)" }
        ];

        grid.innerHTML = tarjetas.map(t => `
            <div class="tarjeta">
                <div class="tarjeta-cuerpo">
                    <span class="eyebrow">${t.etiqueta}</span>
                    <h3 style="color:${t.color}; margin-top:6px;">${t.valor}</h3>
                </div>
            </div>
        `).join("");

        if (r.ultimasReservaciones.length === 0) {
            tbody.innerHTML = `<tr><td colspan="5" class="estado-vacio">Todavía no hay reservaciones.</td></tr>`;
        } else {
            tbody.innerHTML = r.ultimasReservaciones.map(res => `
                <tr>
                    <td>${escaparHtmlAdmin(res.clienteNombre)}</td>
                    <td>${escaparHtmlAdmin(res.habitacionTipo)} — ${escaparHtmlAdmin(res.hotelNombre)}</td>
                    <td>${res.fechaEntrada} → ${res.fechaSalida}</td>
                    <td>$${Number(res.total).toLocaleString("es-MX")}</td>
                    <td>${chipEstado(res.estado)}</td>
                </tr>
            `).join("");
        }
    } catch (error) {
        console.error("Error al cargar el resumen", error);
        grid.innerHTML = `<div class="estado-vacio">No se pudo cargar el resumen. Verifica el servidor y la base de datos.</div>`;
    }
}

// =====================================================================
// RESERVACIONES (RF08 - Transacción): la crea el cliente, el admin la gestiona
// =====================================================================

function chipEstado(estado) {
    const colores = {
        pendiente: "background:rgba(224,168,62,0.18); color:#8a621b;",
        confirmada: "background:rgba(92,122,79,0.18); color:#3c5432;",
        cancelada: "background:rgba(181,89,46,0.18); color:var(--terracota-oscura);"
    };
    const estilo = colores[estado] || "";
    return `<span class="chip" style="${estilo}">${estado}</span>`;
}

async function cargarReservaciones() {
    const tbody = document.getElementById("tabla-reservaciones");

    try {
        const respuesta = await fetch("/api/reservaciones");
        if (!respuesta.ok) throw new Error("No se pudo obtener la lista");
        const reservaciones = await respuesta.json();

        if (reservaciones.length === 0) {
            tbody.innerHTML = `<tr><td colspan="8" class="estado-vacio">Todavía no hay reservaciones.</td></tr>`;
            return;
        }

        tbody.innerHTML = reservaciones.map(r => `
            <tr>
                <td>${escaparHtmlAdmin(r.clienteNombre)}</td>
                <td>${escaparHtmlAdmin(r.habitacionTipo)} — ${escaparHtmlAdmin(r.hotelNombre)}</td>
                <td>${r.fechaEntrada}</td>
                <td>${r.fechaSalida}</td>
                <td>${r.noches}</td>
                <td>$${Number(r.total).toLocaleString("es-MX")}</td>
                <td>${chipEstado(r.estado)}</td>
                <td class="acciones-fila">
                    ${r.estado !== "confirmada" ? `<button class="editar" onclick='cambiarEstadoReservacion(${r.id}, "confirmada")'>Confirmar</button>` : ""}
                    ${r.estado !== "cancelada" ? `<button class="eliminar" onclick='cambiarEstadoReservacion(${r.id}, "cancelada")'>Cancelar</button>` : ""}
                    <button onclick='eliminarReservacion(${r.id})'>Eliminar</button>
                </td>
            </tr>
        `).join("");
    } catch (error) {
        console.error("Error al cargar reservaciones", error);
        tbody.innerHTML = `<tr><td colspan="8" class="estado-vacio">No se pudo cargar la información. Verifica el servidor y la base de datos.</td></tr>`;
    }
}

async function cambiarEstadoReservacion(id, estado) {
    try {
        const respuesta = await fetch(`/api/reservaciones/${id}/estado`, {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ estado })
        });
        const datos = await respuesta.json();
        if (!respuesta.ok || !datos.ok) {
            alert(datos.mensaje || "No se pudo actualizar la reservación");
            return;
        }
        cargarReservaciones();
        cargarResumen();
    } catch (error) {
        console.error(error);
        alert("Error de conexión con el servidor");
    }
}

async function eliminarReservacion(id) {
    if (!confirm("¿Eliminar esta reservación de forma permanente?")) return;
    try {
        const respuesta = await fetch(`/api/reservaciones/${id}`, { method: "DELETE" });
        const datos = await respuesta.json();
        if (!respuesta.ok || !datos.ok) {
            alert(datos.mensaje || "No se pudo eliminar la reservación");
            return;
        }
        cargarReservaciones();
        cargarResumen();
    } catch (error) {
        console.error(error);
        alert("Error de conexión con el servidor");
    }
}
