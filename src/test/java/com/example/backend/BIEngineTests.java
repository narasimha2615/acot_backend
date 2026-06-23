package com.example.backend;

import com.narasimha.ai.bi.dto.AnalyticsRequest;
import com.narasimha.ai.bi.dto.AnalyticsResult;
import com.narasimha.ai.bi.engine.BusinessIntelligenceEngine;
import com.narasimha.ai.bi.engine.AnalyticsRouter;
import com.narasimha.ai.bi.enums.AnalyticsType;
import com.narasimha.ai.transaction.dto.SearchFilters;
import com.narasimha.ai.orchestrator.model.Intent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = com.narasimha.ai.AiBackendApplication.class)
class BIEngineTests {

        @Autowired
        private BusinessIntelligenceEngine biEngine;

        @Autowired
        private AnalyticsRouter analyticsRouter;

        @Test
        void testRouterRouting() {
                Set<AnalyticsType> types = analyticsRouter.route(Intent.MARKET_ANALYSIS, "average price in Downtown");
                assertNotNull(types);
                assertTrue(types.contains(AnalyticsType.PRICE));
                assertTrue(types.contains(AnalyticsType.TRANSACTION));
                assertTrue(types.contains(AnalyticsType.GROWTH));
                assertTrue(types.contains(AnalyticsType.DISTRIBUTION));
        }

        @Test
        void testPriceCalculatorExecution() {
                SearchFilters filters = new SearchFilters(
                                "APARTMENT", null, null, "Downtown", null, null,
                                null, null, null, null, null, null,
                                Collections.emptyList(), Collections.emptyList());
                AnalyticsRequest request = new AnalyticsRequest(Set.of(AnalyticsType.PRICE), filters, new HashMap<>());
                List<AnalyticsResult> results = biEngine.execute(request);

                assertNotNull(results);
                assertFalse(results.isEmpty());
                AnalyticsResult priceResult = results.stream()
                                .filter(r -> r.type() == AnalyticsType.PRICE)
                                .findFirst()
                                .orElse(null);

                assertNotNull(priceResult);
                assertEquals(AnalyticsType.PRICE, priceResult.type());
                assertTrue(priceResult.calculatedMetrics().containsKey("averagePrice"));
                assertTrue(priceResult.calculatedMetrics().containsKey("medianPrice"));
                assertTrue(priceResult.supportingStats().containsKey("priceDistribution"));
        }

        @Test
        void testROIGrowthAndYieldCalculators() {
                SearchFilters filters = new SearchFilters(
                                "APARTMENT", 2, null, "Dubai Marina", null, null,
                                null, null, null, null, null, null,
                                Collections.emptyList(), Collections.emptyList());
                AnalyticsRequest request = new AnalyticsRequest(
                                Set.of(AnalyticsType.ROI, AnalyticsType.YIELD, AnalyticsType.GROWTH),
                                filters,
                                new HashMap<>());
                List<AnalyticsResult> results = biEngine.execute(request);

                assertNotNull(results);
                assertEquals(3, results.size());

                AnalyticsResult roiRes = results.stream().filter(r -> r.type() == AnalyticsType.ROI).findFirst()
                                .orElse(null);
                assertNotNull(roiRes);
                assertTrue((Double) roiRes.calculatedMetrics().get("roiPercent") > 0.0);

                AnalyticsResult yieldRes = results.stream().filter(r -> r.type() == AnalyticsType.YIELD).findFirst()
                                .orElse(null);
                assertNotNull(yieldRes);
                assertTrue((Double) yieldRes.calculatedMetrics().get("grossYieldPercent") > 0.0);
                assertTrue((Double) yieldRes.calculatedMetrics().get("netYieldPercent") > 0.0);

                AnalyticsResult growthRes = results.stream().filter(r -> r.type() == AnalyticsType.GROWTH).findFirst()
                                .orElse(null);
                assertNotNull(growthRes);
                assertTrue(growthRes.supportingStats().containsKey("yearlyGrowthSeries"));
        }

        @Test
        void testRankingsAndDistributions() {
                SearchFilters filters = new SearchFilters(
                                null, null, null, null, null, null,
                                null, null, null, null, null, null,
                                Collections.emptyList(), Collections.emptyList());
                AnalyticsRequest request = new AnalyticsRequest(
                                Set.of(AnalyticsType.RANKING, AnalyticsType.DISTRIBUTION),
                                filters,
                                new HashMap<>());
                List<AnalyticsResult> results = biEngine.execute(request);

                assertNotNull(results);
                assertEquals(2, results.size());

                AnalyticsResult rankingRes = results.stream().filter(r -> r.type() == AnalyticsType.RANKING).findFirst()
                                .orElse(null);
                assertNotNull(rankingRes);
                assertTrue(rankingRes.supportingStats().containsKey("topCommunities"));
                assertTrue(rankingRes.supportingStats().containsKey("topProjects"));
                assertTrue(rankingRes.supportingStats().containsKey("topDevelopers"));

                AnalyticsResult distRes = results.stream().filter(r -> r.type() == AnalyticsType.DISTRIBUTION)
                                .findFirst().orElse(null);
                assertNotNull(distRes);
                assertTrue(distRes.supportingStats().containsKey("bedroomDistribution"));
                assertTrue(distRes.supportingStats().containsKey("propertyTypeDistribution"));
        }
}
