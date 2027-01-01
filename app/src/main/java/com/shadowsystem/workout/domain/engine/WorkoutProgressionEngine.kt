package com.shadowsystem.workout.domain.engine

import java.time.DayOfWeek
import java.time.LocalDate

enum class StatType(val labelAr: String) {
    STR("القوة العضلية"),
    HT("الطول والقامة"),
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

data class ExerciseStep(
    val name: String,
    val setsAndReps: String,
    val targetMuscle: String,
    val howToDo: String,
    val imageGuideUrl: String,
    val durationSeconds: Int? = null,
    val totalSets: Int = 3
)

data class WorkoutQuest(
    val id: String,
    val title: String,
    val description: String,
    val statType: StatType,
    val rewardScore: Int,
    val penaltyScore: Int,
    val exercises: List<ExerciseStep>,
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
        DayOfWeek.SATURDAY -> "السبت (دفع: صدر وأكتاف وتراي)"
        DayOfWeek.SUNDAY -> "الأحد (سحب: ظهر وباي وعقلة)"
        DayOfWeek.MONDAY -> "الاثنين (أرجل وقوة انفجارية)"
        DayOfWeek.TUESDAY -> "الثلاثاء (بطن وعقلة ولياقة)"
        DayOfWeek.WEDNESDAY -> "الأربعاء (جسم كامل Full Body)"
        DayOfWeek.THURSDAY -> "الخميس (ظهر عريض وأكتاف)"
        DayOfWeek.FRIDAY -> "الجمعة (عقلة وقوة قبضة وتمديد)"
    }

