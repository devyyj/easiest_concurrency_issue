import http from 'k6/http';

// 테스트 옵션 설정
export const options = {
  vus: 100,          // 동시에 실행할 가상 사용자 수 (동시 요청)
  iterations: 100,   // 전체 요청 횟수
};

// 테스트 시나리오
export default function () {
  // 실제 요청 보낼 대상 URL
  // http.post('http://localhost:8080/basic/stock');
  // http.post('http://localhost:8080/basic/stock-redisson');
  // http.post('http://localhost:8081/basic/stock-redisson');
  // http.post('http://localhost:8080/basic/stock-tran');
  // http.post('http://localhost:8081/basic/stock-tran');
  // http.post('http://localhost:8080/basic/stock-isolation');
  // http.post('http://localhost:8081/basic/stock-isolation');
  // http.post('http://localhost:8080/opti/stock');
  // http.post('http://localhost:8081/opti/stock');

  // http.post('http://localhost:8080/opti/stock-redisson');
  // http.post('http://localhost:8081/opti/stock-redisson');

  // http.post('http://localhost:8080/pessi/stock');
  // http.post('http://localhost:8081/pessi/stock');
  // http.post('http://localhost:8080/pessi/stock-business');

  http.post('http://localhost:8080/pessi/stock-redisson');
  http.post('http://localhost:8081/pessi/stock-redisson');
}
