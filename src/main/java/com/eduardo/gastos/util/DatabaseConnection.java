package com.eduardo.gastos.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gerencia a conexão com o banco SQLite e cria as tabelas.
 * Autor: Eduardo Henrique Dos Santos
 */
public class DatabaseConnection {

    private static final String URL = "jdbc:sqlite:gastos.db";
    private static Connection connection;

    private DatabaseConnection() {}

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL);
            inicializarBanco(connection);
        }
        return connection;
    }

    private static void inicializarBanco(Connection conn) throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS gastos (
                    id        INTEGER PRIMARY KEY AUTOINCREMENT,
                    descricao TEXT    NOT NULL,
                    valor     REAL    NOT NULL,
                    categoria TEXT    NOT NULL,
                    data      TEXT    NOT NULL
                )
                """;
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }

    public static void fechar() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
