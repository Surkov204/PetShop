package controller;

import model.ChatHistory;
import service.ToyServiceAi;
import question.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.*;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.util.EntityUtils;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import service.AgenticOrderService;

@WebServlet(name = "ChatController", urlPatterns = {"/chatcontroller"})
public class ChatController extends HttpServlet {

    private final ToyServiceAi toyService = new ToyServiceAi();
    private static final String CHAT_MESSAGES_KEY = "chatMessages";
    private static final String CHAT_CONTEXT_KEY = "chatContext";

    private static final String GEMINI_API_KEY = "AIzaSyDhlRfCYYWPZQ80tfQOqNYrk7Hd4jdgn7o";
    private static final String GEMINI_API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=" + GEMINI_API_KEY;

    private final List<QuestionHandler> handlers = Arrays.asList(
            new GreetingHandler(),
            new SelfIntroductionHandler(), 
            new NewArrivalHandler(), 
            new PopularHandler(),
            new DiscountHandler(),
            new PriceHandler(),
            new SafetyHandler(),
            new CategoryHandler(),
            new PetTypeHandler(),
            new PuppyToyHandler(),
            //new SeniorDogHandler(),
            //new AdultDogHandler(),
            new RecommendationHandler(),
            new BrandHandler(),        
            new SmartSearchHandler(), 
            new DescriptionSearchHandler(), 
            new PlaceOrderAgenticHandler(), 
            new ExceptionHandler(),
            new UnrelatedQuestionHandler()
             // Đưa xuống cuối cùng
    );

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/html; charset=UTF-8");

        HttpSession session = request.getSession(true);
        List<ChatHistory> messages = (List<ChatHistory>) session.getAttribute(CHAT_MESSAGES_KEY);
        if (messages == null) {
            messages = new ArrayList<>();
            session.setAttribute(CHAT_MESSAGES_KEY, messages);

            // Lời chào đầu tiên
            saveMessage(session,
                "Xin chào bạn! Tôi là trợ lý AI chuyên tư vấn đồ chơi cho thú cưng. Bạn cần tôi giúp gì hôm nay?",
                false);
        }

        String userQuestion = request.getParameter("question");
        if (userQuestion == null || userQuestion.trim().isEmpty()) {
            response.getWriter().write("❗ Vui lòng nhập nội dung câu hỏi.");
            return;
        }

        // Debug: Log tất cả parameters nhận được
        System.out.println("[LOG] --- ChatController: BẮT ĐẦU XỬ LÝ REQUEST ---");
        System.out.println("[LOG] Question: '" + userQuestion + "'");
        System.out.println("[LOG] agentic_order_step: " + session.getAttribute("agentic_order_step"));
        System.out.println("[LOG] selectedItems in session: " + session.getAttribute("selectedItems"));
        System.out.println("[LOG] agentic_selected_items: " + session.getAttribute("agentic_selected_items"));
        System.out.println("[LOG] agentic_order_prompt_flag: " + session.getAttribute("agentic_order_prompt_flag"));
        System.out.println("[LOG] chatContext: " + session.getAttribute("chatContext"));
        java.util.Enumeration<String> sessNames2 = session.getAttributeNames();
        while (sessNames2.hasMoreElements()) {
            String sname = sessNames2.nextElement();
            System.out.println("[LOG] [session] " + sname + " = '" + session.getAttribute(sname) + "'");
        }
        
        // Kiểm tra nếu có selectedItems từ sessionStorage
        String selectedItemsParam = request.getParameter("selectedItems");
        if (selectedItemsParam != null && !selectedItemsParam.isEmpty()) {
            session.setAttribute("selectedItems", selectedItemsParam);
            System.out.println("DEBUG: ChatController received selectedItems: " + selectedItemsParam);
        } else {
            System.out.println("DEBUG: ChatController - no selectedItems parameter");
        }
        
        // Debug: Log tất cả parameter names
        java.util.Enumeration<String> paramNames = request.getParameterNames();
        System.out.println("DEBUG: ChatController - All parameter names:");
        while (paramNames.hasMoreElements()) {
            String paramName = paramNames.nextElement();
            String paramValue = request.getParameter(paramName);
            System.out.println("DEBUG:   " + paramName + " = '" + paramValue + "'");
        }

        userQuestion = userQuestion.trim();
        // Giới hạn độ dài câu hỏi
        if (userQuestion.length() > 1000) {
            response.getWriter().write("❗ Độ dài tin nhắn quá lớn (tối đa 1000 ký tự). Vui lòng chia nhỏ câu hỏi.");
            return;
        }
        saveMessage(session, userQuestion, true);

