package facade;

import java.util.List;

import dao.ExameDAO;
import dao.PacienteDAO;
import exceptions.DadosInvalidosEx;
import exceptions.ExameNaoEncontradoEx;
import exceptions.PacienteComExamesEx;
import exceptions.PacienteNaoEncontradoEx;
import model.Exame;
import model.Paciente;

public class ProntuarioFacade {

    private final PacienteDAO pacienteDAO;
    private final ExameDAO exameDAO;

    public ProntuarioFacade() {
        this.pacienteDAO = new PacienteDAO();
        this.exameDAO = new ExameDAO();
    }

    public List<Paciente> listarPacientes() throws Exception {
        return pacienteDAO.listar();
    }

    public void criarPaciente(Paciente p) throws DadosInvalidosEx, Exception {
        pacienteDAO.criar(p);
    }

    public void editarPaciente(Paciente p) throws PacienteNaoEncontradoEx, DadosInvalidosEx, Exception {
        pacienteDAO.editar(p);
    }

    public void deletarPaciente(Long id) throws PacienteNaoEncontradoEx, PacienteComExamesEx, Exception {
        pacienteDAO.deletar(id);
    }

    public Paciente buscarPacientePorId(Long id) throws PacienteNaoEncontradoEx, Exception {
        return pacienteDAO.findById(id);
    }

    public List<Exame> listarExames() throws Exception {
        return exameDAO.listar();
    }

    public void criarExame(Exame e) throws DadosInvalidosEx, Exception {
        exameDAO.criar(e);
    }

    public void editarExame(Exame e) throws ExameNaoEncontradoEx, DadosInvalidosEx, Exception {
        exameDAO.editar(e);
    }

    public void deletarExame(Long id) throws ExameNaoEncontradoEx, Exception {
        exameDAO.deletar(id);
    }

    public Exame buscarExamePorId(Long id) throws ExameNaoEncontradoEx, Exception {
        return exameDAO.findById(id);
    }

    public List<Exame> listarExamesPorPaciente(Long pacienteId) throws Exception {
        return exameDAO.listarPorPacienteId(pacienteId);
    }
    
    public boolean existeCpf(String cpf) throws Exception {
        return pacienteDAO.existeCpf(cpf);
    }
}
