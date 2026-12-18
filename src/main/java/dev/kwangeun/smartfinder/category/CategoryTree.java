package dev.kwangeun.smartfinder.category;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * 사업군 하나의 카테고리 트리와, 카테고리별 하위 전체 id 목록.
 *
 * <p>상위 카테고리를 고르면 하위 카테고리 상품까지 보여야 하는데, 요청마다 재귀 쿼리를 돌리면
 * 탐색 화면 트래픽만큼 DB 부하가 생긴다. 트리를 만들 때 하위 id 를 미리 펼쳐 두고 캐시에 함께 담는다.
 *
 * @param subtreeIds 카테고리 id → 자기 자신을 포함한 모든 하위 카테고리 id
 */
public record CategoryTree(String siteCode, List<CategoryNode> roots, Map<Long, Set<Long>> subtreeIds)
        implements Serializable {

    public Optional<Set<Long>> subtreeOf(Long categoryId) {
        return Optional.ofNullable(subtreeIds.get(categoryId));
    }
}
