# -*- coding: utf-8 -*-
"""Advanced lessons: longer sentences that ask the learner to hold a detail."""


def I(i, en, ar, say, ex_en, ex_ar, tip):
    return {"id": i, "en": en, "ar": ar, "say": say, "exEn": ex_en, "exAr": ex_ar, "tip": tip}


def L(i, title_ar, title_en, blurb, items):
    return {"id": i, "level": "advanced", "titleAr": title_ar, "titleEn": title_en, "blurbAr": blurb, "items": items}


LESSONS = [
    L("adv-yesterday", "أحكي عن أمس", "Yesterday", "احفظ الترتيب: شو صار أول، وشو صار بعدين.", [
        I("adv-went", "I went to the clinic.", "رحت ع العيادة.", "آي وِنت تو ذا كلِنِك", "Yesterday I went to the clinic.", "مبارح رحت ع العيادة.", "went ماضي go. المقطع الأول وِنت."),
        I("adv-waited", "I waited for an hour.", "استنيت ساعة.", "آي وَيتِد فور أَن آوَر", "I waited for an hour.", "استنيت ساعة.", "waited فيها ت خفيفة بالآخر."),
        I("adv-told", "I told the doctor.", "خبرت الحكيم.", "آي تولد ذا داكتَر", "I told the doctor about the pain.", "خبرت الحكيم عن الوجع.", "told قريبة من tell. المقطع طويل."),
        I("adv-gave", "She gave me medicine.", "عطتني دوا.", "شي غَيڤ مي مِدسِن", "She gave me medicine.", "عطتني دوا.", "gave ماضي give. صوت غَيڤ."),
        I("adv-after", "After that, I went home.", "بعدها رحت ع البيت.", "آفتَر ذات، آي وِنت هوم", "After that, I went home.", "بعدها رحت ع البيت.", "after that بتربط حدثين. قُلها ببطء."),
        I("adv-better-y", "I felt better at night.", "بالليل حسيت حالي أحسن.", "آي فِلت بِتَر آت نايت", "I felt better at night.", "بالليل حسيت حالي أحسن.", "felt ماضي feel. نايت بالآخر."),
        I("adv-because", "I stayed home because I was tired.", "ضليت بالبيت لأني كنت تعبان.", "آي ستَيد هوم بِكوز آي وَز تايَرد", "I stayed home because I was tired.", "ضليت بالبيت لأني كنت تعبان.", "because بتشرح السبب. قسّمها بِ / كوز."),
        I("adv-then", "Then I called my son.", "وبعدين اتصلت بابني.", "ذِن آي كولد ماي سَن", "Then I called my son.", "وبعدين اتصلت بابني.", "then بتحط الحدث الأخير بالقصة."),
    ]),
    L("adv-message", "رسالة عالتلفون", "A phone message", "احفظ تلات شغلات: مين، إيمتى، وليش.", [
        I("adv-calling-about", "I am calling about my appointment.", "عم بتصل بخصوص الموعد.", "آي آم كولينغ أبابَت ماي أپوينتمِنت", "I am calling about my appointment.", "عم بتصل بخصوص الموعد.", "about قصيرة: أبابَت. اربطها بجملة طويلة."),
        I("adv-this-is", "This is Noura.", "أنا نورا.", "ذِس إز نورا", "This is Noura calling.", "أنا نورا، عم بتصل.", "حط اسمك محل الاسم. وقفة صغيرة بعد is."),
        I("adv-please-call-back", "Please call me back.", "ارجع اتصل فيي لو سمحت.", "بليز كول مي باك", "Please call me back today.", "ارجع اتصل فيي اليوم لو سمحت.", "back هون يعني رجوع الاتصال، مش الظهر."),
        I("adv-at-three", "My number is on the phone.", "رقمي موجود عالتلفون.", "ماي نَمبَر إز أُن ذا فون", "My number is on the phone.", "رقمي موجود عالتلفون.", "number طويلة. المقطع القوي نَم."),
        I("adv-before-noon", "Please call before noon.", "اتصل قبل الظهر لو سمحت.", "بليز كول بِفور نون", "Please call before noon.", "اتصل قبل الظهر لو سمحت.", "before بتحدد الوقت. noon الظهر."),
        I("adv-cannot-come", "I cannot come today.", "ما فيني أجي اليوم.", "آي كانَت كَم تودَي", "I cannot come today.", "ما فيني أجي اليوم.", "cannot أوضح من can't إذا الخط ضعيف."),
        I("adv-reason", "The reason is a family visit.", "السبب زيارة عيلة.", "ذا ريزِن إز أ فامِلي ڤِزِت", "The reason is a family visit.", "السبب زيارة عيلة.", "reason السبب. قسّم ري / زِن."),
        I("adv-thank-message", "Thank you for calling me back.", "شكراً إنك رجعت اتصلت.", "ثانك يو فور كولينغ مي باك", "Thank you for calling me back.", "شكراً إنك رجعت اتصلت.", "for قبل السبب. جملة ختام طويلة."),
    ]),
    L("adv-symptom", "أشرح للحكيم", "Explain a symptom", "احفظ منين بلّش، وإذا زاد.", [
        I("adv-for-days", "It has hurt for three days.", "عم بوجع من تلات أيام.", "إت هاز هِرت فور ثري دَيز", "It has hurt for three days.", "عم بوجع من تلات أيام.", "for قبل المدة. three days رقم ومدّة."),
        I("adv-worse", "It is worse in the morning.", "بالصبح أسوأ.", "إت إز وِرس إن ذا مورنِنغ", "It is worse in the morning.", "بالصبح أسوأ.", "worse مقارنة. صوت وِرس."),
        I("adv-when-walk", "It hurts when I walk.", "بوجع لما امشي.", "إت هِرتس وِن آي ووك", "It hurts when I walk.", "بوجع لما امشي.", "when بتربط الوقت. ووك فيها و."),
        I("adv-not-sleep", "I could not sleep.", "ما قدرت أنام.", "آي كُد نات سليب", "I could not sleep last night.", "ما قدرت أنام مبارح بالليل.", "could not ماضي ما قدرت. أوضح من couldn't."),
        I("adv-since", "It started after dinner.", "بلّش بعد العشا.", "إت ستارتِد آفتَر دِنَر", "It started after dinner.", "بلّش بعد العشا.", "after dinner بتحط وقت البداية."),
        I("adv-no-fever", "I do not have a fever.", "ما عندي سخونة.", "آي دو نات هاڤ أ فيفَر", "I do not have a fever.", "ما عندي سخونة.", "do not أوضح من don't عند الحكيم."),
        I("adv-medicine-help", "The medicine helped a little.", "الدوا ساعد شوي.", "ذا مِدسِن هِلپت أ لِتِل", "The medicine helped a little.", "الدوا ساعد شوي.", "helped ماضي help. a little بتلطّف."),
        I("adv-what-next", "What should I do next?", "شو لازم أعمل بعدين؟", "وَت شُد آي دو نِكست", "What should I do next?", "شو لازم أعمل بعدين؟", "should نصيحة. next الخطوة الجاية."),
    ]),
    L("adv-plan", "خطة بكرا", "A plan", "احفظ المكان والساعة مع بعض.", [
        I("adv-meet", "Let us meet at the park.", "خلينا نلتقي بالحديقة.", "لِت آس ميت آت ذا بارك", "Let us meet at the park.", "خلينا نلتقي بالحديقة.", "let us دعوة لطيفة. meet لقاء."),
        I("adv-at-ten", "I can come at ten.", "فيني أجي الساعة عشرة.", "آي كان كَم آت تِن", "I can come at ten.", "فيني أجي الساعة عشرة.", "at قبل الساعة. ten رقم."),
        I("adv-if-late", "Call me if I am late.", "اتصل فيي إذا تأخّرت.", "كول مي إف آي آم لَيت", "Call me if I am late.", "اتصل فيي إذا تأخّرت.", "if شرط. late التأخير."),
        I("adv-bring", "I will bring the papers.", "رح جيب الأوراق.", "آي وِل برينغ ذا پَيبَرز", "I will bring the papers.", "رح جيب الأوراق.", "bring فيها بر. NG بالآخر خفيفة."),
        I("adv-by-bus", "I will come by bus.", "رح أجي بالباص.", "آي وِل كَم باي بَس", "I will come by bus.", "رح أجي بالباص.", "by قبل وسيلة الطريق."),
        I("adv-pick-up", "Can you pick me up?", "فيك تجي تاخدني؟", "كان يو پِك مي أَپ", "Can you pick me up at noon?", "فيك تجي تاخدني الظهر؟", "pick up كلمتين مع بعض. أَپ بالآخر."),
        I("adv-on-time", "Please be on time.", "كون بالوقت لو سمحت.", "بليز بي أُن تايم", "Please be on time.", "كون بالوقت لو سمحت.", "on time تعبير جاهز. قولها كوحدة."),
        I("adv-see-there", "I will see you there.", "بشوفك هناك.", "آي وِل سي يو ذَير", "I will see you there.", "بشوفك هناك.", "there المكان اللي اتفقنا عليه."),
    ]),
    L("adv-describe", "أوصف الشخص", "Describe someone", "احفظ صفة وحدة كافية لحتى يلاقوه.", [
        I("adv-tall", "He is tall.", "هو طويل.", "هي إز تول", "He is tall and thin.", "هو طويل ورفيع.", "tall صفة. and بتجمع صفتين."),
        I("adv-short-hair", "She has short hair.", "شعرها قصير.", "شي هاز شورت هَير", "She has short hair.", "شعرها قصير.", "hair بلا جمع. short قبلها."),
        I("adv-wearing", "He is wearing a blue jacket.", "لابس جاكيت أزرق.", "هي إز وِرينغ أ بلو جاكِت", "He is wearing a blue jacket.", "لابس جاكيت أزرق.", "wearing طويلة. المقطع وِر."),
        I("adv-glasses-on", "She wears glasses.", "حاطة نظارات.", "شي وِرز غلاسِز", "She wears glasses.", "حاطة نظارات.", "wears للحالة الدايمة. S خفيفة."),
        I("adv-gray", "His hair is gray.", "شعره أشيب.", "هيز هَير إز غرَي", "His hair is gray.", "شعره أشيب.", "gray صوت غرَي. مش green."),
        I("adv-with-me", "He is with me.", "هو معي.", "هي إز وِذ مي", "He is with me.", "هو معي.", "with me مفيدة إذا ضاع بالزحمة."),
        I("adv-looks-like", "He looks like my son.", "شكله مثل ابني.", "هي لوكس لايك ماي سَن", "He looks like my son.", "شكله مثل ابني.", "looks like للمقارنة. like هون مثل."),
        I("adv-find-him", "Can you help me find him?", "بتساعدني لاقيه؟", "كان يو هِلب مي فايند هِم", "Can you help me find him?", "بتساعدني لاقيه؟", "find هِم: لاقى هو. him للرجال."),
    ]),
    L("adv-problem", "مشكلة وطلب", "A problem and a request", "احفظ المشكلة، وبعدين الطلب بلطف.", [
        I("adv-something-wrong", "Something is wrong.", "في شي غلط.", "سَمثِنغ إز رونغ", "Something is wrong with the sink.", "في شي غلط بالمجلى.", "something شي ما. wrong المشكلة."),
        I("adv-doesnt-work", "The heater does not work.", "الدفاية ما شغّالة.", "ذا هيتَر دَز نات وَرك", "The heater does not work.", "الدفاية ما شغّالة.", "does not للنفي مع he أو الشي."),
        I("adv-since-morning", "It stopped this morning.", "وقفت الصبح.", "إت ستاپت ذِس مورنِنغ", "It stopped this morning.", "وقفت الصبح.", "stopped ماضي. صوتين ت بالآخر، بنطق واحدة."),
        I("adv-could-you", "Could you send someone?", "ممكن تبعتوا حدا؟", "كُد يو سِند سَموَن", "Could you send someone today?", "ممكن تبعتوا حدا اليوم؟", "could you ألطف من أمر."),
        I("adv-as-soon", "As soon as you can.", "أول ما تقدروا.", "آز سون آز يو كان", "As soon as you can.", "أول ما تقدروا.", "as soon as تعبير. قولها كجملة وحدة."),
        I("adv-worried-it", "I am worried about it.", "قلقان منها.", "آي آم وَريد أبابَت إت", "I am worried about it.", "قلقان منها.", "worried عن شعور. about بعدها."),
        I("adv-not-safe", "It does not feel safe.", "ما حاسسها آمنة.", "إت دَز نات فيل سَيف", "It does not feel safe.", "ما حاسسها آمنة.", "safe مهمة بالطوارئ. صوت سَيف."),
        I("adv-please-check", "Please check it today.", "افحصوها اليوم لو سمحت.", "بليز تشِك إت تودَي", "Please check it today.", "افحصوها اليوم لو سمحت.", "check طلب الفحص. today بتسكّر الطلب."),
    ]),
    L("adv-errand", "مشوار بخطوتين", "Two-step errand", "احفظ الخطوتين بالترتيب، مو وحدة بس.", [
        I("adv-first", "First, I need to go to the bank.", "أول شي لازم روح ع البنك.", "فِرست، آي نيد تو غو تو ذا بانك", "First, I need to go to the bank.", "أول شي لازم روح ع البنك.", "first بتفتح الترتيب. وقفة بعدها."),
        I("adv-second", "Second, I will go to the pharmacy.", "تاني شي رح روح ع الصيدلية.", "سِكَند، آي وِل غو تو ذا فارمَسي", "Second, I will go to the pharmacy.", "تاني شي رح روح ع الصيدلية.", "second الخطوة التانية. فارمَسي طويلة."),
        I("adv-on-the-way", "The pharmacy is on the way.", "الصيدلية عالطريق.", "ذا فارمَسي إز أُن ذا وَي", "The pharmacy is on the way.", "الصيدلية عالطريق.", "on the way تعبير جاهز."),
        I("adv-before-close", "I must go before it closes.", "لازم روح قبل ما يسكّروا.", "آي مَست غو بِفور إت كلوزِز", "I must go before it closes.", "لازم روح قبل ما يسكّروا.", "must أقوى من should. closes S خفيفة."),
        I("adv-both", "I need to do both.", "لازم أعمل الاتنين.", "آي نيد تو دو بوث", "I need to do both.", "لازم أعمل الاتنين.", "both للاتنين. صوت بوث."),
        I("adv-which-first", "Which one is first?", "أي وحدة أول؟", "وِتش وَن إز فِرست", "Which one is first?", "أي وحدة أول؟", "سؤال إذا الترتيب انلخبط."),
        I("adv-remind", "Please remind me.", "ذكّرني لو سمحت.", "بليز رِمايند مي", "Please remind me.", "ذكّرني لو سمحت.", "remind طلب للذاكرة. قسّم رِ / مايند."),
        I("adv-done-both", "I did both.", "عملت الاتنين.", "آي دِد بوث", "I did both.", "عملت الاتنين.", "did ماضي do. جملة قصيرة للنهاية."),
    ]),
    L("adv-opinion", "رأي بهدوء", "A calm opinion", "احفظ رأيك والسبب بجملة وحدة.", [
        I("adv-i-think", "I think this is better.", "بفكّر هاد أحسن.", "آي ثِنك ذِس إز بِتَر", "I think this is better.", "بفكّر هاد أحسن.", "I think بتلطّف الرأي. think صوت ث."),
        I("adv-i-prefer", "I prefer the morning.", "بفضّل الصبح.", "آي بِرِفِر ذا مورنِنغ", "I prefer the morning.", "بفضّل الصبح.", "prefer فيها ر مرتين. قولها ببطء."),
        I("adv-i-agree", "I agree with you.", "موافقك.", "آي أغرِي وِذ يو", "I agree with you.", "موافقك.", "agree الموافقة. with you بعدها."),
        I("adv-not-sure", "I am not sure.", "مو متأكد.", "آي آم نات شور", "I am not sure yet.", "لسا مو متأكد.", "not sure أأمن من تخمين."),
        I("adv-in-my", "In my opinion, it is too far.", "برأيي، بعيدة كتير.", "إن ماي أپِنيَن، إت إز تو فار", "In my opinion, it is too far.", "برأيي، بعيدة كتير.", "in my opinion افتتاحية طويلة. قسّمها."),
        I("adv-another-way", "There is another way.", "في طريقة تانية.", "ذَير إز أَنَذَر وَي", "There is another way.", "في طريقة تانية.", "another صوت أَنَذَر. the ذ خفيفة."),
        I("adv-let-me", "Let me think.", "خليني فكّر.", "لِت مي ثِنك", "Let me think for a minute.", "خليني فكّر دقيقة.", "جملة بتشتري وقت. مفيدة بالحديث."),
        I("adv-that-works", "That works for me.", "هالشي بيناسبني.", "ذات وَركس فور مي", "That works for me.", "هالشي بيناسبني.", "works for me موافقة عملية. فور مي بالآخر."),
    ]),
]
