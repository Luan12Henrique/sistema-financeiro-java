package br.com.financeiro.service;

// Esta classe aplica as regras de negócio relacionadas às transferências entre contas.

import br.com.financeiro.dao.TransferenciaDAO;
import br.com.financeiro.dao.ContaDAO;

import br.com.financeiro.model.Transferencia;
import br.com.financeiro.model.Conta;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class TransferenciaService {

    private TransferenciaDAO dao = new TransferenciaDAO();
    private ContaDAO contaDAO = new ContaDAO();

    // VERIFICAR SE A TRANSFERÊNCIA EXISTE
    private boolean transferenciaExiste(int id) throws SQLException {

        for (Transferencia transferencia : dao.listar()) {
            if (transferencia.getId() == id) {
                return true;
            }
        }

        return false;
    }

    // VERIFICAR SE A CONTA EXISTE
    private boolean contaExiste(int id) throws SQLException {

        for (Conta conta : contaDAO.listar()) {
            if (conta.getId() == id) {
                return true;
            }
        }

        return false;
    }

    // VALIDAR DATA
    private boolean dataValida(String data) {

        try {
            LocalDate.parse(data);
            return true;

        } catch (DateTimeParseException e) {
            return false;
        }
    }

    // LISTAR TRANSFERÊNCIAS
    public List<Transferencia> listar() throws SQLException {
        return dao.listar();
    }

    // CADASTRAR TRANSFERÊNCIA
    public void cadastrar(Transferencia transferencia) throws SQLException {

        if (transferencia == null) {
            throw new IllegalArgumentException(
                    "A transferência não pode ser nula.");
        }

        if (transferencia.getContaOrigemId() <= 0 ||
                !contaExiste(transferencia.getContaOrigemId())) {
            throw new IllegalArgumentException(
                    "A conta de origem não existe.");
        }

        if (transferencia.getContaDestinoId() <= 0 ||
                !contaExiste(transferencia.getContaDestinoId())) {
            throw new IllegalArgumentException(
                    "A conta de destino não existe.");
        }

        if (transferencia.getContaOrigemId() == transferencia.getContaDestinoId()) {
            throw new IllegalArgumentException(
                    "A conta de origem e destino devem ser diferentes.");
        }

        if (transferencia.getValor() <= 0) {
            throw new IllegalArgumentException(
                    "O valor deve ser maior que zero.");
        }

        if (transferencia.getData() == null ||
                !dataValida(transferencia.getData())) {
            throw new IllegalArgumentException(
                    "A data deve estar no formato AAAA-MM-DD.");
        }

        dao.cadastrar(transferencia);
    }

    // ATUALIZAR TRANSFERÊNCIA
    public void atualizar(Transferencia transferencia) throws SQLException {

        if (transferencia == null) {
            throw new IllegalArgumentException(
                    "A transferência não pode ser nula.");
        }

        if (transferencia.getId() <= 0 ||
                !transferenciaExiste(transferencia.getId())) {
            throw new IllegalArgumentException(
                    "A transferência informada não existe.");
        }

        if (transferencia.getContaOrigemId() <= 0 ||
                !contaExiste(transferencia.getContaOrigemId())) {
            throw new IllegalArgumentException(
                    "A conta de origem não existe.");
        }

        if (transferencia.getContaDestinoId() <= 0 ||
                !contaExiste(transferencia.getContaDestinoId())) {
            throw new IllegalArgumentException(
                    "A conta de destino não existe.");
        }

        if (transferencia.getContaOrigemId() == transferencia.getContaDestinoId()) {
            throw new IllegalArgumentException(
                    "A conta de origem e destino devem ser diferentes.");
        }

        if (transferencia.getValor() <= 0) {
            throw new IllegalArgumentException(
                    "O valor deve ser maior que zero.");
        }

        if (transferencia.getData() == null ||
                !dataValida(transferencia.getData())) {
            throw new IllegalArgumentException(
                    "A data deve estar no formato AAAA-MM-DD.");
        }

        dao.atualizar(transferencia);
    }

    // EXCLUIR TRANSFERÊNCIA
    public void excluir(int id) throws SQLException {

        if (id <= 0 || !transferenciaExiste(id)) {
            throw new IllegalArgumentException(
                    "A transferência informada não existe.");
        }

        dao.excluir(id);
    }
}