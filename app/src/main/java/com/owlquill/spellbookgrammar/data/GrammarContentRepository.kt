package com.owlquill.spellbookgrammar.data

import com.owlquill.spellbookgrammar.model.*

object GrammarContentRepository {

    val lectures: List<GrammarLecture> = listOf(
        GrammarLecture(
            id = "present_simple",
            moduleNumber = 1,
            title = "Present Simple",
            spellName = "Заклинание повседневной магии (Tempus Habitualis)",
            houseAffinity = House.AMBER_BADGERS,
            levelTag = "Курс 1 • Основы",
            formula = "Subject + V1 / V1(-s/-es)  |  Do / Does + Subject + V1?",
            shortSummary = "Регулярные действия, расписание уроков в замке и неизменные законы магии.",
            explanation = "Present Simple используется, когда мы говорим о привычках, расписании поездов на платформе 9¾, фактах о волшебных существах и ежедневных занятиях студентов.\n\nС местоимениями he / she / it к глаголу добавляется окончание -s или -es. В вопросах и отрицаниях помогает вспомогательный глагол do / does.",
            examples = listOf(
                HighlightedExample(
                    segments = listOf(
                        TextSegment("Post owls "),
                        TextSegment("deliver", isHighlighted = true),
                        TextSegment(" morning letters to the Great Hall every day.")
                    ),
                    translation = "Почтовые совы доставляют утренние письма в Большой зал каждый день."
                ),
                HighlightedExample(
                    segments = listOf(
                        TextSegment("The Hogwarts Express "),
                        TextSegment("leaves", isHighlighted = true),
                        TextSegment(" King's Cross Station at 11 o'clock.")
                    ),
                    translation = "Хогвартс-экспресс отправляется со станции Кингс-Кросс в 11 часов."
                ),
                HighlightedExample(
                    segments = listOf(
                        TextSegment("Does", isHighlighted = true),
                        TextSegment(" Professor Sprout "),
                        TextSegment("teach", isHighlighted = true),
                        TextSegment(" Herbology in Greenhouse Three?")
                    ),
                    translation = "Профессор Стебль преподаёт травологию в третьей теплице?"
                )
            ),
            commonMistake = "Ошибка: «He don't cast spells». Правильно: «He doesn't cast spells» (для he/she/it нужен does)."
        ),

        GrammarLecture(
            id = "present_continuous",
            moduleNumber = 2,
            title = "Present Continuous",
            spellName = "Заклинание живого момента (Praesens Vigilis)",
            houseAffinity = House.AMBER_BADGERS,
            levelTag = "Курс 1 • В процессе",
            formula = "Subject + am / is / are + V-ing",
            shortSummary = "Действия, которые происходят прямо сейчас — на уроке зельеварения или на поле Квиддича.",
            explanation = "Если зелье кипит в котле прямо в эту секунду, а ловец несётся за снитчем над стадионом — применяйте Present Continuous.\n\nСвязка am / is / are обязательна: без неё заклинание распадается!",
            examples = listOf(
                HighlightedExample(
                    segments = listOf(
                        TextSegment("Look! The potion "),
                        TextSegment("is turning", isHighlighted = true),
                        TextSegment(" bright emerald green right now.")
                    ),
                    translation = "Смотри! Зелье прямо сейчас становится ярко-изумрудным."
                ),
                HighlightedExample(
                    segments = listOf(
                        TextSegment("The seekers "),
                        TextSegment("are chasing", isHighlighted = true),
                        TextSegment(" the Golden Snitch above the towers.")
                    ),
                    translation = "Ловцы преследуют золотой снитч над башнями."
                ),
                HighlightedExample(
                    segments = listOf(
                        TextSegment("I "),
                        TextSegment("am practicing", isHighlighted = true),
                        TextSegment(" the Lumos charm in the common room.")
                    ),
                    translation = "Я сейчас практикую заклинание Люмос в общей гостиной."
                )
            ),
            commonMistake = "Ошибка: «She brewing a potion now». Правильно: «She is brewing a potion now» (нужен глагол to be)."
        ),

        GrammarLecture(
            id = "past_simple",
            moduleNumber = 3,
            title = "Past Simple",
            spellName = "Заклинание прошедших приключений (Memoria Praeterita)",
            houseAffinity = House.CRIMSON_LIONS,
            levelTag = "Курс 2 • Приключения",
            formula = "Subject + V2 (-ed / irregular)  |  Did + Subject + V1?",
            shortSummary = "Завершённые события прошлого: вчерашний матч, ночная вылазка или древняя легенда.",
            explanation = "Past Simple описывает действия, которые полностью завершились в прошлом (yesterday, last night, two years ago).\n\nПравильные глаголы получают окончание -ed, а неправильные меняют форму (fly → flew, find → found). После did глагол возвращается в начальную форму V1.",
            examples = listOf(
                HighlightedExample(
                    segments = listOf(
                        TextSegment("Last night, three brave students "),
                        TextSegment("discovered", isHighlighted = true),
                        TextSegment(" a secret corridor behind the tapestry.")
                    ),
                    translation = "Прошлой ночью трое смелых студентов обнаружили тайный коридор за гобеленом."
                ),
                HighlightedExample(
                    segments = listOf(
                        TextSegment("The owl "),
                        TextSegment("flew", isHighlighted = true),
                        TextSegment(" through the snowstorm and "),
                        TextSegment("brought", isHighlighted = true),
                        TextSegment(" an urgent scroll.")
                    ),
                    translation = "Сова пролетела сквозь снежную бурю и принесла срочный свиток."
                ),
                HighlightedExample(
                    segments = listOf(
                        TextSegment("Did", isHighlighted = true),
                        TextSegment(" you "),
                        TextSegment("hear", isHighlighted = true),
                        TextSegment(" the moving staircases shift?")
                    ),
                    translation = "Ты слышал, как сдвинулись движущиеся лестницы?"
                )
            ),
            commonMistake = "Ошибка: «Did she found the wand?». Правильно: «Did she find the wand?» (после did форма V1)."
        ),

        GrammarLecture(
            id = "modals",
            moduleNumber = 4,
            title = "Modal Verbs",
            spellName = "Заклинание правил и силы (Potestas Verborum)",
            houseAffinity = House.EMERALD_SERPENTS,
            levelTag = "Курс 3 • Дисциплина",
            formula = "Subject + must / can / should / may + V1 (без to)",
            shortSummary = "Запреты в Запретном лесу, способности волшебников и советы наставников.",
            explanation = "Модальные глаголы выражают отношение к действию:\n• must — строгая обязанность или правило школы\n• mustn't — строгий запрет\n• should — дружеский совет\n• can — умение или способность\n• may — вежливое разрешение.\n\nПосле модальных глаголов никогда не ставится частица to и не добавляется -s!",
            examples = listOf(
                HighlightedExample(
                    segments = listOf(
                        TextSegment("First-year students "),
                        TextSegment("must not enter", isHighlighted = true),
                        TextSegment(" the Forbidden Forest alone.")
                    ),
                    translation = "Первокурсникам запрещено входить в Запретный лес в одиночку."
                ),
                HighlightedExample(
                    segments = listOf(
                        TextSegment("You "),
                        TextSegment("should check", isHighlighted = true),
                        TextSegment(" your wand core before the duel.")
                    ),
                    translation = "Тебе следует проверить сердцевину палочки перед дуэлью."
                ),
                HighlightedExample(
                    segments = listOf(
                        TextSegment("Only a skilled wizard "),
                        TextSegment("can summon", isHighlighted = true),
                        TextSegment(" a full Patronus.")
                    ),
                    translation = "Лишь опытный волшебник может призвать телесного Патронуса."
                )
            ),
            commonMistake = "Ошибка: «Students must to obey rules». Правильно: «Students must obey rules» (без частицы to)."
        ),

        GrammarLecture(
            id = "articles_prepositions",
            moduleNumber = 5,
            title = "Articles & Prepositions",
            spellName = "Заклинание точных координат (Praecisio Arcana)",
            houseAffinity = House.SAPPHIRE_EAGLES,
            levelTag = "Курс 4 • Точность",
            formula = "a / an / the  |  in / on / at / through / under",
            shortSummary = "Точное указание предметов в библиотеке и ориентирование в замке.",
            explanation = "Артикль a/an используют для любого нового предмета (an owl — перед гласным звуком, a wand — перед согласным), а the — для конкретного, уже известного предмета (the Sorting Hat — единственная в своём роде).\n\nПредлоги времени и места:\n• at — точное время и точка (at midnight, at Platform 9¾)\n• in — внутри помещения, месяцы (in the library)\n• on — поверхность и дни недели (on Monday, on a broomstick).",
            examples = listOf(
                HighlightedExample(
                    segments = listOf(
                        TextSegment("There is "),
                        TextSegment("an", isHighlighted = true),
                        TextSegment(" ancient spellbook "),
                        TextSegment("on", isHighlighted = true),
                        TextSegment(" the oak table.")
                    ),
                    translation = "На дубовом столе лежит древняя книга заклинаний."
                ),
                HighlightedExample(
                    segments = listOf(
                        TextSegment("The", isHighlighted = true),
                        TextSegment(" Headmaster waited "),
                        TextSegment("at", isHighlighted = true),
                        TextSegment(" the castle gates "),
                        TextSegment("at", isHighlighted = true),
                        TextSegment(" midnight.")
                    ),
                    translation = "Директор ждал у ворот замка в полночь."
                )
            ),
            commonMistake = "Ошибка: «I saw a owl in the desk». Правильно: «I saw an owl on the desk»."
        ),

        GrammarLecture(
            id = "conditionals",
            moduleNumber = 6,
            title = "Conditionals (Type 1 & 2)",
            spellName = "Заклинание пророчеств (Si-Fatum)",
            houseAffinity = House.CRIMSON_LIONS,
            levelTag = "Курс 5 • Мастерство",
            formula = "Type 1: If + Present Simple, will + V1\nType 2: If + Past Simple, would + V1",
            shortSummary = "Реальные последствия ошибок в заклинаниях и смелые мечты о будущем.",
            explanation = "First Conditional (реальное условие): что произойдёт, если вы сделаете что-то сейчас.\nSecond Conditional (воображаемое условие): «если бы я умел летать без метлы...».\n\nЗолотое правило: в части после IF никогда не ставится will или would!",
            examples = listOf(
                HighlightedExample(
                    segments = listOf(
                        TextSegment("If you "),
                        TextSegment("pronounce", isHighlighted = true),
                        TextSegment(" the charm clearly, the feather "),
                        TextSegment("will levitate", isHighlighted = true),
                        TextSegment(".")
                    ),
                    translation = "Если ты произнесёшь заклинание чётко, перо взлетит."
                ),
                HighlightedExample(
                    segments = listOf(
                        TextSegment("If I "),
                        TextSegment("had", isHighlighted = true),
                        TextSegment(" an Invisibility Cloak, I "),
                        TextSegment("would explore", isHighlighted = true),
                        TextSegment(" the Restricted Section.")
                    ),
                    translation = "Если бы у меня была мантия-невидимка, я бы исследовал Запретную секцию."
                )
            ),
            commonMistake = "Ошибка: «If it will rain, the match will stop». Правильно: «If it rains, the match will stop»."
        )
    )

