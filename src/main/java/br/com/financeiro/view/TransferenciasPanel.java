package br.com.financeiro.view;

// Esta tela permite movimentar valores entre duas contas do próprio usuário.

import br.com.financeiro.model.Conta;
import br.com.financeiro.model.Transferencia;
import br.com.financeiro.service.ContaService;
import br.com.financeiro.service.TransferenciaService;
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

public class TransferenciasPanel extends JPanel implements Refreshable {

    private final TransferenciaService service = new TransferenciaService();
    private final ContaService contaService = new ContaService();
    private final Runnable onDataChanged;
    private final List<Transferencia> transferencias = new ArrayList<>();
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Origem", "Destino", "Valor", "Data", "Descrição"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabela = new JTable(modelo);

    public TransferenciasPanel(Runnable onDataChanged) {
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
        textos.add(UI.titulo("Transferências"));
        textos.add(UI.rotulo("Transfira valores entre suas contas sem registrar receita ou despesa."));
        topo.add(textos, BorderLayout.WEST);
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acoes.setOpaque(false);
        var atualizar = UI.botaoNeutro("Atualizar");
        var editar = UI.botaoNeutro("Editar selecionada");
        var excluir = UI.botaoNeutro("Excluir");
        var nova = UI.botao("+ Nova transferência", UI.BLUE);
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
        cartao.add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(cartao, BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        try {
            Map<Integer, String> nomes = new HashMap<>();
            for (Conta c : contaService.listar()) nomes.put(c.getId(), c.getNome());
            transferencias.clear();
            transferencias.addAll(service.listar());
            transferencias.sort((a, b) -> b.getData().compareTo(a.getData()));
            modelo.setRowCount(0);
            for (Transferencia t : transferencias) {
                modelo.addRow(new Object[]{t.getId(), nomes.getOrDefault(t.getContaOrigemId(), "Conta removida"),
                        nomes.getOrDefault(t.getContaDestinoId(), "Conta removida"), UI.dinheiro(t.getValor()),
                        t.getData(), t.getDescricao() == null ? "—" : t.getDescricao()});
            }
        } catch (Exception e) {
            UI.mensagemErro(this, e);
        }
    }

    private Transferencia selecionada() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione uma transferência na tabela.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int id = (int) modelo.getValueAt(tabela.convertRowIndexToModel(linha), 0);
        return transferencias.stream().filter(t -> t.getId() == id).findFirst().orElse(null);
    }

    private void abrirFormulario(Transferencia transferencia) {
        try {
            List<Conta> contas = contaService.listar();
            if (contas.size() < 2) {
                JOptionPane.showMessageDialog(this, "Cadastre pelo menos duas contas para fazer uma transferência.", "Contas insuficientes", JOptionPane.WARNING_MESSAGE);
                return;
            }
            JComboBox<ComboItem<Conta>> origem = new JComboBox<>();
            JComboBox<ComboItem<Conta>> destino = new JComboBox<>();
            for (Conta c : contas) {
                ComboItem<Conta> item = new ComboItem<>(c.getNome() + " (#" + c.getId() + ")", c);
                origem.addItem(item);
                destino.addItem(new ComboItem<>(c.getNome() + " (#" + c.getId() + ")", c));
            }
            if (transferencia != null) {
                selecionarConta(origem, transferencia.getContaOrigemId());
                selecionarConta(destino, transferencia.getContaDestinoId());
            } else if (destino.getItemCount() > 1) {
                destino.setSelectedIndex(1);
            }
            JTextField valor = new JTextField(transferencia == null ? "" : String.valueOf(transferencia.getValor()), 22);
            JTextField data = new JTextField(transferencia == null ? LocalDate.now().toString() : transferencia.getData(), 22);
            JTextField descricao = new JTextField(transferencia == null || transferencia.getDescricao() == null ? "" : transferencia.getDescricao(), 22);
            UI.configurarCampo(origem); UI.configurarCampo(destino); UI.configurarCampo(valor); UI.configurarCampo(data); UI.configurarCampo(descricao);

            JPanel formulario = new JPanel(new GridLayout(0, 1, 0, 6));
            adicionarCampo(formulario, "Conta de origem", origem);
            adicionarCampo(formulario, "Conta de destino", destino);
            adicionarCampo(formulario, "Valor", valor);
            adicionarCampo(formulario, "Data (AAAA-MM-DD)", data);
            adicionarCampo(formulario, "Descrição (opcional)", descricao);
            int opcao = JOptionPane.showConfirmDialog(this, formulario,
                    transferencia == null ? "Nova transferência" : "Editar transferência",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (opcao != JOptionPane.OK_OPTION) return;

            double valorNumerico = parseValor(valor.getText());
            Conta contaOrigem = origem.getItemAt(origem.getSelectedIndex()).getValor();
            Conta contaDestino = destino.getItemAt(destino.getSelectedIndex()).getValor();
            Transferencia nova = new Transferencia(transferencia == null ? 0 : transferencia.getId(),
                    contaOrigem.getId(), contaDestino.getId(), valorNumerico,
                    data.getText().trim(), descricao.getText().trim());
            if (transferencia == null) service.cadastrar(nova); else service.atualizar(nova);
            onDataChanged.run();
            UI.mensagemSucesso(this, transferencia == null ? "Transferência cadastrada." : "Transferência atualizada.");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Informe um valor numérico válido.", "Valor inválido", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            UI.mensagemErro(this, e);
        }
    }

    private void selecionarConta(JComboBox<ComboItem<Conta>> combo, int id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getValor().getId() == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private double parseValor(String texto) {
        String valor = texto.trim();
        if (valor.contains(",")) valor = valor.replace(".", "").replace(',', '.');
        return Double.parseDouble(valor);
    }

    private void adicionarCampo(JPanel painel, String texto, java.awt.Component campo) {
        painel.add(new JLabel(texto)); painel.add(campo);
    }

    private void editarSelecionada() {
        Transferencia transferencia = selecionada();
        if (transferencia != null) abrirFormulario(transferencia);
    }

    private void excluirSelecionada() {
        Transferencia transferencia = selecionada();
        if (transferencia == null) return;
        int resposta = JOptionPane.showConfirmDialog(this,
                "Deseja excluir esta transferência? O saldo das contas será recalculado.",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (resposta != JOptionPane.YES_OPTION) return;
        try {
            service.excluir(transferencia.getId());
            onDataChanged.run();
            UI.mensagemSucesso(this, "Transferência excluída.");
        } catch (Exception e) {
            UI.mensagemErro(this, e);
        }
    }
}
