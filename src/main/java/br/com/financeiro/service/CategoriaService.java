
package br.com.financeiro.service;

// Esta classe valida as operações relacionadas às categorias.

import br.com.financeiro.dao.CategoriaDAO;
import br.com.financeiro.model.Categoria;

import java.sql.SQLException;
import java.util.List;

public class CategoriaService {

    private CategoriaDAO dao = new CategoriaDAO();

    // VERIFICAR SE A CATEGORIA EXISTE
    private boolean categoriaExiste(int id) throws SQLException {

        for (Categoria categoria : dao.listar()) {
            if (categoria.getId() == id) {
                return true;
            }
        }

        return false;
    }

    // LISTAR CATEGORIAS
    public List<Categoria> listar() throws SQLException {
        return dao.listar();
    }

    // CADASTRAR CATEGORIA
    public void cadastrar(Categoria categoria) throws SQLException {

        if (categoria == null) {
            throw new IllegalArgumentException(
                    "A categoria não pode ser nula.");
        }

        if (categoria.getNome() == null ||
                categoria.getNome().isBlank()) {
            throw new IllegalArgumentException(
                    "O nome da categoria não pode estar vazio.");
        }

        if (categoria.getTipo() == null ||
                (!categoria.getTipo().equalsIgnoreCase("receita") &&
                        !categoria.getTipo().equalsIgnoreCase("despesa"))) {
            throw new IllegalArgumentException(
                    "O tipo deve ser receita ou despesa.");
        }

        dao.cadastrar(categoria);
    }

    // ATUALIZAR CATEGORIA
    public void atualizar(Categoria categoria) throws SQLException {

        if (categoria == null) {
            throw new IllegalArgumentException(
                    "A categoria não pode ser nula.");
        }

        if (categoria.getId() <= 0 ||
                !categoriaExiste(categoria.getId())) {
            throw new IllegalArgumentException(
                    "A categoria informada não existe.");
        }

        if (categoria.getNome() == null ||
                categoria.getNome().isBlank()) {
            throw new IllegalArgumentException(
                    "O nome da categoria não pode estar vazio.");
        }

        if (categoria.getTipo() == null ||
                (!categoria.getTipo().equalsIgnoreCase("receita") &&
                        !categoria.getTipo().equalsIgnoreCase("despesa"))) {
            throw new IllegalArgumentException(
                    "O tipo deve ser receita ou despesa.");
        }

        dao.atualizar(categoria);
    }

    // EXCLUIR CATEGORIA
    public void excluir(int id) throws SQLException {

        if (id <= 0 || !categoriaExiste(id)) {
            throw new IllegalArgumentException(
                    "A categoria informada não existe.");
        }

        dao.excluir(id);
    }
}
