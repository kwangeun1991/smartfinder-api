package dev.kwangeun.smartfinder.finder;

/**
 * 탐색 엔진. 버전마다 구현을 따로 두고 {@link FinderEngineRouter} 가 사업군 설정에 맞는 구현을 고른다.
 */
public interface FinderEngine {

    FinderVersion version();

    FinderResult search(FinderQuery query);
}
