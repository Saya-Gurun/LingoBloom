package com.example.model

import com.example.R

object CurriculumCatalog {

    val lessons: List<Lesson> = listOf(
        // ==================== ENGLISH ====================
        Lesson(
            id = "en_u1_l1",
            courseId = "en",
            unitTitle = "Unit 1 · Salam & Dasar",
            orderInCourse = 1,
            title = "Sapaan Hangat Sehari-hari",
            subtitle = "Menyapa dengan ramah & memperkenalkan nama",
            durationMinutes = 5,
            xpReward = 35,
            isFreeByDefault = true,
            categoryTag = "Gratis",
            questions = listOf(
                QuizQuestion(
                    id = "en_u1_l1_q1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti ungkapan berikut dalam Bahasa Indonesia?",
                    targetPhrase = "Good morning, nice to meet you!",
                    phoneticHint = "/ɡʊd ˈmɔːrnɪŋ, naɪs tuː miːt juː/",
                    options = listOf(
                        "Selamat pagi, senang bertemu denganmu!",
                        "Selamat malam, sampai jumpa besok!",
                        "Permisi, di mana stasiun terdekat?",
                        "Terima kasih atas bantuannya!"
                    ),
                    correctAnswer = "Selamat pagi, senang bertemu denganmu!",
                    grammarTip = "'Nice to meet you' dipakai saat pertama kali berkenalan dengan seseorang."
                ),
                QuizQuestion(
                    id = "en_u1_l1_q2",
                    type = QuestionType.WORD_BUILDER,
                    promptIndonesia = "Susun kalimat: \"Nama saya Budi.\"",
                    targetPhrase = "My name is Budi",
                    phoneticHint = "/maɪ neɪm ɪz ˈbuːdi/",
                    options = emptyList(),
                    correctAnswer = "My name is Budi",
                    wordBank = listOf("is", "Budi", "My", "name", "am", "hello"),
                    grammarTip = "Gunakan pola 'My name is ...' untuk memperkenalkan diri secara sopan."
                ),
                QuizQuestion(
                    id = "en_u1_l1_q3",
                    type = QuestionType.FILL_BLANK,
                    promptIndonesia = "Lengkapi sapaan: \"How ___ you today?\"",
                    targetPhrase = "How are you today?",
                    phoneticHint = "/haʊ ɑːr juː təˈdeɪ/",
                    options = listOf("are", "is", "am", "be"),
                    correctAnswer = "are",
                    grammarTip = "Subjek 'you' selalu berpasangan dengan to-be 'are'."
                ),
                QuizQuestion(
                    id = "en_u1_l1_q4",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Pilih jawaban yang paling natural untuk \"How are you?\"",
                    targetPhrase = "How are you?",
                    phoneticHint = "/haʊ ɑːr juː/",
                    options = listOf(
                        "I'm doing great, thank you!",
                        "My house is green.",
                        "Yes, two coffees please.",
                        "See you on Monday."
                    ),
                    correctAnswer = "I'm doing great, thank you!",
                    grammarTip = "Selain 'I am fine', penutur asli sering memakai 'I'm doing great'."
                ),
                QuizQuestion(
                    id = "en_u1_l1_q5",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Ucapan perpisahan santai yang berarti \"Sampai jumpa lagi!\" adalah...",
                    targetPhrase = "See you later!",
                    phoneticHint = "/siː juː ˈleɪtər/",
                    options = listOf(
                        "See you later!",
                        "Nice to meet you!",
                        "Good morning!",
                        "Excuse me!"
                    ),
                    correctAnswer = "See you later!",
                    grammarTip = "'See you later' sangat umum dipakai saat berpisah dengan teman."
                ),
            ),
        ),
        Lesson(
            id = "en_u1_l2",
            courseId = "en",
            unitTitle = "Unit 1 · Salam & Dasar",
            orderInCourse = 2,
            title = "Angka & Waktu Santai",
            subtitle = "Menanyakan jam, hari, dan angka dasar",
            durationMinutes = 5,
            xpReward = 40,
            isFreeByDefault = false,
            categoryTag = "Dasar",
            questions = listOf(
                QuizQuestion(
                    id = "en_u1_l2_q1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Terjemahkan ke Bahasa Indonesia:",
                    targetPhrase = "What time is it right now?",
                    phoneticHint = "/wʌt taɪm ɪz ɪt raɪt naʊ/",
                    options = listOf(
                        "Jam berapa sekarang?",
                        "Hari apa hari ini?",
                        "Berapa harga tiket ini?",
                        "Kapan kereta berangkat?"
                    ),
                    correctAnswer = "Jam berapa sekarang?",
                    grammarTip = "'Right now' menekankan waktu saat ini juga."
                ),
                QuizQuestion(
                    id = "en_u1_l2_q2",
                    type = QuestionType.WORD_BUILDER,
                    promptIndonesia = "Susun kalimat: \"Sekarang jam tiga sore.\"",
                    targetPhrase = "It is three PM",
                    phoneticHint = "/ɪt ɪz θriː piː em/",
                    options = emptyList(),
                    correctAnswer = "It is three PM",
                    wordBank = listOf("three", "It", "PM", "is", "AM", "four"),
                    grammarTip = "Gunakan AM untuk tengah malam–siang, dan PM untuk siang–tengah malam."
                ),
                QuizQuestion(
                    id = "en_u1_l2_q3",
                    type = QuestionType.FILL_BLANK,
                    promptIndonesia = "Lengkapi: \"See you ___ morning!\"",
                    targetPhrase = "See you tomorrow morning!",
                    phoneticHint = "/siː juː təˈmɒroʊ ˈmɔːrnɪŋ/",
                    options = listOf("tomorrow", "yesterday", "clock", "minute"),
                    correctAnswer = "tomorrow",
                    grammarTip = "'Tomorrow morning' berarti besok pagi."
                ),
                QuizQuestion(
                    id = "en_u1_l2_q4",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti ungkapan \"Have a nice weekend!\"?",
                    targetPhrase = "Have a nice weekend!",
                    phoneticHint = "/hæv ə naɪs ˈwiːkend/",
                    options = listOf(
                        "Selamat menikmati akhir pekan!",
                        "Selamat ulang tahun!",
                        "Sampai jumpa tahun depan!",
                        "Jangan lupa sarapan pagi!"
                    ),
                    correctAnswer = "Selamat menikmati akhir pekan!",
                    grammarTip = "'Weekend' merujuk pada hari Sabtu dan Minggu."
                ),
                QuizQuestion(
                    id = "en_u1_l2_q5",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Bagaimana mengatakan \"Rapat dimulai pukul sembilan pagi\"?",
                    targetPhrase = "The meeting starts at nine AM.",
                    phoneticHint = "/ðə ˈmiːtɪŋ stɑːrts æt naɪn eɪ em/",
                    options = listOf(
                        "The meeting starts at nine AM.",
                        "The meeting sleeps at nine PM.",
                        "What day is the meeting?",
                        "Nine minutes are very fast."
                    ),
                    correctAnswer = "The meeting starts at nine AM.",
                    grammarTip = "Gunakan preposisi 'at' sebelum menyebutkan jam spesifik."
                ),
            ),
        ),
        Lesson(
            id = "en_u2_l1",
            courseId = "en",
            unitTitle = "Unit 2 · Kafe & Kuliner",
            orderInCourse = 7,
            title = "Memesan Kopi & Camilan",
            subtitle = "Pesan minuman dengan sopan di kedai kopi",
            durationMinutes = 5,
            xpReward = 45,
            isFreeByDefault = false,
            categoryTag = "Kuliner",
            questions = listOf(
                QuizQuestion(
                    id = "en_u2_l1_q1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa maksud kalimat sopan ini?",
                    targetPhrase = "Could I have an iced latte, please?",
                    phoneticHint = "/kʊd aɪ hæv æn aɪst ˈlɑːteɪ pliːz/",
                    options = listOf(
                        "Bolehkah saya pesan es latte?",
                        "Apakah kafe ini sudah tutup?",
                        "Di mana kasir pembayaran?",
                        "Saya tidak suka kopi pahit."
                    ),
                    correctAnswer = "Bolehkah saya pesan es latte?",
                    grammarTip = "'Could I have...' jauh lebih sopan daripada 'Give me...' saat memesan."
                ),
                QuizQuestion(
                    id = "en_u2_l1_q2",
                    type = QuestionType.WORD_BUILDER,
                    promptIndonesia = "Susun pesanan: \"Saya mau satu croissant.\"",
                    targetPhrase = "I would like one croissant",
                    phoneticHint = "/aɪ wʊd laɪk wʌn krwɑːˈsɒ̃/",
                    options = emptyList(),
                    correctAnswer = "I would like one croissant",
                    wordBank = listOf("like", "one", "would", "I", "croissant", "two"),
                    grammarTip = "'I would like...' adalah frasa standar yang ramah di restoran maupun kafe."
                ),
                QuizQuestion(
                    id = "en_u2_l1_q3",
                    type = QuestionType.FILL_BLANK,
                    promptIndonesia = "Lengkapi pertanyaan barista: \"For here or to ___?\"",
                    targetPhrase = "For here or to go?",
                    phoneticHint = "/fɔːr hɪər ɔːr tuː ɡoʊ/",
                    options = listOf("go", "stay", "eat", "come"),
                    correctAnswer = "go",
                    grammarTip = "'For here' = makan di tempat; 'To go' = bawa pulang (take away)."
                ),
                QuizQuestion(
                    id = "en_u2_l1_q4",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Jika ingin mengurangi gula di minuman, katakan:",
                    targetPhrase = "Less sugar, please.",
                    phoneticHint = "/les ˈʃʊɡər pliːz/",
                    options = listOf(
                        "Less sugar, please.",
                        "Extra salt, please.",
                        "Without cup, please.",
                        "Very hot ice, please."
                    ),
                    correctAnswer = "Less sugar, please.",
                    grammarTip = "'Less sugar' berarti sedikit gula, sedangkan 'no sugar' berarti tanpa gula."
                ),
                QuizQuestion(
                    id = "en_u2_l1_q5",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti ungkapan \"What size would you like?\" dari barista?",
                    targetPhrase = "What size would you like?",
                    phoneticHint = "/wʌt saɪz wʊd juː laɪk/",
                    options = listOf(
                        "Ukuran apa yang Anda inginkan?",
                        "Berapa nomor meja Anda?",
                        "Apakah Anda membawa kartu anggota?",
                        "Siapa nama pemesannya?"
                    ),
                    correctAnswer = "Ukuran apa yang Anda inginkan?",
                    grammarTip = "Ukuran standar kafe: small (kecil), medium (sedang), large (besar)."
                ),
            ),
        ),
        Lesson(
            id = "en_u2_l2",
            courseId = "en",
            unitTitle = "Unit 2 · Kafe & Kuliner",
            orderInCourse = 8,
            title = "Menanyakan Menu & Tagihan",
            subtitle = "Meminta rekomendasi dan membayar pesanan",
            durationMinutes = 5,
            xpReward = 50,
            isFreeByDefault = false,
            categoryTag = "Kuliner",
            questions = listOf(
                QuizQuestion(
                    id = "en_u2_l2_q1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Bagaimana cara meminta tagihan di restoran?",
                    targetPhrase = "Excuse me, may I have the bill?",
                    phoneticHint = "/ɪkˈskjuːz miː, meɪ aɪ hæv ðə bɪl/",
                    options = listOf(
                        "Permisi, boleh saya minta tagihannya?",
                        "Permisi, makanannya sangat lezat!",
                        "Saya mau tambah air mineral.",
                        "Apakah ada meja kosong?"
                    ),
                    correctAnswer = "Permisi, boleh saya minta tagihannya?",
                    grammarTip = "Di Inggris digunakan 'the bill', sedangkan di AS sering dipakai 'the check'."
                ),
                QuizQuestion(
                    id = "en_u2_l2_q2",
                    type = QuestionType.FILL_BLANK,
                    promptIndonesia = "Lengkapi: \"Do you have any ___ dishes?\"",
                    targetPhrase = "Do you have any vegetarian dishes?",
                    phoneticHint = "/duː juː hæv ˈeni ˌvedʒəˈteriən ˈdɪʃɪz/",
                    options = listOf("vegetarian", "table", "chair", "wallet"),
                    correctAnswer = "vegetarian",
                    grammarTip = "'Any' digunakan dalam kalimat tanya untuk menanyakan ketersediaan."
                ),
                QuizQuestion(
                    id = "en_u2_l2_q3",
                    type = QuestionType.WORD_BUILDER,
                    promptIndonesia = "Susun kalimat: \"Bisakah saya bayar pakai kartu?\"",
                    targetPhrase = "Can I pay by card",
                    phoneticHint = "/kæn aɪ peɪ baɪ kɑːrd/",
                    options = emptyList(),
                    correctAnswer = "Can I pay by card",
                    wordBank = listOf("pay", "card", "Can", "by", "I", "cash"),
                    grammarTip = "Gunakan 'pay by card' untuk kartu dan 'pay in cash' untuk tunai."
                ),
                QuizQuestion(
                    id = "en_u2_l2_q4",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti pertanyaan \"What do you recommend?\"",
                    targetPhrase = "What do you recommend?",
                    phoneticHint = "/wʌt duː juː ˌrekəˈmend/",
                    options = listOf(
                        "Menu apa yang Anda rekomendasikan?",
                        "Jam berapa restoran tutup?",
                        "Di mana letak kamar mandi?",
                        "Boleh saya pindah meja?"
                    ),
                    correctAnswer = "Menu apa yang Anda rekomendasikan?",
                    grammarTip = "Kalimat ini berguna saat ingin mencoba menu andalan restoran."
                ),
                QuizQuestion(
                    id = "en_u2_l2_q5",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Pilih pujian sopan untuk hidangan yang sangat lezat:",
                    targetPhrase = "Everything tastes delicious!",
                    phoneticHint = "/ˈevriθɪŋ teɪsts dɪˈlɪʃəs/",
                    options = listOf(
                        "Everything tastes delicious!",
                        "The menu is too heavy.",
                        "Please close the kitchen.",
                        "Where is my spoon?"
                    ),
                    correctAnswer = "Everything tastes delicious!",
                    grammarTip = "'Tastes delicious' memuji cita rasa makanan."
                ),
            ),
        ),
        Lesson(
            id = "en_u3_l1",
            courseId = "en",
            unitTitle = "Unit 3 · Perjalanan & Kota",
            orderInCourse = 13,
            title = "Tanya Arah & Transportasi",
            subtitle = "Menemukan stasiun, halte, dan belokan jalan",
            durationMinutes = 6,
            xpReward = 55,
            isFreeByDefault = false,
            categoryTag = "Travel",
            questions = listOf(
                QuizQuestion(
                    id = "en_u3_l1_q1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti petunjuk arah berikut?",
                    targetPhrase = "Go straight and turn left at the corner.",
                    phoneticHint = "/ɡoʊ streɪt ænd tɜːrn left æt ðə ˈkɔːrnər/",
                    options = listOf(
                        "Jalan lurus lalu belok kiri di tikungan.",
                        "Belok kanan sebelum lampu merah.",
                        "Naik kereta dari peron dua.",
                        "Seberangi jembatan di sebelah taman."
                    ),
                    correctAnswer = "Jalan lurus lalu belok kiri di tikungan.",
                    grammarTip = "'At the corner' berarti tepat di sudut/tikungan jalan."
                ),
                QuizQuestion(
                    id = "en_u3_l1_q2",
                    type = QuestionType.WORD_BUILDER,
                    promptIndonesia = "Susun kalimat: \"Di mana stasiun kereta?\"",
                    targetPhrase = "Where is the train station",
                    phoneticHint = "/weər ɪz ðə treɪn ˈsteɪʃən/",
                    options = emptyList(),
                    correctAnswer = "Where is the train station",
                    wordBank = listOf("train", "Where", "station", "is", "the", "bus"),
                    grammarTip = "Gunakan 'Where is the ...' untuk menanyakan lokasi spesifik."
                ),
                QuizQuestion(
                    id = "en_u3_l1_q3",
                    type = QuestionType.FILL_BLANK,
                    promptIndonesia = "Lengkapi: \"Cross the street at the ___ lights.\"",
                    targetPhrase = "Cross the street at the traffic lights.",
                    phoneticHint = "/krɒs ðə striːt æt ðə ˈtræfɪk laɪts/",
                    options = listOf("traffic", "window", "coffee", "pillow"),
                    correctAnswer = "traffic",
                    grammarTip = "'Traffic lights' adalah lampu lalu lintas."
                ),
                QuizQuestion(
                    id = "en_u3_l1_q4",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti \"Is it within walking distance?\" saat bertanya arah?",
                    targetPhrase = "Is it within walking distance?",
                    phoneticHint = "/ɪz ɪt wɪˈðɪn ˈwɔːkɪŋ ˈdɪstəns/",
                    options = listOf(
                        "Apakah bisa ditempuh dengan berjalan kaki?",
                        "Apakah kereta ini menuju bandara?",
                        "Berapa tarif taksi per kilometer?",
                        "Di mana loket pembelian tiket?"
                    ),
                    correctAnswer = "Apakah bisa ditempuh dengan berjalan kaki?",
                    grammarTip = "'Within walking distance' menanyakan apakah tempatnya cukup dekat untuk jalan kaki."
                ),
                QuizQuestion(
                    id = "en_u3_l1_q5",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Bagaimana menanyakan peron keberangkatan kereta?",
                    targetPhrase = "Which platform does the train leave from?",
                    phoneticHint = "/wɪtʃ ˈplætfɔːrm dʌz ðə treɪn liːv frɒm/",
                    options = listOf(
                        "Which platform does the train leave from?",
                        "How many bags do you carry?",
                        "May I have a room key?",
                        "This coffee is very warm."
                    ),
                    correctAnswer = "Which platform does the train leave from?",
                    grammarTip = "'Platform' berarti peron tempat penumpang naik kereta."
                ),
            ),
        ),
        Lesson(
            id = "en_u3_l2",
            courseId = "en",
            unitTitle = "Unit 3 · Perjalanan & Kota",
            orderInCourse = 14,
            title = "Check-in Hotel yang Lancar",
            subtitle = "Mengonfirmasi kamar dan fasilitas menginap",
            durationMinutes = 6,
            xpReward = 60,
            isFreeByDefault = false,
            categoryTag = "Travel",
            questions = listOf(
                QuizQuestion(
                    id = "en_u3_l2_q1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti ucapan tamu saat check-in ini?",
                    targetPhrase = "I have a reservation under Sari.",
                    phoneticHint = "/aɪ hæv ə ˌrezərˈveɪʃən ˈʌndər ˈsɑːri/",
                    options = listOf(
                        "Saya punya pemesanan kamar atas nama Sari.",
                        "Saya ingin membatalkan tiket pesawat.",
                        "Kamar mandi tidak memiliki air hangat.",
                        "Sarapan disajikan pukul tujuh pagi."
                    ),
                    correctAnswer = "Saya punya pemesanan kamar atas nama Sari.",
                    grammarTip = "'Under [nama]' dipakai untuk menyatakan nama pemesan reservasi."
                ),
                QuizQuestion(
                    id = "en_u3_l2_q2",
                    type = QuestionType.FILL_BLANK,
                    promptIndonesia = "Lengkapi: \"Is ___ included in the room rate?\"",
                    targetPhrase = "Is breakfast included in the room rate?",
                    phoneticHint = "/ɪz ˈbrekfəst ɪnˈkluːdɪd ɪn ðə ruːm reɪt/",
                    options = listOf("breakfast", "luggage", "passport", "traffic"),
                    correctAnswer = "breakfast",
                    grammarTip = "'Included' berarti sudah termasuk di dalam harga."
                ),
                QuizQuestion(
                    id = "en_u3_l2_q3",
                    type = QuestionType.WORD_BUILDER,
                    promptIndonesia = "Susun permintaan: \"Di mana lift-nya?\"",
                    targetPhrase = "Where is the elevator",
                    phoneticHint = "/weər ɪz ði ˈelɪveɪtər/",
                    options = emptyList(),
                    correctAnswer = "Where is the elevator",
                    wordBank = listOf("elevator", "the", "Where", "is", "stairs", "room"),
                    grammarTip = "'Elevator' (AS) atau 'lift' (Inggris) berarti lift."
                ),
                QuizQuestion(
                    id = "en_u3_l2_q4",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti kalimat \"What time is check-out?\"",
                    targetPhrase = "What time is check-out?",
                    phoneticHint = "/wʌt taɪm ɪz ˈtʃekaʊt/",
                    options = listOf(
                        "Jam berapa batas waktu keluar kamar?",
                        "Apakah handuk tambahan tersedia?",
                        "Bolehkah saya memesan taksi?",
                        "Di mana ruang kebugaran hotel?"
                    ),
                    correctAnswer = "Jam berapa batas waktu keluar kamar?",
                    grammarTip = "'Check-out' adalah waktu menyerahkan kembali kunci kamar saat selesai menginap."
                ),
                QuizQuestion(
                    id = "en_u3_l2_q5",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Jika ingin meminta kata sandi Wi-Fi hotel, ucapkan:",
                    targetPhrase = "What is the Wi-Fi password?",
                    phoneticHint = "/wʌt ɪz ðə ˈwaɪfaɪ ˈpæswɜːrd/",
                    options = listOf(
                        "What is the Wi-Fi password?",
                        "Could I have two pillows?",
                        "Please clean the lobby.",
                        "My flight is on time."
                    ),
                    correctAnswer = "What is the Wi-Fi password?",
                    grammarTip = "'Password' berarti kata sandi akses jaringan."
                ),
            ),
        ),

        // ==================== JAPANESE ====================
        Lesson(
            id = "ja_u1_l1",
            courseId = "ja",
            unitTitle = "Unit 1 · Aisatsu & Dasar",
            orderInCourse = 1,
            title = "Salam Sopan Bahasa Jepang",
            subtitle = "Ohayou, Konnichiwa, dan Yoroshiku",
            durationMinutes = 5,
            xpReward = 35,
            isFreeByDefault = true,
            categoryTag = "Gratis",
            questions = listOf(
                QuizQuestion(
                    id = "ja_u1_l1_q1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti ungkapan salam ini?",
                    targetPhrase = "おはようございます (Ohayou gozaimasu)",
                    phoneticHint = "o-ha-you go-za-i-masu",
                    options = listOf(
                        "Selamat pagi (sopan)",
                        "Selamat malam",
                        "Terima kasih banyak",
                        "Permisi sebentar"
                    ),
                    correctAnswer = "Selamat pagi (sopan)",
                    grammarTip = "Tambahkan 'gozaimasu' agar terdengar sopan kepada guru atau orang baru."
                ),
                QuizQuestion(
                    id = "ja_u1_l1_q2",
                    type = QuestionType.WORD_BUILDER,
                    promptIndonesia = "Susun perkenalan: \"Saya Budi, salam kenal.\"",
                    targetPhrase = "Watashi wa Budi desu",
                    phoneticHint = "wa-ta-shi wa Budi de-su",
                    options = emptyList(),
                    correctAnswer = "Watashi wa Budi desu",
                    wordBank = listOf("Budi", "Watashi", "desu", "wa", "arigatou"),
                    grammarTip = "Partikel 'wa' menandai topik kalimat, dan 'desu' menutup kalimat sopan."
                ),
                QuizQuestion(
                    id = "ja_u1_l1_q3",
                    type = QuestionType.FILL_BLANK,
                    promptIndonesia = "Lengkapi ucapan terima kasih sopan: \"Arigatou ___\"",
                    targetPhrase = "Arigatou gozaimasu",
                    phoneticHint = "a-ri-ga-tou go-za-i-masu",
                    options = listOf("gozaimasu", "sayonara", "sumimasen", "konbanwa"),
                    correctAnswer = "gozaimasu",
                    grammarTip = "'Arigatou gozaimasu' adalah bentuk sopan untuk berterima kasih."
                ),
                QuizQuestion(
                    id = "ja_u1_l1_q4",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Sapaan yang tepat untuk \"Selamat siang / Halo\" adalah:",
                    targetPhrase = "こんにちは",
                    phoneticHint = "Konnichiwa",
                    options = listOf(
                        "こんにちは (Konnichiwa)",
                        "おやすみなさい (Oyasuminasai)",
                        "いただきます (Itadakimasu)",
                        "さようなら (Sayounara)"
                    ),
                    correctAnswer = "こんにちは (Konnichiwa)",
                    grammarTip = "'Konnichiwa' dipakai pada siang hingga menjelang sore hari."
                ),
                QuizQuestion(
                    id = "ja_u1_l1_q5",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti ungkapan \"よろしくお願いします (Yoroshiku onegaishimasu)\" saat berkenalan?",
                    targetPhrase = "よろしくお願いします",
                    phoneticHint = "Yoroshiku onegaishimasu",
                    options = listOf(
                        "Mohon bimbingan dan kerja samanya (salam kenal)",
                        "Berapa harga tiket kereta?",
                        "Sampai bertemu bulan depan",
                        "Saya ingin memesan kopi panas"
                    ),
                    correctAnswer = "Mohon bimbingan dan kerja samanya (salam kenal)",
                    grammarTip = "Selalu diucapkan di akhir perkenalan diri agar terdengar sangat ramah."
                ),
            ),
        ),
        Lesson(
            id = "ja_u1_l2",
            courseId = "ja",
            unitTitle = "Unit 1 · Aisatsu & Dasar",
            orderInCourse = 2,
            title = "Permisi & Maaf Sehari-hari",
            subtitle = "Menggunakan Sumimasen dan Konbanwa dengan tepat",
            durationMinutes = 5,
            xpReward = 40,
            isFreeByDefault = false,
            categoryTag = "Dasar",
            questions = listOf(
                QuizQuestion(
                    id = "ja_u1_l2_q1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Kapan kata ini digunakan di Jepang?",
                    targetPhrase = "すみません (Sumimasen)",
                    phoneticHint = "su-mi-ma-sen",
                    options = listOf(
                        "Permisi, maaf, atau memanggil pelayan",
                        "Selamat ulang tahun",
                        "Saya sudah kenyang",
                        "Sampai jumpa minggu depan"
                    ),
                    correctAnswer = "Permisi, maaf, atau memanggil pelayan",
                    grammarTip = "'Sumimasen' serbaguna: bisa untuk meminta maaf ringan maupun memanggil staf."
                ),
                QuizQuestion(
                    id = "ja_u1_l2_q2",
                    type = QuestionType.FILL_BLANK,
                    promptIndonesia = "Lengkapi: \"___, kore wa nan desu ka?\"",
                    targetPhrase = "Sumimasen, kore wa nan desu ka?",
                    phoneticHint = "su-mi-ma-sen, ko-re wa nan de-su ka",
                    options = listOf("Sumimasen", "Oyasumi", "Itadakimasu", "Kudasai"),
                    correctAnswer = "Sumimasen",
                    grammarTip = "'Kore wa nan desu ka?' berarti 'Ini apa?'."
                ),
                QuizQuestion(
                    id = "ja_u1_l2_q3",
                    type = QuestionType.WORD_BUILDER,
                    promptIndonesia = "Susun kalimat: \"Ini buku.\"",
                    targetPhrase = "Kore wa hon desu",
                    phoneticHint = "ko-re wa hon de-su",
                    options = emptyList(),
                    correctAnswer = "Kore wa hon desu",
                    wordBank = listOf("hon", "Kore", "desu", "wa", "eki", "mizu"),
                    grammarTip = "'Kore' = ini; 'Hon' = buku."
                ),
                QuizQuestion(
                    id = "ja_u1_l2_q4",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Sapaan yang tepat pada malam hari adalah:",
                    targetPhrase = "こんばんは",
                    phoneticHint = "Konbanwa",
                    options = listOf(
                        "こんばんは (Konbanwa)",
                        "おはようございます (Ohayou gozaimasu)",
                        "ごちそうさま (Gochisousama)",
                        "はじめまして (Hajimemashite)"
                    ),
                    correctAnswer = "こんばんは (Konbanwa)",
                    grammarTip = "'Konbanwa' artinya selamat malam saat bertemu orang."
                ),
                QuizQuestion(
                    id = "ja_u1_l2_q5",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Bagaimana mengucapkan \"Selamat tidur / Selamat beristirahat\"?",
                    targetPhrase = "おやすみなさい",
                    phoneticHint = "Oyasuminasai",
                    options = listOf(
                        "おやすみなさい (Oyasuminasai)",
                        "ありがとうございます (Arigatou gozaimasu)",
                        "すみません (Sumimasen)",
                        "いってきます (Ittekimasu)"
                    ),
                    correctAnswer = "おやすみなさい (Oyasuminasai)",
                    grammarTip = "'Oyasuminasai' dipakai menjelang tidur malam."
                ),
            ),
        ),
        Lesson(
            id = "ja_u2_l1",
            courseId = "ja",
            unitTitle = "Unit 2 · Kafe & Ramen",
            orderInCourse = 7,
            title = "Pesan Makanan dengan Kudasai",
            subtitle = "Memesan kopi, teh hijau, dan ramen",
            durationMinutes = 5,
            xpReward = 45,
            isFreeByDefault = false,
            categoryTag = "Kuliner",
            questions = listOf(
                QuizQuestion(
                    id = "ja_u2_l1_q1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti pesanan ini?",
                    targetPhrase = "コーヒーをください (Koohii o kudasai)",
                    phoneticHint = "koo-hii o ku-da-sai",
                    options = listOf(
                        "Tolong pesan kopi.",
                        "Kopinya sudah dingin.",
                        "Saya membuat kopi sendiri.",
                        "Tidak usah pakai gula."
                    ),
                    correctAnswer = "Tolong pesan kopi.",
                    grammarTip = "Pola '[Benda] o kudasai' sangat praktis untuk memesan makanan atau minuman."
                ),
                QuizQuestion(
                    id = "ja_u2_l1_q2",
                    type = QuestionType.WORD_BUILDER,
                    promptIndonesia = "Susun kalimat: \"Tolong air putih.\"",
                    targetPhrase = "Omizu o kudasai",
                    phoneticHint = "o-mi-zu o ku-da-sai",
                    options = emptyList(),
                    correctAnswer = "Omizu o kudasai",
                    wordBank = listOf("kudasai", "Omizu", "o", "wa", "desu"),
                    grammarTip = "Partikel 'o' (を) menghubungkan objek dengan kata kerja permintaan."
                ),
                QuizQuestion(
                    id = "ja_u2_l1_q3",
                    type = QuestionType.FILL_BLANK,
                    promptIndonesia = "Lengkapi: \"Ramen o hitotsu ___.\"",
                    targetPhrase = "Ramen o hitotsu kudasai.",
                    phoneticHint = "raamen o hitotsu kudasai",
                    options = listOf("kudasai", "desu", "doko", "ohayou"),
                    correctAnswer = "kudasai",
                    grammarTip = "'Hitotsu' berarti satu buah/porsi untuk kata benda umum."
                ),
                QuizQuestion(
                    id = "ja_u2_l1_q4",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Bagaimana memuji makanan yang terasa lezat dalam Bahasa Jepang?",
                    targetPhrase = "おいしいです",
                    phoneticHint = "Oishii desu",
                    options = listOf(
                        "おいしいです (Oishii desu)",
                        "さむいです (Samui desu)",
                        "たかいです (Takai desu)",
                        "あついです (Atsui desu)"
                    ),
                    correctAnswer = "おいしいです (Oishii desu)",
                    grammarTip = "'Oishii' berarti enak/lezat."
                ),
                QuizQuestion(
                    id = "ja_u2_l1_q5",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti kata \"おちゃ (Ocha)\" di kedai makanan Jepang?",
                    targetPhrase = "おちゃ (Ocha)",
                    phoneticHint = "o-cha",
                    options = listOf(
                        "Teh hijau / teh Jepang",
                        "Nasi goreng",
                        "Sup miso",
                        "Kue cokelat"
                    ),
                    correctAnswer = "Teh hijau / teh Jepang",
                    grammarTip = "'Ocha' merujuk pada teh tradisional Jepang, biasanya teh hijau."
                ),
            ),
        ),
        Lesson(
            id = "ja_u2_l2",
            courseId = "ja",
            unitTitle = "Unit 2 · Kafe & Ramen",
            orderInCourse = 8,
            title = "Dialog Pembayaran & Etika Restoran",
            subtitle = "Meminta bon, menyebut porsi, dan berterima kasih",
            durationMinutes = 5,
            xpReward = 50,
            isFreeByDefault = false,
            categoryTag = "Kuliner",
            questions = listOf(
                QuizQuestion(
                    id = "ja_u2_l2_q1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti ungkapan \"お会計お願いします (Okaikei onegaishimasu)\"?",
                    targetPhrase = "お会計お願いします",
                    phoneticHint = "Okaikei onegaishimasu",
                    options = listOf(
                        "Tolong tagihan pembayarannya",
                        "Tolong tambah dua kursi",
                        "Makanannya masih dimasak",
                        "Apakah restoran punya Wi-Fi?"
                    ),
                    correctAnswer = "Tolong tagihan pembayarannya",
                    grammarTip = "'Okaikei' adalah istilah sopan untuk tagihan/pembayaran di kasir."
                ),
                QuizQuestion(
                    id = "ja_u2_l2_q2",
                    type = QuestionType.WORD_BUILDER,
                    promptIndonesia = "Susun kalimat sebelum makan: \"Selamat menikmati makanan.\"",
                    targetPhrase = "Itadakimasu arigatou gozaimasu",
                    phoneticHint = "i-ta-da-ki-masu a-ri-ga-tou go-za-i-masu",
                    options = emptyList(),
                    correctAnswer = "Itadakimasu arigatou gozaimasu",
                    wordBank = listOf("arigatou", "Itadakimasu", "gozaimasu", "desu", "o"),
                    grammarTip = "Ucapkan 'Itadakimasu' sebelum mulai menyantap hidangan."
                ),
                QuizQuestion(
                    id = "ja_u2_l2_q3",
                    type = QuestionType.FILL_BLANK,
                    promptIndonesia = "Setelah selesai makan di Jepang, ucapkan: \"Gochisousama ___\"",
                    targetPhrase = "Gochisousama deshita",
                    phoneticHint = "go-chi-sou-sama de-shi-ta",
                    options = listOf("deshita", "kudasai", "doko", "imasu"),
                    correctAnswer = "deshita",
                    grammarTip = "'Gochisousama deshita' menunjukkan rasa syukur kepada koki atas hidangan."
                ),
                QuizQuestion(
                    id = "ja_u2_l2_q4",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Jika makanan sangat panas, kata sifat yang tepat adalah:",
                    targetPhrase = "あついです",
                    phoneticHint = "Atsui desu",
                    options = listOf(
                        "あついです (Atsui desu)",
                        "つめたいです (Tsumetai desu)",
                        "かるいです (Karui desu)",
                        "ひろいです (Hiroi desu)"
                    ),
                    correctAnswer = "あついです (Atsui desu)",
                    grammarTip = "'Atsui' dipakai untuk suhu panas (cuaca atau makanan/minuman)."
                ),
                QuizQuestion(
                    id = "ja_u2_l2_q5",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Bagaimana bertanya \"Apakah pembayaran kartu diterima?\"?",
                    targetPhrase = "カードは使えますか",
                    phoneticHint = "Kaado wa tsukaemasu ka",
                    options = listOf(
                        "カードは使えますか (Kaado wa tsukaemasu ka?)",
                        "お水はどこですか (Omizu wa doko desu ka?)",
                        "いくら食べますか (Ikura tabemasu ka?)",
                        "お名前は何ですか (Onamae wa nan desu ka?)"
                    ),
                    correctAnswer = "カードは使えますか (Kaado wa tsukaemasu ka?)",
                    grammarTip = "'Tsukaemasu ka?' berarti 'Apakah bisa digunakan?'."
                ),
            ),
        ),
        Lesson(
            id = "ja_u3_l1",
            courseId = "ja",
            unitTitle = "Unit 3 · Stasiun & Arah",
            orderInCourse = 13,
            title = "Mencari Stasiun Kereta",
            subtitle = "Bertanya arah dengan Doko desu ka",
            durationMinutes = 5,
            xpReward = 50,
            isFreeByDefault = false,
            categoryTag = "Travel",
            questions = listOf(
                QuizQuestion(
                    id = "ja_u3_l1_q1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti pertanyaan ini?",
                    targetPhrase = "駅はどこですか (Eki wa doko desu ka?)",
                    phoneticHint = "e-ki wa do-ko de-su ka",
                    options = listOf(
                        "Di manakah stasiun kereta?",
                        "Berapa harga tiket kereta?",
                        "Apakah kereta sudah tiba?",
                        "Kapan stasiun ini dibuka?"
                    ),
                    correctAnswer = "Di manakah stasiun kereta?",
                    grammarTip = "'Eki' = stasiun, 'doko' = di mana, dan akhiran 'ka' menandakan pertanyaan."
                ),
                QuizQuestion(
                    id = "ja_u3_l1_q2",
                    type = QuestionType.WORD_BUILDER,
                    promptIndonesia = "Susun kalimat: \"Permisi, di mana toiletnya?\"",
                    targetPhrase = "Toire wa doko desu ka",
                    phoneticHint = "to-i-re wa do-ko de-su ka",
                    options = emptyList(),
                    correctAnswer = "Toire wa doko desu ka",
                    wordBank = listOf("doko", "Toire", "ka", "wa", "desu", "eki"),
                    grammarTip = "'Toire' adalah kata serapan untuk toilet / kamar kecil."
                ),
                QuizQuestion(
                    id = "ja_u3_l1_q3",
                    type = QuestionType.FILL_BLANK,
                    promptIndonesia = "Lengkapi petunjuk arah: \"Massugu itte, ___ ni magarimasu.\" (Lurus, lalu belok kanan)",
                    targetPhrase = "Massugu itte, migi ni magarimasu.",
                    phoneticHint = "mas-su-gu it-te, mi-gi ni ma-ga-ri-ma-su",
                    options = listOf("migi", "ue", "shita", "mae"),
                    correctAnswer = "migi",
                    grammarTip = "'Migi' = kanan; 'Hidari' = kiri; 'Massugu' = lurus."
                ),
                QuizQuestion(
                    id = "ja_u3_l1_q4",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti kata \"ちかてつ (Chikatetsu)\"?",
                    targetPhrase = "ちかてつ",
                    phoneticHint = "Chikatetsu",
                    options = listOf(
                        "Kereta bawah tanah (Subway/Metro)",
                        "Pesawat terbang",
                        "Kapal feri",
                        "Taksi bandara"
                    ),
                    correctAnswer = "Kereta bawah tanah (Subway/Metro)",
                    grammarTip = "Gabungan huruf 'bawah tanah' + 'besi/rel' membentuk kata subway."
                ),
                QuizQuestion(
                    id = "ja_u3_l1_q5",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Jika ingin bertanya \"Kereta ini pergi ke Shibuya?\", katakan:",
                    targetPhrase = "これは渋谷に行きますか",
                    phoneticHint = "Kore wa Shibuya ni ikimasu ka",
                    options = listOf(
                        "これは渋谷に行きますか (Kore wa Shibuya ni ikimasu ka?)",
                        "渋谷は美味しいですか (Shibuya wa oishii desu ka?)",
                        "お水はいくらですか (Omizu wa ikura desu ka?)",
                        "渋谷は昨日ですか (Shibuya wa kinou desu ka?)"
                    ),
                    correctAnswer = "これは渋谷に行きますか (Kore wa Shibuya ni ikimasu ka?)",
                    grammarTip = "Partikel 'ni' (atau 'e') dipakai bersama kata kerja tujuan 'ikimasu' (pergi)."
                ),
            ),
        ),
        Lesson(
            id = "ja_u3_l2",
            courseId = "ja",
            unitTitle = "Unit 3 · Stasiun & Arah",
            orderInCourse = 14,
            title = "Navigasi Gerbang & Pintu Keluar",
            subtitle = "Memahami pintu utara, selatan, serta waktu tempuh",
            durationMinutes = 5,
            xpReward = 55,
            isFreeByDefault = false,
            categoryTag = "Travel",
            questions = listOf(
                QuizQuestion(
                    id = "ja_u3_l2_q1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti istilah \"北口 (Kitaguchi)\" pada papan petunjuk stasiun?",
                    targetPhrase = "北口",
                    phoneticHint = "Kitaguchi",
                    options = listOf(
                        "Pintu keluar utara",
                        "Loket tiket anak",
                        "Jalur kereta cepat",
                        "Ruang tunggu VIP"
                    ),
                    correctAnswer = "Pintu keluar utara",
                    grammarTip = "'Kita' = utara, 'Minami' = selatan, 'Higashi' = timur, 'Nishi' = barat, '-guchi' = pintu."
                ),
                QuizQuestion(
                    id = "ja_u3_l2_q2",
                    type = QuestionType.WORD_BUILDER,
                    promptIndonesia = "Susun kalimat: \"Naik taksi sampai hotel.\"",
                    targetPhrase = "Takushii de hoteru made ikimasu",
                    phoneticHint = "ta-ku-shii de ho-te-ru ma-de i-ki-ma-su",
                    options = emptyList(),
                    correctAnswer = "Takushii de hoteru made ikimasu",
                    wordBank = listOf("hoteru", "Takushii", "made", "de", "ikimasu", "wa"),
                    grammarTip = "Partikel 'de' menandai alat transportasi yang dipakai."
                ),
                QuizQuestion(
                    id = "ja_u3_l2_q3",
                    type = QuestionType.FILL_BLANK,
                    promptIndonesia = "Lengkapi: \"Eki kara aruite ___ desu.\" (Sepuluh menit berjalan kaki dari stasiun)",
                    targetPhrase = "Eki kara aruite juppun desu.",
                    phoneticHint = "e-ki ka-ra a-ru-i-te jup-pun de-su",
                    options = listOf("juppun", "sanbon", "futari", "ichimai"),
                    correctAnswer = "juppun",
                    grammarTip = "'Juppun' berarti 10 menit."
                ),
                QuizQuestion(
                    id = "ja_u3_l2_q4",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Kata \"ちかい (Chikai)\" dalam menjelaskan jarak berarti:",
                    targetPhrase = "近いです",
                    phoneticHint = "Chikai desu",
                    options = listOf(
                        "Dekat",
                        "Sangat jauh",
                        "Tertutup",
                        "Terlambat"
                    ),
                    correctAnswer = "Dekat",
                    grammarTip = "'Chikai' = dekat; 'Tooi' = jauh."
                ),
                QuizQuestion(
                    id = "ja_u3_l2_q5",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Bagaimana menanyakan \"Berapa menit dari sini?\" dalam Bahasa Jepang?",
                    targetPhrase = "ここから何分ですか",
                    phoneticHint = "Koko kara nanpun desu ka",
                    options = listOf(
                        "ここから何分ですか (Koko kara nanpun desu ka?)",
                        "これは誰ですか (Kore wa dare desu ka?)",
                        "お元気ですか (Ogenki desu ka?)",
                        "メニューをください (Menyuu o kudasai)"
                    ),
                    correctAnswer = "ここから何分ですか (Koko kara nanpun desu ka?)",
                    grammarTip = "'Koko kara' = dari sini; 'nanpun' = berapa menit."
                ),
            ),
        ),

        // ==================== MANDARIN ====================
        Lesson(
            id = "zh_u1_l1",
            courseId = "zh",
            unitTitle = "Unit 1 · Salam & Dasar",
            orderInCourse = 1,
            title = "Nǐ hǎo & Perkenalan Ramah",
            subtitle = "Sapaan hangat dan menanyakan kabar",
            durationMinutes = 5,
            xpReward = 35,
            isFreeByDefault = true,
            categoryTag = "Gratis",
            questions = listOf(
                QuizQuestion(
                    id = "zh_u1_l1_q1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti sapaan Bahasa Mandarin ini?",
                    targetPhrase = "你好！你好吗？",
                    phoneticHint = "Nǐ hǎo! Nǐ hǎo ma?",
                    options = listOf(
                        "Halo! Apa kabar?",
                        "Selamat tidur!",
                        "Di mana stasiun?",
                        "Sampai bertemu tahun depan!"
                    ),
                    correctAnswer = "Halo! Apa kabar?",
                    grammarTip = "'Nǐ hǎo' artinya halo, dan akhiran 'ma' membentuk pertanyaan ya/tidak."
                ),
                QuizQuestion(
                    id = "zh_u1_l1_q2",
                    type = QuestionType.WORD_BUILDER,
                    promptIndonesia = "Susun kalimat: \"Terima kasih banyak, teman!\"",
                    targetPhrase = "Fei chang xie xie peng you",
                    phoneticHint = "Fei chang xie xie peng you",
                    options = emptyList(),
                    correctAnswer = "Fei chang xie xie peng you",
                    wordBank = listOf("xie", "Fei", "chang", "xie", "peng", "you", "hao"),
                    grammarTip = "'Fēi cháng xiè xie' berarti terima kasih banyak."
                ),
                QuizQuestion(
                    id = "zh_u1_l1_q3",
                    type = QuestionType.FILL_BLANK,
                    promptIndonesia = "Lengkapi balasan: \"Bù kè ___!\" (Sama-sama!)",
                    targetPhrase = "不客气！",
                    phoneticHint = "Bù kè qi!",
                    options = listOf("qi", "ma", "ni", "le"),
                    correctAnswer = "qi",
                    grammarTip = "'Bù kè qi' adalah balasan ramah untuk ucapan terima kasih."
                ),
                QuizQuestion(
                    id = "zh_u1_l1_q4",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Ucapan yang tepat untuk \"Selamat pagi\" adalah:",
                    targetPhrase = "早上好！",
                    phoneticHint = "Zǎo shang hǎo!",
                    options = listOf(
                        "早上好 (Zǎo shang hǎo)",
                        "再见 (Zài jiàn)",
                        "对不起 (Duì bu qǐ)",
                        "买单 (Mǎi dān)"
                    ),
                    correctAnswer = "早上好 (Zǎo shang hǎo)",
                    grammarTip = "Di pagi hari Anda juga boleh menyapa singkat dengan 'Zǎo!'."
                ),
                QuizQuestion(
                    id = "zh_u1_l1_q5",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti ungkapan \"我叫安迪，很高兴认识你\"?",
                    targetPhrase = "我叫安迪，很高兴认识你。",
                    phoneticHint = "Wǒ jiào Ān dí, hěn gāo xìng rèn shi nǐ.",
                    options = listOf(
                        "Nama saya Andi, senang berkenalan denganmu.",
                        "Saya ingin makan dua porsi bakmi.",
                        "Stasiun kereta ada di sebelah kiri.",
                        "Hari ini cuacanya sangat dingin."
                    ),
                    correctAnswer = "Nama saya Andi, senang berkenalan denganmu.",
                    grammarTip = "'Wǒ jiào [Nama]' adalah cara memperkenalkan nama diri."
                ),
            ),
        ),
        Lesson(
            id = "zh_u1_l2",
            courseId = "zh",
            unitTitle = "Unit 1 · Salam & Dasar",
            orderInCourse = 2,
            title = "Permisi, Maaf & Perpisahan",
            subtitle = "Berbicara sopan dan berpamitan secara natural",
            durationMinutes = 5,
            xpReward = 40,
            isFreeByDefault = false,
            categoryTag = "Dasar",
            questions = listOf(
                QuizQuestion(
                    id = "zh_u1_l2_q1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti ungkapan \"对不起，没关系\"?",
                    targetPhrase = "对不起，没关系。",
                    phoneticHint = "Duì bu qǐ, méi guān xi.",
                    options = listOf(
                        "Maaf — Tidak apa-apa.",
                        "Selamat malam — Selamat pagi.",
                        "Berapa harganya? — Dua puluh yuan.",
                        "Silakan duduk — Terima kasih."
                    ),
                    correctAnswer = "Maaf — Tidak apa-apa.",
                    grammarTip = "'Duì bu qǐ' berarti maaf, dan dibalas dengan 'Méi guān xi'."
                ),
                QuizQuestion(
                    id = "zh_u1_l2_q2",
                    type = QuestionType.WORD_BUILDER,
                    promptIndonesia = "Susun kalimat: \"Sampai jumpa besok!\"",
                    targetPhrase = "Ming tian jian",
                    phoneticHint = "Míng tiān jiàn",
                    options = emptyList(),
                    correctAnswer = "Ming tian jian",
                    wordBank = listOf("jian", "Ming", "tian", "zao", "hao"),
                    grammarTip = "'Míng tiān' = besok; 'jiàn' = bertemu."
                ),
                QuizQuestion(
                    id = "zh_u1_l2_q3",
                    type = QuestionType.FILL_BLANK,
                    promptIndonesia = "Lengkapi: \"___, wǒ kě yǐ wèn yī ge wèn tí ma?\" (Permisi, boleh saya bertanya?)",
                    targetPhrase = "请问，我可以问一个问题吗？",
                    phoneticHint = "Qǐng wèn, wǒ kě yǐ wèn yī ge wèn tí ma?",
                    options = listOf("Qǐng wèn", "Zài jiàn", "Wǎn ān", "Hǎo chī"),
                    correctAnswer = "Qǐng wèn",
                    grammarTip = "'Qǐng wèn' dipakai untuk membuka pertanyaan dengan sopan."
                ),
                QuizQuestion(
                    id = "zh_u1_l2_q4",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Kata ganti yang lebih hormat dari \"nǐ\" kepada orang yang lebih tua atau tamu adalah:",
                    targetPhrase = "您",
                    phoneticHint = "Nín",
                    options = listOf(
                        "您 (Nín)",
                        "他 (Tā)",
                        "我们 (Wǒ men)",
                        "谁 (Shéi)"
                    ),
                    correctAnswer = "您 (Nín)",
                    grammarTip = "Karakter '您' menambahkan radikal hati (心) di bawah '你' sebagai tanda hormat."
                ),
                QuizQuestion(
                    id = "zh_u1_l2_q5",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti ucapan perpisahan \"再见，一路平安\"?",
                    targetPhrase = "再见，一路平安！",
                    phoneticHint = "Zài jiàn, yī lù píng ān!",
                    options = listOf(
                        "Sampai jumpa, semoga selamat di perjalanan!",
                        "Selamat makan, silakan tambah nasinya!",
                        "Maaf, saya salah masuk ruangan!",
                        "Ayo minum teh bersama besok!"
                    ),
                    correctAnswer = "Sampai jumpa, semoga selamat di perjalanan!",
                    grammarTip = "'Yī lù píng ān' berarti semoga perjalananmu aman dan lancar."
                ),
            ),
        ),
        Lesson(
            id = "zh_u2_l1",
            courseId = "zh",
            unitTitle = "Unit 2 · Kafe & Teh Susu",
            orderInCourse = 7,
            title = "Pesan Teh Susu di Kedai",
            subtitle = "Ungkapan sopan Qǐng wèn & Wǒ yào",
            durationMinutes = 5,
            xpReward = 45,
            isFreeByDefault = false,
            categoryTag = "Kuliner",
            questions = listOf(
                QuizQuestion(
                    id = "zh_u2_l1_q1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti kalimat berikut?",
                    targetPhrase = "请问，我要一杯热奶茶。",
                    phoneticHint = "Qǐng wèn, wǒ yào yī bēi rè nǎi chá.",
                    options = listOf(
                        "Permisi, saya pesan satu gelas teh susu hangat.",
                        "Tolong bawakan segelas air dingin.",
                        "Saya ingin membayar dengan uang tunai.",
                        "Kedai ini buka pukul sembilan pagi."
                    ),
                    correctAnswer = "Permisi, saya pesan satu gelas teh susu hangat.",
                    grammarTip = "'Qǐng wèn' (请问) selalu membuat pertanyaan atau pesanan terdengar sopan."
                ),
                QuizQuestion(
                    id = "zh_u2_l1_q2",
                    type = QuestionType.WORD_BUILDER,
                    promptIndonesia = "Susun pesanan: \"Saya mau satu cangkir kopi.\"",
                    targetPhrase = "Wo yao yi bei ka fei",
                    phoneticHint = "Wǒ yào yī bēi kā fēi",
                    options = emptyList(),
                    correctAnswer = "Wo yao yi bei ka fei",
                    wordBank = listOf("bei", "ka", "Wo", "fei", "yao", "yi", "cha"),
                    grammarTip = "'Yī bēi' (一杯) = satu gelas/cangkir."
                ),
                QuizQuestion(
                    id = "zh_u2_l1_q3",
                    type = QuestionType.FILL_BLANK,
                    promptIndonesia = "Lengkapi: \"Qǐng gěi wǒ ___ rè shuǐ.\" (Tolong beri saya segelas air hangat)",
                    targetPhrase = "请给我一杯热水。",
                    phoneticHint = "Qǐng gěi wǒ yī bēi rè shuǐ.",
                    options = listOf("yī bēi", "yī běn", "yī jiàn", "yī liàng"),
                    correctAnswer = "yī bēi",
                    grammarTip = "Gunakan penggolong 'bēi' untuk semua minuman dalam gelas."
                ),
                QuizQuestion(
                    id = "zh_u2_l1_q4",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Jika ingin es kopi (bukan kopi panas), kata sifat di depan \"kā fēi\" adalah:",
                    targetPhrase = "冰咖啡",
                    phoneticHint = "Bīng kā fēi",
                    options = listOf(
                        "冰 (Bīng - es/dingin)",
                        "辣 (Là - pedas)",
                        "贵 (Guì - mahal)",
                        "远 (Yuǎn - jauh)"
                    ),
                    correctAnswer = "冰 (Bīng - es/dingin)",
                    grammarTip = "'Bīng' berarti es dingin, sedangkan 'rè' berarti panas/hangat."
                ),
                QuizQuestion(
                    id = "zh_u2_l1_q5",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti permintaan \"少糖，去冰\" saat memesan minuman?",
                    targetPhrase = "少糖，去冰。",
                    phoneticHint = "Shǎo táng, qù bīng.",
                    options = listOf(
                        "Sedikit gula, tanpa es batu",
                        "Tambah gula ganda dan es batu",
                        "Ukuran gelas besar untuk dibawa pulang",
                        "Minum di tempat dengan sedotan kertas"
                    ),
                    correctAnswer = "Sedikit gula, tanpa es batu",
                    grammarTip = "'Shǎo táng' = sedikit gula; 'qù bīng' = tanpa es."
                ),
            ),
        ),
        Lesson(
            id = "zh_u2_l2",
            courseId = "zh",
            unitTitle = "Unit 2 · Kafe & Teh Susu",
            orderInCourse = 8,
            title = "Minta Menu & Bayar Tagihan",
            subtitle = "Memesan makanan dan menyelesaikan pembayaran",
            durationMinutes = 5,
            xpReward = 50,
            isFreeByDefault = false,
            categoryTag = "Kuliner",
            questions = listOf(
                QuizQuestion(
                    id = "zh_u2_l2_q1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti ungkapan \"服务员，请给我看一下菜单\"?",
                    targetPhrase = "服务员，请给我看一下菜单。",
                    phoneticHint = "Fú wù yuán, qǐng gěi wǒ kàn yī xià cài dān.",
                    options = listOf(
                        "Pelayan, tolong perlihatkan daftar menunya.",
                        "Pelayan, meja ini masih basah.",
                        "Pelayan, saya mau pesan dua kursi.",
                        "Pelayan, restoran tutup jam berapa?"
                    ),
                    correctAnswer = "Pelayan, tolong perlihatkan daftar menunya.",
                    grammarTip = "'Cài dān' berarti daftar menu makanan."
                ),
                QuizQuestion(
                    id = "zh_u2_l2_q2",
                    type = QuestionType.WORD_BUILDER,
                    promptIndonesia = "Susun kalimat: \"Makanan ini sungguh lezat!\"",
                    targetPhrase = "Zhe ge cai zhen hao chi",
                    phoneticHint = "Zhè ge cài zhēn hǎo chī",
                    options = emptyList(),
                    correctAnswer = "Zhe ge cai zhen hao chi",
                    wordBank = listOf("hao", "Zhe", "chi", "ge", "zhen", "cai", "he"),
                    grammarTip = "'Hǎo chī' = lezat (makanan); 'hǎo hē' = enak (minuman)."
                ),
                QuizQuestion(
                    id = "zh_u2_l2_q3",
                    type = QuestionType.FILL_BLANK,
                    promptIndonesia = "Untuk meminta tagihan di restoran, katakan: \"Fú wù yuán, ___!\"",
                    targetPhrase = "服务员，买单！",
                    phoneticHint = "Fú wù yuán, mǎi dān!",
                    options = listOf("mǎi dān", "qǐng zuò", "zài jiàn", "xiū xi"),
                    correctAnswer = "mǎi dān",
                    grammarTip = "'Mǎi dān' (买单) adalah frasa standar untuk meminta bon pembayaran."
                ),
                QuizQuestion(
                    id = "zh_u2_l2_q4",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti pertanyaan pelayan \"在这里吃还是打包？\"?",
                    targetPhrase = "在这里吃还是打包？",
                    phoneticHint = "Zài zhè lǐ chī hái shì dǎ bāo?",
                    options = listOf(
                        "Makan di sini atau dibungkus bawa pulang?",
                        "Mau bayar tunai atau pakai kartu?",
                        "Apakah mau tambah cabai atau bawang?",
                        "Datang berdua atau bertiga?"
                    ),
                    correctAnswer = "Makan di sini atau dibungkus bawa pulang?",
                    grammarTip = "'Dǎ bāo' (打包) berarti membungkus makanan untuk dibawa pulang."
                ),
                QuizQuestion(
                    id = "zh_u2_l2_q5",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Bagaimana cara bertanya \"Total semuanya berapa uang?\"?",
                    targetPhrase = "一共多少钱？",
                    phoneticHint = "Yī gòng duō shǎo qián?",
                    options = listOf(
                        "一共多少钱 (Yī gòng duō shǎo qián?)",
                        "几点开门 (Jǐ diǎn kāi mén?)",
                        "洗手间在哪 (Xǐ shǒu jiān zài nǎ?)",
                        "天气怎么样 (Tiān qì zěn me yàng?)"
                    ),
                    correctAnswer = "一共多少钱 (Yī gòng duō shǎo qián?)",
                    grammarTip = "'Yī gòng' berarti total keseluruhan."
                ),
            ),
        ),
        Lesson(
            id = "zh_u3_l1",
            courseId = "zh",
            unitTitle = "Unit 3 · Stasiun & Tiket",
            orderInCourse = 13,
            title = "Menjelajah Pusat Kota",
            subtitle = "Menanyakan lokasi dengan Zài nǎ lǐ?",
            durationMinutes = 5,
            xpReward = 50,
            isFreeByDefault = false,
            categoryTag = "Travel",
            questions = listOf(
                QuizQuestion(
                    id = "zh_u3_l1_q1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti pertanyaan wisata ini?",
                    targetPhrase = "请问，地铁站在哪里？",
                    phoneticHint = "Qǐng wèn, dì tiě zhàn zài nǎ lǐ?",
                    options = listOf(
                        "Permisi, di mana letak stasiun metro?",
                        "Apakah museum buka hari Minggu?",
                        "Berapa harga tiket masuknya?",
                        "Saya suka pemandangan kota malam."
                    ),
                    correctAnswer = "Permisi, di mana letak stasiun metro?",
                    grammarTip = "'Dì tiě zhàn' = stasiun kereta bawah tanah; 'zài nǎ lǐ' = ada di mana."
                ),
                QuizQuestion(
                    id = "zh_u3_l1_q2",
                    type = QuestionType.WORD_BUILDER,
                    promptIndonesia = "Susun pertanyaan: \"Di mana toiletnya?\"",
                    targetPhrase = "Xi shou jian zai na li",
                    phoneticHint = "Xǐ shǒu jiān zài nǎ lǐ",
                    options = emptyList(),
                    correctAnswer = "Xi shou jian zai na li",
                    wordBank = listOf("zai", "Xi", "na", "shou", "jian", "li", "ma"),
                    grammarTip = "Pola '[Tempat] zài nǎ lǐ?' bisa dipakai untuk menanyakan lokasi mana pun."
                ),
                QuizQuestion(
                    id = "zh_u3_l1_q3",
                    type = QuestionType.FILL_BLANK,
                    promptIndonesia = "Lengkapi petunjuk jalan: \"Wǎng qián zhí ___, rán hòu yòu zhuǎn.\" (Jalan lurus lalu belok kanan)",
                    targetPhrase = "往前直走，然后右转。",
                    phoneticHint = "Wǎng qián zhí zǒu, rán hòu yòu zhuǎn.",
                    options = listOf("zǒu", "chī", "hē", "mǎi"),
                    correctAnswer = "zǒu",
                    grammarTip = "'Zhí zǒu' berarti jalan lurus ke depan."
                ),
                QuizQuestion(
                    id = "zh_u3_l1_q4",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti kata \"左转 (Zuǒ zhuǎn)\"?",
                    targetPhrase = "左转",
                    phoneticHint = "Zuǒ zhuǎn",
                    options = listOf(
                        "Belok kiri",
                        "Belok kanan",
                        "Naik tangga",
                        "Berhenti di sini"
                    ),
                    correctAnswer = "Belok kiri",
                    grammarTip = "'Zuǒ' = kiri; 'Yòu' = kanan."
                ),
                QuizQuestion(
                    id = "zh_u3_l1_q5",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Bagaimana mengucapkan \"Saya mau beli dua lembar tiket kereta\"?",
                    targetPhrase = "我要买两张火车票。",
                    phoneticHint = "Wǒ yào mǎi liǎng zhāng huǒ chē piào.",
                    options = listOf(
                        "我要买两张火车票 (Wǒ yào mǎi liǎng zhāng huǒ chē piào.)",
                        "我要喝两杯牛奶 (Wǒ yào hē liǎng bēi niú nǎi.)",
                        "今天星期五 (Jīn tiān xīng qī wǔ.)",
                        "我住在二楼 (Wǒ zhù zài èr lóu.)"
                    ),
                    correctAnswer = "我要买两张火车票 (Wǒ yào mǎi liǎng zhāng huǒ chē piào.)",
                    grammarTip = "'Huǒ chē piào' berarti tiket kereta api."
                ),
            ),
        ),
        Lesson(
            id = "zh_u3_l2",
            courseId = "zh",
            unitTitle = "Unit 3 · Stasiun & Tiket",
            orderInCourse = 14,
            title = "Rute, Jarak & Waktu Tempuh",
            subtitle = "Bertanya jarak tempuh dan halte tujuan",
            durationMinutes = 5,
            xpReward = 55,
            isFreeByDefault = false,
            categoryTag = "Travel",
            questions = listOf(
                QuizQuestion(
                    id = "zh_u3_l2_q1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti pertanyaan \"从这里走路要多久？\"?",
                    targetPhrase = "从这里走路要多久？",
                    phoneticHint = "Cóng zhè lǐ zǒu lù yào duō jiǔ?",
                    options = listOf(
                        "Dari sini jalan kaki butuh berapa lama?",
                        "Apakah kereta cepat berhenti di kota ini?",
                        "Berapa harga taksi ke bandara?",
                        "Kapan museum mulai dibuka?"
                    ),
                    correctAnswer = "Dari sini jalan kaki butuh berapa lama?",
                    grammarTip = "'Duō jiǔ' menanyakan durasi waktu ('berapa lama')."
                ),
                QuizQuestion(
                    id = "zh_u3_l2_q2",
                    type = QuestionType.WORD_BUILDER,
                    promptIndonesia = "Susun kalimat: \"Berjalan kaki sepuluh menit saja.\"",
                    targetPhrase = "Zou lu shi fen zhong",
                    phoneticHint = "Zǒu lù shí fēn zhōng",
                    options = emptyList(),
                    correctAnswer = "Zou lu shi fen zhong",
                    wordBank = listOf("fen", "Zou", "zhong", "lu", "shi", "dian"),
                    grammarTip = "'Fēn zhōng' berarti menit durasi."
                ),
                QuizQuestion(
                    id = "zh_u3_l2_q3",
                    type = QuestionType.FILL_BLANK,
                    promptIndonesia = "Lengkapi: \"Lí zhè lǐ hěn ___, bù yuǎn.\" (Sangat dekat dari sini, tidak jauh)",
                    targetPhrase = "离这里很近，不远。",
                    phoneticHint = "Lí zhè lǐ hěn jìn, bù yuǎn.",
                    options = listOf("jìn", "lěng", "rè", "màn"),
                    correctAnswer = "jìn",
                    grammarTip = "'Hěn jìn' = sangat dekat; 'Bù yuǎn' = tidak jauh."
                ),
                QuizQuestion(
                    id = "zh_u3_l2_q4",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Apa arti istilah \"出口 (Chū kǒu)\" di stasiun?",
                    targetPhrase = "出口",
                    phoneticHint = "Chū kǒu",
                    options = listOf(
                        "Pintu keluar",
                        "Pintu masuk",
                        "Loket informasi",
                        "Ruang bagasi"
                    ),
                    correctAnswer = "Pintu keluar",
                    grammarTip = "'Chū kǒu' = pintu keluar; 'Rù kǒu' = pintu masuk."
                ),
                QuizQuestion(
                    id = "zh_u3_l2_q5",
                    type = QuestionType.MULTIPLE_CHOICE,
                    promptIndonesia = "Jika ingin memastikan arah ke bandara kepada petugas, katakan:",
                    targetPhrase = "这辆车去机场吗？",
                    phoneticHint = "Zhè liàng chē qù jī chǎng ma?",
                    options = listOf(
                        "这辆车去机场吗 (Zhè liàng chē qù jī chǎng ma?)",
                        "这件衣服好看吗 (Zhè jiàn yī fu hǎo kàn ma?)",
                        "你喜欢喝茶吗 (Nǐ xǐ huan hē chá ma?)",
                        "现在几点了 (Xiàn zài jǐ diǎn le?)"
                    ),
                    correctAnswer = "这辆车去机场吗 (Zhè liàng chē qù jī chǎng ma?)",
                    grammarTip = "'Jī chǎng' berarti bandara; 'liàng' adalah kata penggolong kendaraan."
                ),
            ),
        ),
    ) +
        CatalogExpansionBuilders.buildStarterUnitExtraLessons("en", EnglishBank.entries, unitNumber = 1, startingOrder = 3) +
        CatalogExpansionBuilders.buildStarterUnitExtraLessons("en", EnglishBank.entries, unitNumber = 2, startingOrder = 9) +
        CatalogExpansionBuilders.buildStarterUnitExtraLessons("en", EnglishBank.entries, unitNumber = 3, startingOrder = 15) +
        CatalogExpansionBuilders.buildExpansionLessons("en", EnglishBank.entries, startingOrder = 19) +
        CatalogExpansionBuilders.buildStarterUnitExtraLessons("ja", JapaneseBank.entries, unitNumber = 1, startingOrder = 3) +
        CatalogExpansionBuilders.buildStarterUnitExtraLessons("ja", JapaneseBank.entries, unitNumber = 2, startingOrder = 9) +
        CatalogExpansionBuilders.buildStarterUnitExtraLessons("ja", JapaneseBank.entries, unitNumber = 3, startingOrder = 15) +
        CatalogExpansionBuilders.buildExpansionLessons("ja", JapaneseBank.entries, startingOrder = 19) +
        CatalogExpansionBuilders.buildStarterUnitExtraLessons("zh", MandarinBank.entries, unitNumber = 1, startingOrder = 3) +
        CatalogExpansionBuilders.buildStarterUnitExtraLessons("zh", MandarinBank.entries, unitNumber = 2, startingOrder = 9) +
        CatalogExpansionBuilders.buildStarterUnitExtraLessons("zh", MandarinBank.entries, unitNumber = 3, startingOrder = 15) +
        CatalogExpansionBuilders.buildExpansionLessons("zh", MandarinBank.entries, startingOrder = 19)

