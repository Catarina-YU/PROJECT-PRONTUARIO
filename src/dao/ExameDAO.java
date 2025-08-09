package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import database.DatabaseConnectionMySQL;
import database.IConnection;
import exceptions.DadosInvalidosEx;
import exceptions.ExameNaoEncontradoEx;
import exceptions.PacienteNaoEncontradoEx;
import model.Exame;

public class ExameDAO implements IEntityDAO<Exame> {
    private IConnection conn;

    public ExameDAO() {
        this.conn = new DatabaseConnectionMySQL();
    }

    @Override
    public void criar(Exame e) throws Exception {
        if ((e.getDescricao() == null || e.getDescricao().isBlank()) || e.getData() == null || e.getPacienteId() == null) {
            throw new DadosInvalidosEx("Descrição, data e paciente são obrigatórios.");
        }
        PacienteDAO pacienteDAO = new PacienteDAO();
        if (pacienteDAO.findById(e.getPacienteId()) == null) {
            throw new PacienteNaoEncontradoEx("Paciente com ID " + e.getPacienteId() + " não encontrado.");
        } else {
            Connection c = conn.getConnection();
            String sql = "INSERT INTO EXAMES (descricao, data_exame, paciente_id) VALUES (?,?,?)";
            PreparedStatement pstm = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstm.setString(1, e.getDescricao());
            pstm.setDate(2, Date.valueOf(e.getData()));
            pstm.setLong(3, e.getPacienteId());
            pstm.executeUpdate();

            ResultSet generated = pstm.getGeneratedKeys();
            if (generated.next()) {
                e.setId(generated.getLong(1));
            }
            generated.close();
            pstm.close();
        }
    }

    @Override
    public List<Exame> listar() throws Exception {
        Connection c = conn.getConnection();
        String sql = "SELECT * FROM EXAMES";
        PreparedStatement pstm = c.prepareStatement(sql);
        ResultSet rs = pstm.executeQuery();

        List<Exame> lista = new ArrayList<>();
        while (rs.next()) {
            Exame e = new Exame();
            e.setId(rs.getLong("id"));
            e.setDescricao(rs.getString("descricao"));
            Date d = rs.getDate("data_exame");
            if (d != null) e.setData(d.toLocalDate());
            e.setPacienteId(rs.getLong("paciente_id"));
            lista.add(e);
        }
        rs.close();
        pstm.close();
        return lista;
    }

    @Override
    public void editar(Exame e) throws Exception {
        if (findById(e.getId()) == null) {
            throw new ExameNaoEncontradoEx("Exame com ID " + e.getId() + " não encontrado.");
        } else {
            Connection c = conn.getConnection();
            String sql = "UPDATE EXAMES SET descricao = ?, data_exame = ?, paciente_id = ? WHERE id = ?";
            PreparedStatement pstm = c.prepareStatement(sql);
            pstm.setString(1, e.getDescricao());
            pstm.setDate(2, Date.valueOf(e.getData()));
            pstm.setLong(3, e.getPacienteId());
            pstm.setLong(4, e.getId());
            pstm.executeUpdate();
            pstm.close();
        }
    }

    @Override
    public void deletar(Long id) throws Exception {
        if (findById(id) == null) {
            throw new ExameNaoEncontradoEx("Exame com ID " + id + " não encontrado.");
        } else {
            Connection c = conn.getConnection();
            String sql = "DELETE FROM EXAMES WHERE id = ?";
            PreparedStatement pstm = c.prepareStatement(sql);
            pstm.setLong(1, id);
            pstm.executeUpdate();
            pstm.close();
        }
    }

    @Override
    public Exame findById(Long id) throws Exception {
        Connection c = conn.getConnection();
        String sql = "SELECT * FROM EXAMES WHERE id = ?";
        PreparedStatement pstm = c.prepareStatement(sql);
        pstm.setLong(1, id);
        ResultSet rs = pstm.executeQuery();

        Exame e = null;
        if (rs.next()) {
            e = new Exame();
            e.setId(rs.getLong("id"));
            e.setDescricao(rs.getString("descricao"));
            Date d = rs.getDate("data_exame");
            if (d != null) e.setData(d.toLocalDate());
            e.setPacienteId(rs.getLong("paciente_id"));
        }
        rs.close();
        pstm.close();
        return e;
    }

    public List<Exame> listarPorPacienteId(Long pacienteId) throws Exception {
        Connection c = conn.getConnection();
        String sql = "SELECT * FROM EXAMES WHERE paciente_id = ?";
        PreparedStatement pstm = c.prepareStatement(sql);
        pstm.setLong(1, pacienteId);
        ResultSet rs = pstm.executeQuery();

        List<Exame> lista = new ArrayList<>();
        while (rs.next()) {
            Exame e = new Exame();
            e.setId(rs.getLong("id"));
            e.setDescricao(rs.getString("descricao"));
            Date d = rs.getDate("data_exame");
            if (d != null) e.setData(d.toLocalDate());
            e.setPacienteId(rs.getLong("paciente_id"));
            lista.add(e);
        }
        rs.close();
        pstm.close();
        return lista;
    }
}
