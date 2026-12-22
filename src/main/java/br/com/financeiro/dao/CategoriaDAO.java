package br.com.financeiro.dao;

// Esta classe é responsável por acessar o banco de dados e realizar operações com categorias financeiras.

import br.com.financeiro.model.Categoria;
import br.com.financeiro.util.Conexao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO {

    // LISTAR CATEGORIAS
    public List<Categoria> listar() throws SQLException {

        List<Categoria> categorias = new ArrayList<>();

        String sql = "SELECT * FROM categorias";

        try (Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Categoria categoria = new Categoria(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("tipo"));

                categorias.add(categoria);
            }
        }

        return categorias;
    }

    // CADASTRAR CATEGORIA
    public void cadastrar(Categoria categoria) throws SQLException {

        String sql = "INSERT INTO categorias (nome, tipo) VALUES (?, ?)";

        try (Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, categoria.getNome());
            stmt.setString(2, categoria.getTipo());

            stmt.executeUpdate();
        }
    }

    // ATUALIZAR CATEGORIA
    public void atualizar(Categoria categoria) throws SQLException {

        String sql = "UPDATE categorias SET nome = ?, tipo = ? WHERE id = ?";

        try (Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, categoria.getNome());
            stmt.setString(2, categoria.getTipo());
            stmt.setInt(3, categoria.getId());

            stmt.executeUpdate();
        }
    }

    // EXCLUIR CATEGORIA
    public void excluir(int id) throws SQLException {

        String sql = "DELETE FROM categorias WHERE id = ?";

        try (Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            stmt.executeUpdate();
        }
    }
}
