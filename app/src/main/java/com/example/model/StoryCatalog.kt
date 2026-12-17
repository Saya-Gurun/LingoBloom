package com.example.model

object StoryCatalog {

    val stories: List<MiniStory> = listOf(
        // ==================== ENGLISH ====================
        MiniStory(
            id = "story_en_1",
            courseId = "en",
            orderInCourse = 1,
            theme = "Kafe & Kuliner",
            title = "Kopi Pagi di Sudut Jalan",
            summary = "Memesan kopi susu dingin dan camilan croissant untuk sarapan cepat.",
            durationMinutes = 3,
            xpReward = 35,
            isFreeByDefault = true,
            unlockCoinCost = 0,
            dialogues = listOf(
                StoryDialogueLine(
                    speaker = "Barista",
                    targetText = "Good morning! What can I get started for you today?",
                    phoneticHint = "/ɡʊd ˈmɔːrnɪŋ! wʌt kæn aɪ ɡet ˈstɑːrtɪd fɔːr juː təˈdeɪ/",
                    translationIndonesia = "Selamat pagi! Pesanan apa yang bisa saya buatkan hari ini?"
                ),
                StoryDialogueLine(
                    speaker = "Kamu",
                    targetText = "Hi! Could I have an iced oat latte and one butter croissant, please?",
                    phoneticHint = "/haɪ! kʊd aɪ hæv æn aɪst oʊt ˈlɑːteɪ ænd wʌn ˈbʌtər krwɑːˈsɒ̃, pliːz/",
                    translationIndonesia = "Hai! Boleh pesan satu es oat latte dan satu croissant mentega?"
                ),
                StoryDialogueLine(
                    speaker = "Barista",
                    targetText = "Sure thing! Is that for here or to go?",
                    phoneticHint = "/ʃʊr θɪŋ! ɪz ðæt fɔːr hɪər ɔːr tuː ɡoʊ/",
                    translationIndonesia = "Tentu saja! Ini untuk dinikmati di sini atau dibawa pulang?"
                ),
                StoryDialogueLine(
                    speaker = "Kamu",
                    targetText = "To go, please. I am catching the 8:15 train.",
                    phoneticHint = "/tuː ɡoʊ, pliːz. aɪ æm ˈkætʃɪŋ ði eɪt fɪfˈtiːn treɪn/",
                    translationIndonesia = "Dibawa pulang ya. Saya mengejar kereta pukul 8:15."
                ),
            ),
            quiz = StoryQuestion(
                promptIndonesia = "Mengapa pembeli memilih pesanan \"to go\" (dibawa pulang)?",
                options = listOf(
                    "Karena dia sedang terburu-buru mengejar kereta pukul 8:15.",
                    "Karena semua meja di kafe sudah penuh.",
                    "Karena dia ingin membeli kopi untuk temannya di kantor.",
                    "Karena kafe akan segera tutup dalam sepuluh menit."
                ),
                correctIndex = 0,
                explanationIndonesia = "Pembeli berkata: \"I am catching the 8:15 train\", sehingga memilih dibawa pulang."
            ),
        ),
        MiniStory(
            id = "story_en_2",
            courseId = "en",
            orderInCourse = 2,
            theme = "Perjalanan & Transportasi",
            title = "Mencari Peron Kereta",
            summary = "Bertanya ke petugas stasiun agar tidak salah naik kereta komuter.",
            durationMinutes = 3,
            xpReward = 35,
            isFreeByDefault = true,
            unlockCoinCost = 0,
            dialogues = listOf(
                StoryDialogueLine(
                    speaker = "Kamu",
                    targetText = "Excuse me, does this train go to Central Station?",
                    phoneticHint = "/ɪkˈskjuːz miː, dʌz ðɪs treɪn ɡoʊ tuː ˈsentrəl ˈsteɪʃən/",
                    translationIndonesia = "Permisi, apakah kereta ini menuju Stasiun Pusat?"
                ),
                StoryDialogueLine(
                    speaker = "Petugas",
                    targetText = "No, this one goes north. You need Platform 4 over there.",
                    phoneticHint = "/noʊ, ðɪs wʌn ɡoʊz nɔːrθ. juː niːd ˈplætfɔːrm fɔːr ˈoʊvər ðeər/",
                    translationIndonesia = "Bukan, kereta ini ke utara. Anda perlu ke Peron 4 di sebelah sana."
                ),
                StoryDialogueLine(
                    speaker = "Kamu",
                    targetText = "Thank you! What time does the next train arrive?",
                    phoneticHint = "/θæŋk juː! wʌt taɪm dʌz ðə nekst treɪn əˈraɪv/",
                    translationIndonesia = "Terima kasih! Jam berapa kereta berikutnya tiba?"
                ),
                StoryDialogueLine(
                    speaker = "Petugas",
                    targetText = "It arrives in four minutes. Have a safe trip!",
                    phoneticHint = "/ɪt əˈraɪvz ɪn fɔːr ˈmɪnɪts. hæv ə seɪf trɪp/",
                    translationIndonesia = "Keretanya tiba dalam empat menit lagi. Selamat jalan!"
                ),
            ),
            quiz = StoryQuestion(
                promptIndonesia = "Ke peron nomor berapakah penumpang harus berjalan?",
                options = listOf(
                    "Peron 2",
                    "Peron 4",
                    "Peron 6",
                    "Peron Utara"
                ),
                correctIndex = 1,
                explanationIndonesia = "Petugas stasiun menjelaskan: \"You need Platform 4 over there.\""
            ),
        ),
        MiniStory(
            id = "story_en_3",
            courseId = "en",
            orderInCourse = 3,
            theme = "Belanja & Pasar",
            title = "Belanja Buah Segar di Swalayan",
            summary = "Menanyakan harga buah musiman dan memilih kantong belanja ramah lingkungan.",
            durationMinutes = 3,
            xpReward = 35,
            isFreeByDefault = true,
            unlockCoinCost = 0,
            dialogues = listOf(
                StoryDialogueLine(
                    speaker = "Kamu",
                    targetText = "Hi, are these sweet strawberries on sale today?",
                    phoneticHint = "/haɪ, ɑːr ðiːz swiːt ˈstrɔːberiz ɒn seɪl təˈdeɪ/",
                    translationIndonesia = "Hai, apakah stroberi manis ini sedang diskon hari ini?"
                ),
                StoryDialogueLine(
                    speaker = "Kasir",
                    targetText = "Yes! They are two dollars a box, and very fresh.",
                    phoneticHint = "/jes! ðeɪ ɑːr tuː ˈdɒlərz ə bɒks, ænd ˈveri freʃ/",
                    translationIndonesia = "Ya! Harganya dua dolar per kotak, dan sangat segar."
                ),
                StoryDialogueLine(
                    speaker = "Kamu",
                    targetText = "Great, I will take two boxes. I brought my own tote bag.",
                    phoneticHint = "/ɡreɪt, aɪ wɪl teɪk tuː ˈbɒksɪz. aɪ brɔːt maɪ oʊn toʊt bæɡ/",
                    translationIndonesia = "Bagus, saya ambil dua kotak. Saya bawa tas kain sendiri."
                ),
            ),
            quiz = StoryQuestion(
                promptIndonesia = "Berapa harga total dua kotak stroberi tersebut?",
                options = listOf(
                    "Dua dolar",
                    "Tiga dolar",
                    "Empat dolar",
                    "Lima dolar"
                ),
                correctIndex = 2,
                explanationIndonesia = "Satu kotak seharga dua dolar, dan pembeli mengambil dua kotak (total 4 dolar)."
            ),
        ),
        MiniStory(
            id = "story_en_4",
            courseId = "en",
            orderInCourse = 4,
            theme = "Akomodasi & Layanan",
            title = "Check-in Hotel Malam Hari",
            summary = "Mengonfirmasi reservasi kamar dan menanyakan kata sandi Wi-Fi serta sarapan.",
            durationMinutes = 4,
            xpReward = 40,
            isFreeByDefault = false,
            unlockCoinCost = 20,
            dialogues = listOf(
                StoryDialogueLine(
                    speaker = "Kamu",
                    targetText = "Good evening, I have a reservation under Khazara.",
                    phoneticHint = "/ɡʊd ˈiːvnɪŋ, aɪ hæv ə ˌrezərˈveɪʃən ˈʌndər kəˈzɑːrə/",
                    translationIndonesia = "Selamat malam, saya punya pemesanan kamar atas nama Khazara."
                ),
                StoryDialogueLine(
                    speaker = "Resepsionis",
                    targetText = "Welcome! Here is your key card for Room 502 on the fifth floor.",
                    phoneticHint = "/ˈwelkəm! hɪər ɪz jɔːr kiː kɑːrd fɔːr ruːm faɪv oʊ tuː/",
                    translationIndonesia = "Selamat datang! Ini kartu kunci Anda untuk Kamar 502 di lantai lima."
                ),
                StoryDialogueLine(
                    speaker = "Kamu",
                    targetText = "Thank you. What time is breakfast served tomorrow morning?",
                    phoneticHint = "/θæŋk juː. wʌt taɪm ɪz ˈbrekfəst sɜːrvd təˈmɒroʊ ˈmɔːrnɪŋ/",
                    translationIndonesia = "Terima kasih. Sarapan disajikan pukul berapa besok pagi?"
                ),
                StoryDialogueLine(
                    speaker = "Resepsionis",
                    targetText = "From 6:30 to 10:00 AM in the garden lounge.",
                    phoneticHint = "/frɒm sɪks ˈθɜːrti tuː ten eɪ em ɪn ðə ˈɡɑːrdən laʊndʒ/",
                    translationIndonesia = "Dari pukul 6:30 sampai 10:00 pagi di lounge taman."
                ),
            ),
            quiz = StoryQuestion(
                promptIndonesia = "Di mana sarapan hotel disajikan?",
                options = listOf(
                    "Di Kamar 502",
                    "Di lobi utama",
                    "Di lounge taman (garden lounge)",
                    "Di restoran seberang jalan"
                ),
                correctIndex = 2,
                explanationIndonesia = "Resepsionis menyebutkan sarapan tersedia \"in the garden lounge\"."
            ),
        ),
        MiniStory(
            id = "story_en_5",
            courseId = "en",
            orderInCourse = 5,
            theme = "Kesehatan & Apotek",
            title = "Membeli Obat Flu di Apotek",
            summary = "Menjelaskan gejala ringan kepada apoteker dan menanyakan dosis minum obat.",
            durationMinutes = 4,
            xpReward = 40,
            isFreeByDefault = false,
            unlockCoinCost = 20,
            dialogues = listOf(
                StoryDialogueLine(
                    speaker = "Kamu",
                    targetText = "Hello, I have a mild sore throat and a runny nose.",
                    phoneticHint = "/həˈloʊ, aɪ hæv ə maɪld sɔːr θroʊt ænd ə ˈrʌni noʊz/",
                    translationIndonesia = "Halo, tenggorokan saya agak sakit dan hidung berair."
                ),
                StoryDialogueLine(
                    speaker = "Apoteker",
                    targetText = "Try these herbal lozenges and take one tablet after meals.",
                    phoneticHint = "/traɪ ðiːz ˈhɜːrbəl ˈlɒzɪndʒɪz ænd teɪk wʌn ˈtæblət ˈɑːftər miːlz/",
                    translationIndonesia = "Coba permen pelega tenggorokan ini dan minum satu tablet setelah makan."
                ),
                StoryDialogueLine(
                    speaker = "Kamu",
                    targetText = "Does the tablet cause drowsiness during the day?",
                    phoneticHint = "/dʌz ðə ˈtæblət kɔːz ˈdraʊzinəs ˈdjʊərɪŋ ðə deɪ/",
                    translationIndonesia = "Apakah tabletnya menyebabkan kantuk di siang hari?"
                ),
                StoryDialogueLine(
                    speaker = "Apoteker",
                    targetText = "No, it is a non-drowsy formula, so you can stay alert.",
                    phoneticHint = "/noʊ, ɪt ɪz ə nɒn ˈdraʊzi ˈfɔːrmjələ/",
                    translationIndonesia = "Tidak, ini formula bebas kantuk, jadi Anda tetap fokus."
                ),
            ),
            quiz = StoryQuestion(
                promptIndonesia = "Kapan tablet tersebut harus diminum?",
                options = listOf(
                    "Sebelum tidur saja",
                    "Satu tablet setelah makan",
                    "Saat perut kosong",
                    "Setiap satu jam sekali"
                ),
                correctIndex = 1,
                explanationIndonesia = "Apoteker berpesan: \"take one tablet after meals\"."
            ),
        ),
        MiniStory(
            id = "story_en_6",
            courseId = "en",
            orderInCourse = 6,
            theme = "Kafe & Kuliner",
            title = "Makan Malam Bebas Alergi",
            summary = "Memastikan komposisi bahan makanan kepada pelayan sebelum memesan.",
            durationMinutes = 4,
            xpReward = 45,
            isFreeByDefault = false,
            unlockCoinCost = 25,
            dialogues = listOf(
                StoryDialogueLine(
                    speaker = "Kamu",
                    targetText = "Excuse me, I am allergic to peanuts. Does this salad contain nuts?",
                    phoneticHint = "/ɪkˈskjuːz miː, aɪ æm əˈlɜːrdʒɪk tuː ˈpiːnʌts/",
                    translationIndonesia = "Permisi, saya alergi kacang tanah. Apakah salad ini mengandung kacang?"
                ),
                StoryDialogueLine(
                    speaker = "Pelayan",
                    targetText = "It normally has crushed almonds, but we can leave them out for you.",
                    phoneticHint = "/ɪt ˈnɔːrməli hæz krʌʃt ˈɑːməndz/",
                    translationIndonesia = "Biasanya ada taburan almon, tetapi kami bisa menghilangkannya untuk Anda."
                ),
                StoryDialogueLine(
                    speaker = "Kamu",
                    targetText = "That would be wonderful. Thank you for checking!",
                    phoneticHint = "/ðæt wʊd biː ˈwʌndərfəl. θæŋk juː fɔːr ˈtʃekɪŋ/",
                    translationIndonesia = "Itu bagus sekali. Terima kasih sudah mengeceknya!"
                ),
            ),
            quiz = StoryQuestion(
                promptIndonesia = "Solusi apa yang ditawarkan pelayan restoran?",
                options = listOf(
                    "Menghilangkan taburan almon dari salad",
                    "Mengganti pesanan menjadi sup pedas",
                    "Memberikan diskon minuman",
                    "Menyajikan kacang secara terpisah"
                ),
                correctIndex = 0,
                explanationIndonesia = "Pelayan berkata: \"we can leave them out for you\"."
            ),
        ),

        // ==================== JAPANESE ====================
        MiniStory(
            id = "story_ja_1",
            courseId = "ja",
            orderInCourse = 1,
            theme = "Kafe & Ramen",
            title = "Semangkuk Ramen di Shibuya",
            summary = "Memesan ramen hangat dan air putih di kedai kecil yang ramai.",
            durationMinutes = 3,
            xpReward = 35,
            isFreeByDefault = true,
            unlockCoinCost = 0,
            dialogues = listOf(
                StoryDialogueLine(
                    speaker = "Staf",
                    targetText = "いらっしゃいませ！ご注文はお決まりですか？",
                    phoneticHint = "Irasshaimase! Go-chuumon wa o-kimari desu ka?",
                    translationIndonesia = "Selamat datang! Apakah Anda sudah siap memesan?"
                ),
                StoryDialogueLine(
                    speaker = "Kamu",
                    targetText = "すみません、しょうゆラーメンとお水をください。",
                    phoneticHint = "Sumimasen, shouyu raamen to o-mizu o kudasai.",
                    translationIndonesia = "Permisi, tolong satu ramen shoyu dan air putih."
                ),
                StoryDialogueLine(
                    speaker = "Staf",
                    targetText = "かしこまりました。少々お待ちください。",
                    phoneticHint = "Kashikomarimashita. Shoushou o-machi kudasai.",
                    translationIndonesia = "Baik, dimengerti. Mohon tunggu sebentar ya."
                ),
            ),
            quiz = StoryQuestion(
                promptIndonesia = "Apa yang dipesan oleh pembeli di kedai ramen?",
                options = listOf(
                    "Ramen shoyu dan air putih",
                    "Kopi susu dan kue manis",
                    "Teh hijau panas dan nasi goreng",
                    "Sushi salmon saja"
                ),
                correctIndex = 0,
                explanationIndonesia = "\"Shouyu raamen to o-mizu o kudasai\" berarti tolong ramen shoyu dan air putih."
            ),
        ),
        MiniStory(
            id = "story_ja_2",
            courseId = "ja",
            orderInCourse = 2,
            theme = "Stasiun & Arah",
            title = "Mencari Pintu Keluar Utara",
            summary = "Menanyakan arah pintu keluar stasiun kereta yang benar.",
            durationMinutes = 3,
            xpReward = 40,
            isFreeByDefault = false,
            unlockCoinCost = 20,
            dialogues = listOf(
                StoryDialogueLine(
                    speaker = "Kamu",
                    targetText = "すみません、北口はどちらですか？",
                    phoneticHint = "Sumimasen, kitaguchi wa dochira desu ka?",
                    translationIndonesia = "Permisi, pintu keluar utara ada di sebelah mana?"
                ),
                StoryDialogueLine(
                    speaker = "Petugas",
                    targetText = "まっすぐ行って、右に曲がってください。",
                    phoneticHint = "Massugu itte, migi ni magatte kudasai.",
                    translationIndonesia = "Silakan jalan lurus, lalu belok kanan."
                ),
                StoryDialogueLine(
                    speaker = "Kamu",
                    targetText = "ありがとうございます！とても助かりました。",
                    phoneticHint = "Arigatou gozaimasu! Totemo tasukarimashita.",
                    translationIndonesia = "Terima kasih banyak! Sangat membantu sekali."
                ),
            ),
            quiz = StoryQuestion(
                promptIndonesia = "Petunjuk arah manakah yang diberikan petugas?",
                options = listOf(
                    "Jalan lurus lalu belok kiri",
                    "Jalan lurus lalu belok kanan",
                    "Naik tangga ke lantai dua",
                    "Kembali ke peron pertama"
                ),
                correctIndex = 1,
                explanationIndonesia = "\"Massugu itte, migi ni magatte kudasai\" berarti jalan lurus lalu belok kanan."
            ),
        ),

        // ==================== MANDARIN ====================
        MiniStory(
            id = "story_zh_1",
            courseId = "zh",
            orderInCourse = 1,
            theme = "Kafe & Teh Susu",
            title = "Sarapan Hangat di Beijing",
            summary = "Memesan teh susu hangat dan bakpao isi sebelum berjalan-jalan di kota.",
            durationMinutes = 3,
            xpReward = 35,
            isFreeByDefault = true,
            unlockCoinCost = 0,
            dialogues = listOf(
                StoryDialogueLine(
                    speaker = "Pelayan",
                    targetText = "早上好！请问今天想喝点什么？",
                    phoneticHint = "Zǎo shang hǎo! Qǐng wèn jīn tiān xiǎng hē diǎn shén me?",
                    translationIndonesia = "Selamat pagi! Hari ini ingin minum apa?"
                ),
                StoryDialogueLine(
                    speaker = "Kamu",
                    targetText = "我要一杯热奶茶和两个包子。",
                    phoneticHint = "Wǒ yào yī bēi rè nǎi chá hé liǎng ge bāo zi.",
                    translationIndonesia = "Saya pesan satu gelas teh susu hangat dan dua bakpao."
                ),
                StoryDialogueLine(
                    speaker = "Pelayan",
                    targetText = "好的，马上为您端过来。",
                    phoneticHint = "Hǎo de, mǎ shàng wèi nín duān guò lái.",
                    translationIndonesia = "Baik, segera saya antarkan untuk Anda."
                ),
            ),
            quiz = StoryQuestion(
                promptIndonesia = "Apa arti kata \"liǎng ge bāo zi\" dalam pesanan tersebut?",
                options = listOf(
                    "Dua buah bakpao",
                    "Satu gelas jus jeruk",
                    "Satu piring sup mi",
                    "Satu botol air mineral"
                ),
                correctIndex = 0,
                explanationIndonesia = "\"Liǎng ge bāo zi\" (两个包子) berarti dua buah bakpao."
            ),
        ),
        MiniStory(
            id = "story_zh_2",
            courseId = "zh",
            orderInCourse = 2,
            theme = "Wisata & Kota",
            title = "Menuju Museum Kota",
            summary = "Bertanya arah menuju museum sejarah kepada warga lokal yang ramah.",
            durationMinutes = 3,
            xpReward = 40,
            isFreeByDefault = false,
            unlockCoinCost = 20,
            dialogues = listOf(
                StoryDialogueLine(
                    speaker = "Kamu",
                    targetText = "请问，历史博物馆在哪里？",
                    phoneticHint = "Qǐng wèn, lì shǐ bó wù guǎn zài nǎ lǐ?",
                    translationIndonesia = "Permisi, di mana letak museum sejarah?"
                ),
                StoryDialogueLine(
                    speaker = "Warga",
                    targetText = "很近，往前走两个路口往右转。",
                    phoneticHint = "Hěn jìn, wǎng qián zǒu liǎng ge lù kǒu wǎng yòu zhuǎn.",
                    translationIndonesia = "Dekat kok, jalan ke depan dua perempatan lalu belok kanan."
                ),
                StoryDialogueLine(
                    speaker = "Kamu",
                    targetText = "太谢谢您的帮忙了！",
                    phoneticHint = "Tài xiè xie nín de bāng máng le!",
                    translationIndonesia = "Terima kasih banyak atas bantuan Anda!"
                ),
            ),
            quiz = StoryQuestion(
                promptIndonesia = "Ke arah mana kamu harus berbelok setelah melewati dua perempatan?",
                options = listOf(
                    "Belok kanan",
                    "Belok kiri",
                    "Naik bus selama 30 menit",
                    "Museum sedang tutup hari ini"
                ),
                correctIndex = 0,
                explanationIndonesia = "\"Wǎng yòu zhuǎn\" (往右转) berarti belok ke arah kanan."
            ),
        ),
    ) + CatalogExpansionBuilders.buildExpansionStories("en", EnglishBank.entries, starterCount = 6) +
        CatalogExpansionBuilders.buildExpansionStories("ja", JapaneseBank.entries, starterCount = 2) +
        CatalogExpansionBuilders.buildExpansionStories("zh", MandarinBank.entries, starterCount = 2)

    private val storiesByCourseCache: Map<String, List<MiniStory>> by lazy {
        stories.groupBy { it.courseId }.mapValues { (_, list) -> list.sortedBy { it.orderInCourse } }
    }

    private val storiesByIdCache: Map<String, MiniStory> by lazy {
        stories.associateBy { it.id }
    }

    fun storiesForCourse(courseId: String): List<MiniStory> =
        storiesByCourseCache[courseId].orEmpty()

    fun storyById(storyId: String): MiniStory? =
        storiesByIdCache[storyId]
}
