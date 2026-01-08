package com.rhapp.project.repository;

import com.rhapp.project.model.Directeur;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;

@Repository
public class DirecteurRepository {

    private final JdbcTemplate jdbcTemplate;

    public DirecteurRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private RowMapper<Directeur> directeurMapper = new RowMapper<Directeur>() {
        @Override
        public Directeur mapRow(ResultSet rs, int rowNum) throws SQLException {
            Directeur dir = new Directeur();
            dir.setId(rs.getInt("id"));
            dir.setNom(rs.getString("nom"));
            dir.setEmail(rs.getString("email"));
            dir.setPassword(rs.getString("password"));
            return dir;
        }
    };

    public Directeur findByEmail(String email) {
        try {
            return jdbcTemplate.queryForObject("SELECT * FROM directeur WHERE email = ?", directeurMapper, email);
        } catch (Exception e) {
            return null;
        }
    }
}