package dev.kwangeun.smartfinder.config;

public final class CacheNames {

    /** 사업군별 카테고리 트리. 카테고리 변경 커밋 후 워밍업으로 갱신한다. */
    public static final String CATEGORY_TREE = "categoryTree";

    /** 사업군별 탐색 엔진 버전(V1/V2). 설정 변경 시 즉시 제거한다. */
    public static final String FINDER_VERSION = "finderVersion";

    private CacheNames() {
    }
}
