package com.oasisazul.controller;

import com.oasisazul.dao.HotelDAO;
import com.oasisazul.model.Hotel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/hoteles")
public class HotelController {

    private final HotelDAO hotelDAO;

    @Autowired
    public HotelController(HotelDAO hotelDAO) {
        this.hotelDAO = hotelDAO;
    }

    @GetMapping
    public ResponseEntity<?> listar() {
        return ResponseEntity.ok(hotelDAO.listarHoteles());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtener(@PathVariable int id) {
        Hotel hotel = hotelDAO.obtenerHotel(id);
        if (hotel == null) {
            return ResponseEntity.status(404).body(mensaje(false, "Hotel no encontrado"));
        }
        return ResponseEntity.ok(hotel);
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Hotel hotel) {
        if (vacio(hotel.getNombre()) || vacio(hotel.getCiudad()) || vacio(hotel.getTelefono())) {
            return ResponseEntity.badRequest().body(mensaje(false, "Nombre, ciudad y teléfono son obligatorios"));
        }
        int id = hotelDAO.insertarHotel(hotel);
        Map<String, Object> resp = mensaje(true, "Hotel agregado correctamente");
        resp.put("id", id);
        return ResponseEntity.ok(resp);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> editar(@PathVariable int id, @RequestBody Hotel hotel) {
        hotel.setId(id);
        int filas = hotelDAO.editarHotel(hotel);
        if (filas == 0) {
            return ResponseEntity.status(404).body(mensaje(false, "Hotel no encontrado"));
        }
        return ResponseEntity.ok(mensaje(true, "Hotel actualizado correctamente"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable int id) {
        int filas = hotelDAO.eliminarHotel(id);
        if (filas == 0) {
            return ResponseEntity.status(404).body(mensaje(false, "Hotel no encontrado"));
        }
        return ResponseEntity.ok(mensaje(true, "Hotel eliminado correctamente"));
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
