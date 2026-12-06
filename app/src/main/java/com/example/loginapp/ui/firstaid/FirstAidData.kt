package com.example.loginapp.ui.firstaid

import com.example.loginapp.ui.theme.AppLanguage

/** Bilingual first-aid module with English and Tagalog content. */
data class FirstAidModule(
    val id:         String,
    val titleEn:    String,
    val titleTl:    String,
    val icon:       String,
    val severityEn: String,
    val severityTl: String,
    val doStepsEn:  List<String>,
    val doStepsTl:  List<String>,
    val avoidStepsEn: List<String>,
    val avoidStepsTl: List<String>,
    val symptomsEn: List<String>,
    val symptomsTl: List<String>
)

val firstAidModules: List<FirstAidModule> = listOf(
    FirstAidModule(
        id       = "bleeding",
        titleEn  = "Severe Bleeding",
        titleTl  = "Matinding Pagdurugo",
        icon     = "??",
        severityEn = "Critical",
        severityTl = "Kritikal",
        symptomsEn = listOf("bleeding", "blood", "cut", "wound"),
        symptomsTl = listOf("pagdurugo", "dugo", "sugat", "hiwa"),
        doStepsEn  = listOf(
            "Apply firm, direct pressure with a clean cloth or bandage.",
            "Keep pressure constant — do not lift to check for 5–10 minutes.",
            "Elevate the injured area above heart level if possible.",
            "Call 911 if bleeding does not slow after 10 minutes."
        ),
        doStepsTl = listOf(
            "Mag-apply ng matatag at direktang presyon gamit ang malinis na tela o benda.",
            "Panatilihing tuloy-tuloy ang presyon — huwag buhatin upang suriin sa loob ng 5–10 minuto.",
            "Itaas ang nasaktan na bahagi sa itaas ng antas ng puso kung posible.",
            "Tumawag sa 911 kung hindi humina ang pagdurugo pagkatapos ng 10 minuto."
        ),
        avoidStepsEn = listOf(
            "Do not remove an embedded object — stabilise it in place.",
            "Do not apply a tourniquet unless you are trained to do so.",
            "Do not use dirty materials directly on the wound."
        ),
        avoidStepsTl = listOf(
            "Huwag alisin ang nakabaon na bagay — panatilihin ito sa lugar.",
            "Huwag mag-lagay ng tourniquet maliban kung ikaw ay sinanay.",
            "Huwag gumamit ng maruming materyales direkta sa sugat."
        )
    ),
    FirstAidModule(
        id       = "choking",
        titleEn  = "Choking",
        titleTl  = "Nabulunan",
        icon     = "?????",
        severityEn = "Critical",
        severityTl = "Kritikal",
        symptomsEn = listOf("choking", "can't breathe", "airway"),
        symptomsTl = listOf("nabulunan", "hindi makahinga", "daanan ng hangin"),
        doStepsEn  = listOf(
            "Ask: 'Are you choking?' If they cannot speak, act immediately.",
            "Perform 5 back blows between the shoulder blades.",
            "Perform 5 abdominal thrusts (Heimlich manoeuvre).",
            "Alternate back blows and thrusts until the object dislodges or help arrives."
        ),
        doStepsTl = listOf(
            "Tanungin: 'Nabulunan ka ba?' Kung hindi sila makasalita, kumilos agad.",
            "Gumawa ng 5 palakpak sa likod sa pagitan ng mga balikat.",
            "Gumawa ng 5 tulak sa tiyan (Heimlich maneuver).",
            "Palitan ang palakpak sa likod at tulak hanggang matanggal ang bagay o dumating ang tulong."
        ),
        avoidStepsEn = listOf(
            "Do not perform blind finger sweeps into the mouth.",
            "Do not slap on the back if the person can still cough forcefully."
        ),
        avoidStepsTl = listOf(
            "Huwag gumawa ng bulag na pagsasalang ng daliri sa bibig.",
            "Huwag sampalin sa likod kung ang tao ay malakas pa ring umubo."
        )
    ),
    FirstAidModule(
        id       = "burns",
        titleEn  = "Minor Burns",
        titleTl  = "Mababang Paso",
        icon     = "??",
        severityEn = "Moderate",
        severityTl = "Katamtaman",
        symptomsEn = listOf("burn", "fire", "heat", "scald"),
        symptomsTl = listOf("paso", "apoy", "init", "nasunog"),
        doStepsEn  = listOf(
            "Cool the burn under cool (not cold) running water for 10–20 minutes.",
            "Remove jewellery near the burn.",
            "Cover loosely with a sterile dressing or clean plastic wrap.",
            "Seek medical care for burns larger than your palm or on the face, hands, or genitals."
        ),
        doStepsTl = listOf(
            "Palamigan ang paso sa ilalim ng malamig (hindi malamig na sobra) na umaagos na tubig sa loob ng 10–20 minuto.",
            "Alisin ang alahas malapit sa paso.",
            "Takpan nang maluwag gamit ang steril na benda o malinis na plastic wrap.",
            "Humingi ng medikal na pag-aalaga para sa mga paso na mas malaki sa iyong palad o nasa mukha, kamay, o ari."
        ),
        avoidStepsEn = listOf(
            "Do not use ice, butter, or toothpaste.",
            "Do not break blisters.",
            "Do not remove clothing stuck to burned skin."
        ),
        avoidStepsTl = listOf(
            "Huwag gumamit ng yelo, mantikilya, o toothpaste.",
            "Huwag basagin ang mga paltos.",
            "Huwag alisin ang damit na nakadikit sa nasunog na balat."
        )
    ),
    FirstAidModule(
        id       = "fracture",
        titleEn  = "Fracture / Broken Bone",
        titleTl  = "Bali / Nabasag na Buto",
        icon     = "??",
        severityEn = "Urgent",
        severityTl = "Agarang",
        symptomsEn = listOf("fracture", "broken bone", "bone", "deformity"),
        symptomsTl = listOf("bali", "basag na buto", "buto", "depormasyon"),
        doStepsEn  = listOf(
            "Immobilise the injured area in the position found.",
            "Improvise a splint using rigid items (rolled newspaper, sticks) padded with cloth.",
            "Apply ice wrapped in a cloth to reduce swelling.",
            "Call 911 if the bone is visibly broken through skin or the person cannot bear weight."
        ),
        doStepsTl = listOf(
            "I-immobilize ang nasaktan na bahagi sa posisyong natagpuan.",
            "Gumawa ng splint gamit ang mga matigas na bagay (nakarolyo na dyaryo, patpat) na may padding na tela.",
            "Mag-apply ng yelo na nakabalot sa tela upang mabawasan ang pamamaga.",
            "Tumawag sa 911 kung ang buto ay halata na tumagos sa balat o hindi makabigat ang tao."
        ),
        avoidStepsEn = listOf(
            "Do not try to straighten a deformed limb.",
            "Do not move the person if a spine or neck injury is suspected."
        ),
        avoidStepsTl = listOf(
            "Huwag subukang ituwid ang deformed na bahagi ng katawan.",
            "Huwag iusog ang tao kung may pinaghihinalaan na pinsala sa gulugod o leeg."
        )
    ),
    FirstAidModule(
        id       = "fainting",
        titleEn  = "Fainting",
        titleTl  = "Pagkahimatay",
        icon     = "??",
        severityEn = "Urgent",
        severityTl = "Agarang",
        symptomsEn = listOf("faint", "unconscious", "passed out", "dizzy collapsed"),
        symptomsTl = listOf("hinimatay", "walang malay", "bumagsak", "nahihilo"),
        doStepsEn  = listOf(
            "Lower the person to the ground on their back.",
            "Raise their legs 30 cm (12 inches) above heart level.",
            "Loosen tight clothing around the neck and chest.",
            "If not breathing normally, begin CPR and call 911."
        ),
        doStepsTl = listOf(
            "Ibaba ang tao sa lupa nang nakahiga sa likod.",
            "Itaas ang kanilang mga binti ng 30 cm (12 pulgada) sa itaas ng antas ng puso.",
            "Kaluwagan ang masikip na damit sa paligid ng leeg at dibdib.",
            "Kung hindi normal ang paghinga, magsimula ng CPR at tumawag sa 911."
        ),
        avoidStepsEn = listOf(
            "Do not give anything by mouth until fully conscious.",
            "Do not leave them alone until they recover completely."
        ),
        avoidStepsTl = listOf(
            "Huwag magbigay ng anuman sa bibig hanggang ganap na nakabawi.",
            "Huwag iwanan sila mag-isa hanggang sila ay ganap na gumaling."
        )
    ),
    FirstAidModule(
        id       = "seizure",
        titleEn  = "Seizures",
        titleTl  = "Atake",
        icon     = "?",
        severityEn = "Critical",
        severityTl = "Kritikal",
        symptomsEn = listOf("seizure", "convulsion", "fit", "shaking"),
        symptomsTl = listOf("atake", "konbulsyon", "kunot", "panginginig"),
        doStepsEn  = listOf(
            "Clear hard or sharp objects away from the area.",
            "Cushion their head with something soft.",
            "Time the seizure — call 911 if it lasts more than 5 minutes.",
            "After the seizure, place in recovery position (on their side)."
        ),
        doStepsTl = listOf(
            "Alisin ang matigas o matalas na bagay mula sa lugar.",
            "Pundohin ang kanilang ulo gamit ang malambot na bagay.",
            "I-time ang atake — tumawag sa 911 kung tumagal nang higit sa 5 minuto.",
            "Pagkatapos ng atake, ilagay sa recovery position (sa kanilang tagiliran)."
        ),
        avoidStepsEn = listOf(
            "Do not hold the person down or restrain movement.",
            "Do not put anything in their mouth."
        ),
        avoidStepsTl = listOf(
            "Huwag hawakan ang tao o hadlangan ang paggalaw.",
            "Huwag maglagay ng anuman sa kanilang bibig."
        )
    ),
    FirstAidModule(
        id       = "allergic",
        titleEn  = "Severe Allergic Reaction",
        titleTl  = "Matinding Reaksiyong Alerdyi",
        icon     = "??",
        severityEn = "Critical",
        severityTl = "Kritikal",
        symptomsEn = listOf("allergy", "anaphylaxis", "rash", "hives", "swelling throat"),
        symptomsTl = listOf("alerdyi", "anafilaksis", "pantal", "hives", "namamagang lalamunan"),
        doStepsEn  = listOf(
            "Call 911 immediately if breathing is difficult or the throat is swelling.",
            "If the person has an epinephrine auto-injector (EpiPen), help them use it.",
            "Have them sit upright if breathing is difficult, lie down if dizzy.",
            "Be ready to perform CPR if they lose consciousness."
        ),
        doStepsTl = listOf(
            "Tumawag agad sa 911 kung mahirap huminga o namamaga ang lalamunan.",
            "Kung ang tao ay may epinephrine auto-injector (EpiPen), tulungan silang gamitin ito.",
            "Paupuin sila ng tuwid kung mahirap huminga, ihiga kung nahihilo.",
            "Maging handa na gumawa ng CPR kung mawalan sila ng malay."
        ),
        avoidStepsEn = listOf(
            "Do not give antihistamines as the primary treatment for anaphylaxis.",
            "Do not leave the person unattended."
        ),
        avoidStepsTl = listOf(
            "Huwag magbigay ng antihistamines bilang pangunahing gamot para sa anafilaksis.",
            "Huwag iwanan ang tao nang walang bantay."
        )
    ),
    FirstAidModule(
        id       = "heatstroke",
        titleEn  = "Heatstroke",
        titleTl  = "Stroke sa Init",
        icon     = "??",
        severityEn = "Critical",
        severityTl = "Kritikal",
        symptomsEn = listOf("heat stroke", "overheating", "hot dry skin", "heat"),
        symptomsTl = listOf("stroke sa init", "sobrang init", "mainit at tuyong balat", "init"),
        doStepsEn  = listOf(
            "Move the person to a cool, shaded area immediately.",
            "Remove excess clothing and apply cool wet cloths to skin.",
            "Fan the person or use an air conditioner.",
            "Call 911 — heat stroke is life-threatening."
        ),
        doStepsTl = listOf(
            "Ilipat agad ang tao sa malamig at nililiman na lugar.",
            "Alisin ang sobrang damit at mag-apply ng malamig na basang tela sa balat.",
            "Paypayan ang tao o gumamit ng air conditioner.",
            "Tumawag sa 911 — ang stroke sa init ay nakamamatay."
        ),
        avoidStepsEn = listOf(
            "Do not give fluids if the person is unconscious or vomiting.",
            "Do not apply ice directly to the skin."
        ),
        avoidStepsTl = listOf(
            "Huwag magbigay ng likido kung ang tao ay walang malay o nagsusuka.",
            "Huwag mag-apply ng yelo direkta sa balat."
        )
    ),
    FirstAidModule(
        id       = "nosebleed",
        titleEn  = "Nosebleed",
        titleTl  = "Pagdugo ng Ilong",
        icon     = "??",
        severityEn = "Moderate",
        severityTl = "Katamtaman",
        symptomsEn = listOf("nosebleed", "bloody nose", "nose bleeding"),
        symptomsTl = listOf("pagdugo ng ilong", "duguan na ilong", "ilong na dumudugo"),
        doStepsEn  = listOf(
            "Have the person sit and lean forward slightly.",
            "Pinch the soft part of the nose for 10 minutes.",
            "Apply a cold compress to the bridge of the nose.",
            "If bleeding continues after 20 minutes, seek medical attention."
        ),
        doStepsTl = listOf(
            "Paupuin at bahagyang itungo pasulong ang tao.",
            "Pisilin ang malambot na bahagi ng ilong sa loob ng 10 minuto.",
            "Mag-apply ng malamig na compress sa tulay ng ilong.",
            "Kung patuloy ang pagdugo pagkatapos ng 20 minuto, humingi ng medikal na atensyon."
        ),
        avoidStepsEn = listOf(
            "Do not tilt the head back — this causes blood to flow down the throat.",
            "Do not pack the nose with tissue or cotton unless instructed by medical personnel."
        ),
        avoidStepsTl = listOf(
            "Huwag itungo ang ulo palikod — ito ay nagiging sanhi ng daloy ng dugo sa lalamunan.",
            "Huwag punuin ang ilong ng tissue o bulak maliban kung iniutos ng medikal na tauhan."
        )
    ),
    FirstAidModule(
        id       = "diabetic",
        titleEn  = "Low Blood Sugar (Hypoglycemia)",
        titleTl  = "Mababang Asukal sa Dugo (Hypoglycemia)",
        icon     = "??",
        severityEn = "Urgent",
        severityTl = "Agarang",
        symptomsEn = listOf("diabetic", "low blood sugar", "shaking", "confusion", "diabetes"),
        symptomsTl = listOf("diyabetik", "mababang asukal sa dugo", "nanginginig", "nalilito", "diyabetes"),
        doStepsEn  = listOf(
            "Give 15–20 grams of fast-acting carbohydrates (glucose tablets, fruit juice, or candy).",
            "Have the person sit or lie down.",
            "Recheck blood sugar after 15 minutes.",
            "Call 911 if the person loses consciousness or cannot swallow."
        ),
        doStepsTl = listOf(
            "Magbigay ng 15–20 gramo ng mabilis na carbohydrates (glucose tablets, katas ng prutas, o kendi).",
            "Paupuin o ihiga ang tao.",
            "Suriin muli ang asukal sa dugo pagkatapos ng 15 minuto.",
            "Tumawag sa 911 kung mawalan ng malay ang tao o hindi makalunok."
        ),
        avoidStepsEn = listOf(
            "Do not give insulin — this will lower blood sugar further.",
            "Do not give food or drink if the person is unconscious."
        ),
        avoidStepsTl = listOf(
            "Huwag magbigay ng insulin — ito ay magpapababa pa ng asukal sa dugo.",
            "Huwag magbigay ng pagkain o inumin kung walang malay ang tao."
        )
    )
)

