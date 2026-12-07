package com.example.loginapp.ui.warningsigns

import com.example.loginapp.ui.theme.AppLanguage

/**
 * Data model for the 11 student-friendly medical emergencies with plain-language
 * descriptions, searchable keywords, and warning sign checkboxes.
 */
data class MedicalEmergency(
    val id: String,
    val nameEn: String,
    val nameTl: String,
    val descriptionEn: String,
    val descriptionTl: String,
    val keywords: List<String>,
    val warningSignsEn: List<String>,
    val warningSignsTl: List<String>
) {
    fun getName(lang: AppLanguage) = if (lang == AppLanguage.TAGALOG) nameTl else nameEn
    fun getDescription(lang: AppLanguage) = if (lang == AppLanguage.TAGALOG) descriptionTl else descriptionEn
    fun getWarningSigns(lang: AppLanguage) = if (lang == AppLanguage.TAGALOG) warningSignsTl else warningSignsEn
    
    fun matchesQuery(query: String, lang: AppLanguage): Boolean {
        val q = query.lowercase()
        return getName(lang).lowercase().contains(q) ||
               getDescription(lang).lowercase().contains(q) ||
               keywords.any { it.lowercase().contains(q) } ||
               getWarningSigns(lang).any { it.lowercase().contains(q) }
    }
}

