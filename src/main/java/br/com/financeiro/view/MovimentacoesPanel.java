package br.com.financeiro.view;

// Esta tela gerencia receitas e despesas e respeita as validações do MovimentacaoService.

import br.com.financeiro.model.Categoria;
import br.com.financeiro.model.Conta;
import br.com.financeiro.model.Movimentacao;
import br.com.financeiro.service.CategoriaService;
import br.com.financeiro.service.ContaService;
import br.com.financeiro.service.MovimentacaoService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class MovimentacoesPanel extends JPanel implements Refreshable {

    private final MovimentacaoService service = new MovimentacaoService();
    private final ContaService contaService = new ContaService();
    private final CategoriaService categoriaService = new CategoriaService();
    private final Runnable onDataChanged;
    private final List<Movimentacao> movimentacoes = new ArrayList<>();
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Descrição", "Tipo", "Status", "Valor", "Data", "Conta", "Categoria"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabela = new JTable(modelo);

    public MovimentacoesPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        montarTela();
    }

    private void montarTela() {
        setLayout(new BorderLayout(0, 17));
        setBackground(UI.BACKGROUND);
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 4));
        textos.setOpaque(false);
        textos.add(UI.titulo("Movimentações"));
        textos.add(UI.rotulo("Acompanhe receitas, despesas, pagamentos e lançamentos pendentes."));
        topo.add(textos, BorderLayout.WEST);
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acoes.setOpaque(false);
        var atualizar = UI.botaoNeutro("Atualizar");
        var editar = UI.botaoNeutro("Editar selecionada");
        var excluir = UI.botaoNeutro("Excluir");
        var nova = UI.botao("+ Nova movimentação", UI.BLUE);
        atualizar.addActionListener(e -> refreshData());
        editar.addActionListener(e -> editarSelecionada());
        excluir.addActionListener(e -> excluirSelecionada());
        nova.addActionListener(e -> abrirFormulario(null));
        acoes.add(atualizar); acoes.add(editar); acoes.add(excluir); acoes.add(nova);
        topo.add(acoes, BorderLayout.EAST);
        add(topo, BorderLayout.NORTH);

        JPanel cartao = UI.cartao();
        cartao.setLayout(new BorderLayout());
        UI.estilizarTabela(tabela);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabela.getColumnModel().getColumn(0).setMaxWidth(60);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(115);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(95);
        cartao.add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(cartao, BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        try {
            List<Conta> contas = contaService.listar();
            List<Categoria> categorias = categoriaService.listar();
            Map<Integer, String> nomesContas = new HashMap<>();
            Map<Integer, String> nomesCategorias = new HashMap<>();
            contas.forEach(c -> nomesContas.put(c.getId(), c.getNome()));
            categorias.forEach(c -> nomesCategorias.put(c.getId(), c.getNome()));

            movimentacoes.clear();
            movimentacoes.addAll(service.listar());
            movimentacoes.sort((a, b) -> b.getData().compareTo(a.getData()));
            modelo.setRowCount(0);
            for (Movimentacao m : movimentacoes) {
                modelo.addRow(new Object[]{m.getId(), m.getDescricao(), capitalizar(m.getTipo()),
                        capitalizar(m.getStatus()), UI.dinheiro(m.getValor()), m.getData(),
                        nomesContas.getOrDefault(m.getContaId(), "Conta removida"),
                        nomesCategorias.getOrDefault(m.getCategoriaId(), "Categoria removida")});
            }
        } catch (Exception e) {
            UI.mensagemErro(this, e);
        }
    }

    private String capitalizar(String texto) {
        if (texto == null || texto.isBlank()) return "";
        return texto.substring(0, 1).toUpperCase() + texto.substring(1).toLowerCase();
    }

    private Movimentacao selecionada() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione uma movimentação na tabela.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int id = (int) modelo.getValueAt(tabela.convertRowIndexToModel(linha), 0);
        return movimentacoes.stream().filter(m -> m.getId() == id).findFirst().orElse(null);
    }

    private void abrirFormulario(Movimentacao movimento) {
        try {
            List<Conta> contas = contaService.listar();
            if (contas.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Cadastre uma conta antes de registrar movimentações.", "Nenhuma conta cadastrada", JOptionPane.WARNING_MESSAGE);
                return;
            }
            JTextField descricao = new JTextField(movimento == null ? "" : movimento.getDescricao(), 22);
            JTextField valor = new JTextField(movimento == null ? "" : String.valueOf(movimento.getValor()), 22);
            JTextField data = new JTextField(movimento == null ? LocalDate.now().toString() : movimento.getData(), 22);
            JComboBox<String> tipo = new JComboBox<>(new String[]{"receita", "despesa"});
            JComboBox<String> status = new JComboBox<>(new String[]{"pago", "pendente"});
            JComboBox<ComboItem<Conta>> conta = new JComboBox<>();
            JComboBox<ComboItem<Categoria>> categoria = new JComboBox<>();
            if (movimento != null) {
                tipo.setSelectedItem(movimento.getTipo().toLowerCase());
                status.setSelectedItem(movimento.getStatus().toLowerCase());
            }
            for (Conta c : contas) conta.addItem(new ComboItem<>(c.getNome() + " (#" + c.getId() + ")", c));
            if (movimento != null) {
                for (int i = 0; i < conta.getItemCount(); i++) {
                    if (conta.getItemAt(i).getValor().getId() == movimento.getContaId()) conta.setSelectedIndex(i);
                }
            }
            carregarCategorias(categoria, (String) tipo.getSelectedItem(), movimento == null ? -1 : movimento.getCategoriaId());
            tipo.addActionListener(e -> carregarCategorias(categoria, (String) tipo.getSelectedItem(), -1));

            UI.configurarCampo(descricao); UI.configurarCampo(valor); UI.configurarCampo(data);
            UI.configurarCampo(tipo); UI.configurarCampo(status); UI.configurarCampo(conta); UI.configurarCampo(categoria);
            JPanel formulario = new JPanel(new GridLayout(0, 1, 0, 6));
            adicionarCampo(formulario, "Descrição", descricao);
            adicionarCampo(formulario, "Valor (ex.: 125,50)", valor);
            adicionarCampo(formulario, "Tipo", tipo);
            adicionarCampo(formulario, "Status", status);
            adicionarCampo(formulario, "Data (AAAA-MM-DD)", data);
            adicionarCampo(formulario, "Conta", conta);
            adicionarCampo(formulario, "Categoria", categoria);

            int opcao = JOptionPane.showConfirmDialog(this, formulario,
                    movimento == null ? "Nova movimentação" : "Editar movimentação",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (opcao != JOptionPane.OK_OPTION) return;
            if (conta.getSelectedItem() == null || categoria.getSelectedItem() == null) {
                throw new IllegalArgumentException("Selecione uma conta e uma categoria.");
            }
            double valorNumerico = parseValor(valor.getText());
            Conta contaSelecionada = conta.getItemAt(conta.getSelectedIndex()).getValor();
            Categoria categoriaSelecionada = categoria.getItemAt(categoria.getSelectedIndex()).getValor();
            Movimentacao nova = new Movimentacao(movimento == null ? 0 : movimento.getId(),
                    descricao.getText().trim(), valorNumerico, (String) tipo.getSelectedItem(),
                    (String) status.getSelectedItem(), data.getText().trim(),
                    contaSelecionada.getId(), categoriaSelecionada.getId());
            if (movimento == null) service.cadastrar(nova); else service.atualizar(nova);
            onDataChanged.run();
            UI.mensagemSucesso(this, movimento == null ? "Movimentação cadastrada." : "Movimentação atualizada.");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Informe um valor numérico válido.", "Valor inválido", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            UI.mensagemErro(this, e);
        }
    }

    private double parseValor(String texto) {
        String valor = texto.trim();
        if (valor.contains(",")) valor = valor.replace(".", "").replace(',', '.');
        return Double.parseDouble(valor);
    }

    private void carregarCategorias(JComboBox<ComboItem<Categoria>> combo, String tipo, int selecionadaId) {
        combo.removeAllItems();
        try {
            for (Categoria c : categoriaService.listar()) {
                if (c.getTipo().equalsIgnoreCase(tipo)) {
                    combo.addItem(new ComboItem<>(c.getNome() + " (#" + c.getId() + ")", c));
                    if (c.getId() == selecionadaId) combo.setSelectedIndex(combo.getItemCount() - 1);
                }
            }
        } catch (Exception e) {
            UI.mensagemErro(this, e);
        }
    }

    private void adicionarCampo(JPanel painel, String texto, java.awt.Component campo) {
        painel.add(new JLabel(texto));
        painel.add(campo);
    }

    private void editarSelecionada() {
        Movimentacao movimento = selecionada();
        if (movimento != null) abrirFormulario(movimento);
    }

    private void excluirSelecionada() {
        Movimentacao movimento = selecionada();
        if (movimento == null) return;
        int resposta = JOptionPane.showConfirmDialog(this,
                "Deseja excluir a movimentação '" + movimento.getDescricao() + "'?",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (resposta != JOptionPane.YES_OPTION) return;
        try {
            service.excluir(movimento.getId());
            onDataChanged.run();
            UI.mensagemSucesso(this, "Movimentação excluída.");
        } catch (Exception e) {
            UI.mensagemErro(this, e);
        }
    }
}
