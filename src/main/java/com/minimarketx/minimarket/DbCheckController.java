package com.minimarketx.minimarket;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

@RestController
public class DbCheckController {

    @Autowired
    private DataSource dataSource;

    @GetMapping("/db-check")
    public String verificarConexion() {
        StringBuilder resultado = new StringBuilder();

        try (Connection conn = dataSource.getConnection()) {
            resultado.append("✅ CONEXIÓN EXITOSA\n\n");
            resultado.append("Base de datos: ").append(conn.getCatalog()).append("\n");
            resultado.append("URL: ").append(conn.getMetaData().getURL()).append("\n");
            resultado.append("Usuario: ").append(conn.getMetaData().getUserName()).append("\n\n");

            // Listar las tablas existentes
            resultado.append("📋 Tablas encontradas:\n");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SHOW TABLES")) {
                boolean hayTablas = false;
                while (rs.next()) {
                    resultado.append("  - ").append(rs.getString(1)).append("\n");
                    hayTablas = true;
                }
                if (!hayTablas) {
                    resultado.append("  (ninguna tabla creada aún)\n");
                }
            }

        } catch (Exception e) {
            resultado.append("❌ ERROR DE CONEXIÓN\n\n");
            resultado.append("Causa: ").append(e.getMessage());
        }

        return resultado.toString();
    }
}
