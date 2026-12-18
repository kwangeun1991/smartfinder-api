package dev.kwangeun.smartfinder.product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    /** V1 탐색: 선택한 카테고리에 직접 연결된 상품만 진열 순서대로 조회한다. */
    Page<Product> findBySiteCodeAndCategoryIdAndActiveTrueOrderByDisplayOrderAsc(
            String siteCode, Long categoryId, Pageable pageable);
}
