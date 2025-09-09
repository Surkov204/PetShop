package question;

import model.Toy;
import service.ToyServiceAi;
import utils.ChatResponseFormatter;

import java.sql.SQLException;
import java.util.List;
import java.io.PrintWriter;
import java.io.StringWriter;

public class PriceHandler implements QuestionHandler {

    @Override
    public boolean canHandle(String question) {
        String q = question.toLowerCase();
        if (q.equals("có") || q.equals("không") || q.equals("yes") || q.equals("no")) return false;
        // Nếu truy vấn có số và có từ so sánh giá thì cũng xử lý
        boolean hasNumber = q.matches(".*\\d+.*");
        boolean hasCompare = q.contains("dưới") || q.contains("trên") || q.contains("bằng") || q.contains("<=") || q.contains(">=") || q.contains("<") || q.contains(">") || q.contains("nhỏ hơn") || q.contains("lớn hơn") || q.contains("ít hơn") || q.contains("nhiều hơn") || q.contains("tối đa") || q.contains("tối thiểu") || q.contains("không quá") || q.contains("không dưới");
        if (hasNumber && hasCompare) return true;
        // Chỉ xử lý các câu hỏi đơn giản về giá
        // Không xử lý câu hỏi phức tạp có thêm tiêu chí khác
        if (q.contains("cho chó") || q.contains("cho mèo") || q.contains("có") || q.contains("mà")) {
            return false; // Để SmartSearchHandler xử lý
        }
        return q.contains("giá") || q.contains("bao nhiêu tiền") || q.contains("rẻ") 
               || q.contains("đắt") || q.contains("tầm trung") || q.contains("cao cấp");
    }

    @Override
    public String handle(String question, service.ToyServiceAi toyService) throws Exception {
        String q = question.toLowerCase();
        // Xử lý đặc biệt cho 'rẻ nhất', 'đắt nhất'
        boolean isDog = q.contains("chó");
        boolean isCat = q.contains("mèo");
        if (q.contains("rẻ nhất")) {
            if (!isDog && !isCat) {
                return "💡 Bạn muốn tìm sản phẩm rẻ nhất cho chó hay mèo?";
            }
            java.util.List<model.Toy> toys;
            if (isDog) {
                toys = toyService.getToysByCategoryId(1);
            } else {
                toys = toyService.getToysByCategoryId(2);
            }
            if (toys.isEmpty()) return "😢 Không tìm thấy sản phẩm nào phù hợp.";
            model.Toy minToy = toys.get(0);
            for (model.Toy t : toys) if (t.getPrice() < minToy.getPrice()) minToy = t;
            java.util.List<model.Toy> result = new java.util.ArrayList<>();
            result.add(minToy);
            return utils.ChatResponseFormatter.formatToyList("SẢN PHẨM RẺ NHẤT", result);
        }
        if (q.contains("đắt nhất")) {
            if (!isDog && !isCat) {
                return "💡 Bạn muốn tìm sản phẩm đắt nhất cho chó hay mèo?";
            }
            java.util.List<model.Toy> toys;
            if (isDog) {
                toys = toyService.getToysByCategoryId(1);
            } else {
                toys = toyService.getToysByCategoryId(2);
            }
            if (toys.isEmpty()) return "😢 Không tìm thấy sản phẩm nào phù hợp.";
            model.Toy maxToy = toys.get(0);
            for (model.Toy t : toys) if (t.getPrice() > maxToy.getPrice()) maxToy = t;
            java.util.List<model.Toy> result = new java.util.ArrayList<>();
            result.add(maxToy);
            return utils.ChatResponseFormatter.formatToyList("SẢN PHẨM ĐẮT NHẤT", result);
        }
        // Regex tìm giá trị số trong câu hỏi
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)(k|nghìn|k\\b|000)?").matcher(q);
        double priceValue = -1;
        if (m.find()) {
            priceValue = Double.parseDouble(m.group(1));
            if (m.group(2) != null && (m.group(2).contains("k") || m.group(2).contains("nghìn"))) {
                priceValue *= 1000;
            }
        }
        // Xác định loại so sánh
        boolean less = q.contains("dưới") || q.contains("<") || q.contains("nhỏ hơn") || q.contains("ít hơn") || q.contains("tối đa") || q.contains("không quá") || q.contains("<=");
        boolean greater = q.contains("trên") || q.contains(">") || q.contains("lớn hơn") || q.contains("nhiều hơn") || q.contains("tối thiểu") || q.contains("không dưới") || q.contains(">=");
        boolean equal = q.contains("bằng") || q.matches(".*= ?\\d+.*");

