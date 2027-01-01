package com.shadowsystem.workout.domain.engine

import java.time.DayOfWeek
import java.time.LocalDate

enum class StatType(val labelAr: String) {
    STR("القوة العضلية"),
    HT("الطول والإطالة"),
    COR("البطن والثبات"),
    END("اللياقة والتحمل")
}

enum class HunterRank(val title: String, val minLevel: Int) {
    E_RANK("E-Rank | مبتدئ", 1),
    D_RANK("D-Rank | مقاتل", 5),
    C_RANK("C-Rank | متمرس", 12),
    B_RANK("B-Rank | نخبة", 22),
    A_RANK("A-Rank | صياد متقدم", 35),
    S_RANK("S-Rank | ملك الظلال", 50)
}

data class WorkoutQuest(
    val id: String,
    val title: String,
    val description: String,
    val statType: StatType,
    val rewardScore: Int,
    val penaltyScore: Int,
    val isStretchProtocol: Boolean = false,
    val isCompleted: Boolean = false
)

object WorkoutProgressionEngine {

    fun calculateLevel(totalScore: Int): Int {
        if (totalScore <= 0) return 1
        return (totalScore / 300) + 1
    }

    fun expInCurrentLevel(totalScore: Int): Int {
        if (totalScore <= 0) return 0
        return totalScore % 300
    }

    fun getRank(level: Int): HunterRank {
        return HunterRank.entries.lastOrNull { level >= it.minLevel } ?: HunterRank.E_RANK
    }

    fun getArabicDayName(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
        DayOfWeek.SATURDAY -> "السبت (دفع: صدر وأكتاف)"
        DayOfWeek.SUNDAY -> "الأحد (سحب: ظهر وعقلة)"
        DayOfWeek.MONDAY -> "الاثنين (أرجل وقوة انفجارية)"
        DayOfWeek.TUESDAY -> "الثلاثاء (بطن وكارديو وعقلة)"
        DayOfWeek.WEDNESDAY -> "الأربعاء (جسم كامل Full Body)"
        DayOfWeek.THURSDAY -> "الخميس (قامة وأكتاف وعقلة)"
        DayOfWeek.FRIDAY -> "الجمعة (استشفاء نشط ومرونة)"
    }

