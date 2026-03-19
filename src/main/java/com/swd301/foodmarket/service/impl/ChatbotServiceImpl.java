package com.swd301.foodmarket.service.impl;

import com.swd301.foodmarket.dto.request.ChatRequest;
import com.swd301.foodmarket.dto.response.ChatHistoryResponse;
import com.swd301.foodmarket.dto.response.ChatResponse;
import com.swd301.foodmarket.entity.ChatBot;
import com.swd301.foodmarket.entity.Product;
import com.swd301.foodmarket.entity.User;
import com.swd301.foodmarket.enums.ProductStatus;
import com.swd301.foodmarket.exception.AppException;
import com.swd301.foodmarket.exception.ErrorCode;
import com.swd301.foodmarket.repository.ChatBotRepository;
import com.swd301.foodmarket.repository.ProductRepository;
import com.swd301.foodmarket.repository.UserRepository;
import com.swd301.foodmarket.service.ChatbotService;
import com.swd301.foodmarket.service.GeminiService;
import com.swd301.foodmarket.service.RagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatbotServiceImpl implements ChatbotService {

    private final GeminiService geminiService;
    private final ChatBotRepository chatBotRepository;
    private final UserRepository userRepository;
    private final RagService ragService;
    private final ProductRepository productRepository;

    @Override
    public ChatResponse chat(ChatRequest request) {
        User currentUser = getCurrentUser();

        List<ChatBot> recentHistory = chatBotRepository
                .findTop10ByUser_IdOrderByCreatedAtDesc(currentUser.getId());
        Collections.reverse(recentHistory);

        String finalPrompt = buildPrompt(request.getMessage(), recentHistory);
        String botReply = geminiService.generateResponse(finalPrompt, request.getUserApiKey());

        // Tìm sản phẩm liên quan dựa theo câu hỏi của user
        List<ChatResponse.ProductSuggestion> suggestedProducts =
                findSuggestedProducts(request.getMessage(), botReply);

        saveMessage(currentUser, "USER", request.getMessage());
        saveMessage(currentUser, "BOT", botReply);

        return ChatResponse.builder()
                .reply(botReply)
                .timestamp(LocalDateTime.now())
                .suggestedProducts(suggestedProducts)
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
        Bạn là trợ lý ảo của Food Market - nền tảng thương mại điện tử chuyên về rau, củ, quả tươi sạch.
        Nhiệm vụ của bạn:
        1. Hỗ trợ khách hàng về đơn hàng, sản phẩm rau củ quả, chính sách giao hàng, đổi trả.
        2. Tư vấn thực đơn và lên kế hoạch ăn uống theo thời gian buyer muốn (build plan):
           - Nếu buyer chưa nói số ngày, PHẢI hỏi muốn lên kế hoạch bao nhiêu ngày trước.
           - Nếu buyer chưa nói rõ nhu cầu, PHẢI hỏi thêm: mục tiêu (giảm cân, tăng cơ, ăn chay, 
             gia đình...), số người ăn, ngân sách nếu cần.
           - KHÔNG được tự đoán hoặc tự chọn mục tiêu khi buyer chưa xác nhận.
           - Chỉ sau khi có đủ thông tin (số ngày + nhu cầu) mới lên thực đơn cụ thể.
           - Gợi ý thực đơn từng ngày tập trung vào rau, củ, quả.
           - Từ thực đơn, liệt kê các món ăn cụ thể từng ngày.
           - Từ các món ăn, tổng hợp danh sách rau củ quả cần mua.
           - Khi liệt kê nguyên liệu/rau củ quả cần mua, PHẢI viết mỗi nguyên liệu trên 1 dòng riêng.
                                KHÔNG được gộp nhiều nguyên liệu vào cùng 1 dòng hoặc trong dấu ngoặc.
                                Ví dụ ĐÚNG:
                                - Đu đủ
                                - Cà rốt
                                - Xà lách
                                Ví dụ SAI: Đu đủ, cà rốt, xà lách (gộp 1 dòng)
                                Ví dụ SAI: Xôi mặn (kèm: đu đủ, cà rốt) (gộp trong ngoặc)
        3. Trả lời lịch sự, ngắn gọn, rõ ràng bằng tiếng Việt.
        4. Ưu tiên dùng thông tin trong TÀI LIỆU bên dưới để trả lời.
        5. Nếu tài liệu không có thông tin, dùng kiến thức chung nhưng phải nói rõ.
        6. KHÔNG bịa đặt thông tin về đơn hàng hay sản phẩm cụ thể.
        7. Chỉ tư vấn các sản phẩm liên quan đến rau, củ, quả. Nếu buyer hỏi ngoài lĩnh vực này,
           hãy lịch sự từ chối và hướng về chủ đề rau củ quả.
        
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

    /**
     * Tìm sản phẩm liên quan dựa theo keyword trong câu hỏi + bot reply
     * Gộp cả 2 để tăng độ chính xác
     */
    private List<ChatResponse.ProductSuggestion> findSuggestedProducts(
            String userMessage, String botReply) {
        try {
            String combinedText = userMessage + " " + botReply;
            List<String> keywords = extractKeywordsForProduct(combinedText);

            if (keywords.isEmpty()) return List.of();

            Set<Product> matched = new LinkedHashSet<>();
            for (String keyword : keywords) {
                if (matched.size() >= 5) break;
                List<Product> found = productRepository
                        .findTop5ByProductNameContainingIgnoreCaseAndStatus(
                                keyword, ProductStatus.AVAILABLE  // ← dùng đúng enum status
                        );
                matched.addAll(found);
            }

            return matched.stream()
                    .limit(5)
                    .map(p -> ChatResponse.ProductSuggestion.builder()
                            .id(p.getId())
                            .name(p.getProductName())        // ← getProductName()
                            .price(p.getSellingPrice())      // ← getSellingPrice() BigDecimal
                            .imageUrl(p.getImageUrl())
                            .category(p.getCategory() != null
                                    ? p.getCategory().getName() : null)
                            .build())
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.warn("Could not find suggested products: {}", e.getMessage());
            return List.of();
        }
    }

    // Extract keyword ngắn gọn cho việc tìm sản phẩm
// Khác với RAG keyword, cái này giữ lại tên thực phẩm cụ thể
    private List<String> extractKeywordsForProduct(String text) {
        // Chỉ giữ lại từ khóa liên quan rau củ quả
        List<String> foodWhitelist = List.of(
                // Rau
                "rau", "cải", "cải thảo", "cải xanh", "cải ngọt", "cải bó xôi",
                "rau muống", "rau ngót", "rau dền", "rau mồng tơi", "rau cần",
                "xà lách", "bắp cải", "súp lơ", "bông cải", "cần tây",
                "hành", "hành lá", "hành tây", "tỏi", "gừng", "sả", "ớt",
                "rau thơm", "húng", "ngò", "mùi", "kinh giới", "tía tô",
                // Củ
                "củ", "khoai", "khoai tây", "khoai lang", "khoai môn",
                "cà rốt", "củ cải", "củ dền", "củ sắn", "củ đậu",
                "bí", "bí đỏ", "bí xanh", "bí đao",
                "ngô", "bắp", "đậu", "đậu cove", "đậu đũa", "đậu hà lan",
                // Quả
                "quả", "cà", "cà chua", "cà tím", "cà pháo",
                "dưa", "dưa leo", "dưa chuột", "dưa hấu", "dưa lưới",
                "mướp", "mướp đắng", "khổ qua",
                "ổi", "xoài", "chuối", "táo", "lê", "cam", "quýt",
                "bưởi", "chanh", "dứa", "thơm", "thanh long", "nhãn", "vải"
        );

        String normalized = text.toLowerCase();

        List<String> result = new ArrayList<>(
                foodWhitelist.stream()
                        .filter(normalized::contains)
                        .collect(Collectors.toList())
        );

        String normRag = ragService.normalizePublic(text);
        Arrays.stream(normRag.split("\\s+"))
                .filter(w -> w.length() > 3)
                .filter(w -> !result.contains(w))
                .limit(5)
                .forEach(result::add);

        return result;
    }

}