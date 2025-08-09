package gui;

import facade.ProntuarioFacade;
import model.Paciente;
import util.UtilityClass;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.text.ParseException;
import java.util.List;

public class PacienteEditDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private JTable tabela;
    private JTextField txtNome;
    private JFormattedTextField txtCpf;
    private JFormattedTextField txtDataNascimento;
    private DefaultTableModel tableModel;
    private final Color roxo = new Color(128, 0, 128);

    public PacienteEditDialog(Frame parent) {
        super(parent, "Editar Paciente", true);
        setLayout(new BorderLayout());

        tableModel = new DefaultTableModel(new Object[]{"ID", "Nome", "CPF", "Data de Nascimento"}, 0);
        tabela = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tabela);

        JTableHeader header = tabela.getTableHeader();
        header.setBackground(roxo);
        header.setForeground(Color.WHITE);
        header.setFont(header.getFont().deriveFont(Font.BOLD));

        carregarPacientes();

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() != -1) {
                preencherCamposComLinhaSelecionada();
            }
        });

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNome = new JTextField(20);

        try {
            MaskFormatter cpfMask = new MaskFormatter("###.###.###-##");
            cpfMask.setPlaceholderCharacter('_');
            txtCpf = new JFormattedTextField(cpfMask);
            txtCpf.setColumns(20);
        } catch (ParseException e) {
            e.printStackTrace();
            txtCpf = new JFormattedTextField();
            txtCpf.setColumns(20);
        }

        try {
            MaskFormatter dataMask = new MaskFormatter("##/##/####");
            dataMask.setPlaceholderCharacter('_');
            txtDataNascimento = new JFormattedTextField(dataMask);
            txtDataNascimento.setColumns(20);
        } catch (ParseException e) {
            e.printStackTrace();
            txtDataNascimento = new JFormattedTextField();
            txtDataNascimento.setColumns(20);
        }

        adicionarCampo(formPanel, gbc, 0, "Nome:", txtNome);
        adicionarCampo(formPanel, gbc, 1, "CPF (XXX.XXX.XXX-XX):", txtCpf);
        adicionarCampo(formPanel, gbc, 2, "Data de Nascimento (DD/MM/AAAA):", txtDataNascimento);

        JPanel buttonPanel = new JPanel();
        JButton btnAtualizar = new JButton("Atualizar");
        JButton btnSair = new JButton("Sair");

        for (JButton btn : new JButton[]{btnAtualizar, btnSair}) {
            btn.setBackground(roxo);
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
        }

        btnAtualizar.addActionListener(e -> atualizarPaciente());
        btnSair.addActionListener(e -> dispose());

        buttonPanel.add(btnAtualizar);
        buttonPanel.add(btnSair);

        add(scrollPane, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void carregarPacientes() {
        try {
            tableModel.setRowCount(0);
            ProntuarioFacade facade = new ProntuarioFacade();
            List<Paciente> pacientes = facade.listarPacientes();
            for (Paciente p : pacientes) {
                tableModel.addRow(new Object[]{
                        p.getId(),
                        p.getNome(),
                        p.getCpf(),
                        UtilityClass.formatarData(p.getDataNascimento())
                });
            }
        } catch (Exception e) {
            mostrarErro("Erro ao carregar pacientes: " + e.getMessage());
        }
    }

    private void preencherCamposComLinhaSelecionada() {
        int row = tabela.getSelectedRow();
        if (row != -1) {
            txtNome.setText((String) tabela.getValueAt(row, 1));
            txtCpf.setText((String) tabela.getValueAt(row, 2));
            txtDataNascimento.setText((String) tabela.getValueAt(row, 3));
        }
    }

    private void atualizarPaciente() {
        int row = tabela.getSelectedRow();
        if (row == -1) {
            mostrarErro("Selecione um paciente na tabela.");
            return;
        }

        String nome = txtNome.getText().trim();
        String cpf = txtCpf.getText().trim();
        String data = txtDataNascimento.getText().trim();

        if (nome.isEmpty() || cpf.contains("_") || data.contains("_")) {
            mostrarErro("Todos os campos são obrigatórios.");
            return;
        }

        if (!UtilityClass.validarNome(nome)) {
            mostrarErro("Nome inválido.");
            return;
        }

        if (!UtilityClass.validarCPF(cpf)) {
            mostrarErro("CPF inválido.");
            return;
        }

        if (!UtilityClass.validarData(data)) {
            mostrarErro("Data de nascimento inválida.");
            return;
        }

        try {
            Long id = (Long) tabela.getValueAt(row, 0);

            Paciente paciente = new Paciente();
            paciente.setId(id);
            paciente.setNome(nome);
            paciente.setCpf(UtilityClass.formatarCPF(cpf));
            paciente.setDataNascimento(UtilityClass.converterParaLocalDate(data));

            ProntuarioFacade facade = new ProntuarioFacade();
            facade.editarPaciente(paciente);

            mostrarSucesso("Paciente atualizado com sucesso!");
            carregarPacientes();
        } catch (Exception e) {
            mostrarErro("Erro ao atualizar paciente: " + e.getMessage());
        }
    }

    private void adicionarCampo(JPanel panel, GridBagConstraints gbc, int y, String label, JTextField campo) {
        gbc.gridx = 0;
        gbc.gridy = y;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        panel.add(campo, gbc);
    }

    private void mostrarErro(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarSucesso(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }
}
