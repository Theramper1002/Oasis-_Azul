package com.oasisazul.controller;

import com.oasisazul.dao.HabitacionDAO;
import com.oasisazul.model.Habitacion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/habitaciones")
public class HabitacionController {

    private final HabitacionDAO habitacionDAO;

    @Autowired
    public HabitacionController(HabitacionDAO habitacionDAO) {
        this.habitacionDAO = habitacionDAO;
    }

    @GetMapping
    public ResponseEntity<?> listar(@RequestParam(required = false) Integer hotelId,
                                     @RequestParam(required = false) Integer capacidadMinima,
                                     @RequestParam(required = false) java.math.BigDecimal precioMaximo,
                                     @RequestParam(required = false) String entrada,
                                     @RequestParam(required = false) String salida,
                                     @RequestParam(required = false) String texto) {
        boolean hayFiltros = hotelId != null || capacidadMinima != null || precioMaximo != null
                || (texto != null && !texto.isBlank())
                || (entrada != null && !entrada.isBlank() && salida != null && !salida.isBlank());

        if (!hayFiltros) {
            return ResponseEntity.ok(habitacionDAO.listarHabitaciones());
        }

        java.time.LocalDate fechaEntrada = null;
        java.time.LocalDate fechaSalida = null;
        try {
            if (entrada != null && !entrada.isBlank()) fechaEntrada = java.time.LocalDate.parse(entrada);
            if (salida != null && !salida.isBlank()) fechaSalida = java.time.LocalDate.parse(salida);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(mensaje(false, "Formato de fecha inválido"));
        }

        return ResponseEntity.ok(habitacionDAO.buscar(hotelId, capacidadMinima, precioMaximo, fechaEntrada, fechaSalida, texto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtener(@PathVariable int id) {
        Habitacion habitacion = habitacionDAO.obtenerHabitacion(id);
        if (habitacion == null) {
            return ResponseEntity.status(404).body(mensaje(false, "Habitación no encontrada"));
        }
        return ResponseEntity.ok(habitacion);
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Habitacion habitacion) {
        if (habitacion.getHotelId() <= 0 || vacio(habitacion.getTipo()) || habitacion.getCapacidad() <= 0) {
            return ResponseEntity.badRequest().body(mensaje(false, "Hotel, tipo y capacidad son obligatorios"));
        }
        int id = habitacionDAO.insertarHabitacion(habitacion);
        Map<String, Object> resp = mensaje(true, "Habitación agregada correctamente");
        resp.put("id", id);
        return ResponseEntity.ok(resp);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> editar(@PathVariable int id, @RequestBody Habitacion habitacion) {
        habitacion.setId(id);
        int filas = habitacionDAO.editarHabitacion(habitacion);
        if (filas == 0) {
            return ResponseEntity.status(404).body(mensaje(false, "Habitación no encontrada"));
        }
        return ResponseEntity.ok(mensaje(true, "Habitación actualizada correctamente"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable int id) {
        int filas = habitacionDAO.eliminarHabitacion(id);
        if (filas == 0) {
            return ResponseEntity.status(404).body(mensaje(false, "Habitación no encontrada"));
        }
        return ResponseEntity.ok(mensaje(true, "Habitación eliminada correctamente"));
    }

    private boolean vacio(String s) {
        return s == null || s.trim().isEmpty();
    }

    private Map<String, Object> mensaje(boolean ok, String texto) {
        Map<String, Object> m = new HashMap<>();
        m.put("ok", ok);
        m.put("mensaje", texto);
        return m;
    }
}
