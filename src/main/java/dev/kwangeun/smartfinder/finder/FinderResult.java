package dev.kwangeun.smartfinder.finder;

import dev.kwangeun.smartfinder.product.Product;
import dev.kwangeun.smartfinder.product.ProductType;
import java.util.List;
import java.util.Map;

/**
 * @param typeCounts 유형 필터를 뺀 나머지 조건 기준의 유형별 상품 수. 필터 버튼 옆 건수 표시에 쓴다. V1 은 비어 있다.
 */
public record FinderResult(
        FinderVersion version,
        List<Item> items,
        long totalCount,
        int page,
        int size,
        Map<ProductType, Long> typeCounts
) {

    public record Item(Long id, String name, ProductType type, String typeLabel, String teacherName, int price) {

        public static Item from(Product product) {
            return new Item(product.getId(), product.getName(), product.getType(), product.getType().label(),
                    product.getTeacherName(), product.getPrice());
        }
    }
}
