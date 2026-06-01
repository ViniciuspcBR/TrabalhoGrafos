package ui;

import config.Configuracao;
import config.LeitorConfiguracao;

import javax.swing.*;
import java.awt.*;

public class TelaConfiguracao extends JDialog {

    private JTextField txtPasta;
    private JTextField txtSucesso;
    private JTextField txtErro;
    private boolean salvo = false;
    private Configuracao configuracao;

    public TelaConfiguracao(Frame parent, Configuracao configAtual) {
        super(parent, "Configuração", true); // true = modal (bloqueia a tela anterior)
        this.configuracao = configAtual != null ? configAtual : new Configuracao();
        initComponents();
        preencherCampos();
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        setSize(450, 250);
        setResizable(false);
        setLayout(new BorderLayout());

        // ── Painel de campos ──────────────────────
        JPanel painelCampos = new JPanel(new GridLayout(4, 2, 8, 8));
        painelCampos.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

        painelCampos.add(new JLabel("Pasta:"));
        txtPasta = new JTextField();
        painelCampos.add(txtPasta);

        painelCampos.add(new JLabel("Sucesso:"));
        txtSucesso = new JTextField();
        painelCampos.add(txtSucesso);

        painelCampos.add(new JLabel("Erro:"));
        txtErro = new JTextField();
        painelCampos.add(txtErro);

        painelCampos.add(new JLabel(""));

        // ── Botão salvar ──────────────────────────
        JButton btnSalvar = new JButton("SALVAR");
        btnSalvar.setBackground(new Color(0, 120, 215));
        btnSalvar.setForeground(Color.WHITE);
        btnSalvar.setFont(btnSalvar.getFont().deriveFont(Font.BOLD));

        JPanel painelBotao = new JPanel(new FlowLayout(FlowLayout.CENTER));
        painelBotao.add(btnSalvar);

        add(painelCampos, BorderLayout.CENTER);
        add(painelBotao,  BorderLayout.SOUTH);

        // ── Evento ───────────────────────────────
        btnSalvar.addActionListener(e -> salvar());
    }

    private void preencherCampos() {
        txtPasta.setText("C:\\Teste");
        txtSucesso.setText(configuracao.getProcessado()    != null ? configuracao.getProcessado()    : "C:\\Teste\\Processado");
        txtErro.setText(configuracao.getNaoProcessado() != null ? configuracao.getNaoProcessado() : "C:\\Teste\\NaoProcessado");
    }

    private void salvar() {
        String pasta   = txtPasta.getText().trim();
        String sucesso = txtSucesso.getText().trim();
        String erro    = txtErro.getText().trim();

        if (pasta.isEmpty() || sucesso.isEmpty() || erro.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Preencha todos os campos.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // valida o config.txt antes de salvar
        try {
            LeitorConfiguracao leitor = new LeitorConfiguracao();
            configuracao = leitor.ler();
            configuracao.setProcessado(sucesso);
            configuracao.setNaoProcessado(erro);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    e.getMessage(), "Erro de Configuração", JOptionPane.ERROR_MESSAGE);
            return;
        }

        salvo = true;
        dispose(); // fecha o dialog
    }

    public boolean isSalvo()              { return salvo; }
    public Configuracao getConfiguracao() { return configuracao; }
}