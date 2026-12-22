package br.com.financeiro;

// Esta classe inicia a interface gráfica do sistema financeiro.

import br.com.financeiro.view.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class App {

    public static void main(String[] args) {
        configurarAparencia();
        SwingUtilities.invokeLater(() -> {
            MainFrame janela = new MainFrame();
            janela.setVisible(true);
        });
    }

    private static void configurarAparencia() {
        UIManager.put("OptionPane.messageFont", new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont", new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
        UIManager.put("Panel.background", br.com.financeiro.view.UI.BACKGROUND);
    }
}
