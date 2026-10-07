package com.example;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import org.primefaces.model.charts.ChartData;
import org.primefaces.model.charts.pie.PieChartDataSet;
import org.primefaces.model.charts.pie.PieChartModel;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Named
@RequestScoped
public class DashboardBean {

    @PersistenceContext(unitName = "EnterpriseCrudPU")
    private EntityManager em;

    public long getTotalEmployees() {
        return em.createQuery("SELECT COUNT(e) FROM Employee e", Long.class).getSingleResult();
    }

    public BigDecimal getTotalPayroll() {
        return em.createQuery("SELECT COALESCE(SUM(e.salary), 0) FROM Employee e", BigDecimal.class)
                 .getSingleResult();
    }

    public BigDecimal getAverageSalary() {
        long n = getTotalEmployees();
        if (n == 0) return BigDecimal.ZERO;
        return getTotalPayroll().divide(BigDecimal.valueOf(n), 2, RoundingMode.DOWN);
    }

    public PieChartModel getPieModel() {
        List<Object[]> rows = em.createQuery(
            "SELECT d.code, d.name, COUNT(e) FROM Employee e JOIN e.department d " +
            "GROUP BY d.code, d.name ORDER BY d.code", Object[].class).getResultList();

        String[] colors = {"#0d3fdc", "#166534", "#e0a800", "#b91c1c", "#7c3aed", "#0891b2"};
        List<Number> values = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        List<String> bg = new ArrayList<>();
        int i = 0;
        for (Object[] r : rows) {
            labels.add(r[0] + " - " + r[1]);
            values.add((Number) r[2]);
            bg.add(colors[i++ % colors.length]);
        }

        PieChartDataSet ds = new PieChartDataSet();
        ds.setData(values);
        ds.setBackgroundColor(bg);

        ChartData data = new ChartData();
        data.addChartDataSet(ds);
        data.setLabels(labels);

        PieChartModel model = new PieChartModel();
        model.setData(data);
        return model;
    }
}