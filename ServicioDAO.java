package com.oasisazul.dao;

import com.oasisazul.model.Servicio;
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
public class ServicioDAO {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public ServicioDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<Servicio> ROW_MAPPER = (rs, rowNum) -> {
        Servicio s = new Servicio();
        s.setId(rs.getInt("id"));
        s.setHotelId(rs.getInt("hotel_id"));
        s.setNombre(rs.getString("nombre"));
        s.setDescripcion(rs.getString("descripcion"));
        s.setIcono(rs.getString("icono"));
        try {
            s.setHotelNombre(rs.getString("hotel_nombre"));
        } catch (Exception ignored) {
            // columna no presente cuando no se hace JOIN
        }
        return s;
    };

    public int insertarServicio(Servicio servicio) {
        String sql = "INSERT INTO servicios (hotel_id, nombre, descripcion, icono) VALUES (?,?,?,?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, servicio.getHotelId());
            ps.setString(2, servicio.getNombre());
            ps.setString(3, servicio.getDescripcion());
            ps.setString(4, servicio.getIcono());
            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    public List<Servicio> listarServicios() {
        String sql = "SELECT s.*, ho.nombre AS hotel_nombre FROM servicios s " +
                "JOIN hoteles ho ON ho.id = s.hotel_id ORDER BY s.id DESC";
        return jdbcTemplate.query(sql, ROW_MAPPER);
    }

    public Servicio obtenerServicio(int id) {
        List<Servicio> resultado = jdbcTemplate.query("SELECT * FROM servicios WHERE id = ?", ROW_MAPPER, id);
        return resultado.isEmpty() ? null : resultado.get(0);
    }

    public int editarServicio(Servicio servicio) {
        String sql = "UPDATE servicios SET hotel_id=?, nombre=?, descripcion=?, icono=? WHERE id=?";
        return jdbcTemplate.update(sql,
                servicio.getHotelId(), servicio.getNombre(), servicio.getDescripcion(),
                servicio.getIcono(), servicio.getId());
    }

    public int eliminarServicio(int id) {
        return jdbcTemplate.update("DELETE FROM servicios WHERE id = ?", id);
    }
}
