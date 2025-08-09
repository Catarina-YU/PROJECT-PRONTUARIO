package gui;

import facade.ProntuarioFacade;
import model.Exame;
import model.Paciente;
import util.UtilityClass;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.text.ParseException;
import java.util.List;

public class ExameEditDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private JTable tabela;
    private DefaultTableModel model;
    private JComboBox<Paciente> comboPacientes;
    private JFormattedTextField txtData;
    private JTextArea txtDescricao;

    private ProntuarioFacade facade;

    private final Color roxo = new Color(128, 0, 128);

    public ExameEditDialog(Frame parent) {
        super(parent, "Editar Exame", true);
        this.facade = new ProntuarioFacade();

        setLayout(new BorderLayout());

        JPanel painelTabela = new JPanel(new BorderLayout());
        model = new DefaultTableModel(new Object[]{"ID", "Descrição", "Data", "Paciente"}, 0);
        tabela = new JTable(model);

        JTableHeader header = tabela.getTableHeader();
        header.setBackground(roxo);
        header.setForeground(Color.WHITE);
        header.setFont(header.getFont().deriveFont(Font.BOLD));

        JScrollPane scroll = new JScrollPane(tabela);
        painelTabela.add(scroll, BorderLayout.CENTER);

        carregarTabela();

        tabela.getSelectionModel().addListSelectionListener(this::onLinhaSelecionada);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Paciente:"), gbc);
        comboPacientes = new JComboBox<>();
        carregarPacientes();
        gbc.gridx = 1;
        formPanel.add(comboPacientes, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Data do Exame (DD/MM/AAAA):"), gbc);
        try {
            MaskFormatter dataMask = new MaskFormatter("##/##/####");
            dataMask.setPlaceholderCharacter('_');
            txtData = new JFormattedTextField(dataMask);
            txtData.setColumns(20);
        } catch (ParseException e) {
            e.printStackTrace();
            txtData = new JFormattedTextField();
            txtData.setColumns(20);
        }
        gbc.gridx = 1;
        formPanel.add(txtData, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Descrição:"), gbc);
        txtDescricao = new JTextArea(3, 20);
        txtDescricao.setLineWrap(true);
        txtDescricao.setWrapStyleWord(true);
        JScrollPane scrollDesc = new JScrollPane(txtDescricao);
        gbc.gridx = 1;
        formPanel.add(scrollDesc, gbc);

        JPanel buttonPanel = new JPanel();
        JButton btnAtualizar = new JButton("Atualizar");
        JButton btnSair = new JButton("Sair");

        for (JButton btn : new JButton[]{btnAtualizar, btnSair}) {
            btn.setBackground(roxo);
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
        }

        btnAtualizar.addActionListener(e -> atualizarExame());
        btnSair.addActionListener(e -> dispose());

        buttonPanel.add(btnAtualizar);
        buttonPanel.add(btnSair);

        add(painelTabela, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void carregarTabela() {
        try {
            model.setRowCount(0);
            List<Exame> exames = facade.listarExames();
            for (Exame e : exames) {
                Paciente p = facade.buscarPacientePorId(e.getPacienteId());
                model.addRow(new Object[]{e.getId(), e.getDescricao(), UtilityClass.formatarData(e.getData()), p.getNome()});
            }
        } catch (Exception e) {
            mostrarErro("Erro ao carregar exames: " + e.getMessage());
        }
    }

    private void carregarPacientes() {
        try {
            List<Paciente> pacientes = facade.listarPacientes();
            for (Paciente p : pacientes) {
                comboPacientes.addItem(p);
            }

            comboPacientes.setRenderer(new DefaultListCellRenderer() {
                private static final long serialVersionUID = 1L;

                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                              boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof Paciente) {
                        Paciente p = (Paciente) value;
                        String texto = p.getNome() + " - " + p.getCpf() + " - " + UtilityClass.formatarData(p.getDataNascimento());
                        setText(texto);
                    }
                    return this;
                }
            });

        } catch (Exception e) {
            mostrarErro("Erro ao carregar pacientes: " + e.getMessage());
        }
    }

    private void onLinhaSelecionada(ListSelectionEvent e) {
        if (!e.getValueIsAdjusting() && tabela.getSelectedRow() != -1) {
            try {
                Long id = (Long) tabela.getValueAt(tabela.getSelectedRow(), 0);
                Exame exame = facade.buscarExamePorId(id);

                txtDescricao.setText(exame.getDescricao());
                txtData.setText(UtilityClass.formatarData(exame.getData()));

                for (int i = 0; i < comboPacientes.getItemCount(); i++) {
                    if (comboPacientes.getItemAt(i).getId().equals(exame.getPacienteId())) {
                        comboPacientes.setSelectedIndex(i);
                        break;
                    }
                }

            } catch (Exception ex) {
                mostrarErro("Erro ao carregar exame: " + ex.getMessage());
            }
        }
    }

    private void atualizarExame() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            mostrarErro("Selecione um exame para editar.");
            return;
        }

        String data = txtData.getText().trim();
        String descricao = txtDescricao.getText().trim();
        Paciente paciente = (Paciente) comboPacientes.getSelectedItem();

        if (data.isEmpty() || data.contains("_") || descricao.isEmpty() || paciente == null) {
            mostrarErro("Todos os campos são obrigatórios.");
            return;
        }

        if (!UtilityClass.validarData(data)) {
            mostrarErro("Data inválida. Use o formato DD/MM/AAAA.");
            return;
        }

        try {
            Long id = (Long) tabela.getValueAt(linha, 0);
            Exame exame = new Exame();
            exame.setId(id);
            exame.setDescricao(descricao);
            exame.setData(UtilityClass.converterParaLocalDate(data));
            exame.setPacienteId(paciente.getId());

            facade.editarExame(exame);
            mostrarSucesso("Exame atualizado com sucesso!");
            carregarTabela();
        } catch (Exception ex) {
            mostrarErro("Erro ao atualizar exame: " + ex.getMessage());
        }
    }

    private void mostrarErro(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarSucesso(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }
}
