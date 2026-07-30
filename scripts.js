// =====================================================================
// Funciones compartidas para pintar tarjetas de destinos y habitaciones
// a partir de la API pública (/api/destinos, /api/habitaciones).
// =====================================================================

const PAISAJES_DESTINO = ["paisaje-poza", "paisaje-dunas", "paisaje-sierra", "paisaje-palmar"];

function paisajePorIndice(indice) {
    return PAISAJES_DESTINO[indice % PAISAJES_DESTINO.length];
}

async function cargarDestinos(contenedorId, limite) {
    const contenedor = document.getElementById(contenedorId);
    if (!contenedor) return;

    try {
        const respuesta = await fetch("/api/destinos");
        let destinos = await respuesta.json();
        if (limite) destinos = destinos.slice(0, limite);

        if (destinos.length === 0) {
            contenedor.innerHTML = '<div class="estado-vacio">Todavía no hay experiencias registradas.</div>';
            return;
        }

        contenedor.innerHTML = destinos.map((d, i) => `
            <article class="tarjeta">
                <div class="tarjeta-img ${paisajePorIndice(i)}" data-etiqueta="${escaparHtml(d.temporada || '')}">
                    ${d.imagen ? `<img class="tarjeta-img-foto" src="img/${escaparHtml(d.imagen)}.jpg" alt="${escaparHtml(d.nombre)}" onerror="this.remove()">` : ""}
                </div>
                <div class="tarjeta-cuerpo">
                    <span class="chip">${escaparHtml(d.categoria || 'Experiencia')}</span>
                    <h3>${escaparHtml(d.nombre)}</h3>
                    <p>${escaparHtml(recortar(d.descripcion, 110))}</p>
                    <div class="tarjeta-meta"><span>${escaparHtml(d.region || '')}</span></div>
                </div>
            </article>
        `).join("");
    } catch (error) {
        console.error("Error al cargar destinos", error);
        contenedor.innerHTML = '<div class="estado-vacio">No se pudieron cargar los destinos. Verifica que el servidor y la base de datos estén activos.</div>';
    }
}

async function cargarHabitaciones(contenedorId, opciones) {
    opciones = opciones || {};
    const contenedor = document.getElementById(contenedorId);
    if (!contenedor) return;

    try {
        const params = new URLSearchParams();
        if (opciones.filtros) {
            Object.entries(opciones.filtros).forEach(([clave, valor]) => {
                if (valor !== undefined && valor !== null && valor !== "") params.set(clave, valor);
            });
        }
        const query = params.toString();
        const respuesta = await fetch("/api/habitaciones" + (query ? "?" + query : ""));
        let habitaciones = await respuesta.json();
        if (opciones.limite) habitaciones = habitaciones.slice(0, opciones.limite);

        if (habitaciones.length === 0) {
            contenedor.innerHTML = '<div class="estado-vacio">No encontramos habitaciones con esos filtros. Prueba con otras fechas o criterios.</div>';
            return;
        }

        contenedor.innerHTML = habitaciones.map((h) => `
            <article class="tarjeta">
                <div class="tarjeta-img paisaje-habitacion" data-etiqueta="${h.capacidad} huésp.">
                    ${h.imagen ? `<img class="tarjeta-img-foto" src="img/${escaparHtml(h.imagen)}.jpg" alt="${escaparHtml(h.tipo)}" onerror="this.remove()">` : ""}
                </div>
                <div class="tarjeta-cuerpo">
                    <span class="chip">${escaparHtml(h.hotelNombre || 'Hotel Oasis Azul')}</span>
                    <h3>${escaparHtml(h.tipo)}</h3>
                    <p>${escaparHtml(recortar(h.descripcion || '', 100))}</p>
                    <div class="tarjeta-meta">
                        <span>${h.camas} cama(s)</span>
                        <span class="precio">$${Number(h.precio).toLocaleString('es-MX')} MXN</span>
                    </div>
                    ${opciones.mostrarReservar ? `<button class="btn btn-turquesa btn-bloque mt-40" style="margin-top:16px;"
                        onclick='abrirModalReserva(${JSON.stringify({ id: h.id, tipo: h.tipo, hotelNombre: h.hotelNombre, precio: h.precio, capacidad: h.capacidad }).replace(/'/g, "&apos;")})'>
                        Reservar</button>` : ""}
                </div>
            </article>
        `).join("");
    } catch (error) {
        console.error("Error al cargar habitaciones", error);
        contenedor.innerHTML = '<div class="estado-vacio">No se pudieron cargar las habitaciones. Verifica que el servidor y la base de datos estén activos.</div>';
    }
}

function recortar(texto, maximo) {
    if (!texto) return "";
    return texto.length > maximo ? texto.slice(0, maximo).trim() + "…" : texto;
}

function escaparHtml(texto) {
    if (texto === null || texto === undefined) return "";
    return String(texto)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;");
}

// Nota: cada página llama explícitamente a cargarDestinos(...) o
// cargarHabitaciones(...) con el contenedor y límite que necesita,
// para poder mostrar vistas "destacadas" (inicio) o listados completos.
