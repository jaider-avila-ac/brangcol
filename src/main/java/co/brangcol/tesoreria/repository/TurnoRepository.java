package co.brangcol.tesoreria.repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Repository;

import co.brangcol.tesoreria.model.CajaTurno;
import co.brangcol.tesoreria.model.ConteoBillete;
import co.brangcol.tesoreria.model.MovimientoTurno;
import co.brangcol.tesoreria.model.Pagina;
import co.brangcol.tesoreria.model.Turno;

@Repository
public class TurnoRepository {

	private static final String SELECT = """
			select t.codigo, d.codigo as caja, d.nombre as caja_nombre,
			       trim(p.nombres || ' ' || coalesce(p.apellidos, '')) as cajero, t.abierto_en, t.base_inicial,
			       t.cerrado_en, t.efectivo_esperado, t.efectivo_contado, t.diferencia, t.estado, t.observacion,
			       count(*) over () as total
			from tesoreria.turno_caja t
			join tesoreria.cuenta_dinero d on d.empresa_id = t.empresa_id and d.id = t.cuenta_dinero_id
			join plataforma.membresia m on m.empresa_id = t.empresa_id and m.id = t.cajero_id
			join plataforma.persona p on p.id = m.persona_id
			""";

	private final JdbcTemplate jdbc;

	public TurnoRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public String abrir(String caja, BigDecimal base) {
		return jdbc.queryForObject("select tesoreria.abrir_mi_turno(?, ?)", String.class, caja, base);
	}

	public BigDecimal cerrar(String turno, String denominacionesJson, String observacion) {
		return jdbc.queryForObject("select tesoreria.cerrar_turno_por_codigo(?, ?::jsonb, ?)", BigDecimal.class, turno,
				denominacionesJson, observacion);
	}

	public Pagina<Turno> listar(int pagina, int tamano) {
		return jdbc.query(SELECT + " order by t.abierto_en desc limit ? offset ?", new PaginaExtractor(), tamano,
				pagina * tamano);
	}

	public Turno obtener(String codigo) {
		Pagina<Turno> resultado = jdbc.query(SELECT + " where t.codigo = ?", new PaginaExtractor(), codigo);
		return resultado.items().isEmpty() ? null : resultado.items().get(0);
	}

	public boolean esMio(String codigo) {
		Boolean mio = jdbc.queryForObject("""
				select exists (select 1 from tesoreria.turno_caja t
				               join plataforma.membresia m on m.empresa_id = t.empresa_id and m.id = t.cajero_id
				               where t.codigo = ? and m.persona_id = nucleo.persona_actual())
				""", Boolean.class, codigo);
		return Boolean.TRUE.equals(mio);
	}

	public List<MovimientoTurno> movimientos(String codigo) {
		return jdbc.query("""
				select mv.fecha, c.nombre as concepto, mp.nombre as medio, mv.sentido, mv.valor, mv.referencia
				from tesoreria.turno_caja t
				join tesoreria.movimiento_dinero mv on mv.empresa_id = t.empresa_id and mv.turno_caja_id = t.id
				join tesoreria.concepto c on c.empresa_id = mv.empresa_id and c.id = mv.concepto_id
				join tesoreria.medio_pago mp on mp.empresa_id = mv.empresa_id and mp.id = mv.medio_pago_id
				where t.codigo = ?
				order by mv.fecha, mv.id
				""", (rs, n) -> new MovimientoTurno(rs.getObject("fecha", OffsetDateTime.class), rs.getString("concepto"),
				rs.getString("medio"), rs.getString("sentido"), rs.getBigDecimal("valor"), rs.getString("referencia")),
				codigo);
	}

	public List<ConteoBillete> arqueo(String codigo) {
		return jdbc.query("""
				select a.denominacion, a.cantidad
				from tesoreria.turno_caja t
				join tesoreria.arqueo a on a.empresa_id = t.empresa_id and a.turno_id = t.id
				where t.codigo = ?
				order by a.denominacion desc
				""", (rs, n) -> new ConteoBillete(rs.getInt("denominacion"), rs.getInt("cantidad")), codigo);
	}

	// Cajas de punto de venta activas con su turno abierto, si lo tienen
	public List<CajaTurno> cajasDeVenta() {
		return jdbc.query("""
				select d.codigo, d.nombre, t.codigo as turno, trim(p.nombres || ' ' || coalesce(p.apellidos, '')) as cajero,
				       t.abierto_en, coalesce(m.persona_id = nucleo.persona_actual(), false) as es_mio
				from tesoreria.cuenta_dinero d
				left join tesoreria.turno_caja t on t.empresa_id = d.empresa_id and t.cuenta_dinero_id = d.id and t.estado = 'ABIERTO'
				left join plataforma.membresia m on m.empresa_id = t.empresa_id and m.id = t.cajero_id
				left join plataforma.persona p on p.id = m.persona_id
				where d.tipo = 'CAJA_POS' and d.activa
				order by d.nombre
				""", (rs, n) -> new CajaTurno(rs.getString("codigo"), rs.getString("nombre"), rs.getString("turno"),
				rs.getString("cajero"), rs.getObject("abierto_en", OffsetDateTime.class), rs.getBoolean("es_mio")));
	}

	private static final class PaginaExtractor implements ResultSetExtractor<Pagina<Turno>> {

		@Override
		public Pagina<Turno> extractData(ResultSet rs) throws SQLException {
			List<Turno> items = new ArrayList<>();
			long total = 0;
			while (rs.next()) {
				total = rs.getLong("total");
				items.add(new Turno(rs.getString("codigo"), rs.getString("caja"), rs.getString("caja_nombre"),
						rs.getString("cajero"), rs.getObject("abierto_en", OffsetDateTime.class),
						rs.getBigDecimal("base_inicial"), rs.getObject("cerrado_en", OffsetDateTime.class),
						rs.getBigDecimal("efectivo_esperado"), rs.getBigDecimal("efectivo_contado"),
						rs.getBigDecimal("diferencia"), rs.getString("estado"), rs.getString("observacion")));
			}
			return new Pagina<>(items, total);
		}

	}

}
