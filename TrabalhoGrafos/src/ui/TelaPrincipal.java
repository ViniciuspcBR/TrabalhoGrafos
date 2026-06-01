package ui;

import config.Configuracao;
import config.LeitorConfiguracao;
import service.ProcessadorArquivos;

import javax.swing.*;
import java.awt.*;

public class TelaPrincipal extends JFrame {

    private Configuracao config;
    private JTextArea txtLog;

    public TelaPrincipal() {
        super("Dijkstra - Grafos");
        initComponents();
        setLocationRelativeTo(null); // centraliza na tela
        setVisible(true);
        carregarConfig();            // tenta carregar config ao iniciar
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 450);

        // ── Menu ──────────────────────────────────
        JMenuBar menuBar = new JMenuBar();

        JMenu menuOpcoes = new JMenu("Opções");
        JMenuItem itemVisivel = new JMenuItem("Visível");
        JMenuItem itemConfig  = new JMenuItem("Configurações");
        JMenuItem itemSair    = new JMenuItem("Sair");

        menuOpcoes.add(itemVisivel);
        menuOpcoes.add(itemConfig);
        menuOpcoes.addSeparator();
        menuOpcoes.add(itemSair);
        menuBar.add(menuOpcoes);
        setJMenuBar(menuBar);

        // ── Painel central: log de processamento ──
        txtLog = new JTextArea();
        txtLog.setEditable(false);
        txtLog.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(txtLog);
        scroll.setBorder(BorderFactory.createTitledBorder("Log"));
        add(scroll, BorderLayout.CENTER);

        // ── Botão processar ───────────────────────
        JButton btnProcessar = new JButton("▶ Processar arquivos agora");
        btnProcessar.setBackground(new Color(0, 120, 0));
        btnProcessar.setForeground(Color.WHITE);
        add(btnProcessar, BorderLayout.SOUTH);

        // ── Eventos ───────────────────────────────
        itemConfig.addActionListener(e -> abrirConfiguracoes());
        itemVisivel.addActionListener(e -> abrirTelaVisivel());
        itemSair.addActionListener(e -> System.exit(0));
        btnProcessar.addActionListener(e -> processarArquivos());
    }

    private void carregarConfig() {
        try {
            LeitorConfiguracao leitor = new LeitorConfiguracao();
            config = leitor.ler();
            log("Configuração carregada. Pasta: " + "C:\\Teste");
        } catch (Exception e) {
            log("AVISO: " + e.getMessage());
            log("Acesse Opções > Configurações para configurar.");
            // abre configurações automaticamente na primeira vez
            SwingUtilities.invokeLater(this::abrirConfiguracoes);
        }
    }

    private void processarArquivos() {
        if (config == null) {
            JOptionPane.showMessageDialog(this,
                    "Configure o sistema primeiro.\nAcesse: Opções > Configurações",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // roda em thread separada para não travar a tela
        new Thread(() -> {
            ProcessadorArquivos proc = new ProcessadorArquivos(config);
            proc.setLogCallback(msg -> SwingUtilities.invokeLater(() -> log(msg)));
            proc.processarTodos();
        }).start();
    }

    private void abrirConfiguracoes() {
        TelaConfiguracao tela = new TelaConfiguracao(this, config);
        tela.setVisible(true);
        if (tela.isSalvo()) {
            config = tela.getConfiguracao();
            log("Configurações atualizadas.");
        }
    }

    private void abrirTelaVisivel() {
        if (config == null) {
            JOptionPane.showMessageDialog(this,
                    "Configure o sistema primeiro.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        new TelaVisivel(this, config).setVisible(true);
    }

    public void log(String msg) {
        txtLog.append(msg + "\n");
        txtLog.setCaretPosition(txtLog.getDocument().getLength());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TelaPrincipal::new);
    }
}