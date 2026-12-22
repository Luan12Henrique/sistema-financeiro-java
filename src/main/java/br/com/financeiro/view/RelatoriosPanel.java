package br.com.financeiro.view;

// Esta tela consolida receitas e despesas pagas e apresenta gastos por categoria.

import br.com.financeiro.model.Categoria;
import br.com.financeiro.model.Movimentacao;
import br.com.financeiro.service.CategoriaService;
import br.com.financeiro.service.MovimentacaoService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class RelatoriosPanel extends JPanel implements Refreshable {

    private final MovimentacaoService movimentacaoService = new MovimentacaoService();
    private final CategoriaService categoriaService = new CategoriaService();
    private final JPanel indicadores = new JPanel(new GridLayout(1, 3, 13, 0));
    private final DefaultTableModel modeloCategorias = new DefaultTableModel(
            new Object[]{"Categoria", "Lançamentos", "Total pago"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabelaCategorias = new JTable(modeloCategorias);
    private final DefaultTableModel modeloMeses = new DefaultTableModel(
            new Object[]{"Mês", "Receitas", "Despesas", "Resultado"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabelaMeses = new JTable(modeloMeses);
    private final CategoriaChart grafico = new CategoriaChart();

    public RelatoriosPanel() {
        montarTela();
    }

    private void montarTela() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UI.BACKGROUND);
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 4));
        textos.setOpaque(false);
        textos.add(UI.titulo("Relatórios"));
        textos.add(UI.rotulo("Analise os valores pagos e a distribuição das despesas."));
        topo.add(textos, BorderLayout.WEST);
        var atualizar = UI.botaoNeutro("Atualizar relatórios");
        atualizar.addActionListener(e -> refreshData());
        topo.add(atualizar, BorderLayout.EAST);
        add(topo, BorderLayout.NORTH);

        indicadores.setOpaque(false);
        JPanel corpo = new JPanel(new BorderLayout(0, 14));
        corpo.setOpaque(false);
        JPanel detalhe = new JPanel(new GridLayout(1, 2, 14, 0));
        detalhe.setOpaque(false);

        JPanel cartaoTabela = UI.cartao();
        cartaoTabela.setLayout(new BorderLayout(0, 9));
        cartaoTabela.add(tituloCartao("Despesas por categoria", "Somente movimentações com status pago"), BorderLayout.NORTH);
        UI.estilizarTabela(tabelaCategorias);
        JScrollPane scrollCategorias = new JScrollPane(tabelaCategorias);
        scrollCategorias.setBorder(BorderFactory.createEmptyBorder());
        cartaoTabela.add(scrollCategorias, BorderLayout.CENTER);
        detalhe.add(cartaoTabela);

        JPanel cartaoGrafico = UI.cartao();
        cartaoGrafico.setLayout(new BorderLayout(0, 9));
        cartaoGrafico.add(tituloCartao("Distribuição das despesas", "Valores pagos no mês atual"), BorderLayout.NORTH);
        cartaoGrafico.add(grafico, BorderLayout.CENTER);
        detalhe.add(cartaoGrafico);

        JPanel cartaoMeses = UI.cartao();
        cartaoMeses.setLayout(new BorderLayout(0, 9));
        cartaoMeses.add(tituloCartao("Evolução mensal", "Últimos seis meses registrados"), BorderLayout.NORTH);
        UI.estilizarTabela(tabelaMeses);
        JScrollPane scrollMeses = new JScrollPane(tabelaMeses);
        scrollMeses.setBorder(BorderFactory.createEmptyBorder());
        scrollMeses.setPreferredSize(new Dimension(400, 165));
        cartaoMeses.add(scrollMeses, BorderLayout.CENTER);

        corpo.add(detalhe, BorderLayout.CENTER);
        corpo.add(cartaoMeses, BorderLayout.SOUTH);
        JPanel conteudo = new JPanel(new BorderLayout(0, 14));
        conteudo.setOpaque(false);
        conteudo.add(indicadores, BorderLayout.NORTH);
        conteudo.add(corpo, BorderLayout.CENTER);
        add(conteudo, BorderLayout.CENTER);
    }

    private JPanel tituloCartao(String titulo, String subtitulo) {
        JPanel painel = new JPanel(new GridLayout(2, 1, 0, 3));
        painel.setOpaque(false);
        JLabel t = new JLabel(titulo);
        t.setFont(new Font("Segoe UI", Font.BOLD, 15));
        t.setForeground(UI.TEXT);
        painel.add(t);
        painel.add(UI.rotulo(subtitulo));
        return painel;
    }

    @Override
    public void refreshData() {
        try {
            List<Movimentacao> movimentos = movimentacaoService.listar();
            List<Categoria> categorias = categoriaService.listar();
            Map<Integer, String> nomes = new LinkedHashMap<>();
            for (Categoria c : categorias) nomes.put(c.getId(), c.getNome());

            String mesAtual = YearMonth.now().toString();
            double receitasMes = 0;
            double despesasMes = 0;
            Map<Integer, Double> despesasCategoria = new LinkedHashMap<>();
            Map<Integer, Integer> quantidadeCategoria = new LinkedHashMap<>();
            for (Movimentacao m : movimentos) {
                if (!"pago".equalsIgnoreCase(m.getStatus())) continue;
                if (m.getData() != null && m.getData().startsWith(mesAtual)) {
                    if ("receita".equalsIgnoreCase(m.getTipo())) receitasMes += m.getValor();
                    if ("despesa".equalsIgnoreCase(m.getTipo())) {
                        despesasMes += m.getValor();
                        despesasCategoria.merge(m.getCategoriaId(), m.getValor(), Double::sum);
                        quantidadeCategoria.merge(m.getCategoriaId(), 1, Integer::sum);
                    }
                }
            }
            montarIndicadores(receitasMes, despesasMes);
            preencherCategorias(despesasCategoria, quantidadeCategoria, nomes);
            grafico.setDados(despesasCategoria, nomes);
            preencherMeses(movimentos);
        } catch (Exception e) {
            UI.mensagemErro(this, e);
        }
    }

    private void montarIndicadores(double receitas, double despesas) {
        indicadores.removeAll();
        indicadores.add(indicador("RECEITAS PAGAS NO MÊS", UI.dinheiro(receitas), UI.GREEN));
        indicadores.add(indicador("DESPESAS PAGAS NO MÊS", UI.dinheiro(despesas), UI.RED));
        indicadores.add(indicador("RESULTADO DO MÊS", UI.dinheiro(receitas - despesas), receitas >= despesas ? UI.GREEN : UI.RED));
        indicadores.revalidate();
        indicadores.repaint();
    }

    private JPanel indicador(String titulo, String valor, Color cor) {
        JPanel painel = UI.cartao();
        painel.setLayout(new GridLayout(2, 1, 0, 7));
        JLabel t = new JLabel(titulo);
        t.setFont(new Font("Segoe UI", Font.BOLD, 10));
        t.setForeground(UI.MUTED);
        JLabel v = new JLabel(valor);
        v.setFont(new Font("Segoe UI", Font.BOLD, 20));
        v.setForeground(cor);
        painel.add(t); painel.add(v);
        return painel;
    }

    private void preencherCategorias(Map<Integer, Double> valores, Map<Integer, Integer> quantidades, Map<Integer, String> nomes) {
        modeloCategorias.setRowCount(0);
        List<Map.Entry<Integer, Double>> entradas = new ArrayList<>(valores.entrySet());
        entradas.sort(Map.Entry.<Integer, Double>comparingByValue().reversed());
        for (Map.Entry<Integer, Double> entrada : entradas) {
            modeloCategorias.addRow(new Object[]{nomes.getOrDefault(entrada.getKey(), "Categoria removida"),
                    quantidades.getOrDefault(entrada.getKey(), 0), UI.dinheiro(entrada.getValue())});
        }
        if (entradas.isEmpty()) modeloCategorias.addRow(new Object[]{"Sem despesas pagas neste mês", 0, UI.dinheiro(0)});
    }

    private void preencherMeses(List<Movimentacao> movimentos) {
        modeloMeses.setRowCount(0);
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("MM/yyyy");
        YearMonth atual = YearMonth.now();
        for (int deslocamento = 5; deslocamento >= 0; deslocamento--) {
            YearMonth mes = atual.minusMonths(deslocamento);
            double receitas = 0;
            double despesas = 0;
            for (Movimentacao m : movimentos) {
                if (!"pago".equalsIgnoreCase(m.getStatus()) || m.getData() == null) continue;
                if (m.getData().startsWith(mes.toString())) {
                    if ("receita".equalsIgnoreCase(m.getTipo())) receitas += m.getValor();
                    if ("despesa".equalsIgnoreCase(m.getTipo())) despesas += m.getValor();
                }
            }
            modeloMeses.addRow(new Object[]{mes.atDay(1).format(formato), UI.dinheiro(receitas),
                    UI.dinheiro(despesas), UI.dinheiro(receitas - despesas)});
        }
    }

    private static class CategoriaChart extends JPanel {
        private Map<Integer, Double> valores = new LinkedHashMap<>();
        private Map<Integer, String> nomes = new LinkedHashMap<>();

        CategoriaChart() {
            setOpaque(false);
            setPreferredSize(new Dimension(350, 250));
        }

        void setDados(Map<Integer, Double> valores, Map<Integer, String> nomes) {
            this.valores = new LinkedHashMap<>(valores);
            this.nomes = new LinkedHashMap<>(nomes);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            List<Map.Entry<Integer, Double>> dados = new ArrayList<>(valores.entrySet());
            dados.sort(Map.Entry.<Integer, Double>comparingByValue().reversed());
            double maximo = dados.stream().mapToDouble(Map.Entry::getValue).max().orElse(0);
            int y = 18;
            int larguraMaxima = Math.max(70, getWidth() - 205);
            g.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            for (int i = 0; i < Math.min(7, dados.size()); i++) {
                Map.Entry<Integer, Double> item = dados.get(i);
                String nome = nomes.getOrDefault(item.getKey(), "Categoria");
                if (nome.length() > 17) nome = nome.substring(0, 16) + "…";
                g.setColor(UI.TEXT);
                g.drawString(nome, 2, y + 13);
                int barra = maximo <= 0 ? 0 : (int) (larguraMaxima * item.getValue() / maximo);
                g.setColor(new Color(231, 237, 246));
                g.fillRoundRect(105, y, larguraMaxima, 16, 8, 8);
                g.setColor(UI.BLUE);
                g.fillRoundRect(105, y, barra, 16, 8, 8);
                g.setColor(UI.MUTED);
                String percentual = maximo <= 0 ? "0%" : String.format(java.util.Locale.ROOT, "%.0f%%", item.getValue() * 100 / valores.values().stream().mapToDouble(Double::doubleValue).sum());
                g.drawString(percentual, 112 + larguraMaxima + 7, y + 13);
                y += 31;
            }
            if (dados.isEmpty()) {
                g.setColor(UI.MUTED);
                g.drawString("Não há despesas pagas para exibir.", 8, 28);
            }
            g.dispose();
        }
    }
}
