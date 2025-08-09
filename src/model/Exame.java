package model;

import java.time.LocalDate;
import java.util.Objects;

public class Exame {
	private Long id;
	private String descricao;
	private LocalDate data;
	private Long PacienteId;
	
	public Exame() {

	}
	
	public Exame(Long id, String descricao, LocalDate data) {
		this.id = id;
		this.descricao = descricao;
		this.data = data;
	}
	
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getDescricao() {
		return descricao;
	}
	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}
	public LocalDate getData() {
		return data;
	}
	public void setData(LocalDate data) {
		this.data = data;
	}
	public Long getPacienteId() {
		return PacienteId;
	}
	public void setPacienteId(Long pacienteId) {
		PacienteId = pacienteId;
	}
	
	@Override
	public String toString() {
		return "Exame [id=" + id + ", descricao=" + descricao + ", data=" + data + ", PacienteId=" + PacienteId + "]";
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Exame other = (Exame) obj;
		return Objects.equals(id, other.id);
	}
	
}