    private val legacyQuizzes: List<GrammarQuiz> = listOf(
        GrammarQuiz(
            id = "quiz_present",
            lectureId = "present_simple",
            title = "Испытание 1: Будни Хогвартса (Present)",
            houseAffinity = House.AMBER_BADGERS,
            pointsPerQuestion = 15,
            questions = listOf(
                QuizQuestion(
                    id = "q1_1",
                    type = QuestionType.VERB_FORM,
                    houseSpeaker = House.AMBER_BADGERS,
                    scenario = "Утро в гостиной Amber Badgers перед травологией:",
                    prompt = "Every morning, our house prefect ______ fresh toast and tea before classes.",
                    options = listOf("bring", "brings", "is bringing", "brought"),
                    correctIndex = 1,
                    explanation = "Маркер регулярности «Every morning» и подлежащее «prefect» (he/she) требуют Present Simple с окончанием -s → brings."
                ),
                QuizQuestion(
                    id = "q1_2",
                    type = QuestionType.VERB_FORM,
                    houseSpeaker = House.SAPPHIRE_EAGLES,
                    scenario = "В классе зельеварения прямо сейчас:",
                    prompt = "Be quiet! The cauldron ______ with silver smoke right now!",
                    options = listOf("bubbles", "bubbled", "is bubbling", "are bubbling"),
                    correctIndex = 2,
                    explanation = "«Right now» указывает на действие в момент речи (Present Continuous). Cauldron (ед. ч.) → is bubbling."
                ),
                QuizQuestion(
                    id = "q1_3",
                    type = QuestionType.FIND_MISTAKE,
                    houseSpeaker = House.CRIMSON_LIONS,
                    scenario = "Найдите предложение с грамматической ошибкой:",
                    prompt = "Какая строка содержит ошибку?",
                    options = listOf(
                        "Owls carry letters across the valley.",
                        "Does the broomstick fly fast?",
                        "She don't like dark corridors.",
                        "We are studying charms right now."
                    ),
                    correctIndex = 2,
                    explanation = "С местоимением «She» используется «doesn't», а не «don't»: «She doesn't like dark corridors»."
                ),
                QuizQuestion(
                    id = "q1_4",
                    type = QuestionType.ARTICLE_PREPOSITION,
                    houseSpeaker = House.EMERALD_SERPENTS,
                    scenario = "Подготовка к собранию старост:",
                    prompt = "The potions lesson starts ______ 9 a.m. ______ the dungeon.",
                    options = listOf("on / at", "at / in", "in / on", "at / on"),
                    correctIndex = 1,
                    explanation = "С точным временем используется предлог «at» (at 9 a.m.), а внутри помещения — «in» (in the dungeon)."
                )
            )
        ),

        GrammarQuiz(
            id = "quiz_past",
            lectureId = "past_simple",
            title = "Испытание 2: Тайны прошлого (Past Simple)",
            houseAffinity = House.CRIMSON_LIONS,
            pointsPerQuestion = 20,
            questions = listOf(
                QuizQuestion(
                    id = "q2_1",
                    type = QuestionType.VERB_FORM,
                    houseSpeaker = House.CRIMSON_LIONS,
                    scenario = "Обсуждение ночного приключения в башне:",
                    prompt = "Yesterday at midnight, the lion statue ______ aside and opened a secret door.",
                    options = listOf("moves", "moved", "is moving", "move"),
                    correctIndex = 1,
                    explanation = "«Yesterday at midnight» — завершённое событие в прошлом → Past Simple (moved)."
                ),
                QuizQuestion(
                    id = "q2_2",
                    type = QuestionType.VERB_FORM,
                    houseSpeaker = House.SAPPHIRE_EAGLES,
                    scenario = "Вопрос после экзамена по истории магии:",
                    prompt = "Did the first-years ______ the ancient riddle on the eagle door?",
                    options = listOf("solved", "solves", "solve", "solving"),
                    correctIndex = 2,
                    explanation = "В вопросах Past Simple после вспомогательного глагола «Did» основной глагол стоит в начальной форме (solve)."
                ),
                QuizQuestion(
                    id = "q2_3",
                    type = QuestionType.FIND_MISTAKE,
                    houseSpeaker = House.AMBER_BADGERS,
                    scenario = "Проверка дневника приключений:",
                    prompt = "Найдите предложение с ошибкой в прошедшем времени:",
                    options = listOf(
                        "The phoenix sang a healing melody.",
                        "He finded a silver key under the stairs.",
                        "They walked across the frozen lake.",
                        "We didn't see the ghost in the hall."
                    ),
                    correctIndex = 1,
                    explanation = "Глагол «find» неправильный: его форма Past Simple — «found», а не «finded»."
                ),
                QuizQuestion(
                    id = "q2_4",
                    type = QuestionType.ARTICLE_PREPOSITION,
                    houseSpeaker = House.CRIMSON_LIONS,
                    scenario = "После напряжённого матча по Квиддичу:",
                    prompt = "Our seeker caught ______ Golden Snitch ______ the final seconds!",
                    options = listOf("a / on", "the / in", "an / at", "the / on"),
                    correctIndex = 1,
                    explanation = "Снитч в матче конкретный и единственный → «the Golden Snitch»; в последние секунды → «in the final seconds»."
                )
            )
        ),

        GrammarQuiz(
            id = "quiz_modals_articles",
            lectureId = "modals",
            title = "Испытание 3: Кодекс замка (Modals & Articles)",
            houseAffinity = House.EMERALD_SERPENTS,
            pointsPerQuestion = 20,
            questions = listOf(
                QuizQuestion(
                    id = "q3_1",
                    type = QuestionType.VERB_FORM,
                    houseSpeaker = House.EMERALD_SERPENTS,
                    scenario = "Наставление старосты первокурсникам:",
                    prompt = "You ______ reveal the dungeon password to students from other houses.",
                    options = listOf("must", "mustn't", "can to", "should to"),
                    correctIndex = 1,
                    explanation = "Строгий запрет выражается через «mustn't» (нельзя / запрещено)."
                ),
                QuizQuestion(
                    id = "q3_2",
                    type = QuestionType.ARTICLE_PREPOSITION,
                    houseSpeaker = House.SAPPHIRE_EAGLES,
                    scenario = "В тихом читальном зале библиотеки:",
                    prompt = "She borrowed ______ old book about dragons and placed it ______ her satchel.",
                    options = listOf("a / on", "an / inside", "the / at", "an / at"),
                    correctIndex = 1,
                    explanation = "Перед гласным звуком «old» ставится неопределённый артикль «an», а «внутрь сумки» — «inside»."
                ),
                QuizQuestion(
                    id = "q3_3",
                    type = QuestionType.FIND_MISTAKE,
                    houseSpeaker = House.EMERALD_SERPENTS,
                    scenario = "Проверьте формулировку магического контракта:",
                    prompt = "Какое предложение написано НЕВЕРНО?",
                    options = listOf(
                        "You should practice every evening.",
                        "A wizard can cast charms with focus.",
                        "Students must to wear robes in class.",
                        "May I borrow your quill for a moment?"
                    ),
                    correctIndex = 2,
                    explanation = "После модального глагола «must» частица «to» не ставится: «Students must wear robes»."
                ),
                QuizQuestion(
                    id = "q3_4",
                    type = QuestionType.ARTICLE_PREPOSITION,
                    houseSpeaker = House.AMBER_BADGERS,
                    scenario = "На пути к платформе 9¾:",
                    prompt = "Wait for me ______ Platform 9¾ ______ Sunday morning!",
                    options = listOf("in / in", "at / on", "on / at", "at / in"),
                    correctIndex = 1,
                    explanation = "Точка отправления — «at Platform 9¾», день недели — «on Sunday morning»."
                )
            )
        ),

        GrammarQuiz(
            id = "quiz_conditionals",
            lectureId = "conditionals",
            title = "Испытание 4: Магия пророчеств (Conditionals)",
            houseAffinity = House.SAPPHIRE_EAGLES,
            pointsPerQuestion = 25,
            questions = listOf(
                QuizQuestion(
                    id = "q4_1",
                    type = QuestionType.VERB_FORM,
                    houseSpeaker = House.SAPPHIRE_EAGLES,
                    scenario = "Экзамен С.О.В. по заклинаниям:",
                    prompt = "If you wave your wand too fast, the charm ______ properly.",
                    options = listOf("won't work", "doesn't worked", "wouldn't worked", "not work"),
                    correctIndex = 0,
                    explanation = "First Conditional (реальное условие): If + Present Simple → will/won't + V1."
                ),
                QuizQuestion(
                    id = "q4_2",
                    type = QuestionType.VERB_FORM,
                    houseSpeaker = House.CRIMSON_LIONS,
                    scenario = "Разговор у камина в гостиной:",
                    prompt = "If I ______ a Firebolt broom, I would win the House Cup easily!",
                    options = listOf("have", "had", "will have", "having"),
                    correctIndex = 1,
                    explanation = "Second Conditional (воображаемая ситуация): If + Past Simple (had) → would + V1."
                ),
                QuizQuestion(
                    id = "q4_3",
                    type = QuestionType.FIND_MISTAKE,
                    houseSpeaker = House.EMERALD_SERPENTS,
                    scenario = "Найдите ошибку в условном заклинании:",
                    prompt = "Выберите неверное предложение:",
                    options = listOf(
                        "If she studies hard, she will pass the N.E.W.T.",
                        "If it will snow tomorrow, we will stay inside.",
                        "If we had a map, we would find the exit.",
                        "Unless you hurry, the gate will close."
                    ),
                    correctIndex = 1,
                    explanation = "После «If» будущее время «will» не используется! Правильно: «If it snows tomorrow, we will stay inside»."
                )
            )
        )
    )
    val quizzes: List<GrammarQuiz> = StoryRepository.chapters.mapIndexed { index, chapter ->
        GrammarQuiz(
            id = "story_quiz_${chapter.id}", lectureId = chapter.id,
            title = chapter.topic, houseAffinity = House.entries[index % House.entries.size],
            pointsPerQuestion = 10,
            questions = chapter.questions.mapIndexed { i, question ->
                val options = (question.distractors + question.answer).let { it.drop(i % 3) + it.take(i % 3) }
                QuizQuestion("${chapter.id}_$i", QuestionType.VERB_FORM,
                    House.entries[index % House.entries.size], chapter.title, question.prompt,
                    options, options.indexOf(question.answer), question.explanation)
            }
        )
    } + legacyQuizzes
}
