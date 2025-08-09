package gui;

import facade.ProntuarioFacade;
import model.Paciente;
import util.UtilityClass;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class PacienteDeleteDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private JTable tabela;
    private DefaultTableModel tableModel;
    private ProntuarioFacade facade;
    private final Color roxo = new Color(128, 0, 128);

    public PacienteDeleteDialog(Frame parent) {
        super(parent, "Deletar Paciente", true);
        setLayout(new BorderLayout());

        facade = new ProntuarioFacade();

        tableModel = new DefaultTableModel(new Object[]{"ID", "Nome", "CPF", "Data de Nascimento"}, 0);
        tabela = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tabela);

        JTableHeader header = tabela.getTableHeader();
        header.setBackground(roxo);
        header.setForeground(Color.WHITE);
        header.setFont(header.getFont().deriveFont(Font.BOLD));

        JButton btnDeletar = new JButton("Deletar");
        JButton btnSair = new JButton("Sair");

		        for (JButton btn : new JButton[]{btnDeletar, btnSair}) {
		            btn.setBackground(roxo);
		            btn.setForeground(Color.WHITE);
		            btn.setFocusPainted(false);
		        }

        btnDeletar.addActionListener(e -> deletarPaciente());
        btnSair.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnDeletar);
        buttonPanel.add(btnSair);

        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        carregarPacientes();

        setSize(600, 400);
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void carregarPacientes() {
        try {
            tableModel.setRowCount(0);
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

    private void deletarPaciente() {
        int selectedRow = tabela.getSelectedRow();
        if (selectedRow == -1) {
            mostrarErro("Selecione um paciente para deletar.");
            return;
        }

        Long id = (Long) tabela.getValueAt(selectedRow, 0);
        String nome = (String) tabela.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Tem certeza que deseja deletar o paciente \"" + nome + "\"?",
                "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                facade.deletarPaciente(id);
                mostrarInfo("Paciente deletado com sucesso.");
                carregarPacientes();
            } catch (Exception e) {
                mostrarErro("Erro ao deletar paciente: " + e.getMessage());
            }
        }
    }

    private void mostrarErro(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }
}
