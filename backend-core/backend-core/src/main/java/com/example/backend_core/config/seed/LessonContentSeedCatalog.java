package com.example.backend_core.config.seed;

import java.util.List;

/**
 * Curated lesson metadata upgrades, broken-lesson replacements, and starter sentence scripts.
 */
public final class LessonContentSeedCatalog {

    private LessonContentSeedCatalog() {
    }

    public record SentenceSeed(
            String content,
            double startTime,
            double endTime,
            String ipa,
            String translation
    ) {
    }

    public record LessonSeed(
            Long targetLegacyId,
            String legacyVideoIdToReplace,
            String title,
            String description,
            String youtubeUrl,
            String videoId,
            String level,
            String category,
            List<SentenceSeed> sentences
    ) {
    }

    public record LegacyMetadataPatch(
            String videoId,
            String cleanTitle,
            String level,
            String category
    ) {
    }

    public static List<LegacyMetadataPatch> legacyMetadataPatches() {
        return List.of(
                new LegacyMetadataPatch(
                        "6d5mIROxrKA",
                        "The Surprise Birthday Party | Easy English Listening",
                        "A2",
                        "Daily Conversation"
                ),
                new LegacyMetadataPatch(
                        "yHNOHXFbP78",
                        "Talking about your childhood | Real Easy English",
                        "A2",
                        "Daily Conversation"
                ),
                new LegacyMetadataPatch(
                        "8uFBMD23d5k",
                        "The power of pepper | BBC 6 Minute English",
                        "B1",
                        "BBC 6 Minute English"
                ),
                new LegacyMetadataPatch(
                        "osDr7To4Ml4",
                        "What is she like? | Easy English Conversations Ep. 16",
                        "A2",
                        "Daily Conversation"
                ),
                new LegacyMetadataPatch(
                        "Co2PDurt7YE",
                        "Bad Bunny's Super Bowl show | BBC Learning English",
                        "B2",
                        "BBC News"
                ),
                new LegacyMetadataPatch(
                        "d0GKyzG9OWA",
                        "Talking about socialising | Real Easy English",
                        "B1",
                        "Daily Conversation"
                )
        );
    }

