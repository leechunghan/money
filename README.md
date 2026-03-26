# money

안드로이드 가계부 앱 샘플입니다.

## 구현된 핵심 기능

- 문자(SMS) 수신 시 카드/은행 알림을 자동 파싱해 거래 내역 생성
- 수입/지출 총액, 잔액, 카테고리별 합계 표시
- 기본 카테고리(식비/교통/쇼핑/주거/의료/여가/생활/급여/기타수입/기타지출) 자동 분류

## 구조

- `sms/SmsBroadcastReceiver`: SMS 수신 진입점
- `sms/SmsTransactionParser`: 금액/거래 유형/카테고리 추론
- `data/InMemoryTransactionRepository`: 앱 내 거래 저장소
- `ui/BookkeepingViewModel`: 합계/카테고리 집계
- `MainActivity`: 권한 요청 및 UI 표시

## 참고

- 실서비스에서는 Room DB + WorkManager + 서버 백업을 권장합니다.
- SMS 권한(`RECEIVE_SMS`, `READ_SMS`)은 런타임 동의가 필요합니다.
