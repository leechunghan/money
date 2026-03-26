# money

문자(SMS) 자동 연동 기반 안드로이드 가계부 앱 샘플입니다.

## 구현된 핵심 기능

- 문자(SMS) 수신 시 카드/은행 알림을 자동 파싱해 거래 내역 생성
- 수입/지출 총액, 잔액, 카테고리별 합계 표시
- 기본 카테고리(식비/교통/쇼핑/주거/의료/여가/생활/급여/기타수입/기타지출) 자동 분류
- 거래별 카테고리 수동 수정
- 최근 7일/최근 30일 수입·지출 통계 차트
- Room DB 영속 저장(앱 재실행 후 데이터 유지)

## 구조

- `sms/SmsBroadcastReceiver`: SMS 수신 진입점
- `sms/SmsTransactionParser`: 금액/거래 유형/카테고리 추론(잔액 금액 제외 로직 포함)
- `data/local/*`: Room Entity/Dao/Database/TypeConverter
- `data/RoomTransactionRepository`: 거래 영속 저장소
- `ui/BookkeepingViewModel`: 합계/카테고리/기간 통계 집계
- `MainActivity`: 권한 요청, 거래 목록/차트/카테고리 수정 UI

## 참고

- SMS 권한(`RECEIVE_SMS`, `READ_SMS`)은 런타임 동의가 필요합니다.
- 실제 배포 시 제조사/카드사별 다양한 문자 포맷에 맞춰 파서 규칙을 확장하세요.
