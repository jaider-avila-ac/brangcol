package co.brangcol.ventas.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.ventas.model.Vendedor;

@Repository
public class VendedorRepository {

	private final JdbcTemplate jdbc;

	public VendedorRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	// Quien ve las ventas de todos puede elegir cualquier vendedor; los demas solo a si mismos
	public List<Vendedor> disponibles() {
		return jdbc.query("""
				select m.codigo, ventas.nombre_vendedor(m.id) as nombre
				from plataforma.membresia m
				where m.activa and ((select ventas.ve_todas()) or m.id = (select plataforma.mi_membresia()))
				order by 2
				""", (rs, n) -> new Vendedor(rs.getString("codigo"), rs.getString("nombre")));
	}

	public String mio() {
		List<String> codigos = jdbc.queryForList(
				"select codigo from plataforma.membresia where id = plataforma.mi_membresia()", String.class);
		return codigos.isEmpty() ? null : codigos.get(0);
	}

}
