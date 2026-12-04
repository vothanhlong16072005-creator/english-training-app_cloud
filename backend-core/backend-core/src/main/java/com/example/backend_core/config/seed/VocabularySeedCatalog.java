package com.example.backend_core.config.seed;

import java.util.List;

/**
 * Curated vocabulary tracks (filling legacy empty topics #4/#5 and adding 4 modern tracks).
 */
public final class VocabularySeedCatalog {

    private VocabularySeedCatalog() {
    }

    public record WordSeed(
            String word,
            String ipa,
            String translation,
            String example,
            String exampleTranslation
    ) {
    }

    public record TopicSeed(
            String name,
            String description,
            String icon,
            List<WordSeed> words
    ) {
    }

    public static List<TopicSeed> allTopics() {
        return List.of(
                // 1. Động Vật (8 legacy -> 16 total)
                new TopicSeed(
                        "Động Vật",
                        "Từ vựng về các loài động vật trong tự nhiên",
                        "🐾",
                        List.of(
                                w("dog", "/dɒɡ/", "con chó", "The dog is barking.", "Con chó đang sủa."),
                                w("cat", "/kæt/", "con mèo", "My cat sleeps all day.", "Con mèo của tôi ngủ cả ngày."),
                                w("elephant", "/ˈel.ɪ.fənt/", "con voi", "Elephants have good memory.", "Voi có trí nhớ tốt."),
                                w("bird", "/bɜːrd/", "con chim", "The bird is singing.", "Con chim đang hót."),
                                w("fish", "/fɪʃ/", "con cá", "Fish live in water.", "Cá sống dưới nước."),
                                w("lion", "/ˈlaɪ.ən/", "con sư tử", "The lion is the king.", "Sư tử là vua của rừng xanh."),
                                w("rabbit", "/ˈræb.ɪt/", "con thỏ", "Rabbits like carrots.", "Thỏ thích cà rốt."),
                                w("horse", "/hɔːrs/", "con ngựa", "She rides her horse every day.", "Cô ấy cưỡi ngựa mỗi ngày."),
                                w("dolphin", "/ˈdɒl.fɪn/", "cá heo", "Dolphins are remarkably intelligent marine mammals.", "Cá heo là loài động vật biển thông minh đáng kinh ngạc."),
                                w("eagle", "/ˈiː.ɡəl/", "đại bàng", "The eagle soared high above the mountain ridge.", "Con đại bàng sải cánh cao trên rặng núi."),
                                w("penguin", "/ˈpeŋ.ɡwɪn/", "chim cánh cụt", "Penguins huddle together to stay warm in winter.", "Chim cánh cụt tụ lại gần nhau để giữ ấm vào mùa đông."),
                                w("butterfly", "/ˈbʌt.ər.flaɪ/", "con bướm", "A colorful butterfly landed softly on the flower.", "Một con bướm sặc sỡ đậu nhẹ trên bông hoa."),
                                w("tiger", "/ˈtaɪ.ɡər/", "con hổ", "Tigers rely on stealth when hunting at dusk.", "Loài hổ dựa vào sự ẩn nấp khi săn mồi lúc hoàng hôn."),
                                w("turtle", "/ˈtɜːr.təl/", "con rùa", "Sea turtles travel thousands of miles across oceans.", "Rùa biển di chuyển hàng nghìn dặm qua các đại dương."),
                                w("owl", "/aʊl/", "con cú", "The owl is mostly active during quiet nights.", "Chim cú chủ yếu hoạt động vào ban đêm yên tĩnh."),
                                w("kangaroo", "/ˌkæŋ.ɡəˈruː/", "chuột túi", "A kangaroo can leap great distances effortlessly.", "Chuột túi có thể nhảy xa một cách nhẹ nhàng.")
                        )
                ),
                // 2. Trái Cây & Thực Phẩm (7 legacy -> 18 total)
                new TopicSeed(
                        "Trái Cây & Thực Phẩm",
                        "Các loại trái cây, thức ăn và nguyên liệu hàng ngày",
                        "🍎",
                        List.of(
                                w("apple", "/ˈæp.əl/", "quả táo", "An apple a day keeps the doctor away.", "Một quả táo mỗi ngày giúp xa bác sĩ."),
                                w("banana", "/bəˈnɑː.nə/", "quả chuối", "I eat a banana for breakfast.", "Tôi ăn chuối cho bữa sáng."),
                                w("orange", "/ˈɒr.ɪndʒ/", "quả cam", "Orange juice is healthy.", "Nước cam rất tốt cho sức khỏe."),
                                w("mango", "/ˈmæŋ.ɡoʊ/", "quả xoài", "Mangoes are sweet and juicy.", "Xoài ngọt và nhiều nước."),
                                w("strawberry", "/ˈstrɔː.ber.i/", "quả dâu tây", "I love strawberry ice cream.", "Tôi thích kem dâu tây."),
                                w("grape", "/ɡreɪp/", "quả nho", "Grapes can be made into wine.", "Nho có thể làm rượu vang."),
                                w("watermelon", "/ˈwɔː.tər.mel.ən/", "quả dưa hấu", "Watermelon is great in summer.", "Dưa hấu rất ngon vào mùa hè."),
                                w("avocado", "/ˌæv.əˈkɑː.doʊ/", "quả bơ", "Avocado toast is rich in healthy fats.", "Bánh mì nướng bơ rất giàu chất béo tốt."),
                                w("pineapple", "/ˈpaɪnˌæp.əl/", "quả dứa", "Fresh pineapple adds brightness to grilled dishes.", "Dứa tươi tạo vị thanh cho các món nướng."),
                                w("broccoli", "/ˈbrɒk.əl.i/", "bông cải xanh", "Steamed broccoli retains most of its vitamins.", "Bông cải xanh hấp giữ lại phần lớn vitamin."),
                                w("salmon", "/ˈsæm.ən/", "cá hồi", "Grilled salmon pairs nicely with lemon herbs.", "Cá hồi nướng rất hợp với chanh và thảo mộc."),
                                w("beverage", "/ˈbev.ər.ɪdʒ/", "đồ uống", "Sparkling water is a refreshing cold beverage.", "Nước khoáng có ga là đồ uống giải khát dễ chịu."),
                                w("dessert", "/dɪˈzɜːrt/", "món tráng miệng", "Would you like chocolate mousse for dessert?", "Bạn có muốn dùng bánh mousse sô-cô-la tráng miệng không?"),
                                w("ingredient", "/ɪnˈɡriː.di.ənt/", "nguyên liệu", "Always prepare every ingredient before cooking.", "Hãy luôn chuẩn bị sẵn mọi nguyên liệu trước khi nấu."),
                                w("cinnamon", "/ˈsɪn.ə.mən/", "quế", "A pinch of cinnamon warms up morning oatmeal.", "Một chút bột quế giúp yến mạch buổi sáng thơm ấm hơn."),
                                w("garlic", "/ˈɡɑːr.lɪk/", "tỏi", "Roasted garlic gives the soup deep aroma.", "Tỏi nướng tạo hương thơm đậm đà cho món súp."),
                                w("pasta", "/ˈpɑː.stə/", "mì Ý", "Homemade pasta has a wonderfully firm texture.", "Mì Ý làm thủ công có độ dai rất ngon."),
                                w("appetizer", "/ˈæp.ə.taɪ.zər/", "món khai vị", "We ordered spring rolls as a light appetizer.", "Chúng tôi gọi chả giò làm món khai vị nhẹ.")
                        )
                ),
                // 3. Giao Tiếp Cơ Bản (6 legacy -> 18 total)
                new TopicSeed(
                        "Giao Tiếp Cơ Bản",
                        "Từ và mẫu câu giao tiếp thông dụng mỗi ngày",
                        "💬",
                        List.of(
                                w("hello", "/həˈloʊ/", "xin chào", "Hello! How are you?", "Xin chào! Bạn có khỏe không?"),
                                w("thank you", "/θæŋk juː/", "cảm ơn", "Thank you for your help.", "Cảm ơn bạn đã giúp đỡ."),
                                w("sorry", "/ˈsɒr.i/", "xin lỗi", "I am sorry for being late.", "Tôi xin lỗi vì đến muộn."),
                                w("please", "/pliːz/", "làm ơn", "Please help me.", "Làm ơn giúp tôi."),
                                w("goodbye", "/ˌɡʊdˈbaɪ/", "tạm biệt", "Goodbye! See you tomorrow.", "Tạm biệt! Hẹn gặp lại ngày mai."),
                                w("excuse me", "/ɪkˈskjuːz mi/", "xin phép", "Excuse me, where is the bank?", "Xin phép, ngân hàng ở đâu?"),
                                w("appreciate", "/əˈpriː.ʃi.eɪt/", "trân trọng, cảm kích", "I truly appreciate your thoughtful feedback.", "Tôi thực sự trân trọng những góp ý sâu sắc của bạn."),
                                w("clarify", "/ˈklær.ə.faɪ/", "làm rõ", "Could you clarify what you meant earlier?", "Bạn có thể làm rõ ý bạn vừa nói lúc nãy không?"),
                                w("recommend", "/ˌrek.əˈmend/", "gợi ý, đề xuất", "Which local cafe do you recommend around here?", "Bạn gợi ý quán cà phê nào gần khu này?"),
                                w("definitely", "/ˈdef.ə.nət.li/", "chắc chắn rồi", "I will definitely join the study session tonight.", "Tối nay tôi chắc chắn sẽ tham gia buổi học nhóm."),
                                w("polite", "/pəˈlaɪt/", "lịch sự", "Using polite phrases opens warmer conversations.", "Dùng lời nói lịch sự giúp cuộc trò chuyện cởi mở hơn."),
                                w("enthusiastic", "/ɪnˌθuː.ziˈæs.tɪk/", "nhiệt huyết, hào hứng", "She sounded enthusiastic about learning abroad.", "Cô ấy nghe rất hào hứng về việc đi du học."),
                                w("schedule", "/ˈskedʒ.uːl/", "lịch trình", "Let's check our schedule before picking a date.", "Hãy kiểm tra lịch trình trước khi chọn ngày nhé."),
                                w("appointment", "/əˈpɔɪnt.mənt/", "cuộc hẹn", "I have a dental appointment at three sharp.", "Tôi có lịch hẹn nha sĩ lúc đúng ba giờ."),
                                w("compliment", "/ˈkɑːm.plə.mənt/", "lời khen", "Thank you for that kind compliment on my speech.", "Cảm ơn lời khen dễ thương về bài nói của tôi."),
                                w("hesitate", "/ˈhez.ɪ.teɪt/", "ngần ngại", "Never hesitate to ask whenever you feel stuck.", "Đừng bao giờ ngần ngại hỏi bất cứ khi nào bạn thấy bí."),
                                w("agree", "/əˈɡriː/", "đồng ý", "I completely agree with your point of view.", "Tôi hoàn toàn đồng ý với quan điểm của bạn."),
                                w("introduction", "/ˌɪn.trəˈdʌk.ʃən/", "lời giới thiệu", "A concise introduction makes a lasting first impression.", "Lời giới thiệu ngắn gọn tạo ấn tượng đầu tiên khó phai.")
                        )
                ),
                // 4. Công Việc & Nghề Nghiệp (was 0 -> 20 words!)
                new TopicSeed(
                        "Công Việc & Nghề Nghiệp",
                        "Từ vựng chuyên nghiệp cho công sở, phỏng vấn và phát triển sự nghiệp",
                        "💼",
                        List.of(
                                w("colleague", "/ˈkɑːl.iːɡ/", "đồng nghiệp", "My colleagues helped me onboard during week one.", "Đồng nghiệp đã giúp tôi làm quen trong tuần đầu tiên."),
                                w("interview", "/ˈɪn.tər.vjuː/", "buổi phỏng vấn", "Preparation boosts confidence during a technical interview.", "Sự chuẩn bị kỹ giúp tăng tự tin khi phỏng vấn kỹ thuật."),
                                w("resume", "/ˈrez.ə.meɪ/", "sơ yếu lý lịch (CV)", "Highlight measurable impact on your updated resume.", "Hãy nêu bật thành tích đo lường được trong CV mới của bạn."),
                                w("promotion", "/prəˈmoʊ.ʃən/", "sự thăng tiến", "Hard work and teamwork earned her a well-deserved promotion.", "Chăm chỉ và hợp tác giúp cô ấy được thăng chức xứng đáng."),
                                w("deadline", "/ˈded.laɪn/", "hạn chót", "We shipped the release right before Friday's deadline.", "Chúng tôi hoàn thành bản phát hành ngay trước hạn chót thứ Sáu."),
                                w("collaborate", "/kəˈlæb.ə.reɪt/", "hợp tác", "Designers and engineers collaborate daily on the sprint.", "Thiết kế viên và kỹ sư hợp tác mỗi ngày trong sprint."),
                                w("negotiate", "/nɪˈɡoʊ.ʃi.eɪt/", "thương lượng", "Learn to negotiate project timelines politely and clearly.", "Hãy học cách thương lượng tiến độ dự án lịch sự và rõ ràng."),
                                w("presentation", "/ˌprez.ənˈteɪ.ʃən/", "bài thuyết trình", "Clear visuals strengthen every quarterly presentation.", "Hình ảnh minh họa rõ ràng giúp mỗi bài thuyết trình quý ấn tượng hơn."),
                                w("responsibility", "/rɪˌspɑːn.səˈbɪl.ə.ti/", "trách nhiệm", "Leading the cloud rollout is a major responsibility.", "Dẫn dắt triển khai đám mây là một trách nhiệm lớn."),
                                w("qualification", "/ˌkwɑː.lə.fəˈkeɪ.ʃən/", "trình độ chuyên môn", "Experience matters as much as formal qualifications.", "Kinh nghiệm thực tế quan trọng không kém bằng cấp chính quy."),
                                w("feedback", "/ˈfiːd.bæk/", "phản hồi, góp ý", "Constructive feedback helps teams improve continuously.", "Phản hồi mang tính xây dựng giúp cả nhóm tiến bộ liên tục."),
                                w("agenda", "/əˈdʒen.də/", "chương trình cuộc họp", "Sharing the agenda early keeps meetings focused.", "Gửi trước chương trình họp giúp buổi trao đổi đi đúng trọng tâm."),
                                w("client", "/ˈklaɪ.ənt/", "khách hàng", "Listening closely builds long-term trust with each client.", "Lắng nghe kỹ lưỡng tạo dựng niềm tin dài lâu với khách hàng."),
                                w("efficiency", "/ɪˈfɪʃ.ən.si/", "hiệu suất", "Automation noticeably improved our deployment efficiency.", "Tự động hóa đã cải thiện rõ rệt hiệu suất triển khai."),
                                w("milestone", "/ˈmaɪl.stoʊn/", "cột mốc quan trọng", "Passing production testing is our next key milestone.", "Vượt qua kiểm thử môi trường thật là cột mốc tiếp theo."),
                                w("internship", "/ˈɪn.tɜːrn.ʃɪp/", "kỳ thực tập", "His summer internship turned into a full-time offer.", "Kỳ thực tập mùa hè của anh ấy đã chuyển thành lời mời làm chính thức."),
                                w("leadership", "/ˈliː.dər.ʃɪp/", "năng lực lãnh đạo", "Empathetic leadership motivates teams during busy launches.", "Lãnh đạo biết lắng nghe giúp truyền động lực khi ra mắt sản phẩm."),
                                w("salary", "/ˈsæl.ər.i/", "tiền lương", "The package includes a competitive salary and benefits.", "Chế độ đãi ngộ bao gồm mức lương cạnh tranh và phúc lợi."),
                                w("delegate", "/ˈdel.ɪ.ɡeɪt/", "ủy quyền, phân công", "Great managers know how to delegate tasks wisely.", "Quản lý giỏi biết cách phân công công việc hợp lý."),
                                w("freelance", "/ˈfriː.læns/", "làm việc tự do", "Many designers build global portfolios through freelance work.", "Nhiều nhà thiết kế xây dựng hồ sơ toàn cầu qua công việc tự do.")
                        )
                ),
                // 5. Du Lịch (was 0 -> 20 words!)
                new TopicSeed(
                        "Du Lịch",
                        "Từ vựng thiết yếu cho sân bay, khách sạn và khám phá thế giới",
                        "✈️",
                        List.of(
                                w("itinerary", "/aɪˈtɪn.ər.er.i/", "lịch trình chuyến đi", "Let's save a digital copy of our travel itinerary.", "Hãy lưu một bản số hóa lịch trình chuyến đi của chúng ta."),
                                w("boarding pass", "/ˈbɔːr.dɪŋ pæs/", "thẻ lên máy bay", "Keep your passport and boarding pass ready at the gate.", "Hãy chuẩn bị sẵn hộ chiếu và thẻ lên máy bay ở cửa ra."),
                                w("luggage", "/ˈlʌɡ.ɪdʒ/", "hành lý", "Check the weight limit for carry-on luggage.", "Hãy kiểm tra giới hạn cân nặng của hành lý xách tay."),
                                w("reservation", "/ˌrez.ərˈveɪ.ʃən/", "đặt chỗ trước", "I made a hotel reservation near the central station.", "Tôi đã đặt phòng khách sạn gần ga trung tâm."),
                                w("destination", "/ˌdes.tɪˈneɪ.ʃən/", "điểm đến", "Da Nang is a favorite coastal destination all year.", "Đà Nẵng là điểm đến biển được yêu thích quanh năm."),
                                w("currency", "/ˈkɜːr.ən.si/", "tiền tệ", "Exchange a small amount of local currency at the airport.", "Hãy đổi một ít tiền địa phương ngay tại sân bay."),
                                w("customs", "/ˈkʌs.təmz/", "hải quan", "Clearing customs took less than fifteen minutes today.", "Làm thủ tục hải quan hôm nay chỉ mất chưa tới mười lăm phút."),
                                w("departure", "/dɪˈpɑːr.tʃər/", "khởi hành", "Check the screen for any updates on your departure gate.", "Hãy xem màn hình để cập nhật cổng khởi hành của bạn."),
                                w("arrival", "/əˈraɪ.vəl/", "điểm đến / lúc tới nơi", "Our shuttle driver waited right outside the arrival hall.", "Tài xế xe trung chuyển đợi ngay ngoài sảnh đến."),
                                w("accommodation", "/əˌkɑː.məˈdeɪ.ʃən/", "nơi lưu trú", "Book accommodation early during peak holiday seasons.", "Hãy đặt chỗ ở sớm vào các mùa cao điểm du lịch."),
                                w("sightseeing", "/ˈsaɪtˌsiː.ɪŋ/", "ngắm cảnh, tham quan", "We spent Saturday sightseeing around the ancient town.", "Chúng tôi dành cả ngày thứ Bảy tham quan quanh phố cổ."),
                                w("souvenir", "/ˌsuː.vəˈnɪr/", "quà lưu niệm", "Handmade ceramics make a thoughtful travel souvenir.", "Đồ gốm thủ công là món quà lưu niệm rất ý nghĩa."),
                                w("passport", "/ˈpæs.pɔːrt/", "hộ chiếu", "Ensure your passport remains valid for six more months.", "Hãy đảm bảo hộ chiếu còn hạn ít nhất sáu tháng nữa."),
                                w("excursion", "/ɪkˈskɜːr.ʒən/", "chuyến tham quan ngắn", "We booked a half-day boat excursion to the island.", "Chúng tôi đặt chuyến đi thuyền nửa ngày ra đảo."),
                                w("layover", "/ˈleɪ.oʊ.vər/", "thời gian quá cảnh", "We had a three-hour layover in Singapore.", "Chúng tôi có ba tiếng quá cảnh ở Singapore."),
                                w("reception", "/rɪˈsep.ʃən/", "quầy lễ tân", "Ask the hotel reception for an early morning taxi.", "Hãy nhờ lễ tân khách sạn gọi giúp taxi sáng sớm."),
                                w("landmark", "/ˈlænd.mɑːrk/", "địa danh nổi tiếng", "The Dragon Bridge is an iconic landmark in Da Nang.", "Cầu Rồng là một địa danh biểu tượng tại Đà Nẵng."),
                                w("compass", "/ˈkʌm.pəs/", "la bàn", "Mountain hikers still carry a reliable map and compass.", "Người leo núi vẫn mang theo bản đồ và la bàn đáng tin cậy."),
                                w("backpack", "/ˈbæk.pæk/", "ba lô", "A lightweight backpack keeps travel effortless.", "Một chiếc ba lô nhẹ giúp việc di chuyển trở nên nhàn hơn."),
                                w("cruise", "/kruːz/", "chuyến du thuyền", "An evening river cruise offers gorgeous city views.", "Chuyến du thuyền buổi tối ngắm toàn cảnh thành phố tuyệt đẹp.")
                        )
                ),
                // 6. Công Nghệ Thông Tin & AI (NEW)
                new TopicSeed(
                        "Công Nghệ Thông Tin & AI",
                        "Thuật ngữ kỹ thuật phần mềm, điện toán đám mây và trí tuệ nhân tạo",
                        "💻",
                        List.of(
                                w("algorithm", "/ˈæl.ɡə.rɪ.ðəm/", "thuật toán", "This scoring algorithm compares spoken words in real time.", "Thuật toán chấm điểm này so sánh từng từ nói theo thời gian thực."),
                                w("cloud", "/klaʊd/", "điện toán đám mây", "Hosting services in the cloud scales smoothly with demand.", "Triển khai dịch vụ trên đám mây mở rộng mượt mà theo nhu cầu."),
                                w("deployment", "/dɪˈplɔɪ.mənt/", "sự triển khai hệ thống", "Automated deployment reduces manual release errors.", "Triển khai tự động giúp giảm thiểu lỗi phát hành thủ công."),
                                w("latency", "/ˈleɪ.tən.si/", "độ trễ", "Low network latency makes voice feedback feel instant.", "Độ trễ mạng thấp giúp phản hồi giọng nói gần như tức thì."),
                                w("database", "/ˈdeɪ.tə.beɪs/", "cơ sở dữ liệu", "PostgreSQL reliably stores structured learning records.", "PostgreSQL lưu trữ đáng tin cậy dữ liệu học tập có cấu trúc."),
                                w("authentication", "/ɔːˌθen.tɪˈkeɪ.ʃən/", "xác thực người dùng", "JWT authentication protects every private user endpoint.", "Xác thực JWT bảo vệ mọi điểm truy cập riêng tư của người dùng."),
                                w("scalable", "/ˈskeɪ.lə.bəl/", "có khả năng mở rộng", "Stateless APIs make the backend horizontally scalable.", "API phi trạng thái giúp backend dễ dàng mở rộng theo chiều ngang."),
                                w("container", "/kənˈteɪ.nər/", "bộ chứa (Docker)", "Packaging the app in a container guarantees consistent builds.", "Đóng gói ứng dụng bằng container đảm bảo bản dựng đồng nhất."),
                                w("repository", "/rɪˈpɑː.zə.tɔːr.i/", "kho mã nguồn", "Every team member pushes reviewed commits to the repository.", "Mọi thành viên đều đẩy mã đã kiểm duyệt lên kho lưu trữ."),
                                w("bandwidth", "/ˈbænd.wɪdθ/", "băng thông", "Compressing audio saves significant upload bandwidth.", "Nén âm thanh giúp tiết kiệm đáng kể băng thông tải lên."),
                                w("encryption", "/ɪnˈkrɪp.ʃən/", "mã hóa bảo mật", "HTTPS encryption secures credentials during transit.", "Mã hóa HTTPS bảo vệ thông tin đăng nhập trên đường truyền."),
                                w("framework", "/ˈfreɪm.wɜːrk/", "bộ khung phát triển", "Spring Boot is a productive framework for Java microservices.", "Spring Boot là bộ khung năng suất cho microservice Java."),
                                w("debugging", "/ˌdiːˈbʌɡ.ɪŋ/", "gỡ lỗi", "Reading server logs systematically speeds up debugging.", "Đọc nhật ký máy chủ có hệ thống giúp gỡ lỗi nhanh hơn."),
                                w("endpoint", "/ˈend.pɔɪnt/", "điểm cuối API", "Each REST endpoint returns clean JSON responses.", "Mỗi điểm cuối REST trả về dữ liệu JSON rõ ràng."),
                                w("throughput", "/ˈθruː.pʊt/", "thông lượng xử lý", "Caching static assets doubles overall system throughput.", "Bộ nhớ đệm tài nguyên tĩnh giúp tăng gấp đôi thông lượng."),
                                w("microservice", "/ˈmaɪ.kroʊˌsɜːr.vɪs/", "dịch vụ nhỏ độc lập", "Isolating AI transcription into a microservice keeps architecture clean.", "Tách riêng AI phiên âm thành microservice giúp kiến trúc gọn gàng."),
                                w("interface", "/ˈɪn.tər.feɪs/", "giao diện", "A clean interface helps learners focus on speaking practice.", "Giao diện gọn gàng giúp người học tập trung vào luyện nói."),
                                w("pipeline", "/ˈpaɪp.laɪn/", "quy trình tự động (CI/CD)", "Our CI/CD pipeline runs build checks on every push.", "Pipeline CI/CD tự động kiểm tra bản dựng sau mỗi lần đẩy code.")
                        )
                ),
                // 7. Học Tập & Đại Học (NEW)
                new TopicSeed(
                        "Học Tập & Đại Học",
                        "Từ vựng học thuật cho giảng đường, nghiên cứu và tự học hiệu quả",
                        "🎓",
                        List.of(
                                w("curriculum", "/kəˈrɪk.jə.ləm/", "chương trình giảng dạy", "The cloud computing curriculum blends theory and labs.", "Chương trình điện toán đám mây kết hợp lý thuyết và thực hành."),
                                w("scholarship", "/ˈskɑː.lər.ʃɪp/", "học bổng", "She received a merit scholarship for academic excellence.", "Cô ấy nhận được học bổng nhờ thành tích học tập xuất sắc."),
                                w("research", "/ˈriː.sɜːrtʃ/", "nghiên cứu", "Careful research validates technical architecture choices.", "Nghiên cứu kỹ lưỡng giúp kiểm chứng lựa chọn kiến trúc."),
                                w("assignment", "/əˈsaɪn.mənt/", "bài tập được giao", "Submit your weekly lab assignment before midnight.", "Hãy nộp bài thực hành hàng tuần trước nửa đêm."),
                                w("tuition", "/tjuːˈɪʃ.ən/", "học phí", "Need-based grants help cover semester tuition fees.", "Hỗ trợ tài chính giúp trang trải học phí mỗi học kỳ."),
                                w("seminar", "/ˈsem.ə.nɑːr/", "buổi hội thảo chuyên đề", "Students present project demos at Friday's seminar.", "Sinh viên trình bày demo dự án tại buổi hội thảo thứ Sáu."),
                                w("graduate", "/ˈɡrædʒ.u.eɪt/", "tốt nghiệp", "He plans to graduate with honors next summer.", "Anh ấy dự định tốt nghiệp loại giỏi vào mùa hè tới."),
                                w("hypothesis", "/haɪˈpɑː.θə.sɪs/", "giả thuyết", "Test every hypothesis with reproducible experiments.", "Kiểm chứng mọi giả thuyết bằng các thực nghiệm lặp lại được."),
                                w("thesis", "/ˈθiː.sɪs/", "luận văn", "Writing a graduation thesis develops analytical rigor.", "Viết luận văn tốt nghiệp rèn luyện tư duy phân tích chặt chẽ."),
                                w("reference", "/ˈref.ər.əns/", "tài liệu tham khảo", "Always cite credible documentation as a reference.", "Hãy luôn trích dẫn tài liệu chính thống làm nguồn tham khảo."),
                                w("mentor", "/ˈmen.tɔːr/", "người cố vấn", "A supportive mentor accelerates your learning curve.", "Một người cố vấn tận tâm giúp rút ngắn thời gian tiếp thu."),
                                w("transcript", "/ˈtræn.skrɪpt/", "bản ghi chép / bảng điểm", "Synced transcripts help match spoken rhythm with text.", "Bản ghi chép đồng bộ giúp khớp nhịp nói với văn bản."),
                                w("certificate", "/sərˈtɪf.ə.kət/", "chứng chỉ", "Earning a cloud certificate strengthens graduate profiles.", "Đạt chứng chỉ đám mây giúp hồ sơ sinh viên nổi bật hơn."),
                                w("comprehension", "/ˌkɑːm.prɪˈhen.ʃən/", "khả năng đọc hiểu / nghe hiểu", "Daily shadowing boosts listening comprehension rapidly.", "Luyện shadowing mỗi ngày nâng cao khả năng nghe hiểu rất nhanh."),
                                w("pronunciation", "/prəˌnʌn.siˈeɪ.ʃən/", "cách phát âm", "Consistent practice refines vowel pronunciation.", "Luyện tập đều đặn giúp trau chuốt phát âm nguyên âm."),
                                w("articulate", "/ɑːrˈtɪk.jə.leɪt/", "diễn đạt rõ ràng", "Slow pacing helps you articulate every ending sound.", "Tốc độ nói vừa phải giúp bạn phát âm rõ từng âm cuối.")
                        )
                ),
                // 8. Sức Khỏe & Lối Sống (NEW)
                new TopicSeed(
                        "Sức Khỏe & Lối Sống",
                        "Từ vựng về dinh dưỡng, thể chất, thói quen sống cân bằng",
                        "🌿",
                        List.of(
                                w("nutrition", "/njuːˈtrɪʃ.ən/", "dinh dưỡng", "Balanced nutrition supports sustained daily focus.", "Dinh dưỡng cân bằng giúp duy trì sự tập trung suốt ngày dài."),
                                w("hydration", "/haɪˈdreɪ.ʃən/", "sự cấp nước", "Proper hydration prevents midday mental fatigue.", "Uống đủ nước giúp tránh mệt mỏi tinh thần vào giữa ngày."),
                                w("stamina", "/ˈstæm.ə.nə/", "sức bền", "Regular cardio exercise gradually builds physical stamina.", "Tập tim mạch đều đặn giúp tăng dần sức bền thể chất."),
                                w("symptom", "/ˈsɪmp.təm/", "triệu chứng", "Rest early whenever you notice signs of a cold symptom.", "Hãy nghỉ ngơi sớm khi bạn thấy dấu hiệu triệu chứng cảm."),
                                w("prescription", "/prɪˈskrɪp.ʃən/", "đơn thuốc", "Take medication strictly according to the prescription.", "Hãy dùng thuốc đúng theo chỉ dẫn trên đơn thuốc."),
                                w("workout", "/ˈwɜːrk.aʊt/", "buổi tập luyện", "A thirty-minute workout refreshes energy after work.", "Buổi tập ba mươi phút giúp tái tạo năng lượng sau giờ làm."),
                                w("mindfulness", "/ˈmaɪnd.fəl.nəs/", "chánh niệm, sự tĩnh tâm", "Five minutes of mindfulness calms pre-speech anxiety.", "Năm phút tĩnh tâm giúp xoa dịu hồi hộp trước khi thuyết trình."),
                                w("immunity", "/ɪˈmjuː.nə.ti/", "hệ miễn dịch", "Quality sleep naturally strengthens your immunity.", "Giấc ngủ chất lượng củng cố hệ miễn dịch một cách tự nhiên."),
                                w("recovery", "/rɪˈkʌv.ər.i/", "sự phục hồi", "Stretching after runs accelerates muscle recovery.", "Giãn cơ sau khi chạy giúp cơ bắp phục hồi nhanh hơn."),
                                w("posture", "/ˈpɑːs.tʃər/", "tư thế", "Good desk posture protects your neck and back.", "Tư thế ngồi đúng giúp bảo vệ vùng cổ và lưng của bạn."),
                                w("checkup", "/ˈtʃek.ʌp/", "kiểm tra sức khỏe tổng quát", "Schedule an annual health checkup every spring.", "Hãy đặt lịch khám sức khỏe định kỳ vào mỗi mùa xuân."),
                                w("allergy", "/ˈæl.ər.dʒi/", "dị ứng", "Please inform the kitchen about any food allergy.", "Vui lòng báo cho nhà bếp nếu bạn bị dị ứng thực phẩm."),
                                w("fatigue", "/fəˈtiːɡ/", "sự mệt mỏi", "Screen breaks prevent eye strain and mental fatigue.", "Nghỉ giải lao khỏi màn hình giúp tránh mỏi mắt và mệt mỏi."),
                                w("resilient", "/rɪˈzɪl.i.ənt/", "kiên cường, dẻo dai", "Healthy habits build a resilient mind and body.", "Thói quen lành mạnh rèn luyện tinh thần và cơ thể dẻo dai."),
                                w("habit", "/ˈhæb.ɪt/", "thói quen", "Ten minutes of speaking forms a lasting daily habit.", "Mười phút luyện nói tạo nên thói quen bền vững mỗi ngày."),
                                w("wellbeing", "/ˈwelˌbiː.ɪŋ/", "sức khỏe & hạnh phúc toàn diện", "Work-life balance protects long-term wellbeing.", "Cân bằng công việc và cuộc sống bảo vệ sức khỏe lâu dài.")
                        )
                ),
                // 9. Thành Ngữ Giao Tiếp Nâng Cao (NEW)
                new TopicSeed(
                        "Thành Ngữ Giao Tiếp",
                        "Các thành ngữ tiếng Anh tự nhiên giúp giao tiếp như người bản xứ",
                        "✨",
                        List.of(
                                w("break the ice", "/breɪk ði aɪs/", "phá vỡ sự ngại ngùng ban đầu", "A light joke helped break the ice at the workshop.", "Một câu đùa nhẹ nhàng giúp phá vỡ sự ngại ngùng đầu buổi."),
                                w("piece of cake", "/piːs ʌv keɪk/", "dễ như ăn bánh", "After three rehearsals, the presentation felt like a piece of cake.", "Sau ba lần tập dượt, bài thuyết trình trở nên dễ như ăn bánh."),
                                w("on the same page", "/ɑːn ðə seɪm peɪdʒ/", "cùng chung quan điểm / hiểu giống nhau", "Let's recap the plan so everyone stays on the same page.", "Hãy tóm tắt kế hoạch để mọi người cùng chung cách hiểu."),
                                w("hit the nail on the head", "/hɪt ðə neɪl ɑːn ðə hed/", "nói trúng phóc vấn đề", "Your diagnosis hit the nail on the head immediately.", "Chẩn đoán của bạn đã chỉ ra trúng phóc vấn đề ngay lập tức."),
                                w("call it a day", "/kɔːl ɪt ə deɪ/", "tạm nghỉ / kết thúc công việc hôm nay", "All tests passed, so let's call it a day and rest.", "Mọi bài kiểm thử đều đạt rồi, nghỉ tay thôi nào."),
                                w("under the weather", "/ˈʌn.dər ðə ˈweð.ər/", "cảm thấy hơi mệt trong người", "He skipped practice because he felt slightly under the weather.", "Anh ấy nghỉ tập vì cảm thấy hơi mệt trong người."),
                                w("once in a blue moon", "/wʌns ɪn ə bluː muːn/", "rất hiếm khi xảy ra", "We get a snowstorm in this city once in a blue moon.", "Hiếm lắm thành phố này mới có một trận bão tuyết."),
                                w("cost an arm and a leg", "/kɔːst æn ɑːrm ænd ə leɡ/", "đắt cắt cổ", "Last-minute international flights can cost an arm and a leg.", "Vé máy bay quốc tế đặt phút chót có thể đắt cắt cổ."),
                                w("get out of hand", "/ɡet aʊt ʌv hænd/", "vượt ngoài tầm kiểm soát", "Fix small bugs early before technical debt gets out of hand.", "Sửa lỗi nhỏ sớm trước khi nợ kỹ thuật vượt tầm kiểm soát."),
                                w("miss the boat", "/mɪs ðə boʊt/", "lỡ mất cơ hội", "Apply before Friday or you might miss the boat.", "Nộp đơn trước thứ Sáu kẻo bạn lỡ mất cơ hội đấy."),
                                w("speak of the devil", "/spiːk ʌv ðə ˈdev.əl/", "nhắc Tào Tháo, Tào Tháo tới", "Speak of the devil, Liam just walked into the room!", "Vừa nhắc tới xong, Liam vừa bước vào phòng kìa!"),
                                w("time flies", "/taɪm flaɪz/", "thời gian trôi nhanh quá", "Time flies when you enjoy practicing with friends.", "Thời gian trôi thật nhanh khi bạn vui vẻ luyện tập cùng bạn bè."),
                                w("better late than never", "/ˈbet.ər leɪt ðæn ˈnev.ər/", "muộn còn hơn không", "Starting your vocabulary journal today is better late than never.", "Bắt đầu sổ từ vựng hôm nay vẫn muộn còn hơn không."),
                                w("in the long run", "/ɪn ðə lɔːŋ rʌn/", "về lâu dài", "Daily five-minute practice pays off hugely in the long run.", "Luyện tập năm phút mỗi ngày mang lại kết quả lớn về lâu dài.")
                        )
                )
        );
    }

    private static WordSeed w(
            String word,
            String ipa,
            String translation,
            String example,
            String exampleTranslation
    ) {
        return new WordSeed(word, ipa, translation, example, exampleTranslation);
    }
}

