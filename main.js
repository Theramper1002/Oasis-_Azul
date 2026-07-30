// =====================================================================
// Comportamiento compartido por todas las páginas públicas:
// menú hamburguesa + estado de sesión en la navbar.
// =====================================================================

document.addEventListener("DOMContentLoaded", () => {
    const botonHamburger = document.getElementById("hamburger-btn");
    const menu = document.getElementById("nav-menu");

    if (botonHamburger && menu) {
        botonHamburger.addEventListener("click", () => {
            botonHamburger.classList.toggle("activo");
            menu.classList.toggle("abierto");
        });
    }

    actualizarNavCuenta();
});

async function actualizarNavCuenta() {
    const enlaceCuenta = document.getElementById("enlace-cuenta");
    if (!enlaceCuenta) return;

    try {
        const respuesta = await fetch("/api/auth/sesion");
        const datos = await respuesta.json();

        if (datos.autenticado) {
            if (datos.tipoUsuario === "admin") {
                enlaceCuenta.textContent = "Panel admin";
                enlaceCuenta.href = "/admin.html";
            } else {
                enlaceCuenta.textContent = "Mi cuenta";
                enlaceCuenta.href = "/perfil.html";
            }
        } else {
            enlaceCuenta.textContent = "Iniciar sesión";
            enlaceCuenta.href = "/cuenta.html";
        }
    } catch (error) {
        console.error("No se pudo consultar la sesión", error);
    }
}
