# KBOK

KBO 기록 해석 서비스

숫자만 있는 KBO 기록을 리그 순위와 평균으로 해석해, 야구 입문자도 선수의 수준을 바로 알 수 있게 만드는 서비스

- 배포 주소: http://13.124.107.179/
- 상태: 1차 완성 (API · 화면 · 배포 · CI/CD) — 다음은 React로 선수 비교 기능

## 왜 만들었나

야구를 보기 시작했을 때, 기록실의 숫자만으로는 "OPS 0.901이 잘한 건지" 감이 오지 않았습니다. KBO 기록실은 모든 숫자를 보여주지만, 그 숫자가 리그에서 어느 정도인지는 알려주지 않습니다. 그래서 KBOK은 기록 하나하나를 리그 순위와 평균으로 해석해서 보여주는 것부터 시작했습니다.

다음으로는 선수끼리 비교하는 기능과, 실제 기록으로 타자와 투수의 한 타석 대결을 굴려보는 미니게임을 만들 예정입니다. 장기적으로는 이렇게 쌓은 데이터를 바탕으로, 팬이 직접 감독이 되어 라인업과 투수 운용을 정해보는 게임을 별도 프로젝트로 만드는 것이 목표입니다.

## 주요 기능

### 화면

| 화면 | 주소 | 설명 |
| --- | --- | --- |
| 홈 | `/` | 오늘 많이 본 선수 TOP 10 |
| 타자 목록 | `/batters` | 주요 기록 한눈에 보기, 맨 위 리그 평균 줄과 색으로 비교 |
| 투수 목록 | `/pitchers` | 규정이닝 투수 + 평균자책점순 기본 정렬 |
| 선수 상세 | `/batters/{id}`, `/pitchers/{id}` | 기록별 순위 · 상위 % · 리그 평균과 비교 문장 |

### API

| API | 설명 |
| --- | --- |
| `GET /api/batters?season=` | 타자 목록. 팀·이름·규정타석 검색, OPS·타율·홈런 정렬, 페이징 |
| `GET /api/batters/{kboPlayerId}?season=` | 타자 상세. 기록별 순위·상위 %·리그 평균 |
| `GET /api/pitchers?season=` | 투수 목록. 선발/불펜 필터, ERA·WHIP·승·탈삼진·세이브·홀드 정렬, 페이징 |
| `GET /api/pitchers/{kboPlayerId}?season=` | 투수 상세. 기록별 순위·상위 %·리그 평균 |
| `GET /api/players/popular` | 오늘 많이 본 선수 TOP 10 |

타자 상세 응답 예시

{
    "kboPlayerId": "52605",
    "name": "김도영",
    "team": "KIA",
    "position": "내야수",
    "season": 2026,
    "pa": 593,
    "qualified": true,
    "qualifiedPa": 446,
    "stats": [
        {
            "key": "AVG",
            "label": "타율",
            "value": 0.308,
            "rank": 9,
            "total": 49,
            "topPercent": 19,
            "leagueAverage": 0.268
        },
        {
            "key": "OBP",
            "label": "출루율",
            "value": 0.413,
            "rank": 5,
            "total": 49,
            "topPercent": 11,
            "leagueAverage": 0.346
        },
        {
            "key": "SLG",
            "label": "장타율",
            "value": 0.647,
            "rank": 1,
            "total": 49,
            "topPercent": 3,
            "leagueAverage": 0.404
        },
        {
            "key": "OPS",
            "label": "OPS",
            "value": 1.060,
            "rank": 2,
            "total": 49,
            "topPercent": 5,
            "leagueAverage": 0.750
        },
        {
            "key": "HR",
            "label": "홈런",
            "value": 45,
            "rank": 1,
            "total": 291,
            "topPercent": 1,
            "leagueAverage": null
        }
    ]
}

## 순위 규칙

### 1. 기록마다 좋은 방향과 비교 대상이 다릅니다

