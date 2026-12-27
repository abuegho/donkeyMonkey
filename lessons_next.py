# -*- coding: utf-8 -*-
"""More intermediate lessons: situations that come after the warm-up."""


def I(i, en, ar, say, ex_en, ex_ar, tip):
    return {"id": i, "en": en, "ar": ar, "say": say, "exEn": ex_en, "exAr": ex_ar, "tip": tip}


def L(i, title_ar, title_en, blurb, items):
    return {"id": i, "level": "intermediate", "titleAr": title_ar, "titleEn": title_en, "blurbAr": blurb, "items": items}


LESSONS = [
    L("dentist", "عند طبيب الأسنان", "The dentist", "جمل للموعد، للألم، ولما يخلص.", [
        I("den-hurt", "My tooth hurts.", "ضرسي بوجعني.", "ماي توث هِرتس", "My tooth hurts.", "ضرسي بوجعني.", "tooth = ضرس. hurts = بوجع. حط إيدك على خدك إذا بدك توضّح."),
        I("den-office", "I have a dental appointment.", "عندي موعد عند طبيب الأسنان.", "آي هاڤ أ دِنتَل أپوينتمِنت", "I have a dental appointment at ten.", "عندي موعد الساعة عشرة.", "dental = تبع الأسنان. appointment رجعت من درس الموعد."),
        I("den-which", "Which tooth?", "أي ضرس؟", "وِتش توث", "Which tooth hurts?", "أي ضرس بوجعك؟", "which = أي. سؤال قصير بيفهمه الطبيب."),
        I("den-open", "Please open your mouth.", "افتح تمك لو سمحت.", "بليز أوبِن يور ماوث", "Please open your mouth.", "افتح تمك لو سمحت.", "هاد اللي رح تسمعه. mouth = تم. open = افتح."),
        I("den-rinse", "Please rinse.", "تمضمض لو سمحت.", "بليز رِنس", "Please rinse.", "تمضمض لو سمحت.", "rinse = مضمضة. كلمة قصيرة. اسمعها ورح تعرف المطلوب."),
        I("den-numb", "Is it numb?", "المخدر اشتغل؟", "إز إت نَم", "Is it numb now?", "المخدر اشتغل هلق؟", "numb = مخدّر، ما بتحس. سؤال آمن قبل ما يبلّش."),
        I("den-pain", "It still hurts.", "لسا بوجع.", "إت ستِل هِرتس", "It still hurts.", "لسا بوجع.", "still = لسا. قولها إذا المخدر ما كفى."),
        I("den-done", "Are we done?", "خلصنا؟", "آر وي دَن", "Are we done for today?", "خلصنا اليوم؟", "done = خلص. سؤال بهدوء بنهاية الموعد."),
    ]),
    L("glasses", "النظارات", "Glasses", "للقراءة، للكسر، ولفحص العين.", [
        I("gl-need", "I need glasses.", "بدي نظارات.", "آي نيد غلاسِز", "I need glasses for reading.", "بدي نظارات للقراءة.", "glasses دايماً جمع. S بالآخر خفيفة."),
        I("gl-read", "I can't read this.", "ما عم أقدر أقرأ هاد.", "آي كانت ريد ذِس", "I can't read this.", "ما عم أقدر أقرأ هاد.", "can't = ما بقدر. read هون ريد، مش الماضي."),
        I("gl-far", "I can't see far.", "ما بشوف من بعيد.", "آي كانت سي فار", "I can't see far.", "ما بشوف من بعيد.", "far = بعيد. see = شوف. جملة واضحة عند الفحص."),
        I("gl-close", "I can't see close.", "ما بشوف من قريب.", "آي كانت سي كلوس", "I can't see close.", "ما بشوف من قريب.", "close هون كلوس، يعني قريب. مش «سكّر»."),
        I("gl-broke", "My glasses are broken.", "النظارات مكسورة.", "ماي غلاسِز آر بروكِن", "My glasses are broken.", "النظارات مكسورة.", "broken = مكسور. are مع الجمع."),
        I("gl-case", "Where is my glasses case?", "وين جراب النظارات؟", "وِر إز ماي غلاسِز كَيس", "Where is my glasses case?", "وين جراب النظارات؟", "case = الجراب. اسأل بهدوء إذا نسيته."),
        I("gl-exam", "I need an eye exam.", "بدي أفحص عيوني.", "آي نيد أَن آي إغزام", "I need an eye exam.", "بدي أفحص عيوني.", "eye = عين. exam = فحص. قسّم إغ / زام."),
        I("gl-better", "These are better.", "هدول أحسن.", "ذيز آر بِتَر", "These are better.", "هدول أحسن.", "these = هدول. better = أحسن. قولها لما تجرّب النظارة."),
    ]),
    L("building", "البناية", "The building", "الطابق، المصعد، والباب.", [
        I("bld-floor", "What floor?", "أي طابق؟", "وَت فلور", "What floor is it?", "أي طابق؟", "floor = طابق. نفس كلمة أرض، والمعنى من السؤال."),
        I("bld-up", "I live on the third floor.", "ساكن بالطابق التالت.", "آي لِڤ أُن ذا ثِرد فلور", "I live on the third floor.", "ساكن بالطابق التالت.", "on the قبل رقم الطابق. third = التالت."),
        I("bld-elev", "Where is the elevator?", "وين المصعد؟", "وِر إز ذي إلِڤَيتَر", "Where is the elevator?", "وين المصعد؟", "elevator طويلة: إلِ / ڤَي / تَر. في ناس بتقول lift."),
        I("bld-stairs", "I will take the stairs.", "بطلع بالدرج.", "آي وِل تَيك ذا ستَيرز", "I will take the stairs.", "بطلع بالدرج.", "stairs = درج. will = رح. خيار إذا المصعد زحمة."),
        I("bld-key", "I forgot my key.", "نسيت المفتاح.", "آي فورغات ماي كي", "I forgot my key.", "نسيت المفتاح.", "key = مفتاح. forgot رجعت من الإحماء."),
        I("bld-door", "The door is locked.", "الباب مسكّر.", "ذا دور إز لوكت", "The door is locked.", "الباب مسكّر.", "locked = مسكّر. door = باب، الراء ناعمة."),
        I("bld-buzz", "Please buzz me in.", "افتحلي الباب لو سمحت.", "بليز بَز مي إن", "Please buzz me in.", "افتحلي الباب لو سمحت.", "buzz = زر الباب. جملة بتسمعها عند المدخل."),
        I("bld-apt", "My apartment number is…", "رقم شقتي…", "ماي أپارتمنت نَمبَر إز", "My apartment number is 12.", "رقم شقتي ١٢.", "apartment = شقة. قول الرقم ببطء بعد is."),
    ]),
    L("repair", "إذا شي خرب", "Something is broken", "بتوصف المشكلة بجملة وحدة.", [
        I("brk-broken", "It is broken.", "خربان.", "إت إز بروكِن", "It is broken.", "خربان.", "it لكل شي: لمبة، غسالة، تلفون. broken = خربان."),
        I("brk-leak", "There is a leak.", "في تسييب مي.", "ذِر إز أ ليك", "There is a leak in the kitchen.", "في تسييب بالمطبخ.", "leak = مي نازلة. there is = في."),
        I("brk-light", "The light does not work.", "اللمبة ما شغّالة.", "ذا لايت دَز نات وُرك", "The light does not work.", "اللمبة ما شغّالة.", "does not = ما. work هون يعني تشتغل."),
        I("brk-hot", "There is no hot water.", "ما في مي سخنة.", "ذِر إز نو هات وادَر", "There is no hot water.", "ما في مي سخنة.", "hot = سخن. no = ما في. water رجعت: وادَر."),
        I("brk-cold", "The heat is not working.", "التدفئة واقفة.", "ذا هيت إز نات وُركِنغ", "The heat is not working.", "التدفئة واقفة.", "heat = تدفئة. working = شغّالة."),
        I("brk-call", "Please send someone.", "ابعتوا حدا لو سمحت.", "بليز سِند سَموَن", "Please send someone today.", "ابعتوا حدا اليوم لو سمحت.", "someone = حدا. send = ابعت."),
        I("brk-when", "When can you come?", "إيمتى بتقدروا تجوا؟", "وِن كان يو كَم", "When can you come?", "إيمتى بتقدروا تجوا؟", "when = إيمتى. come = تجوا. سؤال الموعد."),
        I("brk-fixed", "Is it fixed?", "انصلح؟", "إز إت فِكست", "Is it fixed now?", "انصلح هلق؟", "fixed = انصلح. اسأل قبل ما تدفع."),
    ]),
    L("tomorrow", "بكرا", "Tomorrow", "بتحكي عن اللي جاي، مش بس عن هلق.", [
        I("tom-will", "I will…", "رح…", "آي وِل", "I will call you.", "رح اتصل فيك.", "will قبل الفعل بتحكي عن بعدين. قصيرة: وِل."),
        I("tom-go", "I am going to…", "ناوي…", "آي آم غوِنغ تو", "I am going to the clinic.", "ناوي عالعيادة.", "going to = ناوي أو رح. أطول من will، وواضحة."),
        I("tom-morn", "Tomorrow morning.", "بكرا الصبح.", "تومارو مورنِنغ", "I will come tomorrow morning.", "رح أجي بكرا الصبح.", "tomorrow و morning انجمعوا. قولهم ببطء."),
        I("tom-come", "I will come.", "رح أجي.", "آي وِل كَم", "I will come at three.", "رح أجي الساعة تلاتة.", "come = أجي. حط الساعة بعدها إذا بتعرفها."),
        I("tom-call", "I will call you.", "رح اتصل فيك.", "آي وِل كول يو", "I will call you tomorrow.", "رح اتصل فيك بكرا.", "call = اتصال. جملة بتسكّر المكالمة بلطف."),
        I("tom-busy", "I am busy tomorrow.", "بكرا مشغول.", "آي آم بِزي تومارو", "I am busy tomorrow.", "بكرا مشغول.", "busy = مشغول. قولها إذا بدك تغيّر الموعد."),
        I("tom-free", "I am free on Monday.", "الاثنين فاضي.", "آي آم فري أُن مَندي", "I am free on Monday.", "الاثنين فاضي.", "free = فاضي. Monday من درس الأيام."),
        I("tom-later", "Can we do it later?", "منقدر بعدين؟", "كان وي دو إت لَيتَر", "Can we do it later?", "منقدر بعدين؟", "later = بعدين. سؤال لطيف لتأجيل."),
    ]),
    L("compare", "قارن بهدوء", "Comparing", "أكبر، أرخص، أقرب. من غير ما تتوتّر.", [
        I("cmp-big", "This one is bigger.", "هاد أكبر.", "ذِس وَن إز بِغَر", "This one is bigger.", "هاد أكبر.", "bigger = أكبر. er بالآخر بتعمل مقارنة."),
        I("cmp-small", "This one is smaller.", "هاد أصغر.", "ذِس وَن إز سمولَر", "This one is smaller.", "هاد أصغر.", "smaller = أصغر. نفس الشكل: كلمة + er."),
        I("cmp-cheap", "This one is cheaper.", "هاد أرخص.", "ذِس وَن إز تشيپَر", "This one is cheaper.", "هاد أرخص.", "cheaper = أرخص. مفيدة بالمحل."),
        I("cmp-close", "This one is closer.", "هاد أقرب.", "ذِس وَن إز كلوسَر", "This one is closer.", "هاد أقرب.", "closer = أقرب. للمكان، مش للنظارة."),
        I("cmp-too", "That is too much.", "هاد كتير.", "ذات إز تو مَتْش", "That is too much.", "هاد كتير.", "too much = زيادة عن اللزوم. للسعر أو الأكل."),
        I("cmp-enough", "That is enough.", "بكفّي.", "ذات إز إناف", "That is enough, thank you.", "بكفّي، شكراً.", "enough = بكفّي. قولها قبل ما يزيدوا."),
        I("cmp-better", "I like this one better.", "بحب هاد أكتر.", "آي لايك ذِس وَن بِتَر", "I like this one better.", "بحب هاد أكتر.", "like = بحب. better = أكتر أو أحسن."),
        I("cmp-same", "They are the same.", "نفس الشي.", "ذَي آر ذا سَيم", "They are the same.", "نفس الشي.", "same = نفسه. they للاتنين."),
    ]),
    L("lost", "إذا ضيّعت إشي", "Something is lost", "بتسأل وبتوصف اللي ضاع.", [
        I("lst-lost", "I lost my…", "ضيّعت…", "آي لوست ماي", "I lost my bag.", "ضيّعت الشنطة.", "lost = ضيّعت. حط الشي بعد my."),
        I("lst-found", "Did you find it?", "لقيته؟", "دِد يو فايند إت", "Did you find it?", "لقيته؟", "find = لاقى. did بالسؤال عن الماضي."),
        I("lst-where", "Where did I leave it?", "وين تركته؟", "وِر دِد آي لِيڤ إت", "Where did I leave it?", "وين تركته؟", "leave هون = ترك، مش «يطلّع». leave it = تركته."),
        I("lst-keys", "I lost my keys.", "ضيّعت المفاتيح.", "آي لوست ماي كيز", "I lost my keys.", "ضيّعت المفاتيح.", "keys جمع key. S خفيفة بالآخر."),
        I("lst-bag", "My bag is missing.", "شنطتي ضايعة.", "ماي باغ إز مِسِنغ", "My bag is missing.", "شنطتي ضايعة.", "missing = مش موجود. bag = شنطة."),
        I("lst-look", "Can you help me look?", "بتساعدني أدور؟", "كان يو هِلب مي لوك", "Can you help me look?", "بتساعدني أدور؟", "look = دور بعينك. help رجعت من الإحماء."),
        I("lst-here", "I left it here.", "تركته هون.", "آي لِفت إت هير", "I left it here.", "تركته هون.", "left = تركت. here = هون."),
        I("lst-back", "Please call me if you find it.", "اتصلي فيي إذا لقيته.", "بليز كول مي إف يو فايند إت", "Please call me if you find it.", "اتصلي فيي إذا لقيته.", "if = إذا. جملة بتسكر الموضوع بلطف."),
    ]),
    L("bank", "البنك", "The bank", "الكاش، البطاقة، والشباك.", [
        I("bnk-cash", "I need cash.", "بدي كاش.", "آي نيد كاش", "I need cash, please.", "بدي كاش لو سمحت.", "cash = مصاري كاش. need = بدي."),
        I("bnk-card", "Here is my card.", "هاي بطاقتي.", "هير إز ماي كارد", "Here is my card.", "هاي بطاقتي.", "card = بطاقة. here is = تفضل."),
        I("bnk-deposit", "I want to deposit this.", "بدي أودّع هاد.", "آي وانت تو دِپازِت ذِس", "I want to deposit this.", "بدي أودّع هاد.", "deposit = إيداع. want to = بدي."),
        I("bnk-draw", "I want to withdraw cash.", "بدي أسحب كاش.", "آي وانت تو وِثدرو كاش", "I want to withdraw cash.", "بدي أسحب كاش.", "withdraw طويلة: وِث / درو. معناها سحب."),
        I("bnk-teller", "Where is the teller?", "وين الشباك؟", "وِر إز ذا تِلَر", "Where is the teller?", "وين الشباك؟", "teller = الموظف عالشباك. مش الصندوق الآلي."),
        I("bnk-atm", "Where is the ATM?", "وين الصراف؟", "وِر إز ذي إيه تي إم", "Where is the ATM?", "وين الصراف؟", "قول الأحرف: إيه تي إم. بهدوء."),
        I("bnk-sign", "Where do I sign?", "وين أوقّع؟", "وِر دو آي ساين", "Where do I sign?", "وين أوقّع؟", "sign = وقّع. اسأل قبل ما تمضي."),
        I("bnk-receipt", "May I have a receipt?", "ممكن الوصل؟", "مَي آي هاڤ أ رِسيت", "May I have a receipt?", "ممكن الوصل؟", "receipt = وصل. المقطع القوي سيت. May I أدب."),
    ]),
]
