package com.gestion.employees.dao;

import com.gestion.employees.model.Role;
import com.gestion.employees.database.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoleDAO {
    
    public List<Role> getAllRoles() {
        List<Role> roles = new ArrayList<>();
        String sql = "SELECT * FROM roles ORDER BY title";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Role role = new Role();
                role.setId(rs.getInt("id"));
                role.setTitle(rs.getString("title"));
                role.setDescription(rs.getString("description"));
                roles.add(role);
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des rôles: " + e.getMessage());
        }
        
        return roles;
    }
}