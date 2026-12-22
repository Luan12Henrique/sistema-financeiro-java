package br.com.financeiro.util;

// Esta classe centraliza a conexão com o banco de dados SQLite.

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Conexao {

    private static final String URL = "jdbc:sqlite:../financeiro.db";

    public static Connection conectar() throws SQLException {

        Connection conexao = DriverManager.getConnection(URL);

        // O SQLite precisa ativar as chaves estrangeiras em cada conexão.
        try (Statement stmt = conexao.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            conexao.close();
            throw e;
        }

        return conexao;
    }
}