    fun generateDailyQuests(date: LocalDate, level: Int): List<WorkoutQuest> {
        val repBonus = (level - 1) * 2
        val holdBonusSec = (level - 1) * 5
        val isAdvanced = level >= 6

        val dayQuests = when (date.dayOfWeek) {
            DayOfWeek.SATURDAY -> listOf(
                WorkoutQuest(
                    id = "sat_push",
                    title = if (isAdvanced) "ضغط متفجر / ضيق (Explosive/Diamond)" else "ضغط عادي (Push-ups)",
                    description = "3 مجموعات × ${12 + repBonus} عدة",
                    statType = StatType.STR,
                    rewardScore = 35,
                    penaltyScore = 20
                ),
                WorkoutQuest(
                    id = "sat_pike",
                    title = "ضغط بايك للأكتاف (Pike Push-ups)",
                    description = "3 مجموعات × ${10 + repBonus} عدة + ضغط مائل على كرسي",
                    statType = StatType.STR,
                    rewardScore = 30,
                    penaltyScore = 15
                ),
                WorkoutQuest(
                    id = "sat_dips",
                    title = "ترايسبس على كرسي (Bench Dips)",
                    description = "3 مجموعات × ${12 + repBonus} عدة",
                    statType = StatType.STR,
                    rewardScore = 25,
                    penaltyScore = 15
                )
            )

            DayOfWeek.SUNDAY -> listOf(
                WorkoutQuest(
                    id = "sun_pullups",
                    title = "عقلة عادية (Pull-ups)",
                    description = "4 مجموعات × أقصى عدد (هدفك +${2 + (level / 2)} عدة عن بدايتك)",
                    statType = StatType.STR,
                    rewardScore = 55,
                    penaltyScore = 30
                ),
                WorkoutQuest(
                    id = "sun_chinups",
                    title = "عقلة معكوسة للبايسبس (Chin-ups)",
                    description = "3 مجموعات × أقصى عدد + سحب لوح الكتف (Scapular Pulls)",
                    statType = StatType.STR,
                    rewardScore = 50,
                    penaltyScore = 25
                ),
                WorkoutQuest(
                    id = "sun_superman",
                    title = "تمرين سوبرمان لأسفل الظهر",
                    description = "3 مجموعات × ${15 + repBonus} عدة",
                    statType = StatType.COR,
                    rewardScore = 25,
                    penaltyScore = 15
                )
            )

            DayOfWeek.MONDAY -> listOf(
                WorkoutQuest(
                    id = "mon_squats",
                    title = "سكوات + طعن (Squats & Lunges)",
                    description = "3 × ${20 + repBonus} سكوات + 3 × ${12 + repBonus} طعن لكل رجل",
                    statType = StatType.STR,
                    rewardScore = 40,
                    penaltyScore = 20
                ),
                WorkoutQuest(
                    id = "mon_jumps",
                    title = "قفز سكوات انفجاري (Jump Squats)",
                    description = "3 مجموعات × ${12 + repBonus} قفزة لتحفيز هرمون النمو",
                    statType = StatType.END,
                    rewardScore = 50,
                    penaltyScore = 30
                ),
                WorkoutQuest(
                    id = "mon_calves",
                    title = "سمانة على طرف سلم (Calf Raises)",
                    description = "3 مجموعات × ${20 + repBonus} عدة",
                    statType = StatType.HT,
                    rewardScore = 20,
                    penaltyScore = 10
                )
            )

            DayOfWeek.TUESDAY -> listOf(
                WorkoutQuest(
                    id = "tue_cardio",
                    title = "كارديو منزلي مكثف",
                    description = "3 جولات: Jumping Jacks (${45 + holdBonusSec}ث) + تسلق الجبل (${30 + holdBonusSec}ث)",
                    statType = StatType.END,
                    rewardScore = 35,
                    penaltyScore = 20
                ),
                WorkoutQuest(
                    id = "tue_hanging_abs",
                    title = "رفع أرجل معلقاً على العقلة (Hanging Leg Raises)",
                    description = "3 مجموعات × ${8 + level} عدة",
                    statType = StatType.COR,
                    rewardScore = 55,
                    penaltyScore = 30
                ),
                WorkoutQuest(
                    id = "tue_plank",
                    title = "بطن دراجة + بلانك (Plank)",
                    description = "3 × ${20 + repBonus} دراجة + بلانك ${45 + holdBonusSec} ثانية",
                    statType = StatType.COR,
                    rewardScore = 30,
                    penaltyScore = 15
                )
            )

            DayOfWeek.WEDNESDAY -> listOf(
                WorkoutQuest(
                    id = "wed_fullbody",
                    title = "جسم كامل (Full Body Circuit)",
                    description = "3 جولات: ${15 + repBonus} ضغط + عقلة أقصى عدد + ${20 + repBonus} سكوات",
                    statType = StatType.STR,
                    rewardScore = 60,
                    penaltyScore = 30
                ),
                WorkoutQuest(
                    id = "wed_burpees",
                    title = "بيربي + بلانك جانبي (Burpees)",
                    description = "3 × ${10 + level} بيربي + بلانك جانبي ${30 + holdBonusSec}ث لكل جنب",
                    statType = StatType.END,
                    rewardScore = 45,
                    penaltyScore = 25
                )
            )

            DayOfWeek.THURSDAY -> listOf(
                WorkoutQuest(
                    id = "thu_upper",
                    title = "عقلة واسعة + ضغط ضيق (Diamond Push-ups)",
                    description = "3 مجموعات عقلة واسعة + 3 × ${10 + repBonus} ضغط ضيق",
                    statType = StatType.STR,
                    rewardScore = 55,
                    penaltyScore = 30
                ),
                WorkoutQuest(
                    id = "thu_posture",
                    title = "قامة وبطن (Glute Bridge + Heel Touches)",
                    description = "3 × ${15 + repBonus} جسر الحوض + ${20 + repBonus} لمس كعبين",
                    statType = StatType.COR,
                    rewardScore = 30,
                    penaltyScore = 15
                )
            )

            DayOfWeek.FRIDAY -> listOf(
                WorkoutQuest(
                    id = "fri_recovery",
                    title = "استشفاء نشط ومرونة عميقة",
                    description = "إحماء High Knees (5 دقائق) + القطة والبقرة (20 عدة) + إطالة عميقة",
                    statType = StatType.HT,
                    rewardScore = 35,
                    penaltyScore = 15
                )
            )
        }

        val dailyStretch = WorkoutQuest(
            id = "daily_height_protocol",
            title = "بروتوكول الإطالة ودعم الطول (قبل النوم)",
            description = "تعلق حر على العقلة 3×${35 + holdBonusSec}ث + إطالة الكوبرا 3×30ث + لمس أطراف الأصابع",
            statType = StatType.HT,
            rewardScore = 30,
            penaltyScore = 20,
            isStretchProtocol = true
        )

        return dayQuests + dailyStretch
    }
}
