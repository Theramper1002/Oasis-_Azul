package com.oasisazul.controller;

import com.oasisazul.dao.HabitacionDAO;
import com.oasisazul.dao.ReservacionDAO;
import com.oasisazul.model.Habitacion;
import com.oasisazul.model.Reservacion;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/reservaciones")
public class ReservacionController {

    private final ReservacionDAO reservacionDAO;
    private final HabitacionDAO habitacionDAO;

    @Autowired
    public ReservacionController(ReservacionDAO reservacionDAO, HabitacionDAO habitacionDAO) {
        this.reservacionDAO = reservacionDAO;
        this.habitacionDAO = habitacionDAO;
    }

    // ==========================================================
    // CREAR RESERVACIÓN (cliente autenticado)
    // ==========================================================
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Map<String, Object> cuerpo, HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion == null || sesion.getAttribute("clienteId") == null) {
            return ResponseEntity.status(401).body(mensaje(false, "Debes iniciar sesión como cliente para reservar"));
        }
        int clienteId = (int) sesion.getAttribute("clienteId");

        int habitacionId;
        LocalDate entrada;
        LocalDate salida;
        int huespedes;
        try {
            habitacionId = Integer.parseInt(String.valueOf(cuerpo.get("habitacionId")));
            entrada = LocalDate.parse(String.valueOf(cuerpo.get("fechaEntrada")));
            salida = LocalDate.parse(String.valueOf(cuerpo.get("fechaSalida")));
            huespedes = cuerpo.get("huespedes") != null ? Integer.parseInt(String.valueOf(cuerpo.get("huespedes"))) : 1;
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(mensaje(false, "Datos de reservación inválidos"));
        }

        if (!salida.isAfter(entrada)) {
            return ResponseEntity.badRequest().body(mensaje(false, "La fecha de salida debe ser posterior a la de entrada"));
        }
        if (entrada.isBefore(LocalDate.now())) {
            return ResponseEntity.badRequest().body(mensaje(false, "La fecha de entrada no puede ser en el pasado"));
        }

        Habitacion habitacion = habitacionDAO.obtenerHabitacion(habitacionId);
        if (habitacion == null) {
            return ResponseEntity.status(404).body(mensaje(false, "La habitación seleccionada no existe"));
        }
        if (huespedes > habitacion.getCapacidad()) {
            return ResponseEntity.badRequest().body(mensaje(false, "Esta habitación admite máximo " + habitacion.getCapacidad() + " huéspedes"));
        }
        if (!reservacionDAO.estaDisponible(habitacionId, entrada, salida, null)) {
            return ResponseEntity.status(409).body(mensaje(false, "La habitación ya está reservada en esas fechas"));
        }

        long noches = ChronoUnit.DAYS.between(entrada, salida);
        BigDecimal total = habitacion.getPrecio().multiply(BigDecimal.valueOf(noches));

        Reservacion reservacion = new Reservacion();
        reservacion.setClienteId(clienteId);
        reservacion.setHabitacionId(habitacionId);
        reservacion.setFechaEntrada(entrada);
        reservacion.setFechaSalida(salida);
        reservacion.setHuespedes(huespedes);
        reservacion.setNoches((int) noches);
        reservacion.setTotal(total);
        reservacion.setEstado("pendiente");

        int id = reservacionDAO.insertarReservacion(reservacion);

        Map<String, Object> resp = mensaje(true, "Reservación creada correctamente. Quedó pendiente de confirmación.");
        resp.put("id", id);
        resp.put("noches", noches);
        resp.put("total", total);
        return ResponseEntity.ok(resp);
    }

    // ==========================================================
    // MIS RESERVACIONES (cliente autenticado)
    // ==========================================================
    @GetMapping("/mias")
    public ResponseEntity<?> misReservaciones(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion == null || sesion.getAttribute("clienteId") == null) {
            return ResponseEntity.status(401).body(mensaje(false, "No has iniciado sesión como cliente"));
        }
        int clienteId = (int) sesion.getAttribute("clienteId");
        return ResponseEntity.ok(reservacionDAO.listarPorCliente(clienteId));
    }

    // ==========================================================
    // TODAS LAS RESERVACIONES (administrador)
    // ==========================================================
    @GetMapping
    public ResponseEntity<?> listarTodas() {
        return ResponseEntity.ok(reservacionDAO.listarTodas());
    }

    // ==========================================================
    // CAMBIAR ESTADO (administrador): confirmar / cancelar
    // ==========================================================
    @PutMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable int id, @RequestBody Map<String, String> cuerpo) {
        String estado = cuerpo.get("estado");
        if (estado == null || !(estado.equals("pendiente") || estado.equals("confirmada") || estado.equals("cancelada"))) {
            return ResponseEntity.badRequest().body(mensaje(false, "Estado inválido"));
        }
        int filas = reservacionDAO.actualizarEstado(id, estado);
        if (filas == 0) {
            return ResponseEntity.status(404).body(mensaje(false, "Reservación no encontrada"));
        }
        return ResponseEntity.ok(mensaje(true, "Reservación actualizada a " + estado));
    }

    // ==========================================================
    // CANCELAR MI PROPIA RESERVACIÓN (cliente autenticado)
    // ==========================================================
    @PutMapping("/{id}/cancelar")
    public ResponseEntity<?> cancelarPropia(@PathVariable int id, HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion == null || sesion.getAttribute("clienteId") == null) {
            return ResponseEntity.status(401).body(mensaje(false, "No has iniciado sesión como cliente"));
        }
        int clienteId = (int) sesion.getAttribute("clienteId");

        Reservacion reservacion = reservacionDAO.obtenerReservacion(id);
        if (reservacion == null || reservacion.getClienteId() != clienteId) {
            return ResponseEntity.status(404).body(mensaje(false, "Reservación no encontrada"));
        }
        reservacionDAO.actualizarEstado(id, "cancelada");
        return ResponseEntity.ok(mensaje(true, "Tu reservación fue cancelada"));
    }

    // ==========================================================
    // ELIMINAR (administrador)
    // ==========================================================
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable int id) {
        int filas = reservacionDAO.eliminarReservacion(id);
        if (filas == 0) {
            return ResponseEntity.status(404).body(mensaje(false, "Reservación no encontrada"));
        }
        return ResponseEntity.ok(mensaje(true, "Reservación eliminada correctamente"));
    }

    // ==========================================================
    // CONSULTA DE DISPONIBILIDAD (pública, RF09)
    // ==========================================================
    @GetMapping("/disponibilidad")
    public ResponseEntity<?> disponibilidad(@RequestParam int habitacionId,
                                             @RequestParam String entrada,
                                             @RequestParam String salida) {
        try {
            boolean disponible = reservacionDAO.estaDisponible(habitacionId, LocalDate.parse(entrada), LocalDate.parse(salida), null);
            Map<String, Object> resp = new HashMap<>();
            resp.put("disponible", disponible);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(mensaje(false, "Fechas inválidas"));
        }
    }

    private Map<String, Object> mensaje(boolean ok, String texto) {
        Map<String, Object> m = new HashMap<>();
        m.put("ok", ok);
        m.put("mensaje", texto);
        return m;
    }
}
