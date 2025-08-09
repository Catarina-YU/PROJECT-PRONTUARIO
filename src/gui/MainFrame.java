package gui;

import javax.swing.*;
import database.DatabaseCreate;
import java.awt.*;

public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        try {
            DatabaseCreate.criar();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Erro ao criar banco: " + e.getMessage());
            System.exit(1);
        }

        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }

    private final Color roxo = new Color(128, 0, 128);
    private final Color branco = Color.WHITE;

    public MainFrame() {
        super("Sistema de Prontuário");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        setJMenuBar(criarMenuBar());

        JPanel painelCentral = new JPanel(new GridBagLayout());
        JLabel mensagem = new JLabel("Bem-vindo ao Sistema de Prontuário");
        mensagem.setFont(new Font("Arial", Font.BOLD, 18));
        mensagem.setForeground(roxo);
        painelCentral.add(mensagem);

        add(painelCentral, BorderLayout.CENTER);
    }

    private JMenuBar criarMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(roxo);

        JMenu menuPacientes = criarMenu("Pacientes");
        JMenuItem itemNovoPaciente = criarMenuItem("Novo");
        JMenuItem itemEditarPaciente = criarMenuItem("Editar");
        JMenuItem itemLocalizarPaciente = criarMenuItem("Localizar");
        JMenuItem itemExcluirPaciente = criarMenuItem("Excluir");

        itemNovoPaciente.addActionListener(e -> new PacienteCreateDialog(this).setVisible(true));
        itemEditarPaciente.addActionListener(e -> new PacienteEditDialog(this).setVisible(true));
        itemLocalizarPaciente.addActionListener(e -> new PacienteFindDialog(this).setVisible(true));
        itemExcluirPaciente.addActionListener(e -> new PacienteDeleteDialog(this).setVisible(true));

        menuPacientes.add(itemNovoPaciente);
        menuPacientes.add(itemEditarPaciente);
        menuPacientes.add(itemLocalizarPaciente);
        menuPacientes.add(itemExcluirPaciente);

        JMenu menuExames = criarMenu("Exames");
        JMenuItem itemNovoExame = criarMenuItem("Novo");
        JMenuItem itemEditarExame = criarMenuItem("Editar");
        JMenuItem itemLocalizarExame = criarMenuItem("Localizar");
        JMenuItem itemExcluirExame = criarMenuItem("Excluir");

        itemNovoExame.addActionListener(e -> new ExameCreateDialog(this).setVisible(true));
        itemEditarExame.addActionListener(e -> new ExameEditDialog(this).setVisible(true));
        itemLocalizarExame.addActionListener(e -> new ExameFindDialog(this).setVisible(true));
        itemExcluirExame.addActionListener(e -> new ExameDeleteDialog(this).setVisible(true));

        menuExames.add(itemNovoExame);
        menuExames.add(itemEditarExame);
        menuExames.add(itemLocalizarExame);
        menuExames.add(itemExcluirExame);

        JMenu menuSair = criarMenu("Sair");
        JMenuItem itemSair = criarMenuItem("Sair");

        itemSair.addActionListener(e -> {
            UIManager.put("OptionPane.background", roxo);
            UIManager.put("Panel.background", roxo);
            UIManager.put("OptionPane.messageForeground", branco);
            UIManager.put("Button.background", branco);
            UIManager.put("Button.foreground", roxo);

            int opcao = JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente sair?",
                "Confirmação",
                JOptionPane.YES_NO_OPTION
            );

            UIManager.put("OptionPane.background", null);
            UIManager.put("Panel.background", null);
            UIManager.put("OptionPane.messageForeground", null);
            UIManager.put("Button.background", null);
            UIManager.put("Button.foreground", null);

            if (opcao == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        menuSair.add(itemSair);

        menuBar.add(menuPacientes);
        menuBar.add(menuExames);
        menuBar.add(menuSair);

        return menuBar;
    }


    private JMenu criarMenu(String titulo) {
        JMenu menu = new JMenu(titulo);
        menu.setForeground(branco);
        menu.setBackground(roxo);
        menu.setOpaque(true);
        return menu;
    }

    private JMenuItem criarMenuItem(String titulo) {
        JMenuItem item = new JMenuItem(titulo);
        item.setForeground(branco);
        item.setBackground(roxo);
        item.setOpaque(true);
        return item;
    }
}
