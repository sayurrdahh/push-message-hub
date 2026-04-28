# 🚀 실시간 알림 및 중계 서버 (Real-time Notification & Relay Server)

## 📌 프로젝트 소개
클라이언트와 서버 간의 지속적인 연결(WebSocket)을 유지하며, 특정 데이터 변경이나 외부 시스템(AI 챗봇 등)의 응답 발생 시 즉각적으로 클라이언트에게 데이터를 밀어내어(Push) 주는 실시간 중계 서버입니다.
기존 HTTP Polling 방식의 한계를 극복하고, 외부 API의 응답 지연에도 서버의 가용성을 유지하기 위한 비동기 처리와 안정적인 데이터 파싱 및 중계에 초점을 맞추어 개발했습니다.

## 🏗 시스템 아키텍처
1. Client ↔ WebSocket Server: 양방향 실시간 통신 연결 유지
2. WebSocket Server ↔ External API (AI 챗봇 등): 비동기 HTTP 통신을 통한 데이터 요청 및 수신
3. Event Pipeline: 외부 응답 수신 → 내부 시스템에 맞게 데이터 재가공 → 해당 클라이언트 세션으로 실시간 Push

## 🛠 기술 스택
* Backend: Java 17, Spring Boot 3.5.14
* Real-time Communication: Spring WebSocket
* Network / API: Spring WebFlux (WebClient) / 비동기 HTTP 통신
* Build Tool: Gradle
* Others: Lombok, Redis

## ✨ 주요 기능
* 실시간 양방향 통신: 클라이언트 최초 접속 시 Handshake 및 세션 등록
* 이벤트 기반 알림 Push: 외부 API 처리 완료 시 대기 중인 클라이언트에게 즉각적인 알림 발송
* 메시지 브로드캐스팅 및 타겟팅: 특정 유저 또는 전체 유저 대상 메시지 전송 로직 분리

## 💡 기술적 주안점 및 문제 해결 (Technical Highlights)

### 1. 실시간 데이터 처리 (WebSocket 채택 및 세션 관리)
* 도입 배경: 잦은 알림 확인으로 인한 HTTP 통신 오버헤드 방지.
* 구현: WebSocket을 활용해 상태 유지(Stateful) 통신 구현. 다수의 동시 접속 환경에서 스레드 안전성(Thread-safety)을 보장하기 위해 `ConcurrentHashMap`을 활용한 안정적인 세션 관리 객체 구현.

### 2. 비동기 프로그래밍을 통한 응답성 극대화
* 도입 배경: 외부 AI 챗봇 API의 응답 시간이 길어질 경우, 서버의 메인 스레드가 블로킹되어 전체 서비스에 장애가 전파되는 현상 방지.
* 구현: 외부 API 호출 및 응답 대기 로직을 비동기(Asynchronous)로 처리. 이벤트 루프 기반의 처리나 `CompletableFuture` 등을 활용하여 서버 자원을 효율적으로 사용.

### 3. 외부 API 연동 및 데이터 재가공 구조 설계
* 도입 배경: 외부 시스템의 응답 스펙이 변경되더라도 내부 중계 시스템의 영향도를 최소화.
* 구현: 데이터를 수신하고 파싱하는 계층과 클라이언트에게 메시지를 쏘는 계층을 분리. 안정적인 에러 핸들링(Timeout, Retry 등)을 통해 중계 서버의 신뢰성 확보.
