package br.com.financeiro.dao;

/*Esta classe é responsável por acessar o banco de dados e realizar operações com contas financeiras, como cadastrar, consultar, atualizar e excluir contas. */
import br.com.financeiro.model.Conta;
import br.com.financeiro.util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ContaDAO {

    public List<Conta> listar() throws SQLException {

        List<Conta> contas = new ArrayList<>();

        String sql = "SELECT * FROM contas";

        try (Connection conexao = Conexao.conectar();
                PreparedStatement stmt = conexao.prepareStatement(sql);
                ResultSet resultado = stmt.executeQuery()) {

            while (resultado.next()) {

                Conta conta = new Conta(
                        resultado.getInt("id"),
                        resultado.getString("nome"),
                        resultado.getString("tipo"));

                contas.add(conta);
            }
        }
        return contas;
    }

    public void cadastrar(Conta conta) throws SQLException {

        String sql = "INSERT INTO contas (nome, tipo) VALUES (?, ?)";

        try (Connection conexao = Conexao.conectar();
                PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, conta.getNome());
            stmt.setString(2, conta.getTipo());

            stmt.executeUpdate();
        }
    }

    public void atualizar(Conta conta) throws SQLException {

        String sql = "UPDATE contas SET nome = ?, tipo = ? WHERE id = ?";

        try (Connection conexao = Conexao.conectar();
                PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, conta.getNome());
            stmt.setString(2, conta.getTipo());
            stmt.setInt(3, conta.getId());

            stmt.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {

        String sql = "DELETE FROM contas WHERE id = ?";

        try (Connection conexao = Conexao.conectar();
                PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, id);

            stmt.executeUpdate();
        }
    }

    public double calcularSaldo(int contaId) throws SQLException {

        String sql = "SELECT COALESCE(SUM(valor), 0) FROM (" +

                "SELECT CASE " +
                "WHEN LOWER(tipo) = 'receita' THEN valor " +
                "WHEN LOWER(tipo) = 'despesa' THEN -valor " +
                "END AS valor " +
                "FROM movimentacoes " +
                "WHERE conta_id = ? AND LOWER(status) = 'pago' " +

                "UNION ALL " +

                "SELECT valor FROM transferencias " +
                "WHERE conta_destino_id = ? " +

                "UNION ALL " +

                "SELECT -valor FROM transferencias " +
                "WHERE conta_origem_id = ?" +

                ")";

        try (Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, contaId);
            stmt.setInt(2, contaId);
            stmt.setInt(3, contaId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        }

        return 0.0;
    }

}
