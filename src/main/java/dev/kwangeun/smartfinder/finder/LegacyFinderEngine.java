package dev.kwangeun.smartfinder.finder;

import dev.kwangeun.smartfinder.product.Product;
import dev.kwangeun.smartfinder.product.ProductRepository;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * V1 탐색. 리뉴얼 전 동작을 그대로 유지해, V2 를 아직 열지 않은 사업군의 화면이 바뀌지 않게 한다.
 */
@Component
public class LegacyFinderEngine implements FinderEngine {

    private final ProductRepository productRepository;

    public LegacyFinderEngine(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public FinderVersion version() {
        return FinderVersion.V1;
    }

    @Override
    @Transactional(readOnly = true)
    public FinderResult search(FinderQuery query) {
        if (query.categoryId() == null) {
            throw new IllegalArgumentException("V1 탐색은 카테고리를 선택해야 합니다.");
        }
        Page<Product> page = productRepository.findBySiteCodeAndCategoryIdAndActiveTrueOrderByDisplayOrderAsc(
                query.siteCode(), query.categoryId(), PageRequest.of(query.page(), query.size()));

        return new FinderResult(FinderVersion.V1,
                page.getContent().stream().map(FinderResult.Item::from).toList(),
                page.getTotalElements(), query.page(), query.size(), Map.of());
    }
}
