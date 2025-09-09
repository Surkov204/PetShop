package question;

import service.ToyServiceAi;
import java.sql.SQLException;

public class ExceptionHandler implements QuestionHandler {

    @Override
    public boolean canHandle(String question) {
        String q = question.toLowerCase();
        return q.contains("không hiểu") || q.contains("sai") || q.contains("lỗi") || q.contains("lung tung")
            || q.contains("đổi ý") || q.contains("bắt đầu lại") || q.contains("không đủ") || q.contains("sai số lượng")
            || q.contains("rời đi") || q.contains("giữ giỏ") || q.contains("không rõ");
    }

    @Override
    public String handle(String question, ToyServiceAi toyService) throws SQLException {
        String q = question.toLowerCase();
        
        // Xử lý các tình huống khác nhau
        if (q.contains("không hiểu") || q.contains("lung tung")) {
            return "😅 Mình chưa hiểu ý bạn lắm. Bạn đang muốn mua gì cho thú cưng ạ?<br/><br/>" +
                   "💡 <b>Bạn có thể:</b><br/>" +
                   "• Tìm đồ chơi cho chó/mèo<br/>" +
                   "• Xem sản phẩm phổ biến<br/>" +
                   "• Nhận gợi ý sản phẩm<br/>" +
                   "• Hỏi về thanh toán";
        }
        
        if (q.contains("đổi ý") || q.contains("bắt đầu lại")) {
            return "🔄 Không sao nha! Bạn muốn:<br/><br/>" +
                   "• 🛒 Bắt đầu lại từ đầu<br/>" +
                   "• 📝 Sửa giỏ hàng hiện tại<br/>" +
                   "• 🗑️ Xóa tất cả và bắt đầu mới<br/>" +
                   "• 💡 Xem gợi ý sản phẩm khác";
        }
        
        if (q.contains("không đủ") || q.contains("thiếu thông tin")) {
            return "⚠️ Bạn vui lòng cung cấp đầy đủ thông tin để mình có thể hỗ trợ tốt hơn:<br/><br/>" +
                   "📝 <b>Thông tin cần thiết:</b><br/>" +
                   "• Loại sản phẩm bạn muốn mua<br/>" +
                   "• Số lượng cần thiết<br/>" +
                   "• Thông tin giao hàng (nếu đặt hàng)<br/><br/>" +
                   "💡 <b>Ví dụ:</b> \"Mình muốn mua 2 đồ chơi cho chó\"";
        }
        
        if (q.contains("sai số lượng")) {
            return "📦 Bạn cần bao nhiêu cái/bịch/món ạ?<br/><br/>" +
                   "💡 <b>Ví dụ:</b><br/>" +
                   "• \"1 gói Whiskas\"<br/>" +
                   "• \"2 túi cát vệ sinh\"<br/>" +
                   "• \"3 đồ chơi cho chó\"<br/><br/>" +
                   "🛒 Hoặc bạn có thể click nút \"Thêm vào giỏ\" để thêm từng sản phẩm";
        }
        
        if (q.contains("rời đi") || q.contains("giữ giỏ")) {
            return "⏰ Bạn vẫn còn ở đó không ạ?<br/><br/>" +
                   "🛒 Mình có thể giữ giỏ hàng lại cho bạn trong 30 phút.<br/>" +
                   "⏰ Sau đó giỏ hàng sẽ tự động xóa.<br/><br/>" +
                   "💡 <b>Bạn muốn:</b><br/>" +
                   "• 🔄 Tiếp tục mua hàng<br/>" +
                   "• 🧾 Xem giỏ hàng hiện tại<br/>" +
                   "• 🗑️ Xóa giỏ hàng";
        }
        
        if (q.contains("không rõ") || q.contains("gợi ý")) {
            return "😊 Bạn cần mình gợi ý thêm sản phẩm theo:<br/><br/>" +
                   "🐕 <b>Giống thú cưng:</b> Chó, mèo, thú cưng khác<br/>" +
                   "📅 <b>Độ tuổi:</b> Con non, trưởng thành, già<br/>" +
                   "🎯 <b>Mục đích:</b> Đồ chơi, thức ăn, phụ kiện<br/>" +
                   "💰 <b>Ngân sách:</b> Rẻ, tầm trung, cao cấp<br/><br/>" +
                   "💡 <b>Ví dụ:</b> \"Gợi ý đồ chơi cho chó con tầm trung\"";
        }
        
        // Mặc định
        return "🤔 Mình chưa hiểu rõ ý bạn. Bạn có thể:<br/><br/>" +
               "• 🛍️ Tìm sản phẩm cụ thể<br/>" +
               "• 💡 Nhận gợi ý sản phẩm<br/>" +
               "• 🛒 Xem giỏ hàng<br/>" +
               "• 💳 Hỏi về thanh toán<br/>" +
               "• 📞 Liên hệ hỗ trợ";
    }
} 