    private val starterFlashcards: List<FlashcardItem> = listOf(
        // English flashcards
        FlashcardItem(
            id = "fc_en_1",
            courseId = "en",
            category = FlashcardCategory.GREETINGS,
            frontWord = "Good morning!",
            phonetic = "/ɡʊd ˈmɔːrnɪŋ/",
            meaningIndonesia = "Selamat pagi!",
            exampleTarget = "Good morning! Did you sleep well?",
            exampleIndonesia = "Selamat pagi! Apakah tidurmu nyenyak?",
            culturalNote = "Dipakai mulai bangun tidur hingga pukul 12 siang.",
            illustrationRes = R.drawable.img_hero_garden,
        ),
        FlashcardItem(
            id = "fc_en_2",
            courseId = "en",
            category = FlashcardCategory.GREETINGS,
            frontWord = "Nice to meet you",
            phonetic = "/naɪs tuː miːt juː/",
            meaningIndonesia = "Senang bertemu denganmu",
            exampleTarget = "Hi, I'm Rina. Nice to meet you!",
            exampleIndonesia = "Hai, saya Rina. Senang bertemu denganmu!",
            culturalNote = "Cocok untuk perkenalan santai maupun profesional.",
            illustrationRes = R.drawable.img_flashcard_greetings,
        ),
        FlashcardItem(
            id = "fc_en_3",
            courseId = "en",
            category = FlashcardCategory.CAFE,
            frontWord = "Iced Latte, please",
            phonetic = "/aɪst ˈlɑːteɪ pliːz/",
            meaningIndonesia = "Tolong es latte",
            exampleTarget = "Could I get a medium iced latte, please?",
            exampleIndonesia = "Boleh saya pesan satu es latte ukuran sedang?",
            culturalNote = "Menambahkan 'please' di akhir selalu terdengar lebih ramah.",
            illustrationRes = R.drawable.img_flashcard_cafe,
        ),
        FlashcardItem(
            id = "fc_en_4",
            courseId = "en",
            category = FlashcardCategory.CAFE,
            frontWord = "May I have the bill?",
            phonetic = "/meɪ aɪ hæv ðə bɪl/",
            meaningIndonesia = "Boleh saya minta tagihannya?",
            exampleTarget = "Excuse me, may I have the bill when you're ready?",
            exampleIndonesia = "Permisi, boleh minta tagihannya kalau sudah sempat?",
            culturalNote = "Frasa sopan saat ingin membayar di kafe atau restoran.",
            illustrationRes = R.drawable.img_flashcard_cafe,
        ),
        FlashcardItem(
            id = "fc_en_5",
            courseId = "en",
            category = FlashcardCategory.TRAVEL,
            frontWord = "Where is the station?",
            phonetic = "/weər ɪz ðə ˈsteɪʃən/",
            meaningIndonesia = "Di mana stasiunnya?",
            exampleTarget = "Excuse me, where is the nearest train station?",
            exampleIndonesia = "Permisi, di mana stasiun kereta terdekat?",
            culturalNote = "Tambahkan 'nearest' untuk mencari lokasi paling dekat.",
            illustrationRes = R.drawable.img_flashcard_travel,
        ),
        FlashcardItem(
            id = "fc_en_6",
            courseId = "en",
            category = FlashcardCategory.TRAVEL,
            frontWord = "Boarding pass",
            phonetic = "/ˈbɔːrdɪŋ pæs/",
            meaningIndonesia = "Tiket naik pesawat / pas naik",
            exampleTarget = "Please show your passport and boarding pass.",
            exampleIndonesia = "Silakan tunjukkan paspor dan boarding pass Anda.",
            culturalNote = "Dokumen wajib sebelum masuk gerbang keberangkatan bandara.",
            illustrationRes = R.drawable.img_flashcard_travel,
        ),
        FlashcardItem(
            id = "fc_en_7",
            courseId = "en",
            category = FlashcardCategory.CONVERSATION,
            frontWord = "Could you speak slower?",
            phonetic = "/kʊd juː spiːk ˈsloʊər/",
            meaningIndonesia = "Bisakah berbicara lebih pelan?",
            exampleTarget = "Sorry, could you speak a little slower, please?",
            exampleIndonesia = "Maaf, bisakah Anda bicara sedikit lebih pelan?",
            culturalNote = "Sangat berguna saat mendengar penutur asli bicara cepat.",
            illustrationRes = R.drawable.img_flashcard_conversation,
        ),
        FlashcardItem(
            id = "fc_en_8",
            courseId = "en",
            category = FlashcardCategory.CONVERSATION,
            frontWord = "Thank you very much",
            phonetic = "/θæŋk juː ˈveri mʌtʃ/",
            meaningIndonesia = "Terima kasih banyak",
            exampleTarget = "Thank you very much for your help today!",
            exampleIndonesia = "Terima kasih banyak atas bantuanmu hari ini!",
            culturalNote = "Bentuk sopan yang selalu menghangatkan percakapan.",
            illustrationRes = R.drawable.img_flashcard_conversation,
        ),

        // Japanese flashcards
        FlashcardItem(
            id = "fc_ja_1",
            courseId = "ja",
            category = FlashcardCategory.GREETINGS,
            frontWord = "こんにちは",
            phonetic = "Konnichiwa",
            meaningIndonesia = "Halo / Selamat siang",
            exampleTarget = "こんにちは、お元気ですか？",
            exampleIndonesia = "Halo, apakah kabarmu baik?",
            culturalNote = "Salam serbaguna pada siang hingga sore hari.",
            illustrationRes = R.drawable.img_hero_garden,
        ),
        FlashcardItem(
            id = "fc_ja_2",
            courseId = "ja",
            category = FlashcardCategory.GREETINGS,
            frontWord = "おはようございます",
            phonetic = "Ohayou gozaimasu",
            meaningIndonesia = "Selamat pagi (sopan)",
            exampleTarget = "おはようございます！今日もよろしくお願いします。",
            exampleIndonesia = "Selamat pagi! Mohon bantuannya hari ini.",
            culturalNote = "Gunakan akhiran 'gozaimasu' agar terdengar sopan.",
            illustrationRes = R.drawable.img_flashcard_greetings,
        ),
        FlashcardItem(
            id = "fc_ja_3",
            courseId = "ja",
            category = FlashcardCategory.CAFE,
            frontWord = "お水をください",
            phonetic = "Omizu o kudasai",
            meaningIndonesia = "Tolong air putih",
            exampleTarget = "すみません、お水をください。",
            exampleIndonesia = "Permisi, tolong beri saya air putih.",
            culturalNote = "Di restoran Jepang, air putih sering diberikan gratis.",
            illustrationRes = R.drawable.img_flashcard_cafe,
        ),
        FlashcardItem(
            id = "fc_ja_4",
            courseId = "ja",
            category = FlashcardCategory.CAFE,
            frontWord = "おいしいです",
            phonetic = "Oishii desu",
            meaningIndonesia = "Enak / Lezat",
            exampleTarget = "このラーメンはとてもおいしいです。",
            exampleIndonesia = "Ramen ini sangat lezat.",
            culturalNote = "Pujian yang sangat dihargai oleh koki atau pemilik kedai.",
            illustrationRes = R.drawable.img_flashcard_cafe,
        ),
        FlashcardItem(
            id = "fc_ja_5",
            courseId = "ja",
            category = FlashcardCategory.TRAVEL,
            frontWord = "駅はどこですか",
            phonetic = "Eki wa doko desu ka?",
            meaningIndonesia = "Di mana stasiun kereta?",
            exampleTarget = "すみません、東京駅はどこですか？",
            exampleIndonesia = "Permisi, di mana Stasiun Tokyo?",
            culturalNote = "Mulai pertanyaan ke orang lain dengan 'Sumimasen'.",
            illustrationRes = R.drawable.img_flashcard_travel,
        ),
        FlashcardItem(
            id = "fc_ja_6",
            courseId = "ja",
            category = FlashcardCategory.CONVERSATION,
            frontWord = "ありがとうございます",
            phonetic = "Arigatou gozaimasu",
            meaningIndonesia = "Terima kasih banyak (sopan)",
            exampleTarget = "手伝ってくれてありがとうございます。",
            exampleIndonesia = "Terima kasih banyak sudah membantu.",
            culturalNote = "Selalu gunakan akhiran 'gozaimasu' kepada orang yang lebih tua atau staf.",
            illustrationRes = R.drawable.img_flashcard_conversation,
        ),

        // Mandarin flashcards
        FlashcardItem(
            id = "fc_zh_1",
            courseId = "zh",
            category = FlashcardCategory.GREETINGS,
            frontWord = "早上好！",
            phonetic = "Zǎo shang hǎo!",
            meaningIndonesia = "Selamat pagi!",
            exampleTarget = "早上好！今天天气真不错。",
            exampleIndonesia = "Selamat pagi! Cuaca hari ini cerah sekali.",
            culturalNote = "Dipakai saat menyapa di pagi hari; versi singkatnya adalah 'Zǎo!'.",
            illustrationRes = R.drawable.img_hero_garden,
        ),
        FlashcardItem(
            id = "fc_zh_2",
            courseId = "zh",
            category = FlashcardCategory.GREETINGS,
            frontWord = "很高兴认识你",
            phonetic = "Hěn gāo xìng rèn shi nǐ",
            meaningIndonesia = "Senang bertemu denganmu",
            exampleTarget = "你好！我叫安迪，很高兴认识你。",
            exampleIndonesia = "Halo! Nama saya Andi, senang bertemu denganmu.",
            culturalNote = "Ucapan standar dan ramah saat berkenalan pertama kali.",
            illustrationRes = R.drawable.img_flashcard_greetings,
        ),
        FlashcardItem(
            id = "fc_zh_3",
            courseId = "zh",
            category = FlashcardCategory.CAFE,
            frontWord = "服务员，买单",
            phonetic = "Fú wù yuán, mǎi dān",
            meaningIndonesia = "Pelayan, tolong tagihannya",
            exampleTarget = "不好意思，我们这里买单。",
            exampleIndonesia = "Permisi, kami mau membayar tagihan meja ini.",
            culturalNote = "Di banyak restoran modern juga tersedia kode QR di meja untuk memesan dan membayar.",
            illustrationRes = R.drawable.img_flashcard_cafe,
        ),
        FlashcardItem(
            id = "fc_zh_4",
            courseId = "zh",
            category = FlashcardCategory.TRAVEL,
            frontWord = "洗手间在哪里？",
            phonetic = "Xǐ shǒu jiān zài nǎ lǐ?",
            meaningIndonesia = "Di mana kamar kecil/toilet?",
            exampleTarget = "请问，一楼的洗手间在哪里？",
            exampleIndonesia = "Permisi, di mana letak toilet di lantai satu?",
            culturalNote = "'Xǐ shǒu jiān' adalah istilah paling sopan untuk toilet di tempat umum.",
            illustrationRes = R.drawable.img_flashcard_travel,
        ),
        FlashcardItem(
            id = "fc_zh_5",
            courseId = "zh",
            category = FlashcardCategory.CONVERSATION,
            frontWord = "非常感谢",
            phonetic = "Fēi cháng gǎn xiè",
            meaningIndonesia = "Terima kasih banyak",
            exampleTarget = "非常感谢您的热情帮助。",
            exampleIndonesia = "Terima kasih banyak atas bantuan ramah Anda.",
            culturalNote = "Lebih formal dan hangat dibandingkan 'xiè xie' biasa.",
            illustrationRes = R.drawable.img_flashcard_conversation,
        ),
    )

