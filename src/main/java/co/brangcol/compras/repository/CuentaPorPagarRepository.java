package co.brangcol.compras.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.compras.model.CompraResumen;
import co.brangcol.compras.model.DeudaProveedor;

@Repository
public class CuentaPorPagarRepository {

	private final JdbcTemplate jdbc;

	public CuentaPorPagarRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	// Proveedores a los que se les debe o que tienen saldo a favor de la empresa
	public List<DeudaProveedor> deudas() {
		return jdbc.query("""
				select t.codigo, t.nombre_completo,
				       coalesce(sum(c.saldo) filter (where coalesce(c.fecha_vencimiento, c.fecha) >= current_date), 0) as vigente,
				       coalesce(sum(c.saldo) filter (where coalesce(c.fecha_vencimiento, c.fecha) < current_date), 0) as vencido,
				       coalesce(sum(c.saldo), 0) as total, compras.saldo_favor(t.id) as saldo_favor
				from tercero.tercero t
				join tercero.proveedor p on p.empresa_id = t.empresa_id and p.tercero_id = t.id
				left join compras.compra c on c.empresa_id = t.empresa_id and c.tercero_id = t.id
				     and c.estado = 'CONFIRMADA' and c.saldo > 0
				group by t.id, t.codigo, t.nombre_completo
				having coalesce(sum(c.saldo), 0) > 0 or compras.saldo_favor(t.id) > 0
				order by total desc, t.nombre_completo
				""", (rs, n) -> new DeudaProveedor(rs.getString("codigo"), rs.getString("nombre_completo"),
				rs.getBigDecimal("vigente"), rs.getBigDecimal("vencido"), rs.getBigDecimal("total"),
				rs.getBigDecimal("saldo_favor")));
	}

	public String nombre(String proveedor) {
		List<String> nombres = jdbc.queryForList("""
				select t.nombre_completo from tercero.tercero t
				join tercero.proveedor p on p.empresa_id = t.empresa_id and p.tercero_id = t.id
				where t.codigo = ?
				""", String.class, proveedor);
		return nombres.isEmpty() ? null : nombres.get(0);
	}

	public BigDecimal saldoFavor(String proveedor) {
		return jdbc.queryForObject("select compras.saldo_favor(id) from tercero.tercero where codigo = ?",
				BigDecimal.class, proveedor);
	}

	// Compras con saldo, la que vence primero arriba
	public List<CompraResumen> pendientes(String proveedor) {
		return jdbc.query(CompraConsultaRepository.RESUMEN + """
				 and t.codigo = ? and c.estado = 'CONFIRMADA' and c.saldo > 0
				order by coalesce(c.fecha_vencimiento, c.fecha), c.id
				""", (rs, n) -> CompraConsultaRepository.resumen(rs), proveedor);
	}

}
