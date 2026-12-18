package dev.kwangeun.smartfinder.finder;

import dev.kwangeun.smartfinder.config.CacheNames;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 사업군별 V1/V2 전환 설정.
 *
 * <p>리뉴얼을 모든 사업군에 한 번에 열면 문제가 생겼을 때 전체를 되돌려야 한다.
 * 설정 행 하나로 사업군마다 따로 열고(V2), 문제가 있으면 배포 없이 V1 으로 되돌린다.
 */
@Service
public class FinderConfigService {

    private final FinderConfigRepository configRepository;

    public FinderConfigService(FinderConfigRepository configRepository) {
        this.configRepository = configRepository;
    }

    /** 탐색 요청마다 호출되므로 캐시한다. 설정이 없으면 기존 화면을 유지하도록 V1 을 돌려준다. */
    @Cacheable(cacheNames = CacheNames.FINDER_VERSION, key = "#siteCode")
    @Transactional(readOnly = true)
    public FinderVersion versionOf(String siteCode) {
        return configRepository.findById(siteCode)
                .map(FinderConfig::getVersion)
                .orElse(FinderVersion.V1);
    }

    @CacheEvict(cacheNames = CacheNames.FINDER_VERSION, key = "#siteCode")
    @Transactional
    public FinderConfig changeVersion(String siteCode, FinderVersion version) {
        FinderConfig config = configRepository.findById(siteCode)
                .orElseGet(() -> configRepository.save(new FinderConfig(siteCode, version)));
        config.changeVersion(version);
        return config;
    }
}
