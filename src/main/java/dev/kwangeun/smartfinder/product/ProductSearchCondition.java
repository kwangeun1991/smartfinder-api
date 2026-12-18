package dev.kwangeun.smartfinder.product;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.data.jpa.domain.Specification;

/**
 * V2 탐색 조건. 목록 조회와 유형별 건수 집계가 같은 조건을 쓰도록 한곳에서 만든다.
 *
 * @param categoryIds null 이면 카테고리 조건 없음 (사업군 전체)
 * @param types       비어 있으면 유형 조건 없음
 */
public record ProductSearchCondition(
        String siteCode,
        Set<Long> categoryIds,
        Set<ProductType> types,
        String teacher,
        String keyword
) {

    private static final char LIKE_ESCAPE = '\\';

    /** 유형별 건수는 "유형 버튼을 눌렀을 때 몇 건이 나오는지"를 보여 줘야 하므로 유형 조건만 뺀다. */
    public ProductSearchCondition withoutTypes() {
        return new ProductSearchCondition(siteCode, categoryIds, Set.of(), teacher, keyword);
    }

    public Specification<Product> toSpecification() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("siteCode"), siteCode));
            predicates.add(cb.isTrue(root.get("active")));
            // 패키지 구성 전용 강의는 단독 결제가 안 되므로 탐색 결과에 넣지 않는다.
            predicates.add(cb.isFalse(root.get("packageComponentOnly")));

            if (categoryIds != null) {
                predicates.add(root.get("categoryId").in(categoryIds));
            }
            if (types != null && !types.isEmpty()) {
                predicates.add(root.get("type").in(types));
            }
            if (teacher != null) {
                predicates.add(cb.equal(root.get("teacherName"), teacher));
            }
            if (keyword != null) {
                String pattern = "%" + escapeLike(keyword.toLowerCase(Locale.ROOT)) + "%";
                predicates.add(cb.like(cb.lower(root.get("name")), pattern, LIKE_ESCAPE));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    /** 검색어의 %, _ 가 와일드카드로 해석되면 "100%" 검색이 모든 상품을 돌려준다. */
    static String escapeLike(String value) {
        return value
                .replace(String.valueOf(LIKE_ESCAPE), "" + LIKE_ESCAPE + LIKE_ESCAPE)
                .replace("%", LIKE_ESCAPE + "%")
                .replace("_", LIKE_ESCAPE + "_");
    }
}
