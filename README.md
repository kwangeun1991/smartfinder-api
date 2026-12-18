# smartfinder-api

사업군(LAW, LABOR 등)별 상품 탐색 API 입니다. 리뉴얼한 탐색(V2)을 사업군마다 따로 열고, 문제가 생기면 배포 없이 되돌릴 수 있습니다.

> 실무에서는 PHP(Laravel) 기반 교육 플랫폼의 상품 탐색 화면 리뉴얼(V2)을 개발하고 사업군별로 단계 오픈했습니다.
> 그때 다룬 문제를 Java + Spring Boot 로 다시 구현한 개인 프로젝트입니다.
> 회사 코드와 데이터는 포함하지 않았고, 테이블 구조와 데이터는 모두 새로 설계한 가상의 것입니다.

**기술**: Java 21, Spring Boot 4.2, Spring Data JPA (Specification, Criteria API), Spring Cache + Redis, MySQL 8.4, H2, Docker, GitHub Actions

## 다룬 문제와 처리

| 문제 | 처리 |
|---|---|
| **리뉴얼을 한 번에 열면 위험** | 사업군별 설정 행(`finder_config`)으로 V1/V2 를 고릅니다. 행이 없으면 V1 이라 기존 화면이 그대로입니다. 문제가 생기면 관리 API 로 V1 으로 되돌리고, 설정 캐시를 바로 지워 다음 요청부터 반영됩니다. (`FinderEngineRouter`, `FinderConfigService`) |
| **버전별 분기가 코드에 흩어짐** | 버전마다 `FinderEngine` 구현을 따로 두고 라우터가 고릅니다(전략 패턴). 엔진이 빠진 버전이 있으면 기동 시점에 실패시킵니다. |
| **상위 카테고리 선택 시 하위 상품까지** | 트리를 만들 때 카테고리별 하위 id 를 미리 펼쳐 캐시에 함께 담습니다. 요청마다 재귀 쿼리를 돌리지 않습니다. (`CategoryTree.subtreeIds`) |
| **캐시 갱신 순간의 DB 몰림** | 카테고리가 바뀌면 캐시를 지우지 않고, 커밋 후(`AFTER_COMMIT`) 새 트리를 만들어 덮어씁니다. 커밋 전에 만들면 롤백될 데이터가 캐시에 들어가므로 순서를 지킵니다. 기동 시에도 전체를 채웁니다. (`CategoryCacheWarmer`) |
| **필터 버튼 옆 유형별 건수** | 목록과 같은 조건에서 유형 조건만 빼고 `GROUP BY type` 한 번으로 셉니다. 목록·건수가 같은 조건 객체를 써서 어긋나지 않습니다. (`ProductSearchCondition`, `ProductFacetRepository`) |
| **팔 수 없는 상품 노출** | 패키지 구성 전용 강의(`packageComponentOnly`)는 단독 결제가 안 되므로 V2 결과에서 뺍니다. |
| **검색어 와일드카드** | `100%` 를 검색하면 모든 상품이 나오지 않도록 LIKE 의 `%`, `_` 를 이스케이프합니다. |

## API

| 메서드 | 경로 | 설명 |
|---|---|---|
| GET | `/api/sites/{site}/finder/products?categoryId&types&teacher&keyword&page&size` | 상품 탐색 (size 최대 100) |
| GET | `/api/sites/{site}/categories` | 카테고리 트리 |
| PUT | `/admin/sites/{site}/finder-config` | V1/V2 전환 `{"version":"V2"}` |
| POST | `/admin/sites/{site}/categories` | 카테고리 추가 (커밋 후 캐시 워밍업) |
| POST | `/admin/categories/cache/warm-up` | 전체 캐시 워밍업 |

## 실행

준비물: Docker (JDK 를 설치하지 않아도 됩니다)

```bash
docker compose up -d --build        # MySQL + Redis + 앱 (http://localhost:8081)
bash scripts/smoke-test.sh          # 주요 시나리오 확인

curl "localhost:8081/api/sites/LAW/finder/products?categoryId=1&types=SINGLE"     # V2
curl "localhost:8081/api/sites/LABOR/finder/products?categoryId=6"                # 설정 없음 → V1
curl -X PUT localhost:8081/admin/sites/LAW/finder-config -H 'Content-Type: application/json' -d '{"version":"V1"}'

./gradlew build                     # JDK 21 이 있을 때
./scripts/gradle-docker.ps1 build   # JDK 없이 Docker 안에서 (Windows PowerShell)
```

`./gradlew bootRun` 으로 단독 실행하면 H2 + 로컬 캐시로 동작하고, `docker` 프로파일은 MySQL + Redis 를 씁니다.

## CI

`.github/workflows/ci.yml`: **test** (컴파일 + 테스트) → **smoke** (docker compose 로 MySQL·Redis 와 함께 기동 후 `scripts/smoke-test.sh`) → **image** (main 브랜치만 GHCR 에 이미지 push). Dependabot 이 의존성·Actions·베이스 이미지 업데이트를 매주 PR 로 올립니다.

## 확인한 결과 (2026-12-16, 로컬)

- 테스트 7개 통과 (`FinderApiTest`): 설정 없는 사업군의 V1 동작, V2 하위 카테고리 포함·구성 전용 상품 제외, 유형 필터와 건수, `%` 검색, 배포 없는 V1↔V2 전환, 커밋 후 캐시 갱신, 사업군 경계·잘못된 파라미터 400
- smoke 테스트 통과 (MySQL 8.4, Redis 7.4): V2/V1 라우팅, 유형별 건수, V1 되돌리기 즉시 반영, 카테고리 캐시 Redis 저장

## 남은 과제

- 관리 API(`/admin/**`)는 인증이 없습니다. 실제로는 사내망·관리자 인증 뒤에 둬야 합니다.
- 캐시 적용 전후 응답 시간은 아직 측정하지 않았습니다 (k6 부하 테스트 예정).
- 스키마는 `ddl-auto` 로 만들고 있어, 운영 수준으로 가려면 Flyway 같은 마이그레이션 도구가 필요합니다.
