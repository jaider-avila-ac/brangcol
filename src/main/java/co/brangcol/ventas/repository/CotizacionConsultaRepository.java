package co.brangcol.ventas.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Repository;

import co.brangcol.ventas.model.MedidaLinea;
import co.brangcol.ventas.model.CotizacionEncabezado;
import co.brangcol.ventas.model.CotizacionResumen;
import co.brangcol.ventas.model.FiltroCotizaciones;
import co.brangcol.ventas.model.LineaCotizacion;
import co.brangcol.ventas.model.Pagina;
import co.brangcol.ventas.model.RevisionCotizacion;

@Repository
public class CotizacionConsultaRepository {

	private final JdbcTemplate jdbc;

	private final MedidaLineaRepository medidaLineaRepository;

	public CotizacionConsultaRepository(JdbcTemplate jdbc, MedidaLineaRepository medidaLineaRepository) {
		this.jdbc = jdbc;
		this.medidaLineaRepository = medidaLineaRepository;
	}

	public Pagina<CotizacionResumen> listar(FiltroCotizaciones filtro) {
		StringBuilder sql = new StringBuilder("""
				select c.codigo, c.numero, c.revision, c.fecha, c.vence_en, t.nombre_completo as cliente,
				       ventas.nombre_vendedor(c.vendedor_id) as vendedor, c.estado, c.total, count(*) over () as filas
				from ventas.cotizacion c
				join tercero.tercero t on t.empresa_id = c.empresa_id and t.id = c.tercero_id
				where true
				""").append(Visibilidad.de("c"));
		List<Object> parametros = new ArrayList<>();
		if (filtro.texto() != null) {
			String patron = "%" + filtro.texto() + "%";
			sql.append(" and (c.numero ilike ? or t.nombre_completo ilike ?)");
			parametros.add(patron);
			parametros.add(patron);
		}
		if ("PENDIENTES".equals(filtro.estado())) {
			sql.append(" and c.estado in ('BORRADOR','ENVIADA','APROBADA','VENCIDA','FACTURADA_PARCIAL')");
		}
		sql.append(" order by c.fecha desc, c.id desc limit ? offset ?");
		parametros.add(filtro.tamano());
		parametros.add(filtro.pagina() * filtro.tamano());
		return jdbc.query(sql.toString(), new ResumenExtractor(), parametros.toArray());
	}

	public CotizacionEncabezado encabezado(String codigo) {
		List<CotizacionEncabezado> encontradas = jdbc.query("""
				select c.codigo, c.numero, c.revision, c.fecha, c.vigencia_dias, c.vence_en, t.codigo as cliente_codigo,
				       t.nombre_completo as cliente,
				       case when t.numero_documento is null or t.es_consumidor_final then null
				            else td.abreviatura || ' ' || t.numero_documento || coalesce('-' || t.dv, '') end as cliente_documento,
				       t.direccion, t.telefono, coalesce(t.correo_facturacion, t.correo) as correo,
				       m.codigo as vendedor_codigo, ventas.nombre_vendedor(c.vendedor_id) as vendedor, c.estado, c.mostrar_total,
				       c.subtotal, c.total_descuento, c.total_impuesto, c.total, c.condiciones, c.observaciones, c.motivo_anulacion
				from ventas.cotizacion c
				join tercero.tercero t on t.empresa_id = c.empresa_id and t.id = c.tercero_id
				left join parametro.tipo_documento_identidad td on td.id = t.tipo_documento_id
				left join plataforma.membresia m on m.empresa_id = c.empresa_id and m.id = c.vendedor_id
				where c.codigo = ?
				""" + Visibilidad.de("c"), (rs, n) -> new CotizacionEncabezado(rs.getString("codigo"),
				rs.getString("numero"), rs.getInt("revision"), rs.getObject("fecha", LocalDate.class),
				rs.getInt("vigencia_dias"), rs.getObject("vence_en", LocalDate.class), rs.getString("cliente_codigo"),
				rs.getString("cliente"), rs.getString("cliente_documento"), rs.getString("direccion"),
				rs.getString("telefono"), rs.getString("correo"), rs.getString("vendedor_codigo"),
				rs.getString("vendedor"), rs.getString("estado"), rs.getBoolean("mostrar_total"),
				rs.getBigDecimal("subtotal"), rs.getBigDecimal("total_descuento"), rs.getBigDecimal("total_impuesto"),
				rs.getBigDecimal("total"), rs.getString("condiciones"), rs.getString("observaciones"),
				rs.getString("motivo_anulacion")), codigo);
		return encontradas.isEmpty() ? null : encontradas.get(0);
	}

