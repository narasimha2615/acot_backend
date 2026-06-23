package com.narasimha.ai.bi.services;

import com.narasimha.ai.transaction.dto.SearchFilters;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class BIDataService {

    private static final Logger log = LoggerFactory.getLogger(BIDataService.class);
    private final EntityManager entityManager;

    public BIDataService(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    /**
     * Executes a single query to fetch count, avg price, min price, max price, avg price per sqft,
     * median price, and median price per sqft.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getBasicPriceStats(SearchFilters filters) {
        StringBuilder sql = new StringBuilder("""
            SELECT 
                COUNT(*), 
                COALESCE(AVG(price), 0), 
                COALESCE(MIN(price), 0), 
                COALESCE(MAX(price), 0), 
                COALESCE(AVG(price_per_sqft), 0), 
                COALESCE(percentile_cont(0.5) WITHIN GROUP (ORDER BY price), 0), 
                COALESCE(percentile_cont(0.5) WITHIN GROUP (ORDER BY price_per_sqft), 0)
            FROM transactions
            WHERE 1=1 
            """);

        List<Object> params = new ArrayList<>();
        appendFilters(sql, params, filters);

        log.debug("Executing basic stats query: {} with params: {}", sql, params);
        Query query = entityManager.createNativeQuery(sql.toString());
        setParameters(query, params);

        List<Object[]> results = query.getResultList();
        Map<String, Object> stats = new HashMap<>();
        if (results != null && !results.isEmpty()) {
            Object[] row = results.get(0);
            stats.put("transactionCount", ((Number) row[0]).longValue());
            stats.put("averagePrice", ((Number) row[1]).doubleValue());
            stats.put("minPrice", ((Number) row[2]).doubleValue());
            stats.put("maxPrice", ((Number) row[3]).doubleValue());
            stats.put("averagePricePerSqft", ((Number) row[4]).doubleValue());
            stats.put("medianPrice", ((Number) row[5]).doubleValue());
            stats.put("medianPricePerSqft", ((Number) row[6]).doubleValue());
        } else {
            stats.put("transactionCount", 0L);
            stats.put("averagePrice", 0.0);
            stats.put("minPrice", 0.0);
            stats.put("maxPrice", 0.0);
            stats.put("averagePricePerSqft", 0.0);
            stats.put("medianPrice", 0.0);
            stats.put("medianPricePerSqft", 0.0);
        }
        return stats;
    }

    /**
     * Calculates the price distribution over specified buckets.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Long> getPriceDistribution(SearchFilters filters) {
        StringBuilder sql = new StringBuilder("""
            SELECT 
                COUNT(CASE WHEN price < 1000000 THEN 1 END) as under_1m,
                COUNT(CASE WHEN price >= 1000000 AND price < 2000000 THEN 1 END) as between_1m_2m,
                COUNT(CASE WHEN price >= 2000000 AND price < 3000000 THEN 1 END) as between_2m_3m,
                COUNT(CASE WHEN price >= 3000000 AND price < 5000000 THEN 1 END) as between_3m_5m,
                COUNT(CASE WHEN price >= 5000000 THEN 1 END) as over_5m
            FROM transactions
            WHERE 1=1 
            """);

        List<Object> params = new ArrayList<>();
        appendFilters(sql, params, filters);

        Query query = entityManager.createNativeQuery(sql.toString());
        setParameters(query, params);

        List<Object[]> results = query.getResultList();
        Map<String, Long> distribution = new LinkedHashMap<>();
        if (results != null && !results.isEmpty()) {
            Object[] row = results.get(0);
            distribution.put("< 1M AED", ((Number) row[0]).longValue());
            distribution.put("1M - 2M AED", ((Number) row[1]).longValue());
            distribution.put("2M - 3M AED", ((Number) row[2]).longValue());
            distribution.put("3M - 5M AED", ((Number) row[3]).longValue());
            distribution.put("> 5M AED", ((Number) row[4]).longValue());
        } else {
            distribution.put("< 1M AED", 0L);
            distribution.put("1M - 2M AED", 0L);
            distribution.put("2M - 3M AED", 0L);
            distribution.put("3M - 5M AED", 0L);
            distribution.put("> 5M AED", 0L);
        }
        return distribution;
    }

    /**
     * Fetches yearly aggregated statistics (year, avg price, transaction count, total sales volume).
     */
    @SuppressWarnings("unchecked")
    public List<Object[]> getYearlyStats(SearchFilters filters) {
        StringBuilder sql = new StringBuilder("""
            SELECT 
                EXTRACT(YEAR FROM transaction_date) AS yr,
                COALESCE(AVG(price), 0) AS avg_price,
                COUNT(*) AS cnt,
                COALESCE(SUM(price), 0) AS sum_price
            FROM transactions
            WHERE transaction_date IS NOT NULL 
            """);

        List<Object> params = new ArrayList<>();
        appendFilters(sql, params, filters);
        sql.append(" GROUP BY yr ORDER BY yr ");

        Query query = entityManager.createNativeQuery(sql.toString());
        setParameters(query, params);
        return query.getResultList();
    }

    /**
     * Fetches monthly aggregated statistics (year, month, avg price, transaction count, total sales volume).
     */
    @SuppressWarnings("unchecked")
    public List<Object[]> getMonthlyStats(SearchFilters filters) {
        StringBuilder sql = new StringBuilder("""
            SELECT 
                EXTRACT(YEAR FROM transaction_date) AS yr,
                EXTRACT(MONTH FROM transaction_date) AS mth,
                COALESCE(AVG(price), 0) AS avg_price,
                COUNT(*) AS cnt,
                COALESCE(SUM(price), 0) AS sum_price
            FROM transactions
            WHERE transaction_date IS NOT NULL 
            """);

        List<Object> params = new ArrayList<>();
        appendFilters(sql, params, filters);
        sql.append(" GROUP BY yr, mth ORDER BY yr, mth ");

        Query query = entityManager.createNativeQuery(sql.toString());
        setParameters(query, params);
        return query.getResultList();
    }

    /**
     * Fetches quarterly aggregated statistics (year, quarter, avg price, transaction count, total sales volume).
     */
    @SuppressWarnings("unchecked")
    public List<Object[]> getQuarterlyStats(SearchFilters filters) {
        StringBuilder sql = new StringBuilder("""
            SELECT 
                EXTRACT(YEAR FROM transaction_date) AS yr,
                EXTRACT(QUARTER FROM transaction_date) AS qtr,
                COALESCE(AVG(price), 0) AS avg_price,
                COUNT(*) AS cnt,
                COALESCE(SUM(price), 0) AS sum_price
            FROM transactions
            WHERE transaction_date IS NOT NULL 
            """);

        List<Object> params = new ArrayList<>();
        appendFilters(sql, params, filters);
        sql.append(" GROUP BY yr, qtr ORDER BY yr, qtr ");

        Query query = entityManager.createNativeQuery(sql.toString());
        setParameters(query, params);
        return query.getResultList();
    }

    /**
     * Fetches ranking groupings (e.g. community, project).
     * rankBy must be one of: "community", "project", "bedrooms", "property_type"
     */
    @SuppressWarnings("unchecked")
    public List<Object[]> getRankings(String rankBy, SearchFilters filters, int limit) {
        String column;
        if ("community".equalsIgnoreCase(rankBy)) {
            column = "community";
        } else if ("project".equalsIgnoreCase(rankBy)) {
            column = "project";
        } else if ("bedrooms".equalsIgnoreCase(rankBy)) {
            column = "bedrooms";
        } else if ("property_type".equalsIgnoreCase(rankBy)) {
            column = "property_type";
        } else {
            throw new IllegalArgumentException("Invalid rankBy grouping column: " + rankBy);
        }

        StringBuilder sql = new StringBuilder(String.format("""
            SELECT 
                %s, 
                COUNT(*), 
                COALESCE(SUM(price), 0), 
                COALESCE(AVG(price), 0)
            FROM transactions
            WHERE %s IS NOT NULL 
            """, column, column));

        List<Object> params = new ArrayList<>();
        appendFilters(sql, params, filters);
        sql.append(String.format(" GROUP BY %s ORDER BY COUNT(*) DESC LIMIT %d ", column, limit));

        Query query = entityManager.createNativeQuery(sql.toString());
        setParameters(query, params);
        return query.getResultList();
    }

    /**
     * Helper to append filters dynamically to the SQL builder.
     */
    private void appendFilters(StringBuilder sql, List<Object> params, SearchFilters filters) {
        if (filters == null) return;

        if (filters.propertyType() != null && !filters.propertyType().isBlank()) {
            sql.append(" AND LOWER(property_type) = LOWER(?) ");
            params.add(filters.propertyType().trim());
        }

        if (filters.bedrooms() != null) {
            sql.append(" AND bedrooms = ? ");
            params.add(filters.bedrooms());
        }

        if (filters.community() != null && !filters.community().isBlank()) {
            sql.append(" AND LOWER(community) LIKE LOWER(?) ");
            params.add("%" + filters.community().trim() + "%");
        }

        if (filters.project() != null && !filters.project().isBlank()) {
            sql.append(" AND LOWER(project) LIKE LOWER(?) ");
            params.add("%" + filters.project().trim() + "%");
        }

        if (filters.minPrice() != null) {
            sql.append(" AND price >= ? ");
            params.add(BigDecimal.valueOf(filters.minPrice()));
        }

        if (filters.maxPrice() != null) {
            sql.append(" AND price <= ? ");
            params.add(BigDecimal.valueOf(filters.maxPrice()));
        }

        if (filters.minArea() != null) {
            sql.append(" AND size_sqft >= ? ");
            params.add(filters.minArea());
        }

        if (filters.maxArea() != null) {
            sql.append(" AND size_sqft <= ? ");
            params.add(filters.maxArea());
        }
    }

    /**
     * Sets query parameters safely.
     */
    private void setParameters(Query query, List<Object> params) {
        for (int i = 0; i < params.size(); i++) {
            query.setParameter(i + 1, params.get(i));
        }
    }
}