| 구분 | 기록 | 좋은 방향 | 순위 비교 대상 | 리그 평균 |
| --- | --- | --- | --- | --- |
| 타자 비율 기록 | 타율 · 출루율 · 장타율 · OPS | 높을수록 | 규정타석(446타석)을 채운 타자 | 표시 |
| 타자 누적 기록 | 홈런 | 높을수록 | 그 시즌 전체 타자 | 표시 안 함 |
| 투수 비율 기록 | ERA · WHIP | 낮을수록 | 규정이닝(144이닝)을 채운 투수 | 표시 |
| 투수 누적 기록 | 승 · 탈삼진 · 세이브 · 홀드 | 높을수록 | 그 시즌 전체 투수 | 표시 안 함 |

- 비율 기록은 본인이 규정을 채웠을 때만 순위를 매깁니다. 규정 미달이면 값과 리그 평균만 보여줍니다.
- 누적 기록은 규정과 상관없이 순위를 매기되, 값이 0이면 순위를 매기지 않습니다. (예: 선발 투수의 홀드 0개)

### 2. 순위

순위 = 1 + 나보다 잘한 선수 수. 동점은 같은 순위이고, 다음 순위는 그만큼 건너뜁니다.

| OPS | 0.950 | 0.900 | 0.900 | 0.800 |
| --- | --- | --- | --- | --- |
| 순위 | 1위 | 2위 | 2위 | 4위 |

ERA처럼 낮을수록 좋은 기록은 "나보다 낮은 선수 수"를 셉니다.

### 3. 상위 %

상위 % = 순위 ÷ 비교 인원 × 100, 소수점 올림. 예: 49명 중 1위 → 2.04% → 상위 3%

### 4. 리그 평균

선수별 기록의 평균이 아니라, 그 시즌 전체 선수의 합계로 계산합니다. (규정 미달 선수 포함)

| 기록 | 계산 |
| --- | --- |
| 타율 | 전체 안타 ÷ 전체 타수 |
| 출루율 | (안타 + 볼넷 + 사구) ÷ (타수 + 볼넷 + 사구 + 희생플라이) |
| 장타율 | 전체 루타 ÷ 전체 타수 |
| OPS | 출루율 + 장타율 |
| ERA | 전체 자책점 × 27 ÷ 전체 아웃카운트 |
| WHIP | (전체 볼넷 + 전체 피안타) × 3 ÷ 전체 아웃카운트 |

## 설계 결정

- **공식에 없는 순위는 만들지 않음**: 비율 기록(타율·ERA 등)은 규정 채운 선수끼리, 누적 기록(홈런·세이브 등)은 전체 선수끼리 비교. 시즌 합계 데이터라 선발/불펜 역할별 순위는 만들지 않음
- **리그 평균은 합계로 계산**: 선수별 평균의 평균이 아니라 전체 안타 ÷ 전체 타수. 이닝은 아웃카운트로 저장해 반올림 오차 방지
- **수집 후 자동 검증**: 총 인원·페이지 범위·출처 간 인원을 비교해 누락 감지 (첫 실행에서 명단 5명 누락 발견)
- **상세 응답 캐시 (Redis)**: 상세 조회는 시즌 전체 선수와 비교하는 쿼리가 필요해 캐시를 적용. 크롤링이 끝나면 캐시 전체를 비움 (한 선수의 기록이 바뀌면 모든 선수의 순위가 바뀌기 때문). 캐시 적중 시 처리량 약 2,800 → 28,000건/초, p95 약 25ms → 3ms (로컬, `ab -n 20000 -c 50`, 같은 선수 반복 조회)
- **Redis 장애 격리**: Redis가 멈춰도 목록·상세 화면은 DB로 정상 동작. 조회수 증가 실패는 로그만 남기고, Redis가 꼭 필요한 TOP 10만 503
- **관리자 API 보호**: 회원 기능이 없는 서비스라 Spring Security 대신 `/admin/**`에 관리자 키 검사(Interceptor)를 둠. 키는 환경변수로 관리하고, 서버에 키가 없으면 모든 요청을 거절. 회원 기능을 추가할 때 Spring Security로 전환 예정
- **운영 설정 분리**: DB 계정·Redis 주소·관리자 키는 환경변수로 받고, 개발용 설정과 SQL 로그는 `local` 프로필에서만 사용
- **빌드는 GitHub에서, 서버는 실행만**: 메모리 1GB 서버에서 Gradle 빌드를 하면 느리고 멈출 위험이 있어, GitHub Actions에서 이미지를 만들어 GHCR에 올리고 서버는 받아서 실행만 함. 서버 배포 시간이 수 분에서 1분 이내로 줄고, 테스트를 통과한 바로 그 이미지가 배포됨. 이미지에 커밋 해시 태그를 함께 붙여 이전 버전으로 되돌릴 수 있게 함
- **SSH는 배포하는 동안만 열기**: GitHub Actions 서버는 실행할 때마다 IP가 바뀌어 보안 그룹에 고정 허용할 수 없음. 배포 job이 자기 IP를 보안 그룹에 추가하고, 배포가 실패해도 마지막에 반드시 삭제(`if: always()`). AWS 접근 키는 이 보안 그룹의 규칙 추가·삭제만 가능한 IAM 사용자로 권한을 최소화하고, SSH 키도 개인 키와 분리한 배포 전용 키를 사용
- **PR마다 테스트 강제**: main 보호 규칙으로 테스트(`test`)가 통과한 PR만 머지 가능. CI를 붙이자마자 계산식 변경이 반영되지 않은 테스트를 발견해 수정함

