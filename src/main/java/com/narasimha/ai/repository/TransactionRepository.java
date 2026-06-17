package com.narasimha.ai.repository;

import com.narasimha.ai.entity.TransactionEntity;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRepository
        extends JpaRepository<TransactionEntity, Long> {

    Page<TransactionEntity> findByCommunityContainingIgnoreCase(
            String community,
            Pageable pageable);
    
    @Query("""
    	       SELECT t.community,
    	              COUNT(t)
    	       FROM TransactionEntity t
    	       GROUP BY t.community
    	       ORDER BY COUNT(t) DESC
    	       """)
    	List<Object[]> getTopCommunities();
    	
    	@Query("""
    		       SELECT AVG(t.price)
    		       FROM TransactionEntity t
    		       """)
    		Double getAveragePrice();
    	
    	@Query("""
    		       SELECT t.community,
    		              COUNT(t),
    		              AVG(t.price)
    		       FROM TransactionEntity t
    		       WHERE LOWER(t.community)
    		             = LOWER(:community)
    		       GROUP BY t.community
    		       """)
    		List<Object[]> getCommunityStats(
    		        String community);
    		
    		@Query("""
    			       SELECT COUNT(t),
    			              AVG(t.price),
    			              AVG(t.pricePerSqft)
    			       FROM TransactionEntity t
    			       """)
    			List<Object[]> getMarketTrend();
    		
    		@Query("""
    			       SELECT t.project,
    			              COUNT(t)
    			       FROM TransactionEntity t
    			       GROUP BY t.project
    			       ORDER BY COUNT(t) DESC
    			       """)
    			List<Object[]> getTopProjects();
    			
    			@Query("""
    				       SELECT t.bedrooms,
    				              COUNT(t)
    				       FROM TransactionEntity t
    				       GROUP BY t.bedrooms
    				       ORDER BY t.bedrooms
    				       """)
    				List<Object[]> getBedroomDistribution();
    				
    				@Query(value = """
    					       SELECT EXTRACT(YEAR FROM transaction_date) AS year,
    					              AVG(price) AS averagePrice
    					       FROM transactions
    					       GROUP BY year
    					       ORDER BY year
    					       """, nativeQuery = true)
    					List<Object[]> getYearlyGrowth();
    					
    					@Query(value = """
    						       SELECT EXTRACT(YEAR FROM transaction_date) AS year,
    						              AVG(price_per_sqft)
    						       FROM transactions
    						       GROUP BY year
    						       ORDER BY year
    						       """, nativeQuery = true)
    						List<Object[]> getPriceTrends();
    						
    						@Query("""
    							       SELECT t.community,
    							              AVG(t.price)
    							       FROM TransactionEntity t
    							       GROUP BY t.community
    							       ORDER BY AVG(t.price) DESC
    							       """)
    							List<Object[]> getCommunityGrowth();
}