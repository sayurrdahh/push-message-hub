package io.github.ydh.push_message_hub.interfaces.web;

import io.github.ydh.push_message_hub.application.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 웹훅(Webhook) : 시스템 사이에서 일어나는 역방향 자동 알림 서비스
 * 상대방 시스템이 특정 조건이 충족되었을 때 내 서버의 url을 호출해줌
 *
 * WebhookController ➡️ NotificationService ➡️ NotificationWebSocketHandler
 * */

@RestController
@RequestMapping("/api/webhook")
@RequiredArgsConstructor
public class WebhookController {

    private final NotificationService notificationService;

    //Postman  테스트용 API : GET /api/webhook/ai-done?userId=testUser01&msg=작업완료
    @GetMapping("/ai-done")
    public ResponseEntity<String> triggerAiResponse (
            @RequestParam String userId,
            @RequestParam String msg
    ){
        //서비스의 알림 발송 로직 호출
        notificationService.notifyAiResponseReady(userId, msg);
        return ResponseEntity.ok("알림 발송 요청 완료");
    }
}
