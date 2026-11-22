package co.brangcol.compras.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.compras.model.CompraDeProducto;

// Ultimas compras de un producto para comparar precios entre proveedores
@Repository
public class HistorialCompraRepository {

	private final JdbcTemplate jdbc;

	public HistorialCompraRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public List<CompraDeProducto> deProducto(String item) {
		return jdbc.query("""
				select c.codigo, c.numero, c.fecha, t.nombre_completo as proveedor, l.cantidad, u.nombre as unidad,
				       l.precio_unitario, round((l.subtotal - l.valor_descuento) / nullif(l.cantidad_base, 0), 2) as costo_base,
				       c.estado
				from compras.compra_linea l
				join producto.item i on i.empresa_id = l.empresa_id and i.id = l.item_id
				join compras.compra c on c.empresa_id = l.empresa_id and c.id = l.compra_id
				join tercero.tercero t on t.empresa_id = c.empresa_id and t.id = c.tercero_id
				join parametro.unidad_medida u on u.id = l.unidad_id
				where i.codigo = ? and c.estado <> 'BORRADOR'
				order by c.fecha desc, c.id desc
				limit 50
				""", (rs, n) -> new CompraDeProducto(rs.getString("codigo"), rs.getString("numero"),
				rs.getObject("fecha", LocalDate.class), rs.getString("proveedor"), rs.getBigDecimal("cantidad"),
				rs.getString("unidad"), rs.getBigDecimal("precio_unitario"), rs.getBigDecimal("costo_base"),
				rs.getString("estado")), item);
	}

}
