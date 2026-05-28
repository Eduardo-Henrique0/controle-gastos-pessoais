package com.eduardo.gastos.ui;

import com.eduardo.gastos.dao.GastoDAO;
import com.eduardo.gastos.model.Gasto;
import com.eduardo.gastos.util.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Interface gráfica principal — Controle de Gastos Pessoais.
 * Autor: Eduardo Henrique Dos Santos
 */
public class MainFrame extends JFrame {

    private static final String[] CATEGORIAS = {
            "Todas", "Alimentação", "Transporte", "Saúde", "Lazer",
            "Educação", "Moradia", "Vestuário", "Outros"
    };

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final GastoDAO dao = new GastoDAO();

    // Campos do formulário
    private JTextField txtDescricao;
    private JTextField txtValor;
    private JComboBox<String> cmbCategoria;
    private JTextField txtData;

    // Filtros
    private JComboBox<String> cmbFiltroCategoria;
    private JComboBox<String> cmbFiltroMes;
    private JTextField txtFiltroAno;

    // Tabela
    private JTable tabela;
    private DefaultTableModel modeloTabela;

    // Total
    private JLabel lblTotal;

    // ID do gasto selecionado para edição
    private int idSelecionado = -1;

    public MainFrame() {
        setTitle("Controle de Gastos Pessoais — Eduardo Henrique Dos Santos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null);
        setResizable(false);

        initComponents();
        carregarTabela();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                DatabaseConnection.fechar();
            }
        });
    }

    private void initComponents() {
        JPanel painelPrincipal = new JPanel(new BorderLayout(10, 10));
        painelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        painelPrincipal.setBackground(new Color(245, 245, 245));

        painelPrincipal.add(criarPainelFormulario(), BorderLayout.NORTH);
        painelPrincipal.add(criarPainelTabela(), BorderLayout.CENTER);
        painelPrincipal.add(criarPainelRodape(), BorderLayout.SOUTH);

        add(painelPrincipal);
    }

    // -----------------------------------------------------------------------
    // Painel de formulário
    // -----------------------------------------------------------------------

    private JPanel criarPainelFormulario() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(Color.WHITE);
        painel.setBorder(BorderFactory.createTitledBorder("Novo Gasto"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Linha 1 — Descrição
        gbc.gridx = 0; gbc.gridy = 0; painel.add(new JLabel("Descrição:"), gbc);
        txtDescricao = new JTextField(20);
        gbc.gridx = 1; gbc.gridy = 0; gbc.gridwidth = 3; painel.add(txtDescricao, gbc);
        gbc.gridwidth = 1;

        // Linha 2 — Valor, Categoria, Data
        gbc.gridx = 0; gbc.gridy = 1; painel.add(new JLabel("Valor (R$):"), gbc);
        txtValor = new JTextField(10);
        gbc.gridx = 1; gbc.gridy = 1; painel.add(txtValor, gbc);

        gbc.gridx = 2; gbc.gridy = 1; painel.add(new JLabel("Categoria:"), gbc);
        cmbCategoria = new JComboBox<>(new String[]{"Alimentação", "Transporte", "Saúde",
                "Lazer", "Educação", "Moradia", "Vestuário", "Outros"});
        gbc.gridx = 3; gbc.gridy = 1; painel.add(cmbCategoria, gbc);

        gbc.gridx = 0; gbc.gridy = 2; painel.add(new JLabel("Data (dd/mm/aaaa):"), gbc);
        txtData = new JTextField(LocalDate.now().format(FORMATTER), 10);
        gbc.gridx = 1; gbc.gridy = 2; painel.add(txtData, gbc);

        // Botões
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        painelBotoes.setBackground(Color.WHITE);

        JButton btnSalvar = criarBotao("Salvar", new Color(46, 125, 50));
        JButton btnEditar = criarBotao("Atualizar", new Color(21, 101, 192));
        JButton btnLimpar = criarBotao("Limpar", new Color(120, 120, 120));

        painelBotoes.add(btnSalvar);
        painelBotoes.add(btnEditar);
        painelBotoes.add(btnLimpar);

        gbc.gridx = 2; gbc.gridy = 2; gbc.gridwidth = 2;
        painel.add(painelBotoes, gbc);

        btnSalvar.addActionListener(e -> salvar());
        btnEditar.addActionListener(e -> atualizar());
        btnLimpar.addActionListener(e -> limparFormulario());

        return painel;
    }

    // -----------------------------------------------------------------------
    // Painel da tabela com filtros
    // -----------------------------------------------------------------------

    private JPanel criarPainelTabela() {
        JPanel painel = new JPanel(new BorderLayout(5, 5));
        painel.setBackground(Color.WHITE);
        painel.setBorder(BorderFactory.createTitledBorder("Gastos Registrados"));

        // Filtros
        JPanel painelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        painelFiltros.setBackground(Color.WHITE);

        painelFiltros.add(new JLabel("Categoria:"));
        cmbFiltroCategoria = new JComboBox<>(CATEGORIAS);
        painelFiltros.add(cmbFiltroCategoria);

        painelFiltros.add(new JLabel("Mês:"));
        String[] meses = {"Todos", "01", "02", "03", "04", "05", "06",
                "07", "08", "09", "10", "11", "12"};
        cmbFiltroMes = new JComboBox<>(meses);
        painelFiltros.add(cmbFiltroMes);

        painelFiltros.add(new JLabel("Ano:"));
        txtFiltroAno = new JTextField(String.valueOf(LocalDate.now().getYear()), 5);
        painelFiltros.add(txtFiltroAno);

        JButton btnFiltrar = criarBotao("Filtrar", new Color(230, 81, 0));
        JButton btnLimparFiltro = criarBotao("Limpar Filtro", new Color(120, 120, 120));
        painelFiltros.add(btnFiltrar);
        painelFiltros.add(btnLimparFiltro);

        btnFiltrar.addActionListener(e -> carregarTabela());
        btnLimparFiltro.addActionListener(e -> {
            cmbFiltroCategoria.setSelectedIndex(0);
            cmbFiltroMes.setSelectedIndex(0);
            txtFiltroAno.setText("");
            carregarTabela();
        });

        painel.add(painelFiltros, BorderLayout.NORTH);

        // Tabela
        modeloTabela = new DefaultTableModel(
                new String[]{"ID", "Descrição", "Valor (R$)", "Categoria", "Data"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabela = new JTable(modeloTabela);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(280);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(120);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(100);
        tabela.setRowHeight(22);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) preencherFormularioComSelecionado();
        });

        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);

        // Botão deletar
        JButton btnDeletar = criarBotao("Deletar Selecionado", new Color(183, 28, 28));
        JPanel painelDeletar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        painelDeletar.setBackground(Color.WHITE);
        painelDeletar.add(btnDeletar);
        btnDeletar.addActionListener(e -> deletar());
        painel.add(painelDeletar, BorderLayout.SOUTH);

        return painel;
    }

    // -----------------------------------------------------------------------
    // Rodapé com total
    // -----------------------------------------------------------------------

    private JPanel criarPainelRodape() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        painel.setBackground(new Color(245, 245, 245));
        lblTotal = new JLabel("Total: R$ 0,00");
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTotal.setForeground(new Color(183, 28, 28));
        painel.add(lblTotal);
        return painel;
    }

    // -----------------------------------------------------------------------
    // Ações
    // -----------------------------------------------------------------------

    private void salvar() {
        try {
            Gasto g = lerFormulario();
            dao.salvar(g);
            limparFormulario();
            carregarTabela();
            JOptionPane.showMessageDialog(this, "Gasto salvo com sucesso!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizar() {
        if (idSelecionado == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um gasto na tabela para atualizar.");
            return;
        }
        try {
            Gasto g = lerFormulario();
            g.setId(idSelecionado);
            dao.atualizar(g);
            limparFormulario();
            carregarTabela();
            JOptionPane.showMessageDialog(this, "Gasto atualizado com sucesso!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deletar() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um gasto para deletar.");
            return;
        }
        int id = (int) modeloTabela.getValueAt(linha, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Deseja realmente deletar este gasto?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                dao.deletar(id);
                limparFormulario();
                carregarTabela();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Erro ao deletar: " + ex.getMessage());
            }
        }
    }

    private void carregarTabela() {
        try {
            String cat = (String) cmbFiltroCategoria.getSelectedItem();
            String mesStr = (String) cmbFiltroMes.getSelectedItem();
            String anoStr = txtFiltroAno.getText().trim();

            Integer mes = (mesStr == null || mesStr.equals("Todos")) ? null : Integer.parseInt(mesStr);
            Integer ano = (anoStr.isEmpty()) ? null : Integer.parseInt(anoStr);

            List<Gasto> gastos = dao.listarComFiltro(cat, mes, ano);
            modeloTabela.setRowCount(0);
            for (Gasto g : gastos) {
                modeloTabela.addRow(new Object[]{
                        g.getId(),
                        g.getDescricao(),
                        String.format("%.2f", g.getValor()),
                        g.getCategoria(),
                        g.getData().format(FORMATTER)
                });
            }

            double total = gastos.stream().mapToDouble(Gasto::getValor).sum();
            lblTotal.setText(String.format("Total: R$ %.2f", total));

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar dados: " + ex.getMessage());
        }
    }

    private Gasto lerFormulario() {
        String descricao = txtDescricao.getText().trim();
        String valorStr = txtValor.getText().trim().replace(",", ".");
        String categoria = (String) cmbCategoria.getSelectedItem();
        String dataStr = txtData.getText().trim();

        if (descricao.isEmpty()) throw new IllegalArgumentException("Descrição é obrigatória.");
        if (valorStr.isEmpty()) throw new IllegalArgumentException("Valor é obrigatório.");

        double valor;
        try {
            valor = Double.parseDouble(valorStr);
            if (valor <= 0) throw new IllegalArgumentException("Valor deve ser maior que zero.");
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor inválido.");
        }

        LocalDate data;
        try {
            data = LocalDate.parse(dataStr, FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data inválida. Use o formato dd/mm/aaaa.");
        }

        return new Gasto(descricao, valor, categoria, data);
    }

    private void preencherFormularioComSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) return;
        idSelecionado = (int) modeloTabela.getValueAt(linha, 0);
        txtDescricao.setText((String) modeloTabela.getValueAt(linha, 1));
        txtValor.setText(((String) modeloTabela.getValueAt(linha, 2)).replace(".", ","));
        cmbCategoria.setSelectedItem(modeloTabela.getValueAt(linha, 3));
        txtData.setText((String) modeloTabela.getValueAt(linha, 4));
    }

    private void limparFormulario() {
        idSelecionado = -1;
        txtDescricao.setText("");
        txtValor.setText("");
        cmbCategoria.setSelectedIndex(0);
        txtData.setText(LocalDate.now().format(FORMATTER));
        tabela.clearSelection();
    }

    private JButton criarBotao(String texto, Color cor) {
        JButton btn = new JButton(texto);
        btn.setBackground(cor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        return btn;
    }

    // -----------------------------------------------------------------------
    // Main
    // -----------------------------------------------------------------------

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new MainFrame().setVisible(true);
        });
    }
}
