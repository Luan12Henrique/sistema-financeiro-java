package br.com.financeiro.view;

// Esta tela permite cadastrar, editar, excluir e consultar o saldo das contas.

import br.com.financeiro.model.Conta;
import br.com.financeiro.service.ContaService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class ContasPanel extends JPanel implements Refreshable {

    private final ContaService service = new ContaService();
    private final Runnable onDataChanged;
    private final List<Conta> contas = new ArrayList<>();
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Nome da conta", "Tipo", "Saldo atual"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabela = new JTable(modelo);

    public ContasPanel(Runnable onDataChanged) {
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
        textos.add(UI.titulo("Contas"));
        textos.add(UI.rotulo("Gerencie suas contas bancárias, carteiras e saldos."));
        topo.add(textos, BorderLayout.WEST);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acoes.setOpaque(false);
        var atualizar = UI.botaoNeutro("Atualizar");
        var editar = UI.botaoNeutro("Editar selecionada");
        var excluir = UI.botaoNeutro("Excluir");
        var nova = UI.botao("+ Nova conta", UI.BLUE);
        atualizar.addActionListener(e -> refreshData());
        editar.addActionListener(e -> editarSelecionada());
        excluir.addActionListener(e -> excluirSelecionada());
        nova.addActionListener(e -> abrirFormulario(null));
        acoes.add(atualizar);
        acoes.add(editar);
        acoes.add(excluir);
        acoes.add(nova);
        topo.add(acoes, BorderLayout.EAST);
        add(topo, BorderLayout.NORTH);

        JPanel cartao = UI.cartao();
        cartao.setLayout(new BorderLayout());
        UI.estilizarTabela(tabela);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(55);
        tabela.getColumnModel().getColumn(0).setMaxWidth(75);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(150);
        cartao.add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(cartao, BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        try {
            contas.clear();
            contas.addAll(service.listar());
            modelo.setRowCount(0);
            for (Conta conta : contas) {
                double saldo = service.consultarSaldo(conta.getId());
                modelo.addRow(new Object[]{conta.getId(), conta.getNome(), conta.getTipo(), UI.dinheiro(saldo)});
            }
        } catch (Exception e) {
            UI.mensagemErro(this, e);
        }
    }

    private Conta selecionada() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione uma conta na tabela.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int id = (int) modelo.getValueAt(tabela.convertRowIndexToModel(linha), 0);
        return contas.stream().filter(c -> c.getId() == id).findFirst().orElse(null);
    }

    private void abrirFormulario(Conta conta) {
        JTextField nome = new JTextField(conta == null ? "" : conta.getNome(), 22);
        JComboBox<String> tipo = new JComboBox<>(new String[]{"Banco", "Dinheiro"});
        tipo.setEditable(true);
        if (conta != null) tipo.setSelectedItem(conta.getTipo());
        UI.configurarCampo(nome);
        UI.configurarCampo(tipo);

        JPanel formulario = new JPanel(new GridLayout(0, 1, 0, 7));
        formulario.add(new JLabel("Nome da conta"));
        formulario.add(nome);
        formulario.add(new JLabel("Tipo da conta"));
        formulario.add(tipo);

        int opcao = JOptionPane.showConfirmDialog(this, formulario,
                conta == null ? "Nova conta" : "Editar conta",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcao != JOptionPane.OK_OPTION) return;

        try {
            String tipoSelecionado = String.valueOf(tipo.getSelectedItem()).trim();
            if (conta == null) {
                service.cadastrar(new Conta(0, nome.getText().trim(), tipoSelecionado));
            } else {
                service.atualizar(new Conta(conta.getId(), nome.getText().trim(), tipoSelecionado));
            }
            onDataChanged.run();
            UI.mensagemSucesso(this, conta == null ? "Conta cadastrada." : "Conta atualizada.");
        } catch (Exception e) {
            UI.mensagemErro(this, e);
        }
    }

    private void editarSelecionada() {
        Conta conta = selecionada();
        if (conta != null) abrirFormulario(conta);
    }

    private void excluirSelecionada() {
        Conta conta = selecionada();
        if (conta == null) return;
        int resposta = JOptionPane.showConfirmDialog(this,
                "Deseja realmente excluir a conta '" + conta.getNome() + "'?\nContas vinculadas a movimentações ou transferências não podem ser excluídas.",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (resposta != JOptionPane.YES_OPTION) return;
        try {
            service.excluir(conta.getId());
            onDataChanged.run();
            UI.mensagemSucesso(this, "Conta excluída.");
        } catch (Exception e) {
            UI.mensagemErro(this, e);
        }
    }
}
