package br.com.financeiro.dao;

// Esta classe é responsável por acessar o banco de dados e realizar operações com movimentações financeiras.

import br.com.financeiro.model.Movimentacao;
import br.com.financeiro.util.Conexao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MovimentacaoDAO {

    // CADASTRAR MOVIMENTAÇÃO
    public void cadastrar(Movimentacao movimentacao) throws SQLException {

        String sql = "INSERT INTO movimentacoes " +
                "(descricao, valor, tipo, status, data, conta_id, categoria_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, movimentacao.getDescricao());
            stmt.setDouble(2, movimentacao.getValor());
            stmt.setString(3, movimentacao.getTipo());
            stmt.setString(4, movimentacao.getStatus());
            stmt.setString(5, movimentacao.getData());
            stmt.setInt(6, movimentacao.getContaId());
            stmt.setInt(7, movimentacao.getCategoriaId());

            stmt.executeUpdate();
        }
    }

    // LISTAR MOVIMENTAÇÕES
    public List<Movimentacao> listar() throws SQLException {

        List<Movimentacao> movimentacoes = new ArrayList<>();

        String sql = "SELECT * FROM movimentacoes";

        try (Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                Movimentacao movimentacao = new Movimentacao(
                        rs.getInt("id"),
                        rs.getString("descricao"),
                        rs.getDouble("valor"),
                        rs.getString("tipo"),
                        rs.getString("status"),
                        rs.getString("data"),
                        rs.getInt("conta_id"),
                        rs.getInt("categoria_id"));

                movimentacoes.add(movimentacao);
            }
        }

        return movimentacoes;
    }

    // ATUALIZAR MOVIMENTAÇÃO
    public void atualizar(Movimentacao movimentacao) throws SQLException {

        String sql = "UPDATE movimentacoes SET " +
                "descricao = ?, valor = ?, tipo = ?, status = ?, " +
                "data = ?, conta_id = ?, categoria_id = ? " +
                "WHERE id = ?";

        try (Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, movimentacao.getDescricao());
            stmt.setDouble(2, movimentacao.getValor());
            stmt.setString(3, movimentacao.getTipo());
            stmt.setString(4, movimentacao.getStatus());
            stmt.setString(5, movimentacao.getData());
            stmt.setInt(6, movimentacao.getContaId());
            stmt.setInt(7, movimentacao.getCategoriaId());
            stmt.setInt(8, movimentacao.getId());

            stmt.executeUpdate();
        }
    }

    // EXCLUIR MOVIMENTAÇÃO
    public void excluir(int id) throws SQLException {

        String sql = "DELETE FROM movimentacoes WHERE id = ?";

        try (Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            stmt.executeUpdate();
        }
    }
}
