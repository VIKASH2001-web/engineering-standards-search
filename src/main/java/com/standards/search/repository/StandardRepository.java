package com.standards.search.repository;

import com.standards.search.model.Standard;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface StandardRepository extends JpaRepository<Standard, Long> {

    // Full-text keyword search across title, description, keywords fields
    @Query("SELECT s FROM Standard s WHERE " +
           "(:keyword IS NULL OR " +
           "  LOWER(s.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "  LOWER(s.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "  LOWER(s.keywords) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:category IS NULL OR LOWER(s.category) = LOWER(:category)) AND " +
           "(:organization IS NULL OR LOWER(s.organization) = LOWER(:organization)) AND " +
           "(:status IS NULL OR LOWER(s.status) = LOWER(:status)) AND " +
           "(:fromDate IS NULL OR s.publishedDate >= :fromDate) AND " +
           "(:toDate IS NULL OR s.publishedDate <= :toDate)")
    Page<Standard> searchStandards(
        @Param("keyword") String keyword,
        @Param("category") String category,
        @Param("organization") String organization,
        @Param("status") String status,
        @Param("fromDate") LocalDate fromDate,
        @Param("toDate") LocalDate toDate,
        Pageable pageable
    );

    // Fetch all distinct categories for filter UI
    @Query("SELECT DISTINCT s.category FROM Standard s ORDER BY s.category")
    List<String> findAllCategories();

    // Fetch all distinct organizations
    @Query("SELECT DISTINCT s.organization FROM Standard s WHERE s.organization IS NOT NULL ORDER BY s.organization")
    List<String> findAllOrganizations();

    // Count by status
    @Query("SELECT s.status, COUNT(s) FROM Standard s GROUP BY s.status")
    List<Object[]> countByStatus();
}
