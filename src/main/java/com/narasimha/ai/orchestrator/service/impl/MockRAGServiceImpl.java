package com.narasimha.ai.orchestrator.service.impl;

import com.narasimha.ai.orchestrator.service.MockRAGService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Implementation of MockRAGService with static real estate document data.
 */
@Service
public class MockRAGServiceImpl implements MockRAGService {

    private static final Map<String, String> DOCUMENTS = Map.of(
            "ejari", "Ejari registration in Dubai is mandatory for all lease agreements. It costs approximately AED 220. The landlord is legally responsible for registering the tenancy contract, though the tenant often covers it or completes it. Required documents: Passport, Visa copy, Emirates ID, original tenancy contract, and a copy of the landlord's title deed. You can register via the Ejari online portal or approved typing centers.",
            "oqood", "Oqood is a system managed by the Dubai Land Department (DLD) to register off-plan sales contracts between developers and buyers. The registration fee is 4% of the purchase price. Oqood serves as a safeguard for property investors, certifying that the unit exists in the official registry and preventing developers from selling a single property to multiple buyers.",
            "dld", "The Dubai Land Department (DLD) oversees all real estate transactions. DLD transfer fee is 4% of the property value, split equally (2% each) between buyer and seller, though contracts can specify otherwise. A registration trustee fee of AED 2000 to AED 4000 is also payable depending on property value. Property ownership is validated using DLD-issued title deeds.",
            "mortgage", "Dubai mortgages for expats require a minimum down payment of 20% for properties valued under AED 5 million. For UAE nationals, the down payment starts at 15%. For properties above AED 5 million, the down payment increases to 30% for expats and 25% for nationals. Maximum mortgage loan term is 25 years or up to retirement age (typically 65 for expats). Interest rates vary from 4.0% to 6.5% depending on fixed or variable choices.",
            "legal", "Rental disputes in Dubai are referred to the Rental Dispute Center (RDC). A landlord cannot evict a tenant without giving at least 12 months' written notice via notary public or registered mail. Any rent increase must follow the DLD Rental Index Calculator which restricts increases based on the current average market rate for similar units."
    );

    @Override
    public List<String> retrieveContext(String query) {
        List<String> matched = new ArrayList<>();
        String normalized = query.toLowerCase();

        for (Map.Entry<String, String> entry : DOCUMENTS.entrySet()) {
            if (normalized.contains(entry.getKey())) {
                matched.add(entry.getValue());
            }
        }

        // If no keyword match, supply a generic fallback real estate guideline context
        if (matched.isEmpty()) {
            matched.add("General Dubai Real Estate Regulations: All transactions are regulated by the Real Estate Regulatory Agency (RERA), which is the regulatory arm of the Dubai Land Department (DLD). RERA oversees broker licenses, developer escrow accounts, and tenancy rules.");
        }

        return matched;
    }
}
