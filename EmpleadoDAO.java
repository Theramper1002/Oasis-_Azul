package com.oasisazul.dao;

import com.oasisazul.model.Empleado;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class EmpleadoDAO {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public EmpleadoDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<Empleado> ROW_MAPPER = (rs, rowNum) -> {
        Empleado e = new Empleado();
        e.setId(rs.getInt("id"));
        e.setNombre(rs.getString("nombre"));
        e.setPuesto(rs.getString("puesto"));
        e.setHotelId(rs.getInt("hotel_id"));
        e.setTelefono(rs.getString("telefono"));
        e.setEmail(rs.getString("email"));
        if (rs.getDate("fecha_contratacion") != null) {
            e.setFechaContratacion(rs.getDate("fecha_contratacion").toLocalDate());
        }
        try {
            e.setHotelNombre(rs.getString("hotel_nombre"));
        } catch (Exception ignored) {
            // columna no presente cuando no se hace JOIN
        }
        return e;
    };

    public int insertarEmpleado(Empleado empleado) {
        String sql = "INSERT INTO empleados (nombre, puesto, hotel_id, telefono, email, fecha_contratacion) VALUES (?,?,?,?,?,?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, empleado.getNombre());
            ps.setString(2, empleado.getPuesto());
            ps.setInt(3, empleado.getHotelId());
            ps.setString(4, empleado.getTelefono());
            ps.setString(5, empleado.getEmail());
            ps.setDate(6, empleado.getFechaContratacion() != null ? Date.valueOf(empleado.getFechaContratacion()) : null);
            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    public List<Empleado> listarEmpleados() {
        String sql = "SELECT e.*, h.nombre AS hotel_nombre FROM empleados e " +
                "JOIN hoteles h ON h.id = e.hotel_id ORDER BY e.id DESC";
        return jdbcTemplate.query(sql, ROW_MAPPER);
    }

    public Empleado obtenerEmpleado(int id) {
        List<Empleado> resultado = jdbcTemplate.query("SELECT * FROM empleados WHERE id = ?", ROW_MAPPER, id);
        return resultado.isEmpty() ? null : resultado.get(0);
    }

    public int editarEmpleado(Empleado empleado) {
        String sql = "UPDATE empleados SET nombre=?, puesto=?, hotel_id=?, telefono=?, email=?, fecha_contratacion=? WHERE id=?";
        return jdbcTemplate.update(sql,
                empleado.getNombre(), empleado.getPuesto(), empleado.getHotelId(),
                empleado.getTelefono(), empleado.getEmail(),
                empleado.getFechaContratacion() != null ? Date.valueOf(empleado.getFechaContratacion()) : null,
                empleado.getId());
    }

    public int eliminarEmpleado(int id) {
        return jdbcTemplate.update("DELETE FROM empleados WHERE id = ?", id);
    }
}
