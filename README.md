# MoneyLog 개인 가계부 관리 시스템

MoneyLog는 회원별 수입·지출, 카테고리, 월 예산과 통계를 관리하는 Spring Boot 웹 애플리케이션입니다. 일본 IT 취업 포트폴리오에서 기본적인 계층형 구조와 SQL 처리 흐름을 설명할 수 있도록 `Controller → Service → Mapper → MyBatis XML → PostgreSQL` 구조로 구현했습니다.

## 기술 스택

- Java 17
- Spring Boot, Maven Wrapper
- Spring MVC, Thymeleaf, Jakarta Validation
- MyBatis XML
- PostgreSQL
- Springdoc OpenAPI(Swagger UI)
- HTML, CSS, JavaScript
- JUnit 5, MockMvc, H2 PostgreSQL 호환 모드(자동 테스트 전용)

## 화면별 기능

| 화면 | URL | 주요 기능 |
|---|---|---|
| 회원가입 | `/signup` | 입력 검증, 아이디·이메일 중복 확인, BCrypt 비밀번호 저장, 기본 카테고리 생성 |
| 로그인 | `/login` | 아이디·비밀번호 인증, 로그인 세션 생성, 로그아웃 |
| 대시보드 | `/dashboard` | 이번 달 수입·지출·잔액·예산 사용률, 최근 거래 조회 |
| 수입 관리 | `/incomes` | 등록·조회·수정·삭제, 기간·카테고리·내용 검색, 페이징 |
| 지출 관리 | `/expenses` | 등록·조회·수정·삭제, 기간·카테고리·내용 검색, 페이징 |
| 카테고리 관리 | `/categories` | 수입·지출 카테고리 등록·조회·이름 수정·삭제(비활성화) |
| 월별 예산 | `/budgets` | 월별 예산 등록·수정, 지출액·잔여액·초과 여부 확인 |
| 월별 통계 | `/statistics` | 월별 수입 합계·지출 합계·잔액, 카테고리별 합계·비율 |
| 마이페이지 | `/mypage` | 이름·이메일 수정, 현재 비밀번호 확인 후 비밀번호 변경 |
| Swagger UI | `/swagger-ui.html` | 로그인 세션을 사용하는 조회 API 명세 확인 |

모든 관리 화면은 공통 사이드바 메뉴로 이동할 수 있으며, 데스크톱과 작은 화면에서 사용할 수 있도록 반응형 관리자형 UI를 적용했습니다.

## 주요 업무 규칙과 보안

- 로그인하지 않은 사용자가 보호 URL에 접근하면 로그인 화면으로 이동합니다.
- 회원 ID는 요청 파라미터가 아니라 로그인 세션에서 가져옵니다.
- 수입·지출·카테고리·예산 SQL은 `MEMBER_ID`를 조건에 포함해 본인 데이터만 조회·수정·삭제합니다.
- 수입·지출 금액과 예산은 Bean Validation과 DB `CHECK` 제약조건으로 0보다 큰 값만 저장합니다.
- 거래에 사용할 카테고리는 로그인 회원의 소유 여부와 수입/지출 유형을 확인합니다.
- 비밀번호는 평문으로 저장하지 않고 BCrypt 해시로 저장합니다.
- 로그인 성공 시 기존 세션을 폐기하고 새 세션을 발급합니다.
- DB 접속 비밀번호는 소스에 기록하지 않고 `DB_PASSWORD` 환경변수로 주입합니다.
- `.env`, 로컬 설정, 로그, 개인 키 파일은 `.gitignore`에서 제외합니다.

## 애플리케이션 처리 흐름

```text
브라우저
  → Controller: 요청·세션·입력 오류 처리
  → Service: 업무 규칙·소유권·트랜잭션 처리
  → Mapper Interface
  → MyBatis XML: 동적 검색·페이징·회원 조건 SQL
  → PostgreSQL
```

중요한 Service 메서드, Mapper 인터페이스와 SQL에는 입력값, 검증 조건, 처리 흐름, 반환값을 설명하는 한국어 주석을 작성했습니다.

## DB 테이블 구조

### `MEMBERS`

| 컬럼 | 형식 | 설명 |
|---|---|---|
| `MEMBER_ID` | BIGINT, PK | 회원 식별자 |
| `LOGIN_ID` | VARCHAR(20), UNIQUE | 로그인 아이디 |
| `PASSWORD_HASH` | VARCHAR(100) | BCrypt 비밀번호 해시 |
| `MEMBER_NAME` | VARCHAR(50) | 회원 이름 |
| `EMAIL` | VARCHAR(120), UNIQUE | 이메일 |
| `ACTIVE` | BOOLEAN | 사용 여부 |
| `CREATED_AT`, `UPDATED_AT` | TIMESTAMP | 생성·수정 시각 |

### `TRANSACTION_CATEGORIES`

| 컬럼 | 형식 | 설명 |
|---|---|---|
| `CATEGORY_ID` | BIGINT, PK | 카테고리 식별자 |
| `MEMBER_ID` | BIGINT, FK | 소유 회원 |
| `CATEGORY_TYPE` | VARCHAR(10) | `INCOME` 또는 `EXPENSE` |
| `CATEGORY_NAME` | VARCHAR(40) | 카테고리 이름 |
| `ACTIVE` | BOOLEAN | 활성 여부 |

