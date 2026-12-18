package dev.kwangeun.smartfinder.category;

/** 사업군의 카테고리 구성이 바뀌었음을 알린다. 커밋 이후 캐시 워밍업의 신호로 쓴다. */
public record CategoryChangedEvent(String siteCode) {
}
