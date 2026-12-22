package br.com.financeiro.view;

// Esta classe monta a janela principal e controla a navegação entre as telas.

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final JPanel sidebar = new JPanel();
    private final JLabel tituloPagina = new JLabel("Visão geral");
    private final Map<String, JPanel> telas = new LinkedHashMap<>();
    private final Map<String, JButton> botoes = new LinkedHashMap<>();
    private String telaAtual = "dashboard";

    public MainFrame() {
        super("Financeiro | Controle financeiro pessoal");
        configurarJanela();
        montarEstrutura();
        registrarTelas();
        navegar("dashboard", "Visão geral");
    }

    private void configurarJanela() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 680));
        setSize(1360, 850);
        setLocationRelativeTo(null);
        setBackground(UI.BACKGROUND);
    }

    private void montarEstrutura() {
        setLayout(new BorderLayout());
        sidebar.setBackground(UI.NAVY);
        sidebar.setPreferredSize(new Dimension(236, 0));
        sidebar.setLayout(new javax.swing.BoxLayout(sidebar, javax.swing.BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 14, 18, 14));

        JPanel marca = new JPanel(new BorderLayout(0, 5));
        marca.setOpaque(false);
        JLabel simbolo = new JLabel("R$", SwingConstants.CENTER);
        simbolo.setOpaque(true);
        simbolo.setBackground(new Color(53, 111, 220));
        simbolo.setForeground(Color.WHITE);
        simbolo.setFont(new Font("Segoe UI", Font.BOLD, 17));
        simbolo.setPreferredSize(new Dimension(42, 42));
        JLabel nome = new JLabel("FINANCEIRO");
        nome.setForeground(Color.WHITE);
        nome.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JLabel subtitulo = new JLabel("CONTROLE PESSOAL");
        subtitulo.setForeground(new Color(158, 174, 195));
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        JPanel textosMarca = new JPanel();
        textosMarca.setOpaque(false);
        textosMarca.setLayout(new javax.swing.BoxLayout(textosMarca, javax.swing.BoxLayout.Y_AXIS));
        textosMarca.add(nome);
        textosMarca.add(subtitulo);
        marca.add(simbolo, BorderLayout.WEST);
        marca.add(textosMarca, BorderLayout.CENTER);
        marca.setBorder(BorderFactory.createEmptyBorder(0, 4, 34, 4));
        sidebar.add(marca);

        JLabel menuLabel = new JLabel("MENU PRINCIPAL");
        menuLabel.setForeground(new Color(130, 148, 173));
        menuLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        menuLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 0));
        menuLabel.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(menuLabel);

        adicionarNavegacao("dashboard", "▦", "Visão geral");
        adicionarNavegacao("contas", "▣", "Contas");
        adicionarNavegacao("categorias", "◈", "Categorias");
        adicionarNavegacao("movimentacoes", "↕", "Movimentações");
        adicionarNavegacao("transferencias", "⇄", "Transferências");
        adicionarNavegacao("relatorios", "▥", "Relatórios");

        sidebar.add(javax.swing.Box.createVerticalGlue());
        JLabel rodape = new JLabel("Sistema financeiro pessoal");
        rodape.setForeground(new Color(130, 148, 173));
        rodape.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        rodape.setBorder(BorderFactory.createEmptyBorder(12, 8, 0, 0));
        rodape.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(rodape);

        JPanel areaDireita = new JPanel(new BorderLayout());
        areaDireita.setBackground(UI.BACKGROUND);
        areaDireita.add(criarCabecalho(), BorderLayout.NORTH);
        cards.setBackground(UI.BACKGROUND);
        cards.setBorder(BorderFactory.createEmptyBorder(22, 25, 24, 25));
        areaDireita.add(cards, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(areaDireita, BorderLayout.CENTER);
    }

    private JPanel criarCabecalho() {
        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setBackground(Color.WHITE);
        cabecalho.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UI.BORDER),
                BorderFactory.createEmptyBorder(17, 28, 17, 28)));

        tituloPagina.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tituloPagina.setForeground(UI.TEXT);
        JLabel data = new JLabel(LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, dd 'de' MMMM 'de' yyyy", java.util.Locale.forLanguageTag("pt-BR"))));
        data.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        data.setForeground(UI.MUTED);

        JPanel lado = new JPanel(new BorderLayout(0, 2));
        lado.setOpaque(false);
        lado.add(tituloPagina, BorderLayout.NORTH);
        lado.add(data, BorderLayout.SOUTH);
        cabecalho.add(lado, BorderLayout.WEST);
        return cabecalho;
    }

    private void adicionarNavegacao(String chave, String icone, String texto) {
        JButton botao = new JButton("  " + icone + "     " + texto);
        botao.setHorizontalAlignment(SwingConstants.LEFT);
        botao.setAlignmentX(LEFT_ALIGNMENT);
        botao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 47));
        botao.setPreferredSize(new Dimension(205, 47));
        botao.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        botao.setForeground(new Color(207, 217, 230));
        botao.setBackground(UI.NAVY);
        botao.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 8));
        botao.setFocusPainted(false);
        botao.setOpaque(true);
        botao.setMargin(new Insets(0, 0, 0, 0));
        botao.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        botao.addActionListener(e -> navegar(chave, texto));
        botoes.put(chave, botao);
        sidebar.add(botao);
        sidebar.add(javax.swing.Box.createVerticalStrut(5));
    }

    private void registrarTelas() {
        DashboardPanel dashboard = new DashboardPanel();
        ContasPanel contas = new ContasPanel(this::atualizarTodasTelas);
        CategoriasPanel categorias = new CategoriasPanel(this::atualizarTodasTelas);
        MovimentacoesPanel movimentacoes = new MovimentacoesPanel(this::atualizarTodasTelas);
        TransferenciasPanel transferencias = new TransferenciasPanel(this::atualizarTodasTelas);
        RelatoriosPanel relatorios = new RelatoriosPanel();

        adicionarTela("dashboard", dashboard);
        adicionarTela("contas", contas);
        adicionarTela("categorias", categorias);
        adicionarTela("movimentacoes", movimentacoes);
        adicionarTela("transferencias", transferencias);
        adicionarTela("relatorios", relatorios);
    }

    private void adicionarTela(String chave, JPanel painel) {
        telas.put(chave, painel);
        cards.add(painel, chave);
    }

    private void navegar(String chave, String titulo) {
        telaAtual = chave;
        tituloPagina.setText(titulo);
        cardLayout.show(cards, chave);
        atualizarEstadoBotoes();
        atualizarTelaAtual();
    }

    private void atualizarEstadoBotoes() {
        for (Map.Entry<String, JButton> entrada : botoes.entrySet()) {
            boolean selecionado = entrada.getKey().equals(telaAtual);
            JButton botao = entrada.getValue();
            botao.setBackground(selecionado ? UI.NAVY_LIGHT : UI.NAVY);
            botao.setForeground(selecionado ? Color.WHITE : new Color(207, 217, 230));
            botao.setFont(new Font("Segoe UI", selecionado ? Font.BOLD : Font.PLAIN, 13));
        }
    }

    private void atualizarTelaAtual() {
        JPanel painel = telas.get(telaAtual);
        if (painel instanceof Refreshable atualizavel) {
            atualizavel.refreshData();
        }
    }

    private void atualizarTodasTelas() {
        for (JPanel painel : telas.values()) {
            if (painel instanceof Refreshable atualizavel) {
                atualizavel.refreshData();
            }
        }
    }
}
