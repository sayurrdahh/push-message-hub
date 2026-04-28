package io.github.ydh.push_message_hub.config.websocket;

import io.github.ydh.push_message_hub.interfaces.web.NotificationWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * HTTP
 * - 단방향, 클라이언트가 요청해야 서버가 응답하는 구조
 * - 실시간 알림을 구현하려면 클라이언트가 1초마다 계속 서버에 새 알림이 있는지 Polling을 써야 함. 서버 과부하.
 *
 * WebSocket
 * - 양방향, 한번 연결을 맺으면 연결을 끊기 전까지 통로가 계속 열려있는 상태(Stateful) 유지
 * - Real-time : 데이터가 변경되거나 외부 시스템의 응답이 오자마자 지연 없이 즉각적으로 클라이언트에게 알림을 보낼 수 있음
 * - 네트워크 오버헤드 감소 : 최초 연결(HandShake)시에만 HTTP를 사용하고 이후부터는 아주 가벼운 메시지만 주고받기 때문에 트래픽과 리소스 소모가 훨씬 적음
 *
 * - 웹소켓은 HTTP 위에서 동작을 시작함.
 * - 클라이언트가 서버에게 이제부터 HTTP말고 웹소켓으로 통신하자고 HTTP 요청을 보냄 (Protocol Upgrade) ws:// wss://
 *
 * Handler : 클라이언트가 보낸 메세지를 처리하고, 클라이언트 연결/종료 상태를 관리하는 실제 비즈니스 로직 담당
 * Config : 앞서 만든 핸들러를 특정 URL에 연결하고, 웹소켓 기능을 활성화하는 담당
 *
 * 레거시 브라우저를 사용하는 환경에서도 통신이 끊기지 않도록 withSockJS() : 옵션을 추가해 줌
 * 웹소켓을 지원하지 않는 환경에서는 HTTP Poling 등으로 자동 우회(Fallback)
 * */
@Configuration
@EnableWebSocket //웹소켓 서버 사용 활성화
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {

    private final NotificationWebSocketHandler notificationWebSocketHandler;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(notificationWebSocketHandler, "/ws/notifications")
                .setAllowedOrigins("*") //테스트를 위해 모든 도메인 허용
                .addInterceptors(new HttpHandshakeInterceptor()) // 인터셉터 등록
                .withSockJS();
        //실제 서비스에서는 CORS 보안을 위해 "http://localhost:3000" 등 특정 도메인만 지정.
    }
}