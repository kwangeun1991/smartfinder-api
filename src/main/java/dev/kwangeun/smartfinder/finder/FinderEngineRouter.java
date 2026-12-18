package dev.kwangeun.smartfinder.finder;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * 사업군 설정을 보고 V1/V2 엔진 중 하나로 요청을 넘긴다. 컨트롤러는 버전을 알 필요가 없다.
 */
@Service
public class FinderEngineRouter {

    private final FinderConfigService configService;
    private final Map<FinderVersion, FinderEngine> engines = new EnumMap<>(FinderVersion.class);

    public FinderEngineRouter(FinderConfigService configService, List<FinderEngine> engines) {
        this.configService = configService;
        for (FinderEngine engine : engines) {
            FinderEngine duplicated = this.engines.put(engine.version(), engine);
            if (duplicated != null) {
                throw new IllegalStateException("같은 버전의 탐색 엔진이 둘 이상입니다: " + engine.version());
            }
        }
        // 엔진이 빠진 버전이 설정되면 런타임에 NPE 가 나므로 기동 시점에 막는다.
        for (FinderVersion version : FinderVersion.values()) {
            if (!this.engines.containsKey(version)) {
                throw new IllegalStateException("탐색 엔진이 없습니다: " + version);
            }
        }
    }

    public FinderResult search(FinderQuery query) {
        FinderVersion version = configService.versionOf(query.siteCode());
        return engines.get(version).search(query);
    }
}
