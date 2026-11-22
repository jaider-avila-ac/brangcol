package co.brangcol.tesoreria.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.tesoreria.model.DatosMedioPago;
import co.brangcol.tesoreria.model.MedioPago;

@Repository
public class MedioPagoRepository {

	private static final String REFERENCIAS = """
			(select id from parametro.medio_pago where codigo_dian = ?),
			(select id from tesoreria.cuenta_dinero where codigo = ?::varchar)
			""";

	private final JdbcTemplate jdbc;

	public MedioPagoRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public List<MedioPago> listar() {
		return jdbc.query("""
				select m.codigo, m.nombre, d.codigo_dian, d.nombre as dian_nombre, d.es_efectivo, c.codigo as cuenta,
				       c.nombre as cuenta_nombre, m.requiere_referencia, m.activo
				from tesoreria.medio_pago m
				join parametro.medio_pago d on d.id = m.medio_dian_id
				left join tesoreria.cuenta_dinero c on c.empresa_id = m.empresa_id and c.id = m.cuenta_dinero_id
				order by m.activo desc, d.es_efectivo desc, m.nombre
				""", (rs, n) -> new MedioPago(rs.getString("codigo"), rs.getString("nombre"), rs.getString("codigo_dian"),
				rs.getString("dian_nombre"), rs.getBoolean("es_efectivo"), rs.getString("cuenta"),
				rs.getString("cuenta_nombre"), rs.getBoolean("requiere_referencia"), rs.getBoolean("activo")));
	}

	public void crear(DatosMedioPago d) {
		jdbc.update("""
				insert into tesoreria.medio_pago (nombre, medio_dian_id, cuenta_dinero_id, requiere_referencia)
				values (?, %s, ?)
				""".formatted(REFERENCIAS), d.nombre(), d.medioDian(), d.cuenta(), d.requiereReferencia());
	}

	public int actualizar(String codigo, DatosMedioPago d) {
		return jdbc.update("""
				update tesoreria.medio_pago set (nombre, medio_dian_id, cuenta_dinero_id, requiere_referencia, activo)
				    = (?, %s, ?, ?)
				where codigo = ?
				""".formatted(REFERENCIAS), d.nombre(), d.medioDian(), d.cuenta(), d.requiereReferencia(), d.activo(),
				codigo);
	}

	public boolean nombreUsado(String nombre, String exceptoCodigo) {
		Boolean usado = jdbc.queryForObject("""
				select exists (select 1 from tesoreria.medio_pago where lower(nombre) = lower(?)
				               and codigo is distinct from ?::varchar)
				""", Boolean.class, nombre, exceptoCodigo);
		return Boolean.TRUE.equals(usado);
	}

}
