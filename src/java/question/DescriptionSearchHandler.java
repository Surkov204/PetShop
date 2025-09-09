package question;

import model.Toy;
import service.ToyServiceAi;
import utils.ChatResponseFormatter;
import java.sql.SQLException;
import java.util.*;

public class DescriptionSearchHandler implements QuestionHandler {
    
    // Danh sách từ thừa cần loại bỏ
public static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
    // Đại từ - nhân xưng
    "tôi", "bạn", "anh", "chị", "em", "chúng", "ta", "họ", "mình", "nó", "ai", "gì", "nào", "đó", "kia",
    // Trợ từ, liên từ
    "là", "thì", "mà", "và", "nhưng", "hoặc", "còn", "nếu", "vì", "nên", "do", "với", "cho", "để", "bởi", "khi", "như",
    // Trạng từ, phó từ
    "đã", "sẽ", "đang", "vừa", "rồi", "nữa", "luôn", "thường", "đôi", "khi", "vẫn", "chưa", "cũng", "đều", "chỉ",
    // Từ phủ định, xác nhận
    "không", "chưa", "có", "được", "phải", "bị", "đúng", "sai", "dễ", "khó", "nhé", "nhỉ", "thật",
    // Từ định hướng không mang nghĩa tìm kiếm
    "ở", "trong", "trên", "dưới", "ngoài", "bên", "giữa", "kế", "cạnh", "sát", "gần", "xa", "về", "từ", "đến", "ra", "vào",
    // Các từ bổ nghĩa không cần thiết
    "một", "cái", "chiếc", "loại", "dạng", "kiểu", "thứ", "này", "kia", "đó", "ấy", "nào", "mỗi", "các", "mọi", "tất", "cả",
    // Từ lặp lại, cảm thán
    "cùng", "nhau", "thôi", "xong", "thế", "vậy", "ơ", "à", "ừ", "ừm", "ờ", "ồ", "hả", "hơ", "ha", "ơ", "á", "ơi",
    // Một số từ thông dụng trong hội thoại, blog
    "ok", "yeah", "vâng", "dạ", "ừm", "ờm", "haha", "hic", "zzz", "lol", "hihi", "à nha", "nha", "nghe", "xem", "thấy", "biết",
    // Các biến thể từ đặc biệt
    "gì", "cái", "đó", "kia", "này", "ấy", "rồi", "luôn", "vậy", "thế", "thôi", "đồ",
    // Bổ sung các từ chung chung về sản phẩm
    "chơi", "cho", "dành", "với", "của", "đến", "tới", "hay", "cần", "phù hợp", "dùng", "tìm", "mua", "bán", "tặng", "lấy", "cần mua", "phù", "hợp"
));

    
    @Override
    public boolean canHandle(String question) {
        
        String q = question.toLowerCase();
        
        if (q.equals("có") || q.equals("không") || q.equals("yes") || q.equals("no")) return false;

        if (q.contains("đặt hàng") || q.contains("muốn đặt") || q.contains("mua hàng") ||
            q.contains("thanh toán") || q.contains("chốt đơn") || q.contains("đặt đơn") ||
            q.contains("đặt") || q.contains("mua") || q.contains("chốt")) {
            return false;
        }

        // Loại trừ các câu hỏi về sản phẩm mới, phổ biến, khuyến mãi
        if (q.contains("mới về") || q.contains("sản phẩm mới") || q.contains("đồ chơi mới") ||
            q.contains("vừa nhập") || q.contains("new arrival")) {
            return false; // Để NewArrivalHandler xử lý
        }
        
        if (q.contains("phổ biến") || q.contains("bán chạy") || q.contains("được ưa chuộng")) {
            return false; // Để PopularHandler xử lý
        }
        
        if (q.contains("giảm giá") || q.contains("khuyến mãi") || q.contains("sale")) {
            return false; // Để DiscountHandler xử lý
        }

        // Không xử lý câu hỏi phức tạp có nhiều tiêu chí
        if (q.contains("rẻ") && q.contains("chó")) return false;
        if (q.contains("rẻ") && q.contains("mèo")) return false;
        if (q.contains("an toàn") && q.contains("chó")) return false;
        if (q.contains("an toàn") && q.contains("mèo")) return false;
        
        String[] words = q.split("\\s+");
        int meaningfulWords = 0;
        
        for (String word : words) {
            if (word.length() >= 2 && !STOP_WORDS.contains(word)) {
                meaningfulWords++;
            }
        }
        
        boolean canHandle = meaningfulWords >= 1;
        System.out.println("[DescriptionSearchHandler] canHandle: " + question + " -> " + canHandle + " (meaningful words: " + meaningfulWords + ")");
        return canHandle;
    }
    
    @Override
    public String handle(String question, ToyServiceAi toyService) throws Exception {
        System.out.println("[DescriptionSearchHandler] handle: " + question);
        
        // Tách từ và loại bỏ stop words
        String[] allWords = question.toLowerCase().split("\\s+");
        List<String> meaningfulWords = new ArrayList<>();
        
        for (String word : allWords) {
            if (word.length() >= 3 && !STOP_WORDS.contains(word)) {
                meaningfulWords.add(word);
            }
        }
        
        System.out.println("[DescriptionSearchHandler] meaningful words: " + meaningfulWords);
        
        if (meaningfulWords.isEmpty()) {
            return "😔 Vui lòng nhập từ khóa cụ thể hơn để tôi có thể tìm kiếm sản phẩm phù hợp.";
        }
        
        // Tìm kiếm sản phẩm với từng từ có nghĩa
        Set<Toy> foundToys = new LinkedHashSet<>(); // Dùng Set để tránh trùng lặp
        List<String> matchedKeywords = new ArrayList<>(); // Chỉ lưu từ khóa thực sự match
        for (String word : meaningfulWords) {
            // Chỉ match từ đầy đủ trong tên/mô tả (word boundary)
            List<Toy> toys = new ArrayList<>();
            for (Toy toy : toyService.getRandomToys(200)) {
                String name = toy.getName().toLowerCase();
                String desc = toy.getDescription() != null ? toy.getDescription().toLowerCase() : "";
                if (name.matches(".*\\b" + java.util.regex.Pattern.quote(word) + "\\b.*") ||
                    desc.matches(".*\\b" + java.util.regex.Pattern.quote(word) + "\\b.*")) {
                    toys.add(toy);
                }
            }
            if (!toys.isEmpty()) {
                foundToys.addAll(toys); // Set sẽ tự loại trùng
                matchedKeywords.add(word); // Chỉ thêm từ khóa nếu có sản phẩm match
            }
        }
        
        if (foundToys.isEmpty()) {
            return "😔 Không tìm thấy sản phẩm nào phù hợp với từ khóa: " + 
                   String.join(", ", meaningfulWords) + "\n\n" +
                   "💡 Gợi ý: Thử từ khóa khác hoặc hỏi 'đồ chơi rẻ nhất', 'sản phẩm mới về'...";
        }
        
        // Sử dụng formatter để tạo response
        List<Toy> toyList = new ArrayList<>(foundToys); // Set -> List để giữ unique
        String response = ChatResponseFormatter.formatToyList(
            "Tìm thấy sản phẩm phù hợp với từ khóa: " + String.join(", ", matchedKeywords), 
            toyList
        );
        
        System.out.println("[DescriptionSearchHandler] response length: " + response.length());
        return response;
    }

    @Override
    public java.util.List<model.Toy> getToys(String question, service.ToyServiceAi toyService) throws Exception {
        return toyService.searchToysByDescription(question);
    }
} 