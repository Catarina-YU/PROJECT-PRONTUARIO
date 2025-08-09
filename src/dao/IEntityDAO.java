package dao;

import java.util.List;

public interface IEntityDAO <T> {
	void criar(T t) throws Exception;
	List<T> listar() throws Exception;
	void editar(T t) throws Exception;
	void deletar(Long id) throws Exception;
	T findById(Long id) throws Exception;
}
