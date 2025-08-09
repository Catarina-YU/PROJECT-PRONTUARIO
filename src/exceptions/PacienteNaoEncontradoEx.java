package exceptions;

public class PacienteNaoEncontradoEx extends Exception {
	
	private static final long serialVersionUID = 1L;

	public PacienteNaoEncontradoEx(String message) {
		super(message);
	}
}