    fun generateDailyQuests(date: LocalDate, level: Int): List<WorkoutQuest> {
        val repBonus = (level - 1) * 2
        val holdBonusSec = (level - 1) * 5
        val isAdvanced = level >= 6

        val dayQuests = when (date.dayOfWeek) {
            DayOfWeek.SATURDAY -> listOf(
                WorkoutQuest(
                    id = "sat_push",
                    title = if (isAdvanced) "ضغط متفجر / ضيق (Explosive & Diamond)" else "ضغط عادي (Standard Push-ups)",
                    description = "3 مجموعات × ${12 + repBonus} عدة",
                    statType = StatType.STR,
                    rewardScore = 40,
                    penaltyScore = 20,
                    exercises = listOf(
                        ExerciseStep(
                            name = if (isAdvanced) "ضغط ضيق (Diamond Push-ups)" else "ضغط عادي (Push-ups)",
                            setsAndReps = "3 مجموعات × ${12 + repBonus} عدة (راحة 60ث)",
                            targetMuscle = "الصدر والترايسبس والكتف الأمامي",
                            howToDo = "افرد جسمك كخط مستقيم وشد بطنك. انزل ببطء حتى يقترب صدرك من الأرض، ثم ادفع بقوة لأعلى. حافظ على كوعك بزاوية 45 درجة وليس مفتوحاً للخارج.",
                            imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+fitness+illustration+push+up+exercise"
                        )
                    )
                ),
                WorkoutQuest(
                    id = "sat_pike",
                    title = "ضغط بايك للأكتاف (Pike Push-ups)",
                    description = "3 مجموعات × ${10 + repBonus} عدة",
                    statType = StatType.STR,
                    rewardScore = 35,
                    penaltyScore = 15,
                    exercises = listOf(
                        ExerciseStep(
                            name = "ضغط بايك للأكتاف (Pike Push-ups)",
                            setsAndReps = "3 مجموعات × ${10 + repBonus} عدة",
                            targetMuscle = "الأكتاف الأمامية والجانبية",
                            howToDo = "ابدأ بوضعية الضغط ثم ارفع وسطك لأعلى ليصبح جسمك على شكل حرف V مقلوب. انزل برأسك للأمام باتجاه الأرض بين يديك ثم ادفع لأعلى.",
                            imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+calisthenics+illustration+pike+push+up"
                        )
                    )
                ),
                WorkoutQuest(
                    id = "sat_dips",
                    title = "ترايسبس على كرسي (Bench Dips)",
                    description = "3 مجموعات × ${12 + repBonus} عدة",
                    statType = StatType.STR,
                    rewardScore = 30,
                    penaltyScore = 15,
                    exercises = listOf(
                        ExerciseStep(
                            name = "ترايسبس على كرسي ثابت (Bench Dips)",
                            setsAndReps = "3 مجموعات × ${12 + repBonus} عدة",
                            targetMuscle = "عضلة الترايسبس (خلف الذراع)",
                            howToDo = "ضع يديك على حافة كرسي ثابت خلف ظهرك، افرد ساقيك للأمام، انزل بجسمك حتى تصبح ذراعاك بزاوية 90 درجة ثم ادفع لأعلى.",
                            imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+fitness+illustration+chair+tricep+dips"
                        )
                    )
                )
            )

            DayOfWeek.SUNDAY -> listOf(
                WorkoutQuest(
                    id = "sun_pullups",
                    title = "عقلة عادية (Pull-ups)",
                    description = "4 مجموعات × أقصى عدد ممكن",
                    statType = StatType.STR,
                    rewardScore = 60,
                    penaltyScore = 30,
                    exercises = listOf(
                        ExerciseStep(
                            name = "عقلة بقبضة علوية (Overhand Pull-ups)",
                            setsAndReps = "4 مجموعات × أقصى عدد (راحة 90ث)",
                            targetMuscle = "عضلات الظهر العريضة (المجنص) والساعد",
                            howToDo = "أمسك العقلة بقبضة أوسع قليلاً من كتفك وظهر يدك مواجه لك. اسحب صدرك نحو البار حتى يتجاوز ذقنك العقلة، ثم انزل ببطء وتحكم كامل.",
                            imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+calisthenics+illustration+pull+up+exercise"
                        )
                    )
                ),
                WorkoutQuest(
                    id = "sun_chinups",
                    title = "عقلة معكوسة للبايسبس (Chin-ups)",
                    description = "3 مجموعات × أقصى عدد ممكن",
                    statType = StatType.STR,
                    rewardScore = 50,
                    penaltyScore = 25,
                    exercises = listOf(
                        ExerciseStep(
                            name = "عقلة بقبضة معكوسة (Chin-ups)",
                            setsAndReps = "3 مجموعات × أقصى عدد",
                            targetMuscle = "البايسبس وأعلى الظهر",
                            howToDo = "أمسك العقلة بحيث يكون باطن يدك موجهاً لوجهك بعرض الكتفين. اسحب جسمك لأعلى مع التركيز على عصر عضلة البايسبس ثم انزل ببطء.",
                            imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+fitness+illustration+chin+up+exercise"
                        )
                    )
                ),
                WorkoutQuest(
                    id = "sun_superman",
                    title = "تقوية أسفل الظهر (Superman)",
                    description = "3 مجموعات × ${15 + repBonus} عدة",
                    statType = StatType.COR,
                    rewardScore = 30,
                    penaltyScore = 15,
                    exercises = listOf(
                        ExerciseStep(
                            name = "تمرين سوبرمان (Superman Hold)",
                            setsAndReps = "3 مجموعات × ${15 + repBonus} عدة",
                            targetMuscle = "أسفل الظهر واستقامة العمود الفقري",
                            howToDo = "استلقِ على بطنك وافرد ذراعيك للأمام. ارفع ذراعيك وصدرك وساقيك عن الأرض في نفس الوقت، اثبت ثانيتين ثم انزل ببطء.",
                            imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+fitness+illustration+superman+exercise"
                        )
                    )
                )
            )

            DayOfWeek.MONDAY -> listOf(
                WorkoutQuest(
                    id = "mon_squats",
                    title = "سكوات + طعن (Squats & Lunges)",
                    description = "3×${20 + repBonus} سكوات + 3×${12 + repBonus} طعن",
                    statType = StatType.STR,
                    rewardScore = 45,
                    penaltyScore = 20,
                    exercises = listOf(
                        ExerciseStep(
                            name = "سكوات بوزن الجسم (Bodyweight Squats)",
                            setsAndReps = "3 مجموعات × ${20 + repBonus} عدة",
                            targetMuscle = "الفخذ الأمامي والخلفي",
                            howToDo = "افتح قدميك بعرض الكتفين، حافظ على ظهرك مفروداً، وانزل بوسطك للخلف كأنك تجلس على كرسي حتى يصبح الفخذ موازياً للأرض ثم اصعد.",
                            imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+fitness+illustration+bodyweight+squat"
                        ),
                        ExerciseStep(
                            name = "تمرين الطعن (Forward Lunges)",
                            setsAndReps = "3 مجموعات × ${12 + repBonus} عدة لكل رجل",
                            targetMuscle = "الأرجل والتوازن",
                            howToDo = "تقدم خطوة واسعة للأمام بقدم واحدة وانزل بركبتك الخلفية نحو الأرض بزاوية 90 درجة، ثم ادفع للعودة وبدّل الرجل.",
                            imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+fitness+illustration+forward+lunges"
                        )
                    )
                ),
                WorkoutQuest(
                    id = "mon_jumps",
                    title = "قفز سكوات انفجاري (Jump Squats)",
                    description = "3 مجموعات × ${12 + repBonus} قفزة (تحفيز النمو)",
                    statType = StatType.END,
                    rewardScore = 50,
                    penaltyScore = 25,
                    exercises = listOf(
                        ExerciseStep(
                            name = "قفز سكوات انفجاري (Jump Squats)",
                            setsAndReps = "3 مجموعات × ${12 + repBonus} قفزة",
                            targetMuscle = "القوة الانفجارية وتحفيز هرمون النمو HGH",
                            howToDo = "انزل في وضعية سكوات كاملة ثم اقفز بأقصى قوة لأعلى. اهبط برفق على مشط قدميك مع ثني الركبة قليلاً لامتصاص الصدمة.",
                            imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+fitness+illustration+jump+squat+exercise"
                        )
                    )
                ),
                WorkoutQuest(
                    id = "mon_calves",
                    title = "سمانة على طرف سلم (Calf Raises)",
                    description = "3 مجموعات × ${25 + repBonus} عدة",
                    statType = StatType.HT,
                    rewardScore = 25,
                    penaltyScore = 10,
                    exercises = listOf(
                        ExerciseStep(
                            name = "رفع السمانة (Standing Calf Raises)",
                            setsAndReps = "3 مجموعات × ${25 + repBonus} عدة",
                            targetMuscle = "عضلة السمانة والكاحل",
                            howToDo = "قف بمشط قدميك على درجة سلم أو سطح مرتفع قليلاً، ارتفع لأقصى نقطة على أصابعك واثبت ثانية، ثم انزل بكعبك لأسفل ببطء.",
                            imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+fitness+illustration+standing+calf+raises"
                        )
                    )
                )
            )

            DayOfWeek.TUESDAY -> listOf(
                WorkoutQuest(
                    id = "tue_hanging_abs",
                    title = "رفع أرجل معلقاً على العقلة (Hanging Leg Raises)",
                    description = "3 مجموعات × ${8 + level} عدة",
                    statType = StatType.COR,
                    rewardScore = 55,
                    penaltyScore = 30,
                    exercises = listOf(
                        ExerciseStep(
                            name = "رفع الأرجل أو الركبتين على العقلة",
                            setsAndReps = "3 مجموعات × ${8 + level} عدة",
                            targetMuscle = "عضلات البطن السفلية والعلوية بالكامل",
                            howToDo = "تعلق على العقلة وثبت جسمك بدون أرجحة. ارفع ساقيك مفرودتين (أو ركبتيك للأعلى كمبتدئ) حتى مستوى وسطك ثم أنزلهما ببطء.",
                            imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+calisthenics+illustration+hanging+leg+raises"
                        )
                    )
                ),
                WorkoutQuest(
                    id = "tue_cardio",
                    title = "كارديو منزلي سريع (HIIT)",
                    description = "3 جولات: تسلق الجبل + نط Jumping Jacks",
                    statType = StatType.END,
                    rewardScore = 40,
                    penaltyScore = 20,
                    exercises = listOf(
                        ExerciseStep(
                            name = "تسلق الجبل (Mountain Climbers)",
                            setsAndReps = "3 مجموعات × ${30 + holdBonusSec} ثانية",
                            targetMuscle = "البطن وحرق الدهون واللياقة",
                            howToDo = "خذ وضعية الضغط وابدأ بسحب ركبتك اليمنى ثم اليسرى بسرعة نحو صدرك بالتبادل كأنك تجري في وضع أفقي.",
                            imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+fitness+illustration+mountain+climbers+exercise",
                            durationSeconds = 30 + holdBonusSec,
                            totalSets = 3
                        ),
                        ExerciseStep(
                            name = "نط مع فتح الرجلين (Jumping Jacks)",
                            setsAndReps = "3 مجموعات × ${45 + holdBonusSec} ثانية",
                            targetMuscle = "القلب واللياقة العامة",
                            howToDo = "اقفز مع فتح قدميك للجانبين ورفع ذراعيك فوق رأسك، ثم اقفز مرة أخرى لضم قدميك وخفض ذراعيك بإيقاع سريع.",
                            imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+fitness+illustration+jumping+jacks",
                            durationSeconds = 45 + holdBonusSec,
                            totalSets = 3
                        )
                    )
                ),
                WorkoutQuest(
                    id = "tue_plank",
                    title = "ثبات البطن (Plank)",
                    description = "3 مجموعات × ${45 + holdBonusSec} ثانية",
                    statType = StatType.COR,
                    rewardScore = 30,
                    penaltyScore = 15,
                    exercises = listOf(
                        ExerciseStep(
                            name = "تمرين البلانك (Forearm Plank)",
                            setsAndReps = "3 مجموعات × ${45 + holdBonusSec} ثانية",
                            targetMuscle = "عضلات الجذع والبطن بالكامل",
                            howToDo = "ارتكز على ساعديك وأطراف أصابع قدميك. اجعل ظهرك ووسطك في خط مستقيم تماماً دون هبوط الحوض لأسفل، وشد بطنك بقوة.",
                            imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+fitness+illustration+plank+exercise",
                            durationSeconds = 45 + holdBonusSec,
                            totalSets = 3
                        )
                    )
                )
            )

            DayOfWeek.WEDNESDAY -> listOf(
                WorkoutQuest(
                    id = "wed_fullbody",
                    title = "سيركت جسم كامل (Full Body Circuit)",
                    description = "3 جولات: ضغط + عقلة + سكوات بدون راحة طويلة",
                    statType = StatType.STR,
                    rewardScore = 60,
                    penaltyScore = 30,
                    exercises = listOf(
                        ExerciseStep(
                            name = "جولة جسم كامل مركبة",
                            setsAndReps = "3 جولات: ${15 + repBonus} ضغط + عقلة أقصى عدد + ${20 + repBonus} سكوات",
                            targetMuscle = "الجسم بالكامل",
                            howToDo = "نفّذ الضغط ثم العقلة ثم السكوات وراء بعض مباشرة كجولة واحدة، ثم خذ راحة دقيقتين وكرر 3 جولات.",
                            imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+calisthenics+full+body+workout+illustration"
                        )
                    )
                ),
                WorkoutQuest(
                    id = "wed_burpees",
                    title = "بيربي + بلانك جانبي (Burpees & Side Plank)",
                    description = "3×${10 + level} بيربي + بلانك جانبي",
                    statType = StatType.END,
                    rewardScore = 45,
                    penaltyScore = 25,
                    exercises = listOf(
                        ExerciseStep(
                            name = "تمرين البيربي (Burpees)",
                            setsAndReps = "3 مجموعات × ${10 + level} عدة",
                            targetMuscle = "القوة الانفجارية والتحمل",
                            howToDo = "من الوقوف انزل بيديك على الأرض، ارجع بقدميك لوضعية الضغط، اعمل عدة ضغط، اقفز بقدميك للأمام ثم اقفز عالياً في الهواء.",
                            imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+fitness+illustration+burpees+exercise"
                        ),
                        ExerciseStep(
                            name = "بلانك جانبي (Side Plank)",
                            setsAndReps = "3 مجموعات × ${30 + holdBonusSec} ثانية لكل جانب",
                            targetMuscle = "عضلات البطن الجانبية (Obliques)",
                            howToDo = "ارتكز على ساعد واحد وجانب قدمك، ارفع وسطك عن الأرض ليكون جسمك خطاً مستقيماً مائلاً واثبت.",
                            imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+fitness+illustration+side+plank",
                            durationSeconds = 30 + holdBonusSec,
                            totalSets = 6
                        )
                    )
                )
            )

            DayOfWeek.THURSDAY -> listOf(
                WorkoutQuest(
                    id = "thu_upper",
                    title = "عقلة واسعة + ضغط ضيق (Wide Pull-ups & Diamond)",
                    description = "3 مجموعات عقلة واسعة + 3×${10 + repBonus} ضغط ضيق",
                    statType = StatType.STR,
                    rewardScore = 55,
                    penaltyScore = 30,
                    exercises = listOf(
                        ExerciseStep(
                            name = "عقلة بقبضة واسعة (Wide-Grip Pull-ups)",
                            setsAndReps = "3 مجموعات × أقصى عدد",
                            targetMuscle = "تعريض الظهر (V-Taper)",
                            howToDo = "أمسك العقلة بمسافة أوسع من الكتفين، واسحب صدرك للأعلى مع تثبيت الجذع.",
                            imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+calisthenics+illustration+wide+grip+pull+up"
                        ),
                        ExerciseStep(
                            name = "ضغط ضيق (Diamond Push-ups)",
                            setsAndReps = "3 مجموعات × ${10 + repBonus} عدة",
                            targetMuscle = "الترايسبس ووسط الصدر",
                            howToDo = "قرّب يديك تحت صدرك بحيث يلامس الإبهام والسبابة بعضهما على شكل مثلث، انزل ببطء وادفع لأعلى.",
                            imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+fitness+illustration+diamond+push+ups"
                        )
                    )
                ),
                WorkoutQuest(
                    id = "thu_posture",
                    title = "بطن دراجة + جسر الحوض (Core & Posture)",
                    description = "3×${20 + repBonus} بطن دراجة + 3×${15 + repBonus} جسر الحوض",
                    statType = StatType.COR,
                    rewardScore = 35,
                    penaltyScore = 15,
                    exercises = listOf(
                        ExerciseStep(
                            name = "بطن دراجة (Bicycle Crunches)",
                            setsAndReps = "3 مجموعات × ${20 + repBonus} عدة",
                            targetMuscle = "البطن بالكامل والجانبين",
                            howToDo = "استلقِ على ظهرك وارفع قدميك، حرّك ساقيك كأنك تقود دراجة مع لمس الكوع الأيمن للركبة اليسرى والعكس بالتبادل.",
                            imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+fitness+illustration+bicycle+crunches"
                        ),
                        ExerciseStep(
                            name = "جسر الحوض (Glute Bridge)",
                            setsAndReps = "3 مجموعات × ${15 + repBonus} عدة",
                            targetMuscle = "أسفل الظهر وتصحيح ميل الحوض",
                            howToDo = "استلقِ على ظهرك واثنِ ركبتيك، ارفع وسطك لأعلى حتى يصبح جسمك مستقيماً من الركبة للكتف، اثبت ثانية ثم انزل.",
                            imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+fitness+illustration+glute+bridge"
                        )
                    )
                )
            )

            DayOfWeek.FRIDAY -> listOf(
                WorkoutQuest(
                    id = "fri_scapular",
                    title = "سحب لوح الكتف على العقلة (Scapular Pull-ups)",
                    description = "4 مجموعات × ${12 + level} عدة لتقوية الظهر وفرد القامة",
                    statType = StatType.HT,
                    rewardScore = 40,
                    penaltyScore = 20,
                    exercises = listOf(
                        ExerciseStep(
                            name = "سحب لوح الكتف (Scapular Pull-ups)",
                            setsAndReps = "4 مجموعات × ${12 + level} عدة",
                            targetMuscle = "أعلى الظهر وتثبيت الأكتاف للخلف",
                            howToDo = "تعلق على العقلة بذراعين مفرودتين تماماً. بدون ثني كوعك، اسحب كتفيك للأسفل وللخلف ليرتفع جسمك بضعة سنتيمترات، اثبت ثانية ثم ارخِ.",
                            imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+calisthenics+illustration+scapular+pull+up"
                        )
                    )
                ),
                WorkoutQuest(
                    id = "fri_conditioning",
                    title = "إحماء نشط وتقوية ظهر (High Knees & Superman)",
                    description = "3 دقائق High Knees + 3×15 سوبرمان للاستشفاء",
                    statType = StatType.END,
                    rewardScore = 35,
                    penaltyScore = 15,
                    exercises = listOf(
                        ExerciseStep(
                            name = "جري في المكان برفع الركبة (High Knees)",
                            setsAndReps = "3 جولات × 60 ثانية (راحة 30ث)",
                            targetMuscle = "تنشيط الدورة الدموية والاستشفاء",
                            howToDo = "اجرِ في مكانك بسرعة متوسطة مع رفع ركبتيك لمستوى الوسط وتحريك ذراعيك بقوة.",
                            imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+fitness+illustration+high+knees+exercise",
                            durationSeconds = 60,
                            totalSets = 3
                        ),
                        ExerciseStep(
                            name = "تمرين سوبرمان (Superman)",
                            setsAndReps = "3 مجموعات × 15 عدة",
                            targetMuscle = "العمود الفقري وأسفل الظهر",
                            howToDo = "استلقِ على بطنك وارفع ذراعيك وساقيك معاً عن الأرض مع شد الظهر لثانيتين ثم انزل ببطء.",
                            imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+fitness+illustration+superman+exercise"
                        )
                    )
                )
            )
        }

        val dailyHeightProtocol = WorkoutQuest(
            id = "daily_height_protocol",
            title = "بروتوكول العقلة ودعم الطول (قبل النوم)",
            description = "تعلق حر 3×${40 + holdBonusSec}ث + سحب لوح الكتف 2×10",
            statType = StatType.HT,
            rewardScore = 35,
            penaltyScore = 20,
            exercises = listOf(
                ExerciseStep(
                    name = "التعلق الحر على العقلة (Dead Hang)",
                    setsAndReps = "3 مجموعات × ${40 + holdBonusSec} ثانية (راحة دقيقة)",
                    targetMuscle = "فك ضغط فقرات العمود الفقري + قوة القبضة والساعد",
                    howToDo = "أمسك العقلة بذراعين مفرودتين تماماً واترك جسمك معلقاً ومرتخياً في الهواء لتسمح للجاذبية بفك ضغط العمود الفقري وتمديده.",
                    imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+calisthenics+illustration+dead+hang+pull+up+bar",
                    durationSeconds = 40 + holdBonusSec,
                    totalSets = 3
                ),
                ExerciseStep(
                    name = "سحب لوح الكتف (Scapular Pull-ups)",
                    setsAndReps = "مجموعتان × 10 عدات",
                    targetMuscle = "تثبيت القامة ومنع انحناء الأكتاف",
                    howToDo = "بعد التعلق، اسحب لوحي كتفك للأسفل وللخلف مع إبقاء ذراعيك مفرودتين تماماً.",
                    imageGuideUrl = "https://www.google.com/search?tbm=isch&q=male+calisthenics+illustration+scapular+pull+up"
                )
            )
        )

        return dayQuests + dailyHeightProtocol
    }
}