// Backward-compatible properties (use English as default)
val FirstAidModule.title: String get() = titleEn
val FirstAidModule.severity: String get() = severityEn
val FirstAidModule.doSteps: List<String> get() = doStepsEn
val FirstAidModule.avoidSteps: List<String> get() = avoidStepsEn
val FirstAidModule.symptoms: List<String> get() = symptomsEn

// Language-aware accessors
fun FirstAidModule.getTitle(lang: AppLanguage) = if (lang == AppLanguage.TAGALOG) titleTl else titleEn
fun FirstAidModule.getSeverity(lang: AppLanguage) = if (lang == AppLanguage.TAGALOG) severityTl else severityEn
fun FirstAidModule.getDoSteps(lang: AppLanguage) = if (lang == AppLanguage.TAGALOG) doStepsTl else doStepsEn
fun FirstAidModule.getAvoidSteps(lang: AppLanguage) = if (lang == AppLanguage.TAGALOG) avoidStepsTl else avoidStepsEn
fun FirstAidModule.getSymptoms(lang: AppLanguage) = if (lang == AppLanguage.TAGALOG) symptomsTl else symptomsEn

fun searchModules(query: String, lang: AppLanguage): List<FirstAidModule> {
    val q = query.trim().lowercase()
    if (q.isBlank()) return firstAidModules
    return firstAidModules.filter { m ->
        m.getTitle(lang).lowercase().contains(q) || 
        m.getSymptoms(lang).any { it.lowercase().contains(q) }
    }
}



