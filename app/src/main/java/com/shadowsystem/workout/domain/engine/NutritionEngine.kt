package com.shadowsystem.workout.domain.engine

data class NutritionQuest(
    val id: String,
    val title: String,
    val macrosSummary: String,
    val shortSummary: String,
    val budgetOptions: List<String>,
    val alternatives: List<String>,
    val comboNote: String,
    val rewardScore: Int,
    val isOptional: Boolean = true,
    val isCompleted: Boolean = false
)

data class FoodReward(
    val id: String,
    val title: String,
    val description: String,
    val requiredStreak: Int,
    val requiredLevel: Int
)

object NutritionEngine {
    const val TARGET_CALORIES = 2600
    const val TARGET_PROTEIN_G = 110
    const val MAX_ADDED_SUGAR_G = 25
    const val TARGET_WATER_LITERS = 3.0

    fun getDailyNutritionQuests(): List<NutritionQuest> = listOf(
        NutritionQuest(
            id = "nut_breakfast",
            title = "إفطار النمو (موفر وعالي البروتين)",
            macrosSummary = "~650 كالوري | 28 جم بروتين | كالسيوم عالي",
            shortSummary = "فول + بيض مسلوق + لبن بالسمسم والتمر (اضغط للبدائل)",
            budgetOptions = listOf(
                "طبق فول بزيت وليمون + 2 إلى 3 بيضات مسلوقة + رغيف بلدي.",
                "كوب لبن بالسمسم والتمر (أو زبادي) لدعم الكالسيوم والطول.",
                "لو مفيش بيض: قطعة جبنة قريش كبيرة مع الفول والعيش البلدي."
            ),
            alternatives = listOf(
                "شوفان مطبوخ باللبن ومعلقة عسل أو تمر.",
                "بيض أومليت بالخضار + كوب لبن.",
                "بطاطس مهروسة مع بيض مسلوق."
            ),
            comboNote = "هل ينفع تاكل الأكل الموفر والبدائل مع بعض؟ أيوة تماماً! مثلاً الفول مع البيض والجبنة القريش بيكملوا الأحماض الأمينية لبعض ويدوك بروتين كامل زي اللحمة بالظبط ومفيش أي ضرر من دمجهم.",
            rewardScore = 20,
            isOptional = true
        ),
        NutritionQuest(
            id = "nut_lunch",
            title = "الغداء الرئيسي (أقل تكلفة بنفس البروتين)",
            macrosSummary = "~900 كالوري | 35-45 جم بروتين | كارب للطاقة",
            shortSummary = "عدس / كشري / لوبيا + أرز + بيض أو جبنة قريش (اضغط للبدائل)",
            budgetOptions = listOf(
                "طبق عدس أصفر أو عدس بجبة + أرز + 2 بيضة مسلوقة (بروتين كامل وموفر جداً).",
                "طبق كشري بيتي (أرز + عدس + حمص + مكرونة) مع سلطة خضراء.",
                "لوبيا أو فاصوليا بيضاء مطبوخة + طبق أرز + قطعة جبنة قريش.",
                "بطاطس مطبوخة أو مسلوقة + 3 بيضات أو علبة تونة مفتتة."
            ),
            alternatives = listOf(
                "كبدة فراخ أو كبدة بلدي (سعرها أقل من اللحمة ومليانة بروتين وحديد).",
                "سمك بلطي مشوي أو ماكريل + أرز وسلطة.",
                "ربع فرخة أو قطعة لحمة (لو متوفرة في البيت يومها)."
            ),
            comboNote = "هل ينفع تاكل الاتنين مع بعض؟ أيوة وممتاز جداً! لو يوم الغداء فيه عدس أو لوبيا وأكلت معاها بيض أو قطعة فراخ، ده بيرفع جودة البروتين والطاقة بدون أي ضرر نهائياً.",
            rewardScore = 25,
            isOptional = true
        ),
        NutritionQuest(
            id = "nut_dinner",
            title = "عشاء الاستشفاء الليلي (كالسيوم وبروتين)",
            macrosSummary = "~500 كالوري | 24 جم بروتين | بطيء الامتصاص للنوم",
            shortSummary = "جبنة قريش + زبادي أو لبن دافئ (اضغط للبدائل)",
            budgetOptions = listOf(
                "قطعة جبنة قريش (150-200 جم) بطماطم وخيار ورشة زيت + رغيف بلدي.",
                "كوب زبادي أو كوب لبن دافئ قبل النوم (بروتين الكازين بيبني عضل وأنت نايم).",
                "طبق فول صغير بالليمون + بيضة مسلوقة."
            ),
            alternatives = listOf(
                "علبة تونة مصفاة من الزيت + سلطة.",
                "2 بيضة مسلوقة + كوب لبن.",
                "بطاطا حلوة مشوية + كوب زبادي."
            ),
            comboNote = "هل ينفع تاكل الاتنين مع بعض؟ طبعاً! الجبنة القريش مع البيض أو الزبادي مفيش بينهم أي تعارض، بالعكس هما أفضل خليط ليلي لدعم الطول والاستشفاء العضلي.",
            rewardScore = 20,
            isOptional = true
        ),
        NutritionQuest(
            id = "nut_snack_sugar",
            title = "سناك موفر + الالتزام بحد السكر (اختياري)",
            macrosSummary = "~400 كالوري | 15 جم بروتين | سكر مضاف أقل من 25 جم",
            shortSummary = "فول سوداني / ترمس / بطاطا + تقليل السكر (اضغط للبدائل)",
            budgetOptions = listOf(
                "حفنة فول سوداني (أرخص مصدر بروتين وسعرات صحية في مصر!).",
                "طبق ترمس أو حمص الشام (بروتين نباتي عالي جداً وسعره رمزي).",
                "موزة أو بطاطا مشوية قبل التمرين بساعة للطاقة."
            ),
            alternatives = listOf(
                "مكسرات مشكلة أو بذور سمسم/قرع.",
                "فشار بيتي بزيت خفيف + كوب لبن.",
                "تفاحة أو بلح/تمر (3-5 تمرات)."
            ),
            comboNote = "هل ينفع تاكل الاتنين مع بعض؟ أيوة! الفول السوداني مع الموز أو التمر بيديك طاقة جبارة للتمرين بدون سكر صناعي، ومفيش أي ضرر من جمعهم.",
            rewardScore = 25,
            isOptional = true
        ),
        NutritionQuest(
            id = "nut_water",
            title = "الترطيب (3 لتر ماء يومياً)",
            macrosSummary = "3 لتر ماء (حوالي 12 كوب)",
            shortSummary = "ماء + مشروبات بدون سكر مضاف (اضغط للتفاصيل)",
            budgetOptions = listOf(
                "شرب كوب ماء كبير أول ما تصحى وقبل كل وجبة.",
                "شرب ماء بانتظام أثناء وبعد التمرين مباشرة."
            ),
            alternatives = listOf(
                "شاي أو نعناع أو ينسون (بدون سكر أو بسكر خفيف جداً).",
                "ليمون بالنعناع بدون سكر مضاف."
            ),
            comboNote = "ملاحظة: شرب الشاي يكون بعد الأكل بساعة على الأقل عشان ميمتصش الحديد من الأكل، والماء مسموح في أي وقت بدون حد.",
            rewardScore = 15,
            isOptional = true
        )
    )

    fun getAvailableRewards(): List<FoodReward> = listOf(
        FoodReward(
            id = "reward_sweet_snack",
            title = "مكافأة السكر الذكي (+25 جم سكر)",
            description = "سماح بإضافة أكلة حلوة أو مشروب بتحبه (شوكولاتة، عصير، أو ميلك شيك) بحد أقصى +25 جم سكر إضافي بدون أي ذنب!",
            requiredStreak = 3,
            requiredLevel = 1
        ),
        FoodReward(
            id = "reward_extra_meal",
            title = "مكافأة وجبة مفتوحة (Cheat Meal)",
            description = "سماح بأكلة دسمة كاملة من اختيارك (برجر، بيتزا، شاورما، أو كشري كبير) + حلو خفيف كمكافأة على أسبوع التزام كامل!",
            requiredStreak = 7,
            requiredLevel = 2
        ),
        FoodReward(
            id = "reward_monarch_feast",
            title = "وليمة الصياد (Feast Pass)",
            description = "يوم مفتوح مرن ترفع فيه السعرات +600 كالوري وتختار وجبتين مفضلتين مع الحفاظ على البروتين.",
            requiredStreak = 14,
            requiredLevel = 4
        )
    )
}
