
package br.com.financeiro.service;

// Esta classe aplica as regras de negócio relacionadas às contas financeiras.

import br.com.financeiro.dao.ContaDAO;
import br.com.financeiro.model.Conta;

import java.sql.SQLException;
import java.util.List;

public class ContaService {

    private ContaDAO dao = new ContaDAO();

    // VERIFICAR SE A CONTA EXISTE
    private boolean contaExiste(int id) throws SQLException {

        for (Conta conta : dao.listar()) {
            if (conta.getId() == id) {
                return true;
            }
        }

        return false;
    }

    // LISTAR CONTAS
    public List<Conta> listar() throws SQLException {
        return dao.listar();
    }

    // CADASTRAR CONTA
    public void cadastrar(Conta conta) throws SQLException {

        if (conta == null) {
            throw new IllegalArgumentException("A conta não pode ser nula.");
        }

        if (conta.getNome() == null || conta.getNome().isBlank()) {
            throw new IllegalArgumentException(
                    "O nome da conta não pode estar vazio.");
        }

        if (conta.getTipo() == null || conta.getTipo().isBlank()) {
            throw new IllegalArgumentException(
                    "O tipo da conta não pode estar vazio.");
        }

        dao.cadastrar(conta);
    }

    // ATUALIZAR CONTA
    public void atualizar(Conta conta) throws SQLException {

        if (conta == null) {
            throw new IllegalArgumentException("A conta não pode ser nula.");
        }

        if (conta.getId() <= 0 || !contaExiste(conta.getId())) {
            throw new IllegalArgumentException(
                    "A conta informada não existe.");
        }

        if (conta.getNome() == null || conta.getNome().isBlank()) {
            throw new IllegalArgumentException(
                    "O nome da conta não pode estar vazio.");
        }

        if (conta.getTipo() == null || conta.getTipo().isBlank()) {
            throw new IllegalArgumentException(
                    "O tipo da conta não pode estar vazio.");
        }

        dao.atualizar(conta);
    }

    // EXCLUIR CONTA
    public void excluir(int id) throws SQLException {

        if (id <= 0 || !contaExiste(id)) {
            throw new IllegalArgumentException(
                    "A conta informada não existe.");
        }

        dao.excluir(id);
    }

    // CONSULTAR SALDO DA CONTA
    public double consultarSaldo(int contaId) throws SQLException {

        if (contaId <= 0 || !contaExiste(contaId)) {
            throw new IllegalArgumentException(
                    "A conta informada não existe.");
        }

        return dao.calcularSaldo(contaId);
    }
}
