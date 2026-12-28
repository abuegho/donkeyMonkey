# -*- coding: utf-8 -*-
"""Intermediate lessons: longer North American sentences for daily life."""


def I(i, en, ar, say, ex_en, ex_ar, tip):
    return {
        "id": i,
        "en": en,
        "ar": ar,
        "say": say,
        "exEn": ex_en,
        "exAr": ex_ar,
        "tip": tip,
    }


def L(i, title_ar, title_en, blurb, items):
    return {
        "id": i,
        "level": "intermediate",
        "titleAr": title_ar,
        "titleEn": title_en,
        "blurbAr": blurb,
        "items": items,
    }


LESSONS = [
    L(
        "routine",
        "روتين اليوم",
        "My day",
        "تحكي عن يومك بجمل كاملة. الماضي لسا بكرا. هلق الحاضر البسيط.",
        [
            I("wake-up", "I wake up at…", "بفيق الساعة…", "آي وَيك أب آت", "I wake up at seven.", "بفيق الساعة سبعة.", "اسمعها مرتين، وبعدين جرب تحكيها: آي وَيك أب آت."),
            I("breakfast", "I eat breakfast.", "بفطر.", "آي إيت برِكفَست", "I eat breakfast at home.", "بفطر بالبيت.", "eat الحاضر إيت، صوت إي طويل."),
            I("breakfast-word", "breakfast", "الفطور.", "برِكفَست", "Breakfast is ready.", "الفطور جاهز.", "كلمة وحدة مشهورة. اربطها بجملة I eat breakfast لتصير عادة."),
            I("nap", "I take a nap.", "بأخذ قيلولة.", "آي تَيك أ ناپ", "I take a nap after lunch.", "بأخذ قيلولة بعد الغدا.", "جملة طبيعية ومريحة، مو ضعف."),
            I("walk", "I walk.", "بمشي.", "آي ووك", "I walk in the morning.", "بمشي الصبح.", "walk فيها ووك، الشفة مدوّرة. in the morning من درس الوقت."),
            I("rest", "I rest.", "برتاح.", "آي رِست", "I rest on Friday.", "برتاح يوم الجمعة.", "rest قصيرة. اربطها بـ Friday اللي بتعرفها."),
            I("go-sleep", "I go to sleep.", "بنام.", "آي غو تو سليب", "I go to sleep at ten.", "بنام الساعة عشرة.", "go رجعت من درس الأصوات."),
            I("every-day", "every day", "كل يوم.", "إڤري دَي", "I walk every day.", "بمشي كل يوم.", "حطها بآخر الجملة عادة."),
        ],
    ),
    L(
        "phone",
        "التلفون والمواعيد",
        "Phone calls",
        "مكالمة قصيرة: مين معي، موعد، وإلغاء من غير ما تتلخبط.",
        [
            I("phone", "phone", "التلفون.", "فون", "This is my phone.", "هاد تلفوني.", "فون. PH صوت F. بتعرفها «فون»."),
            I("please-call", "Please call me.", "اتصل فيّ لو سمحت.", "بليز كول مي", "Please call me tomorrow.", "اتصل فيّ بكرا لو سمحت.", "tomorrow بترجع من درس الوقت."),
            I("i-will-call", "I will call you.", "رح اتصل فيك.", "آي وِل كول يو", "I will call you later.", "رح اتصل فيك بعدين.", "اسمعها مرتين، وبعدين جرب تحكيها: آي وِل كول يو."),
            I("leave-message", "May I leave a message?", "فيني أترك خبر؟", "مَي آي ليڤ أ مِسِج", "May I leave a message?", "فيني أترك خبر؟", "may ألطف من can. قسّمها مِس / إج."),
            I("who-calling", "Who is calling?", "مين معي؟", "هو إز كولِنغ", "Hello. Who is calling?", "مرحبا. مين معي؟", "سؤال هادي إذا الرقم غريب."),
            I("have-appointment", "I have an appointment.", "عندي موعد.", "آي هاڤ آن أپوينتمِنت", "I have an appointment today.", "عندي موعد اليوم.", "appointment من العيادة. اليوم today."),
            I("cancel", "I need to cancel.", "بدي ألغي.", "آي نيد تو كانسِل", "I need to cancel my appointment.", "بدي ألغي الموعد.", "جملة كاملة بتريّح السكرتيرة."),
            I("what-time-works", "What time works for you?", "أي ساعة بتناسبك؟", "وَت تايم وَركس فور يو", "What time works for you?", "أي ساعة بتناسبك؟", "ألطف من أمر."),
        ],
    ),
    L(
        "directions",
        "وين بالضبط",
        "Directions",
        "بعد يمين وشمال، هلق قريب وبعيد وحدّ الزاوية.",
        [
            I("where-is", "Where is…?", "وين…؟", "وِر إز", "Where is the pharmacy?", "وين الصيدلية؟", "where is وين. حط المكان بعد is. pharmacy من العيادة."),
            I("near", "near", "قريب.", "نير", "It is near the store.", "قريب من المحل.", "نير كلمة صغيرة."),
            I("far", "far", "بعيد.", "فار", "Is it far?", "بعيد؟", "فار. الراء ناعمة. سؤال قصير: Is it far?."),
            I("next-to", "next to", "حدّ.", "نِكست تو", "It is next to the bank.", "حدّ البنك.", "bank بتعرفها بنك، بالإنجليزي بانك."),
            I("corner", "corner", "الزاوية.", "كورنَر", "It is on the corner.", "ع الزاوية.", "اسمعها مرتين، وبعدين جرب تحكيها: كورنَر."),
            I("block", "block", "مربع شوارع.", "بلوك", "It is two blocks away.", "بعد مربعين.", "بأميركا المسافة غالباً blocks مش أمتار."),
            I("map", "map", "خريطة.", "ماپ", "Can you show me on the map?", "فيني تفرجيني عالخريطة؟", "ماپ. P بالآخر."),
            I("show-me", "Can you show me?", "فيك تفرجيني؟", "كان يو شو مي", "Can you show me, please?", "فيك تفرجيني لو سمحت؟", "اربطها بـ Can you write it."),
        ],
    ),
    L(
        "requests",
        "اطلب بلطف",
        "Polite requests",
        "بدّك شي، بس بهدوء. I would like ألطف من أمر.",
        [
            I("would-like", "I would like…", "بحبّ… / بدي بلطف.", "آي وود لايك", "I would like some water.", "بحب ميّ لو سمحت.", "would like طلب مهذّب بالمطعم والعيادة. مو ضعف، أدب."),
            I("can-i-have", "Can I have…?", "فيني آخد…؟", "كان آي هاڤ", "Can I have the receipt?", "فيني الإيصال؟", "Can I have سؤال إذن."),
            I("could-you", "Could you help me?", "فيك تساعدني؟", "كود يو هِلپ مي", "Could you help me, please?", "فيك تساعدني لو سمحت؟", "could ألطف من can. help me من أول الدروس، هلق بالجملة الكاملة."),
            I("i-want", "I want…", "بدي…", "آي وانت", "I want a small coffee.", "بدي قهوة صغيرة.", "want مباشر. إذا بدك ألطف، ارجع لـ I would like."),
            I("a-little", "a little", "شوي.", "أ لِدِل", "A little sugar, please.", "شوي سكّر لو سمحت.", "little رجعت: لِدِل، T خفيفة مثل water."),
            I("more", "more", "كمان، زيادة.", "مور", "A little more water, please.", "شوي ميّ كمان لو سمحت.", "اسمعها مرتين، وبعدين جرب تحكيها: مور."),
            I("enough", "enough", "كفاية.", "إناف", "That is enough.", "كفاية هيك.", "إناف. GH آخرها صوت ف. مش «إناغ»."),
            I("thats-enough", "That's enough, thank you.", "كفاية، شكراً.", "ذاتس إناف، ثانك يو", "That's enough, thank you.", "كفاية، شكراً.", "جملة بتسكّر الطلب بلطف."),
        ],
    ),
    L(
        "past",
        "حكي عن مبارح",
        "Talking about the past",
        "الماضي البسيط ليوم راح. جملة وحدة بتفسر للحكيم أو للجيران.",
        [
            I("i-went", "I went", "رحت.", "آي وِنت", "I went to the doctor.", "رحت عالحكيم.", "go بالمضارع، went بالماضي. جملة جاهزة للعيادة."),
            I("i-saw", "I saw", "شفت.", "آي سو", "I saw the doctor yesterday.", "شفت الحكيم مبارح.", "see بالمضارع، saw بالماضي: سو. قصيرة."),
            I("i-had", "I had", "كان عندي.", "آي هاد", "I had pain yesterday.", "كان عندي وجع مبارح.", "had ماضي have."),
            I("i-ate", "I ate", "أكلت.", "آي آيت", "I ate breakfast.", "أكلت الفطور.", "eat الحاضر إيت. الماضي آيت، مثل حرف A. الفرق بالصوت بس."),
            I("i-felt", "I felt", "حسيت.", "آي فِلت", "I felt dizzy.", "حسيت بدوخة.", "feel ماضي felt. dizzy من الطوارئ. جملة بتكمّل القصة."),
            I("last-night", "last night", "مبارح بالليل.", "لاست نايت", "I felt pain last night.", "حسيت بوجع مبارح بالليل.", "مش yesterday morning."),
            I("was-tired", "I was tired.", "كنت تعبان.", "آي وَز تايِرد", "I was tired yesterday.", "كنت تعبان مبارح.", "اسمعها مرتين، وبعدين جرب تحكيها: آي وَز تايِرد."),
            I("it-was-good", "It was good.", "كان منيح.", "إت وَز غود", "The visit was good.", "الزيارة كانت منيحة.", "good رجعت من I'm good."),
        ],
    ),
    L(
        "questions",
        "اسأل براحتك",
        "Questions",
        "أدوات السؤال. كل وحدة بتفتح باب، مو استجواب.",
        [
            I("who", "who", "مين.", "هو", "Who is calling?", "مين معي؟", "هو بدون هواء زيادة. بتعرفها من Who is calling."),
            I("what", "what", "شو.", "وَت", "What is this?", "شو هاد؟", "وَت. what time و what is اسمك بيهم. نفس الأداة."),
            I("where", "where", "وين.", "وِر", "Where is the bathroom?", "وين الحمّام؟", "وِر. where is وين. الحمّام bathroom."),
            I("when", "when", "إيمتى.", "وِن", "When is the appointment?", "إيمتى الموعد؟", "وِن قصيرة. مش where. when للوقت."),
            I("why", "why", "ليش.", "واي", "Why does it hurt?", "ليش بيوجع؟", "واي. why بيسأل عن السبب. فيك تسأل الحكيم فيها."),
            I("how", "how", "كيف.", "هاو", "How are you?", "كيفك؟", "هاو. من How are you. how كمان للطريقة: How do I get there?."),
            I("how-much-q", "how much", "قديش.", "هاو مَتش", "How much is this?", "قديش هاد؟", "how much للسعر أو الكمية."),
            I("which-one", "Which one?", "أي وحدة؟", "وِتش وَن", "Which one, please?", "أي وحدة لو سمحت؟", "which للاختيار بين اتنين. مفيدة بالمحل."),
        ],
    ),
    L(
        "american",
        "كلمات بتسمعها",
        "Words you'll hear",
        "كلمات بتسمعها هون، غير اللي ممكن سمعتها بإنجليزي ثاني.",
        [
            I("apartment", "apartment", "الشقّة.", "أپارتمِنت", "I live in an apartment.", "ساكن بشقة.", "مش flat. قسّمها أ / پارت / مِنت."),
            I("elevator", "elevator", "المصعد.", "إلِڤيتَر", "Where is the elevator?", "وين المصعد؟", "مش lift. V بالوسط: ڤي."),
            I("truck", "truck", "شاحنة.", "ترَك", "A truck is outside.", "في شاحنة برّا.", "مش lorry. ترَك."),
            I("gas", "gas", "بنزين.", "غاس", "I need gas.", "بدي بنزين.", "مش petrol."),
            I("flashlight", "flashlight", "الكشّاف.", "فلاش لايت", "I need a flashlight.", "بدي كشّاف.", "مش torch."),
            I("restroom", "restroom", "حمّام المحل.", "رِست روم", "Where is the restroom?", "وين الحمّام؟", "rest + room."),
            I("fries", "fries", "بطاطا مقلية.", "فرايز", "Fries, please.", "بطاطا مقلية لو سمحت.", "بأميركا fries."),
            I("soccer", "soccer", "كرة القدم.", "ساكِر", "My grandson plays soccer.", "حفيدي بيلعب كرة قدم.", "football هون لعبة ثانية."),
        ],
    ),
    L(
        "visit",
        "جوا العيادة، أطول",
        "A longer visit",
        "تربط كلمات الوجع بجمل. احكيها ببطء، جملة جملة.",
        [
            I("dont-feel-well", "I don't feel well.", "ما حاسس حالي منيح.", "آي دُنت فيل وِل", "I don't feel well today.", "ما حاسس حالي منيح اليوم.", "النفي don't."),
            I("started", "It started yesterday.", "بلّش مبارح.", "إت ستارتِد يِستَردَي", "The pain started yesterday.", "الوجع بلّش مبارح.", "جملة الحكيم بيحبها لأنها بتحدد الوقت."),
            I("pain-is-here", "The pain is here.", "الوجع هون.", "ذا پَين إز هير", "The pain is here.", "الوجع هون.", "أشر بإيدك. the pain is here أوضح من كلمة وحدة."),
            I("allergic-to", "I am allergic to…", "عندي حساسية من…", "آي آم ألَرجِك تو", "I am allergic to penicillin.", "عندي حساسية من البنسلين.", "allergic من allergy. سمّي الدوا بعد to. اكتب الاسم إذا صعب."),
            I("tell-doctor", "Please tell the doctor.", "خبر الحكيم لو سمحت.", "بليز تِل ذا داكتَر", "Please tell the doctor.", "خبر الحكيم لو سمحت.", "اسمعها مرتين، وبعدين جرب تحكيها: بليز تِل ذا داكتَر."),
            I("refill", "I need a refill.", "بدي أجدّد الدوا.", "آي نيد أ ريفيل", "I need a refill, please.", "بدي أجدّد الدوا لو سمحت.", "بالصيدلية الأميركية refill تجديد الوصفة. كلمة بتختصر قصة."),
            I("insurance", "Do you take insurance?", "بتاخدوا تأمين؟", "دو يو تَيك إنشورِنس", "Do you take insurance?", "بتاخدوا تأمين؟", "اسأل قبل ما تقعد."),
            I("thank-doctor", "Thank you, doctor.", "شكراً يا دكتور.", "ثانك يو، داكتَر", "Thank you, doctor.", "شكراً يا دكتور.", "خاتمة هادية. thank you من أول الدروس، وdoctor متل ما بينحكى."),
        ],
    ),
    L(
        "smalltalk",
        "سالفة خفيفة",
        "Small talk",
        "الجو والعيلة. سالفة قصيرة مع الجار، من غير ما تطوّل.",
        [
            I("its-hot", "It's hot.", "الجو حر.", "إتس هات", "It's hot today.", "الجو حر اليوم.", "A قصيرة: هات."),
            I("its-cold", "It's cold.", "الجو بارد.", "إتس كولد", "It's cold today.", "الجو بارد اليوم.", "كولد. عكس hot."),
            I("its-nice", "It's nice today.", "الجو لطيف اليوم.", "إتس نايس تودَي", "It's nice today.", "الجو لطيف اليوم.", "nice من Nice to meet you."),
            I("rain", "rain", "شتي.", "رَين", "I think it will rain.", "بتوقع رح تشتي.", "رَين. الكلمة الأساس rain."),
            I("how-family", "How is your family?", "كيف العيلة؟", "هاو إز يور فامِلي", "How is your family?", "كيف العيلة؟", "سؤال دافي. family من درس العيلة. جواب قصير بكفّي."),
            I("just-visiting", "I'm just visiting.", "أنا بس زيارة.", "آيم جَست ڤيزِتِنغ", "I'm just visiting my son.", "أنا بس زيارة لابني.", "بترتّح الجيران إنه مش ساكن دايم."),
            I("take-care", "Take care.", "خد بالك.", "تَيك كِير", "Goodbye. Take care.", "مع السلامة. خد بالك.", "خاتمة أحن من Bye لحالا.") ,
            I("good-day", "Have a good day.", "نهارك سعيد.", "هاڤ أ غود دَي", "Have a good day.", "نهارك سعيد.", "have a good day تقال وانت ماشي."),
        ],
    ),
]
