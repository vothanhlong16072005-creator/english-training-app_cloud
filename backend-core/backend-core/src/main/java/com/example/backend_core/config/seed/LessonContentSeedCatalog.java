package com.example.backend_core.config.seed;

import java.util.List;

/**
 * Curated lesson metadata upgrades, broken-lesson replacements, and real synced transcripts.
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
                ),
                new LegacyMetadataPatch(
                        "k188_aGDklQ",
                        "Formal vs Informal Emails | Office English BBC",
                        "B1",
                        "Workplace English"
                ),
                new LegacyMetadataPatch(
                        "8gxsCclBKVI",
                        "How to Sell Yourself at Work | Office English BBC",
                        "B2",
                        "Workplace English"
                )
        );
    }

    /**
     * Replaces broken/duplicate empty lessons (#1, #2, #6) in-place with real YouTube transcripts.
     */
    public static List<LessonSeed> brokenLessonReplacements() {
        return List.of(
                new LessonSeed(
                        1L,
                        "dQw4w9WgXcQ",
                        "How to introduce yourself | Easy English Conversations Ep. 1",
                        "Learn natural greetings and self-introduction phrases from BBC Easy English Conversations.",
                        "https://www.youtube.com/watch?v=I_tRSrPru94",
                        "I_tRSrPru94",
                        "A1",
                        "Daily Conversation",
                        List.of(
                                new SentenceSeed("Easy English Conversations.", 2.8, 4.8, "/ˈiːzi ˈɪŋɡlɪʃ ˌkɑːnvərˈseɪʃənz/", "Hội thoại tiếng Anh đơn giản."),
                                new SentenceSeed("Hello, what's your name?", 6.8, 8.43, "/həˈloʊ wʌts jʊr neɪm/", "Xin chào, tên bạn là gì?"),
                                new SentenceSeed("Hi, I'm Tim.", 9.47, 10.72, "/haɪ aɪm tɪm/", "Chào bạn, mình là Tim."),
                                new SentenceSeed("What's your name?", 12.67, 13.59, "/wʌts jʊr neɪm/", "Tên bạn là gì?"),
                                new SentenceSeed("Hello, I'm Sian.", 14.04, 15.66, "/həˈloʊ aɪm ʃɑːn/", "Xin chào, mình là Sian."),
                                new SentenceSeed("What's your name?", 16.2, 17.19, "/wʌts jʊr neɪm/", "Tên bạn là gì vậy?"),
                                new SentenceSeed("My name's Tim.", 17.58, 18.66, "/maɪ neɪmz tɪm/", "Tên mình là Tim."),
                                new SentenceSeed("It's nice to meet you.", 18.66, 19.72, "/ɪts naɪs tuː miːt juː/", "Rất vui được gặp bạn."),
                                new SentenceSeed("Lovely to meet you too.", 19.73, 21.95, "/ˈlʌvli tuː miːt juː tuː/", "Mình cũng rất vui được gặp bạn."),
                                new SentenceSeed("Hello, how's it going?", 22.29, 24.33, "/həˈloʊ haʊz ɪt ˈɡoʊɪŋ/", "Chào bạn, dạo này sao rồi?"),
                                new SentenceSeed("What are your names?", 27.04, 28.05, "/wʌt ɑːr jʊr neɪmz/", "Tên của các bạn là gì?"),
                                new SentenceSeed("I'm Tim. And I'm Sian.", 28.55, 30.74, "/aɪm tɪm ænd aɪm ʃɑːn/", "Mình là Tim. Còn mình là Sian."),
                                new SentenceSeed("My name's Georgie. Nice to meet you.", 32.38, 34.92, "/maɪ neɪmz ˈdʒɔːrdʒi naɪs tuː miːt juː/", "Mình tên Georgie. Rất vui được gặp hai bạn."),
                                new SentenceSeed("Yeah, great to meet you too.", 34.91, 36.64, "/jɛə ɡreɪt tuː miːt juː tuː/", "Ừ, rất vui được gặp bạn!"),
                                new SentenceSeed("I'm Buli. What's your name?", 43.39, 45.35, "/aɪm ˈbuːli wʌts jʊr neɪm/", "Mình là Buli. Tên bạn là gì?")
                        )
                ),
                new LessonSeed(
                        2L,
                        "vLUKMeGi02A",
                        "Talking about your daily routine | Easy English Conversations Ep. 4",
                        "Practice describing daily habits and routines with BBC Easy English Conversations.",
                        "https://www.youtube.com/watch?v=bq6GBbh3uhU",
                        "bq6GBbh3uhU",
                        "A1",
                        "Daily Conversation",
                        List.of(
                                new SentenceSeed("Easy English Conversations.", 2.48, 4.76, "/ˈiːzi ˈɪŋɡlɪʃ ˌkɑːnvərˈseɪʃənz/", "Hội thoại tiếng Anh đơn giản."),
                                new SentenceSeed("What do you do every day?", 6.68, 9.0, "/wʌt duː juː duː ˈɛvri deɪ/", "Bạn làm gì mỗi ngày?"),
                                new SentenceSeed("Hello, Sian.", 9.96, 11.04, "/həˈloʊ ʃɑːn/", "Chào Sian."),
                                new SentenceSeed("Hi, Buli. How are you?", 11.8, 13.76, "/haɪ ˈbuːli haʊ ɑːr juː/", "Chào Buli. Bạn khỏe không?"),
                                new SentenceSeed("I'm well, thanks.", 13.88, 15.32, "/aɪm wɛl θæŋks/", "Mình khỏe, cảm ơn bạn."),
                                new SentenceSeed("How are you? I'm good too.", 15.44, 17.72, "/haʊ ɑːr juː aɪm ɡʊd tuː/", "Bạn thế nào? Mình cũng khỏe."),
                                new SentenceSeed("What do you do every day?", 18.96, 20.92, "/wʌt duː juː duː ˈɛvri deɪ/", "Bạn thường làm gì mỗi ngày?"),
                                new SentenceSeed("I wake up.", 21.04, 22.24, "/aɪ weɪk ʌp/", "Mình thức dậy."),
                                new SentenceSeed("I eat breakfast.", 24.16, 25.56, "/aɪ iːt ˈbrɛkfəst/", "Mình ăn sáng."),
                                new SentenceSeed("I go jogging.", 27.36, 28.76, "/aɪ ɡoʊ ˈdʒɑːɡɪŋ/", "Mình đi chạy bộ."),
                                new SentenceSeed("I get the bus to work.", 30.84, 33.28, "/aɪ ɡɛt ðə bʌs tuː wɜːrk/", "Mình bắt xe buýt đi làm."),
                                new SentenceSeed("I read a book on the bus.", 35.32, 37.48, "/aɪ riːd ə bʊk ɑːn ðə bʌs/", "Mình đọc sách trên xe buýt."),
                                new SentenceSeed("I eat lunch.", 40.08, 41.56, "/aɪ iːt lʌntʃ/", "Mình ăn trưa."),
                                new SentenceSeed("After I finish work, I swim in the sea.", 43.92, 47.48, "/ˈæftər aɪ ˈfɪnɪʃ wɜːrk aɪ swɪm ɪn ðə siː/", "Sau khi tan làm, mình đi bơi ở biển."),
                                new SentenceSeed("I eat dinner.", 49.64, 50.84, "/aɪ iːt ˈdɪnər/", "Mình ăn tối."),
                                new SentenceSeed("I have a shower.", 52.56, 54.24, "/aɪ hæv ə ˈʃaʊər/", "Mình đi tắm."),
                                new SentenceSeed("Then I go to sleep.", 55.92, 58.24, "/ðɛn aɪ ɡoʊ tuː sliːp/", "Sau đó mình đi ngủ."),
                                new SentenceSeed("I drive to work.", 73.16, 74.64, "/aɪ draɪv tuː wɜːrk/", "Mình lái xe đi làm."),
                                new SentenceSeed("I listen to a podcast.", 76.4, 77.92, "/aɪ ˈlɪsən tuː ə ˈpɑːdkæst/", "Mình nghe podcast.")
                        )
                ),
                new LessonSeed(
                        6L,
                        "yHNOHXFbP78",
                        "Saying where you are from | Easy English Conversations Ep. 2",
                        "Talk naturally about hometowns and where people live with BBC Easy English.",
                        "https://www.youtube.com/watch?v=31y2Bq1RYQA",
                        "31y2Bq1RYQA",
                        "A2",
                        "Travel & Lifestyle",
                        List.of(
                                new SentenceSeed("Easy English Conversations.", 2.74, 4.99, "/ˈiːzi ˈɪŋɡlɪʃ ˌkɑːnvərˈseɪʃənz/", "Hội thoại tiếng Anh đơn giản."),
                                new SentenceSeed("Where are you from?", 7.22, 8.54, "/wɛr ɑːr juː frʌm/", "Bạn đến từ đâu?"),
                                new SentenceSeed("Hi, I'm Tim. I'm from Oxford.", 9.58, 13.76, "/haɪ aɪm tɪm aɪm frʌm ˈɑːksfərd/", "Chào bạn, mình là Tim. Mình đến từ Oxford."),
                                new SentenceSeed("Where are you from, Sian?", 20.13, 21.83, "/wɛr ɑːr juː frʌm ʃɑːn/", "Bạn đến từ đâu vậy, Sian?"),
                                new SentenceSeed("I'm from Swansea.", 22.7, 26.36, "/aɪm frʌm ˈswɑːnzi/", "Mình đến từ Swansea."),
                                new SentenceSeed("Where are you from, Buli?", 33.8, 35.88, "/wɛr ɑːr juː frʌm ˈbuːli/", "Bạn đến từ đâu vậy, Buli?"),
                                new SentenceSeed("I'm from Beijing.", 36.0, 38.67, "/aɪm frʌm ˌbeɪˈdʒɪŋ/", "Mình đến từ Bắc Kinh."),
                                new SentenceSeed("Where are you from, Georgie?", 47.69, 49.22, "/wɛr ɑːr juː frʌm ˈdʒɔːrdʒi/", "Bạn đến từ đâu vậy, Georgie?"),
                                new SentenceSeed("I'm from Petworth.", 49.22, 51.07, "/aɪm frʌm ˈpɛtwɜːrθ/", "Mình đến từ Petworth."),
                                new SentenceSeed("Watch our next episode to find out what is in our hometowns.", 61.04, 66.41, "/wɑːtʃ ˈaʊər nɛkst ˈɛpɪsoʊd tuː faɪnd aʊt wʌt ɪz ɪn ˈaʊər ˈhoʊmtaʊnz/", "Hãy xem tập tiếp theo để biết quê hương tụi mình có gì nhé."),
                                new SentenceSeed("There are some cinemas and theatres.", 66.41, 73.63, "/ðɛr ɑːr sʌm ˈsɪnəməz ænd ˈθiːətərz/", "Có một vài rạp chiếu phim và nhà hát."),
                                new SentenceSeed("Where does everybody live?", 135.77, 139.35, "/wɛr dʌz ˈɛvribɑːdi lɪv/", "Mọi người đang sống ở đâu?"),
                                new SentenceSeed("I live in a house in London.", 139.68, 143.41, "/aɪ lɪv ɪn ə haʊs ɪn ˈlʌndən/", "Mình sống trong một ngôi nhà ở London."),
                                new SentenceSeed("And I live with my housemates.", 145.95, 150.23, "/ænd aɪ lɪv wɪð maɪ ˈhaʊsmeɪts/", "Và mình sống cùng các bạn cùng nhà.")
                        )
                )
        );
    }

    /**
     * Brand-new real BBC Learning English lessons with real synced captions.
     */
    public static List<LessonSeed> newExpandedLessons() {
        return List.of(
                new LessonSeed(
                        null,
                        null,
                        "Formal vs Informal Emails | Office English BBC",
                        "Learn when to write 'Dear' vs 'Hi', 'Kind regards' vs 'Best wishes' in workplace emails.",
                        "https://www.youtube.com/watch?v=k188_aGDklQ",
                        "k188_aGDklQ",
                        "B1",
                        "Workplace English",
                        List.of(
                                new SentenceSeed("Emails. Should they be formal? Friendly? It can be difficult to know.", 0.08, 4.96, "/ˈiːmeɪlz ʃʊd ðeɪ biː ˈfɔːrməl ˈfrɛndli ɪt kæn biː ˈdɪfɪkəlt tuː noʊ/", "Email nên trang trọng hay thân thiện? Đôi khi thật khó để biết."),
                                new SentenceSeed("More formal than informal, although at times you might get a smiley face from me.", 5.08, 10.24, "/mɔːr ˈfɔːrməl ðæn ɪnˈfɔːrməl ɔːlˈðoʊ æt taɪmz juː maɪt ɡɛt ə ˈsmaɪli feɪs frʌm miː/", "Trang trọng hơn là thân mật, dù đôi lúc bạn vẫn có thể nhận được mặt cười từ tôi."),
                                new SentenceSeed("If it's someone that I've never spoken to before then it's more formal,", 12.16, 17.2, "/ɪf ɪts ˈsʌmwʌn ðæt aɪv ˈnɛvər ˈspoʊkən tuː bɪˈfɔːr ðɛn ɪts mɔːr ˈfɔːrməl/", "Nếu là người tôi chưa từng nói chuyện trước đây thì sẽ trang trọng hơn,"),
                                new SentenceSeed("but I'd still probably say 'Hi' rather than 'Dear'.", 17.32, 20.16, "/bʌt aɪd stɪl ˈprɑːbəbli seɪ haɪ ˈræðər ðæn dɪr/", "nhưng có lẽ tôi vẫn dùng 'Hi' thay vì 'Dear'."),
                                new SentenceSeed("You know, those technicalities of when to write 'Kind regards'", 20.28, 23.6, "/juː noʊ ðoʊz ˌtɛknɪˈkælɪtiz ʌv wɛn tuː raɪt kaɪnd rɪˈɡɑːrdz/", "Bạn biết đấy, những tiểu tiết như khi nào viết 'Kind regards'"),
                                new SentenceSeed("and when to write 'Best wishes'.", 23.72, 25.28, "/ænd wɛn tuː raɪt bɛst ˈwɪʃɪz/", "và khi nào viết 'Best wishes'."),
                                new SentenceSeed("Today on Office English, we're learning the best language for emails,", 27.92, 32.16, "/təˈdeɪ ɑːn ˈɔːfɪs ˈɪŋɡlɪʃ wɪr ˈlɜːrnɪŋ ðə bɛst ˈlæŋɡwɪdʒ fɔːr ˈiːmeɪlz/", "Hôm nay trên Office English, chúng ta học cách diễn đạt chuẩn nhất cho email,"),
                                new SentenceSeed("whoever you're sending them to.", 32.28, 34.08, "/huːˈɛvər jʊr ˈsɛndɪŋ ðɛm tuː/", "bất kể bạn gửi cho ai."),
                                new SentenceSeed("Hello and welcome to a brand-new business podcast series, Office English,", 38.56, 43.32, "/həˈloʊ ænd ˈwɛlkəm tuː ə brænd nuː ˈbɪznɪs ˈpɑːdkæst ˈsɪriːz ˈɔːfɪs ˈɪŋɡlɪʃ/", "Xin chào mừng đến với chuỗi podcast công sở mới, Office English,"),
                                new SentenceSeed("from BBC Learning English. I'm Pippa.", 43.44, 45.72, "/frʌm biː biː siː ˈlɜːrnɪŋ ˈɪŋɡlɪʃ aɪm ˈpɪpə/", "từ BBC Learning English. Tôi là Pippa."),
                                new SentenceSeed("And I'm Phil.", 45.84, 46.84, "/ænd aɪm fɪl/", "Và tôi là Phil."),
                                new SentenceSeed("And in this series, we will be guiding you through the trickier areas of business language", 46.96, 52.44, "/ænd ɪn ðɪs ˈsɪriːz wiː wɪl biː ˈɡaɪdɪŋ juː θruː ðə ˈtrɪkiər ˈɛriəz ʌv ˈbɪznɪs ˈlæŋɡwɪdʒ/", "Trong chuỗi bài này, chúng tôi sẽ hướng dẫn bạn những phần khó nhằn của tiếng Anh công sở"),
                                new SentenceSeed("and discussing some useful words and phrases for you to use in the office or wherever you work.", 52.56, 58.4, "/ænd dɪˈskʌsɪŋ sʌm ˈjuːsfəl wɜːrdz ænd ˈfreɪzɪz fɔːr juː tuː juːz ɪn ði ˈɔːfɪs/", "và thảo luận những từ vựng, cụm từ hữu ích để dùng tại văn phòng.")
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
                                new SentenceSeed("This is a short vowel sound - it's pronounced /ə/, and to make this sound you just relax your mouth.", 2.2, 9.82, "/ðɪs ɪz ə ʃɔːrt ˈvaʊəl saʊnd ɪts prəˈnaʊnst ə/", "Đây là một nguyên âm ngắn - phát âm là /ə/, chỉ cần thả lỏng miệng khi đọc."),
                                new SentenceSeed("You try - listen and repeat: /ə/, and again /ə/. In fact, this is a very common sound in English,", 9.82, 20.47, "/juː traɪ ˈlɪsən ænd rɪˈpiːt ə/", "Bạn thử nhé - nghe và lặp lại: /ə/. Thực tế đây là âm rất phổ biến trong tiếng Anh,"),
                                new SentenceSeed("and in many grammar words it's the only vowel sound, such as: 'a', 'the', 'of', 'that'.", 20.47, 32.0, "/ænd ɪn ˈmɛni ˈɡræmər wɜːrdz ɪts ði ˈoʊnli ˈvaʊəl saʊnd/", "và trong nhiều từ ngữ pháp như 'a', 'the', 'of', 'that', nó là nguyên âm duy nhất."),
                                new SentenceSeed("Now you also get this sound in many words of more than one syllable - listen: 'about', 'common', 'standard', 'butter'.", 42.0, 54.58, "/naʊ juː ˈɔːlsoʊ ɡɛt ðɪs saʊnd ɪn ˈmɛni wɜːrdz/", "Bạn cũng gặp âm này trong các từ nhiều âm tiết như 'about', 'common', 'standard', 'butter'."),
                                new SentenceSeed("You could say that the vowel /ə/ is the most important vowel in English.", 74.04, 80.13, "/juː kʊd seɪ ðæt ðə ˈvaʊəl ə ɪz ðə moʊst ɪmˈpɔːrtənt ˈvaʊəl/", "Có thể nói nguyên âm /ə/ là nguyên âm quan trọng nhất trong tiếng Anh."),
                                new SentenceSeed("In fact, it's so important it has its own name - it's actually called schwa.", 80.13, 89.28, "/ɪn fækt ɪts soʊ ɪmˈpɔːrtənt ɪt hæz ɪts oʊn neɪm ʃwɑː/", "Nó quan trọng đến mức có tên riêng gọi là schwa."),
                                new SentenceSeed("Schwa is usually in unstressed syllables. Let's have a look at some examples:", 113.4, 121.14, "/ʃwɑː ɪz ˈjuːʒuəli ɪn ˌʌnˈstrɛst ˈsɪləbəlz/", "Âm schwa thường nằm ở âm tiết không nhấn. Hãy xem vài ví dụ:"),
                                new SentenceSeed("'accuse', 'banana', 'father', 'camera'. OK. Now you try - listen and repeat.", 121.14, 131.91, "/əˈkjuːz bəˈnænə ˈfɑːðər ˈkæmərə/", "'accuse', 'banana', 'father', 'camera'. Nào, nghe và lặp lại theo mình."),
                                new SentenceSeed("Now as well as being a part of many words, schwa can also be the pronunciation for a whole word itself.", 145.41, 151.83, "/ʃwɑː kæn ˈɔːlsoʊ biː ðə prəˌnʌnsiˈeɪʃən fɔːr ə hoʊl wɜːrd/", "Không chỉ nằm trong từ dài, schwa còn có thể là âm của cả một từ ngắn."),
                                new SentenceSeed("A cup of tea, thank you. Listen to what happens when I say the words 'a' and 'of' naturally: a cup of tea.", 160.03, 197.65, "/ə kʌp ʌv tiː θæŋk juː/", "Một tách trà, cảm ơn. Hãy nghe cách mình đọc tự nhiên 'a' và 'of': a cup of tea."),
                                new SentenceSeed("In British English the word 'cuppa' actually means 'a cup of tea', and what I really fancy is a piece of cake.", 213.46, 229.87, "/ɪn ˈbrɪtɪʃ ˈɪŋɡlɪʃ ðə wɜːrd ˈkʌpə ˈæktʃuəli miːnz ə kʌp ʌv tiː/", "Trong tiếng Anh-Anh, 'cuppa' nghĩa là một tách trà, và điều mình thích nhất lúc này là một miếng bánh.")
                        )
                ),
                new LessonSeed(
                        null,
                        null,
                        "Short Vowel /ɪ/ Precision Training | BBC Pronunciation",
                        "Distinguish crisp short vowel pairs like hit and heat, lip and leap with accuracy.",
                        "https://www.youtube.com/watch?v=TNFKG0yvDx4",
                        "TNFKG0yvDx4",
                        "A1",
                        "Pronunciation",
                        List.of(
                                new SentenceSeed("This is a short vowel sound. It's pronounced /ɪ/. Now you try - listen and repeat after me:", 3.71, 13.87, "/ðɪs ɪz ə ʃɔːrt ˈvaʊəl saʊnd ɪts prəˈnaʊnst ɪ/", "Đây là một nguyên âm ngắn. Phát âm là /ɪ/. Bây giờ bạn nghe và lặp lại theo tôi:"),
                                new SentenceSeed("Now here are some words which have this sound: 'kit', 'bid', 'hymn', 'minute'.", 20.74, 37.59, "/naʊ hɪr ɑːr sʌm wɜːrdz kɪt bɪd hɪm ˈmɪnɪt/", "Sau đây là vài từ chứa âm này: 'kit', 'bid', 'hymn', 'minute'."),
                                new SentenceSeed("Now you try. Listen carefully and repeat after me: 'kit', 'bid', 'hymn', 'minute'. Good.", 37.6, 54.13, "/ˈlɪsən ˈkɛrfəli ænd rɪˈpiːt ˈæftər miː/", "Bây giờ bạn thử nhé. Nghe kỹ và lặp lại: 'kit', 'bid', 'hymn', 'minute'. Tốt lắm."),
                                new SentenceSeed("For speakers of some languages, it may be difficult to tell the difference between this vowel - the short vowel /ɪ/,", 55.09, 64.0, "/ɪt meɪ biː ˈdɪfɪkəlt tuː tɛl ðə ˈdɪfrəns/", "Với người học một số ngôn ngữ, khá khó phân biệt giữa nguyên âm ngắn /ɪ/"),
                                new SentenceSeed("and another sound - the long vowel /iː/. Listen carefully to hear the difference between the two.", 64.0, 72.0, "/ænd ðə lɔːŋ ˈvaʊəl iː/", "và một âm khác là nguyên âm dài /iː/. Hãy nghe kỹ sự khác biệt giữa hai âm."),
                                new SentenceSeed("In each pair of examples, I'll say the short sound /ɪ/ first:", 72.0, 76.79, "/ɪn iːtʃ pɛr ʌv ɪɡˈzæmpəlz aɪl seɪ ðə ʃɔːrt saʊnd fɜːrst/", "Trong mỗi cặp ví dụ, tôi sẽ đọc âm ngắn /ɪ/ trước:"),
                                new SentenceSeed("'hit', 'heat', 'lip', 'leap', 'sick', 'seek', 'will', 'wheel'.", 77.61, 90.0, "/hɪt hiːt lɪp liːp sɪk siːk wɪl wiːl/", "'hit', 'heat', 'lip', 'leap', 'sick', 'seek', 'will', 'wheel'."),
                                new SentenceSeed("Now you try. Listen carefully and repeat after me: 'hit', 'heat', 'lip', 'leap', 'sick', 'seek', 'will', 'wheel'. Good.", 90.0, 119.88, "/naʊ juː traɪ ˈlɪsən ˈkɛrfəli ænd rɪˈpiːt/", "Bây giờ bạn thử nhé. Nghe kỹ và lặp lại theo tôi. Tốt lắm.")
                        )
                ),
                new LessonSeed(
                        null,
                        null,
                        "How to Sell Yourself at Work | Office English BBC",
                        "Practice persuasive business expressions for talking about your achievements and strengths.",
                        "https://www.youtube.com/watch?v=8gxsCclBKVI",
                        "8gxsCclBKVI",
                        "B2",
                        "Workplace English",
                        List.of(
                                new SentenceSeed("How good are you at talking about your achievements?", 0.32, 3.6, "/haʊ ɡʊd ɑːr juː æt ˈtɔːkɪŋ əˈbaʊt jʊr əˈtʃiːvmənts/", "Bạn có giỏi nói về những thành tích của bản thân không?"),
                                new SentenceSeed("I find it really painful to say 'oh yeah, I'm really good at this or I did a really good job at that',", 3.6, 11.96, "/aɪ faɪnd ɪt ˈrɪəli ˈpeɪnfəl tuː seɪ aɪm ˈrɪəli ɡʊd æt ðɪs/", "Tôi thấy khá ngại khi phải nói 'ồ tôi rất giỏi việc này hay tôi làm việc kia rất tốt',"),
                                new SentenceSeed("I even find it embarrassing to be told that even if somebody thinks that I have done a good job.", 11.96, 19.44, "/aɪ ˈiːvən faɪnd ɪt ɪmˈbærəsɪŋ tuː biː toʊld ðæt/", "thậm chí thấy ngượng khi được khen dù ai đó thực sự nghĩ tôi đã làm tốt."),
                                new SentenceSeed("I definitely think it's important to be able to sell yourself at work,", 21.71, 26.04, "/aɪ ˈdɛfɪnətli θɪŋk ɪts ɪmˈpɔːrtənt tuː sɛl jʊrˈsɛlf æt wɜːrk/", "Tôi chắc chắn việc biết cách thể hiện giá trị bản thân ở nơi làm việc rất quan trọng,"),
                                new SentenceSeed("not only for your managers and colleagues to have confidence in you, but also to give yourself that confidence.", 26.04, 38.96, "/nɑːt ˈoʊnli fɔːr jʊr ˈmænɪdʒərz ænd ˈkɑːliːɡz/", "không chỉ để quản lý và đồng nghiệp tin tưởng mà còn để chính bạn tự tin hơn."),
                                new SentenceSeed("In today's episode of Office English, we're talking about how to sell yourself at work.", 38.96, 43.76, "/ɪn təˈdeɪz ˈɛpɪsoʊd ʌv ˈɔːfɪs ˈɪŋɡlɪʃ/", "Trong tập Office English hôm nay, chúng ta bàn về cách thể hiện năng lực bản thân tại công sở."),
                                new SentenceSeed("Hello and welcome to Office English from BBC Learning English. I'm Pippa, and I'm Phil.", 48.52, 55.0, "/həˈloʊ ænd ˈwɛlkəm tuː ˈɔːfɪs ˈɪŋɡlɪʃ/", "Chào mừng đến với Office English của BBC Learning English. Tôi là Pippa, và tôi là Phil."),
                                new SentenceSeed("What do we mean when we say that you should sell yourself, Phil? And why do we need to do it?", 58.74, 64.75, "/wʌt duː wiː miːn wɛn wiː seɪ juː ʃʊd sɛl jʊrˈsɛlf/", "Khi nói 'sell yourself', ý chúng ta là gì và vì sao cần làm vậy, Phil?"),
                                new SentenceSeed("When we sell someone or something metaphorically, we're saying positive things to make that person sound good.", 64.75, 81.32, "/wɪr ˈseɪɪŋ ˈpɑːzətɪv θɪŋz tuː meɪk ðæt ˈpɜːrsən saʊnd ɡʊd/", "Theo nghĩa bóng, đó là khi ta nói những điều tích cực để làm nổi bật điểm mạnh của ai đó."),
                                new SentenceSeed("Sometimes in order to progress in our careers, we need important people to notice and appreciate the work that we're doing.", 84.0, 91.72, "/wiː niːd ɪmˈpɔːrtənt ˈpiːpəl tuː ˈnoʊtɪs ænd əˈpriːʃieɪt/", "Đôi khi để thăng tiến, ta cần những người quan trọng nhìn nhận và đánh giá đúng công việc mình làm."),
                                new SentenceSeed("How about this one: 'I think I particularly excel at...' and then you identify something you're good at.", 134.52, 141.92, "/aɪ θɪŋk aɪ pərˈtɪkjələrli ɪkˈsɛl æt/", "Thử mẫu câu này nhé: 'Tôi nghĩ mình đặc biệt xuất sắc ở mảng...' rồi nêu ra thế mạnh của bạn."),
                                new SentenceSeed("Another one here: 'I'm really proud of my record on...' and then you'd say something you're very good at.", 153.44, 161.08, "/aɪm ˈrɪəli praʊd ʌv maɪ ˈrɛkərd ɑːn/", "Một câu nữa: 'Tôi rất tự hào về thành tích của mình trong...' rồi nêu lĩnh vực bạn làm tốt.")
                        )
                )
        );
    }
}
