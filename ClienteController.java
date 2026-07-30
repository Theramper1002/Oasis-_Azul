package com.oasisazul.controller;

import com.oasisazul.dao.ClienteDAO;
import com.oasisazul.model.Cliente;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteDAO clienteDAO;

    @Autowired
    public ClienteController(ClienteDAO clienteDAO) {
        this.clienteDAO = clienteDAO;
    }

    // GET /api/clientes -> listar todos (solo admin, filtrado por el interceptor)
    @GetMapping
    public ResponseEntity<?> listar() {
        List<Cliente> clientes = clienteDAO.listarClientes();
        // nunca se expone el password al frontend
        clientes.forEach(c -> c.setPassword(null));
        return ResponseEntity.ok(clientes);
    }

    // GET /api/clientes/{id} -> obtener uno
    @GetMapping("/{id}")
    public ResponseEntity<?> obtener(@PathVariable int id) {
        Cliente cliente = clienteDAO.obtenerCliente(id);
        if (cliente == null) {
            return ResponseEntity.status(404).body(mensaje(false, "Cliente no encontrado"));
        }
        cliente.setPassword(null);
        return ResponseEntity.ok(cliente);
    }

    // POST /api/clientes -> crear (alta manual desde el panel admin)
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Cliente cliente) {
        if (vacio(cliente.getNombre()) || vacio(cliente.getEmail()) || vacio(cliente.getPais()) || vacio(cliente.getTelefono())) {
            return ResponseEntity.badRequest().body(mensaje(false, "Todos los campos son obligatorios"));
        }
        if (clienteDAO.obtenerPorEmail(cliente.getEmail()) != null) {
            return ResponseEntity.status(409).body(mensaje(false, "Ya existe un cliente con ese correo"));
        }
        if (vacio(cliente.getPassword())) {
            cliente.setPassword("oasis1234"); // password temporal si el admin no la define
        }
        int id = clienteDAO.insertarCliente(cliente);
        Map<String, Object> resp = mensaje(true, "Cliente agregado correctamente");
        resp.put("id", id);
        return ResponseEntity.ok(resp);
    }

    // PUT /api/clientes/{id} -> editar
    @PutMapping("/{id}")
    public ResponseEntity<?> editar(@PathVariable int id, @RequestBody Cliente cliente) {
        cliente.setId(id);
        if (vacio(cliente.getNombre()) || vacio(cliente.getEmail()) || vacio(cliente.getPais()) || vacio(cliente.getTelefono())) {
            return ResponseEntity.badRequest().body(mensaje(false, "Todos los campos son obligatorios"));
        }
        int filas = clienteDAO.editarCliente(cliente);
        if (filas == 0) {
            return ResponseEntity.status(404).body(mensaje(false, "Cliente no encontrado"));
        }
        return ResponseEntity.ok(mensaje(true, "Cliente actualizado correctamente"));
    }

    // DELETE /api/clientes/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable int id) {
        int filas = clienteDAO.eliminarCliente(id);
        if (filas == 0) {
            return ResponseEntity.status(404).body(mensaje(false, "Cliente no encontrado"));
        }
        return ResponseEntity.ok(mensaje(true, "Cliente eliminado correctamente"));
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
