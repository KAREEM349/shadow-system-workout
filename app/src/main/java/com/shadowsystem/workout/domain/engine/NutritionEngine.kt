package com.shadowsystem.workout.domain.engine

data class NutritionQuest(
    val id: String,
    val title: String,
    val macrosSummary: String,
    val exampleMeals: String,
    val rewardScore: Int,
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
    // أهداف يومية مناسبة لسن 16 سنة (نمو + بناء عضل + تمرين يومي)
    const val TARGET_CALORIES = 2600
    const val TARGET_PROTEIN_G = 120
    const val MAX_ADDED_SUGAR_G = 25
    const val TARGET_WATER_LITERS = 3.0

    fun getDailyNutritionQuests(): List<NutritionQuest> = listOf(
        NutritionQuest(
            id = "nut_breakfast",
            title = "إفطار النمو (بروتين + كالسيوم)",
            macrosSummary = "~700 كالوري | 32 جم بروتين | سكر مضاف 0 جم",
            exampleMeals = "أمثلة: 3 بيضات مسلوقة + طبق فول بزيت زيتون + رغيف بلدي + كوب لبن بالسمسم والتمر أو زبادي.",
            rewardScore = 20
        ),
        NutritionQuest(
            id = "nut_lunch",
            title = "الغداء الرئيسي (طاقة وبناء عضل)",
            macrosSummary = "~950 كالوري | 45 جم بروتين | كارب نظيف",
            exampleMeals = "أمثلة: ربع فرخة أو 150 جم لحمة/سمك/تونة + طبق أرز أو مكرونة أو بطاطس مسلوقة + سلطة خضراء.",
            rewardScore = 25
        ),
        NutritionQuest(
            id = "nut_dinner",
            title = "عشاء الاستشفاء (قبل النوم بساعتين)",
            macrosSummary = "~550 كالوري | 28 جم بروتين | كالسيوم ليلي",
            exampleMeals = "أمثلة: جبنة قريش بزيت زيتون + 2 بيضة أو علبة تونة + كوب لبن دافئ أو زبادي (يدعم النمو ليلاً).",
            rewardScore = 20
        ),
        NutritionQuest(
            id = "nut_snack_sugar",
            title = "سناك صحي + الالتزام بحد السكر",
            macrosSummary = "~400 كالوري | 15 جم بروتين | سكر مضاف أقل من 25 جم",
            exampleMeals = "أمثلة: فول سوداني أو مكسرات + موزة أو شوفان باللبن. ممنوع المشروبات الغازية والحلويات الزائدة (السكر المضاف أقل من 25 جم).",
            rewardScore = 25
        ),
        NutritionQuest(
            id = "nut_water",
            title = "الترطيب (3 لتر ماء يومياً)",
            macrosSummary = "3 لتر ماء (حوالي 12 كوب)",
            exampleMeals = "مهم جداً للأداء في التمرين، منع الشد العضلي، ونقل الغذاء للعضلات والعظام.",
            rewardScore = 15
        )
    )

    fun getAvailableRewards(): List<FoodReward> = listOf(
        FoodReward(
            id = "reward_sweet_snack",
            title = "مكافأة السكر الذكي (+25 جم سكر)",
            description = "سماح بإضافة أكلة حلوة أو مشروب بتحبه (زي قطعة شوكولاتة أو عصير أو ميلك شيك) بحد أقصى +25 جم سكر إضافي بدون أي ذنب!",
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
