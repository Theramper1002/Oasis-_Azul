package com.oasisazul.controller;

import com.oasisazul.dao.DestinoDAO;
import com.oasisazul.model.Destino;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/destinos")
public class DestinoController {

    private final DestinoDAO destinoDAO;

    @Autowired
    public DestinoController(DestinoDAO destinoDAO) {
        this.destinoDAO = destinoDAO;
    }

    @GetMapping
    public ResponseEntity<?> listar() {
        return ResponseEntity.ok(destinoDAO.listarDestinos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtener(@PathVariable int id) {
        Destino destino = destinoDAO.obtenerDestino(id);
        if (destino == null) {
            return ResponseEntity.status(404).body(mensaje(false, "Destino no encontrado"));
        }
        return ResponseEntity.ok(destino);
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Destino destino) {
        if (vacio(destino.getNombre()) || vacio(destino.getRegion())) {
            return ResponseEntity.badRequest().body(mensaje(false, "Nombre y región son obligatorios"));
        }
        int id = destinoDAO.insertarDestino(destino);
        Map<String, Object> resp = mensaje(true, "Destino agregado correctamente");
        resp.put("id", id);
        return ResponseEntity.ok(resp);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> editar(@PathVariable int id, @RequestBody Destino destino) {
        destino.setId(id);
        int filas = destinoDAO.editarDestino(destino);
        if (filas == 0) {
            return ResponseEntity.status(404).body(mensaje(false, "Destino no encontrado"));
        }
        return ResponseEntity.ok(mensaje(true, "Destino actualizado correctamente"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable int id) {
        int filas = destinoDAO.eliminarDestino(id);
        if (filas == 0) {
            return ResponseEntity.status(404).body(mensaje(false, "Destino no encontrado"));
        }
        return ResponseEntity.ok(mensaje(true, "Destino eliminado correctamente"));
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
