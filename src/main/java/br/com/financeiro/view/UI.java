package br.com.financeiro.view;

// Esta classe reúne componentes, cores e formatações compartilhadas pelas telas.

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public final class UI {

    public static final Color NAVY = new Color(20, 32, 51);
    public static final Color NAVY_LIGHT = new Color(31, 47, 70);
    public static final Color BACKGROUND = new Color(245, 247, 250);
    public static final Color SURFACE = Color.WHITE;
    public static final Color TEXT = new Color(36, 48, 65);
    public static final Color MUTED = new Color(119, 132, 149);
    public static final Color BORDER = new Color(229, 234, 240);
    public static final Color BLUE = new Color(55, 112, 220);
    public static final Color GREEN = new Color(28, 154, 111);
    public static final Color RED = new Color(215, 79, 89);
    public static final Color ORANGE = new Color(222, 145, 54);

    private UI() {
    }

    public static String dinheiro(double valor) {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(valor);
    }

    public static JButton botao(String texto, Color fundo) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Segoe UI", Font.BOLD, 13));
        botao.setForeground(Color.WHITE);
        botao.setBackground(fundo);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        botao.setOpaque(true);
        botao.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return botao;
    }

    public static JButton botaoNeutro(String texto) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Segoe UI", Font.BOLD, 13));
        botao.setForeground(TEXT);
        botao.setBackground(Color.WHITE);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(9, 14, 9, 14)));
        botao.setOpaque(true);
        botao.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return botao;
    }

    public static JLabel rotulo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(MUTED);
        return label;
    }

    public static JLabel titulo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", Font.BOLD, 25));
        label.setForeground(TEXT);
        return label;
    }

    public static void estilizarTabela(JTable tabela) {
        tabela.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabela.setForeground(TEXT);
        tabela.setBackground(Color.WHITE);
        tabela.setSelectionBackground(new Color(225, 237, 255));
        tabela.setSelectionForeground(TEXT);
        tabela.setRowHeight(37);
        tabela.setShowVerticalLines(false);
        tabela.setShowHorizontalLines(true);
        tabela.setGridColor(BORDER);
        tabela.setFillsViewportHeight(true);
        tabela.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tabela.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = tabela.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setForeground(MUTED);
        header.setBackground(new Color(249, 250, 252));
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        header.setPreferredSize(new java.awt.Dimension(header.getPreferredSize().width, 39));

        DefaultTableCellRenderer centralizado = new DefaultTableCellRenderer();
        centralizado.setHorizontalAlignment(SwingConstants.CENTER);
        tabela.getColumnModel().getColumn(0).setCellRenderer(centralizado);
    }

    public static javax.swing.JPanel cartao() {
        javax.swing.JPanel painel = new javax.swing.JPanel();
        painel.setBackground(SURFACE);
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        return painel;
    }

    public static void mensagemErro(Component pai, Exception erro) {
        String mensagem = erro.getMessage();
        if (mensagem == null || mensagem.isBlank()) {
            mensagem = erro.getClass().getSimpleName();
        }
        javax.swing.JOptionPane.showMessageDialog(
                pai, mensagem, "Não foi possível concluir", javax.swing.JOptionPane.ERROR_MESSAGE);
    }

    public static void mensagemSucesso(Component pai, String mensagem) {
        javax.swing.JOptionPane.showMessageDialog(
                pai, mensagem, "Operação concluída", javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }

    public static void configurarCampo(javax.swing.JComponent campo) {
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        campo.setForeground(TEXT);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(7, 9, 7, 9)));
        if (campo instanceof javax.swing.JTextField texto) {
            texto.setColumns(22);
        }
    }
}
