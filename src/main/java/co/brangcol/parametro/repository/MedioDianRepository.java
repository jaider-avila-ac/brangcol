package co.brangcol.parametro.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.parametro.model.MedioDian;

@Repository
public class MedioDianRepository {

	private final JdbcTemplate jdbc;

	public MedioDianRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public List<MedioDian> listar() {
		return jdbc.query("select codigo_dian, nombre, es_efectivo from parametro.medio_pago order by es_efectivo desc, nombre",
				(rs, n) -> new MedioDian(rs.getString("codigo_dian"), rs.getString("nombre"), rs.getBoolean("es_efectivo")));
	}

}
