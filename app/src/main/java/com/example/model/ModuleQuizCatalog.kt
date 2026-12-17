package com.example.model

object ModuleQuizCatalog {

    val moduleQuizzes: List<ModuleQuiz> = listOf(
        // ==================== ENGLISH ====================
        ModuleQuiz(
            id = "quiz_en_u1",
            courseId = "en",
            unitTitle = "Unit 1 · Salam & Dasar",
            title = "Kuis Akhir Modul 1: Salam & Dasar",
            subtitle = "Uji pemahaman sapaan, perkenalan, dan waktu dasar",
            xpBonus = 50,
            questions = listOf(
                ModuleQuizQuestion(
                    id = "q_en_u1_1",
                    promptIndonesia = "Ungkapan paling tepat saat pertama kali berkenalan dengan rekan baru adalah...",
                    targetPhrase = "Nice to meet you!",
                    phoneticHint = "/naɪs tuː miːt juː/",
                    options = listOf(
                        "Nice to meet you!",
                        "See you yesterday!",
                        "Excuse me, the bill please.",
                        "Turn left at the corner."
                    ),
                    correctIndex = 0,
                    explanationIndonesia = "'Nice to meet you!' digunakan untuk menyatakan senang bertemu saat berkenalan."
                ),
                ModuleQuizQuestion(
                    id = "q_en_u1_2",
                    promptIndonesia = "Pilih kalimat yang benar untuk menjawab pertanyaan \"How are you today?\"",
                    targetPhrase = "How are you today?",
                    phoneticHint = "/haʊ ɑːr juː təˈdeɪ/",
                    options = listOf(
                        "My name are Budi.",
                        "I'm doing great, thank you!",
                        "It is three tomorrow.",
                        "Where is the station?"
                    ),
                    correctIndex = 1,
                    explanationIndonesia = "'I'm doing great, thank you!' adalah respons ramah yang paling natural."
                ),
                ModuleQuizQuestion(
                    id = "q_en_u1_3",
                    promptIndonesia = "Manakah penulisan waktu yang tepat untuk pukul 3 sore?",
                    targetPhrase = "It is three PM",
                    phoneticHint = "/ɪt ɪz θriː piː em/",
                    options = listOf(
                        "It is three AM",
                        "It is thirteen AM",
                        "It is three PM",
                        "It are three PM"
                    ),
                    correctIndex = 2,
                    explanationIndonesia = "PM digunakan dari pukul 12 siang hingga menjelang tengah malam."
                ),
                ModuleQuizQuestion(
                    id = "q_en_u1_4",
                    promptIndonesia = "Lengkapi kalimat: \"See you ___ morning!\" (Sampai jumpa besok pagi!)",
                    targetPhrase = "See you tomorrow morning!",
                    phoneticHint = "/siː juː təˈmɒroʊ ˈmɔːrnɪŋ/",
                    options = listOf(
                        "yesterday",
                        "now",
                        "night",
                        "tomorrow"
                    ),
                    correctIndex = 3,
                    explanationIndonesia = "'Tomorrow morning' berarti besok pagi."
                ),
                ModuleQuizQuestion(
                    id = "q_en_u1_5",
                    promptIndonesia = "Apa arti ucapan \"Have a nice weekend!\"?",
                    targetPhrase = "Have a nice weekend!",
                    phoneticHint = "/hæv ə naɪs ˈwiːkend/",
                    options = listOf(
                        "Selamat menikmati akhir pekan!",
                        "Sampai bertemu kemarin!",
                        "Tolong catat waktunya!",
                        "Di mana jam dindingnya?"
                    ),
                    correctIndex = 0,
                    explanationIndonesia = "'Weekend' berarti akhir pekan (Sabtu–Minggu)."
                ),
            ),
        ),
        ModuleQuiz(
            id = "quiz_en_u2",
            courseId = "en",
            unitTitle = "Unit 2 · Kafe & Kuliner",
            title = "Kuis Akhir Modul 2: Kafe & Kuliner",
            subtitle = "Evaluasi cara memesan minuman dan meminta tagihan",
            xpBonus = 60,
            questions = listOf(
                ModuleQuizQuestion(
                    id = "q_en_u2_1",
                    promptIndonesia = "Cara paling sopan untuk memesan es latte kepada barista adalah...",
                    targetPhrase = "Could I have an iced latte, please?",
                    phoneticHint = "/kʊd aɪ hæv æn aɪst ˈlɑːteɪ pliːz/",
                    options = listOf(
                        "Could I have an iced latte, please?",
                        "Give me coffee fast.",
                        "Where is my latte?",
                        "I go to coffee."
                    ),
                    correctIndex = 0,
                    explanationIndonesia = "'Could I have ..., please?' adalah ungkapan sopan yang umum di kafe."
                ),
                ModuleQuizQuestion(
                    id = "q_en_u2_2",
                    promptIndonesia = "Jika barista bertanya \"For here or to go?\", apa arti \"to go\"?",
                    targetPhrase = "For here or to go?",
                    phoneticHint = "/fɔːr hɪər ɔːr tuː ɡoʊ/",
                    options = listOf(
                        "Minum di meja kafe",
                        "Dibawa pulang (take away)",
                        "Tambah es batu",
                        "Bayar dengan kartu"
                    ),
                    correctIndex = 1,
                    explanationIndonesia = "'For here' berarti dinikmati di tempat, sedangkan 'to go' berarti dibawa pulang."
                ),
                ModuleQuizQuestion(
                    id = "q_en_u2_3",
                    promptIndonesia = "Kalimat yang tepat untuk menanyakan hidangan vegetarian adalah...",
                    targetPhrase = "Do you have any vegetarian dishes?",
                    phoneticHint = "/duː juː hæv ˈeni ˌvedʒəˈteriən ˈdɪʃɪz/",
                    options = listOf(
                        "May I have the bill?",
                        "I would like one croissant.",
                        "Do you have any vegetarian dishes?",
                        "Turn right at the cafe."
                    ),
                    correctIndex = 2,
                    explanationIndonesia = "'Do you have any...' dipakai untuk menanyakan ketersediaan pilihan menu."
                ),
                ModuleQuizQuestion(
                    id = "q_en_u2_4",
                    promptIndonesia = "Apa arti kalimat \"Excuse me, may I have the bill?\"",
                    targetPhrase = "Excuse me, may I have the bill?",
                    phoneticHint = "/ɪkˈskjuːz miː, meɪ aɪ hæv ðə bɪl/",
                    options = listOf(
                        "Permisi, di mana pintu keluar?",
                        "Permisi, kopinya terlalu manis.",
                        "Permisi, boleh tambah air putih?",
                        "Permisi, boleh saya minta tagihannya?"
                    ),
                    correctIndex = 3,
                    explanationIndonesia = "'The bill' (atau 'the check') berarti struk/tagihan pembayaran."
                ),
                ModuleQuizQuestion(
                    id = "q_en_u2_5",
                    promptIndonesia = "Untuk meminta sedikit gula pada pesanan minuman, katakan...",
                    targetPhrase = "Less sugar, please.",
                    phoneticHint = "/les ˈʃʊɡər pliːz/",
                    options = listOf(
                        "Less sugar, please.",
                        "By card, please.",
                        "For here, thank you.",
                        "I like tables."
                    ),
                    correctIndex = 0,
                    explanationIndonesia = "'Less sugar' berarti kurangi gulanya."
                ),
            ),
        ),
        ModuleQuiz(
            id = "quiz_en_u3",
            courseId = "en",
            unitTitle = "Unit 3 · Perjalanan & Kota",
            title = "Kuis Akhir Modul 3: Perjalanan & Kota",
            subtitle = "Uji pemahaman arah jalan, stasiun, dan reservasi hotel",
            xpBonus = 70,
            questions = listOf(
                ModuleQuizQuestion(
                    id = "q_en_u3_1",
                    promptIndonesia = "Apa arti petunjuk \"Go straight and turn left at the corner\"?",
                    targetPhrase = "Go straight and turn left at the corner.",
                    phoneticHint = "/ɡoʊ streɪt ænd tɜːrn left æt ðə ˈkɔːrnər/",
                    options = listOf(
                        "Jalan lurus lalu belok kiri di tikungan.",
                        "Belok kanan setelah stasiun.",
                        "Putar balik di lampu merah.",
                        "Naik bus di seberang jalan."
                    ),
                    correctIndex = 0,
                    explanationIndonesia = "'Go straight' = jalan lurus, 'turn left' = belok kiri, 'at the corner' = di tikungan."
                ),
                ModuleQuizQuestion(
                    id = "q_en_u3_2",
                    promptIndonesia = "Pertanyaan yang benar untuk mencari stasiun kereta terdekat adalah...",
                    targetPhrase = "Where is the nearest train station?",
                    phoneticHint = "/weər ɪz ðə ˈnɪərɪst treɪn ˈsteɪʃən/",
                    options = listOf(
                        "What time is the train?",
                        "Where is the nearest train station?",
                        "Is breakfast included?",
                        "I have a reservation."
                    ),
                    correctIndex = 1,
                    explanationIndonesia = "'Where is the nearest ...' dipakai untuk menanyakan lokasi terdekat."
                ),
                ModuleQuizQuestion(
                    id = "q_en_u3_3",
                    promptIndonesia = "Saat check-in hotel atas nama Sari, kalimat yang tepat adalah...",
                    targetPhrase = "I have a reservation under Sari.",
                    phoneticHint = "/aɪ hæv ə ˌrezərˈveɪʃən ˈʌndər ˈsɑːri/",
                    options = listOf(
                        "I have a boarding pass.",
                        "Could I have the bill?",
                        "I have a reservation under Sari.",
                        "See you tomorrow morning."
                    ),
                    correctIndex = 2,
                    explanationIndonesia = "'Under [nama]' menunjukkan nama yang tercatat pada pemesanan kamar."
                ),
                ModuleQuizQuestion(
                    id = "q_en_u3_4",
                    promptIndonesia = "Kata yang tepat untuk melengkapi: \"Is ___ included in the room rate?\"",
                    targetPhrase = "Is breakfast included in the room rate?",
                    phoneticHint = "/ɪz ˈbrekfəst ɪnˈkluːdɪd ɪn ðə ruːm reɪt/",
                    options = listOf("traffic", "corner", "ticket", "breakfast"),
                    correctIndex = 3,
                    explanationIndonesia = "'Is breakfast included...' menanyakan apakah sarapan sudah termasuk harga kamar."
                ),
                ModuleQuizQuestion(
                    id = "q_en_u3_5",
                    promptIndonesia = "Apa arti pertanyaan \"Is it within walking distance?\"?",
                    targetPhrase = "Is it within walking distance?",
                    phoneticHint = "/ɪz ɪt wɪˈðɪn ˈwɔːkɪŋ ˈdɪstəns/",
                    options = listOf(
                        "Apakah cukup dekat untuk ditempuh jalan kaki?",
                        "Berapa nomor lantai kamar ini?",
                        "Apakah lift sedang diperbaiki?",
                        "Di mana loket pembelian tiket?"
                    ),
                    correctIndex = 0,
                    explanationIndonesia = "'Within walking distance' berarti terjangkau dengan berjalan kaki."
                ),
            ),
        ),

        // ==================== JAPANESE ====================
        ModuleQuiz(
            id = "quiz_ja_u1",
            courseId = "ja",
            unitTitle = "Unit 1 · Aisatsu & Dasar",
            title = "Kuis Akhir Modul 1: Aisatsu & Dasar",
            subtitle = "Uji pemahaman salam sopan dan perkenalan Bahasa Jepang",
            xpBonus = 50,
            questions = listOf(
                ModuleQuizQuestion(
                    id = "q_ja_u1_1",
                    promptIndonesia = "Salam pagi yang sopan dalam Bahasa Jepang adalah...",
                    targetPhrase = "おはようございます",
                    phoneticHint = "Ohayou gozaimasu",
                    options = listOf(
                        "おはようございます (Ohayou gozaimasu)",
                        "おやすみなさい (Oyasuminasai)",
                        "さようなら (Sayounara)",
                        "お水をください (Omizu o kudasai)"
                    ),
                    correctIndex = 0,
                    explanationIndonesia = "'Ohayou gozaimasu' adalah salam selamat pagi bentuk sopan."
                ),
                ModuleQuizQuestion(
                    id = "q_ja_u1_2",
                    promptIndonesia = "Kata serbaguna untuk permisi, maaf ringan, atau memanggil pelayan adalah...",
                    targetPhrase = "すみません",
                    phoneticHint = "Sumimasen",
                    options = listOf(
                        "Arigatou",
                        "Sumimasen",
                        "Konnichiwa",
                        "Desu"
                    ),
                    correctIndex = 1,
                    explanationIndonesia = "'Sumimasen' sangat sering dipakai di Jepang untuk permisi maupun meminta maaf."
                ),
                ModuleQuizQuestion(
                    id = "q_ja_u1_3",
                    promptIndonesia = "Lengkapi perkenalan: \"Watashi ___ Budi desu.\"",
                    targetPhrase = "わたしはブディです",
                    phoneticHint = "Watashi wa Budi desu",
                    options = listOf("o", "ka", "wa", "ni"),
                    correctIndex = 2,
                    explanationIndonesia = "Partikel 'wa' menandai subjek/topik kalimat ('Saya adalah Budi')."
                ),
                ModuleQuizQuestion(
                    id = "q_ja_u1_4",
                    promptIndonesia = "Bentuk sopan untuk mengucapkan terima kasih banyak adalah...",
                    targetPhrase = "ありがとうございます",
                    phoneticHint = "Arigatou gozaimasu",
                    options = listOf(
                        "Sumimasen desu",
                        "Kore wa nan desu ka",
                        "Eki wa doko",
                        "Arigatou gozaimasu"
                    ),
                    correctIndex = 3,
                    explanationIndonesia = "Tambahkan 'gozaimasu' setelah 'arigatou' untuk situasi sopan."
                ),
                ModuleQuizQuestion(
                    id = "q_ja_u1_5",
                    promptIndonesia = "Salam malam saat bertemu orang di Jepang adalah...",
                    targetPhrase = "こんばんは",
                    phoneticHint = "Konbanwa",
                    options = listOf(
                        "こんばんは (Konbanwa)",
                        "おはようございます (Ohayou gozaimasu)",
                        "いただきます (Itadakimasu)",
                        "お元気ですか (Ogenki desu ka)"
                    ),
                    correctIndex = 0,
                    explanationIndonesia = "'Konbanwa' dipakai untuk menyapa di waktu malam."
                ),
            ),
        ),
        ModuleQuiz(
            id = "quiz_ja_u2",
            courseId = "ja",
            unitTitle = "Unit 2 · Kafe & Ramen",
            title = "Kuis Akhir Modul 2: Kafe & Ramen",
            subtitle = "Evaluasi cara memesan minuman dan makanan di Jepang",
            xpBonus = 60,
            questions = listOf(
                ModuleQuizQuestion(
                    id = "q_ja_u2_1",
                    promptIndonesia = "Apa arti kalimat \"コーヒーをください (Koohii o kudasai)\"?",
                    targetPhrase = "コーヒーをください",
                    phoneticHint = "Koohii o kudasai",
                    options = listOf(
                        "Tolong pesan kopi.",
                        "Saya tidak minum kopi.",
                        "Di mana kedai kopi?",
                        "Kopinya gratis."
                    ),
                    correctIndex = 0,
                    explanationIndonesia = "Pola '[Benda] o kudasai' berarti 'Tolong berikan saya [benda]'."
                ),
                ModuleQuizQuestion(
                    id = "q_ja_u2_2",
                    promptIndonesia = "Bagaimana cara meminta air putih di restoran Jepang?",
                    targetPhrase = "お水をください",
                    phoneticHint = "Omizu o kudasai",
                    options = listOf(
                        "Oishii desu",
                        "Omizu o kudasai",
                        "Ohayou gozaimasu",
                        "Doko desu ka"
                    ),
                    correctIndex = 1,
                    explanationIndonesia = "'Omizu' berarti air putih minum."
                ),
                ModuleQuizQuestion(
                    id = "q_ja_u2_3",
                    promptIndonesia = "Ungkapan untuk memuji makanan yang enak adalah...",
                    targetPhrase = "おいしいです",
                    phoneticHint = "Oishii desu",
                    options = listOf(
                        "Sumimasen",
                        "Kudasai",
                        "Oishii desu",
                        "Sayounara"
                    ),
                    correctIndex = 2,
                    explanationIndonesia = "'Oishii desu' berarti 'Ini enak/lezat'."
                ),
                ModuleQuizQuestion(
                    id = "q_ja_u2_4",
                    promptIndonesia = "Ucapan syukur sesudah selesai makan di Jepang adalah...",
                    targetPhrase = "ごちそうさまでした",
                    phoneticHint = "Gochisousama deshita",
                    options = listOf(
                        "Itadakimasu",
                        "Oyasuminasai",
                        "Sumimasen",
                        "Gochisousama deshita"
                    ),
                    correctIndex = 3,
                    explanationIndonesia = "'Itadakimasu' sebelum makan, dan 'Gochisousama deshita' sesudah makan."
                ),
                ModuleQuizQuestion(
                    id = "q_ja_u2_5",
                    promptIndonesia = "Jika ingin meminta bon pembayaran di kasir, ucapkan...",
                    targetPhrase = "お会計お願いします",
                    phoneticHint = "Okaikei onegaishimasu",
                    options = listOf(
                        "Okaikei onegaishimasu",
                        "Konbanwa",
                        "Kitaguchi wa doko",
                        "Hajimemashite"
                    ),
                    correctIndex = 0,
                    explanationIndonesia = "'Okaikei' adalah pembayaran/tagihan."
                ),
            ),
        ),
        ModuleQuiz(
            id = "quiz_ja_u3",
            courseId = "ja",
            unitTitle = "Unit 3 · Stasiun & Arah",
            title = "Kuis Akhir Modul 3: Stasiun & Arah",
            subtitle = "Uji pemahaman bertanya lokasi stasiun kereta",
            xpBonus = 65,
            questions = listOf(
                ModuleQuizQuestion(
                    id = "q_ja_u3_1",
                    promptIndonesia = "Kata \"Eki\" (駅) dalam Bahasa Jepang berarti...",
                    targetPhrase = "駅",
                    phoneticHint = "Eki",
                    options = listOf(
                        "Stasiun kereta",
                        "Restoran ramen",
                        "Air putih",
                        "Selamat pagi"
                    ),
                    correctIndex = 0,
                    explanationIndonesia = "'Eki' adalah stasiun kereta api."
                ),
                ModuleQuizQuestion(
                    id = "q_ja_u3_2",
                    promptIndonesia = "Kata tanya yang berarti \"di mana\" adalah...",
                    targetPhrase = "どこですか",
                    phoneticHint = "Doko desu ka",
                    options = listOf("Kore", "Doko", "Omizu", "Watashi"),
                    correctIndex = 1,
                    explanationIndonesia = "'Doko' berarti di mana."
                ),
                ModuleQuizQuestion(
                    id = "q_ja_u3_3",
                    promptIndonesia = "Kalimat lengkap untuk bertanya \"Permisi, di mana stasiun?\" adalah...",
                    targetPhrase = "すみません、駅はどこですか？",
                    phoneticHint = "Sumimasen, eki wa doko desu ka?",
                    options = listOf(
                        "Arigatou, eki o kudasai.",
                        "Ohayou, watashi wa eki desu.",
                        "Sumimasen, eki wa doko desu ka?",
                        "Konnichiwa, oishii desu."
                    ),
                    correctIndex = 2,
                    explanationIndonesia = "Gabungkan 'Sumimasen' + 'Eki wa doko desu ka?'."
                ),
                ModuleQuizQuestion(
                    id = "q_ja_u3_4",
                    promptIndonesia = "Istilah \"北口 (Kitaguchi)\" merujuk pada...",
                    targetPhrase = "北口",
                    phoneticHint = "Kitaguchi",
                    options = listOf(
                        "Pintu keluar selatan",
                        "Pintu keluar barat",
                        "Pintu keluar timur",
                        "Pintu keluar utara"
                    ),
                    correctIndex = 3,
                    explanationIndonesia = "'Kita' berarti arah utara."
                ),
                ModuleQuizQuestion(
                    id = "q_ja_u3_5",
                    promptIndonesia = "Apa arti ungkapan \"近いです (Chikai desu)\" tentang jarak suatu tempat?",
                    targetPhrase = "近いです",
                    phoneticHint = "Chikai desu",
                    options = listOf(
                        "Jaraknya dekat",
                        "Jaraknya sangat jauh",
                        "Kereta datang terlambat",
                        "Tiketnya sudah habis"
                    ),
                    correctIndex = 0,
                    explanationIndonesia = "'Chikai' berarti dekat."
                ),
            ),
        ),

        // ==================== MANDARIN ====================
        ModuleQuiz(
            id = "quiz_zh_u1",
            courseId = "zh",
            unitTitle = "Unit 1 · Salam & Dasar",
            title = "Kuis Akhir Modul 1: Salam & Dasar",
            subtitle = "Uji pemahaman sapaan hangat Bahasa Mandarin",
            xpBonus = 50,
            questions = listOf(
                ModuleQuizQuestion(
                    id = "q_zh_u1_1",
                    promptIndonesia = "Apa arti ungkapan \"你好！你好吗？\"?",
                    targetPhrase = "你好！你好吗？",
                    phoneticHint = "Nǐ hǎo! Nǐ hǎo ma?",
                    options = listOf(
                        "Halo! Apa kabar?",
                        "Tolong tagihannya!",
                        "Di mana museum?",
                        "Satu gelas teh susu."
                    ),
                    correctIndex = 0,
                    explanationIndonesia = "'Nǐ hǎo' berarti halo dan 'Nǐ hǎo ma?' menanyakan kabar."
                ),
                ModuleQuizQuestion(
                    id = "q_zh_u1_2",
                    promptIndonesia = "Ucapan untuk \"Senang bertemu denganmu\" adalah...",
                    targetPhrase = "很高兴认识你",
                    phoneticHint = "Hěn gāo xìng rèn shi nǐ",
                    options = listOf("请问", "很高兴认识你", "买单", "洗手间"),
                    correctIndex = 1,
                    explanationIndonesia = "'Hěn gāo xìng rèn shi nǐ' digunakan saat berkenalan."
                ),
                ModuleQuizQuestion(
                    id = "q_zh_u1_3",
                    promptIndonesia = "Bagaimana mengucapkan \"Terima kasih banyak\" secara sopan?",
                    targetPhrase = "非常感谢",
                    phoneticHint = "Fēi cháng gǎn xiè",
                    options = listOf("早上好", "请问", "非常感谢", "热奶茶"),
                    correctIndex = 2,
                    explanationIndonesia = "'Fēi cháng gǎn xiè' berarti terima kasih banyak."
                ),
                ModuleQuizQuestion(
                    id = "q_zh_u1_4",
                    promptIndonesia = "Balasan yang tepat ketika seseorang berkata \"对不起 (Duì bu qǐ / Maaf)\" adalah...",
                    targetPhrase = "没关系",
                    phoneticHint = "Méi guān xi",
                    options = listOf(
                        "Zǎo shang hǎo",
                        "Mǎi dān",
                        "Dì tiě zhàn",
                        "Méi guān xi"
                    ),
                    correctIndex = 3,
                    explanationIndonesia = "'Méi guān xi' berarti 'tidak apa-apa / tidak masalah'."
                ),
                ModuleQuizQuestion(
                    id = "q_zh_u1_5",
                    promptIndonesia = "Apa arti ucapan \"明天见 (Míng tiān jiàn)\"?",
                    targetPhrase = "明天见",
                    phoneticHint = "Míng tiān jiàn",
                    options = listOf(
                        "Sampai jumpa besok",
                        "Selamat pagi semuanya",
                        "Nama saya Budi",
                        "Tolong segelas air"
                    ),
                    correctIndex = 0,
                    explanationIndonesia = "'Míng tiān' = besok, 'jiàn' = bertemu."
                ),
            ),
        ),
        ModuleQuiz(
            id = "quiz_zh_u2",
            courseId = "zh",
            unitTitle = "Unit 2 · Kafe & Teh Susu",
            title = "Kuis Akhir Modul 2: Kafe & Teh Susu",
            subtitle = "Evaluasi memesan minuman dan meminta tagihan",
            xpBonus = 55,
            questions = listOf(
                ModuleQuizQuestion(
                    id = "q_zh_u2_1",
                    promptIndonesia = "Apa arti \"请问，我要一杯热奶茶\"?",
                    targetPhrase = "请问，我要一杯热奶茶。",
                    phoneticHint = "Qǐng wèn, wǒ yào yī bēi rè nǎi chá.",
                    options = listOf(
                        "Permisi, saya pesan satu gelas teh susu hangat.",
                        "Dua gelas air dingin.",
                        "Selamat malam, teman.",
                        "Saya mencari stasiun."
                    ),
                    correctIndex = 0,
                    explanationIndonesia = "'Rè nǎi chá' (热奶茶) adalah teh susu hangat."
                ),
                ModuleQuizQuestion(
                    id = "q_zh_u2_2",
                    promptIndonesia = "Frasa yang digunakan untuk membuka pertanyaan dengan sopan adalah...",
                    targetPhrase = "请问",
                    phoneticHint = "qǐng wèn",
                    options = listOf("哪里", "请问", "朋友", "谢谢"),
                    correctIndex = 1,
                    explanationIndonesia = "'Qǐng wèn' (请问) berarti 'permisi / boleh saya bertanya'."
                ),
                ModuleQuizQuestion(
                    id = "q_zh_u2_3",
                    promptIndonesia = "Cara meminta bon/tagihan di restoran Tiongkok adalah...",
                    targetPhrase = "服务员，买单。",
                    phoneticHint = "Fú wù yuán, mǎi dān.",
                    options = listOf(
                        "早上好。",
                        "很高兴认识你。",
                        "服务员，买单。",
                        "你好吗？"
                    ),
                    correctIndex = 2,
                    explanationIndonesia = "'Mǎi dān' (买单) berarti meminta tagihan restoran."
                ),
                ModuleQuizQuestion(
                    id = "q_zh_u2_4",
                    promptIndonesia = "Istilah yang digunakan pelayan untuk menawarkan \"Dibungkus bawa pulang\" adalah...",
                    targetPhrase = "打包",
                    phoneticHint = "Dǎ bāo",
                    options = listOf("Hǎo chī", "Kā fēi", "Chū kǒu", "Dǎ bāo"),
                    correctIndex = 3,
                    explanationIndonesia = "'Dǎ bāo' berarti membungkus makanan bawa pulang."
                ),
                ModuleQuizQuestion(
                    id = "q_zh_u2_5",
                    promptIndonesia = "Untuk meminta minuman dengan sedikit gula tanpa es batu, katakan...",
                    targetPhrase = "少糖，去冰。",
                    phoneticHint = "Shǎo táng, qù bīng.",
                    options = listOf(
                        "少糖，去冰 (Shǎo táng, qù bīng)",
                        "一共多少钱 (Yī gòng duō shǎo qián)",
                        "不客气 (Bù kè qi)",
                        "明天见 (Míng tiān jiàn)"
                    ),
                    correctIndex = 0,
                    explanationIndonesia = "'Shǎo táng' = sedikit gula; 'qù bīng' = tanpa es batu."
                ),
            ),
        ),
        ModuleQuiz(
            id = "quiz_zh_u3",
            courseId = "zh",
            unitTitle = "Unit 3 · Stasiun & Tiket",
            title = "Kuis Akhir Modul 3: Stasiun & Tiket",
            subtitle = "Uji pemahaman bertanya arah dan fasilitas umum",
            xpBonus = 60,
            questions = listOf(
                ModuleQuizQuestion(
                    id = "q_zh_u3_1",
                    promptIndonesia = "Apa arti \"请问，地铁站在哪里？\"?",
                    targetPhrase = "请问，地铁站在哪里？",
                    phoneticHint = "Qǐng wèn, dì tiě zhàn zài nǎ lǐ?",
                    options = listOf(
                        "Permisi, di mana letak stasiun metro?",
                        "Permisi, berapa harga kopinya?",
                        "Halo, nama saya Budi.",
                        "Terima kasih atas makanannya."
                    ),
                    correctIndex = 0,
                    explanationIndonesia = "'Dì tiě zhàn' = stasiun kereta bawah tanah, 'zài nǎ lǐ?' = di mana."
                ),
                ModuleQuizQuestion(
                    id = "q_zh_u3_2",
                    promptIndonesia = "Jika ingin mencari toilet saat berwisata, katakan...",
                    targetPhrase = "洗手间在哪里？",
                    phoneticHint = "Xǐ shǒu jiān zài nǎ lǐ?",
                    options = listOf(
                        "服务员，买单。",
                        "洗手间在哪里？",
                        "一杯热奶茶。",
                        "非常感谢。"
                    ),
                    correctIndex = 1,
                    explanationIndonesia = "'Xǐ shǒu jiān' (洗手间) berarti kamar kecil / toilet."
                ),
                ModuleQuizQuestion(
                    id = "q_zh_u3_3",
                    promptIndonesia = "Kata \"请问\" paling tepat digunakan untuk...",
                    targetPhrase = "请问",
                    phoneticHint = "qǐng wèn",
                    options = listOf(
                        "Memesan kue manis",
                        "Mengucapkan selamat pagi",
                        "Memulai pertanyaan secara sopan",
                        "Menghitung uang kembalian"
                    ),
                    correctIndex = 2,
                    explanationIndonesia = "'Qǐng wèn' digunakan untuk menyapa atau memulai pertanyaan dengan sopan."
                ),
                ModuleQuizQuestion(
                    id = "q_zh_u3_4",
                    promptIndonesia = "Papan penunjuk \"出口 (Chū kǒu)\" menunjukkan arah ke...",
                    targetPhrase = "出口",
                    phoneticHint = "Chū kǒu",
                    options = listOf(
                        "Loket tiket",
                        "Kereta malam",
                        "Kafe lantai dua",
                        "Pintu keluar"
                    ),
                    correctIndex = 3,
                    explanationIndonesia = "'Chū kǒu' berarti pintu keluar."
                ),
                ModuleQuizQuestion(
                    id = "q_zh_u3_5",
                    promptIndonesia = "Apa arti ucapan \"离这里很近，不远\"?",
                    targetPhrase = "离这里很近，不远。",
                    phoneticHint = "Lí zhè lǐ hěn jìn, bù yuǎn.",
                    options = listOf(
                        "Dekat sekali dari sini, tidak jauh.",
                        "Harus naik pesawat dua jam.",
                        "Tiketnya terjual habis hari ini.",
                        "Silakan belok kiri dua kali."
                    ),
                    correctIndex = 0,
                    explanationIndonesia = "'Hěn jìn' berarti sangat dekat, 'bù yuǎn' berarti tidak jauh."
                ),
            ),
        ),
    ) + CatalogExpansionBuilders.buildExpansionModuleQuizzes("en", EnglishBank.entries) +
        CatalogExpansionBuilders.buildExpansionModuleQuizzes("ja", JapaneseBank.entries) +
        CatalogExpansionBuilders.buildExpansionModuleQuizzes("zh", MandarinBank.entries)

    private val quizzesByUnitKeyCache: Map<Pair<String, String>, ModuleQuiz> by lazy {
        moduleQuizzes.associateBy { it.courseId to it.unitTitle }
    }

    private val quizzesByIdCache: Map<String, ModuleQuiz> by lazy {
        moduleQuizzes.associateBy { it.id }
    }

    fun quizzesForCourse(courseId: String): List<ModuleQuiz> =
        moduleQuizzes.filter { it.courseId == courseId }

    fun quizForUnit(courseId: String, unitTitle: String): ModuleQuiz? =
        quizzesByUnitKeyCache[courseId to unitTitle]

    fun quizById(quizId: String): ModuleQuiz? =
        quizzesByIdCache[quizId]
}
