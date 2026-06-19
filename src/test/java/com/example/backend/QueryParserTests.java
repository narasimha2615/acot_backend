package com.example.backend;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.narasimha.ai.transaction.dto.ParsedQuery;
import com.narasimha.ai.transaction.search.GeminiProvider;
import com.narasimha.ai.transaction.search.impl.QueryParserImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

class QueryParserTests {

    private GeminiProvider geminiProvider;
    private ObjectMapper objectMapper;
    private QueryParserImpl queryParser;

    @BeforeEach
    void setUp() {
        geminiProvider = Mockito.mock(GeminiProvider.class);
        objectMapper = new ObjectMapper();
        queryParser = new QueryParserImpl(geminiProvider, objectMapper);
    }

    @Test
    void testParsePropertySearch() {
        String mockGeminiResponse = """
                ```json
                {
                  "intent": "PROPERTY_SEARCH",
                  "propertyType": "APARTMENT",
                  "transactionType": "BUY",
                  "location": "Downtown Dubai",
                  "community": null,
                  "subCommunity": null,
                  "developer": null,
                  "project": null,
                  "bedrooms": 3,
                  "bathrooms": null,
                  "minPrice": null,
                  "maxPrice": 2000000.0,
                  "currency": "AED",
                  "minArea": null,
                  "maxArea": null,
                  "areaUnit": "sqft",
                  "completionStatus": null,
                  "furnishing": null,
                  "amenities": ["Swimming Pool"],
                  "keywords": [],
                  "confidence": 0.98
                }
                ```
                """;

        when(geminiProvider.generateContent(anyString())).thenReturn(mockGeminiResponse);

        ParsedQuery parsed = queryParser.parse("Show me 3-bedroom apartments in Downtown Dubai under 2 million");

        assertNotNull(parsed);
        assertEquals("PROPERTY_SEARCH", parsed.intent().intent());
        assertEquals("APARTMENT", parsed.intent().propertyType());
        assertEquals("BUY", parsed.intent().transactionType());
        assertEquals("Downtown Dubai", parsed.filters().community());
        assertEquals(3, parsed.filters().bedrooms());
        assertEquals(2000000.0, parsed.filters().maxPrice());
        assertTrue(parsed.filters().amenities().contains("Swimming Pool"));
    }
}
