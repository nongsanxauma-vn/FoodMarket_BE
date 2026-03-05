package com.swd301.foodmarket.config;

import com.swd301.foodmarket.entity.User;
import com.swd301.foodmarket.exception.AppException;
import com.swd301.foodmarket.exception.ErrorCode;
import com.swd301.foodmarket.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebSocketAuthChannelInterceptor implements ChannelInterceptor {

    private final JwtDecoder customJwtDecoder;
    private final UserRepository userRepository;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {

            String authHeader = accessor.getFirstNativeHeader("Authorization");

            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                try {
                    Jwt jwt = customJwtDecoder.decode(token);
                    String email = jwt.getSubject();

                    User user = userRepository.findByEmail(email)
                            .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

                    // Dùng lambda Principal, getName() = userId
                    // => convertAndSendToUser("3",...) khớp với client subscribe /user/3/queue/messages
                    String userId = user.getId().toString();
                    accessor.setUser(() -> userId);

                    log.info("WebSocket CONNECT | email={} | userId={}", email, userId);

                } catch (Exception e) {
                    log.warn("WebSocket CONNECT - JWT invalid: {}", e.getMessage());
                }
            } else {
                log.warn("WebSocket CONNECT - Missing Authorization header");
            }
        }

        return message;
    }
}