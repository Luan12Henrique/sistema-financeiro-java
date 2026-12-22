package br.com.financeiro.view;

// Esta tela permite organizar as categorias usadas nas receitas e despesas.

import br.com.financeiro.model.Categoria;
import br.com.financeiro.service.CategoriaService;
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

public class CategoriasPanel extends JPanel implements Refreshable {

    private final CategoriaService service = new CategoriaService();
    private final Runnable onDataChanged;
    private final List<Categoria> categorias = new ArrayList<>();
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Nome", "Tipo"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabela = new JTable(modelo);

    public CategoriasPanel(Runnable onDataChanged) {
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
        textos.add(UI.titulo("Categorias"));
        textos.add(UI.rotulo("Classifique suas receitas e despesas para organizar os relatórios."));
        topo.add(textos, BorderLayout.WEST);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acoes.setOpaque(false);
        var atualizar = UI.botaoNeutro("Atualizar");
        var editar = UI.botaoNeutro("Editar selecionada");
        var excluir = UI.botaoNeutro("Excluir");
        var nova = UI.botao("+ Nova categoria", UI.BLUE);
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
        tabela.getColumnModel().getColumn(0).setPreferredWidth(60);
        tabela.getColumnModel().getColumn(0).setMaxWidth(80);
        cartao.add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(cartao, BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        try {
            categorias.clear();
            categorias.addAll(service.listar());
            modelo.setRowCount(0);
            for (Categoria categoria : categorias) {
                modelo.addRow(new Object[]{categoria.getId(), categoria.getNome(), capitalizar(categoria.getTipo())});
            }
        } catch (Exception e) {
            UI.mensagemErro(this, e);
        }
    }

    private String capitalizar(String texto) {
        if (texto == null || texto.isBlank()) return "";
        return texto.substring(0, 1).toUpperCase() + texto.substring(1).toLowerCase();
    }

    private Categoria selecionada() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione uma categoria na tabela.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int id = (int) modelo.getValueAt(tabela.convertRowIndexToModel(linha), 0);
        return categorias.stream().filter(c -> c.getId() == id).findFirst().orElse(null);
    }

    private void abrirFormulario(Categoria categoria) {
        JTextField nome = new JTextField(categoria == null ? "" : categoria.getNome(), 22);
        JComboBox<String> tipo = new JComboBox<>(new String[]{"receita", "despesa"});
        if (categoria != null) tipo.setSelectedItem(categoria.getTipo().toLowerCase());
        UI.configurarCampo(nome);
        UI.configurarCampo(tipo);
        JPanel formulario = new JPanel(new GridLayout(0, 1, 0, 7));
        formulario.add(new JLabel("Nome da categoria")); formulario.add(nome);
        formulario.add(new JLabel("Tipo")); formulario.add(tipo);

        int opcao = JOptionPane.showConfirmDialog(this, formulario,
                categoria == null ? "Nova categoria" : "Editar categoria",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcao != JOptionPane.OK_OPTION) return;
        try {
            if (categoria == null) {
                service.cadastrar(new Categoria(0, nome.getText().trim(), (String) tipo.getSelectedItem()));
            } else {
                service.atualizar(new Categoria(categoria.getId(), nome.getText().trim(), (String) tipo.getSelectedItem()));
            }
            onDataChanged.run();
            UI.mensagemSucesso(this, categoria == null ? "Categoria cadastrada." : "Categoria atualizada.");
        } catch (Exception e) {
            UI.mensagemErro(this, e);
        }
    }

    private void editarSelecionada() {
        Categoria categoria = selecionada();
        if (categoria != null) abrirFormulario(categoria);
    }

    private void excluirSelecionada() {
        Categoria categoria = selecionada();
        if (categoria == null) return;
        int resposta = JOptionPane.showConfirmDialog(this,
                "Deseja excluir a categoria '" + categoria.getNome() + "'?\nCategorias usadas em movimentações não podem ser excluídas.",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (resposta != JOptionPane.YES_OPTION) return;
        try {
            service.excluir(categoria.getId());
            onDataChanged.run();
            UI.mensagemSucesso(this, "Categoria excluída.");
        } catch (Exception e) {
            UI.mensagemErro(this, e);
        }
    }
}
