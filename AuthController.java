package com.oasisazul.controller;

import com.oasisazul.dao.AdministradorDAO;
import com.oasisazul.dao.ClienteDAO;
import com.oasisazul.model.Administrador;
import com.oasisazul.model.Cliente;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final ClienteDAO clienteDAO;
    private final AdministradorDAO administradorDAO;

    @Autowired
    public AuthController(ClienteDAO clienteDAO, AdministradorDAO administradorDAO) {
        this.clienteDAO = clienteDAO;
        this.administradorDAO = administradorDAO;
    }

    // ==========================================================
    // LOGIN CLIENTE
    // ==========================================================
    @PostMapping("/login-cliente")
    public ResponseEntity<?> loginCliente(@RequestBody Map<String, String> body, HttpServletRequest request) {
        String email = body.get("email");
        String password = body.get("password");

        Cliente cliente = clienteDAO.obtenerPorEmail(email);
        if (cliente == null || !cliente.getPassword().equals(password)) {
            return ResponseEntity.status(401).body(mensaje(false, "Correo o contraseña incorrectos"));
        }

        HttpSession sesion = request.getSession(true);
        sesion.setAttribute("tipoUsuario", "cliente");
        sesion.setAttribute("clienteId", cliente.getId());
        sesion.setAttribute("nombreUsuario", cliente.getNombre());

        Map<String, Object> resp = mensaje(true, "Bienvenido, " + cliente.getNombre());
        resp.put("redirect", "/perfil.html");
        return ResponseEntity.ok(resp);
    }

    // ==========================================================
    // LOGIN ADMINISTRADOR
    // ==========================================================
    @PostMapping("/login-admin")
    public ResponseEntity<?> loginAdmin(@RequestBody Map<String, String> body, HttpServletRequest request) {
        String usuario = body.get("usuario");
        String password = body.get("password");

        Administrador admin = administradorDAO.obtenerPorUsuario(usuario);
        if (admin == null || !admin.getPassword().equals(password)) {
            return ResponseEntity.status(401).body(mensaje(false, "Usuario o contraseña incorrectos"));
        }

        HttpSession sesion = request.getSession(true);
        sesion.setAttribute("tipoUsuario", "admin");
        sesion.setAttribute("adminId", admin.getId());
        sesion.setAttribute("nombreUsuario", admin.getNombre());

        Map<String, Object> resp = mensaje(true, "Bienvenido, " + admin.getNombre());
        resp.put("redirect", "/admin.html");
        return ResponseEntity.ok(resp);
    }

    // ==========================================================
    // REGISTRO DE CLIENTE NUEVO
    // ==========================================================
    @PostMapping("/registro")
    public ResponseEntity<?> registro(@RequestBody Cliente cliente) {
        if (vacio(cliente.getNombre()) || vacio(cliente.getEmail()) || vacio(cliente.getPassword())
                || vacio(cliente.getPais()) || vacio(cliente.getTelefono())) {
            return ResponseEntity.badRequest().body(mensaje(false, "Todos los campos son obligatorios"));
        }
        if (clienteDAO.obtenerPorEmail(cliente.getEmail()) != null) {
            return ResponseEntity.status(409).body(mensaje(false, "Ya existe una cuenta con ese correo"));
        }
        clienteDAO.insertarCliente(cliente);
        return ResponseEntity.ok(mensaje(true, "Cuenta creada correctamente, ya puedes iniciar sesión"));
    }

    // ==========================================================
    // SESION ACTUAL
    // ==========================================================
    @GetMapping("/sesion")
    public ResponseEntity<?> sesionActual(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        Map<String, Object> resp = new HashMap<>();

        if (sesion == null || sesion.getAttribute("tipoUsuario") == null) {
            resp.put("autenticado", false);
            return ResponseEntity.ok(resp);
        }

        resp.put("autenticado", true);
        resp.put("tipoUsuario", sesion.getAttribute("tipoUsuario"));
        resp.put("nombreUsuario", sesion.getAttribute("nombreUsuario"));
        return ResponseEntity.ok(resp);
    }

    // ==========================================================
    // PERFIL DEL CLIENTE AUTENTICADO
    // ==========================================================
    @GetMapping("/perfil")
    public ResponseEntity<?> perfil(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion == null || !"cliente".equals(sesion.getAttribute("tipoUsuario"))) {
            return ResponseEntity.status(401).body(mensaje(false, "No has iniciado sesión como cliente"));
        }

        int clienteId = (int) sesion.getAttribute("clienteId");
        Cliente cliente = clienteDAO.obtenerCliente(clienteId);
        if (cliente == null) {
            return ResponseEntity.status(404).body(mensaje(false, "Cliente no encontrado"));
        }
        cliente.setPassword(null);
        return ResponseEntity.ok(cliente);
    }

    // ==========================================================
    // LOGOUT
    // ==========================================================
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
        return ResponseEntity.ok(mensaje(true, "Sesión cerrada"));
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
