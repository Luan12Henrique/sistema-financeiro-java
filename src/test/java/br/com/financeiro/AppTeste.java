package br.com.financeiro;

// Esta classe executa um teste geral das operações do sistema financeiro.
// Os registros criados pelo teste são temporários e removidos ao final.

import br.com.financeiro.model.Categoria;
import br.com.financeiro.model.Conta;
import br.com.financeiro.model.Movimentacao;
import br.com.financeiro.model.Transferencia;
import br.com.financeiro.service.CategoriaService;
import br.com.financeiro.service.ContaService;
import br.com.financeiro.service.MovimentacaoService;
import br.com.financeiro.service.TransferenciaService;
import br.com.financeiro.util.Conexao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class AppTeste {

    private static final ContaService contaService = new ContaService();
    private static final CategoriaService categoriaService = new CategoriaService();
    private static final MovimentacaoService movimentacaoService = new MovimentacaoService();
    private static final TransferenciaService transferenciaService = new TransferenciaService();

    public static void main(String[] args) {

        String marcador = "TESTE-GERAL-" + System.currentTimeMillis();

        System.out.println("========================================");
        System.out.println(" TESTE GERAL DO SISTEMA FINANCEIRO");
        System.out.println("========================================\n");

        try {
            testarConexao();
            testarOperacoes(marcador);

            System.out.println("\n========================================");
            System.out.println(" TODOS OS TESTES FORAM CONCLUIDOS!");
            System.out.println("========================================");

        } catch (Exception e) {
            System.out.println("\n[FALHA] O teste foi interrompido.");
            System.out.println("Motivo: " + e.getMessage());
            e.printStackTrace();

        } finally {
            limparRegistrosDeTeste(marcador);
        }
    }

    // TESTAR CONEXAO COM O BANCO
    private static void testarConexao() throws SQLException {

        try (Connection conexao = Conexao.conectar()) {
            if (conexao == null || conexao.isClosed()) {
                throw new IllegalStateException("A conexão não foi estabelecida.");
            }
        }

        sucesso("Conexão com o banco de dados");
    }

    // TESTAR CADASTRO, LISTAGEM, ATUALIZACAO, SALDO E EXCLUSAO
    private static void testarOperacoes(String marcador) throws SQLException {

        String data = LocalDate.now().toString();

        // 1. CONTAS
        Conta contaA = new Conta(0, marcador + "-CONTA-A", "Banco");
        Conta contaB = new Conta(0, marcador + "-CONTA-B", "Dinheiro");

        contaService.cadastrar(contaA);
        contaService.cadastrar(contaB);

        int contaAId = buscarContaId(marcador + "-CONTA-A");
        int contaBId = buscarContaId(marcador + "-CONTA-B");

        if (contaAId <= 0 || contaBId <= 0) {
            throw new IllegalStateException("Não foi possível localizar as contas cadastradas.");
        }
        sucesso("Cadastro e listagem de contas");

        Conta contaAtualizada = new Conta(contaAId, marcador + "-CONTA-A-ATUALIZADA", "Banco");
        contaService.atualizar(contaAtualizada);

        if (!existeConta(contaAId, marcador + "-CONTA-A-ATUALIZADA")) {
            throw new IllegalStateException("A atualização da conta não foi encontrada.");
        }
        sucesso("Atualização de conta");

        // 2. CATEGORIAS
        categoriaService.cadastrar(new Categoria(0, marcador + "-RECEITA", "receita"));
        categoriaService.cadastrar(new Categoria(0, marcador + "-DESPESA", "despesa"));

        int categoriaReceitaId = buscarCategoriaId(marcador + "-RECEITA");
        int categoriaDespesaId = buscarCategoriaId(marcador + "-DESPESA");

        if (categoriaReceitaId <= 0 || categoriaDespesaId <= 0) {
            throw new IllegalStateException("Não foi possível localizar as categorias cadastradas.");
        }
        sucesso("Cadastro e listagem de categorias");

        categoriaService.atualizar(new Categoria(
                categoriaReceitaId, marcador + "-RECEITA-ATUALIZADA", "receita"));

        if (!existeCategoria(categoriaReceitaId, marcador + "-RECEITA-ATUALIZADA")) {
            throw new IllegalStateException("A atualização da categoria não foi encontrada.");
        }
        sucesso("Atualização de categoria");

        // 3. MOVIMENTACOES
        Movimentacao receita = new Movimentacao(
                0, marcador + "-MOV-RECEITA", 1000.00,
                "receita", "pago", data, contaAId, categoriaReceitaId);

        Movimentacao despesa = new Movimentacao(
                0, marcador + "-MOV-DESPESA", 100.00,
                "despesa", "pago", data, contaAId, categoriaDespesaId);

        movimentacaoService.cadastrar(receita);
        movimentacaoService.cadastrar(despesa);

        int receitaId = buscarMovimentacaoId(marcador + "-MOV-RECEITA");
        int despesaId = buscarMovimentacaoId(marcador + "-MOV-DESPESA");

        if (receitaId <= 0 || despesaId <= 0) {
            throw new IllegalStateException("Não foi possível localizar as movimentações cadastradas.");
        }
        sucesso("Cadastro e listagem de movimentações");

        Movimentacao receitaAtualizada = new Movimentacao(
                receitaId, marcador + "-MOV-RECEITA-ATUALIZADA", 1100.00,
                "receita", "pago", data, contaAId, categoriaReceitaId);

        movimentacaoService.atualizar(receitaAtualizada);

        if (!existeMovimentacao(receitaId, marcador + "-MOV-RECEITA-ATUALIZADA")) {
            throw new IllegalStateException("A atualização da movimentação não foi encontrada.");
        }
        sucesso("Atualização de movimentação");

        // 4. TRANSFERENCIAS
        transferenciaService.cadastrar(new Transferencia(
                0, contaAId, contaBId, 200.00, data, marcador + "-TRANSFERENCIA"));

        int transferenciaId = buscarTransferenciaId(marcador + "-TRANSFERENCIA");

        if (transferenciaId <= 0) {
            throw new IllegalStateException("Não foi possível localizar a transferência cadastrada.");
        }
        sucesso("Cadastro e listagem de transferências");

        transferenciaService.atualizar(new Transferencia(
                transferenciaId, contaAId, contaBId, 150.00,
                data, marcador + "-TRANSFERENCIA-ATUALIZADA"));

        if (!existeTransferencia(transferenciaId, marcador + "-TRANSFERENCIA-ATUALIZADA")) {
            throw new IllegalStateException("A atualização da transferência não foi encontrada.");
        }
        sucesso("Atualização de transferência");

        // 5. SALDOS
        double saldoA = contaService.consultarSaldo(contaAId);
        double saldoB = contaService.consultarSaldo(contaBId);

        // Conta A: receita de 1.100 - despesa de 100 - transferência de 150 = 850.
        // Conta B: recebe a transferência de 150 = 150.
        if (Math.abs(saldoA - 850.00) > 0.001 || Math.abs(saldoB - 150.00) > 0.001) {
            throw new IllegalStateException(
                    "Saldo inesperado. Conta A: " + saldoA + " | Conta B: " + saldoB);
        }
        sucesso("Cálculo dos saldos com receitas, despesas e transferências");

        // 6. EXCLUSAO DE REGISTROS
        movimentacaoService.excluir(receitaId);
        movimentacaoService.excluir(despesaId);
        transferenciaService.excluir(transferenciaId);

        if (existeMovimentacao(receitaId, null)
                || existeMovimentacao(despesaId, null)
                || existeTransferencia(transferenciaId, null)) {
            throw new IllegalStateException("Um ou mais registros não foram excluídos.");
        }
        sucesso("Exclusão de movimentações e transferências");

        categoriaService.excluir(categoriaReceitaId);
        categoriaService.excluir(categoriaDespesaId);
        contaService.excluir(contaAId);
        contaService.excluir(contaBId);

        if (existeConta(contaAId, null) || existeConta(contaBId, null)
                || existeCategoria(categoriaReceitaId, null)
                || existeCategoria(categoriaDespesaId, null)) {
            throw new IllegalStateException("Uma ou mais contas/categorias não foram excluídas.");
        }
        sucesso("Exclusão de contas e categorias");
    }

    // METODOS AUXILIARES PARA LOCALIZAR E CONFERIR REGISTROS
    private static int buscarContaId(String nome) throws SQLException {
        for (Conta conta : contaService.listar()) {
            if (nome.equals(conta.getNome()))
                return conta.getId();
        }
        return -1;
    }

    private static int buscarCategoriaId(String nome) throws SQLException {
        for (Categoria categoria : categoriaService.listar()) {
            if (nome.equals(categoria.getNome()))
                return categoria.getId();
        }
        return -1;
    }

    private static int buscarMovimentacaoId(String descricao) throws SQLException {
        for (Movimentacao movimentacao : movimentacaoService.listar()) {
            if (descricao.equals(movimentacao.getDescricao()))
                return movimentacao.getId();
        }
        return -1;
    }

    private static int buscarTransferenciaId(String descricao) throws SQLException {
        for (Transferencia transferencia : transferenciaService.listar()) {
            if (descricao.equals(transferencia.getDescricao()))
                return transferencia.getId();
        }
        return -1;
    }

    private static boolean existeConta(int id, String nome) throws SQLException {
        for (Conta conta : contaService.listar()) {
            if (conta.getId() == id && (nome == null || nome.equals(conta.getNome())))
                return true;
        }
        return false;
    }

    private static boolean existeCategoria(int id, String nome) throws SQLException {
        for (Categoria categoria : categoriaService.listar()) {
            if (categoria.getId() == id && (nome == null || nome.equals(categoria.getNome())))
                return true;
        }
        return false;
    }

    private static boolean existeMovimentacao(int id, String descricao) throws SQLException {
        for (Movimentacao movimentacao : movimentacaoService.listar()) {
            if (movimentacao.getId() == id
                    && (descricao == null || descricao.equals(movimentacao.getDescricao())))
                return true;
        }
        return false;
    }

    private static boolean existeTransferencia(int id, String descricao) throws SQLException {
        for (Transferencia transferencia : transferenciaService.listar()) {
            if (transferencia.getId() == id
                    && (descricao == null || descricao.equals(transferencia.getDescricao())))
                return true;
        }
        return false;
    }

    // REMOVER QUALQUER REGISTRO TEMPORARIO QUE TENHA SOBRADO
    private static void limparRegistrosDeTeste(String marcador) {
        System.out.println("\nLimpando registros temporários do teste...");

        try {
            List<Movimentacao> movimentacoes = movimentacaoService.listar();
            for (Movimentacao m : movimentacoes) {
                if (m.getDescricao() != null && m.getDescricao().startsWith(marcador)) {
                    movimentacaoService.excluir(m.getId());
                }
            }

            List<Transferencia> transferencias = transferenciaService.listar();
            for (Transferencia t : transferencias) {
                if (t.getDescricao() != null && t.getDescricao().startsWith(marcador)) {
                    transferenciaService.excluir(t.getId());
                }
            }

            List<Conta> contas = contaService.listar();
            for (Conta c : contas) {
                if (c.getNome() != null && c.getNome().startsWith(marcador)) {
                    contaService.excluir(c.getId());
                }
            }

            List<Categoria> categorias = categoriaService.listar();
            for (Categoria c : categorias) {
                if (c.getNome() != null && c.getNome().startsWith(marcador)) {
                    categoriaService.excluir(c.getId());
                }
            }

            System.out.println("Limpeza concluída.");

        } catch (Exception e) {
            System.out.println("Aviso: não foi possível concluir toda a limpeza: " + e.getMessage());
        }
    }

    private static void sucesso(String mensagem) {
        System.out.println("[OK] " + mensagem);
    }
}
