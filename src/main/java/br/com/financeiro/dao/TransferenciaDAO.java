package br.com.financeiro.dao;

// Esta classe é responsável por acessar o banco de dados e realizar operações com transferências entre contas.

import br.com.financeiro.model.Transferencia;
import br.com.financeiro.util.Conexao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransferenciaDAO {

    // CADASTRAR TRANSFERÊNCIA
    public void cadastrar(Transferencia transferencia) throws SQLException {

        String sql = "INSERT INTO transferencias " +
                "(conta_origem_id, conta_destino_id, valor, data, descricao) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, transferencia.getContaOrigemId());
            stmt.setInt(2, transferencia.getContaDestinoId());
            stmt.setDouble(3, transferencia.getValor());
            stmt.setString(4, transferencia.getData());
            stmt.setString(5, transferencia.getDescricao());

            stmt.executeUpdate();
        }
    }

    // LISTAR TRANSFERÊNCIAS
    public List<Transferencia> listar() throws SQLException {

        List<Transferencia> transferencias = new ArrayList<>();

        String sql = "SELECT * FROM transferencias";

        try (Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                Transferencia transferencia = new Transferencia(
                        rs.getInt("id"),
                        rs.getInt("conta_origem_id"),
                        rs.getInt("conta_destino_id"),
                        rs.getDouble("valor"),
                        rs.getString("data"),
                        rs.getString("descricao"));

                transferencias.add(transferencia);
            }
        }

        return transferencias;
    }

    // ATUALIZAR TRANSFERÊNCIA
    public void atualizar(Transferencia transferencia) throws SQLException {

        String sql = "UPDATE transferencias SET " +
                "conta_origem_id = ?, conta_destino_id = ?, " +
                "valor = ?, data = ?, descricao = ? " +
                "WHERE id = ?";

        try (Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, transferencia.getContaOrigemId());
            stmt.setInt(2, transferencia.getContaDestinoId());
            stmt.setDouble(3, transferencia.getValor());
            stmt.setString(4, transferencia.getData());
            stmt.setString(5, transferencia.getDescricao());
            stmt.setInt(6, transferencia.getId());

            stmt.executeUpdate();
        }
    }

    // EXCLUIR TRANSFERÊNCIA
    public void excluir(int id) throws SQLException {

        String sql = "DELETE FROM transferencias WHERE id = ?";

        try (Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            stmt.executeUpdate();
        }
    }
}
