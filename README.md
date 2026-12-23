# 가장 쉬운 동시성 문제 - Race Condition

인프런 강의 [가장 쉬운 동시성 문제 - Race Condition](https://www.inflearn.com/course/%EA%B0%80%EC%9E%A5-%EC%89%AC%EC%9A%B4-%EB%8F%99%EC%8B%9C%EC%84%B1-%EB%AC%B8%EC%A0%9C-race-co)의 실습 저장소입니다. 재고를 1씩 늘리는 요청을 한꺼번에 보내 동시성 문제를 일으키고, 공유 변수, 데이터베이스, 분산 환경 순서로 해결합니다.

> [!IMPORTANT]
> **영상과 자료가 다른 곳이 있나요?** 영상을 촬영한 뒤 바로잡은 표현은 [강의 자료](https://joyopi.com/learn/race-condition)에 점선 밑줄로 표시했습니다. 밑줄에 마우스를 올리거나 휴대폰에서 누르면 수정 전과 후를 볼 수 있습니다. 이 저장소의 코드는 바뀌지 않았습니다.

[강의 자료 보기](https://joyopi.com/learn/race-condition)

## 실습별 코드

이 저장소는 강의를 끝까지 마친 코드입니다. 요청은 모두 `POST`입니다.

| 실습 | 요청 주소 | 해결 방법 |
|---|---|---|
| (1) 공유 변수 | `/variable/stock` | 없음 (문제 재현) |
| | `/variable/stock-atomic` | `AtomicLong` |
| (2) 공유 DB | `/basic/stock` | 없음 (문제 재현) |
| | `/basic/stock-tran` | 트랜잭션 바깥에서 `ReentrantLock` |
| | `/basic/stock-isolation` | 트랜잭션 격리 수준과 재시도 |
| | `/opti/stock` | 낙관적 락(`@Version`)과 재시도 |
| | `/pessi/stock` | 비관적 락(`PESSIMISTIC_WRITE`) |
| | `/pessi/stock-business` | 비관적 락, 락을 잡기 전에 다른 작업을 하는 경우 |
| (3) 분산 환경 | `/basic/stock-redisson` | Redisson 분산 락 |
| | `/opti/stock-redisson` | 분산 락과 낙관적 락, Redis에도 재고 저장 |
| | `/pessi/stock-redisson` | 분산 락과 비관적 락, Redis에도 재고 저장 |

- 코드 위치: [공유 변수](./src/main/java/com/example/easiest_concurrency_issue/variable), [기본](./src/main/java/com/example/easiest_concurrency_issue/database/basic), [낙관적 락](./src/main/java/com/example/easiest_concurrency_issue/database/optimistic), [비관적 락](./src/main/java/com/example/easiest_concurrency_issue/database/pessimistic)
- 공유 변수의 `synchronized`와 `ReentrantLock`은 [`VariableService`](./src/main/java/com/example/easiest_concurrency_issue/variable/VariableService.java)에 주석으로 있습니다. 주석을 풀어 결과를 비교해 보세요.

## 구성

| 구성 요소 | 포트 | 역할 |
|---|---|---|
| 애플리케이션 | 8080 (분산 환경 실습은 8081도 사용) | 재고 증가 API |
| MariaDB | 3306 | 재고 저장 |
| Redis | 6379 | 분산 락, 재고 저장 |

Java 21, Spring Boot 3.5, Spring Data JPA, MariaDB, Redis, Redisson, k6를 사용합니다.

## 실행 방법

JDK 21, Docker Desktop, [k6](https://grafana.com/docs/k6/latest/set-up/install-k6/)가 필요합니다. 명령은 Windows PowerShell 기준이며, 저장소 맨 위 폴더에서 실행합니다.

1. MariaDB와 Redis를 실행합니다.

   ```powershell
   docker compose up -d
   ```

2. 애플리케이션을 실행합니다. 처음 실행할 때 테이블이 만들어집니다.

   ```powershell
   .\gradlew.bat bootRun
   ```

3. 다른 터미널에서 재고 데이터를 넣습니다. 처음 한 번만 하면 됩니다. 데이터가 없으면 DB 실습 요청이 실패합니다.

   ```powershell
   docker exec mariadb mariadb -umyuser -pmypass mydb -e "INSERT INTO product_entity (id, stock) VALUES (1, 0); INSERT INTO product_opti_entity (id, stock, version) VALUES (1, 0, 0); INSERT INTO product_pessi_entity (id, stock, name) VALUES (1, 0, 'apple');"
   ```

4. [`k6_request.js`](./k6_request.js)에서 테스트할 주소만 남기고 나머지는 주석으로 바꾼 뒤 실행합니다. 주소마다 요청을 100번 보냅니다.

   ```powershell
   k6 run k6_request.js
   ```

요청을 하나씩 보내려면 IntelliJ IDEA에서 [`test_request.http`](./test_request.http)를 사용합니다. macOS와 Linux에서는 `.\gradlew.bat` 대신 `sh gradlew`를 사용합니다.

### 결과 확인

재고가 0일 때 요청을 100번 보내면 100이 되어야 합니다. 100보다 작으면 동시성 문제가 생긴 것입니다.

- 공유 변수: `GET /variable/stock`, `GET /variable/stock-atomic`
- DB:

  ```powershell
  docker exec mariadb mariadb -umyuser -pmypass mydb -e "SELECT * FROM product_entity; SELECT * FROM product_opti_entity; SELECT * FROM product_pessi_entity;"
  ```

- Redis: 낙관적 락 실습은 `stock`, 비관적 락 실습은 `pessi_stock`에 저장합니다.

  ```powershell
  docker exec redis redis-cli MGET stock pessi_stock
  ```

다시 테스트하기 전에 재고를 0으로 되돌립니다. 공유 변수는 `POST /variable/stock-reset`을 사용하고, `stock-atomic`은 애플리케이션을 다시 실행하면 0이 됩니다.

```powershell
docker exec mariadb mariadb -umyuser -pmypass mydb -e "UPDATE product_entity SET stock = 0; UPDATE product_opti_entity SET stock = 0; UPDATE product_pessi_entity SET stock = 0;"
docker exec redis redis-cli DEL stock pessi_stock
```

### 분산 환경 실습

8080 애플리케이션을 켜 둔 채 다른 터미널에서 하나를 더 실행합니다.

```powershell
.\gradlew.bat bootRun --args="--server.port=8081"
```

`k6_request.js`에서 같은 요청의 8080과 8081 주소를 모두 켜면 100번씩 모두 200번 보냅니다. 이때 재고는 200이 되어야 합니다.

## 질문과 오류 제보

막히는 곳이나 틀린 곳을 찾으면 인프런 강의 질문 게시판이나 [강의 자료 페이지](https://joyopi.com/learn/race-condition)의 「의견 보내기」로 알려 주세요.
