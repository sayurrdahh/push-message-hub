package io.github.ydh.push_message_hub.domain.notification;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 알림 데이터를 담을 클래스
 * */

@Getter
@AllArgsConstructor
public class NotificationMessage {
    private String type;
    private String message;
}
