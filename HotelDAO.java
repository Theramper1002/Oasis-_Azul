package com.oasisazul.dao;

import com.oasisazul.model.Hotel;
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
public class HotelDAO {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public HotelDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<Hotel> ROW_MAPPER = (rs, rowNum) -> {
        Hotel h = new Hotel();
        h.setId(rs.getInt("id"));
        h.setNombre(rs.getString("nombre"));
        h.setCiudad(rs.getString("ciudad"));
        h.setRegion(rs.getString("region"));
        h.setDireccion(rs.getString("direccion"));
        h.setTelefono(rs.getString("telefono"));
        h.setDescripcion(rs.getString("descripcion"));
        h.setImagen(rs.getString("imagen"));
        return h;
    };

    public int insertarHotel(Hotel hotel) {
        String sql = "INSERT INTO hoteles (nombre, ciudad, region, direccion, telefono, descripcion, imagen) VALUES (?,?,?,?,?,?,?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, hotel.getNombre());
            ps.setString(2, hotel.getCiudad());
            ps.setString(3, hotel.getRegion());
            ps.setString(4, hotel.getDireccion());
            ps.setString(5, hotel.getTelefono());
            ps.setString(6, hotel.getDescripcion());
            ps.setString(7, hotel.getImagen());
            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    public List<Hotel> listarHoteles() {
        return jdbcTemplate.query("SELECT * FROM hoteles ORDER BY id DESC", ROW_MAPPER);
    }

    public Hotel obtenerHotel(int id) {
        List<Hotel> resultado = jdbcTemplate.query("SELECT * FROM hoteles WHERE id = ?", ROW_MAPPER, id);
        return resultado.isEmpty() ? null : resultado.get(0);
    }

    public int editarHotel(Hotel hotel) {
        String sql = "UPDATE hoteles SET nombre=?, ciudad=?, region=?, direccion=?, telefono=?, descripcion=?, imagen=? WHERE id=?";
        return jdbcTemplate.update(sql,
                hotel.getNombre(), hotel.getCiudad(), hotel.getRegion(), hotel.getDireccion(),
                hotel.getTelefono(), hotel.getDescripcion(), hotel.getImagen(), hotel.getId());
    }

    public int eliminarHotel(int id) {
        return jdbcTemplate.update("DELETE FROM hoteles WHERE id = ?", id);
    }
}