	public List<LineaCotizacion> lineas(String codigo) {
		Map<Integer, MedidaLinea> medidas = medidaLineaRepository.deCotizacion(codigo);
		return jdbc.query("""
				select l.orden, i.codigo as item,
				       case when i.id is not null and l.unidad_id <> i.unidad_base_id then u.codigo_dian end as presentacion,
				       l.descripcion, l.cantidad, u.nombre as unidad, l.precio_unitario, l.descuento_porcentaje,
				       im.codigo as impuesto, l.impuesto_porcentaje, l.subtotal, l.valor_descuento, l.valor_impuesto, l.total,
				       l.cantidad_facturada
				from ventas.cotizacion c
				join ventas.cotizacion_linea l on l.empresa_id = c.empresa_id and l.cotizacion_id = c.id
				left join producto.item i on i.empresa_id = l.empresa_id and i.id = l.item_id
				left join impuesto.impuesto im on im.empresa_id = l.empresa_id and im.id = l.impuesto_id
				join parametro.unidad_medida u on u.id = l.unidad_id
				where c.codigo = ?
				order by l.orden, l.id
				""", (rs, n) -> new LineaCotizacion(rs.getInt("orden"), rs.getString("item"),
				rs.getString("presentacion"), rs.getString("descripcion"), rs.getBigDecimal("cantidad"),
				rs.getString("unidad"), rs.getBigDecimal("precio_unitario"), rs.getBigDecimal("descuento_porcentaje"),
				rs.getString("impuesto"), rs.getBigDecimal("impuesto_porcentaje"), rs.getBigDecimal("subtotal"),
				rs.getBigDecimal("valor_descuento"), rs.getBigDecimal("valor_impuesto"), rs.getBigDecimal("total"),
				rs.getBigDecimal("cantidad_facturada"), medidas.get(rs.getInt("orden"))), codigo);
	}

	public List<RevisionCotizacion> revisiones(String codigo) {
		return jdbc.query("""
				select r.revision, r.creado_en, r.datos::text as datos
				from ventas.cotizacion c
				join ventas.cotizacion_revision r on r.empresa_id = c.empresa_id and r.cotizacion_id = c.id
				where c.codigo = ?
				order by r.revision desc
				""", (rs, n) -> new RevisionCotizacion(rs.getInt("revision"),
				rs.getObject("creado_en", OffsetDateTime.class), rs.getString("datos")), codigo);
	}

	private static CotizacionResumen resumen(ResultSet rs) throws SQLException {
		return new CotizacionResumen(rs.getString("codigo"), rs.getString("numero"), rs.getInt("revision"),
				rs.getObject("fecha", LocalDate.class), rs.getObject("vence_en", LocalDate.class),
				rs.getString("cliente"), rs.getString("vendedor"), rs.getString("estado"), rs.getBigDecimal("total"));
	}

	private static final class ResumenExtractor implements ResultSetExtractor<Pagina<CotizacionResumen>> {

		@Override
		public Pagina<CotizacionResumen> extractData(ResultSet rs) throws SQLException {
			List<CotizacionResumen> items = new ArrayList<>();
			long total = 0;
			while (rs.next()) {
				items.add(resumen(rs));
				total = rs.getLong("filas");
			}
			return new Pagina<>(items, total);
		}

	}

}