        String aiResponse;
        try {
            aiResponse = handleUserQuestion(request, session, userQuestion);
            System.out.println("[LOG] --- ChatController: KẾT THÚC handleUserQuestion ---");
            System.out.println("[LOG] AI Response: " + aiResponse);
            System.out.println("[LOG] agentic_order_step (sau handle): " + session.getAttribute("agentic_order_step"));
            System.out.println("[LOG] selectedItems in session (sau handle): " + session.getAttribute("selectedItems"));
            System.out.println("[LOG] agentic_selected_items (sau handle): " + session.getAttribute("agentic_selected_items"));
        } catch (Exception e) {
            e.printStackTrace();
            aiResponse = "❌ INTERNAL: " + e.getClass().getSimpleName()
               + " – " + e.getMessage();       // trả về cho bạn xem tạm
        }

        saveMessage(session, aiResponse, false);
        PrintWriter out = response.getWriter();
        out.print(aiResponse);
        out.flush();
    }

    private String handleUserQuestion(HttpServletRequest request, HttpSession session, String userQuestion)
            throws SQLException, Exception {

        if (!toyService.testConnection()) {
            return "🚧 Hệ thống đang bảo trì. Vui lòng quay lại sau.";
        }

        // CHỈ updateContext khi KHÔNG ở flow agentic order
        if (session.getAttribute("agentic_order_step") == null) {
            updateContext(session, userQuestion);
        }
        String response = processUserQuestion(request, userQuestion, session);

        if (shouldUseAI(response, userQuestion)) {
            String aiReply = getAIResponse(userQuestion);
            return combineResponses(response, aiReply);
        }

        return response;
    }

    // Sửa lại: truyền session vào processUserQuestion
    private String processUserQuestion(HttpServletRequest request, String question, HttpSession session) throws SQLException, Exception {
        String qLower = question.toLowerCase();
        // Nếu người dùng muốn reset context
        if (qLower.contains("khác") || qLower.contains("mới") || qLower.contains("thay đổi") || qLower.contains("reset") || qLower.contains("làm lại") || qLower.contains("bắt đầu lại")) {
            session.removeAttribute(CHAT_CONTEXT_KEY);
        }
        // Nếu nhận được agenticOrderPrompt, chuyển sang flow agentic order
        String agenticPrompt = request.getParameter("agenticOrderPrompt");
        if (agenticPrompt != null && agenticPrompt.equals("1")) {
            session.setAttribute("agentic_order_step", "awaiting_confirm");
            session.setAttribute("agentic_order_prompt_flag", true);
        }
        // Nếu đang ở flow agentic order thì chỉ gọi AgenticOrderService
        if (session.getAttribute("agentic_order_step") != null) {
            String result = service.AgenticOrderService.processAgenticOrder(question, session);
            // Nếu flow order kết thúc (không còn agentic_order_step), reset context luôn
            if (session.getAttribute("agentic_order_step") == null) {
                session.removeAttribute(CHAT_CONTEXT_KEY);
            }
            return result;
        }
        // Lấy context tạm thời từ session (chỉ dùng cho gợi ý sản phẩm, không dùng cho flow order)
        Map<String, Object> context = (Map<String, Object>) session.getAttribute(CHAT_CONTEXT_KEY);
        // Ưu tiên SmartSearchHandler nếu có thể kết hợp context (chỉ khi KHÔNG ở flow order)
        for (question.QuestionHandler handler : handlers) {
            if (handler instanceof question.SmartSearchHandler) {
                String smartQ = question;
                if (context != null) {
                    String petType = (String) context.get("petType");
                    String desc = (String) context.get("desc");
                    if (petType != null && !smartQ.toLowerCase().contains("chó") && !smartQ.toLowerCase().contains("mèo")) {
                        smartQ = petType + " " + smartQ;
                    }
                    if (desc != null && !smartQ.toLowerCase().contains(desc)) {
                        smartQ = smartQ + " " + desc;
                    }
                }
                if (handler.canHandle(smartQ)) {
                    String response = handler.handle(smartQ, toyService);
                    if (response != null && !response.trim().isEmpty() && !response.contains("không tìm thấy")) {
                        return response;
                    }
                }
            }
        }
        // Gọi lần lượt các handler còn lại
        for (question.QuestionHandler handler : handlers) {
            if (!(handler instanceof question.SmartSearchHandler)) {
                if (handler.canHandle(question)) {
                    String response = handler.handle(question, toyService);
                    if (response != null && !response.trim().isEmpty()) {
                        // Nếu handler trả về hỏi lại về loại thú cưng, mà context đã có, tự động trả lời lại
                        if ((response.contains("cho chó hay mèo") || response.contains("cho chó hoặc mèo")) && context != null) {
                            String petType = (String) context.get("petType");
                            if (petType != null) {
                                String newQ = petType + " " + question;
                                String autoResponse = handler.handle(newQ, toyService);
                                if (autoResponse != null && !autoResponse.trim().isEmpty() && !autoResponse.contains("cho chó hay mèo")) {
                                    return autoResponse;
                                }
                            }
                        }
                        return response;
                    }
                }
            }
        }
        // Nếu vẫn không có kết quả, hỏi lại người dùng về loại thú cưng nếu context cũng chưa có
        if (context == null || context.get("petType") == null) {
            return "💡 Bạn muốn tìm cho chó hay mèo?";
        }
        return "😔 Không tìm thấy sản phẩm nào phù hợp với yêu cầu của bạn.";
    }

    private void updateContext(HttpSession session, String question) {
        Map<String, Object> context = (Map<String, Object>) session.getAttribute(CHAT_CONTEXT_KEY);
        if (context == null) {
            context = new HashMap<>();
            session.setAttribute(CHAT_CONTEXT_KEY, context);
        }
        String q = question.toLowerCase();
        // Lưu loại thú cưng
        if (q.contains("chó")) context.put("petType", "chó");
        if (q.contains("mèo")) context.put("petType", "mèo");
        // Lưu tiêu chí giá
        if (q.contains("dưới")) context.put("price", "dưới");
        if (q.contains("trên")) context.put("price", "trên");
        if (q.contains("bằng")) context.put("price", "bằng");
        // Lưu mô tả
        if (q.contains("mềm")) context.put("desc", "mềm");
        if (q.contains("an toàn")) context.put("desc", "an toàn");
        if (q.contains("gặm")) context.put("desc", "gặm");
        if (q.contains("bóng")) context.put("desc", "bóng");
        if (q.contains("trí tuệ")) context.put("desc", "trí tuệ");
        // ... mở rộng thêm các tiêu chí khác nếu muốn ...
    }

    private boolean shouldUseAI(String businessResponse, String question) {
        return  question.split("\\s+").length > 15;
    }

    private String combineResponses(String business, String ai) {
        StringBuilder sb = new StringBuilder();
        if (!business.contains("Xin lỗi")) sb.append(business).append("<br/><br/>");
        sb.append("🤖 ").append(ai);
        return sb.toString();
    }

    private String getAIResponse(String userQuestion) {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            JsonObject part = new JsonObject();
            part.addProperty("text", "Trả lời ngắn gọn bằng tiếng Việt: " + userQuestion);
            JsonArray parts = new JsonArray();
            parts.add(part);

            JsonObject message = new JsonObject();
            message.add("parts", parts);

            JsonArray contents = new JsonArray();
            contents.add(message);

            JsonObject requestBody = new JsonObject();
            requestBody.add("contents", contents);

            HttpPost post = new HttpPost(GEMINI_API_URL);
            post.setHeader("Content-Type", "application/json; charset=UTF-8");
            post.setEntity(new StringEntity(requestBody.toString(), "UTF-8"));

            String result = EntityUtils.toString(client.execute(post).getEntity(), "UTF-8");

            JsonObject json = JsonParser.parseString(result).getAsJsonObject();
            JsonArray candidates = json.getAsJsonArray("candidates");
            if (candidates != null && !candidates.isEmpty()) {
                JsonObject content = candidates.get(0).getAsJsonObject().getAsJsonObject("content");
                JsonArray responseParts = content.getAsJsonArray("parts");
                if (responseParts != null && !responseParts.isEmpty()) {
                    return responseParts.get(0).getAsJsonObject().get("text").getAsString();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "⚠️ Không thể kết nối AI. Vui lòng thử lại.";
        }
        return "⚠️ Không thể lấy phản hồi từ AI.";
    }

    private void saveMessage(HttpSession session, String message, boolean isUser) {
        if (session == null) return;

        message = message.replace("\n", "<br/>");
        List<ChatHistory> messages = (List<ChatHistory>) session.getAttribute(CHAT_MESSAGES_KEY);
        if (messages == null) {
            messages = new ArrayList<>();
            session.setAttribute(CHAT_MESSAGES_KEY, messages);
        }

        messages.add(new ChatHistory(message, isUser));
    }
    
    private HttpSession getCurrentSession() {
        // TODO: Implement proper session retrieval
        // This is a placeholder - in a real implementation, you'd need to pass session context
        return null;
    }

    // Helper: nhận diện danh sách random (ví dụ: getRandomToys)
    private boolean isRandomToys(java.util.List<model.Toy> toys) {
        return toys.size() >= 40; // hoặc logic khác tùy bạn
    }
}