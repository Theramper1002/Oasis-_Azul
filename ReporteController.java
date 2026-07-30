package com.oasisazul.controller;

import com.oasisazul.dao.*;
import com.oasisazul.model.Reservacion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Resumen general del sistema para el panel de administración (RF09 - Consulta).
 * Solo administradores pueden acceder (regla genérica del SesionInterceptor).
 */
@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

    private final ClienteDAO clienteDAO;
    private final HotelDAO hotelDAO;
    private final HabitacionDAO habitacionDAO;
    private final DestinoDAO destinoDAO;
    private final EmpleadoDAO empleadoDAO;
    private final ReservacionDAO reservacionDAO;

    @Autowired
    public ReporteController(ClienteDAO clienteDAO, HotelDAO hotelDAO, HabitacionDAO habitacionDAO,
                              DestinoDAO destinoDAO, EmpleadoDAO empleadoDAO, ReservacionDAO reservacionDAO) {
        this.clienteDAO = clienteDAO;
        this.hotelDAO = hotelDAO;
        this.habitacionDAO = habitacionDAO;
        this.destinoDAO = destinoDAO;
        this.empleadoDAO = empleadoDAO;
        this.reservacionDAO = reservacionDAO;
    }

    @GetMapping("/resumen")
    public ResponseEntity<?> resumen() {
        List<Reservacion> reservaciones = reservacionDAO.listarTodas();

        long pendientes = reservaciones.stream().filter(r -> "pendiente".equals(r.getEstado())).count();
        long confirmadas = reservaciones.stream().filter(r -> "confirmada".equals(r.getEstado())).count();
        long canceladas = reservaciones.stream().filter(r -> "cancelada".equals(r.getEstado())).count();

        BigDecimal ingresos = reservaciones.stream()
                .filter(r -> "confirmada".equals(r.getEstado()))
                .map(Reservacion::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> resp = new HashMap<>();
        resp.put("totalClientes", clienteDAO.listarClientes().size());
        resp.put("totalHoteles", hotelDAO.listarHoteles().size());
        resp.put("totalHabitaciones", habitacionDAO.listarHabitaciones().size());
        resp.put("totalDestinos", destinoDAO.listarDestinos().size());
        resp.put("totalEmpleados", empleadoDAO.listarEmpleados().size());
        resp.put("reservacionesPendientes", pendientes);
        resp.put("reservacionesConfirmadas", confirmadas);
        resp.put("reservacionesCanceladas", canceladas);
        resp.put("ingresosConfirmados", ingresos);
        resp.put("ultimasReservaciones", reservaciones.stream().limit(5).toList());

        return ResponseEntity.ok(resp);
    }
}
