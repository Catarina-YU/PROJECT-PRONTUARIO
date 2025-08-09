package gui;

import facade.ProntuarioFacade;
import model.Exame;
import model.Paciente;
import javax.swing.*;
import javax.swing.table.JTableHeader;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ExameDeleteDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private JTable tabela;
    private DefaultTableModel model;
    private ProntuarioFacade facade;

    public ExameDeleteDialog(Frame parent) {
        super(parent, "Excluir Exame", true);
        this.facade = new ProntuarioFacade();

        setLayout(new BorderLayout());

        model = new DefaultTableModel(new Object[]{"ID", "Paciente", "Data", "Descrição"}, 0);
        tabela = new JTable(model);

        JTableHeader header = tabela.getTableHeader();
        Color roxo = new Color(128, 0, 128);
        header.setBackground(roxo);
        header.setForeground(Color.WHITE);
        header.setFont(header.getFont().deriveFont(Font.BOLD));

        JScrollPane scroll = new JScrollPane(tabela);
        add(scroll, BorderLayout.CENTER);

        carregarTabela();

        JPanel buttonPanel = new JPanel();
        JButton btnDeletar = new JButton("Deletar");
        JButton btnSair = new JButton("Sair");

        for (JButton btn : new JButton[]{btnDeletar, btnSair}) {
            btn.setBackground(roxo);
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
        }

        btnDeletar.addActionListener(e -> deletarExameSelecionado());
        btnSair.addActionListener(e -> dispose());

        buttonPanel.add(btnDeletar);
        buttonPanel.add(btnSair);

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
                model.addRow(new Object[]{
                    e.getId(),
                    p.getNome(),
                    e.getData().toString(),
                    e.getDescricao()
                });
            }
        } catch (Exception e) {
            mostrarErro("Erro ao carregar exames: " + e.getMessage());
        }
    }

    private void deletarExameSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            mostrarErro("Selecione um exame para excluir.");
            return;
        }

        Long id = (Long) tabela.getValueAt(linha, 0);
        String nomePaciente = (String) tabela.getValueAt(linha, 1);

        int confirmacao = JOptionPane.showConfirmDialog(
            this,
            "Deseja realmente excluir o exame do paciente \"" + nomePaciente + "\"?",
            "Confirmar Exclusão",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirmacao == JOptionPane.YES_OPTION) {
            try {
                facade.deletarExame(id);
                mostrarSucesso("Exame excluído com sucesso!");
                carregarTabela();
            } catch (Exception e) {
                mostrarErro("Erro ao excluir exame: " + e.getMessage());
            }
        }
    }

    private void mostrarErro(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarSucesso(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }
}
