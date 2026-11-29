package co.brangcol.compras.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Repository;

import co.brangcol.compras.model.FiltroOrdenes;
import co.brangcol.compras.model.LineaOrden;
import co.brangcol.compras.model.OrdenEncabezado;
import co.brangcol.compras.model.OrdenResumen;
import co.brangcol.compras.model.Pagina;

@Repository
public class OrdenCompraConsultaRepository {

	private final JdbcTemplate jdbc;

	public OrdenCompraConsultaRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public Pagina<OrdenResumen> listar(FiltroOrdenes filtro) {
		StringBuilder sql = new StringBuilder("""
				select o.codigo, o.numero, o.tipo, o.fecha, o.fecha_entrega, t.nombre_completo as proveedor, o.estado, o.total,
				       count(*) over () as filas
				from compras.orden_compra o
				left join tercero.tercero t on t.empresa_id = o.empresa_id and t.id = o.tercero_id
				where true
				""");
		List<Object> parametros = new ArrayList<>();
		if (filtro.texto() != null) {
			String patron = "%" + filtro.texto() + "%";
			sql.append(" and (o.numero ilike ? or t.nombre_completo ilike ?)");
			parametros.add(patron);
			parametros.add(patron);
		}
		if (filtro.soloPendientes()) {
			sql.append(" and o.estado in ('EMITIDA','PARCIAL')");
		}
		sql.append(" order by o.fecha desc, o.id desc limit ? offset ?");
		parametros.add(filtro.tamano());
		parametros.add(filtro.pagina() * filtro.tamano());
		return jdbc.query(sql.toString(), new Extractor(), parametros.toArray());
	}

	public OrdenEncabezado encabezado(String codigo) {
		List<OrdenEncabezado> encontradas = jdbc.query("""
				select o.codigo, o.numero, o.tipo, o.revision, o.fecha, o.fecha_entrega, t.codigo as proveedor_codigo, t.nombre_completo as proveedor,
				       case when t.numero_documento is null then null
				            else td.abreviatura || ' ' || t.numero_documento || coalesce('-' || t.dv, '') end as documento,
				       concat_ws(', ', t.direccion, m.nombre) as direccion, t.telefono, t.correo,
				       b.codigo as bodega_codigo, b.nombre as bodega, o.estado, o.subtotal, o.total_impuesto, o.total,
				       o.condiciones, o.observaciones, o.motivo_anulacion
				from compras.orden_compra o
				left join tercero.tercero t on t.empresa_id = o.empresa_id and t.id = o.tercero_id
				left join parametro.tipo_documento_identidad td on td.id = t.tipo_documento_id
				left join parametro.municipio m on m.id = t.municipio_id
				left join inventario.bodega b on b.empresa_id = o.empresa_id and b.id = o.bodega_id
				where o.codigo = ?
				""", (rs, n) -> new OrdenEncabezado(rs.getString("codigo"), rs.getString("numero"), rs.getString("tipo"), rs.getInt("revision"),
				rs.getObject("fecha", LocalDate.class), rs.getObject("fecha_entrega", LocalDate.class),
				rs.getString("proveedor_codigo"), rs.getString("proveedor"), rs.getString("documento"),
				rs.getString("direccion"), rs.getString("telefono"), rs.getString("correo"), rs.getString("bodega_codigo"),
				rs.getString("bodega"), rs.getString("estado"), rs.getBigDecimal("subtotal"),
				rs.getBigDecimal("total_impuesto"), rs.getBigDecimal("total"), rs.getString("condiciones"),
				rs.getString("observaciones"), rs.getString("motivo_anulacion")), codigo);
		return encontradas.isEmpty() ? null : encontradas.get(0);
	}

	public List<LineaOrden> lineas(String codigo) {
		return jdbc.query("""
				select l.orden, i.codigo as item, case when l.unidad_id <> i.unidad_base_id then u.codigo_dian end as presentacion,
				       l.descripcion, l.cantidad, u.nombre as unidad, l.costo_unitario, l.impuesto_porcentaje, l.subtotal,
				       l.valor_impuesto, l.total, l.cantidad_comprada
				from compras.orden_compra o
				join compras.orden_compra_linea l on l.empresa_id = o.empresa_id and l.orden_compra_id = o.id
				join producto.item i on i.empresa_id = l.empresa_id and i.id = l.item_id
				join parametro.unidad_medida u on u.id = l.unidad_id
				where o.codigo = ?
				order by l.orden
				""", (rs, n) -> new LineaOrden(rs.getInt("orden"), rs.getString("item"), rs.getString("presentacion"),
				rs.getString("descripcion"), rs.getBigDecimal("cantidad"), rs.getString("unidad"),
				rs.getBigDecimal("costo_unitario"), rs.getBigDecimal("impuesto_porcentaje"), rs.getBigDecimal("subtotal"),
				rs.getBigDecimal("valor_impuesto"), rs.getBigDecimal("total"), rs.getBigDecimal("cantidad_comprada")),
				codigo);
	}

	private static final class Extractor implements ResultSetExtractor<Pagina<OrdenResumen>> {

		@Override
		public Pagina<OrdenResumen> extractData(ResultSet rs) throws SQLException {
			List<OrdenResumen> items = new ArrayList<>();
			long total = 0;
			while (rs.next()) {
				items.add(new OrdenResumen(rs.getString("codigo"), rs.getString("numero"), rs.getString("tipo"),
						rs.getObject("fecha", LocalDate.class), rs.getObject("fecha_entrega", LocalDate.class),
						rs.getString("proveedor"), rs.getString("estado"), rs.getBigDecimal("total")));
				total = rs.getLong("filas");
			}
			return new Pagina<>(items, total);
		}

	}

}
