package co.brangcol.tesoreria.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Repository;

import co.brangcol.tesoreria.model.FiltroMovimientos;
import co.brangcol.tesoreria.model.MovimientoTesoreria;
import co.brangcol.tesoreria.model.Pagina;

// Otros ingresos, gastos y traslados: escrituras por las funciones de la base y su listado
@Repository
public class MovimientoDineroRepository {

	private static final String MOVIMIENTOS = """
			select * from (
			  select 'INGRESO' as tipo, i.codigo, i.numero, i.fecha, c.nombre as concepto, t.nombre_completo as tercero,
			         cd.nombre as cuenta, mp.nombre as medio, i.valor, i.descripcion, i.estado, i.motivo_anulacion, i.creado_en
			  from tesoreria.comprobante_ingreso i
			  join tesoreria.concepto c on c.empresa_id = i.empresa_id and c.id = i.concepto_id
			  join tesoreria.cuenta_dinero cd on cd.empresa_id = i.empresa_id and cd.id = i.cuenta_dinero_id
			  join tesoreria.medio_pago mp on mp.empresa_id = i.empresa_id and mp.id = i.medio_pago_id
			  left join tercero.tercero t on t.empresa_id = i.empresa_id and t.id = i.tercero_id
			  union all
			  select 'GASTO', e.codigo, e.numero, e.fecha, c.nombre, t.nombre_completo, cd.nombre, mp.nombre, e.valor, e.descripcion,
			         e.estado, e.motivo_anulacion, e.creado_en
			  from tesoreria.comprobante_egreso e
			  join tesoreria.concepto c on c.empresa_id = e.empresa_id and c.id = e.concepto_id
			  join tesoreria.cuenta_dinero cd on cd.empresa_id = e.empresa_id and cd.id = e.cuenta_dinero_id
			  join tesoreria.medio_pago mp on mp.empresa_id = e.empresa_id and mp.id = e.medio_pago_id
			  left join tercero.tercero t on t.empresa_id = e.empresa_id and t.id = e.tercero_id
			  where e.tipo in ('GASTO','OTRO')
			  union all
			  select 'TRASLADO', tf.codigo, tf.numero, tf.fecha, 'Traslado', null, o.nombre || ' → ' || d.nombre, mp.nombre, tf.valor,
			         tf.descripcion, tf.estado, tf.motivo_anulacion, tf.creado_en
			  from tesoreria.traslado_fondos tf
			  join tesoreria.cuenta_dinero o on o.empresa_id = tf.empresa_id and o.id = tf.origen_id
			  join tesoreria.cuenta_dinero d on d.empresa_id = tf.empresa_id and d.id = tf.destino_id
			  join tesoreria.medio_pago mp on mp.empresa_id = tf.empresa_id and mp.id = tf.medio_pago_id
			) x
			where true
			""";

	private final JdbcTemplate jdbc;

	public MovimientoDineroRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public String registrarIngreso(String json) {
		return jdbc.queryForObject("select tesoreria.registrar_otro_ingreso(?::jsonb)", String.class, json);
	}

	public String registrarGasto(String json) {
		return jdbc.queryForObject("select tesoreria.registrar_gasto(?::jsonb)", String.class, json);
	}

	public String registrarTraslado(String json) {
		return jdbc.queryForObject("select tesoreria.registrar_traslado(?::jsonb)", String.class, json);
	}

	public void anular(String tipo, String codigo, String motivo) {
		jdbc.queryForObject("select 1 from tesoreria.anular_movimiento(?, ?, ?)", Integer.class, tipo, codigo, motivo);
	}

	public Pagina<MovimientoTesoreria> listar(FiltroMovimientos filtro) {
		StringBuilder sql = new StringBuilder("select x.*, count(*) over () as filas from (").append(MOVIMIENTOS);
		List<Object> parametros = new ArrayList<>();
		if (filtro.tipo() != null) {
			sql.append(" and x.tipo = ?");
			parametros.add(filtro.tipo());
		}
		if (filtro.texto() != null) {
			String patron = "%" + filtro.texto() + "%";
			sql.append(" and (x.numero ilike ? or x.descripcion ilike ? or x.concepto ilike ? or x.tercero ilike ?)");
			parametros.add(patron);
			parametros.add(patron);
			parametros.add(patron);
			parametros.add(patron);
		}
		if (filtro.desde() != null) {
			sql.append(" and x.fecha >= ?");
			parametros.add(filtro.desde());
		}
		if (filtro.hasta() != null) {
			sql.append(" and x.fecha <= ?");
			parametros.add(filtro.hasta());
		}
		sql.append(") x order by x.fecha desc, x.creado_en desc limit ? offset ?");
		parametros.add(filtro.tamano());
		parametros.add(filtro.pagina() * filtro.tamano());
		return jdbc.query(sql.toString(), new Extractor(), parametros.toArray());
	}

	public MovimientoTesoreria buscar(String tipo, String codigo) {
		List<MovimientoTesoreria> encontrados = jdbc.query(MOVIMIENTOS + " and x.tipo = ? and x.codigo = ?",
				(rs, n) -> movimiento(rs), tipo, codigo);
		return encontrados.isEmpty() ? null : encontrados.get(0);
	}

	private static MovimientoTesoreria movimiento(ResultSet rs) throws SQLException {
		return new MovimientoTesoreria(rs.getString("tipo"), rs.getString("codigo"), rs.getString("numero"),
				rs.getObject("fecha", LocalDate.class), rs.getString("concepto"), rs.getString("tercero"),
				rs.getString("cuenta"), rs.getString("medio"), rs.getBigDecimal("valor"), rs.getString("descripcion"),
				rs.getString("estado"), rs.getString("motivo_anulacion"));
	}

	private static final class Extractor implements ResultSetExtractor<Pagina<MovimientoTesoreria>> {

		@Override
		public Pagina<MovimientoTesoreria> extractData(ResultSet rs) throws SQLException {
			List<MovimientoTesoreria> items = new ArrayList<>();
			long total = 0;
			while (rs.next()) {
				items.add(movimiento(rs));
				total = rs.getLong("filas");
			}
			return new Pagina<>(items, total);
		}

	}

}