## 기술 스택

| 분류 | 기술 |
| --- | --- |
| Language · Framework | Java 21 · Spring Boot 3.5 |
| Data | Spring Data JPA · QueryDSL 5.1 · PostgreSQL 16 · Flyway |
| Cache | Redis 7 |
| View | Thymeleaf |
| Test | JUnit 5 · AssertJ |
| Infra | Docker · Docker Compose · AWS EC2 |
| CI/CD | GitHub Actions · GitHub Container Registry (GHCR) |

## 배포 구조

```
사용자 ── http(80) ──▶ EC2 (Ubuntu, t3.micro)
                        └─ Docker Compose
                            ├─ app       Spring Boot (80 → 8081)
                            ├─ postgres  PostgreSQL 16 (외부 비공개)
                            └─ redis     Redis 7, AOF로 조회수 보존 (외부 비공개)
```

- Dockerfile은 멀티 스테이지 빌드 (JDK로 빌드 → JRE로 실행)
- DB와 Redis 포트는 서버 내부(127.0.0.1)에만 열고, 보안 그룹은 HTTP(80)와 SSH(22, 내 IP)만 허용
- 메모리 1GB 서버라 스왑 2GB를 추가
- Compose 파일은 로컬용(`docker/docker-compose.yaml`, 직접 빌드)과 운영용(`docker/docker-compose.prod.yml`, GHCR 이미지 사용)으로 분리. DB·Redis 볼륨 이름을 고정해 배포 방식을 바꿔도 데이터 유지

### CI/CD (GitHub Actions)

```
PR 생성 ──▶ test: 빌드 + 테스트 (Postgres·Redis 서비스 컨테이너)
              │  실패하면 머지 불가 (main 보호 규칙)
              ▼
main 머지 ──▶ test ──▶ build-image ──▶ deploy
                         │                 ├─ 실행 중인 runner IP를 보안 그룹 SSH에 추가
                         │                 ├─ EC2 접속: git pull → 이미지 pull → app 컨테이너만 재생성
                         │                 └─ 추가했던 IP 삭제 (실패해도 항상 실행)
                         └─ 이미지 빌드 → GHCR (latest + 커밋 해시 태그)
```

| job | 실행 조건 | 하는 일 |
| --- | --- | --- |
| `test` | PR, main 머지 | 테스트용 Postgres 16 · Redis 7을 띄우고 `./gradlew test` |
| `build-image` | main 머지 + `test` 성공 | Dockerfile로 이미지 빌드 후 `ghcr.io/mykim1024/kbok`에 업로드 |
| `deploy` | `build-image` 성공 | EC2에서 새 이미지로 `app`만 재생성 (DB·Redis는 그대로) |

