package gui;

import facade.ProntuarioFacade;
import model.Paciente;
import util.UtilityClass;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class PacienteFindDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private JRadioButton radioNome, radioCpf;
    private JTextField txtBusca;
    private JTable tabela;
    private DefaultTableModel tableModel;

    private final Color roxo = new Color(128, 0, 128);

    public PacienteFindDialog(Frame parent) {
        super(parent, "Localizar Paciente", true);
        setLayout(new BorderLayout());

        JPanel buscaPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        radioNome = new JRadioButton("Buscar por Nome");
        radioCpf = new JRadioButton("Buscar por CPF");

        ButtonGroup grupoBusca = new ButtonGroup();
        grupoBusca.add(radioNome);
        grupoBusca.add(radioCpf);
        radioNome.setSelected(true);

        txtBusca = new JTextField(20);
        JButton btnPesquisar = new JButton("Pesquisar");

        btnPesquisar.setBackground(roxo);
        btnPesquisar.setForeground(Color.WHITE);
        btnPesquisar.setFocusPainted(false);

        gbc.gridx = 0; gbc.gridy = 0;
        buscaPanel.add(radioNome, gbc);
        gbc.gridx = 1;
        buscaPanel.add(radioCpf, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        buscaPanel.add(new JLabel("Termo de Busca:"), gbc);
        gbc.gridx = 1;
        buscaPanel.add(txtBusca, gbc);

        gbc.gridx = 2;
        buscaPanel.add(btnPesquisar, gbc);

        tableModel = new DefaultTableModel(new Object[]{"ID", "Nome", "CPF", "Data de Nascimento"}, 0);
        tabela = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tabela);

        JTableHeader header = tabela.getTableHeader();
        header.setBackground(roxo);
        header.setForeground(Color.WHITE);
        header.setFont(header.getFont().deriveFont(Font.BOLD));

        JPanel buttonPanel = new JPanel();
        JButton btnSair = new JButton("Sair");
        btnSair.setBackground(roxo);
        btnSair.setForeground(Color.WHITE);
        btnSair.setFocusPainted(false);
        btnSair.addActionListener(e -> dispose());

        buttonPanel.add(btnSair);

        btnPesquisar.addActionListener(e -> pesquisar());

        add(buscaPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void pesquisar() {
        String termo = txtBusca.getText().trim();
        boolean porCpf = radioCpf.isSelected();

        if (termo.isEmpty()) {
            mostrarErro("Digite o termo de busca.");
            return;
        }

        if (porCpf && !UtilityClass.validarCPF(termo)) {
            mostrarErro("CPF inválido.");
            return;
        }

        try {
            tableModel.setRowCount(0);
            ProntuarioFacade facade = new ProntuarioFacade();
            List<Paciente> resultado = facade.listarPacientes();

            boolean encontrou = false;

            for (Paciente p : resultado) {
                if ((porCpf && p.getCpf().equals(termo)) ||
                    (!porCpf && p.getNome().toLowerCase().contains(termo.toLowerCase()))) {

                    tableModel.addRow(new Object[]{
                            p.getId(),
                            p.getNome(),
                            p.getCpf(),
                            UtilityClass.formatarData(p.getDataNascimento())
                    });
                    encontrou = true;
                }
            }

            if (!encontrou) {
                mostrarInfo("Nenhum paciente encontrado com o termo informado.");
            }

        } catch (Exception e) {
            mostrarErro("Erro ao buscar paciente: " + e.getMessage());
        }
    }

    private void mostrarErro(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }
}
