document.addEventListener("DOMContentLoaded", async () => {
    try {
        const respuesta = await fetch("/api/auth/perfil");
        if (!respuesta.ok) {
            window.location.href = "/cuenta.html";
            return;
        }
        const cliente = await respuesta.json();

        document.getElementById("perfil-nombre").textContent = cliente.nombre;
        document.getElementById("perfil-email").textContent = cliente.email;
        document.getElementById("perfil-telefono").textContent = cliente.telefono;
        document.getElementById("perfil-pais").textContent = cliente.pais;
        document.getElementById("perfil-inicial").textContent = cliente.nombre.trim().charAt(0).toUpperCase();

        if (cliente.fechaAlta) {
            const fecha = new Date(cliente.fechaAlta);
            document.getElementById("perfil-fecha").textContent = fecha.toLocaleDateString("es-MX", { year: "numeric", month: "long", day: "numeric" });
        }

        cargarMisReservaciones();
    } catch (error) {
        console.error(error);
        window.location.href = "/cuenta.html";
    }

    document.getElementById("btn-logout").addEventListener("click", async (evento) => {
        evento.preventDefault();
        await fetch("/api/auth/logout", { method: "POST" });
        window.location.href = "/index.html";
    });
});

function chipEstadoPerfil(estado) {
    const colores = {
        pendiente: "background:rgba(224,168,62,0.18); color:#8a621b;",
        confirmada: "background:rgba(92,122,79,0.18); color:#3c5432;",
        cancelada: "background:rgba(181,89,46,0.18); color:var(--terracota-oscura);"
    };
    return `<span class="chip" style="${colores[estado] || ""}">${estado}</span>`;
}

async function cargarMisReservaciones() {
    const contenedor = document.getElementById("mis-reservaciones");
    if (!contenedor) return;

    try {
        const respuesta = await fetch("/api/reservaciones/mias");
        if (!respuesta.ok) throw new Error("No se pudo consultar tus reservaciones");
        const reservaciones = await respuesta.json();

        if (reservaciones.length === 0) {
            contenedor.innerHTML = `<p>Todavía no tienes reservas activas. Explora nuestras <a href="habitaciones.html" style="color:var(--turquesa); font-weight:600;">habitaciones</a> y encuentra tu próximo oasis.</p>`;
            return;
        }

        contenedor.innerHTML = reservaciones.map(r => `
            <div class="perfil-dato" style="margin-bottom:14px; display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px;">
                <div>
                    <strong>${escaparReserva(r.habitacionTipo)}</strong> — ${escaparReserva(r.hotelNombre)}<br>
                    <span style="color:var(--tinta-suave); font-size:0.9rem;">${r.fechaEntrada} → ${r.fechaSalida} · ${r.huespedes} huésped(es) · $${Number(r.total).toLocaleString("es-MX")} MXN</span>
                </div>
                <div style="display:flex; align-items:center; gap:10px;">
                    ${chipEstadoPerfil(r.estado)}
                    ${r.estado !== "cancelada" ? `<button class="btn btn-secundario btn-pequeno" onclick="cancelarMiReservacion(${r.id})">Cancelar</button>` : ""}
                </div>
            </div>
        `).join("");
    } catch (error) {
        console.error(error);
        contenedor.innerHTML = `<p>No se pudieron cargar tus reservaciones. Verifica el servidor y la base de datos.</p>`;
    }
}

async function cancelarMiReservacion(id) {
    if (!confirm("¿Cancelar esta reservación?")) return;
    try {
        const respuesta = await fetch(`/api/reservaciones/${id}/cancelar`, { method: "PUT" });
        const datos = await respuesta.json();
        if (!respuesta.ok || !datos.ok) {
            alert(datos.mensaje || "No se pudo cancelar la reservación");
            return;
        }
        cargarMisReservaciones();
    } catch (error) {
        console.error(error);
        alert("Error de conexión con el servidor");
    }
}

function escaparReserva(texto) {
    if (texto === null || texto === undefined) return "";
    return String(texto).replaceAll("&", "&amp;").replaceAll("<", "&lt;").replaceAll(">", "&gt;");
}