        if (priceValue > 0 && (less || greater || equal)) {
            java.util.List<model.Toy> toys;
            if (isDog) {
                toys = toyService.getToysByCategoryId(1);
            } else if (isCat) {
                toys = toyService.getToysByCategoryId(2);
            } else {
                toys = toyService.getRandomToys(50); // fallback: lấy 50 sản phẩm ngẫu nhiên để lọc giá
            }
            java.util.List<model.Toy> filtered = new java.util.ArrayList<>();
            for (model.Toy toy : toys) {
                double price = toy.getPrice() * 1000; // nhân 1.000 để ra giá thực tế
                if (less && price <= priceValue) filtered.add(toy);
                else if (greater && price >= priceValue) filtered.add(toy);
                else if (equal && price == priceValue) filtered.add(toy);
            }
            if (filtered.isEmpty()) {
                String cmp = less ? "dưới" : greater ? "trên" : "bằng";
                return "😢 Không tìm thấy sản phẩm nào " + cmp + " " + ((int)priceValue) + "₫.";
            }
            String cmp = less ? "DƯỚI" : greater ? "TRÊN" : "BẰNG";
            return utils.ChatResponseFormatter.formatToyList("SẢN PHẨM " + cmp + " " + ((int)priceValue) + "₫", filtered);
        }

        // Nếu chỉ có số mà không rõ ý định so sánh, hỏi lại
        if (priceValue > 0) {
            return "💡 Bạn muốn tìm sản phẩm giá dưới, trên hay bằng " + ((int)priceValue) + "₫?";
        }

        // Nếu không có số hoặc không rõ ý định, hỏi lại
        if (q.contains("giá") || q.contains("bao nhiêu tiền") || q.contains("rẻ") || q.contains("đắt")) {
            return "💡 Bạn muốn tìm sản phẩm cho chó hay mèo? Giá dưới/trên/bằng bao nhiêu?";
        }

        return "🤖 Bạn muốn tìm sản phẩm giá như thế nào? Ví dụ: 'đồ chơi cho chó dưới 100k', 'sản phẩm cho mèo trên 50k', 'đồ chơi bằng 200k'...";
    }

    @Override
    public java.util.List<model.Toy> getToys(String question, service.ToyServiceAi toyService) throws Exception {
        String q = question.toLowerCase();
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)(k|nghìn|k\\b|000)?").matcher(q);
        double priceValue = -1;
        if (m.find()) {
            priceValue = Double.parseDouble(m.group(1));
            if (m.group(2) != null && (m.group(2).contains("k") || m.group(2).contains("nghìn"))) {
                priceValue *= 1000;
            }
        }
        boolean isDog = q.contains("chó");
        boolean isCat = q.contains("mèo");
        boolean less = q.contains("dưới") || q.contains("<") || q.contains("nhỏ hơn") || q.contains("ít hơn") || q.contains("tối đa") || q.contains("không quá") || q.contains("<=");
        boolean greater = q.contains("trên") || q.contains(">") || q.contains("lớn hơn") || q.contains("nhiều hơn") || q.contains("tối thiểu") || q.contains("không dưới") || q.contains(">=");
        boolean equal = q.contains("bằng") || q.matches(".*= ?\\d+.*");
        java.util.List<model.Toy> toys;
        if (isDog) {
            toys = toyService.getToysByCategoryId(1);
        } else if (isCat) {
            toys = toyService.getToysByCategoryId(2);
        } else {
            toys = toyService.getAllToys();
        }
        java.util.List<model.Toy> filtered = new java.util.ArrayList<>();
        for (model.Toy toy : toys) {
            double price = toy.getPrice() * 1000;
            if (priceValue > 0 && (less || greater || equal)) {
                if (less && price <= priceValue) filtered.add(toy);
                else if (greater && price >= priceValue) filtered.add(toy);
                else if (equal && price == priceValue) filtered.add(toy);
            } else {
                filtered.add(toy);
            }
        }
        return filtered;
    }
}
