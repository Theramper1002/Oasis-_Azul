package com.oasisazul.controller;

import com.oasisazul.dao.ServicioDAO;
import com.oasisazul.model.Servicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/servicios")
public class ServicioController {

    private final ServicioDAO servicioDAO;

    @Autowired
    public ServicioController(ServicioDAO servicioDAO) {
        this.servicioDAO = servicioDAO;
    }

    @GetMapping
    public ResponseEntity<?> listar() {
        return ResponseEntity.ok(servicioDAO.listarServicios());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtener(@PathVariable int id) {
        Servicio servicio = servicioDAO.obtenerServicio(id);
        if (servicio == null) {
            return ResponseEntity.status(404).body(mensaje(false, "Servicio no encontrado"));
        }
        return ResponseEntity.ok(servicio);
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Servicio servicio) {
        if (servicio.getHotelId() <= 0 || vacio(servicio.getNombre())) {
            return ResponseEntity.badRequest().body(mensaje(false, "Hotel y nombre del servicio son obligatorios"));
        }
        int id = servicioDAO.insertarServicio(servicio);
        Map<String, Object> resp = mensaje(true, "Servicio agregado correctamente");
        resp.put("id", id);
        return ResponseEntity.ok(resp);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> editar(@PathVariable int id, @RequestBody Servicio servicio) {
        servicio.setId(id);
        int filas = servicioDAO.editarServicio(servicio);
        if (filas == 0) {
            return ResponseEntity.status(404).body(mensaje(false, "Servicio no encontrado"));
        }
        return ResponseEntity.ok(mensaje(true, "Servicio actualizado correctamente"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable int id) {
        int filas = servicioDAO.eliminarServicio(id);
        if (filas == 0) {
            return ResponseEntity.status(404).body(mensaje(false, "Servicio no encontrado"));
        }
        return ResponseEntity.ok(mensaje(true, "Servicio eliminado correctamente"));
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