    val flashcards: List<FlashcardItem> =
        CatalogExpansionBuilders.buildFull100Flashcards(
            courseId = "en",
            starterCards = starterFlashcards.filter { it.courseId == "en" },
            entries = EnglishBank.entries,
        ) + CatalogExpansionBuilders.buildFull100Flashcards(
            courseId = "ja",
            starterCards = starterFlashcards.filter { it.courseId == "ja" },
            entries = JapaneseBank.entries,
        ) + CatalogExpansionBuilders.buildFull100Flashcards(
            courseId = "zh",
            starterCards = starterFlashcards.filter { it.courseId == "zh" },
            entries = MandarinBank.entries,
        )

    private val lessonsByCourseCache: Map<String, List<Lesson>> by lazy {
        lessons.groupBy { it.courseId }.mapValues { (_, list) -> list.sortedBy { it.orderInCourse } }
    }

    private val lessonsByIdCache: Map<String, Lesson> by lazy {
        lessons.associateBy { it.id }
    }

    private val flashcardsByCourseCache: Map<String, List<FlashcardItem>> by lazy {
        flashcards.groupBy { it.courseId }
    }

    fun lessonsForCourse(courseId: String): List<Lesson> =
        lessonsByCourseCache[courseId].orEmpty()

    fun lessonById(lessonId: String): Lesson? =
        lessonsByIdCache[lessonId]

    fun flashcardsForCourse(courseId: String): List<FlashcardItem> =
        flashcardsByCourseCache[courseId].orEmpty()
}
