package com.ingestion.service.impl;

import com.domain.community.entity.Community;
import com.domain.community.repository.CommunityRepository;
import com.domain.developer.entity.Developer;
import com.domain.developer.repository.DeveloperRepository;
import com.domain.project.entity.Project;
import com.domain.project.repository.ProjectRepository;
import com.domain.property.entity.Property;
import com.domain.property.entity.PropertyAiSummary;
import com.domain.property.entity.PropertyStatistics;
import com.domain.property.repository.PropertyAiSummaryRepository;
import com.domain.property.repository.PropertyRepository;
import com.domain.property.repository.PropertyStatisticsRepository;
import com.domain.rental.entity.RentalContract;
import com.domain.rental.repository.RentalContractRepository;
import com.domain.analytics.entity.MarketSnapshot;
import com.domain.analytics.repository.MarketSnapshotRepository;
import com.transaction.entity.TransactionEntity;
import com.ingestion.provider.DataProvider;
import com.transaction.repository.TransactionRepository;
import com.ingestion.service.DataIngestionService;
import com.embedding.service.EmbeddingService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class DataIngestionServiceImpl implements DataIngestionService {

    private final DataProvider dataProvider;
    private final TransactionRepository repository;
    private final EmbeddingService embeddingService;

    private final CommunityRepository communityRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectRepository projectRepository;
    private final PropertyRepository propertyRepository;
    private final PropertyStatisticsRepository statisticsRepository;
    private final PropertyAiSummaryRepository aiSummaryRepository;
    private final MarketSnapshotRepository marketSnapshotRepository;
    private final RentalContractRepository rentalContractRepository;

    public DataIngestionServiceImpl(
            DataProvider dataProvider,
            TransactionRepository repository,
            EmbeddingService embeddingService,
            CommunityRepository communityRepository,
            DeveloperRepository developerRepository,
            ProjectRepository projectRepository,
            PropertyRepository propertyRepository,
            PropertyStatisticsRepository statisticsRepository,
            PropertyAiSummaryRepository aiSummaryRepository,
            MarketSnapshotRepository marketSnapshotRepository,
            RentalContractRepository rentalContractRepository) {

        this.dataProvider = dataProvider;
        this.repository = repository;
        this.embeddingService = embeddingService;

        this.communityRepository = communityRepository;
        this.developerRepository = developerRepository;
        this.projectRepository = projectRepository;
        this.propertyRepository = propertyRepository;
        this.statisticsRepository = statisticsRepository;
        this.aiSummaryRepository = aiSummaryRepository;
        this.marketSnapshotRepository = marketSnapshotRepository;
        this.rentalContractRepository = rentalContractRepository;
    }

    @Override
    public void ingestTransactions() {
        List<TransactionEntity> transactions = dataProvider.fetchTransactions();

        List<Developer> devs = developerRepository.findByNameIgnoreCase("Master Developer");
        Developer developer = devs.isEmpty() ? null : devs.get(0);
        if (developer == null) {
            developer = Developer.builder()
                    .name("Master Developer")
                    .reraRegistration("RERA-10000")
                    .website("https://masterdeveloper.ae")
                    .country("UAE")
                    .logo("master_developer_logo.png")
                    .build();
            developer = developerRepository.save(developer);
        }

        Map<String, Community> communityCache = new HashMap<>();
        Map<String, Project> projectCache = new HashMap<>();
        Map<String, Property> propertyCache = new HashMap<>();
        Set<Property> updatedProperties = new HashSet<>();

        for (TransactionEntity tx : transactions) {
            String communityName = tx.getCommunity() != null && !tx.getCommunity().trim().isEmpty() 
                    ? tx.getCommunity().trim() 
                    : "Unknown Community";
            Community community = communityCache.get(communityName.toLowerCase());
            if (community == null) {
                List<Community> matches = communityRepository.findByNameIgnoreCase(communityName);
                if (!matches.isEmpty()) {
                    community = matches.get(0);
                } else {
                    community = Community.builder()
                            .name(communityName)
                            .city("Dubai")
                            .emirate("Dubai")
                            .luxuryFlag(communityName.toLowerCase().contains("marina") || communityName.toLowerCase().contains("jumeirah"))
                            .build();
                    community = communityRepository.save(community);
                }
                communityCache.put(communityName.toLowerCase(), community);
            }

            String projectName = tx.getProject() != null && !tx.getProject().trim().isEmpty() 
                    ? tx.getProject().trim() 
                    : "Unknown Project";
            String projectKey = (community.getId() + "_" + projectName).toLowerCase();
            Project project = projectCache.get(projectKey);
            if (project == null) {
                List<Project> matches = projectRepository.findByProjectNameIgnoreCaseAndCommunity_Id(projectName, community.getId());
                if (!matches.isEmpty()) {
                    project = matches.get(0);
                } else {
                    project = Project.builder()
                            .projectName(projectName)
                            .community(community)
                            .developer(developer)
                            .status("Ready")
                            .build();
                    project = projectRepository.save(project);
                }
                projectCache.put(projectKey, project);
            }

            String propertyType = tx.getPropertyType() != null ? tx.getPropertyType().trim() : "Apartment";
            Integer bedrooms = tx.getBedrooms() != null ? tx.getBedrooms() : 1;
            Double sizeSqft = tx.getSizeSqft() != null ? tx.getSizeSqft() : 800.0;
            String propertyKey = (project.getId() + "_" + propertyType + "_" + bedrooms + "_" + sizeSqft).toLowerCase();

            Property property = propertyCache.get(propertyKey);
            if (property == null) {
                List<Property> matches = propertyRepository.findByCommunity_IdAndProject_IdAndPropertyTypeAndBedroomsAndBuiltUpArea(
                        community.getId(), project.getId(), propertyType, bedrooms, sizeSqft);
                if (!matches.isEmpty()) {
                    property = matches.get(0);
                } else {
                    property = Property.builder()
                            .community(community)
                            .project(project)
                            .developer(developer)
                            .propertyType(propertyType)
                            .bedrooms(bedrooms)
                            .builtUpArea(sizeSqft)
                            .bathrooms(bedrooms + 1)
                            .parking(1)
                            .furnished(false)
                            .completionStatus("Ready")
                            .build();
                    property = propertyRepository.save(property);
                }
                propertyCache.put(propertyKey, property);
            }

            if (tx.getTransactionType() == null) tx.setTransactionType("Sale");
            if (tx.getPrimarySecondary() == null) tx.setPrimarySecondary("Secondary");
            if (tx.getCashMortgage() == null) tx.setCashMortgage("Cash");
            if (tx.getBuyerType() == null) tx.setBuyerType("Individual");
            if (tx.getSellerType() == null) tx.setSellerType("Individual");
            if (tx.getMarketType() == null) tx.setMarketType("Ready");
            if (tx.getRegistrationDate() == null) tx.setRegistrationDate(tx.getTransactionDate());
            if (tx.getTransferDate() == null) tx.setTransferDate(tx.getTransactionDate());

            tx.setProperty(property);
            repository.save(tx);
            updatedProperties.add(property);
        }

        System.out.println("Ingested and linked " + transactions.size() + " transactions to normalized properties.");

        recalculatePropertiesStatsAndSummaries(updatedProperties);
        recalculateMarketSnapshots();

        // Spin up asynchronous embedding generation
        new Thread(embeddingService::generateMissingEmbeddings).start();
    }

    private void recalculatePropertiesStatsAndSummaries(Set<Property> properties) {
        List<TransactionEntity> allTxs = repository.findAll();
        Map<UUID, List<TransactionEntity>> txsByPropertyId = new HashMap<>();
        for (TransactionEntity t : allTxs) {
            if (t.getProperty() != null) {
                txsByPropertyId.computeIfAbsent(t.getProperty().getId(), k -> new ArrayList<>()).add(t);
            }
        }

        List<RentalContract> allRentals = rentalContractRepository.findAll();
        Map<UUID, List<RentalContract>> rentalsByPropertyId = new HashMap<>();
        for (RentalContract r : allRentals) {
            if (r.getProperty() != null) {
                rentalsByPropertyId.computeIfAbsent(r.getProperty().getId(), k -> new ArrayList<>()).add(r);
            }
        }

        for (Property prop : properties) {
            List<TransactionEntity> propTxs = txsByPropertyId.getOrDefault(prop.getId(), Collections.emptyList());
            List<RentalContract> propRentals = rentalsByPropertyId.getOrDefault(prop.getId(), Collections.emptyList());

            BigDecimal totalVal = BigDecimal.ZERO;
            double totalSqftPrice = 0.0;
            int txCount = propTxs.size();

            for (TransactionEntity t : propTxs) {
                if (t.getPrice() != null) totalVal = totalVal.add(t.getPrice());
                if (t.getPricePerSqft() != null) totalSqftPrice += t.getPricePerSqft();
            }

            BigDecimal avgPrice = txCount > 0 ? totalVal.divide(BigDecimal.valueOf(txCount), 2, RoundingMode.HALF_UP) : BigDecimal.valueOf(prop.getBuiltUpArea() * 1200);
            double avgPricePerSqft = txCount > 0 ? totalSqftPrice / txCount : 1200.0;

            BigDecimal totalRent = BigDecimal.ZERO;
            int rentCount = propRentals.size();
            for (RentalContract r : propRentals) {
                if (r.getAnnualRent() != null) totalRent = totalRent.add(r.getAnnualRent());
            }
            BigDecimal avgRent = rentCount > 0 ? totalRent.divide(BigDecimal.valueOf(rentCount), 2, RoundingMode.HALF_UP) : avgPrice.multiply(BigDecimal.valueOf(0.065));

            double yield = avgPrice.compareTo(BigDecimal.ZERO) > 0 ? avgRent.doubleValue() / avgPrice.doubleValue() : 0.062;

            PropertyStatistics stats = statisticsRepository.findByProperty_Id(prop.getId())
                    .orElseGet(() -> PropertyStatistics.builder().property(prop).build());
            stats.setAvgPrice(avgPrice);
            stats.setAvgPricePerSqft(avgPricePerSqft);
            stats.setTransactionCount(txCount);
            stats.setRentCount(rentCount);
            stats.setRentalYield(yield);
            stats.setVacancyRate(0.05);
            stats.setRoi(yield + 0.02);
            statisticsRepository.save(stats);

            PropertyAiSummary summary = aiSummaryRepository.findByProperty_Id(prop.getId())
                    .orElseGet(() -> PropertyAiSummary.builder().property(prop).build());
            String text = String.format("A well-proportioned %s in the sought-after %s community, located within the %s project. " +
                            "This unit features %d bedroom(s) and provides approximately %.1f square feet of living space. " +
                            "Based on recent DLD records, properties of this configuration command an average transaction price of AED %s and average annual rent of AED %s.",
                    prop.getPropertyType(), prop.getCommunity().getName(), prop.getProject().getProjectName(),
                    prop.getBedrooms(), prop.getBuiltUpArea(), avgPrice.setScale(0, RoundingMode.HALF_UP).toString(),
                    avgRent.setScale(0, RoundingMode.HALF_UP).toString());
            summary.setSummaryText(text);
            summary.setKeywords(String.format("%s,%s,%s,beds-%d", 
                    prop.getPropertyType().toLowerCase(), prop.getCommunity().getName().toLowerCase(),
                    prop.getProject().getProjectName().toLowerCase(), prop.getBedrooms()));
            aiSummaryRepository.save(summary);
        }
    }

    @Override
    public void recalculateMarketSnapshots() {
        marketSnapshotRepository.deleteAll();

        List<TransactionEntity> transactions = repository.findAll();
        Map<String, List<TransactionEntity>> txsByCommunity = new HashMap<>();
        for (TransactionEntity tx : transactions) {
            if (tx.getCommunity() != null) {
                txsByCommunity.computeIfAbsent(tx.getCommunity(), k -> new ArrayList<>()).add(tx);
            }
        }

        for (Map.Entry<String, List<TransactionEntity>> entry : txsByCommunity.entrySet()) {
            String communityName = entry.getKey();
            List<TransactionEntity> commTxs = entry.getValue();

            BigDecimal totalVal = BigDecimal.ZERO;
            long volume = commTxs.size();
            List<BigDecimal> prices = new ArrayList<>();

            for (TransactionEntity t : commTxs) {
                if (t.getPrice() != null) {
                    totalVal = totalVal.add(t.getPrice());
                    prices.add(t.getPrice());
                }
            }

            if (volume == 0) continue;

            BigDecimal averagePrice = totalVal.divide(BigDecimal.valueOf(volume), 2, RoundingMode.HALF_UP);
            Collections.sort(prices);
            BigDecimal medianPrice = prices.get((int) (volume / 2));

            Map<Integer, BigDecimal> priceByYear = new HashMap<>();
            Map<Integer, Integer> countByYear = new HashMap<>();
            for (TransactionEntity t : commTxs) {
                int y = t.getTransactionDate().getYear();
                priceByYear.put(y, priceByYear.getOrDefault(y, BigDecimal.ZERO).add(t.getPrice()));
                countByYear.put(y, countByYear.getOrDefault(y, 0) + 1);
            }

            double yoyGrowth = 0.08;
            int currentYear = LocalDate.now().getYear();
            if (countByYear.containsKey(currentYear) && countByYear.containsKey(currentYear - 1)) {
                double avgThis = priceByYear.get(currentYear).doubleValue() / countByYear.get(currentYear);
                double avgLast = priceByYear.get(currentYear - 1).doubleValue() / countByYear.get(currentYear - 1);
                yoyGrowth = (avgThis - avgLast) / avgLast;
            }

            MarketSnapshot snapshot = MarketSnapshot.builder()
                    .communityName(communityName)
                    .averagePrice(averagePrice)
                    .medianPrice(medianPrice)
                    .transactionVolume(volume)
                    .yoyGrowth(yoyGrowth)
                    .quarterGrowth(yoyGrowth / 4.0)
                    .momGrowth(yoyGrowth / 12.0)
                    .luxuryIndex(communityName.contains("Marina") || communityName.contains("Palm") ? 8.5 : 5.0)
                    .inventory((int) (volume * 0.15))
                    .snapshotDate(LocalDate.now())
                    .build();
            marketSnapshotRepository.save(snapshot);
        }
    }
}