package io.github.ydh.push_message_hub.config.websocket;

import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

/**
 * 클라이언트가 처음 웹소켓 연결을 요청할 때 (HandShake)
 * 이 요청은 원래 HTTP통신이기 때문에
 * 가로채서(INTERCEPT) HTTP요청 파라미터에 담긴 userId를 추출하고
 * 이를 웹소켓 세션에 꼬리표처럼 달아주는 작업이 필요함
 * */

public class HttpHandshakeInterceptor implements HandshakeInterceptor {


    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
        if(request instanceof ServletServerHttpRequest){
            ServletServerHttpRequest serverRequest = (ServletServerHttpRequest) request;
            //1. url 쿼리 파라미터에서 userId 추출
            String userId = serverRequest.getServletRequest().getParameter("userId");

            if(userId != null){
                //2. 추출한 userId를 WebSocket 세션 속성(attributes)에 저장
                attributes.put("userId", userId);
            }else {
                //인증되지 않은 사용자 접근 차단
                return false;
            }
        }
        return true; //true를 반환해야 웹소켓 연결이 최종적으로 승인됨
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Exception exception) {

    }
}
