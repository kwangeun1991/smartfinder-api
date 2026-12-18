package dev.kwangeun.smartfinder.category;

import dev.kwangeun.smartfinder.config.CacheNames;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * 탐색 화면이 쓰는 카테고리 트리 조회. 캐시에 없을 때만 DB 에서 조립한다.
 */
@Service
public class CategoryTreeService {

    private final CategoryTreeBuilder treeBuilder;

    public CategoryTreeService(CategoryTreeBuilder treeBuilder) {
        this.treeBuilder = treeBuilder;
    }

    @Cacheable(cacheNames = CacheNames.CATEGORY_TREE, key = "#siteCode", sync = true)
    public CategoryTree getTree(String siteCode) {
        return treeBuilder.build(siteCode);
    }
}
