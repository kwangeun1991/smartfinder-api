package dev.kwangeun.smartfinder.category;

import dev.kwangeun.smartfinder.config.CacheNames;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 카테고리 캐시를 "지우기"가 아니라 "새 값으로 덮어쓰기"로 갱신한다.
 *
 * <p>캐시를 지우기만 하면 다음 요청들이 동시에 DB 에서 트리를 다시 조립한다(캐시 스탬피드).
 * 분류 코드를 일괄 재적재한 직후가 바로 그 순간이라, 변경을 커밋한 뒤 새 트리를 만들어 바로 넣어 둔다.
 */
@Component
public class CategoryCacheWarmer {

    private static final Logger log = LoggerFactory.getLogger(CategoryCacheWarmer.class);

    private final CategoryTreeBuilder treeBuilder;
    private final CategoryRepository categoryRepository;
    private final CacheManager cacheManager;

    public CategoryCacheWarmer(CategoryTreeBuilder treeBuilder, CategoryRepository categoryRepository,
                               CacheManager cacheManager) {
        this.treeBuilder = treeBuilder;
        this.categoryRepository = categoryRepository;
        this.cacheManager = cacheManager;
    }

    /**
     * 커밋 전에 트리를 만들면 아직 반영되지 않은(또는 롤백될) 데이터가 캐시에 들어가므로 AFTER_COMMIT 에서 실행한다.
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onCategoryChanged(CategoryChangedEvent event) {
        warmUp(event.siteCode());
    }

    /** 배포 직후 첫 요청들이 모두 캐시 미스가 나지 않도록 기동 시 전체를 채운다. */
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        int warmed = warmUpAll();
        log.info("카테고리 캐시 워밍업 완료: {}개 사업군", warmed);
    }

    public int warmUpAll() {
        List<String> siteCodes = categoryRepository.findAllSiteCodes();
        siteCodes.forEach(this::warmUp);
        return siteCodes.size();
    }

    public void warmUp(String siteCode) {
        Cache cache = cacheManager.getCache(CacheNames.CATEGORY_TREE);
        if (cache == null) {
            return;
        }
        cache.put(siteCode, treeBuilder.build(siteCode));
    }
}
