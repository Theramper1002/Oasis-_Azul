package com.oasisazul.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Controla el acceso a las paginas protegidas y a la API:
 *  - /admin.html                        -> requiere sesion "admin"
 *  - /perfil.html                       -> requiere cualquier sesion iniciada
 *  - /api/auth/**                       -> siempre publico (login/registro/sesion)
 *  - /api/clientes/**                    -> siempre requiere "admin" (datos privados)
 *  - /api/empleados/**                    -> siempre requiere "admin"
 *  - /api/reportes/**                     -> siempre requiere "admin"
 *  - /api/reservaciones/disponibilidad     -> publico (consulta de disponibilidad)
 *  - /api/reservaciones/mias               -> requiere cualquier sesion iniciada
 *  - POST  /api/reservaciones              -> requiere cualquier sesion iniciada (crear reserva)
 *  - PUT   /api/reservaciones/{id}/cancelar -> requiere cualquier sesion iniciada
 *  - el resto de /api/reservaciones         -> requiere "admin" (listar todas, cambiar estado, eliminar)
 *  - POST/PUT/DELETE del resto de la API     -> requiere "admin"
 *  - GET del resto de la API (destinos, hoteles, habitaciones, servicios) -> publico
 */
public class SesionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        String metodo = request.getMethod();
        HttpSession sesion = request.getSession(false);
        String tipoUsuario = sesion != null ? (String) sesion.getAttribute("tipoUsuario") : null;
        boolean haySesion = tipoUsuario != null;
        boolean esAdmin = "admin".equals(tipoUsuario);
        boolean esEscritura = metodo.equals("POST") || metodo.equals("PUT") || metodo.equals("DELETE");

        // --- Paginas HTML protegidas ---
        if (uri.endsWith("/admin.html")) {
            if (!esAdmin) {
                response.sendRedirect("/cuenta.html");
                return false;
            }
            return true;
        }

        if (uri.endsWith("/perfil.html")) {
            if (!haySesion) {
                response.sendRedirect("/cuenta.html");
                return false;
            }
            return true;
        }

        // --- Endpoints de autenticacion: siempre publicos ---
        if (uri.startsWith("/api/auth/")) {
            return true;
        }

        // --- Datos privados: siempre requieren administrador ---
        if (uri.startsWith("/api/clientes") || uri.startsWith("/api/empleados") || uri.startsWith("/api/reportes")) {
            return esAdmin || rechazar(response);
        }

        // --- Reservaciones: reglas mixtas cliente/admin ---
        if (uri.startsWith("/api/reservaciones")) {
            if (uri.endsWith("/disponibilidad")) {
                return true; // consulta publica
            }
            if (uri.endsWith("/mias")) {
                return haySesion || rechazar(response);
            }
            if (uri.endsWith("/cancelar")) {
                return haySesion || rechazar(response);
            }
            if (metodo.equals("POST") && uri.endsWith("/api/reservaciones")) {
                return haySesion || rechazar(response);
            }
            // listar todas, cambiar estado, eliminar -> solo admin
            return esAdmin || rechazar(response);
        }

        // --- Escrituras del resto de la API: solo administrador ---
        if (uri.startsWith("/api/") && esEscritura) {
            return esAdmin || rechazar(response);
        }

        return true;
    }

    private boolean rechazar(HttpServletResponse response) throws java.io.IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"ok\":false,\"mensaje\":\"No tienes permiso para esta accion. Inicia sesion.\"}");
        return false;
    }
}
