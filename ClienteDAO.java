package com.oasisazul.dao;

import com.oasisazul.model.Cliente;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;

@Repository
public class ClienteDAO {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public ClienteDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<Cliente> ROW_MAPPER = (rs, rowNum) -> {
        Cliente c = new Cliente();
        c.setId(rs.getInt("id"));
        c.setNombre(rs.getString("nombre"));
        c.setEmail(rs.getString("email"));
        c.setPassword(rs.getString("password"));
        c.setPais(rs.getString("pais"));
        c.setTelefono(rs.getString("telefono"));
        if (rs.getTimestamp("fecha_alta") != null) {
            c.setFechaAlta(rs.getTimestamp("fecha_alta").toLocalDateTime());
        }
        return c;
    };

    public int insertarCliente(Cliente cliente) {
        String sql = "INSERT INTO clientes (nombre, email, password, pais, telefono) VALUES (?,?,?,?,?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getEmail());
            ps.setString(3, cliente.getPassword());
            ps.setString(4, cliente.getPais());
            ps.setString(5, cliente.getTelefono());
            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    public List<Cliente> listarClientes() {
        String sql = "SELECT * FROM clientes ORDER BY id DESC";
        return jdbcTemplate.query(sql, ROW_MAPPER);
    }

    public Cliente obtenerCliente(int id) {
        String sql = "SELECT * FROM clientes WHERE id = ?";
        List<Cliente> resultado = jdbcTemplate.query(sql, ROW_MAPPER, id);
        return resultado.isEmpty() ? null : resultado.get(0);
    }

    public Cliente obtenerPorEmail(String email) {
        String sql = "SELECT * FROM clientes WHERE email = ?";
        List<Cliente> resultado = jdbcTemplate.query(sql, ROW_MAPPER, email);
        return resultado.isEmpty() ? null : resultado.get(0);
    }

    public int editarCliente(Cliente cliente) {
        String sql = "UPDATE clientes SET nombre=?, email=?, pais=?, telefono=? WHERE id=?";
        return jdbcTemplate.update(sql,
                cliente.getNombre(), cliente.getEmail(), cliente.getPais(),
                cliente.getTelefono(), cliente.getId());
    }

    public int eliminarCliente(int id) {
        String sql = "DELETE FROM clientes WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }
}
