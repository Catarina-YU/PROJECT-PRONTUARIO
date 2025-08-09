package gui;

import facade.ProntuarioFacade;
import model.Paciente;
import util.UtilityClass;

import javax.swing.*;
import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.text.ParseException;

public class PacienteCreateDialog extends JDialog {

    private static final long serialVersionUID = 1L;
    
    private JTextField txtNome;
    private JFormattedTextField txtCpf;
    private JFormattedTextField txtDataNascimento;

    public PacienteCreateDialog(Frame parent) {
        super(parent, "Cadastrar Paciente", true);
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Color roxo = new Color(128, 0, 128);

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Nome:"), gbc);

        txtNome = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(txtNome, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("CPF (XXX.XXX.XXX-XX):"), gbc);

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
        gbc.gridx = 1;
        formPanel.add(txtCpf, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Data de Nascimento (DD/MM/AAAA):"), gbc);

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
        gbc.gridx = 1;
        formPanel.add(txtDataNascimento, gbc);

        JPanel buttonPanel = new JPanel();
        JButton btnSalvar = new JButton("Salvar");
        JButton btnLimpar = new JButton("Limpar");
        JButton btnSair = new JButton("Sair");

        for (JButton btn : new JButton[]{btnSalvar, btnLimpar, btnSair}) {
            btn.setBackground(roxo);
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
        }

        btnSalvar.addActionListener(e -> salvarPaciente());
        btnLimpar.addActionListener(e -> limparCampos());
        btnSair.addActionListener(e -> dispose());

        buttonPanel.add(btnSalvar);
        buttonPanel.add(btnLimpar);
        buttonPanel.add(btnSair);

        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void salvarPaciente() {
        String nome = txtNome.getText().trim();
        String cpf = txtCpf.getText().trim();
        String dataNascimento = txtDataNascimento.getText().trim();

        if (nome.isEmpty() || cpf.contains("_") || dataNascimento.contains("_")) {
            mostrarErro("Todos os campos são obrigatórios.");
            return;
        }

        if (!UtilityClass.validarNome(nome)) {
            mostrarErro("Nome inválido. Deve ter entre 3 e 100 caracteres e conter apenas letras.");
            return;
        }

        if (!UtilityClass.validarCPF(cpf)) {
            mostrarErro("CPF inválido.");
            return;
        }

        if (!UtilityClass.validarData(dataNascimento)) {
            mostrarErro("Data de nascimento inválida. Use o formato DD/MM/AAAA.");
            return;
        }

        try {
            ProntuarioFacade facade = new ProntuarioFacade();
            String cpfFormatado = UtilityClass.formatarCPF(cpf);

            if (facade.existeCpf(cpfFormatado)) {
                mostrarErro("CPF já cadastrado.");
                return;
            }

            Paciente paciente = new Paciente();
            paciente.setNome(nome);
            paciente.setCpf(cpfFormatado);
            paciente.setDataNascimento(UtilityClass.converterParaLocalDate(dataNascimento));

            facade.criarPaciente(paciente);
            mostrarSucesso("Paciente cadastrado com sucesso!");
            limparCampos();
        } catch (Exception e) {
            mostrarErro("Erro ao salvar paciente: " + e.getMessage());
        }
    }

    private void limparCampos() {
        txtNome.setText("");
        txtCpf.setValue(null);
        txtDataNascimento.setValue(null);
    }

    private void mostrarErro(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarSucesso(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }
}
