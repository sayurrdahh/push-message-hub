package io.github.ydh.push_message_hub.application;

import io.github.ydh.push_message_hub.domain.notification.NotificationMessage;
import io.github.ydh.push_message_hub.interfaces.web.NotificationWebSocketHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationWebSocketHandler webSocketHandler;

    /**
     * AI 챗봇 응답 완료시 호출될 메서드 (예시)
     * */
    public void notifyAiResponseReady(String userId, String resultMessage){
        log.info("AI 응답 완료 이벤트 발생 -> 유저 {} 에게 알림 발송", userId);
        NotificationMessage message = new NotificationMessage("AI_RESPONSE", resultMessage);
        webSocketHandler.sendMessageToUser(userId, message);
    }

    /**
     * 시스템 긴급 공지 등 전체 발송이 필요할 때 사용하는 메서드(확장 예시)
     * */
    public void notifyAllUsers(String alertMessage){
        //실제 구현 시 handler 에 전체 세션을 순회하며 메시지를 쏘는 메서드 추가
    }


}
