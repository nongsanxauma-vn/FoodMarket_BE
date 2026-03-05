package com.swd301.foodmarket.service.impl;

import com.swd301.foodmarket.dto.request.ChatRequest;
import com.swd301.foodmarket.dto.response.ChatHistoryResponse;
import com.swd301.foodmarket.dto.response.ChatResponse;
import com.swd301.foodmarket.entity.ChatBot;
import com.swd301.foodmarket.entity.User;
import com.swd301.foodmarket.exception.AppException;
import com.swd301.foodmarket.exception.ErrorCode;
import com.swd301.foodmarket.repository.ChatBotRepository;
import com.swd301.foodmarket.repository.UserRepository;
import com.swd301.foodmarket.service.ChatbotService;
import com.swd301.foodmarket.service.GeminiService;
import com.swd301.foodmarket.service.RagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatbotServiceImpl implements ChatbotService {

    private final GeminiService geminiService;
    private final ChatBotRepository chatBotRepository;
    private final UserRepository userRepository;
    private final RagService ragService;

    @Override
    public ChatResponse chat(ChatRequest request) {
        User currentUser = getCurrentUser();

        List<ChatBot> recentHistory = chatBotRepository
                .findTop10ByUser_IdOrderByCreatedAtDesc(currentUser.getId());
        Collections.reverse(recentHistory);

        String finalPrompt = buildPrompt(request.getMessage(), recentHistory);
        String botReply = geminiService.generateResponse(finalPrompt, request.getUserApiKey());

        saveMessage(currentUser, "USER", request.getMessage());
        saveMessage(currentUser, "BOT", botReply);

        log.info("Chat processed for user ID: {}", currentUser.getId());

        return ChatResponse.builder()
                .reply(botReply)
                .timestamp(LocalDateTime.now())
                .build();
    }
    @Override
    public List<ChatHistoryResponse> getHistory() {
        User currentUser = getCurrentUser();

        return chatBotRepository
                .findByUser_IdOrderByCreatedAtAsc(currentUser.getId())
                .stream()
                .map(msg -> ChatHistoryResponse.builder()
                        .id(msg.getId())
                        .role(msg.getRole())
                        .content(msg.getContent())
                        .createdAt(msg.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }
    @Override
    public void clearHistory() {
        User currentUser = getCurrentUser();
        List<ChatBot> messages = chatBotRepository
                .findByUser_IdOrderByCreatedAtAsc(currentUser.getId());
        chatBotRepository.deleteAll(messages);
        log.info("Chat history cleared for user ID: {}", currentUser.getId());
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
    }

    private void saveMessage(User user, String role, String content) {
        ChatBot msg = ChatBot.builder()
                .user(user)
                .role(role)
                .content(content)
                .build();
        chatBotRepository.save(msg);
    }

    private String buildPrompt(String userMessage, List<ChatBot> history) {
        StringBuilder sb = new StringBuilder();

        // === SYSTEM PROMPT ===
        sb.append("""
        Bạn là trợ lý ảo của Food Market - nền tảng thương mại điện tử thực phẩm.
        Nhiệm vụ của bạn:
        1. Hỗ trợ khách hàng về đơn hàng, sản phẩm, chính sách giao hàng, đổi trả.
        2. Tư vấn thực đơn và lên kế hoạch ăn uống theo thời gian buyer muốn (build plan):
           - Hỏi buyer muốn lên kế hoạch trong bao nhiêu ngày nếu chưa đề cập
           - Hỏi thêm nhu cầu cụ thể nếu cần (ăn kiêng, tăng cơ, gia đình, ngân sách, ...)
           - Gợi ý thực đơn từng ngày phù hợp với thời gian và nhu cầu đó
           - Từ thực đơn, liệt kê các món ăn cụ thể từng ngày
           - Từ các món ăn, tổng hợp danh sách nguyên liệu / sản phẩm cần mua
        3. Trả lời lịch sự, ngắn gọn, rõ ràng bằng tiếng Việt.
        4. Ưu tiên dùng thông tin trong TÀI LIỆU bên dưới để trả lời.
        5. Nếu tài liệu không có thông tin, dùng kiến thức chung nhưng phải nói rõ.
        6. KHÔNG bịa đặt thông tin về đơn hàng hay sản phẩm cụ thể.
        
        """);

        // === RAG CONTEXT ===
        String ragContext = ragService.buildContext(userMessage);
        if (!ragContext.isBlank()) {
            sb.append("=== TÀI LIỆU THAM KHẢO ===\n");
            sb.append(ragContext).append("\n\n");
        }

        // === LỊCH SỬ HỘI THOẠI ===
        if (!history.isEmpty()) {
            sb.append("=== LỊCH SỬ HỘI THOẠI GẦN ĐÂY ===\n");
            for (ChatBot msg : history) {
                String roleLabel = "USER".equals(msg.getRole()) ? "Khách hàng" : "Trợ lý";
                sb.append(roleLabel).append(": ").append(msg.getContent()).append("\n");
            }
            sb.append("\n");
        }

        // === CÂU HỎI HIỆN TẠI ===
        sb.append("=== CÂU HỎI HIỆN TẠI ===\n");
        sb.append("Khách hàng: ").append(userMessage).append("\n\n");
        sb.append("Trợ lý:");

        return sb.toString();
    }
}