package dev.kwangeun.smartfinder.finder;

public enum FinderVersion {
    /** 기존 방식: 카테고리 하나에 직접 연결된 상품을 진열 순서로 나열 */
    V1,
    /** 리뉴얼: 하위 카테고리 포함, 유형·선생님·검색어 복합 필터와 유형별 건수 제공 */
    V2
}
