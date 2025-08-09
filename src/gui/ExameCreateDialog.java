package gui;

import facade.ProntuarioFacade;
import model.Exame;
import model.Paciente;
import util.UtilityClass;
import javax.swing.*;
import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.text.ParseException;
import java.util.List;

public class ExameCreateDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private JComboBox<Paciente> comboPacientes;
    private JFormattedTextField txtData;
    private JTextArea txtDescricao;

    public ExameCreateDialog(Frame parent) {
        super(parent, "Cadastrar Exame", true);
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Color roxo = new Color(128, 0, 128);

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Paciente:"), gbc);

        comboPacientes = new JComboBox<>();
        carregarPacientes();

        gbc.gridx = 1;
        formPanel.add(comboPacientes, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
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

        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Descrição:"), gbc);

        txtDescricao = new JTextArea(4, 20);
        txtDescricao.setLineWrap(true);
        txtDescricao.setWrapStyleWord(true);
        JScrollPane scrollDesc = new JScrollPane(txtDescricao);
        gbc.gridx = 1;
        formPanel.add(scrollDesc, gbc);

        JPanel buttonPanel = new JPanel();
        JButton btnSalvar = new JButton("Salvar");
        JButton btnLimpar = new JButton("Limpar");
        JButton btnSair = new JButton("Sair");

        for (JButton btn : new JButton[]{btnSalvar, btnLimpar, btnSair}) {
            btn.setBackground(roxo);
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
        }

        btnSalvar.addActionListener(e -> salvarExame());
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

    private void carregarPacientes() {
        try {
            ProntuarioFacade facade = new ProntuarioFacade();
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
            JOptionPane.showMessageDialog(this, "Erro ao carregar pacientes: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void salvarExame() {
        Paciente pacienteSelecionado = (Paciente) comboPacientes.getSelectedItem();
        String data = txtData.getText().trim();
        String descricao = txtDescricao.getText().trim();

        if (pacienteSelecionado == null || data.isEmpty() || data.contains("_") || descricao.isEmpty()) {
            mostrarErro("Todos os campos são obrigatórios.");
            return;
        }

        if (!UtilityClass.validarData(data)) {
            mostrarErro("Data inválida. Use o formato DD/MM/AAAA.");
            return;
        }

        try {
            Exame exame = new Exame();
            exame.setPacienteId(pacienteSelecionado.getId());
            exame.setData(UtilityClass.converterParaLocalDate(data));
            exame.setDescricao(descricao);

            ProntuarioFacade facade = new ProntuarioFacade();
            facade.criarExame(exame);

            mostrarSucesso("Exame cadastrado com sucesso!");
            limparCampos();
        } catch (Exception e) {
            mostrarErro("Erro ao salvar exame: " + e.getMessage());
        }
    }

    private void limparCampos() {
        txtData.setText("");
        txtDescricao.setText("");
        comboPacientes.setSelectedIndex(0);
    }

    private void mostrarErro(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarSucesso(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }
}
