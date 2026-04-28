package io.github.ydh.push_message_hub.interfaces.web;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ConcurrentHashMap
 * - 여러 사용자가 동시에 데이터를 추가하고 삭제해도 안전하고 빠르게 동작함
 * - 일반적인 HashMap 은 속도가 매우 빠르지만, 스레드 안전성(Thread-Safety)을 보장하지 않는다.
 * - 일반 HashMap에 여러 스레드가 동시에 접근하면 데이터가 덮어씌워져 유실되거나,
 * ConcurrentModificationException 이라는 에러가 발생하며 서버가 뻗어버릴 수 있다.
 * - Hashtable은 전체 잠금(Global Lock)방식을 사용하여, 한 클라이언트가 세션을 등록하는 동안
 * 다른 모든 클라이언트들은 대기해야 해서 접속자가 많아질수록 서버 병목 현상이 발생함.
 *
 * - ConcurrentHashMap은 부분 잠금(Lock Stripping/Node-level Lock):들어가려는 Bucket/Node만 잠금
 * - 데이터 읽기(read)작업에는 아예 잠금을 걸지 않아 성능이 빠름 .
 *
 * 웹소켓 세션 관리에 ConcurrentHashMap을 사용한 이유
 * - 웹소켓 통신은 다수의 클라이언트가 비동기적으로 동시에 연결을 맺고 끊는 환경입니다.
 * 일반 HashMap을 사용하면 Race Condition(경쟁 상태)이 발생해 세션 데이터가 누락되거나 에러가 발생할 수 있습니다.
 * 그렇다고 Hashtable을 쓰면 메서드 전체에 락(Lock)이 걸려 동시 접속자가 많을 때 심각한 성능 저하가 발생합니다.
 * ConcurrentHashMap은 자바 8 기준으로 CAS(Compare-And-Swap) 알고리즘과
 * 노드(Node)단위의 부분적인 동기화(synchronized)를 사용하기 때문에
 * 스레드 안전성을 보장하면서도 높은 동시 처리 성능을 낼 수 있어 세션 관리용으로 채택했습니다.
 * */
@Slf4j
@Component
public class NotificationWebSocketHandler extends TextWebSocketHandler {

    //Key : userId, Value : WebSocketSession
    //동시성 문제를 해결하기 위해 ConcurrentHashMap 사용
    private final Map<String, WebSocketSession> userSessions = new ConcurrentHashMap<>();

    //클라이언트가 서버에 접속 성공했을 때 실행
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
       //인터셉터에서 담아둔 userId 꺼내기
        String userId = (String) session.getAttributes().get("userId");

        if(userId != null){
            userSessions.put(userId, session);
            log.info("새로운 웹소켓 연결 성공 : 유저ID = {} , 세션ID = {} ", userId, session.getId());
        }
    }

    //클라이언트와 연결이 끊어졌을 때 실행
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status){
        String userId = (String) session.getAttributes().get("userId");
        if(userId != null){
            userSessions.remove(userId);
            log.info("웹소켓 연결 종료 : 세션 ID = {}",session.getId());
        }
    }

    //JSON 변환을 위한 ObjectMapper
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 특정 유저에게 메시지 전송
     * */
    public void sendMessageToUser(String userId, Object data){
        WebSocketSession session = userSessions.get(userId);

        if(session != null && session.isOpen()){
            try{
                //객체를 JSON 문자열로 변환하여 전송
                String payload = objectMapper.writeValueAsString(data);
                session.sendMessage(new TextMessage(payload));
                log.info("메세지 전송 성공 : userId = {}", userId);
            } catch (IOException e) {
                    log.error("메세지 전송 실패 : userId = {} , 원인 = {}", userId, e.getMessage());
            }
        }else {
            log.warn("메세지 전송 실패 : userId = {} (덥속중이 아님)", userId);
        }

    }
}
