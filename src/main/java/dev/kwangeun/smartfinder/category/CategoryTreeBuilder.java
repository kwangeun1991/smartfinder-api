package dev.kwangeun.smartfinder.category;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * DB 의 평평한 카테고리 목록을 트리로 조립한다. 캐시를 거치지 않는 원본 생성기다.
 */
@Component
public class CategoryTreeBuilder {

    private final CategoryRepository categoryRepository;

    public CategoryTreeBuilder(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public CategoryTree build(String siteCode) {
        List<Category> categories = categoryRepository.findBySiteCodeOrderBySortOrderAscIdAsc(siteCode);

        Map<Long, List<Category>> childrenByParent = new HashMap<>();
        for (Category category : categories) {
            childrenByParent.computeIfAbsent(category.getParentId(), key -> new ArrayList<>()).add(category);
        }

        Map<Long, Set<Long>> subtreeIds = new HashMap<>();
        List<CategoryNode> roots = childrenByParent.getOrDefault(null, List.of()).stream()
                .sorted(Comparator.comparingInt(Category::getSortOrder).thenComparing(Category::getId))
                .map(root -> toNode(root, 1, childrenByParent, subtreeIds))
                .toList();

        return new CategoryTree(siteCode, roots, subtreeIds);
    }

    private CategoryNode toNode(Category category, int depth,
                                Map<Long, List<Category>> childrenByParent,
                                Map<Long, Set<Long>> subtreeIds) {
        List<CategoryNode> children = childrenByParent.getOrDefault(category.getId(), List.of()).stream()
                .sorted(Comparator.comparingInt(Category::getSortOrder).thenComparing(Category::getId))
                .map(child -> toNode(child, depth + 1, childrenByParent, subtreeIds))
                .toList();

        // 자식의 하위 id 는 재귀 호출에서 이미 계산되어 있으므로 합치기만 한다.
        Set<Long> ids = new LinkedHashSet<>();
        ids.add(category.getId());
        for (CategoryNode child : children) {
            ids.addAll(subtreeIds.get(child.id()));
        }
        subtreeIds.put(category.getId(), ids);

        return new CategoryNode(category.getId(), category.getName(), depth, children);
    }
}
