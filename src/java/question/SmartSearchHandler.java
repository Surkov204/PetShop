package question;

import model.Toy;
import service.ToyServiceAi;
import utils.ChatResponseFormatter;
import java.util.*;

public class SmartSearchHandler implements QuestionHandler {
    private static final Set<String> CHEAP_KEYWORDS = new HashSet<>(Arrays.asList("rẻ", "giá rẻ", "giá thấp", "bình dân", "tiết kiệm"));
    private static final Set<String> DOG_KEYWORDS = new HashSet<>(Arrays.asList("chó", "cún", "cún cưng", "cún con"));
    private static final Set<String> CAT_KEYWORDS = new HashSet<>(Arrays.asList("mèo", "mèo cưng", "cat"));
    private static final Set<String> STOP_WORDS = DescriptionSearchHandler.STOP_WORDS;

    @Override
    public boolean canHandle(String question) {
        String q = question.toLowerCase().trim();
        // Nếu có số, để PriceHandler xử lý
        if (q.matches(".*\\d+.*")) return false;
        // Nếu chỉ là 'có', 'không', 'yes', 'no' thì KHÔNG canHandle (ưu tiên agentic handler)
        if (q.equals("có") || q.equals("không") || q.equals("yes") || q.equals("no")) return false;
        // Loại trừ các câu hỏi về đặt hàng, mua hàng, giúp đặt hàng
        String[] onlyOrderWords = {"đặt hàng", "mua hàng", "đặt", "mua", "thanh toán", "chốt"};
        String qNoSpace = q.replaceAll("\\s+", "");
        for (String w : onlyOrderWords) {
            if (q.equals(w) || qNoSpace.equals(w.replaceAll("\\s+", ""))) return false;
        }
        // Chỉ xử lý các câu hỏi tìm kiếm sản phẩm
        return true;
    }

    @Override
    public String handle(String question, ToyServiceAi toyService) throws Exception {
        String q = question.toLowerCase();
        List<Toy> allToys = toyService.getRandomToys(200);
        List<String> matchedCriteria = new ArrayList<>();
        boolean filterByDog = containsAny(q, DOG_KEYWORDS);
        boolean filterByCat = containsAny(q, CAT_KEYWORDS);
        boolean filterByCheap = containsAny(q, CHEAP_KEYWORDS);
        Set<String> descKeywords = new HashSet<>();
        String[] words = q.split("\\s+");
        for (String word : words) {
            word = word.toLowerCase();
            if (word.length() > 2 && !STOP_WORDS.contains(word) && !CHEAP_KEYWORDS.contains(word) && !DOG_KEYWORDS.contains(word) && !CAT_KEYWORDS.contains(word)) {
                descKeywords.add(word);
            }
        }
        // Gom tiêu chí
        int totalCriteria = 0;
        if (filterByDog) matchedCriteria.add("cho chó");
        if (filterByDog) totalCriteria++;
        if (filterByCat) matchedCriteria.add("cho mèo");
        if (filterByCat) totalCriteria++;
        double cheapThreshold = 0;
        if (filterByCheap) {
            for (Toy t : allToys) cheapThreshold += t.getPrice();
            cheapThreshold = cheapThreshold / allToys.size();
            matchedCriteria.add("giá rẻ");
            totalCriteria++;
        }
        matchedCriteria.addAll(descKeywords);
        totalCriteria += descKeywords.size();
        // Tính số tiêu chí match cho từng toy
        Map<Toy, Integer> toyMatchCount = new HashMap<>();
        Map<Toy, Boolean> toyPerfectAnd = new HashMap<>();
        for (Toy toy : allToys) {
            int match = 0;
            if (filterByDog && toy.getCategoryId() == 1) match++;
            if (filterByCat && toy.getCategoryId() == 2) match++;
            if (filterByCheap && toy.getPrice() <= cheapThreshold) match++;
            int descMatch = 0;
            for (String keyword : descKeywords) {
                if ((toy.getName() != null && toy.getName().toLowerCase().contains(keyword)) ||
                    (toy.getDescription() != null && toy.getDescription().toLowerCase().contains(keyword))) {
                    match++;
                    descMatch++;
                }
            }
            if (match > 0) {
                toyMatchCount.put(toy, match);
                // Đánh dấu true nếu toy match TẤT CẢ descKeywords (AND)
                toyPerfectAnd.put(toy, descKeywords.isEmpty() ? false : (descMatch == descKeywords.size()));
            }
        }
        if (toyMatchCount.isEmpty()) {
            return "😔 Không tìm thấy sản phẩm nào phù hợp với yêu cầu của bạn.";
        }
        List<Toy> finalList = new ArrayList<>();
        // Ưu tiên sản phẩm match tất cả tiêu chí (AND), sau đó mới đến các sản phẩm match từng phần (OR)
        List<Toy> perfectAndList = new ArrayList<>();
        List<Toy> partialList = new ArrayList<>();
        for (Map.Entry<Toy, Integer> entry : toyMatchCount.entrySet()) {
            Toy toy = entry.getKey();
            if (toyPerfectAnd.getOrDefault(toy, false) && entry.getValue() == totalCriteria) {
                perfectAndList.add(toy);
            } else {
                partialList.add(toy);
            }
        }
        // Sắp xếp perfectAndList theo số match giảm dần, rồi partialList cũng vậy
        perfectAndList.sort((a, b) -> Integer.compare(toyMatchCount.get(b), toyMatchCount.get(a)));
        partialList.sort((a, b) -> Integer.compare(toyMatchCount.get(b), toyMatchCount.get(a)));
        finalList.addAll(perfectAndList);
        finalList.addAll(partialList);
        // Tiêu đề
        String title;
        if (matchedCriteria.size() == 1) {
            String crit = matchedCriteria.get(0);
            if (crit.equals("cho chó")) title = "ĐỒ CHƠI CHO CHÓ";
            else if (crit.equals("cho mèo")) title = "ĐỒ CHƠI CHO MÈO";
            else if (crit.equals("giá rẻ")) title = "ĐỒ CHƠI GIÁ RẺ";
            else title = "Tìm thấy sản phẩm phù hợp với từ khóa: " + crit;
        } else if (matchedCriteria.size() > 1) {
            title = "Tìm thấy sản phẩm phù hợp với các tiêu chí: " + String.join(", ", matchedCriteria);
        } else {
            title = "Tìm thấy sản phẩm phù hợp";
        }
        String response = ChatResponseFormatter.formatToyList(title, finalList);
        return response;
    }

    @Override
    public java.util.List<model.Toy> getToys(String question, service.ToyServiceAi toyService) throws Exception {
        String q = question.toLowerCase();
        boolean isDog = q.contains("chó");
        boolean isCat = q.contains("mèo");
        if (isDog) {
            return toyService.getToysByCategoryId(1); // lấy tất cả sản phẩm cho chó
        } else if (isCat) {
            return toyService.getToysByCategoryId(2); // lấy tất cả sản phẩm cho mèo
        } else {
            return toyService.getAllToys(); // lấy tất cả sản phẩm
        }
    }

    private boolean containsAny(String text, Set<String> keywords) {
        for (String k : keywords) {
            if (text.contains(k)) return true;
        }
        return false;
    }
} 