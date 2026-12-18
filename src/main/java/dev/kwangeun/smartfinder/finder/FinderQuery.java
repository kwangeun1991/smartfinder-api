package dev.kwangeun.smartfinder.finder;

import dev.kwangeun.smartfinder.product.ProductType;
import java.util.Set;

/**
 * @param categoryId null 이면 사업군 전체
 * @param types      비어 있으면 모든 유형
 */
public record FinderQuery(
        String siteCode,
        Long categoryId,
        Set<ProductType> types,
        String teacher,
        String keyword,
        int page,
        int size
) {
    public FinderQuery {
        types = types == null ? Set.of() : Set.copyOf(types);
        teacher = blankToNull(teacher);
        keyword = blankToNull(keyword);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
