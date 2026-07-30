document.addEventListener("DOMContentLoaded", () => {

    // ---------- Tabs principales: Iniciar sesión / Crear cuenta ----------
    const tabsPrincipales = document.getElementById("tabs-principales");
    const panelLogin = document.getElementById("panel-login");
    const panelRegistro = document.getElementById("panel-registro");

    tabsPrincipales.addEventListener("click", (evento) => {
        const boton = evento.target.closest("button");
        if (!boton) return;

        tabsPrincipales.querySelectorAll("button").forEach(b => b.classList.remove("activo"));
        boton.classList.add("activo");

        const mostrarLogin = boton.dataset.panel === "panel-login";
        panelLogin.classList.toggle("oculto", !mostrarLogin);
        panelRegistro.classList.toggle("oculto", mostrarLogin);
    });

    // Si llegamos con #registro (enlace desde otras páginas), abrir esa pestaña
    if (window.location.hash === "#registro") {
        tabsPrincipales.querySelector('[data-panel="panel-registro"]').click();
    }

    // ---------- Tabs de rol: Cliente / Administrador ----------
    const tabsRol = document.getElementById("tabs-rol");
    const formCliente = document.getElementById("form-login-cliente");
    const formAdmin = document.getElementById("form-login-admin");

    tabsRol.addEventListener("click", (evento) => {
        const boton = evento.target.closest("button");
        if (!boton) return;

        tabsRol.querySelectorAll("button").forEach(b => b.classList.remove("activo"));
        boton.classList.add("activo");

        const esCliente = boton.dataset.rol === "cliente";
        formCliente.classList.toggle("oculto", !esCliente);
        formAdmin.classList.toggle("oculto", esCliente);
        ocultarMensaje("mensaje-login");
    });

    // ---------- Envío: login cliente ----------
    formCliente.addEventListener("submit", async (evento) => {
        evento.preventDefault();
        const email = document.getElementById("lc-email").value.trim();
        const password = document.getElementById("lc-password").value;

        await enviarLogin("/api/auth/login-cliente", { email, password });
    });

    // ---------- Envío: login administrador ----------
    formAdmin.addEventListener("submit", async (evento) => {
        evento.preventDefault();
        const usuario = document.getElementById("la-usuario").value.trim();
        const password = document.getElementById("la-password").value;

        await enviarLogin("/api/auth/login-admin", { usuario, password });
    });

    async function enviarLogin(url, cuerpo) {
        try {
            const respuesta = await fetch(url, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(cuerpo)
            });
            const datos = await respuesta.json();

            if (!respuesta.ok || !datos.ok) {
                mostrarMensaje("mensaje-login", datos.mensaje || "No se pudo iniciar sesión", "error");
                return;
            }

            mostrarMensaje("mensaje-login", datos.mensaje, "exito");
            setTimeout(() => { window.location.href = datos.redirect || "/"; }, 500);
        } catch (error) {
            console.error(error);
            mostrarMensaje("mensaje-login", "Error de conexión con el servidor", "error");
        }
    }

    // ---------- Envío: registro ----------
    document.getElementById("form-registro").addEventListener("submit", async (evento) => {
        evento.preventDefault();

        const cuerpo = {
            nombre: document.getElementById("rc-nombre").value.trim(),
            email: document.getElementById("rc-email").value.trim(),
            password: document.getElementById("rc-password").value,
            pais: document.getElementById("rc-pais").value.trim(),
            telefono: document.getElementById("rc-telefono").value.trim()
        };

        try {
            const respuesta = await fetch("/api/auth/registro", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(cuerpo)
            });
            const datos = await respuesta.json();

            if (!respuesta.ok || !datos.ok) {
                mostrarMensaje("mensaje-registro", datos.mensaje || "No se pudo crear la cuenta", "error");
                return;
            }

            mostrarMensaje("mensaje-registro", datos.mensaje, "exito");
            document.getElementById("form-registro").reset();
        } catch (error) {
            console.error(error);
            mostrarMensaje("mensaje-registro", "Error de conexión con el servidor", "error");
        }
    });

    function mostrarMensaje(id, texto, tipo) {
        const el = document.getElementById(id);
        el.textContent = texto;
        el.className = `mensaje-formulario visible ${tipo}`;
    }

    function ocultarMensaje(id) {
        const el = document.getElementById(id);
        el.className = "mensaje-formulario";
    }
});
