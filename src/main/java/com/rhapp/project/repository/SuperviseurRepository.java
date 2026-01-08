package com.rhapp.project.repository;

import com.rhapp.project.model.Superviseur;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class SuperviseurRepository {

    private final JdbcTemplate jdbcTemplate;

    public SuperviseurRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Superviseur> superviseurMapper = (rs, rowNum) -> {
        Superviseur sup = new Superviseur();
        sup.setId(rs.getInt("id"));
        sup.setNom(rs.getString("nom"));
        sup.setPrenom(rs.getString("prenom"));
        sup.setEmail(rs.getString("email"));
        sup.setPassword(rs.getString("password"));
        sup.setGrade(rs.getString("grade"));
        sup.setNomEquipe(rs.getString("nom_equipe"));

        // Mapping du salaire (c'était déjà correct)
        sup.setSalaireBase(rs.getDouble("salaire_base"));
        sup.setDateRecrutement(rs.getDate("date_recrutement"));

        // AJOUT : On définit automatiquement la fonction
        sup.setFonction("Superviseur");

        return sup;
    };

    public List<Superviseur> findAll() {
        return jdbcTemplate.query("SELECT * FROM superviseur", superviseurMapper);
    }

    public Superviseur findByEmail(String email) {
        try {
            return jdbcTemplate.queryForObject("SELECT * FROM superviseur WHERE email = ?", superviseurMapper, email);
        } catch (Exception e) {
            return null;
        }
    }

    public void save(Superviseur sup) {
        String sql = "INSERT INTO superviseur (nom, prenom, grade, nom_equipe, email, password, salaire_base, date_recrutement) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql,
                sup.getNom(), sup.getPrenom(), sup.getGrade(), sup.getNomEquipe(),
                sup.getEmail(), sup.getPassword(), sup.getSalaireBase(), sup.getDateRecrutement());
    }

    public Superviseur findById(int id) {
        String sql = "SELECT * FROM superviseur WHERE id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, superviseurMapper, id);
        } catch (Exception e) {
            return null;
        }
    }

    public void update(Superviseur sup) {
        String sql = "UPDATE superviseur SET nom=?, prenom=?, grade=?, nom_equipe=?, email=?, password=?, salaire_base=?, date_recrutement=? WHERE id=?";
        jdbcTemplate.update(sql,
                sup.getNom(),
                sup.getPrenom(),
                sup.getGrade(),
                sup.getNomEquipe(),
                sup.getEmail(),
                sup.getPassword(),
                sup.getSalaireBase(),
                sup.getDateRecrutement(),
                sup.getId());
    }

    public void delete(int id) {
        String sql = "DELETE FROM superviseur WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    public void promouvoirEmploye(int employeId, String grade, String nomEquipe, double nouveauSalaire) {
        String sqlInsert = "INSERT INTO superviseur (nom, prenom, email, password, date_recrutement, grade, nom_equipe, salaire_base) " +
                "SELECT nom, prenom, email, password, date_recrutement, ?, ?, ? FROM employe WHERE id = ?";

        // Insertion dans la table superviseur
        jdbcTemplate.update(sqlInsert, grade, nomEquipe, nouveauSalaire, employeId);

        // Suppression de l'ancienne table employe
        String sqlDelete = "DELETE FROM employe WHERE id = ?";
        jdbcTemplate.update(sqlDelete, employeId);
    }
    public void updatePassword(int id, String newPassword) {
        String sql = "UPDATE superviseur SET password = ? WHERE id = ?";
        jdbcTemplate.update(sql, newPassword, id);
    }
}