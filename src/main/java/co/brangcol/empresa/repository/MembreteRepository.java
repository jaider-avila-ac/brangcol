package co.brangcol.empresa.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.archivo.model.ImagenGuardada;

@Repository
public class MembreteRepository {

	private final JdbcTemplate jdbc;

	public MembreteRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public String registrar(String parte, ImagenGuardada imagen) {
		return jdbc.queryForObject("select plataforma.registrar_membrete(?, ?, ?, ?, ?, ?)", String.class, parte,
				imagen.nombreOriginal(), imagen.ruta(), imagen.tipoMime(), imagen.tamano(), imagen.sha256());
	}

	public void quitar(String parte) {
		jdbc.queryForObject("select 1 from plataforma.quitar_membrete(?)", Integer.class, parte);
	}

}