    /**
     * Replaces broken/duplicate empty lessons (#1, #2, #6) in-place so existing FKs remain intact.
     */
    public static List<LessonSeed> brokenLessonReplacements() {
        return List.of(
                new LessonSeed(
                        1L,
                        "dQw4w9WgXcQ",
                        "How to introduce yourself | Easy English Conversations Ep. 1",
                        "Learn natural greetings and self-introduction phrases for everyday English conversations.",
                        "https://www.youtube.com/watch?v=I_tRSrPru94",
                        "I_tRSrPru94",
                        "A1",
                        "Daily Conversation",
                        List.of(
                                new SentenceSeed("Hello, it is really nice to meet you today.", 1.0, 4.5, "/həˈloʊ ɪt ɪz ˈrɪəli naɪs tuː miːt juː təˈdeɪ/", "Xin chào, hôm nay thật vui khi được gặp bạn."),
                                new SentenceSeed("Hi there, my name is Sarah and I am from London.", 4.6, 8.8, "/haɪ ðɛr maɪ neɪm ɪz ˈsærə ænd aɪ æm frʌm ˈlʌndən/", "Chào bạn, tên tôi là Sarah và tôi đến từ London."),
                                new SentenceSeed("Where are you from originally?", 9.0, 12.0, "/wɛr ɑːr juː frʌm əˈrɪdʒɪnəli/", "Nguyên quán của bạn ở đâu vậy?"),
                                new SentenceSeed("I grew up in Da Nang, Vietnam, and moved here last year.", 12.2, 16.5, "/aɪ ɡruː ʌp ɪn dɑː nɑːŋ vjɛtˈnɑːm ænd muːvd hɪr læst jɪr/", "Tôi lớn lên ở Đà Nẵng, Việt Nam và chuyển tới đây năm ngoái."),
                                new SentenceSeed("What do you do for a living?", 16.7, 19.8, "/wʌt duː juː duː fɔːr ə ˈlɪvɪŋ/", "Bạn đang làm công việc gì vậy?"),
                                new SentenceSeed("I work as a software engineer at a technology company.", 20.0, 24.4, "/aɪ wɜːrk æz ə ˈsɔːftwɛr ˌɛndʒɪˈnɪr æt ə tɛkˈnɑːlədʒi ˈkʌmpəni/", "Tôi làm kỹ sư phần mềm tại một công ty công nghệ."),
                                new SentenceSeed("That sounds really exciting and challenging.", 24.6, 28.0, "/ðæt saʊndz ˈrɪəli ɪkˈsaɪtɪŋ ænd ˈtʃælɪndʒɪŋ/", "Nghe thật thú vị và đầy thử thách đó."),
                                new SentenceSeed("What do you usually do in your free time?", 28.2, 31.8, "/wʌt duː juː ˈjuːʒuəli duː ɪn jʊr friː taɪm/", "Bạn thường làm gì vào thời gian rảnh?"),
                                new SentenceSeed("I enjoy reading books and practicing English speaking every morning.", 32.0, 36.8, "/aɪ ɪnˈdʒɔɪ ˈriːdɪŋ bʊks ænd ˈpræktɪsɪŋ ˈɪŋɡlɪʃ ˈspiːkɪŋ ˈɛvri ˈmɔːrnɪŋ/", "Tôi thích đọc sách và luyện nói tiếng Anh mỗi buổi sáng."),
                                new SentenceSeed("It was great talking with you. Let's stay in touch!", 37.0, 41.2, "/ɪt wʌz ɡreɪt ˈtɔːkɪŋ wɪð juː lɛts steɪ ɪn tʌtʃ/", "Rất vui được trò chuyện với bạn. Hãy giữ liên lạc nhé!")
                        )
                ),
                new LessonSeed(
                        2L,
                        "vLUKMeGi02A",
                        "Talking about your daily routine | Easy English Conversations Ep. 4",
                        "Practice describing morning habits, study schedules, and evening routines clearly.",
                        "https://www.youtube.com/watch?v=bq6GBbh3uhU",
                        "bq6GBbh3uhU",
                        "A1",
                        "Daily Conversation",
                        List.of(
                                new SentenceSeed("I usually wake up at six thirty every weekday morning.", 1.0, 5.2, "/aɪ ˈjuːʒuəli weɪk ʌp æt sɪks ˈθɜːrti ˈɛvri ˈwiːkdeɪ ˈmɔːrnɪŋ/", "Tôi thường thức dậy lúc sáu giờ rưỡi vào các sáng trong tuần."),
                                new SentenceSeed("After brushing my teeth, I make a cup of black coffee.", 5.4, 9.6, "/ˈæftər ˈbrʌʃɪŋ maɪ tiːθ aɪ meɪk ə kʌp ʌv blæk ˈkɔːfi/", "Sau khi đánh răng, tôi pha một tách cà phê đen."),
                                new SentenceSeed("Then I spend twenty minutes listening to an English podcast.", 9.8, 14.2, "/ðɛn aɪ spɛnd ˈtwɛnti ˈmɪnɪts ˈlɪsənɪŋ tuː æn ˈɪŋɡlɪʃ ˈpɑːdkæst/", "Sau đó tôi dành hai mươi phút nghe podcast tiếng Anh."),
                                new SentenceSeed("I leave home around eight o'clock to catch the morning bus.", 14.4, 18.8, "/aɪ liːv hoʊm əˈraʊnd eɪt əˈklɑːk tuː kætʃ ðə ˈmɔːrnɪŋ bʌs/", "Tôi rời nhà khoảng tám giờ để bắt chuyến xe buýt buổi sáng."),
                                new SentenceSeed("My classes start at eight thirty and finish before noon.", 19.0, 23.2, "/maɪ ˈklæsɪz stɑːrt æt eɪt ˈθɜːrti ænd ˈfɪnɪʃ bɪˈfɔːr nuːn/", "Lớp học của tôi bắt đầu lúc tám giờ rưỡi và kết thúc trước trưa."),
                                new SentenceSeed("At lunchtime, I normally eat with my teammates in the cafeteria.", 23.4, 28.0, "/æt ˈlʌntʃtaɪm aɪ ˈnɔːrməli iːt wɪð maɪ ˈtiːmmeɪts ɪn ðə ˌkæfəˈtɪriə/", "Vào giờ ăn trưa, tôi thường ăn cùng các bạn trong căng tin."),
                                new SentenceSeed("In the afternoon, I review my notes and complete coding tasks.", 28.2, 32.8, "/ɪn ði ˌæftərˈnuːn aɪ rɪˈvjuː maɪ noʊts ænd kəmˈpliːt ˈkoʊdɪŋ tæsks/", "Vào buổi chiều, tôi xem lại ghi chú và hoàn thành bài tập lập trình."),
                                new SentenceSeed("I go for a short run in the park to clear my mind.", 33.0, 37.2, "/aɪ ɡoʊ fɔːr ə ʃɔːrt rʌn ɪn ðə pɑːrk tuː klɪr maɪ maɪnd/", "Tôi chạy bộ một vòng ngắn trong công viên cho đầu óc thư thái."),
                                new SentenceSeed("Before going to bed, I always prepare my checklist for tomorrow.", 37.4, 42.0, "/bɪˈfɔːr ˈɡoʊɪŋ tuː bɛd aɪ ˈɔːlweɪz prɪˈpɛr maɪ ˈtʃɛklɪst fɔːr təˈmɑːroʊ/", "Trước khi đi ngủ, tôi luôn chuẩn bị danh sách việc cần làm cho ngày mai.")
                        )
                ),
                new LessonSeed(
                        6L,
                        "yHNOHXFbP78",
                        "Saying where you are from | Easy English Conversations Ep. 2",
                        "Talk naturally about hometowns, countries, travel experiences, and cultural backgrounds.",
                        "https://www.youtube.com/watch?v=31y2Bq1RYQA",
                        "31y2Bq1RYQA",
                        "A2",
                        "Travel & Lifestyle",
                        List.of(
                                new SentenceSeed("Excuse me, do you mind if I sit at this table?", 1.0, 4.8, "/ɪkˈskjuːz miː duː juː maɪnd ɪf aɪ sɪt æt ðɪs ˈteɪbəl/", "Xin lỗi, bạn có phiền nếu tôi ngồi ở bàn này không?"),
                                new SentenceSeed("Not at all, please have a seat!", 5.0, 7.6, "/nɑːt æt ɔːl pliːz hæv ə siːt/", "Không phiền chút nào, mời bạn ngồi nhé!"),
                                new SentenceSeed("I noticed your accent. Are you visiting from overseas?", 7.8, 11.8, "/aɪ ˈnoʊtɪst jʊr ˈæksɛnt ɑːr juː ˈvɪzɪtɪŋ frʌm ˌoʊvərˈsiːz/", "Tôi nghe giọng bạn khá lạ. Bạn từ nước ngoài sang du lịch phải không?"),
                                new SentenceSeed("Yes, I arrived two days ago from Hanoi for a conference.", 12.0, 16.4, "/jɛs aɪ əˈraɪvd tuː deɪz əˈɡoʊ frʌm hæˈnɔɪ fɔːr ə ˈkɑːnfərəns/", "Đúng rồi, tôi mới từ Hà Nội bay sang hai ngày trước để dự hội thảo."),
                                new SentenceSeed("How are you finding the weather and food here so far?", 16.6, 20.8, "/haʊ ɑːr juː ˈfaɪndɪŋ ðə ˈwɛðər ænd fuːd hɪr soʊ fɑːr/", "Từ lúc tới đây bạn thấy thời tiết và đồ ăn thế nào?"),
                                new SentenceSeed("Everything has been wonderful, especially the local street food.", 21.0, 25.4, "/ˈɛvriθɪŋ hæz biːn ˈwʌndərfəl ɪˈspɛʃəli ðə ˈloʊkəl striːt fuːd/", "Mọi thứ đều tuyệt vời, đặc biệt là ẩm thực đường phố địa phương."),
                                new SentenceSeed("Which neighborhoods would you recommend exploring this weekend?", 25.6, 29.8, "/wɪtʃ ˈneɪbərhʊdz wʊd juː ˌrɛkəˈmɛnd ɪkˈsplɔːrɪŋ ðɪs ˈwiːkɛnd/", "Cuối tuần này bạn gợi ý tôi nên đi khám phá khu phố nào?"),
                                new SentenceSeed("You should definitely visit the riverside market and the art museum.", 30.0, 34.8, "/juː ʃʊd ˈdɛfɪnətli ˈvɪzɪt ðə ˈrɪvərsaɪd ˈmɑːrkɪt ænd ði ɑːrt mjuːˈziːəm/", "Bạn nhất định nên ghé chợ ven sông và bảo tàng nghệ thuật."),
                                new SentenceSeed("Thanks for the recommendations. I will check them out tomorrow.", 35.0, 39.5, "/θæŋks fɔːr ðə ˌrɛkəmɛnˈdeɪʃənz aɪ wɪl tʃɛk ðɛm aʊt təˈmɑːroʊ/", "Cảm ơn gợi ý của bạn nhé. Ngày mai tôi sẽ ghé thử.")
                        )
                )
        );
    }

