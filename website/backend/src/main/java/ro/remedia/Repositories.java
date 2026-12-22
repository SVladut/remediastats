package ro.remedia;

import java.time.LocalDate;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;

interface Categories extends JpaRepository<CategoryEntity,String> {
    List<CategoryEntity> findAllByOrderByDisplayOrderAscIdAsc();
}
interface Images extends JpaRepository<ImageEntity,String> {}
interface Articles extends JpaRepository<ArticleEntity,String> {
    @EntityGraph(attributePaths="categories")
    List<ArticleEntity> findAllByOrderByArticleDateDescIdDesc();
    @EntityGraph(attributePaths="categories")
    List<ArticleEntity> findByStatusOrderByArticleDateDescIdDesc(String status);
    @EntityGraph(attributePaths="categories")
    Optional<ArticleEntity> findBySlugAndStatus(String slug, String status);
    boolean existsByImageIdAndStatus(String imageId, String status);
    boolean existsBySlugAndIdNot(String slug, String id);
}
interface Imports extends JpaRepository<ImportEntity,String> {}
interface Contacts extends JpaRepository<ContactEntity,Long> {
    List<ContactEntity> findAllByOrderByReceivedAtDescIdDesc(Pageable pageable);
}

interface Analytics extends JpaRepository<AnalyticsEntity,Long> {
    interface CountRow {
        long getAccesses();
        long getVisitors();
        long getClicks();
        long getCallers();
    }
    interface DailyRow extends CountRow { LocalDate getDay(); }
    interface PharmacyRow extends CountRow { String getPharmacy(); }

    String COUNTS = """
        COALESCE(SUM(CASE WHEN e.event_type = 'view' THEN 1 ELSE 0 END), 0) AS accesses,
        COUNT(DISTINCT CASE WHEN e.event_type = 'view' THEN e.visitor END) AS visitors,
        COALESCE(SUM(CASE WHEN e.event_type = 'call' THEN 1 ELSE 0 END), 0) AS clicks,
        COUNT(DISTINCT CASE WHEN e.event_type = 'call' THEN e.visitor END) AS callers
        """;
    String PERIOD = " FROM analytics_events e WHERE e.event_day BETWEEN :from AND :to ";
    @Query(value="SELECT " + COUNTS + PERIOD, nativeQuery=true)
    CountRow total(@Param("from") LocalDate from,@Param("to") LocalDate to);
    @Query(value="SELECT e.event_day AS day, " + COUNTS + PERIOD + " GROUP BY e.event_day", nativeQuery=true)
    List<DailyRow> daily(@Param("from") LocalDate from,@Param("to") LocalDate to);
    @Query(value="SELECT e.pharmacy AS pharmacy, " + COUNTS + PERIOD + " AND e.pharmacy IS NOT NULL GROUP BY e.pharmacy", nativeQuery=true)
    List<PharmacyRow> pharmacies(@Param("from") LocalDate from,@Param("to") LocalDate to);
}
