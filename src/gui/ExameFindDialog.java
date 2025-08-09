package gui;

import facade.ProntuarioFacade;
import model.Exame;
import model.Paciente;
import javax.swing.*;
import javax.swing.table.JTableHeader;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExameFindDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private JTextField txtBusca;
    private JTable tabela;
    private DefaultTableModel model;
    private ProntuarioFacade facade;

    public ExameFindDialog(Frame parent) {
        super(parent, "Localizar Exame", true);
        this.facade = new ProntuarioFacade();

        setLayout(new BorderLayout());

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.add(new JLabel("Nome do paciente:"));
        txtBusca = new JTextField(20);
        topo.add(txtBusca);

        JButton btnBuscar = new JButton("Pesquisar");
        Color roxo = new Color(128, 0, 128);
        btnBuscar.setBackground(roxo);
        btnBuscar.setForeground(Color.WHITE);
        btnBuscar.setFocusPainted(false);
        topo.add(btnBuscar);
        add(topo, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{"ID", "Paciente", "Data", "Descrição"}, 0);
        tabela = new JTable(model);

        JTableHeader header = tabela.getTableHeader();
        header.setBackground(roxo);
        header.setForeground(Color.WHITE);
        header.setFont(header.getFont().deriveFont(Font.BOLD));

        JScrollPane scroll = new JScrollPane(tabela);
        add(scroll, BorderLayout.CENTER);

        JButton btnSair = new JButton("Sair");
        btnSair.setBackground(roxo);
        btnSair.setForeground(Color.WHITE);
        btnSair.setFocusPainted(false);
        btnSair.addActionListener(e -> dispose());

        JPanel rodape = new JPanel();
        rodape.add(btnSair);
        add(rodape, BorderLayout.SOUTH);

        btnBuscar.addActionListener(e -> buscar());

        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void buscar() {
        String termo = txtBusca.getText().trim();

        if (termo.isEmpty()) {
            mostrarErro("Digite um nome para buscar.");
            return;
        }

        try {
            model.setRowCount(0);
            List<Paciente> pacientes = facade.listarPacientes();

            for (Paciente p : pacientes) {
                if (p.getNome().toLowerCase().contains(termo.toLowerCase())) {
                    List<Exame> exames = facade.listarExamesPorPaciente(p.getId());
                    for (Exame e : exames) {
                        model.addRow(new Object[]{
                            e.getId(),
                            p.getNome(),
                            e.getData().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                            e.getDescricao()
                        });
                    }
                }
            }

            if (model.getRowCount() == 0) {
                mostrarErro("Nenhum exame encontrado.");
            }

        } catch (Exception e) {
            mostrarErro("Erro ao buscar exames: " + e.getMessage());
        }
    }

    private void mostrarErro(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erro", JOptionPane.ERROR_MESSAGE);
    }
}
