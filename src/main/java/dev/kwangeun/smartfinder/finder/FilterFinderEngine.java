package dev.kwangeun.smartfinder.finder;

import dev.kwangeun.smartfinder.category.CategoryTreeService;
import dev.kwangeun.smartfinder.common.NotFoundException;
import dev.kwangeun.smartfinder.product.Product;
import dev.kwangeun.smartfinder.product.ProductFacetRepository;
import dev.kwangeun.smartfinder.product.ProductRepository;
import dev.kwangeun.smartfinder.product.ProductSearchCondition;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * V2 탐색. 상위 카테고리를 고르면 하위 카테고리 상품까지 포함하고, 유형별 건수를 함께 돌려준다.
 */
@Component
public class FilterFinderEngine implements FinderEngine {

    /** 진열 순서가 같은 상품끼리 페이지를 넘길 때 순서가 바뀌지 않도록 id 를 보조 정렬로 둔다. */
    private static final Sort DISPLAY_SORT = Sort.by("displayOrder").ascending().and(Sort.by("id").ascending());

    private final ProductRepository productRepository;
    private final ProductFacetRepository facetRepository;
    private final CategoryTreeService categoryTreeService;

    public FilterFinderEngine(ProductRepository productRepository, ProductFacetRepository facetRepository,
                              CategoryTreeService categoryTreeService) {
        this.productRepository = productRepository;
        this.facetRepository = facetRepository;
        this.categoryTreeService = categoryTreeService;
    }

    @Override
    public FinderVersion version() {
        return FinderVersion.V2;
    }

    @Override
    @Transactional(readOnly = true)
    public FinderResult search(FinderQuery query) {
        ProductSearchCondition condition = new ProductSearchCondition(
                query.siteCode(), resolveCategoryIds(query), query.types(), query.teacher(), query.keyword());

        Page<Product> page = productRepository.findAll(condition.toSpecification(),
                PageRequest.of(query.page(), query.size(), DISPLAY_SORT));

        return new FinderResult(FinderVersion.V2,
                page.getContent().stream().map(FinderResult.Item::from).toList(),
                page.getTotalElements(), query.page(), query.size(),
                facetRepository.countByType(condition.withoutTypes()));
    }

    /** 하위 카테고리 id 는 캐시된 트리에서 꺼내므로 재귀 쿼리가 없다. */
    private Set<Long> resolveCategoryIds(FinderQuery query) {
        if (query.categoryId() == null) {
            return null;
        }
        return categoryTreeService.getTree(query.siteCode())
                .subtreeOf(query.categoryId())
                .orElseThrow(() -> new NotFoundException("카테고리가 없습니다: " + query.categoryId()));
    }
}
