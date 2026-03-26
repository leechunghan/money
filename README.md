# money

문자(SMS) 자동 연동 기반 안드로이드 가계부 앱 샘플입니다.

## 구현된 핵심 기능

- 문자(SMS) 수신 시 카드/은행 알림을 자동 파싱해 거래 내역 생성
- 수입/지출 총액, 잔액, 카테고리별 합계 표시
- 기본 카테고리(식비/교통/쇼핑/주거/의료/여가/생활/급여/기타수입/기타지출) 자동 분류
- 거래별 기본/커스텀 카테고리 수동 수정
- 커스텀 카테고리 추가/삭제
- 최근 7일/최근 30일 수입·지출 통계 차트
- Room DB 영속 저장(앱 재실행 후 데이터 유지)

## SMS 룰셋 파일

- `app/src/main/assets/sms_rules.json`
- 카드사/은행별 발신자 키워드, 수입/지출 키워드, 카테고리 키워드를 파일로 분리
- `SmsRuleLoader`가 앱 시작 시 로딩하고 `SmsTransactionParser`에서 적용

## 개발/빌드 환경

### 필수 버전
- **JDK**: 17
- **Gradle**: 8.7 (`gradle-wrapper.properties`)
- **Android Gradle Plugin(AGP)**: 8.6.0
- **Kotlin**: 2.0.0
- **KSP**: 2.0.0-1.0.24
- **Android SDK**
  - `compileSdk`: 34
  - `targetSdk`: 34
  - `minSdk`: 26
  - Build Tools: 34.x 권장

### 로컬 빌드 전 준비
1. Android SDK 설치
2. 아래 중 하나 설정
   - 환경변수 `ANDROID_HOME` 또는 `ANDROID_SDK_ROOT`
   - 프로젝트 `local.properties`에 `sdk.dir=/path/to/Android/Sdk`

예시 (`local.properties`):
```properties
sdk.dir=/Users/yourname/Library/Android/sdk
```

### 빌드 명령
- 디버그 APK:
```bash
./gradlew :app:assembleDebug
```
- 유닛 테스트:
```bash
./gradlew test
```

## GitHub Actions 자동 빌드

- 워크플로우 파일: `.github/workflows/android-build.yml`
- 트리거
  - `main` 브랜치 push
  - `cursor/**` 브랜치 push
  - `main` 대상 PR
  - 수동 실행(`workflow_dispatch`)
- 결과물
  - Actions 실행 완료 후 **Artifacts > `app-debug-apk`**에서 APK 다운로드

## 구조

- `sms/SmsBroadcastReceiver`: SMS 수신 진입점
- `sms/SmsTransactionParser`: 금액/거래 유형/카테고리 추론(룰셋 + 기본 추론)
- `sms/SmsRuleLoader`: 카드사/은행별 룰셋 로더
- `data/local/*`: Room Entity/Dao/Database/TypeConverter
- `data/RoomTransactionRepository`: 거래/커스텀카테고리 영속 저장소
- `ui/BookkeepingViewModel`: 합계/카테고리/기간 통계 집계
- `MainActivity`: 권한 요청, 거래 목록/차트/카테고리/커스텀카테고리 관리 UI

## 참고

- SMS 권한(`RECEIVE_SMS`, `READ_SMS`)은 런타임 동의가 필요합니다.
- 실제 배포 시 카드사/은행별 문자 포맷에 맞춰 룰셋(`sms_rules.json`)을 확장하세요.
