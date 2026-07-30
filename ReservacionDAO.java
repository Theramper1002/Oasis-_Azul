package com.oasisazul.dao;

import com.oasisazul.model.Reservacion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

@Repository
public class ReservacionDAO {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public ReservacionDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final String SELECT_CON_JOIN =
            "SELECT r.*, c.nombre AS cliente_nombre, h.tipo AS habitacion_tipo, ho.nombre AS hotel_nombre " +
            "FROM reservaciones r " +
            "JOIN clientes c ON c.id = r.cliente_id " +
            "JOIN habitaciones h ON h.id = r.habitacion_id " +
            "JOIN hoteles ho ON ho.id = h.hotel_id ";

    private static final RowMapper<Reservacion> ROW_MAPPER = (rs, rowNum) -> {
        Reservacion r = new Reservacion();
        r.setId(rs.getInt("id"));
        r.setClienteId(rs.getInt("cliente_id"));
        r.setHabitacionId(rs.getInt("habitacion_id"));
        r.setFechaEntrada(rs.getDate("fecha_entrada").toLocalDate());
        r.setFechaSalida(rs.getDate("fecha_salida").toLocalDate());
        r.setHuespedes(rs.getInt("huespedes"));
        r.setNoches(rs.getInt("noches"));
        r.setTotal(rs.getBigDecimal("total"));
        r.setEstado(rs.getString("estado"));
        if (rs.getTimestamp("fecha_creacion") != null) {
            r.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
        }
        try {
            r.setClienteNombre(rs.getString("cliente_nombre"));
            r.setHabitacionTipo(rs.getString("habitacion_tipo"));
            r.setHotelNombre(rs.getString("hotel_nombre"));
        } catch (Exception ignored) {
            // columnas no presentes cuando no se hace JOIN
        }
        return r;
    };

    public int insertarReservacion(Reservacion reservacion) {
        String sql = "INSERT INTO reservaciones (cliente_id, habitacion_id, fecha_entrada, fecha_salida, huespedes, noches, total, estado) " +
                "VALUES (?,?,?,?,?,?,?,?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, reservacion.getClienteId());
            ps.setInt(2, reservacion.getHabitacionId());
            ps.setDate(3, Date.valueOf(reservacion.getFechaEntrada()));
            ps.setDate(4, Date.valueOf(reservacion.getFechaSalida()));
            ps.setInt(5, reservacion.getHuespedes());
            ps.setInt(6, reservacion.getNoches());
            ps.setBigDecimal(7, reservacion.getTotal());
            ps.setString(8, reservacion.getEstado());
            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    public List<Reservacion> listarTodas() {
        return jdbcTemplate.query(SELECT_CON_JOIN + "ORDER BY r.fecha_creacion DESC", ROW_MAPPER);
    }

    public List<Reservacion> listarPorCliente(int clienteId) {
        return jdbcTemplate.query(SELECT_CON_JOIN + "WHERE r.cliente_id = ? ORDER BY r.fecha_creacion DESC", ROW_MAPPER, clienteId);
    }

    public Reservacion obtenerReservacion(int id) {
        List<Reservacion> resultado = jdbcTemplate.query(SELECT_CON_JOIN + "WHERE r.id = ?", ROW_MAPPER, id);
        return resultado.isEmpty() ? null : resultado.get(0);
    }

    public int actualizarEstado(int id, String estado) {
        return jdbcTemplate.update("UPDATE reservaciones SET estado = ? WHERE id = ?", estado, id);
    }

    public int eliminarReservacion(int id) {
        return jdbcTemplate.update("DELETE FROM reservaciones WHERE id = ?", id);
    }

    /**
     * Verifica si una habitación está libre en el rango de fechas dado.
     * Dos rangos se traslapan si (entradaExistente < salidaNueva) Y (salidaExistente > entradaNueva).
     * Las reservaciones canceladas no cuentan para el traslape.
     */
    public boolean estaDisponible(int habitacionId, LocalDate entrada, LocalDate salida, Integer excluirReservacionId) {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM reservaciones WHERE habitacion_id = ? AND estado <> 'cancelada' " +
                "AND fecha_entrada < ? AND fecha_salida > ?");
        Object[] parametros;

        if (excluirReservacionId != null) {
            sql.append(" AND id <> ?");
            parametros = new Object[]{habitacionId, Date.valueOf(salida), Date.valueOf(entrada), excluirReservacionId};
        } else {
            parametros = new Object[]{habitacionId, Date.valueOf(salida), Date.valueOf(entrada)};
        }

        Integer traslapes = jdbcTemplate.queryForObject(sql.toString(), Integer.class, parametros);
        return traslapes == null || traslapes == 0;
    }
}
