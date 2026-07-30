package com.oasisazul.dao;

import com.oasisazul.model.Habitacion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class HabitacionDAO {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public HabitacionDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<Habitacion> ROW_MAPPER = (rs, rowNum) -> {
        Habitacion h = new Habitacion();
        h.setId(rs.getInt("id"));
        h.setHotelId(rs.getInt("hotel_id"));
        h.setTipo(rs.getString("tipo"));
        h.setCapacidad(rs.getInt("capacidad"));
        h.setCamas(rs.getInt("camas"));
        h.setPrecio(rs.getBigDecimal("precio"));
        h.setDescripcion(rs.getString("descripcion"));
        h.setImagen(rs.getString("imagen"));
        try {
            h.setHotelNombre(rs.getString("hotel_nombre"));
        } catch (Exception ignored) {
            // columna no presente cuando no se hace JOIN
        }
        return h;
    };

    public int insertarHabitacion(Habitacion habitacion) {
        String sql = "INSERT INTO habitaciones (hotel_id, tipo, capacidad, camas, precio, descripcion, imagen) VALUES (?,?,?,?,?,?,?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, habitacion.getHotelId());
            ps.setString(2, habitacion.getTipo());
            ps.setInt(3, habitacion.getCapacidad());
            ps.setInt(4, habitacion.getCamas());
            ps.setBigDecimal(5, habitacion.getPrecio());
            ps.setString(6, habitacion.getDescripcion());
            ps.setString(7, habitacion.getImagen());
            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    public List<Habitacion> listarHabitaciones() {
        String sql = "SELECT h.*, ho.nombre AS hotel_nombre FROM habitaciones h " +
                "JOIN hoteles ho ON ho.id = h.hotel_id ORDER BY h.id DESC";
        return jdbcTemplate.query(sql, ROW_MAPPER);
    }

    public Habitacion obtenerHabitacion(int id) {
        List<Habitacion> resultado = jdbcTemplate.query("SELECT * FROM habitaciones WHERE id = ?", ROW_MAPPER, id);
        return resultado.isEmpty() ? null : resultado.get(0);
    }

    public int editarHabitacion(Habitacion habitacion) {
        String sql = "UPDATE habitaciones SET hotel_id=?, tipo=?, capacidad=?, camas=?, precio=?, descripcion=?, imagen=? WHERE id=?";
        return jdbcTemplate.update(sql,
                habitacion.getHotelId(), habitacion.getTipo(), habitacion.getCapacidad(),
                habitacion.getCamas(), habitacion.getPrecio(), habitacion.getDescripcion(),
                habitacion.getImagen(), habitacion.getId());
    }

    public int eliminarHabitacion(int id) {
        return jdbcTemplate.update("DELETE FROM habitaciones WHERE id = ?", id);
    }

    /**
     * Búsqueda con filtros opcionales para la Consulta pública (RF09).
     * Cualquier parámetro puede venir nulo; en ese caso simplemente no se aplica.
     * Si se dan fechaEntrada y fechaSalida, se excluyen las habitaciones que ya
     * tengan una reservación activa que se traslape con ese rango.
     */
    public List<Habitacion> buscar(Integer hotelId, Integer capacidadMinima, java.math.BigDecimal precioMaximo,
                                    java.time.LocalDate fechaEntrada, java.time.LocalDate fechaSalida, String texto) {
        StringBuilder sql = new StringBuilder(
                "SELECT h.*, ho.nombre AS hotel_nombre FROM habitaciones h " +
                "JOIN hoteles ho ON ho.id = h.hotel_id WHERE 1=1 ");
        List<Object> parametros = new java.util.ArrayList<>();

        if (hotelId != null) {
            sql.append("AND h.hotel_id = ? ");
            parametros.add(hotelId);
        }
        if (capacidadMinima != null) {
            sql.append("AND h.capacidad >= ? ");
            parametros.add(capacidadMinima);
        }
        if (precioMaximo != null) {
            sql.append("AND h.precio <= ? ");
            parametros.add(precioMaximo);
        }
        if (texto != null && !texto.isBlank()) {
            sql.append("AND (ho.nombre LIKE ? OR ho.ciudad LIKE ? OR ho.region LIKE ?) ");
            String comodin = "%" + texto.trim() + "%";
            parametros.add(comodin);
            parametros.add(comodin);
            parametros.add(comodin);
        }
        if (fechaEntrada != null && fechaSalida != null) {
            sql.append("AND NOT EXISTS (SELECT 1 FROM reservaciones r WHERE r.habitacion_id = h.id ")
               .append("AND r.estado <> 'cancelada' AND r.fecha_entrada < ? AND r.fecha_salida > ?) ");
            parametros.add(java.sql.Date.valueOf(fechaSalida));
            parametros.add(java.sql.Date.valueOf(fechaEntrada));
        }

        sql.append("ORDER BY h.id DESC");
        return jdbcTemplate.query(sql.toString(), ROW_MAPPER, parametros.toArray());
    }
}