val medicalEmergencies = listOf(
    // 1. Stroke
    MedicalEmergency(
        id = "stroke",
        nameEn = "Stroke",
        nameTl = "Stroke",
        descriptionEn = "Happens when blood flow to part of the brain is blocked or a blood vessel bursts, causing brain cells to lose oxygen fast.",
        descriptionTl = "Nangyayari kapag ang daloy ng dugo sa bahagi ng utak ay naharang o pumutok ang daluyan ng dugo, na nagiging sanhi ng mabilis na pagkawala ng oxygen ng mga selula ng utak.",
        keywords = listOf("stroke", "fast", "face drooping", "slurred speech", "numb arm", "dizzy", "brain", "paralysis", "mukha", "panigas", "utak"),
        warningSignsEn = listOf(
            "Face drooping or numbness on one side (uneven smile)",
            "Sudden weakness or numbness in one arm or leg (one arm drifts down when raised)",
            "Slurred, garbled, or strange speech, or trouble understanding others",
            "Sudden blurred, double, or lost vision in one or both eyes",
            "Sudden severe dizziness, loss of balance, or trouble walking",
            "Sudden severe headache with no known cause"
        ),
        warningSignsTl = listOf(
            "Panigas o pamamanhid ng mukha sa isang gilid (hindi pantay ang ngiti)",
            "Biglang panghihina o pamamanhid sa isang braso o binti (bumababa ang braso kapag itinaas)",
            "Palutang-lutang, gulong-gulo, o kakaibang pagsasalita, o hirap na maintindihan ang iba",
            "Biglang malabo, dobleng nakikita, o pagkawala ng paningin sa isa o pareho ng mata",
            "Biglang matinding pagkahilo, pagkawala ng balanse, o hirap maglakad",
            "Biglang matinding sakit ng ulo na walang kilalang dahilan"
        )
    ),
    
    // 2. Seizure
    MedicalEmergency(
        id = "seizure",
        nameEn = "Seizure",
        nameTl = "Atake / Konbulsyon",
        descriptionEn = "A sudden burst of abnormal electrical activity in the brain that temporarily changes a person's movement, awareness, or behavior.",
        descriptionTl = "Biglang pagsabog ng abnormal na elektrikal na aktibidad sa utak na pansamantalang nagbabago sa paggalaw, kamalayan, o pag-uugali ng isang tao.",
        keywords = listOf("seizure", "convulsion", "shaking", "jerking", "staring", "aura", "epilepsy", "collapse", "atake", "konbulsyon", "panginginig", "epilepsya"),
        warningSignsEn = listOf(
            "Sudden blank staring or unresponsiveness (not answering when called)",
            "Uncontrollable jerking or shaking of the arms and legs",
            "Sudden stiffening of the body or unexpected collapse/fall",
            "Warning 'aura' before it starts (strange smell, taste, rising stomach feeling, or flashing lights)",
            "Repetitive lip-smacking, blinking, or sudden confusion afterward"
        ),
        warningSignsTl = listOf(
            "Biglang blangko na pagtitig o kawalan ng tugon (hindi sumasagot kapag tinawag)",
            "Hindi makontrol na panginginig o pagyugyog ng mga braso at binti",
            "Biglang paninigas ng katawan o hindi inaasahang pagbagsak",
            "Babala na 'aura' bago magsimula (kakaibang amoy, lasa, pagtaas ng sikmura, o kumikislap na liwanag)",
            "Paulit-ulit na pag-smack ng labi, pagkurap, o biglang pagkalito pagkatapos"
        )
    ),
    
    // 3. Heart Attack
    MedicalEmergency(
        id = "heart_attack",
        nameEn = "Heart Attack",
        nameTl = "Atake sa Puso",
        descriptionEn = "Happens when blood flow to part of the heart muscle gets blocked, starving the heart of oxygen.",
        descriptionTl = "Nangyayari kapag ang daloy ng dugo sa bahagi ng kalamnan ng puso ay naharang, na nag-uubos sa puso ng oxygen.",
        keywords = listOf("heart attack", "chest pain", "chest tightness", "chest pressure", "left arm pain", "jaw pain", "cold sweat", "atake sa puso", "sakit ng dibdib", "pawis"),
        warningSignsEn = listOf(
            "Uncomfortable pressure, squeezing, fullness, or pain in the center of the chest",
            "Pain or discomfort spreading to one or both arms, the back, neck, jaw, or stomach",
            "Shortness of breath (with or without chest discomfort)",
            "Breaking out in a cold sweat, nausea, vomiting, or sudden lightheadedness"
        ),
        warningSignsTl = listOf(
            "Hindi komportableng presyon, pag-piga, kapunuan, o sakit sa gitna ng dibdib",
            "Sakit o hindi pagginhawa na kumakalat sa isa o pareho ng braso, likod, leeg, panga, o tiyan",
            "Hirap huminga (may o walang hindi pagginhawa sa dibdib)",
            "Pagpapawis na malamig, pagduduwal, pagsusuka, o biglang pagkahilo"
        )
    ),
    
    // 4. Anaphylaxis
    MedicalEmergency(
        id = "anaphylaxis",
        nameEn = "Anaphylaxis (Severe Allergic Reaction)",
        nameTl = "Anaphylaxis (Matinding Reaksyong Alerhiya)",
        descriptionEn = "A fast, life-threatening whole-body allergic reaction (often from food, insect stings, or medicine) that can swell and close the airway.",
        descriptionTl = "Mabilis, nakabubuhay na peligrosong buong-katawan na reaksyong alerhiya (madalas mula sa pagkain, kagat ng insekto, o gamot) na maaaring manas at magsara ng daanan ng hangin.",
        keywords = listOf("anaphylaxis", "severe allergy", "allergic reaction", "swollen throat", "swollen lips", "hives", "wheezing", "peanuts", "matinding alerhiya", "manas", "pantal"),
        warningSignsEn = listOf(
            "Swelling of the lips, tongue, face, or throat",
            "Trouble breathing, wheezing, noisy breathing, or tight throat",
            "Skin hives, widespread itching, or flushed/very pale skin",
            "Sudden dizziness, lightheadedness, weak fast pulse, or fainting",
            "Sudden nausea, vomiting, or stomach cramps right after eating or a sting"
        ),
        warningSignsTl = listOf(
            "Pamamaga ng mga labi, dila, mukha, o lalamunan",
            "Hirap huminga, pag-wheeze, maingay na paghinga, o masikip na lalamunan",
            "Pantal sa balat, malawakang pangangati, o namumula/napakahapong balat",
            "Biglang pagkahilo, hilo sa ulo, mahinang mabilis na pulso, o pagkahimatay",
            "Biglang pagduduwal, pagsusuka, o pulikat sa tiyan pagkatapos kumain o makagat"
        )
    ),
    
    // 5. Sepsis
    MedicalEmergency(
        id = "sepsis",
        nameEn = "Sepsis",
        nameTl = "Sepsis",
        descriptionEn = "The body's extreme, life-threatening overreaction to an infection that can quickly damage vital organs if not treated fast.",
        descriptionTl = "Ang matinding, nakabubuhay na peligrosong sobrang reaksyon ng katawan sa impeksyon na maaaring mabilis na masira ang mahahalagang organo kung hindi agad gamutin.",
        keywords = listOf("sepsis", "severe infection", "high fever", "shivering", "confusion", "fast breathing", "clammy skin", "wound infection", "matinding impeksyon", "mataas na lagnat", "ginaw"),
        warningSignsEn = listOf(
            "High fever, shivering, or feeling unusually cold",
            "Sudden confusion, slurred speech, or extreme sleepiness (hard to wake up)",
            "Very fast breathing or feeling severely short of breath",
            "Fast heartbeat and clammy, sweaty, or discolored/blotchy skin",
            "Extreme pain or feeling 'the worst I have ever felt' alongside a recent infection or wound"
        ),
        warningSignsTl = listOf(
            "Mataas na lagnat, panginginig, o nararamdamang hindi pangkaraniwang lamig",
            "Biglang pagkalito, pag-slur ng pagsasalita, o labis na antok (mahirap gisingin)",
            "Napakabilis na paghinga o nararamdamang labis na hirap huminga",
            "Mabilis na tibok ng puso at malagkit, pawisan, o kulay-abo/batik-batik na balat",
            "Matinding sakit o nararamdaman na 'pinakamasama na naramdaman ko' kasama ng kamakailang impeksyon o sugat"
        )
    ),
    
    // 6. Diabetic Ketoacidosis (DKA)
    MedicalEmergency(
        id = "dka",
        nameEn = "Diabetic Ketoacidosis (DKA)",
        nameTl = "Diabetic Ketoacidosis (DKA)",
        descriptionEn = "A dangerous buildup of acids (ketones) in the blood when the body does not have enough insulin to use sugar for energy.",
        descriptionTl = "Mapanganib na pag-ipon ng mga acid (ketones) sa dugo kapag ang katawan ay walang sapat na insulin para gumamit ng asukal para sa enerhiya.",
        keywords = listOf("dka", "diabetic ketoacidosis", "diabetes", "high blood sugar", "fruity breath", "extreme thirst", "frequent urination", "diyabetis", "mataas na asukal", "prutas na hininga"),
        warningSignsEn = listOf(
            "Extreme thirst and needing to urinate very often",
            "Nausea, vomiting, or strong stomach/belly pain",
            "Sweet or fruity-smelling breath",
            "Deep, fast, labored breathing",
            "High blood sugar reading, extreme weakness, or confusion"
        ),
        warningSignsTl = listOf(
            "Labis na uhaw at kailangang umihi nang napakadalas",
            "Pagduduwal, pagsusuka, o malakas na sakit sa tiyan",
            "Matamis o prutas na amoy ng hininga",
            "Malalim, mabilis, mahirap na paghinga",
            "Mataas na pagbasa ng asukal sa dugo, labis na panghihina, o pagkalito"
        )
    ),
    
    // 7. Severe Hypoglycemia
    MedicalEmergency(
        id = "hypoglycemia",
        nameEn = "Severe Hypoglycemia (Dangerously Low Blood Sugar)",
        nameTl = "Matinding Hypoglycemia (Napakababang Asukal sa Dugo)",
        descriptionEn = "Happens when blood sugar drops too low for the brain and body to function safely, even in people who do not realize they missed a meal.",
        descriptionTl = "Nangyayari kapag ang asukal sa dugo ay bumaba nang sobra para sa utak at katawan na gumana nang ligtas, kahit sa mga taong hindi nakakaalam na napalampas ang pagkain.",
        keywords = listOf("hypoglycemia", "low blood sugar", "shaking", "trembling", "sweating", "dizzy", "hungry", "fainting", "diabetes", "mababang asukal", "panginginig", "pawis"),
        warningSignsEn = listOf(
            "Sudden shakiness, trembling hands, or cold sweating",
            "Fast or pounding heartbeat, dizziness, or sudden extreme hunger",
            "Sudden irritability, anxiety, confusion, or trouble focusing",
            "Blurred vision, slurred speech, or clumsy movements",
            "Passing out, unresponsiveness, or seizure"
        ),
        warningSignsTl = listOf(
            "Biglang panginginig, nanginginig na kamay, o malamig na pagpapawis",
            "Mabilis o malakas na tibok ng puso, pagkahilo, o biglang labis na gutom",
            "Biglang pagkairita, pagkabalisa, pagkalito, o hirap mag-focus",
            "Malabong paningin, pag-slur ng pagsasalita, o mabagal na paggalaw",
            "Pagkawala ng malay, kawalan ng tugon, o atake"
        )
    ),
    
    // 8. Subarachnoid Hemorrhage (SAH)
    MedicalEmergency(
        id = "sah",
        nameEn = "Subarachnoid Hemorrhage (SAH)",
        nameTl = "Subarachnoid Hemorrhage (SAH)",
        descriptionEn = "Sudden bleeding in the space surrounding the brain (often from a burst weak spot in a blood vessel), causing intense pressure.",
        descriptionTl = "Biglang pagdurugo sa espasyo na nakapalibot sa utak (madalas mula sa pumutok na mahinang bahagi ng daluyan ng dugo), na nagiging sanhi ng matinding presyon.",
        keywords = listOf("subarachnoid hemorrhage", "sah", "brain bleed", "thunderclap headache", "worst headache", "stiff neck", "light sensitivity", "pagdurugo sa utak", "matinding sakit ng ulo", "matigas na leeg"),
        warningSignsEn = listOf(
            "Sudden 'thunderclap' headache — the worst headache of your life peaking within seconds",
            "Stiff neck or pain in the neck and shoulders",
            "Sudden nausea and forceful vomiting",
            "Strong sensitivity to bright light, blurred vision, or double vision",
            "Sudden drowsiness, confusion, or loss of consciousness"
        ),
        warningSignsTl = listOf(
            "Biglang 'thunderclap' na sakit ng ulo — ang pinakamasakit na sakit ng ulo sa iyong buhay na umabot sa rurok sa loob ng ilang segundo",
            "Matigas na leeg o sakit sa leeg at balikat",
            "Biglang pagduduwal at malakas na pagsusuka",
            "Malakas na sensitivity sa maliwanag na liwanag, malabong paningin, o doble ang paningin",
            "Biglang pagkaantok, pagkalito, o pagkawala ng malay"
        )
    ),
    
    // 9. Cardiac Arrest
    MedicalEmergency(
        id = "cardiac_arrest",
        nameEn = "Cardiac Arrest",
        nameTl = "Cardiac Arrest",
        descriptionEn = "The heart suddenly stops beating and stops pumping blood to the brain and lungs—every second counts.",
        descriptionTl = "Ang puso ay biglang tumitigil sa pagtibok at tumitigil sa pag-bomba ng dugo sa utak at baga—bawat segundo ay mahalaga.",
        keywords = listOf("cardiac arrest", "heart stopped", "no pulse", "not breathing", "gasping", "collapse", "unresponsive", "cpr", "walang tibok", "hindi humihinga", "bumagsak"),
        warningSignsEn = listOf(
            "Person suddenly collapses and drops to the ground",
            "Completely unresponsive when tapped firmly on the shoulder or shouted at",
            "Not breathing normally (no chest rise, or only weak gasping)",
            "No detectable pulse"
        ),
        warningSignsTl = listOf(
            "Biglang bumagsak ang tao at nahulog sa sahig",
            "Ganap na walang tugon kapag tinapik nang malakas sa balikat o sinigawan",
            "Hindi humihinga nang normal (walang pagtaas ng dibdib, o mahinang paghingalo lamang)",
            "Walang nararamdamang pulso"
        )
    ),
    
    // 10. Pulmonary Embolism (PE)
    MedicalEmergency(
        id = "pe",
        nameEn = "Pulmonary Embolism (PE)",
        nameTl = "Pulmonary Embolism (PE)",
        descriptionEn = "A blood clot (often starting in a leg) that travels to the lungs and blocks blood flow and oxygen.",
        descriptionTl = "Isang blood clot (madalas nagsisimula sa binti) na naglalakbay sa baga at humaharang sa daloy ng dugo at oxygen.",
        keywords = listOf("pulmonary embolism", "pe", "blood clot", "lung clot", "sharp chest pain", "shortness of breath", "coughing blood", "leg swelling", "blood clot sa baga", "sakit ng dibdib", "ubo ng dugo"),
        warningSignsEn = listOf(
            "Sudden, unexplained shortness of breath that gets worse with activity",
            "Sharp chest pain that hurts more when breathing deeply, coughing, or bending",
            "Coughing up blood or pink, foamy spit",
            "Rapid heartbeat, lightheadedness, dizziness, or fainting",
            "Swelling, redness, warmth, or pain in one leg (especially the calf or thigh)"
        ),
        warningSignsTl = listOf(
            "Biglang, hindi maipaliwanag na hirap huminga na lumalala sa aktibidad",
            "Matalim na sakit sa dibdib na lalong sumasakit kapag humihinga nang malalim, umuubo, o yumuyuko",
            "Pag-ubo ng dugo o pink, buhaghag na laway",
            "Mabilis na tibok ng puso, pagkahilo, hilo, o pagkahimatay",
            "Pamamaga, pamumula, init, o sakit sa isang binti (lalo na sa binti o hita)"
        )
    ),
    
    // 11. Aortic Dissection
    MedicalEmergency(
        id = "aortic_dissection",
        nameEn = "Aortic Dissection",
        nameTl = "Aortic Dissection",
        descriptionEn = "A life-threatening tear in the inner wall of the aorta (the main large artery carrying blood out of the heart).",
        descriptionTl = "Nakabubuhay na peligrosong punit sa panloob na pader ng aorta (ang pangunahing malaking arterya na nagdadala ng dugo mula sa puso).",
        keywords = listOf("aortic dissection", "tearing chest pain", "ripping back pain", "artery tear", "weak pulse", "fainting", "punit sa arterya", "masakit na dibdib", "mahina na pulso"),
        warningSignsEn = listOf(
            "Sudden, severe tearing or ripping pain in the chest or upper back",
            "Pain shooting rapidly down the neck, back, or stomach",
            "Sudden shortness of breath, dizziness, or fainting",
            "Much weaker pulse or noticeable weakness in one arm compared to the other",
            "Stroke-like signs (trouble speaking, vision loss, or weakness on one side)"
        ),
        warningSignsTl = listOf(
            "Biglang, matinding punit o pag-rip na sakit sa dibdib o itaas na likod",
            "Sakit na mabilis na tumatakbo pababa sa leeg, likod, o tiyan",
            "Biglang hirap huminga, pagkahilo, o pagkahimatay",
            "Mas mahinang pulso o kapansin-pansing kahinaan sa isang braso kumpara sa isa",
            "Stroke-like na tanda (hirap magsalita, pagkawala ng paningin, o kahinaan sa isang gilid)"
        )
    )
)
