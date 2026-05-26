package com.minimarketx.service;

import com.minimarketx.repository.VentaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ReporteService {

    @Autowired
    private VentaRepository ventaRepository;

    /** Devuelve datos de ventas de los últimos N días para Chart.js */
    public Map<String, Object> ventasUltimosDias(int dias) {
        LocalDateTime inicio = LocalDate.now().minusDays(dias).atStartOfDay();
        List<Object[]> rows = ventaRepository.ventasPorDia(inicio);

        List<String> labels = new ArrayList<>();
        List<Double> valores = new ArrayList<>();

        for (Object[] row : rows) {
            labels.add(row[0] != null ? row[0].toString() : "");
            valores.add(row[1] != null ? ((Number) row[1]).doubleValue() : 0.0);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("labels", labels);
        data.put("valores", valores);
        return data;
    }

    /** Devuelve top 5 productos más vendidos para Chart.js */
    public Map<String, Object> topProductos() {
        List<Object[]> rows = ventaRepository.topProductosVendidos();

        List<String> labels = new ArrayList<>();
        List<Long> valores = new ArrayList<>();

        for (Object[] row : rows) {
            labels.add(row[0] != null ? row[0].toString() : "");
            valores.add(row[1] != null ? ((Number) row[1]).longValue() : 0L);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("labels", labels);
        data.put("valores", valores);
        return data;
    }
}
