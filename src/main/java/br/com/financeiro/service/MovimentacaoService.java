package br.com.financeiro.service;

// Esta classe aplica as regras de negócio relacionadas às receitas e despesas.

import br.com.financeiro.dao.MovimentacaoDAO;
import br.com.financeiro.dao.ContaDAO;
import br.com.financeiro.dao.CategoriaDAO;

import br.com.financeiro.model.Movimentacao;
import br.com.financeiro.model.Conta;
import br.com.financeiro.model.Categoria;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class MovimentacaoService {

    private MovimentacaoDAO dao = new MovimentacaoDAO();
    private ContaDAO contaDAO = new ContaDAO();
    private CategoriaDAO categoriaDAO = new CategoriaDAO();

    // VERIFICAR SE A MOVIMENTAÇÃO EXISTE
    private boolean movimentacaoExiste(int id) throws SQLException {

        for (Movimentacao movimentacao : dao.listar()) {
            if (movimentacao.getId() == id) {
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

    // VERIFICAR SE A CATEGORIA EXISTE
    private boolean categoriaExiste(int id) throws SQLException {

        for (Categoria categoria : categoriaDAO.listar()) {
            if (categoria.getId() == id) {
                return true;
            }
        }

        return false;
    }

    // VERIFICAR SE A CATEGORIA É COMPATÍVEL COM A MOVIMENTAÇÃO
    private boolean categoriaCompativel(int id, String tipo)
            throws SQLException {

        for (Categoria categoria : categoriaDAO.listar()) {

            if (categoria.getId() == id) {
                return categoria.getTipo().equalsIgnoreCase(tipo);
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

    // LISTAR MOVIMENTAÇÕES
    public List<Movimentacao> listar() throws SQLException {
        return dao.listar();
    }

    // CADASTRAR MOVIMENTAÇÃO
    public void cadastrar(Movimentacao movimentacao) throws SQLException {

        if (movimentacao == null) {
            throw new IllegalArgumentException(
                    "A movimentação não pode ser nula.");
        }

        if (movimentacao.getDescricao() == null ||
                movimentacao.getDescricao().isBlank()) {
            throw new IllegalArgumentException(
                    "A descrição não pode estar vazia.");
        }

        if (movimentacao.getValor() <= 0) {
            throw new IllegalArgumentException(
                    "O valor deve ser maior que zero.");
        }

        if (movimentacao.getTipo() == null ||
                (!movimentacao.getTipo().equalsIgnoreCase("receita") &&
                        !movimentacao.getTipo().equalsIgnoreCase("despesa"))) {
            throw new IllegalArgumentException(
                    "O tipo deve ser receita ou despesa.");
        }

        if (movimentacao.getStatus() == null ||
                (!movimentacao.getStatus().equalsIgnoreCase("pago") &&
                        !movimentacao.getStatus().equalsIgnoreCase("pendente"))) {
            throw new IllegalArgumentException(
                    "O status deve ser pago ou pendente.");
        }

        if (!contaExiste(movimentacao.getContaId())) {
            throw new IllegalArgumentException(
                    "A conta informada não existe.");
        }

        if (!categoriaExiste(movimentacao.getCategoriaId())) {
            throw new IllegalArgumentException(
                    "A categoria informada não existe.");
        }

        if (!categoriaCompativel(
                movimentacao.getCategoriaId(),
                movimentacao.getTipo())) {
            throw new IllegalArgumentException(
                    "A categoria não corresponde ao tipo da movimentação.");
        }

        if (movimentacao.getData() == null ||
                !dataValida(movimentacao.getData())) {
            throw new IllegalArgumentException(
                    "A data deve estar no formato AAAA-MM-DD.");
        }

        dao.cadastrar(movimentacao);
    }

    // ATUALIZAR MOVIMENTAÇÃO
    public void atualizar(Movimentacao movimentacao) throws SQLException {

        if (movimentacao == null) {
            throw new IllegalArgumentException(
                    "A movimentação não pode ser nula.");
        }

        if (movimentacao.getId() <= 0 ||
                !movimentacaoExiste(movimentacao.getId())) {
            throw new IllegalArgumentException(
                    "A movimentação informada não existe.");
        }

        if (movimentacao.getDescricao() == null ||
                movimentacao.getDescricao().isBlank()) {
            throw new IllegalArgumentException(
                    "A descrição não pode estar vazia.");
        }

        if (movimentacao.getValor() <= 0) {
            throw new IllegalArgumentException(
                    "O valor deve ser maior que zero.");
        }

        if (movimentacao.getTipo() == null ||
                (!movimentacao.getTipo().equalsIgnoreCase("receita") &&
                        !movimentacao.getTipo().equalsIgnoreCase("despesa"))) {
            throw new IllegalArgumentException(
                    "O tipo deve ser receita ou despesa.");
        }

        if (movimentacao.getStatus() == null ||
                (!movimentacao.getStatus().equalsIgnoreCase("pago") &&
                        !movimentacao.getStatus().equalsIgnoreCase("pendente"))) {
            throw new IllegalArgumentException(
                    "O status deve ser pago ou pendente.");
        }

        if (!contaExiste(movimentacao.getContaId())) {
            throw new IllegalArgumentException(
                    "A conta informada não existe.");
        }

        if (!categoriaExiste(movimentacao.getCategoriaId())) {
            throw new IllegalArgumentException(
                    "A categoria informada não existe.");
        }

        if (!categoriaCompativel(
                movimentacao.getCategoriaId(),
                movimentacao.getTipo())) {
            throw new IllegalArgumentException(
                    "A categoria não corresponde ao tipo da movimentação.");
        }

        if (movimentacao.getData() == null ||
                !dataValida(movimentacao.getData())) {
            throw new IllegalArgumentException(
                    "A data deve estar no formato AAAA-MM-DD.");
        }

        dao.atualizar(movimentacao);
    }

    // EXCLUIR MOVIMENTAÇÃO
    public void excluir(int id) throws SQLException {

        if (id <= 0 || !movimentacaoExiste(id)) {
            throw new IllegalArgumentException(
                    "A movimentação informada não existe.");
        }

        dao.excluir(id);
    }
}