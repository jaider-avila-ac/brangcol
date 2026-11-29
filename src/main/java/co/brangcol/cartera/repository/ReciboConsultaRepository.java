package co.brangcol.cartera.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Repository;

import co.brangcol.cartera.model.AplicacionRecibo;
import co.brangcol.cartera.model.FiltroRecibos;
import co.brangcol.cartera.model.MedioRecibo;
import co.brangcol.cartera.model.Pagina;
import co.brangcol.cartera.model.ReciboEncabezado;
import co.brangcol.cartera.model.ReciboResumen;

@Repository
public class ReciboConsultaRepository {

	private static final String RESUMEN = """
			select p.codigo, coalesce(p.numero, '') as numero, p.tipo, p.fecha, t.nombre_completo, p.valor_total,
			       p.valor_aplicado, p.valor_saldo_favor, p.estado, count(*) over () as filas
			from cartera.pago p
			join tercero.tercero t on t.empresa_id = p.empresa_id and t.id = p.tercero_id
			where p.tipo <> 'CONTADO'
			""";

	private final JdbcTemplate jdbc;

	public ReciboConsultaRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public Pagina<ReciboResumen> listar(FiltroRecibos filtro) {
		StringBuilder sql = new StringBuilder(RESUMEN);
		List<Object> parametros = new ArrayList<>();
		if (filtro.cliente() != null) {
			sql.append(" and t.codigo = ?");
			parametros.add(filtro.cliente());
		}
		if (filtro.texto() != null) {
			String patron = "%" + filtro.texto() + "%";
			sql.append(" and (p.numero ilike ? or t.nombre_completo ilike ?)");
			parametros.add(patron);
			parametros.add(patron);
		}
		sql.append(" order by p.fecha desc, p.id desc limit ? offset ?");
		parametros.add(filtro.tamano());
		parametros.add(filtro.pagina() * filtro.tamano());
		return jdbc.query(sql.toString(), new ResumenExtractor(), parametros.toArray());
	}

	public ReciboEncabezado encabezado(String codigo) {
		List<ReciboEncabezado> encontrados = jdbc.query("""
				select p.codigo, coalesce(p.numero, '') as numero, p.tipo, p.fecha, t.codigo as cliente_codigo, t.nombre_completo,
				       case when t.numero_documento is null then null
				            else td.abreviatura || ' ' || t.numero_documento || coalesce('-' || t.dv, '') end as documento,
				       p.valor_total, p.valor_aplicado, p.valor_saldo_favor, p.estado, p.observacion, p.motivo_anulacion,
				       (select btrim(pe.nombres || ' ' || coalesce(pe.apellidos, '')) from plataforma.persona pe where pe.id = p.creado_por) as recibio,
				       ca.codigo as cuenta, ca.numero as cuenta_numero, p.saldo_antes, p.saldo_despues
				from cartera.pago p
				join tercero.tercero t on t.empresa_id = p.empresa_id and t.id = p.tercero_id
				left join parametro.tipo_documento_identidad td on td.id = t.tipo_documento_id
				left join ventas.cuenta_abierta ca on ca.empresa_id = p.empresa_id and ca.id = p.cuenta_abierta_id
				where p.codigo = ?
				""", (rs, n) -> new ReciboEncabezado(rs.getString("codigo"), rs.getString("numero"), rs.getString("tipo"),
				rs.getObject("fecha", LocalDate.class), rs.getString("cliente_codigo"), rs.getString("nombre_completo"),
				rs.getString("documento"), rs.getBigDecimal("valor_total"), rs.getBigDecimal("valor_aplicado"),
				rs.getBigDecimal("valor_saldo_favor"), rs.getString("estado"), rs.getString("observacion"),
				rs.getString("motivo_anulacion"), rs.getString("recibio"), rs.getString("cuenta"), rs.getString("cuenta_numero"),
				rs.getBigDecimal("saldo_antes"), rs.getBigDecimal("saldo_despues")), codigo);
		return encontrados.isEmpty() ? null : encontrados.get(0);
	}

	public List<MedioRecibo> medios(String codigo) {
		return jdbc.query("""
				select mp.nombre as medio, cd.nombre as cuenta, pm.referencia, pm.valor
				from cartera.pago p
				join cartera.pago_medio pm on pm.empresa_id = p.empresa_id and pm.pago_id = p.id
				join tesoreria.medio_pago mp on mp.empresa_id = pm.empresa_id and mp.id = pm.medio_pago_id
				join tesoreria.cuenta_dinero cd on cd.empresa_id = pm.empresa_id and cd.id = pm.cuenta_dinero_id
				where p.codigo = ?
				order by pm.id
				""", (rs, n) -> new MedioRecibo(rs.getString("medio"), rs.getString("cuenta"), rs.getString("referencia"),
				rs.getBigDecimal("valor")), codigo);
	}

	public List<AplicacionRecibo> facturas(String codigo) {
		return jdbc.query("""
				select f.codigo, f.numero_completo, a.valor, a.saldo_antes, a.saldo_despues
				from cartera.pago p
				join cartera.aplicacion a on a.empresa_id = p.empresa_id and a.pago_id = p.id
				join ventas.factura f on f.empresa_id = a.empresa_id and f.id = a.factura_id
				where p.codigo = ? and (not a.anulada or p.estado = 'ANULADO')
				order by a.id
				""", (rs, n) -> new AplicacionRecibo(rs.getString("codigo"), rs.getString("numero_completo"),
				rs.getBigDecimal("valor"), rs.getBigDecimal("saldo_antes"), rs.getBigDecimal("saldo_despues")), codigo);
	}

	private static ReciboResumen resumen(ResultSet rs) throws SQLException {
		return new ReciboResumen(rs.getString("codigo"), rs.getString("numero"), rs.getString("tipo"),
				rs.getObject("fecha", LocalDate.class), rs.getString("nombre_completo"), rs.getBigDecimal("valor_total"),
				rs.getBigDecimal("valor_aplicado"), rs.getBigDecimal("valor_saldo_favor"), rs.getString("estado"));
	}

	private static final class ResumenExtractor implements ResultSetExtractor<Pagina<ReciboResumen>> {

		@Override
		public Pagina<ReciboResumen> extractData(ResultSet rs) throws SQLException {
			List<ReciboResumen> items = new ArrayList<>();
			long total = 0;
			while (rs.next()) {
				items.add(resumen(rs));
				total = rs.getLong("filas");
			}
			return new Pagina<>(items, total);
		}

	}

}
