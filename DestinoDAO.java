package com.oasisazul.dao;

import com.oasisazul.model.Destino;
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
public class DestinoDAO {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public DestinoDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<Destino> ROW_MAPPER = (rs, rowNum) -> {
        Destino d = new Destino();
        d.setId(rs.getInt("id"));
        d.setNombre(rs.getString("nombre"));
        d.setRegion(rs.getString("region"));
        d.setDescripcion(rs.getString("descripcion"));
        d.setCategoria(rs.getString("categoria"));
        d.setTemporada(rs.getString("temporada"));
        d.setImagen(rs.getString("imagen"));
        return d;
    };

    public int insertarDestino(Destino destino) {
        String sql = "INSERT INTO destinos (nombre, region, descripcion, categoria, temporada, imagen) VALUES (?,?,?,?,?,?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, destino.getNombre());
            ps.setString(2, destino.getRegion());
            ps.setString(3, destino.getDescripcion());
            ps.setString(4, destino.getCategoria());
            ps.setString(5, destino.getTemporada());
            ps.setString(6, destino.getImagen());
            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    public List<Destino> listarDestinos() {
        return jdbcTemplate.query("SELECT * FROM destinos ORDER BY id DESC", ROW_MAPPER);
    }

    public Destino obtenerDestino(int id) {
        List<Destino> resultado = jdbcTemplate.query("SELECT * FROM destinos WHERE id = ?", ROW_MAPPER, id);
        return resultado.isEmpty() ? null : resultado.get(0);
    }

    public int editarDestino(Destino destino) {
        String sql = "UPDATE destinos SET nombre=?, region=?, descripcion=?, categoria=?, temporada=?, imagen=? WHERE id=?";
        return jdbcTemplate.update(sql,
                destino.getNombre(), destino.getRegion(), destino.getDescripcion(),
                destino.getCategoria(), destino.getTemporada(), destino.getImagen(), destino.getId());
    }

    public int eliminarDestino(int id) {
        return jdbcTemplate.update("DELETE FROM destinos WHERE id = ?", id);
    }
}
