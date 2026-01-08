package com.rhapp.project.repository;

import com.rhapp.project.model.Employe;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class EmployeRepository {

    private final JdbcTemplate jdbcTemplate;

    public EmployeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Employe> employeMapper = (rs, rowNum) -> {
        Employe emp = new Employe();
        emp.setId(rs.getInt("id"));
        emp.setNom(rs.getString("nom"));
        emp.setPrenom(rs.getString("prenom"));
        emp.setAge(rs.getInt("age"));
        emp.setFonction(rs.getString("fonction"));
        emp.setDateRecrutement(rs.getDate("date_recrutement"));
        emp.setSalaireBase(rs.getDouble("salaire_base"));
        emp.setEmail(rs.getString("email"));
        emp.setPassword(rs.getString("password"));
        emp.setSuperviseurId(rs.getInt("superviseur_id"));

        return emp;
    };


    public List<Employe> findAll() {
        return jdbcTemplate.query("SELECT * FROM employe", employeMapper);
    }

    public Employe findByEmail(String email) {
        try {
            return jdbcTemplate.queryForObject("SELECT * FROM employe WHERE email = ?", employeMapper, email);
        } catch (Exception e) {
            return null;
        }
    }
    public List<Employe> findBySuperviseurId(int superviseurId) {
        String sql = "SELECT * FROM employe WHERE superviseur_id = ?";
        return jdbcTemplate.query(sql, employeMapper, superviseurId);
    }

    public void save(Employe emp) {
        String sql = "INSERT INTO employe (nom, prenom, email, password, fonction, salaire_base, date_recrutement, age, superviseur_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Integer idSup = (emp.getSuperviseurId() > 0) ? emp.getSuperviseurId() : null;
        jdbcTemplate.update(sql,
                emp.getNom(),
                emp.getPrenom(),
                emp.getEmail(),
                emp.getPassword(),
                emp.getFonction(),
                emp.getSalaireBase(),
                emp.getDateRecrutement(),
                emp.getAge(),
                idSup
        );
    }
    public void delete(int id) {
        jdbcTemplate.update("DELETE FROM employe WHERE id = ?", id);
    }
    public Employe findById(int id) {
        String sql = "SELECT * FROM employe WHERE id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, employeMapper, id);
        } catch (Exception e) {
            return null;
        }
    }
    public void update(Employe emp) {
        String sql = "UPDATE employe SET nom=?, prenom=?, age=?, fonction=?, date_recrutement=?, salaire_base=?, email=?, password=?, superviseur_id=? WHERE id=?";

        Integer idSup = (emp.getSuperviseurId() > 0) ? emp.getSuperviseurId() : null;

        jdbcTemplate.update(sql,
                emp.getNom(), emp.getPrenom(), emp.getAge(), emp.getFonction(),
                emp.getDateRecrutement(), emp.getSalaireBase(), emp.getEmail(),
                emp.getPassword(),
                idSup,
                emp.getId()
        );
    }
    public List<Employe> findEmployesSansSuperviseur() {
        String sql = "SELECT * FROM employe WHERE superviseur_id IS NULL";
        return jdbcTemplate.query(sql, employeMapper);
    }
    public void assignerSuperviseur(int employeId, int superviseurId) {
        String sql = "UPDATE employe SET superviseur_id = ? WHERE id = ?";
        jdbcTemplate.update(sql, superviseurId, employeId);
    }
    public void libererEmploye(int id) {
        String sql = "UPDATE employe SET superviseur_id = NULL WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }
    public void updateProfil(Employe emp) {
        String sql = "UPDATE employe SET nom=?, prenom=?, email=?, password=? WHERE id=?";
        jdbcTemplate.update(sql,
                emp.getNom(),
                emp.getPrenom(),
                emp.getEmail(),
                emp.getPassword(),
                emp.getId());
    }
    public void updatePassword(int id, String newPassword) {
        String sql = "UPDATE employe SET password = ? WHERE id = ?";
        jdbcTemplate.update(sql, newPassword, id);
    }
}