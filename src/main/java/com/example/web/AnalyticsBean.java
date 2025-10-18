package com.example.web;

import com.example.model.Book;
import com.example.repo.BookRepository;
import org.primefaces.model.charts.ChartData;
import org.primefaces.model.charts.bar.BarChartDataSet;
import org.primefaces.model.charts.bar.BarChartModel;
import org.primefaces.model.charts.bar.BarChartOptions;
import org.primefaces.model.charts.axes.cartesian.CartesianScales;
import org.primefaces.model.charts.axes.cartesian.linear.CartesianLinearAxes;
import org.primefaces.model.charts.axes.cartesian.linear.CartesianLinearTicks;
import org.primefaces.model.charts.pie.PieChartDataSet;
import org.primefaces.model.charts.pie.PieChartModel;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Named
@ViewScoped
public class AnalyticsBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private BookRepository repo;

    // KPIs
    private long totalBooks;
    private long totalAuthors;
    private BigDecimal avgPrice;
    private String topCategory;

    // Charts
    private PieChartModel categoryPie;
    private BarChartModel priceBar;

    @PostConstruct
    public void init() {
        System.out.println("📊 AnalyticsBean initialized");
        calculateKPIs();
        buildCharts();
    }

    private void calculateKPIs() {
        List<Book> all = repo.findAll();

        totalBooks = all.size();
        
        totalAuthors = all.stream()
                .map(Book::getAuthor)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .count();

        avgPrice = all.stream()
                .map(Book::getPrice)
                .filter(Objects::nonNull)
                .map(p -> p.setScale(2, RoundingMode.HALF_UP))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        if (totalBooks > 0) {
            avgPrice = avgPrice.divide(BigDecimal.valueOf(totalBooks), 2, RoundingMode.HALF_UP);
        }

        Map<String, Long> byCat = all.stream()
                .collect(Collectors.groupingBy(
                        b -> Optional.ofNullable(b.getCategory()).orElse("Uncategorized"),
                        Collectors.counting()
                ));
        
        topCategory = byCat.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("-");
    }

    private void buildCharts() {
        List<Book> all = repo.findAll();
        
        Map<String, Long> byCat = all.stream()
                .collect(Collectors.groupingBy(
                        b -> Optional.ofNullable(b.getCategory()).orElse("Uncategorized"),
                        Collectors.counting()
                ));
        
        buildCategoryPie(byCat);
        buildPriceBar(all);
    }

    private void buildCategoryPie(Map<String, Long> byCat) {
        categoryPie = new PieChartModel();
        ChartData data = new ChartData();

        PieChartDataSet ds = new PieChartDataSet();
        List<Number> values = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        
        byCat.forEach((k, v) -> {
            labels.add(k);
            values.add(v);
        });
        
        ds.setData(values);
        
        // Set colors
        List<String> bgColors = Arrays.asList(
            "rgb(255, 99, 132)",
            "rgb(54, 162, 235)",
            "rgb(255, 205, 86)",
            "rgb(75, 192, 192)",
            "rgb(153, 102, 255)",
            "rgb(255, 159, 64)"
        );
        ds.setBackgroundColor(bgColors);

        data.addChartDataSet(ds);
        data.setLabels(labels);
        categoryPie.setData(data);
    }

    private void buildPriceBar(List<Book> all) {
        priceBar = new BarChartModel();
        ChartData data = new ChartData();

        // Price buckets
        String[] buckets = {"0-100k", "100-200k", "200-300k", ">300k"};
        long[] counts = new long[buckets.length];

        for (Book b : all) {
            BigDecimal p = Optional.ofNullable(b.getPrice()).orElse(BigDecimal.ZERO);
            long v = p.longValue();
            if (v < 100_000) counts[0]++;
            else if (v < 200_000) counts[1]++;
            else if (v < 300_000) counts[2]++;
            else counts[3]++;
        }

        BarChartDataSet ds = new BarChartDataSet();
        ds.setLabel("Số sách theo khoảng giá");
        ds.setData(Arrays.stream(counts).boxed().collect(Collectors.toList()));
        ds.setBackgroundColor("rgba(54, 162, 235, 0.7)");
        ds.setBorderColor("rgb(54, 162, 235)");
        ds.setBorderWidth(1);

        data.addChartDataSet(ds);
        data.setLabels(Arrays.asList(buckets));
        priceBar.setData(data);

        // Options - Simple configuration
        BarChartOptions options = new BarChartOptions();
        priceBar.setOptions(options);
    }

    // Getters
    public long getTotalBooks() {
        return totalBooks;
    }

    public long getTotalAuthors() {
        return totalAuthors;
    }

    public BigDecimal getAvgPrice() {
        return avgPrice;
    }

    public String getTopCategory() {
        return topCategory;
    }

    public PieChartModel getCategoryPie() {
        return categoryPie;
    }

    public BarChartModel getPriceBar() {
        return priceBar;
    }
}