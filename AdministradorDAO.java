package com.oasisazul.dao;

import com.oasisazul.model.Administrador;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AdministradorDAO {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public AdministradorDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<Administrador> ROW_MAPPER = (rs, rowNum) -> {
        Administrador a = new Administrador();
        a.setId(rs.getInt("id"));
        a.setUsuario(rs.getString("usuario"));
        a.setPassword(rs.getString("password"));
        a.setNombre(rs.getString("nombre"));
        return a;
    };

    public Administrador obtenerPorUsuario(String usuario) {
        String sql = "SELECT * FROM administradores WHERE usuario = ?";
        List<Administrador> resultado = jdbcTemplate.query(sql, ROW_MAPPER, usuario);
        return resultado.isEmpty() ? null : resultado.get(0);
    }
}
