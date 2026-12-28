package com.example.data.local

/**
 * Curated initial collection of original Arabic quotes organized by category.
 * To add more quotes later, append new QuoteEntity entries with unique IDs.
 */
object SeedQuotes {
    val allQuotes: List<QuoteEntity> = listOf(
        // 1. Love and Romance (love)
        QuoteEntity(
            id = 101,
            text = "في كل مرة أراك فيها، أدرك أن القلب يملك لغته الخاصة التي لا تحتاج إلى ترجمة.",
            categoryId = "love",
            isFeatured = true
        ),
        QuoteEntity(
            id = 102,
            text = "بعض القلوب تأتي كالنسيم البارد بعد يوم طويل، لا تُغيّر المكان بل تجعل البقاء فيه أجمل.",
            categoryId = "love"
        ),
        QuoteEntity(
            id = 103,
            text = "أجمل ما في المودة الصادقة أنك تشتاق لوجود شخصٍ وأنت ما زلت تتحدث معه.",
            categoryId = "love"
        ),
        QuoteEntity(
            id = 104,
            text = "حين يهدأ ضجيج العالم، يبقى اسم واحد يتردد في المساء دون أن أشعر.",
            categoryId = "love"
        ),
        QuoteEntity(
            id = 105,
            text = "الاهتمام الهادئ أصدق ألف مرة من وعود تُقال بصوت عالٍ ثم تُنسى.",
            categoryId = "love"
        ),
        QuoteEntity(
            id = 106,
            text = "لم أكن أبحث عن الكمال، كنت أبحث عن روحٍ تشبهني في تفاصيلها الصغيرة.",
            categoryId = "love"
        ),
        QuoteEntity(
            id = 107,
            text = "الحب الحقيقي هو أن تجد في عيني من تحب وطناً لا يطلب منك أن تتغير.",
            categoryId = "love"
        ),
        QuoteEntity(
            id = 108,
            text = "وجودك يجعل للأيام العادية نكهة خاصة لا تُشبه أي يوم مضى.",
            categoryId = "love"
        ),

        // 2. Sadness and Heartbreak (sadness)
        QuoteEntity(
            id = 201,
            text = "أصعب أنواع الصمت هو أن تبتسم بينما في داخلك حديثٌ لا ينتهي.",
            categoryId = "sadness"
        ),
        QuoteEntity(
            id = 202,
            text = "أحياناً لا يؤلمنا الرحيل بقدر ما تؤلمنا الذكريات التي لم تأخذ حقائبها معها.",
            categoryId = "sadness"
        ),
        QuoteEntity(
            id = 203,
            text = "تعلمت أن أكتب ما لا أستطيع قوله، ثم أترك الورقة للريح حتى لا تبقى في قلبي.",
            categoryId = "sadness",
            isFeatured = true
        ),
        QuoteEntity(
            id = 204,
            text = "بعض الخيبات لا تكسرنا، لكنها تعلّمنا كيف نغلق الأبواب بهدوء.",
            categoryId = "sadness"
        ),
        QuoteEntity(
            id = 205,
            text = "في منتصف الليل يصبح الحنين أعلى صوتاً من كل ما حولنا.",
            categoryId = "sadness"
        ),
        QuoteEntity(
            id = 206,
            text = "لم أعد أعاتب أحداً؛ فمن يريد البقاء سيجد ألف سبب ليبقى.",
            categoryId = "sadness"
        ),
        QuoteEntity(
            id = 207,
            text = "تغيب الأشياء التي أحببناها ببطء، حتى نستيقظ يوماً ونجد أننا اعتدنا الغياب.",
            categoryId = "sadness"
        ),
        QuoteEntity(
            id = 208,
            text = "القلب المتعب لا يطلب الكثير، فقط ليلةً هادئةً بلا تفكير.",
            categoryId = "sadness"
        ),

        // 3. Pride and Confidence (pride)
        QuoteEntity(
            id = 301,
            text = "أنا لا أتنافس مع أحد؛ طريقي واضح وقيمتي لا تُقاس بآراء العابرين.",
            categoryId = "pride",
            isFeatured = true
        ),
        QuoteEntity(
            id = 302,
            text = "الثقة الحقيقية لا تصرخ، بل تمشي بهدوء وتترك أثرها في كل مكان.",
            categoryId = "pride"
        ),
        QuoteEntity(
            id = 303,
            text = "احفظ كرامتك كما تحفظ عينيك، فبعض التنازلات تكلّفك نفسك كلها.",
            categoryId = "pride"
        ),
        QuoteEntity(
            id = 304,
            text = "إذا لم يُقدّر وجودك، فامنح غيابك فرصةً ليشرح قيمتك.",
            categoryId = "pride"
        ),
        QuoteEntity(
            id = 305,
            text = "أُفضّل أن أمشي وحدي برأس مرفوع على أن أرافق من ينتقص من قدري.",
            categoryId = "pride"
        ),
        QuoteEntity(
            id = 306,
            text = "لست مضطراً لإثبات نفسي لكل من يشكك؛ أفعالي تتحدث حين يحين وقتها.",
            categoryId = "pride"
        ),
        QuoteEntity(
            id = 307,
            text = "هيبتك تُصنع من صدقك مع نفسك وثباتك في المواقف الصعبة.",
            categoryId = "pride"
        ),
        QuoteEntity(
            id = 308,
            text = "لا ألتفت إلى الخلف، فالنسخة الأفضل مني تنتظرني في الأمام.",
            categoryId = "pride"
        ),

        // 4. Friendship (friendship)
        QuoteEntity(
            id = 401,
            text = "الصديق الحقيقي هو من يسمع ما لم تقله، ويقف بجانبك قبل أن تطلب.",
            categoryId = "friendship"
        ),
        QuoteEntity(
            id = 402,
            text = "ليست الصداقة بكثرة الأيام، بل بمن بقي ثابتاً حين تغيّرت الظروف.",
            categoryId = "friendship"
        ),
        QuoteEntity(
            id = 403,
            text = "رفقة الطيبين تختصر نصف تعب الطريق وتضاعف جمال الرحلة.",
            categoryId = "friendship"
        ),
        QuoteEntity(
            id = 404,
            text = "أثمن ما قد تملكه في هذه الحياة صديقٌ تدعو له في الغيب كما يدعو لك.",
            categoryId = "friendship"
        ),
        QuoteEntity(
            id = 405,
            text = "مع الأصدقاء الحقيقيين حتى الصمت يكون مريحاً ودافئاً.",
            categoryId = "friendship"
        ),
        QuoteEntity(
            id = 406,
            text = "الأخوّة التي يصنعها الوفاء لا تهدمها المسافات ولا الأيام.",
            categoryId = "friendship"
        ),
        QuoteEntity(
            id = 407,
            text = "الصديق الصادق مرآة نقيّة تريك عيوبك بلطف وتفرح لنجاحك بصدق.",
            categoryId = "friendship"
        ),
        QuoteEntity(
            id = 408,
            text = "بعض الأصدقاء يشبهون المصابيح؛ لا يحتاجون للظهور دائماً، لكن نورهم يظهر عند الحاجة.",
            categoryId = "friendship"
        ),

        // 5. Life and Wisdom (wisdom)
        QuoteEntity(
            id = 501,
            text = "الهدوء ليس ضعفاً؛ بل هو أعلى درجات السيطرة حين يختار الجميع الضجيج.",
            categoryId = "wisdom",
            isFeatured = true
        ),
        QuoteEntity(
            id = 502,
            text = "لا تقس حياتك بساعة الآخرين؛ لكل زهرةٍ موسمٌ تزهر فيه بجمالها.",
            categoryId = "wisdom",
            isFeatured = true
        ),
        QuoteEntity(
            id = 503,
            text = "من عرف قيمة وقته توقف عن إضاعته في إرضاء من لا يُرضى.",
            categoryId = "wisdom"
        ),
        QuoteEntity(
            id = 504,
            text = "الحياة تعلّمنا بلطف حين نستمع، وتعلّمنا بقسوة حين نُكابر.",
            categoryId = "wisdom"
        ),
        QuoteEntity(
            id = 505,
            text = "القوة الحقيقية أن تحافظ على لين قلبك رغم قسوة التجارب.",
            categoryId = "wisdom"
        ),
        QuoteEntity(
            id = 506,
            text = "كل خطوة صغيرة ثابتة تهزم ألف خطة كبيرة لم تبدأ بعد.",
            categoryId = "wisdom"
        ),
        QuoteEntity(
            id = 507,
            text = "السعادة قرارٌ نصنعه في تفاصيل اليوم البسيطة، لا محطةٌ ننتظرها في البعيد.",
            categoryId = "wisdom"
        ),
        QuoteEntity(
            id = 508,
            text = "عامل الناس بأخلاقك لا بمقدار معاملتهم، فالأثر الطيب لا يزول.",
            categoryId = "wisdom"
        ),

        // 6. Religious Quotes (religious)
        QuoteEntity(
            id = 601,
            text = "اللهم ارزقنا قلباً مطمئناً بذكرك، وروحاً لا تخاف إلا من البعد عنك.",
            categoryId = "religious",
            isFeatured = true
        ),
        QuoteEntity(
            id = 602,
            text = "حين تُغلق الأبواب في وجهك، تذكّر أن باب الدعاء لا يُغلق أبداً.",
            categoryId = "religious"
        ),
        QuoteEntity(
            id = 603,
            text = "في كل تأخيرٍ حكمةٌ لا نراها الآن، لكننا سنشكر الله عليها حين تتضح.",
            categoryId = "religious"
        ),
        QuoteEntity(
            id = 604,
            text = "من توكّل على الله بصدق، كفاه الله ما أهمّه وما لا يُهمّه.",
            categoryId = "religious"
        ),
        QuoteEntity(
            id = 605,
            text = "الرضا بما كتب الله مفتاح السكينة في قلب لا تزيده الدنيا إلا طمأنينة.",
            categoryId = "religious"
        ),
        QuoteEntity(
            id = 606,
            text = "يا رب، إن كانت خطواتنا متعبة فاجعل آخرها خيراً وجبراً يسعد القلب.",
            categoryId = "religious"
        ),
        QuoteEntity(
            id = 607,
            text = "الاستغفار يفتح أبواباً ظننت أنها أُغلقت إلى الأبد.",
            categoryId = "religious"
        ),
        QuoteEntity(
            id = 608,
            text = "ما زرعه الله في قلبك من أملٍ لا يمكن لأحدٍ أن ينتزعه.",
            categoryId = "religious"
        ),

        // 7. Short WhatsApp Statuses (statuses)
        QuoteEntity(
            id = 701,
            text = "الهدوء أرقى أشكال القوة.",
            categoryId = "statuses"
        ),
        QuoteEntity(
            id = 702,
            text = "يكفي أن تكون صادقاً مع نفسك.",
            categoryId = "statuses"
        ),
        QuoteEntity(
            id = 703,
            text = "القليل الصادق خيرٌ من الكثير المزيّف.",
            categoryId = "statuses"
        ),
        QuoteEntity(
            id = 704,
            text = "غداً أجمل ما دامت القلوب بخير.",
            categoryId = "statuses"
        ),
        QuoteEntity(
            id = 705,
            text = "البساطة تليق بالقلوب النقيّة.",
            categoryId = "statuses"
        ),
        QuoteEntity(
            id = 706,
            text = "ابتسم، فالحياة أقصر من الهمّ.",
            categoryId = "statuses"
        ),
        QuoteEntity(
            id = 707,
            text = "كل جميلٍ يأتي في موعده.",
            categoryId = "statuses"
        ),
        QuoteEntity(
            id = 708,
            text = "صمتٌ جميل خيرٌ من كلامٍ لا يُفهم.",
            categoryId = "statuses"
        ),

        // 8. Motivation (motivation)
        QuoteEntity(
            id = 801,
            text = "لا تنتظر الفرصة المثالية؛ اصنع من بدايتك البسيطة قصةً عظيمة.",
            categoryId = "motivation",
            isFeatured = true
        ),
        QuoteEntity(
            id = 802,
            text = "التعب يمضي ويبقى الإنجاز شاهدًا على أنك لم تستسلم.",
            categoryId = "motivation"
        ),
        QuoteEntity(
            id = 803,
            text = "ابدأ اليوم بما تملك، وستصل غداً إلى ما تطمح إليه.",
            categoryId = "motivation"
        ),
        QuoteEntity(
            id = 804,
            text = "الأحلام الكبيرة تحتاج إلى عزيمة صامتة وعملٍ مستمر كل يوم.",
            categoryId = "motivation"
        ),
        QuoteEntity(
            id = 805,
            text = "كل عقبة تمر بها تُصقل قوتك وتُقرّبك خطوةً من هدفك.",
            categoryId = "motivation"
        ),
        QuoteEntity(
            id = 806,
            text = "آمن بقدرتك على التغيير حتى حين لا يرى الآخرون ما تبنيه.",
            categoryId = "motivation"
        ),
        QuoteEntity(
            id = 807,
            text = "الاستمرارية تصنع المعجزات التي تعجز عنها الحماسة المؤقتة.",
            categoryId = "motivation"
        ),
        QuoteEntity(
            id = 808,
            text = "انهض من جديد في كل مرة تتعثر فيها؛ فالطريق لا يكافئ إلا من يُكمل.",
            categoryId = "motivation"
        )
    )
}
