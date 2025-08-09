package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import database.DatabaseConnectionMySQL;
import database.IConnection;
import exceptions.DadosInvalidosEx;
import exceptions.PacienteComExamesEx;
import exceptions.PacienteNaoEncontradoEx;
import model.Paciente;

public class PacienteDAO implements IEntityDAO<Paciente> {
    private IConnection conn;
    private ExameDAO exameDAO;

    public PacienteDAO() {
        this.conn = new DatabaseConnectionMySQL();
        this.exameDAO = new ExameDAO();
    }

    @Override
    public void criar(Paciente p) throws Exception {
        if ((p.getNome() == null || p.getNome().isBlank())
                || (p.getCpf() == null || p.getCpf().isBlank())
                || (p.getDataNascimento() == null)) {
            throw new DadosInvalidosEx("Todos os campos são obrigatórios e devem ser preenchidos.");
        } else {
            Connection c = conn.getConnection();
            String sql = "INSERT INTO PACIENTES (nome, cpf, data_nascimento) VALUES (?, ?, ?)";
            PreparedStatement pstm = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstm.setString(1, p.getNome());
            pstm.setString(2, p.getCpf());
            pstm.setDate(3, Date.valueOf(p.getDataNascimento()));
            pstm.executeUpdate();

            ResultSet generated = pstm.getGeneratedKeys();
            if (generated.next()) {
                p.setId(generated.getLong(1));
            }
            generated.close();
            pstm.close();
        }
    }

    @Override
    public List<Paciente> listar() throws Exception {
        Connection c = conn.getConnection();
        String sql = "SELECT * FROM PACIENTES";
        PreparedStatement pstm = c.prepareStatement(sql);
        ResultSet rs = pstm.executeQuery();

        List<Paciente> lista = new ArrayList<>();
        while (rs.next()) {
            Paciente p = new Paciente();
            Long id = rs.getLong("id");
            p.setId(id);
            p.setNome(rs.getString("nome"));
            p.setCpf(rs.getString("cpf"));
            Date dt = rs.getDate("data_nascimento");
            if (dt != null) p.setDataNascimento(dt.toLocalDate());
            p.setExames(exameDAO.listarPorPacienteId(id));
            lista.add(p);
        }
        rs.close();
        pstm.close();
        return lista;
    }

    @Override
    public void editar(Paciente p) throws Exception {
        if (findById(p.getId()) == null) {
            throw new PacienteNaoEncontradoEx("Paciente com ID " + p.getId() + " não encontrado.");
        } else {
            Connection c = conn.getConnection();
            String sql = "UPDATE PACIENTES SET nome = ?, cpf = ?, data_nascimento = ? WHERE id = ?";
            PreparedStatement pstm = c.prepareStatement(sql);
            pstm.setString(1, p.getNome());
            pstm.setString(2, p.getCpf());
            pstm.setDate(3, Date.valueOf(p.getDataNascimento()));
            pstm.setLong(4, p.getId());
            pstm.executeUpdate();
            pstm.close();
        }
    }

    @Override
    public void deletar(Long id) throws Exception {
        Paciente existente = findById(id);
        if (existente == null) {
            throw new PacienteNaoEncontradoEx("Paciente com ID " + id + " não encontrado.");
        }
        if (existente.getExames() != null && !existente.getExames().isEmpty()) {
            throw new PacienteComExamesEx("Não é possível deletar um paciente com exames cadastrados.");
        } else {
            Connection c = conn.getConnection();
            String sql = "DELETE FROM PACIENTES WHERE id = ?";
            PreparedStatement pstm = c.prepareStatement(sql);
            pstm.setLong(1, id);
            pstm.executeUpdate();
            pstm.close();
        }
    }

    @Override
    public Paciente findById(Long id) throws Exception {
        Connection c = conn.getConnection();
        String sql = "SELECT * FROM PACIENTES WHERE id = ?";
        PreparedStatement pstm = c.prepareStatement(sql);
        pstm.setLong(1, id);
        ResultSet rs = pstm.executeQuery();

        Paciente p = null;
        if (rs.next()) {
            p = new Paciente();
            p.setId(rs.getLong("id"));
            p.setNome(rs.getString("nome"));
            p.setCpf(rs.getString("cpf"));
            Date dt = rs.getDate("data_nascimento");
            if (dt != null) p.setDataNascimento(dt.toLocalDate());
            p.setExames(exameDAO.listarPorPacienteId(id));
        }
        rs.close();
        pstm.close();
        return p;
    }
    
    public boolean existeCpf(String cpf) throws Exception {
        Connection c = conn.getConnection();
        String sql = "SELECT COUNT(*) FROM PACIENTES WHERE cpf = ?";
        PreparedStatement pstm = c.prepareStatement(sql);
        pstm.setString(1, cpf);
        ResultSet rs = pstm.executeQuery();

        boolean existe = false;
        if (rs.next()) {
            existe = rs.getInt(1) > 0;
        }

        rs.close();
        pstm.close();
        return existe;
    }
}
