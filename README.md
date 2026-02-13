# Spring SMS Feign Project

Spring Boot에서 OpenFeign 라이브러리를 활용하여 Solapi SMS API와 연동한 인증번호 전송/검증 프로젝트

## 기술 스택

| 구분 | 기술 |
|------|------|
| Language | Java 21 |
| Framework | Spring Boot 4.0.2 |
| HTTP Client | Spring Cloud OpenFeign (2025.1.0) |
| API 문서 | Springdoc OpenAPI (Swagger UI) |
| SMS 서비스 | Solapi |
| Build Tool | Gradle |

## 흐름

아래 다이어그램은 SMS 인증번호 전송 및 검증의 전체 흐름과 구조를 나타냄

![SMS 인증 흐름 아키텍처](src/main/resources/arc.png)

## 프로젝트 구조

```
src/main/java/com/example/sms/
├── SpringSmsFeignProjectApplication.java   # 애플리케이션 진입점
├── client/
│   ├── SolapiAuthInterceptor.java          # HMAC-SHA256 인증 헤더 자동 생성
│   └── SolapiClient.java                   # Solapi API Feign 클라이언트 인터페이스
├── config/
│   ├── FeignConfig.java                    # Feign 로깅 레벨 설정
│   └── SwaggerConfig.java                 # Swagger UI 설정
├── controller/
│   └── SmsRestController.java             # SMS 전송/검증 REST API
├── dto/
│   ├── request/
│   │   ├── SendSmsRequest.java            # 인증번호 발송 요청 DTO
│   │   ├── SolapiMessageDTO.java          # Solapi 메시지 DTO
│   │   ├── SolapiRequestDTO.java          # Solapi 요청 DTO
│   │   └── VerifySmsRequest.java          # 인증번호 검증 요청 DTO
│   └── response/
│       ├── SmsResponse.java               # SMS API 응답 DTO
│       └── SolapiResponseDTO.java         # Solapi 응답 DTO
└── service/
    └── SmsService.java                    # 인증번호 생성, 발송, 검증 비즈니스 로직
```

## 시작하기

### 사전 준비

- Java 21 이상
- Solapi 계정 및 API Key ([solapi.com](https://solapi.com)에서 발급)
- Solapi에 발신번호 등록 완료

### 환경 변수 설정

프로젝트 루트에 `.env` 파일을 생성하고 아래 내용을 입력

```env
SOLAPI_API_KEY=your-api-key-here
SOLAPI_API_SECRET=your-api-secret-here
SOLAPI_SENDER_PHONE=01012345678
```

### 실행

```bash
./gradlew bootRun
```

서버가 기동되면 `http://localhost:8080`에서 접속 가능

## API 엔드포인트

### 인증번호 발송

```
POST /api/sms/send
```

Request Body

```json
{
  "phoneNumber": "01012345678"
}
```

Response

```json
{
  "success": true,
  "message": "인증번호가 발송되었습니다"
}
```

### 인증번호 검증

```
POST /api/sms/verify
```

Request Body

```json
{
  "phoneNumber": "01012345678",
  "code": "123456"
}
```

Response

```json
{
  "success": true,
  "message": "인증이 완료되었습니다"
}
```

## Swagger UI

서버 실행 후 아래 주소에서 API 문서 확인 가능

```
http://localhost:8080/swagger-ui.html
```

## 주요 구현 사항

### OpenFeign 기반 외부 API 연동

`SolapiClient` 인터페이스에 `@FeignClient` 어노테이션을 선언하여 Solapi REST API 호출
별도의 HTTP 클라이언트 코드 없이 인터페이스 정의만으로 외부 API 통신 가능

### HMAC-SHA256 인증

`SolapiAuthInterceptor`가 Feign의 `RequestInterceptor`를 구현하여 모든 요청에 HMAC-SHA256 서명 기반 `Authorization` 헤더를 자동으로 추가

### 인증번호 관리

- `SecureRandom`을 이용한 6자리 인증번호 생성
- `ConcurrentHashMap` 기반 인메모리 저장소에 인증번호와 만료 시간(3분) 관리
- 만료된 인증번호 자동 무효화
