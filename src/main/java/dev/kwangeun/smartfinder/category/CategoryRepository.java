package dev.kwangeun.smartfinder.category;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findBySiteCodeOrderBySortOrderAscIdAsc(String siteCode);

    @Query("select distinct c.siteCode from Category c")
    List<String> findAllSiteCodes();
}