- 비밀값(AWS 접근 키, SSH 키, 서버 주소, 보안 그룹 ID)은 GitHub Secrets에만 저장
- `docker compose up -d`는 설정이 같으면 새 이미지를 받아도 컨테이너를 유지해서, 배포 로그에 `Running`만 찍히고 옛 버전이 계속 도는 문제가 있었음. `--force-recreate app`으로 앱만 확실히 재생성하고, 배포 후 `docker ps`의 생성 시각과 이미지로 확인

## 실행 방법

### 전체 실행 (Docker Compose)

`docker/.env` 파일을 만듭니다.

```
POSTGRES_DB=kbok
POSTGRES_USER=kbok
POSTGRES_PASSWORD=[비밀번호]
KBOK_ADMIN_KEY=[관리자 키]
APP_PORT=8081
```

```bash
cd docker
docker compose up -d --build     # http://localhost:8081
```

### 개발 모드 (IDE에서 앱 실행)

```bash
cd docker
docker compose up -d postgres redis
```

`src/main/resources/application-local.properties`

```properties
spring.datasource.username=kbok
spring.datasource.password=[비밀번호]
kbok.admin.key=[로컬용 키]
```

```bash
./gradlew bootRun                # local 프로필로 실행, http://localhost:8081
```

### 데이터 수집 (10개 구단)

```bash
curl -X POST -H "X-Admin-Key: [관리자 키]" "http://localhost:8081/admin/crawl/all?season=2026"
```

### 운영 배포

main에 머지하면 GitHub Actions가 자동으로 배포합니다. 서버에서 직접 배포할 때는 아래 명령을 씁니다.

```bash
cd docker
docker compose -f docker-compose.prod.yml pull
docker compose -f docker-compose.prod.yml up -d --force-recreate app
```

## 진행 상황

- (완료) KBO 기록 크롤링 + 수집 검증
- (완료) 타자·투수 목록 API (검색·정렬·페이징)
- (완료) 타자·투수 상세 API (순위·리그 평균)
- (완료) 오늘 많이 본 선수 TOP 10 (Redis)
- (완료) 상세 응답 캐시 + 응답시간 측정
- (완료) 화면 (Thymeleaf, 모바일 기준) + 404·5xx 안내 화면
- (완료) 관리자 API 보호, 운영 설정 분리
- (완료) Docker Compose · AWS EC2 배포
- (완료) GitHub Actions CI/CD (PR 테스트 · 이미지 빌드 · 자동 배포)
- (진행예정) 선수 비교 — 새 기능부터 React로 작성 (기존 Thymeleaf 화면과 함께 사용, 빌드 결과물을 Spring에서 함께 서빙)
- (진행예정) 미니게임: 타자 vs 투수 한 타석 대결
- (진행예정) 크롤링 자동화 + 실패 알림 (다음 시즌 개막 전)
- (진행예정) 도메인 + HTTPS
- (개선예정) 배포 인증을 AWS 접근 키 → OIDC(실행마다 임시 자격 증명)로 전환, 배포 후 헬스 체크 추가

## 알려진 한계

- **트레이드 선수**: KBO가 시즌 기록을 마지막 소속팀으로 합쳐 제공해, 팀별 기록으로 나눌 수 없습니다.
- **선발/불펜 역할별 기록**: 시즌 합계만 제공돼 역할별로 나눌 수 없습니다. API의 선발/불펜 필터는 선발 등판 비율 50% 기준의 참고용 분류입니다.
- **규정타석·규정이닝**: 144경기 기준 고정값(446타석·144이닝)입니다. 시즌 중에는 팀 경기 수 기준으로 계산해야 합니다.
- **선수 프로필**: 기록에서만 확인된 선수는 생년월일·포지션 등 프로필이 비어 있습니다.
- **명단 변경**: 명단에서 빠진 선수를 비활성화하지 않습니다.
- **HTTP**: 아직 HTTPS가 아니라 관리자 키가 전송 중에 노출될 수 있습니다. 도메인 연결 후 HTTPS 적용 예정입니다.
- **Redis 장애 시 지연**: Redis가 멈추면 연결 타임아웃만큼(약 2초) 상세 응답이 느려집니다.
- **타수 0인 타자**: 현재 데이터에는 없지만, 시즌 개막 직후 생길 수 있어 타율 표시를 다시 확인해야 합니다.
