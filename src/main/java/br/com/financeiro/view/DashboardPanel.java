package br.com.financeiro.view;

// Esta tela apresenta um resumo financeiro e as movimentações mais recentes.

import br.com.financeiro.model.Conta;
import br.com.financeiro.model.Movimentacao;
import br.com.financeiro.service.ContaService;
import br.com.financeiro.service.MovimentacaoService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class DashboardPanel extends JPanel implements Refreshable {

    private final ContaService contaService = new ContaService();
    private final MovimentacaoService movimentacaoService = new MovimentacaoService();
    private final JPanel indicadores = new JPanel(new java.awt.GridLayout(1, 4, 13, 0));
    private final JPanel listaContas = new JPanel();
    private final ResumoGrafico grafico = new ResumoGrafico();
    private final DefaultTableModel modeloRecentes = new DefaultTableModel(
            new Object[]{"Descrição", "Tipo", "Status", "Valor", "Data"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabelaRecentes = new JTable(modeloRecentes);

    public DashboardPanel() {
        montarTela();
    }

    private void montarTela() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UI.BACKGROUND);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        JPanel textos = new JPanel(new java.awt.GridLayout(2, 1, 0, 3));
        textos.setOpaque(false);
        JLabel chamada = UI.titulo("Seu dinheiro, sob controle.");
        chamada.setFont(new Font("Segoe UI", Font.BOLD, 23));
        textos.add(chamada);
        textos.add(UI.rotulo("Aqui está o panorama das suas finanças neste mês."));
        topo.add(textos, BorderLayout.WEST);
        indicadores.setOpaque(false);
        JPanel cabecalho = new JPanel(new BorderLayout(0, 14));
        cabecalho.setOpaque(false);
        cabecalho.add(topo, BorderLayout.NORTH);
        cabecalho.add(indicadores, BorderLayout.SOUTH);
        add(cabecalho, BorderLayout.NORTH);

        JPanel centro = new JPanel(new java.awt.GridLayout(1, 2, 14, 0));
        centro.setOpaque(false);
        JPanel cartaoGrafico = UI.cartao();
        cartaoGrafico.setLayout(new BorderLayout(0, 10));
        cartaoGrafico.add(tituloCartao("Fluxo do mês", "Receitas e despesas pagas"), BorderLayout.NORTH);
        cartaoGrafico.add(grafico, BorderLayout.CENTER);
        centro.add(cartaoGrafico);

        JPanel cartaoContas = UI.cartao();
        cartaoContas.setLayout(new BorderLayout(0, 10));
        cartaoContas.add(tituloCartao("Saldo por conta", "Posição atual de cada conta"), BorderLayout.NORTH);
        listaContas.setOpaque(false);
        listaContas.setLayout(new javax.swing.BoxLayout(listaContas, javax.swing.BoxLayout.Y_AXIS));
        JScrollPane scrollContas = new JScrollPane(listaContas);
        scrollContas.setBorder(BorderFactory.createEmptyBorder());
        scrollContas.getViewport().setOpaque(false);
        scrollContas.setOpaque(false);
        cartaoContas.add(scrollContas, BorderLayout.CENTER);
        centro.add(cartaoContas);

        JPanel parteInferior = UI.cartao();
        parteInferior.setLayout(new BorderLayout(0, 9));
        parteInferior.add(tituloCartao("Movimentações recentes", "Últimos lançamentos registrados"), BorderLayout.NORTH);
        UI.estilizarTabela(tabelaRecentes);
        JScrollPane scroll = new JScrollPane(tabelaRecentes);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setPreferredSize(new Dimension(400, 170));
        parteInferior.add(scroll, BorderLayout.CENTER);

        JPanel corpo = new JPanel(new BorderLayout(0, 14));
        corpo.setOpaque(false);
        corpo.add(centro, BorderLayout.CENTER);
        corpo.add(parteInferior, BorderLayout.SOUTH);
        add(corpo, BorderLayout.CENTER);
    }

    private JPanel tituloCartao(String titulo, String subtitulo) {
        JPanel painel = new JPanel(new java.awt.GridLayout(2, 1, 0, 3));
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
            List<Conta> contas = contaService.listar();
            List<Movimentacao> movimentos = movimentacaoService.listar();
            LocalDate hoje = LocalDate.now();
            String mesAtual = hoje.toString().substring(0, 7);
            double receitas = 0;
            double despesas = 0;
            for (Movimentacao m : movimentos) {
                if (m.getData() != null && m.getData().startsWith(mesAtual)
                        && "pago".equalsIgnoreCase(m.getStatus())) {
                    if ("receita".equalsIgnoreCase(m.getTipo())) receitas += m.getValor();
                    if ("despesa".equalsIgnoreCase(m.getTipo())) despesas += m.getValor();
                }
            }
            double saldoTotal = 0;
            List<Double> saldos = new ArrayList<>();
            for (Conta conta : contas) {
                double saldo = contaService.consultarSaldo(conta.getId());
                saldos.add(saldo);
                saldoTotal += saldo;
            }
            preencherIndicadores(saldoTotal, receitas, despesas, receitas - despesas);
            grafico.setValores(receitas, despesas);
            preencherContas(contas, saldos);
            preencherRecentes(movimentos);
        } catch (Exception e) {
            UI.mensagemErro(this, e);
        }
    }

    private void preencherIndicadores(double saldo, double receitas, double despesas, double resultado) {
        indicadores.removeAll();
        indicadores.add(cartaoIndicador("SALDO TOTAL", UI.dinheiro(saldo), "Soma dos saldos das contas", UI.BLUE));
        indicadores.add(cartaoIndicador("RECEITAS DO MÊS", UI.dinheiro(receitas), "Lançamentos pagos", UI.GREEN));
        indicadores.add(cartaoIndicador("DESPESAS DO MÊS", UI.dinheiro(despesas), "Lançamentos pagos", UI.RED));
        indicadores.add(cartaoIndicador("RESULTADO DO MÊS", UI.dinheiro(resultado), "Receitas menos despesas", resultado >= 0 ? UI.GREEN : UI.RED));
        indicadores.revalidate();
        indicadores.repaint();
    }

    private JPanel cartaoIndicador(String titulo, String valor, String descricao, Color destaque) {
        JPanel painel = UI.cartao();
        painel.setLayout(new java.awt.GridLayout(3, 1, 0, 7));
        JLabel t = new JLabel(titulo);
        t.setFont(new Font("Segoe UI", Font.BOLD, 10));
        t.setForeground(UI.MUTED);
        JLabel v = new JLabel(valor);
        v.setFont(new Font("Segoe UI", Font.BOLD, 20));
        v.setForeground(destaque);
        JLabel d = UI.rotulo(descricao);
        painel.add(t); painel.add(v); painel.add(d);
        return painel;
    }

    private void preencherContas(List<Conta> contas, List<Double> saldos) {
        listaContas.removeAll();
        if (contas.isEmpty()) {
            listaContas.add(UI.rotulo("Nenhuma conta cadastrada."));
        }
        for (int i = 0; i < contas.size(); i++) {
            Conta conta = contas.get(i);
            JPanel linha = new JPanel(new BorderLayout(8, 0));
            linha.setOpaque(false);
            linha.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, UI.BORDER),
                    BorderFactory.createEmptyBorder(12, 2, 12, 2)));
            JPanel nome = new JPanel(new java.awt.GridLayout(2, 1, 0, 3));
            nome.setOpaque(false);
            JLabel n = new JLabel(conta.getNome());
            n.setFont(new Font("Segoe UI", Font.BOLD, 13));
            n.setForeground(UI.TEXT);
            nome.add(n);
            nome.add(UI.rotulo(conta.getTipo()));
            JLabel valor = new JLabel(UI.dinheiro(saldos.get(i)));
            valor.setFont(new Font("Segoe UI", Font.BOLD, 13));
            valor.setForeground(saldos.get(i) < 0 ? UI.RED : UI.TEXT);
            linha.add(nome, BorderLayout.WEST);
            linha.add(valor, BorderLayout.EAST);
            listaContas.add(linha);
        }
        listaContas.revalidate();
        listaContas.repaint();
    }

    private void preencherRecentes(List<Movimentacao> movimentos) {
        movimentos.sort(Comparator.comparing(Movimentacao::getData).reversed());
        modeloRecentes.setRowCount(0);
        for (int i = 0; i < Math.min(7, movimentos.size()); i++) {
            Movimentacao m = movimentos.get(i);
            modeloRecentes.addRow(new Object[]{m.getDescricao(), capitalizar(m.getTipo()),
                    capitalizar(m.getStatus()), UI.dinheiro(m.getValor()), m.getData()});
        }
    }

    private String capitalizar(String texto) {
        if (texto == null || texto.isBlank()) return "";
        return texto.substring(0, 1).toUpperCase() + texto.substring(1).toLowerCase();
    }

    private static class ResumoGrafico extends JPanel {
        private double receitas;
        private double despesas;

        ResumoGrafico() {
            setOpaque(false);
            setPreferredSize(new Dimension(320, 190));
        }

        void setValores(double receitas, double despesas) {
            this.receitas = receitas;
            this.despesas = despesas;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int largura = getWidth();
            int altura = getHeight();
            int baseY = altura - 38;
            int topo = 20;
            int alturaMaxima = Math.max(20, baseY - topo);
            double maximo = Math.max(Math.max(receitas, despesas), 1);
            int larguraBarra = Math.min(74, Math.max(42, largura / 6));
            int x1 = largura / 2 - larguraBarra - 18;
            int x2 = largura / 2 + 18;
            int h1 = (int) (alturaMaxima * receitas / maximo);
            int h2 = (int) (alturaMaxima * despesas / maximo);
            g.setColor(new Color(238, 242, 247));
            for (int i = 0; i < 4; i++) {
                int y = topo + i * (alturaMaxima / 3);
                g.drawLine(12, y, largura - 12, y);
            }
            g.setColor(UI.GREEN);
            g.fillRoundRect(x1, baseY - h1, larguraBarra, h1, 12, 12);
            g.setColor(UI.RED);
            g.fillRoundRect(x2, baseY - h2, larguraBarra, h2, 12, 12);
            g.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g.setColor(UI.TEXT);
            drawCentered(g, UI.dinheiro(receitas), x1 + larguraBarra / 2, Math.max(14, baseY - h1 - 8));
            drawCentered(g, UI.dinheiro(despesas), x2 + larguraBarra / 2, Math.max(14, baseY - h2 - 8));
            g.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g.setColor(UI.MUTED);
            drawCentered(g, "Receitas", x1 + larguraBarra / 2, altura - 13);
            drawCentered(g, "Despesas", x2 + larguraBarra / 2, altura - 13);
            g.dispose();
        }

        private void drawCentered(Graphics2D g, String texto, int x, int y) {
            int largura = g.getFontMetrics().stringWidth(texto);
            g.drawString(texto, x - largura / 2, y);
        }
    }
}
