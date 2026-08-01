package com.example.data

import com.example.audio.Note
import com.example.audio.Notes

enum class Subject(val displayName: String, val icon: String) {
    ALL("Tất Cả", "📚"),
    MUSIC("Âm Nhạc", "🎵"),
    ENGLISH("Tiếng Anh", "🔤"),
    MATH_SCIENCE("Toán & Khoa Học", "🔬"),
    HISTORY_CULTURE("Lịch Sử & Văn Hóa", "🇻🇳")
}

enum class GradeLevel(val displayName: String) {
    ALL("Tất Cả Lớp"),
    PRIMARY("Tiểu Học (Lớp 1-5)"),
    MIDDLE("THCS (Lớp 6-9)"),
    HIGH("THPT (Lớp 10-12)")
}

data class QuizQuestion(
    val id: Int,
    val title: String,
    val subject: Subject,
    val gradeLevel: GradeLevel,
    val notes: List<Note>,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val hint: String
)

// =========================================================================
// EASY QUESTION DATA ARRAY FOR TEACHERS & EDITORS (GIÁO VIÊN DỄ THAY ĐỔI)
// =========================================================================
val QUIZ_DATA = listOf(
    // 1. Trong Cơm - Folk Culture
    QuizQuestion(
        id = 1,
        title = "Nghe giai điệu dân ca Bắc Ninh vui tươi này và đoán tên bài hát:",
        subject = Subject.HISTORY_CULTURE,
        gradeLevel = GradeLevel.PRIMARY,
        notes = listOf(
            Note("G4", Notes.G4, 250),
            Note("A4", Notes.A4, 250),
            Note("C5", Notes.C5, 250),
            Note("A4", Notes.A4, 250),
            Note("G4", Notes.G4, 300),
            Note("E4", Notes.E4, 200),
            Note("G4", Notes.G4, 400),
            Note("REST", Notes.REST, 150),
            Note("C5", Notes.C5, 250),
            Note("D5", Notes.D5, 250),
            Note("E5", Notes.E5, 400)
        ),
        options = listOf("Trống Cơm", "Lý Cây Bông", "Cò Lả", "Bắc Kim Thang"),
        correctIndex = 0,
        explanation = "'Trống Cơm' là bài hát Dân ca Quan họ Bắc Ninh quen thuộc với nhịp điệu dí dỏm, nhắc đến hình ảnh trống cơm, con tôm, con cá...",
        hint = "Gợi ý: Bài hát nhắc đến 'Tình bằng có cái trống cơm, khen ai khéo vỗ...'"
    ),

    // 2. ABC Song - English
    QuizQuestion(
        id = 2,
        title = "Nghe giai điệu Tiếng Anh này và đoán tên bài học Bảng Chữ Cái:",
        subject = Subject.ENGLISH,
        gradeLevel = GradeLevel.PRIMARY,
        notes = listOf(
            Note("C4", Notes.C4, 250),
            Note("C4", Notes.C4, 250),
            Note("G4", Notes.G4, 250),
            Note("G4", Notes.G4, 250),
            Note("A4", Notes.A4, 250),
            Note("A4", Notes.A4, 250),
            Note("G4", Notes.G4, 500),
            Note("F4", Notes.F4, 250),
            Note("F4", Notes.F4, 250),
            Note("E4", Notes.E4, 250),
            Note("E4", Notes.E4, 250),
            Note("D4", Notes.D4, 250),
            Note("D4", Notes.D4, 250),
            Note("C4", Notes.C4, 500)
        ),
        options = listOf("Numbers Song", "The Alphabet Song (ABC)", "Old MacDonald", "Baby Shark"),
        correctIndex = 1,
        explanation = "Đây là giai điệu 'The Alphabet Song' (Bài hát Bảng chữ cái ABC) giúp học sinh ghi nhớ 26 chữ cái Tiếng Anh một cách sinh động.",
        hint = "Gợi ý: A-B-C-D-E-F-G, H-I-J-K-L-M-N-O-P..."
    ),

    // 3. Fur Elise - Music / Western Classics
    QuizQuestion(
        id = 3,
        title = "Đoạn nhạc Piano lãng mạn kinh điển này là tác phẩm nào của Beethoven?",
        subject = Subject.MUSIC,
        gradeLevel = GradeLevel.MIDDLE,
        notes = listOf(
            Note("E5", Notes.E5, 200),
            Note("DS5", Notes.DS5, 200),
            Note("E5", Notes.E5, 200),
            Note("DS5", Notes.DS5, 200),
            Note("E5", Notes.E5, 200),
            Note("B4", Notes.B4, 200),
            Note("D5", Notes.D5, 200),
            Note("C5", Notes.C5, 200),
            Note("A4", Notes.A4, 400)
        ),
        options = listOf("Sonata Ánh Trăng", "Gửi Elise (Für Elise)", "Thư Gửi Người Yêu", "Hành Khúc Thổ Nhĩ Kỳ"),
        correctIndex = 1,
        explanation = "'Für Elise' (Gửi Elise) do Ludwig van Beethoven sáng tác năm 1810 là một trong những bản nhạc Piano phổ biến nhất thế giới.",
        hint = "Gợi ý: Tên tác phẩm có từ 'Elise' - bản Bagatelle Số 25 viết ở giọng La thứ."
    ),

    // 4. Đội Ca - History & School
    QuizQuestion(
        id = 4,
        title = "Nghe giai điệu truyền thống tự hào này và cho biết tên bài hát:",
        subject = Subject.HISTORY_CULTURE,
        gradeLevel = GradeLevel.MIDDLE,
        notes = listOf(
            Note("G4", Notes.G4, 300),
            Note("C5", Notes.C5, 300),
            Note("E5", Notes.E5, 300),
            Note("G5", Notes.G5, 400),
            Note("E5", Notes.E5, 200),
            Note("F5", Notes.F5, 200),
            Note("E5", Notes.E5, 200),
            Note("D5", Notes.D5, 400),
            Note("C5", Notes.C5, 400)
        ),
        options = listOf("Đội Ca (Cùng Nhau Ta Đi Lên)", "Quốc Ca", "Bác Hồ Người Cho Em Tất Cả", "Tiến Lên Đoàn Viên"),
        correctIndex = 0,
        explanation = "'Đội Ca' (Cùng Nhau Ta Đi Lên) do nhạc sĩ Phong Nhã sáng tác năm 1950, là bài hát chính thức của Đội TNTP Hồ Chí Minh.",
        hint = "Gợi ý: 'Cùng nhau ta đi lên theo bước đoàn thanh niên đi, khơi cùng yêu Tổ quốc...'"
    ),

    // 5. Happy Birthday - English & Music
    QuizQuestion(
        id = 5,
        title = "Lắng nghe giai điệu và đoán tên bài hát chúc mừng quen thuộc toàn cầu:",
        subject = Subject.ENGLISH,
        gradeLevel = GradeLevel.PRIMARY,
        notes = listOf(
            Note("C4", Notes.C4, 200),
            Note("C4", Notes.C4, 200),
            Note("D4", Notes.D4, 400),
            Note("C4", Notes.C4, 400),
            Note("F4", Notes.F4, 400),
            Note("E4", Notes.E4, 800),
            Note("C4", Notes.C4, 200),
            Note("C4", Notes.C4, 200),
            Note("D4", Notes.D4, 400),
            Note("C4", Notes.C4, 400),
            Note("G4", Notes.G4, 400),
            Note("F4", Notes.F4, 800)
        ),
        options = listOf("Jingle Bells", "Happy Birthday To You", "We Wish You A Merry Christmas", "If You're Happy"),
        correctIndex = 1,
        explanation = "'Happy Birthday To You' ra đời năm 1893 bởi hai chị em Mildred & Patty Hill, là bài hát tiếng Anh được hát nhiều nhất thế giới.",
        hint = "Gợi ý: Bài hát luôn xuất hiện trong các buổi tiệc sinh nhật có bánh ngọt và nến!"
    ),

    // 6. Song of Pi - Math & Science
    QuizQuestion(
        id = 6,
        title = "Giai điệu vui tươi này dùng để ghi nhớ hằng số Toán học nổi tiếng nào (3.14159...)?",
        subject = Subject.MATH_SCIENCE,
        gradeLevel = GradeLevel.MIDDLE,
        notes = listOf(
            Note("E4", Notes.E4, 250),
            Note("G4", Notes.G4, 250),
            Note("A4", Notes.A4, 250),
            Note("C5", Notes.C5, 350),
            Note("B4", Notes.B4, 250),
            Note("G4", Notes.G4, 250),
            Note("A4", Notes.A4, 450)
        ),
        options = listOf("Số Euler (e)", "Hằng số Pi (π)", "Căn bậc hai của 2", "Tỉ lệ vàng Phi (φ)"),
        correctIndex = 1,
        explanation = "Hằng số Pi (π ≈ 3.14159) biểu thị tỉ số giữa chu vi hình tròn và đường kính của nó. Ngày số Pi thế giới được kỷ niệm vào 14/3.",
        hint = "Gợi ý: Hằng số tính chu vi và diện tích hình tròn!"
    ),

    // 7. Ngày Tết Quê Em - Music / Culture
    QuizQuestion(
        id = 7,
        title = "Giai điệu rộn ràng này gợi nhớ đến ngày lễ truyền thống lớn nhất năm của Việt Nam:",
        subject = Subject.HISTORY_CULTURE,
        gradeLevel = GradeLevel.PRIMARY,
        notes = listOf(
            Note("C5", Notes.C5, 200),
            Note("C5", Notes.C5, 200),
            Note("C5", Notes.C5, 200),
            Note("G4", Notes.G4, 200),
            Note("A4", Notes.A4, 200),
            Note("C5", Notes.C5, 400),
            Note("D5", Notes.D5, 200),
            Note("E5", Notes.E5, 400)
        ),
        options = listOf("Ngày Tết Quê Em", "Mùa Xuân Trên Thành Phố", "Đi Học", "Chị Hằng Rằm Tháng Tám"),
        correctIndex = 0,
        explanation = "'Ngày Tết Quê Em' do nhạc sĩ Từ Huy sáng tác với câu điệp khúc 'Tết Tết Tết Tết đến rồi' mang đến không khí xuân rộn ràng.",
        hint = "Gợi ý: 'Tết Tết Tết Tết đến rồi, Tết đến trong tim mọi người...'"
    ),

    // 8. Twinkle Star - Music & Primary English
    QuizQuestion(
        id = 8,
        title = "Nghe giai điệu và đoán tên bài hát ngắm bầu trời đêm lấp lánh:",
        subject = Subject.MUSIC,
        gradeLevel = GradeLevel.PRIMARY,
        notes = listOf(
            Note("C4", Notes.C4, 300),
            Note("C4", Notes.C4, 300),
            Note("G4", Notes.G4, 300),
            Note("G4", Notes.G4, 300),
            Note("A4", Notes.A4, 300),
            Note("A4", Notes.A4, 300),
            Note("G4", Notes.G4, 600)
        ),
        options = listOf("Chú Mèo Con", "Ngôi Sao Nhỏ Lấp Lánh (Twinkle Twinkle Little Star)", "Mặt Trời Mọc", "Mưa Rơi"),
        correctIndex = 1,
        explanation = "'Twinkle, Twinkle, Little Star' phổ nhạc bài thơ nước Anh thế kỷ 19, giúp thiếu nhi yêu thích âm nhạc và thiên văn học.",
        hint = "Gợi ý: 'Twinkle twinkle little star, how I wonder what you are...'"
    ),

    // 9. Lý Cây Bông - Folk Music
    QuizQuestion(
        id = 9,
        title = "Giai điệu dân ca Nam Bộ nhẹ nhàng, ngộ nghĩnh này có tên là gì?",
        subject = Subject.HISTORY_CULTURE,
        gradeLevel = GradeLevel.MIDDLE,
        notes = listOf(
            Note("D4", Notes.D4, 250),
            Note("F4", Notes.F4, 250),
            Note("G4", Notes.G4, 250),
            Note("A4", Notes.A4, 250),
            Note("C5", Notes.C5, 400),
            Note("A4", Notes.A4, 250),
            Note("G4", Notes.G4, 400)
        ),
        options = listOf("Lý Cây Bông", "Lý Chiều Chiều", "Dạ Cổ Hoài Lang", "Lý Đất Giồng"),
        correctIndex = 0,
        explanation = "'Lý Cây Bông' là điệu Lý dân gian Nam Bộ tả các loài hoa xinh đẹp như bông xanh, bông trắng, bông hường...",
        hint = "Gợi ý: 'Bông xanh bông trắng rồi lại bông hường ô mấy lăm xang...'"
    ),

    // 10. Jingle Bells - English & World Music
    QuizQuestion(
        id = 10,
        title = "Giai điệu Tiếng Anh Giáng Sinh rộn rã tiếng chuông tuần lộc kéo xe tuyết:",
        subject = Subject.ENGLISH,
        gradeLevel = GradeLevel.PRIMARY,
        notes = listOf(
            Note("E4", Notes.E4, 200),
            Note("E4", Notes.E4, 200),
            Note("E4", Notes.E4, 400),
            Note("E4", Notes.E4, 200),
            Note("E4", Notes.E4, 200),
            Note("E4", Notes.E4, 400),
            Note("E4", Notes.E4, 200),
            Note("G4", Notes.G4, 200),
            Note("C4", Notes.C4, 300),
            Note("D4", Notes.D4, 100),
            Note("E4", Notes.E4, 800)
        ),
        options = listOf("Jingle Bells", "Silent Night", "Joy To The World", "Deck The Halls"),
        correctIndex = 0,
        explanation = "'Jingle Bells' viết bởi James Lord Pierpont năm 1857, là bài hát Giáng Sinh tiếng Anh nổi tiếng nhất mọi thời đại.",
        hint = "Gợi ý: 'Jingle bells, jingle bells, jingle all the way!'"
    )
)
