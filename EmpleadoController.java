package com.oasisazul.controller;

import com.oasisazul.dao.EmpleadoDAO;
import com.oasisazul.model.Empleado;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/empleados")
public class EmpleadoController {

    private final EmpleadoDAO empleadoDAO;

    @Autowired
    public EmpleadoController(EmpleadoDAO empleadoDAO) {
        this.empleadoDAO = empleadoDAO;
    }

    @GetMapping
    public ResponseEntity<?> listar() {
        return ResponseEntity.ok(empleadoDAO.listarEmpleados());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtener(@PathVariable int id) {
        Empleado empleado = empleadoDAO.obtenerEmpleado(id);
        if (empleado == null) {
            return ResponseEntity.status(404).body(mensaje(false, "Empleado no encontrado"));
        }
        return ResponseEntity.ok(empleado);
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Empleado empleado) {
        if (vacio(empleado.getNombre()) || vacio(empleado.getPuesto()) || vacio(empleado.getTelefono()) || empleado.getHotelId() <= 0) {
            return ResponseEntity.badRequest().body(mensaje(false, "Nombre, puesto, hotel y teléfono son obligatorios"));
        }
        int id = empleadoDAO.insertarEmpleado(empleado);
        Map<String, Object> resp = mensaje(true, "Empleado agregado correctamente");
        resp.put("id", id);
        return ResponseEntity.ok(resp);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> editar(@PathVariable int id, @RequestBody Empleado empleado) {
        empleado.setId(id);
        if (vacio(empleado.getNombre()) || vacio(empleado.getPuesto()) || vacio(empleado.getTelefono()) || empleado.getHotelId() <= 0) {
            return ResponseEntity.badRequest().body(mensaje(false, "Nombre, puesto, hotel y teléfono son obligatorios"));
        }
        int filas = empleadoDAO.editarEmpleado(empleado);
        if (filas == 0) {
            return ResponseEntity.status(404).body(mensaje(false, "Empleado no encontrado"));
        }
        return ResponseEntity.ok(mensaje(true, "Empleado actualizado correctamente"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable int id) {
        int filas = empleadoDAO.eliminarEmpleado(id);
        if (filas == 0) {
            return ResponseEntity.status(404).body(mensaje(false, "Empleado no encontrado"));
        }
        return ResponseEntity.ok(mensaje(true, "Empleado eliminado correctamente"));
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