회원·유형·이름 조합은 중복될 수 없습니다. 사용 중인 카테고리는 거래의 참조 무결성을 위해 삭제하지 못하며, 미사용 카테고리 삭제는 비활성화 방식으로 처리합니다.

### `INCOMES` / `EXPENSES`

| 컬럼 | 형식 | 설명 |
|---|---|---|
| `INCOME_ID` / `EXPENSE_ID` | BIGINT, PK | 거래 식별자 |
| `MEMBER_ID` | BIGINT, FK | 소유 회원 |
| `INCOME_DATE` / `EXPENSE_DATE` | DATE | 거래 날짜 |
| `AMOUNT` | NUMERIC(15,2) | 0보다 큰 금액 |
| `CATEGORY_ID` | BIGINT, FK | 카테고리 |
| `MEMO` | VARCHAR(200) | 거래 내용 |
| `CREATED_AT`, `UPDATED_AT` | TIMESTAMP | 생성·수정 시각 |

### `MONTHLY_BUDGETS`

| 컬럼 | 형식 | 설명 |
|---|---|---|
| `BUDGET_ID` | BIGINT, PK | 예산 식별자 |
| `MEMBER_ID` | BIGINT, FK | 소유 회원 |
| `BUDGET_MONTH` | DATE | 대상 월의 1일 |
| `AMOUNT` | NUMERIC(15,2) | 0보다 큰 예산 금액 |
| `CREATED_AT`, `UPDATED_AT` | TIMESTAMP | 생성·수정 시각 |

회원·월 조합은 하나만 허용하며, 같은 월을 다시 저장하면 기존 예산을 수정합니다. 전체 DDL은 [`src/main/resources/db/schema.sql`](src/main/resources/db/schema.sql)에 있습니다.

## 주요 소스 위치

```text
src/main/java/com/work/
├─ controller/       # 화면 요청과 Swagger 조회 API
├─ service/          # 업무 규칙, 검증, 트랜잭션
├─ mapper/           # MyBatis Mapper 인터페이스
├─ domain/           # DB 조회 도메인 객체
├─ dto/              # 화면 입력값, 검색 조건, 페이징·통계 결과
└─ config/           # 로그인 인터셉터, MVC, BCrypt, OpenAPI 설정

src/main/resources/
├─ mapper/           # 회원·수입·지출·카테고리·예산·통계 SQL XML
├─ db/schema.sql     # PostgreSQL 테이블, 제약조건, 인덱스
├─ templates/        # Thymeleaf 화면과 공통 레이아웃
├─ static/           # 공통 CSS와 JavaScript
└─ application.properties

src/test/
├─ java/com/work/MoneyLogIntegrationTests.java
├─ java/com/work/PageRenderingIntegrationTest.java
└─ resources/application.properties
```

## 실행 방법

### 1. 준비 사항

- JDK 17 이상
- PostgreSQL 서버
- Git

Java 버전을 확인합니다.

```powershell
java -version
```

### 2. PostgreSQL DB와 계정 생성

PostgreSQL 관리 계정으로 접속한 뒤 아래 값의 비밀번호를 원하는 안전한 값으로 바꿔 실행합니다.

```sql
CREATE USER moneylog WITH PASSWORD 'change-this-password';
CREATE DATABASE moneylog OWNER moneylog;
```

애플리케이션 시작 시 `schema.sql`이 실행되어 필요한 테이블과 인덱스를 생성합니다. 이미 존재하는 테이블은 `IF NOT EXISTS`로 유지됩니다.

### 3. 환경변수 설정 후 실행

Windows PowerShell 예시입니다. 비밀번호는 파일에 저장하지 않습니다.

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/moneylog"
$env:DB_USERNAME = "moneylog"
$env:DB_PASSWORD = "change-this-password"
$env:DB_INIT_MODE = "always"
./mvnw.cmd spring-boot:run
```

브라우저에서 `http://localhost:8080/signup`에 접속해 첫 회원을 등록합니다.

### 4. 테스트 실행

```powershell
./mvnw.cmd clean test
```

자동 테스트는 별도 PostgreSQL 서버나 실제 비밀번호 없이 실행되도록 H2의 PostgreSQL 호환 모드를 사용합니다. 다음 항목을 검증합니다.

- Spring Context, Mapper XML, DDL 초기화
- 회원가입·BCrypt 로그인·기본 카테고리 생성
- 수입·지출 등록·조회·삭제와 월 통계·예산 계산
- 다른 회원 데이터 접근 차단
- 카테고리 수정 소유권
- 비로그인 접근 차단과 모든 주요 Thymeleaf 화면 렌더링

실제 PostgreSQL 연결은 위 환경변수로 실행 환경에 맞게 별도로 확인해야 합니다.

## 조회 API

Swagger에서 아래 세션 기반 조회 API를 확인할 수 있습니다.

- `GET /api/incomes`
- `GET /api/expenses`
- `GET /api/statistics?month=YYYY-MM`

먼저 웹 화면에서 로그인한 뒤 같은 브라우저 세션으로 Swagger 요청을 실행해야 합니다.

## Git과 민감정보

- 작업 저장소: `https://github.com/lightF/MoneyLog.git`
- 기존 `lightF/work` 원격 저장소에는 커밋하거나 Push하지 않습니다.
- 실제 DB 비밀번호, `.env`, 로컬 설정 파일, 키 파일은 커밋하지 않습니다.
- `.env.example`은 변수 이름만 보여 주는 예시이며 실제 비밀번호를 넣지 않습니다.