    /**
     * Brand-new real BBC Learning English lessons to expand CEFR variety and topic depth.
     */
    public static List<LessonSeed> newExpandedLessons() {
        return List.of(
                new LessonSeed(
                        null,
                        null,
                        "How to prepare for a job interview | English at Work Ep. 1",
                        "Essential phrases and confidence strategies for answering common English interview questions.",
                        "https://www.youtube.com/watch?v=k188_aGDklQ",
                        "k188_aGDklQ",
                        "B1",
                        "Workplace English",
                        List.of(
                                new SentenceSeed("Thank you so much for inviting me to this interview today.", 1.0, 5.2, "/θæŋk juː soʊ mʌtʃ fɔːr ɪnˈvaɪtɪŋ miː tuː ðɪs ˈɪntərvjuː təˈdeɪ/", "Cảm ơn anh chị rất nhiều vì đã mời tôi tham dự buổi phỏng vấn hôm nay."),
                                new SentenceSeed("Could you walk me through your background and recent projects?", 5.4, 9.6, "/kʊd juː wɔːk miː θruː jʊr ˈbækɡraʊnd ænd ˈriːsənt ˈprɑːdʒɛkts/", "Bạn có thể chia sẻ qua về nền tảng chuyên môn và các dự án gần đây không?"),
                                new SentenceSeed("In my previous role, I led a team of four developers.", 9.8, 14.0, "/ɪn maɪ ˈpriːviəs roʊl aɪ lɛd ə tiːm ʌv fɔːr dɪˈvɛləpərz/", "Ở vị trí trước đây, tôi từng dẫn dắt một nhóm gồm bốn lập trình viên."),
                                new SentenceSeed("A good example that comes to mind is our cloud migration project.", 14.2, 18.8, "/ə ɡʊd ɪɡˈzæmpəl ðæt kʌmz tuː maɪnd ɪz ˈaʊər klaʊd maɪˈɡreɪʃən ˈprɑːdʒɛkt/", "Một ví dụ điển hình mà tôi nhớ ngay là dự án chuyển dịch hệ thống lên đám mây."),
                                new SentenceSeed("We reduced API response latency by nearly forty percent.", 19.0, 23.4, "/wiː rɪˈduːst eɪ piː aɪ rɪˈspɑːns ˈleɪtənsi baɪ ˈnɪrli ˈfɔːrti pərˈsɛnt/", "Chúng tôi đã giảm độ trễ phản hồi API xuống gần bốn mươi phần trăm."),
                                new SentenceSeed("What would you consider your greatest strength at work?", 23.6, 27.6, "/wʌt wʊd juː kənˈsɪdər jʊr ˈɡreɪtɪst strɛŋθ æt wɜːrk/", "Bạn đánh giá đâu là điểm mạnh lớn nhất của mình trong công việc?"),
                                new SentenceSeed("I communicate clearly across teams and stay calm under tight deadlines.", 27.8, 32.5, "/aɪ kəˈmjuːnɪkeɪt ˈklɪrli əˈkrɔːs tiːmz ænd steɪ kɑːm ˈʌndər taɪt ˈdɛdlaɪnz/", "Tôi giao tiếp rõ ràng giữa các nhóm và luôn giữ bình tĩnh trước hạn chót gấp."),
                                new SentenceSeed("Do you have any questions about our engineering culture?", 32.7, 36.8, "/duː juː hæv ˈɛni ˈkwɛstʃənz əˈbaʊt ˈaʊər ˌɛndʒɪˈnɪrɪŋ ˈkʌltʃər/", "Bạn có câu hỏi nào dành cho văn hóa kỹ thuật bên công ty chúng tôi không?")
                        )
                ),
                new LessonSeed(
                        null,
                        null,
                        "Introduce yourself at work | English at Work Ep. 4",
                        "Build rapport with international colleagues during onboarding, coffee chats, and team meetings.",
                        "https://www.youtube.com/watch?v=o1BC8uOzdXo",
                        "o1BC8uOzdXo",
                        "B1",
                        "Workplace English",
                        List.of(
                                new SentenceSeed("Hi everyone, I am the new product analyst joining this week.", 1.0, 5.2, "/haɪ ˈɛvriwʌn aɪ æm ðə nuː ˈprɑːdʌkt ˈænəlɪst ˈdʒɔɪnɪŋ ðɪs wiːk/", "Chào mọi người, tôi là chuyên viên phân tích sản phẩm mới gia nhập tuần này."),
                                new SentenceSeed("Welcome aboard! Feel free to ask if you need anything.", 5.4, 9.2, "/ˈwɛlkəm əˈbɔːrd fiːl friː tuː æsk ɪf juː niːd ˈɛniθɪŋ/", "Chào mừng bạn gia nhập! Cứ thoải mái hỏi nếu bạn cần hỗ trợ nhé."),
                                new SentenceSeed("Who should I reach out to for repository access?", 9.4, 13.4, "/huː ʃʊd aɪ riːtʃ aʊt tuː fɔːr rɪˈpɑːzətɔːri ˈæksɛs/", "Tôi nên liên hệ ai để được cấp quyền truy cập mã nguồn vậy?"),
                                new SentenceSeed("Let me introduce you to our tech lead after the standup.", 13.6, 17.8, "/lɛt miː ˌɪntrəˈduːs juː tuː ˈaʊər tɛk liːd ˈæftər ðə ˈstændʌp/", "Để tôi giới thiệu bạn với trưởng nhóm kỹ thuật sau buổi họp nhanh nhé."),
                                new SentenceSeed("Would you like to grab a coffee and catch up on the roadmap?", 18.0, 22.5, "/wʊd juː laɪk tuː ɡræb ə ˈkɔːfi ænd kætʃ ʌp ɑːn ðə ˈroʊdmæp/", "Bạn có muốn đi uống cà phê và trao đổi nhanh về lộ trình dự án không?"),
                                new SentenceSeed("I am really looking forward to collaborating with all of you.", 22.7, 26.8, "/aɪ æm ˈrɪəli ˈlʊkɪŋ ˈfɔːrwərd tuː kəˈlæbəreɪtɪŋ wɪð ɔːl ʌv juː/", "Tôi thực sự rất mong được hợp tác làm việc cùng tất cả mọi người.")
                        )
                ),
                new LessonSeed(
                        null,
                        null,
                        "The Schwa Sound /ə/ in Natural Speech | BBC Pronunciation",
                        "Master the most common unstressed vowel sound in English to sound smooth and natural.",
                        "https://www.youtube.com/watch?v=wg0P0oYkniE",
                        "wg0P0oYkniE",
                        "A2",
                        "Pronunciation",
                        List.of(
                                new SentenceSeed("The schwa sound is the most frequent vowel in spoken English.", 1.0, 5.4, "/ðə ʃwɑː saʊnd ɪz ðə moʊst ˈfriːkwənt ˈvaʊəl ɪn ˈspoʊkən ˈɪŋɡlɪʃ/", "Âm schwa là nguyên âm xuất hiện thường xuyên nhất trong tiếng Anh nói."),
                                new SentenceSeed("You can hear it in unstressed syllables like about and banana.", 5.6, 10.2, "/juː kæn hɪr ɪt ɪn ˌʌnˈstrɛst ˈsɪləbəlz laɪk əˈbaʊt ænd bəˈnænə/", "Bạn có thể nghe thấy nó ở âm tiết không nhấn như about và banana."),
                                new SentenceSeed("Notice how native speakers relax their tongue and jaw completely.", 10.4, 15.0, "/ˈnoʊtɪs haʊ ˈneɪtɪv ˈspiːkərz rɪˈlæks ðɛr tʌŋ ænd dʒɔː kəmˈpliːtli/", "Hãy chú ý cách người bản xứ thả lỏng hoàn toàn lưỡi và hàm của họ."),
                                new SentenceSeed("Try saying a cup of coffee and a piece of cake smoothly.", 15.2, 19.8, "/traɪ ˈseɪɪŋ ə kʌp ʌv ˈkɔːfi ænd ə piːs ʌv keɪk ˈsmuːðli/", "Thử đọc nối mượt mà cụm a cup of coffee và a piece of cake nhé."),
                                new SentenceSeed("Keeping function words light helps your sentence rhythm sound natural.", 20.0, 24.8, "/ˈkiːpɪŋ ˈfʌŋkʃən wɜːrdz laɪt hɛlps jʊr ˈsɛntəns ˈrɪðəm saʊnd ˈnætʃrəl/", "Đọc nhẹ các từ chức năng giúp nhịp điệu câu nói của bạn tự nhiên hơn hẳn.")
                        )
                ),
                new LessonSeed(
                        null,
                        null,
                        "Short Vowel /ɪ/ Precision Training | BBC Pronunciation",
                        "Distinguish crisp short vowel pairs like ship and sheep, live and leave with accuracy.",
                        "https://www.youtube.com/watch?v=TNFKG0yvDx4",
                        "TNFKG0yvDx4",
                        "A1",
                        "Pronunciation",
                        List.of(
                                new SentenceSeed("Listen carefully to the difference between sit and seat.", 1.0, 5.0, "/ˈlɪsən ˈkɛrfəli tuː ðə ˈdɪfrəns bɪˈtwiːn sɪt ænd siːt/", "Hãy lắng nghe kỹ sự khác biệt giữa sit và seat."),
                                new SentenceSeed("Keep the short vowel crisp in words like bit, minute, and build.", 5.2, 10.0, "/kiːp ðə ʃɔːrt ˈvaʊəl krɪsp ɪn wɜːrdz laɪk bɪt ˈmɪnɪt ænd bɪld/", "Giữ âm ngắn thật gọn trong các từ như bit, minute và build."),
                                new SentenceSeed("She picked six little tickets for the city cinema.", 10.2, 14.5, "/ʃiː pɪkt sɪks ˈlɪtəl ˈtɪkɪts fɔːr ðə ˈsɪti ˈsɪnəmə/", "Cô ấy chọn sáu tấm vé nhỏ cho rạp chiếu phim thành phố."),
                                new SentenceSeed("Do not stretch the sound too long, or the meaning will change.", 14.7, 19.2, "/duː nɑːt strɛtʃ ðə saʊnd tuː lɔːŋ ɔːr ðə ˈmiːnɪŋ wɪl tʃeɪndʒ/", "Đừng kéo âm quá dài nếu không nghĩa của từ sẽ bị thay đổi."),
                                new SentenceSeed("Repeat minimal pairs aloud five times every single day.", 19.4, 24.0, "/rɪˈpiːt ˈmɪnɪməl pɛrz əˈlaʊd faɪv taɪmz ˈɛvri ˈsɪŋɡəl deɪ/", "Hãy lặp lại thành tiếng các cặp tối thiểu năm lần mỗi ngày nhé.")
                        )
                ),
                new LessonSeed(
                        null,
                        null,
                        "Office Meetings & Negotiations | English at Work Box Set",
                        "Practice persuasive business expressions for presenting ideas, agreeing politely, and closing deals.",
                        "https://www.youtube.com/watch?v=8gxsCclBKVI",
                        "8gxsCclBKVI",
                        "B2",
                        "Workplace English",
                        List.of(
                                new SentenceSeed("Let's get started and review the agenda for today's quarterly sync.", 1.0, 5.4, "/lɛts ɡɛt ˈstɑːrtɪd ænd rɪˈvjuː ði əˈdʒɛndə fɔːr təˈdeɪz ˈkwɔːrtərli sɪŋk/", "Hãy bắt đầu và điểm qua chương trình cuộc họp quý hôm nay."),
                                new SentenceSeed("I see your point, however we also need to weigh the cloud costs.", 5.6, 10.4, "/aɪ siː jʊr pɔɪnt haʊˈɛvər wiː ˈɔːlsoʊ niːd tuː weɪ ðə klaʊd kɔːsts/", "Tôi hiểu ý bạn, tuy nhiên chúng ta cũng cần cân nhắc chi phí đám mây."),
                                new SentenceSeed("Could we reach a compromise on the delivery milestone this Friday?", 10.6, 15.2, "/kʊd wiː riːtʃ ə ˈkɑːmprəmaɪz ɑːn ðə dɪˈlɪvəri ˈmaɪlstoʊn ðɪs ˈfraɪdeɪ/", "Chúng ta có thể thống nhất phương án dung hòa cho mốc bàn giao thứ Sáu này không?"),
                                new SentenceSeed("From a scalability perspective, containers simplify multi-region rollout.", 15.4, 20.2, "/frʌm ə ˌskeɪləˈbɪləti pərˈspɛktɪv kənˈteɪnərz ˈsɪmpləfaɪ ˈmʌlti ˈriːdʒən ˈroʊlaʊt/", "Xét về khả năng mở rộng, container giúp triển khai đa vùng đơn giản hơn."),
                                new SentenceSeed("Let's summarize the action items before we wrap up the meeting.", 20.4, 25.0, "/lɛts ˈsʌməraɪz ði ˈækʃən ˈaɪtəmz bɪˈfɔːr wiː ræp ʌp ðə ˈmiːtɪŋ/", "Hãy tóm tắt lại các đầu việc cần làm trước khi kết thúc cuộc họp.")
                        )
                )
        );
    }
}

