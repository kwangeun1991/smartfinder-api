#!/usr/bin/env bash
# docker compose 로 띄운 서비스를 실제 MySQL·Redis 위에서 호출해 본다. CI 의 smoke 단계에서 쓴다.
#   docker compose up -d --build && bash scripts/smoke-test.sh
set -euo pipefail

BASE=http://localhost:8081
fail() { echo "FAIL: $*" >&2; exit 1; }

for _ in $(seq 1 90); do
  curl -fsS "$BASE/actuator/health" 2>/dev/null | grep -q '"UP"' && break
  sleep 2
done
curl -fsS "$BASE/actuator/health" | grep -q '"UP"' || fail "서비스가 기동되지 않았습니다"

echo "== LAW 사업군은 V2: 하위 카테고리 포함, 유형별 건수 제공"
curl -fsS "$BASE/api/sites/LAW/finder/products?categoryId=1" | grep -q '"version":"V2"' || fail "LAW 가 V2 가 아님"
curl -fsS "$BASE/api/sites/LAW/finder/products?categoryId=1" | grep -q '"typeCounts":{"SINGLE":4' || fail "유형별 건수 이상"

echo "== LABOR 사업군은 설정 행이 없어 V1"
curl -fsS "$BASE/api/sites/LABOR/finder/products?categoryId=6" | grep -q '"version":"V1"' || fail "LABOR 가 V1 이 아님"

echo "== 관리 API 로 LAW 를 V1 으로 되돌리면 바로 반영"
curl -fsS -X PUT "$BASE/admin/sites/LAW/finder-config" -H 'Content-Type: application/json' -d '{"version":"V1"}' >/dev/null
curl -fsS "$BASE/api/sites/LAW/finder/products?categoryId=1" | grep -q '"version":"V1"' || fail "V1 전환이 반영되지 않음"
curl -fsS -X PUT "$BASE/admin/sites/LAW/finder-config" -H 'Content-Type: application/json' -d '{"version":"V2"}' >/dev/null

echo "== 카테고리 트리 캐시가 Redis 에 저장됨"
docker compose exec -T redis redis-cli --scan --pattern 'smartfinder:categoryTree*' | grep -q . || fail "카테고리 캐시가 Redis 에 없음"

echo "smoke 테스트 통과"
