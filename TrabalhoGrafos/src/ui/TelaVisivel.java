package ui;

import config.Configuracao;
import model.Aresta;
import model.Grafo;
import model.No;
import service.DijkstraService;
import service.LeitorRota;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class TelaVisivel extends JDialog {

    private JTextField       txtBuscar;
    private JTextField       txtCodOrigem, txtCidadeOrigem;
    private JTextField       txtCodDestino, txtCidadeDestino;
    private JTextField       txtKm;
    private DefaultTableModel modeloTabela;
    private JTextArea        txtResultado;

    private Grafo        grafo  = new Grafo();
    private Configuracao config;

    public TelaVisivel(Frame parent, Configuracao config) {
        super(parent, "Dijkstra - Busca por melhor caminho", true);
        this.config = config;
        initComponents();
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        setSize(750, 580);
        setLayout(new BorderLayout(5, 5));

        // ── Painel busca de arquivo ───────────────
        JPanel painelBusca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelBusca.setBorder(BorderFactory.createTitledBorder("Carregar arquivo"));
        txtBuscar = new JTextField(35);
        JButton btnBuscar = new JButton("Buscar");
        painelBusca.add(new JLabel("Arquivo:"));
        painelBusca.add(txtBuscar);
        painelBusca.add(btnBuscar);

        // ── Painel entrada manual ─────────────────
        JPanel painelManual = new JPanel(new GridBagLayout());
        painelManual.setBorder(BorderFactory.createTitledBorder("Adicionar aresta manualmente"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 5, 3, 5);

        g.gridx = 0; g.gridy = 0; painelManual.add(new JLabel("Código:"), g);
        g.gridx = 1; txtCodOrigem = new JTextField(5); painelManual.add(txtCodOrigem, g);
        g.gridx = 2; painelManual.add(new JLabel("Cidade:"), g);
        g.gridx = 3; txtCidadeOrigem = new JTextField(15); painelManual.add(txtCidadeOrigem, g);
        g.gridx = 4; painelManual.add(new JLabel("(ORIGEM)"), g);

        g.gridx = 0; g.gridy = 1; painelManual.add(new JLabel("Código:"), g);
        g.gridx = 1; txtCodDestino = new JTextField(5); painelManual.add(txtCodDestino, g);
        g.gridx = 2; painelManual.add(new JLabel("Cidade:"), g);
        g.gridx = 3; txtCidadeDestino = new JTextField(15); painelManual.add(txtCidadeDestino, g);
        g.gridx = 4; painelManual.add(new JLabel("(DESTINO)"), g);

        g.gridx = 0; g.gridy = 2; painelManual.add(new JLabel("KM:"), g);
        g.gridx = 1; txtKm = new JTextField(5); painelManual.add(txtKm, g);
        JButton btnAdicionar = new JButton("+");
        g.gridx = 4; painelManual.add(btnAdicionar, g);

        // ── Tabela de arestas ─────────────────────
        String[] colunas = {"Cód. Origem", "Cidade Origem", "Cód. Destino", "Cidade Destino", "KM"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabela = new JTable(modeloTabela);
        JScrollPane scrollTabela = new JScrollPane(tabela);
        scrollTabela.setBorder(BorderFactory.createTitledBorder("Arestas"));
        scrollTabela.setPreferredSize(new Dimension(700, 160));

        // ── Resultado ─────────────────────────────
        txtResultado = new JTextArea(6, 60);
        txtResultado.setEditable(false);
        txtResultado.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollResult = new JScrollPane(txtResultado);
        scrollResult.setBorder(BorderFactory.createTitledBorder("Resultado"));

        // ── Botões ────────────────────────────────
        JButton btnSalvar   = new JButton("SALVAR");
        JButton btnProcessar = new JButton("PROCESSAR");
        btnProcessar.setBackground(new Color(0, 120, 215));
        btnProcessar.setForeground(Color.WHITE);
        btnProcessar.setFont(btnProcessar.getFont().deriveFont(Font.BOLD));

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        painelBotoes.add(btnSalvar);
        painelBotoes.add(btnProcessar);

        // ── Montagem ──────────────────────────────
        JPanel painelTopo = new JPanel();
        painelTopo.setLayout(new BoxLayout(painelTopo, BoxLayout.Y_AXIS));
        painelTopo.add(painelBusca);
        painelTopo.add(painelManual);

        JPanel painelCentro = new JPanel(new BorderLayout());
        painelCentro.add(scrollTabela, BorderLayout.CENTER);
        painelCentro.add(scrollResult, BorderLayout.SOUTH);

        add(painelTopo,    BorderLayout.NORTH);
        add(painelCentro,  BorderLayout.CENTER);
        add(painelBotoes,  BorderLayout.SOUTH);

        // ── Eventos ───────────────────────────────
        btnBuscar.addActionListener(e    -> carregarArquivo());
        btnAdicionar.addActionListener(e -> adicionarAresta());
        btnProcessar.addActionListener(e -> executarDijkstra());
        btnSalvar.addActionListener(e -> salvarArquivo());
    }

    private void carregarArquivo() {
        JFileChooser fc = new JFileChooser("C:\\Teste");
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File arquivo = fc.getSelectedFile();
        txtBuscar.setText(arquivo.getAbsolutePath());

        try {
            grafo = new LeitorRota().ler(arquivo);
            modeloTabela.setRowCount(0);
            for (Aresta a : grafo.getArestas()) {
                modeloTabela.addRow(new Object[]{
                        a.getOrigem(), a.getOrigem(),
                        a.getDestino(), a.getDestino(),
                        a.getPeso()
                });
            }
            JOptionPane.showMessageDialog(this,
                    "Arquivo carregado!\nNós: " + grafo.getNos().size()
                            + "  Arestas: " + grafo.getArestas().size(),
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erro: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void adicionarAresta() {
        String codO  = txtCodOrigem.getText().trim().toUpperCase();
        String cidO  = txtCidadeOrigem.getText().trim();
        String codD  = txtCodDestino.getText().trim().toUpperCase();
        String cidD  = txtCidadeDestino.getText().trim();
        String kmStr = txtKm.getText().trim();

        if (codO.isEmpty() || codD.isEmpty() || kmStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Preencha Código Origem, Código Destino e KM.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int km;
        try {
            km = Integer.parseInt(kmStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "KM deve ser numérico.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (cidO.isEmpty()) cidO = codO;
        if (cidD.isEmpty()) cidD = codD;

        grafo.adicionarNo(new No(codO, cidO));
        grafo.adicionarNo(new No(codD, cidD));
        grafo.adicionarAresta(new Aresta(codO, codD, km));

        modeloTabela.addRow(new Object[]{codO, cidO, codD, cidD, km});

        txtCodOrigem.setText(""); txtCidadeOrigem.setText("");
        txtCodDestino.setText(""); txtCidadeDestino.setText("");
        txtKm.setText("");
    }

    private void executarDijkstra() {
        if (grafo.getNos().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Carregue um arquivo ou adicione arestas primeiro.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // monta lista de opções para o usuário escolher origem e destino
        List<String> opcoes = new ArrayList<>();
        for (No n : grafo.getNos()) opcoes.add(n.toString());
        String[] array = opcoes.toArray(new String[0]);

        String origemStr = (String) JOptionPane.showInputDialog(this,
                "Selecione a ORIGEM:", "Dijkstra",
                JOptionPane.QUESTION_MESSAGE, null, array, array[0]);
        if (origemStr == null) return;

        String destinoStr = (String) JOptionPane.showInputDialog(this,
                "Selecione o DESTINO:", "Dijkstra",
                JOptionPane.QUESTION_MESSAGE, null, array, array[0]);
        if (destinoStr == null) return;

        String origem  = origemStr.split(" - ")[0].trim();
        String destino = destinoStr.split(" - ")[0].trim();

        DijkstraService.Resultado resultado =
                new DijkstraService().calcular(grafo, origem, destino);

        if (resultado == null) {
            txtResultado.setText("Não existe caminho entre " + origem + " e " + destino + ".");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Caminho: ").append(resultado.caminho).append("\n");
        sb.append("Distância total: ").append(resultado.distanciaTotal).append(" km\n\n");
        sb.append("Passo a passo:\n");
        for (int i = 0; i < resultado.caminho.size() - 1; i++) {
            String de   = resultado.caminho.get(i);
            String para = resultado.caminho.get(i + 1);
            int peso = grafo.getArestasDe(de).stream()
                    .filter(a -> a.getDestino().equals(para))
                    .mapToInt(Aresta::getPeso).findFirst().orElse(0);
            sb.append("  ").append(de).append(" --> ").append(para)
                    .append(" [").append(peso).append(" km]\n");
        }

        txtResultado.setText(sb.toString());
    }
    private void salvarArquivo() {
        if (grafo.getArestas().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Adicione pelo menos uma aresta antes de salvar.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fc = new JFileChooser("C:\\Teste");
        fc.setSelectedFile(new File("rota01.txt"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File destino = fc.getSelectedFile();

        try {
            long soma     = grafo.getArestas().stream().mapToLong(Aresta::getPeso).sum();
            int totalNos  = grafo.getNos().size();
            int qtdArestas = grafo.getArestas().size();

            StringBuilder sb = new StringBuilder();

            // Header
            sb.append(String.format("00%02d%d\n", totalNos, soma));

            // Conexões
            for (Aresta a : grafo.getArestas()) {
                sb.append("01").append(a.getOrigem()).append("=").append(a.getDestino()).append("\n");
            }

            // Pesos
            for (Aresta a : grafo.getArestas()) {
                sb.append("02").append(a.getOrigem()).append(";")
                        .append(a.getDestino()).append("=").append(a.getPeso()).append("\n");
            }

            // Trailer
            sb.append(String.format("09RC=%d;RP=%d;%d", qtdArestas, qtdArestas, soma));

            java.io.PrintWriter pw = new java.io.PrintWriter(destino, "UTF-8");
            pw.print(sb.toString());
            pw.close();

            JOptionPane.showMessageDialog(this,
                    "Arquivo salvo em: " + destino.getAbsolutePath(),
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao salvar: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}