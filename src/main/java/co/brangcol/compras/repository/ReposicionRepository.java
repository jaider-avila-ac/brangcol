package co.brangcol.compras.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.compras.model.SugerenciaReposicion;

@Repository
public class ReposicionRepository {

	private final JdbcTemplate jdbc;

	public ReposicionRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public List<SugerenciaReposicion> sugerencias() {
		return jdbc.query("select * from compras.sugerir_reposicion()", (rs, n) -> new SugerenciaReposicion(
				rs.getString("item"), rs.getString("nombre"), rs.getString("unidad"), rs.getBigDecimal("existencia"),
				rs.getBigDecimal("minimo"), rs.getBigDecimal("maximo"), rs.getBigDecimal("sugerido"),
				rs.getBigDecimal("ultimo_costo"), rs.getString("proveedor"), rs.getString("proveedor_nombre")));
	}

}
