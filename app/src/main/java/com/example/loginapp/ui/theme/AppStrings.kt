package com.example.loginapp.ui.theme

import androidx.compose.runtime.compositionLocalOf

// ── Language enum ─────────────────────────────────────────────────────────────

enum class AppLanguage { ENGLISH, TAGALOG }

val LocalAppLanguage = compositionLocalOf { AppLanguage.ENGLISH }

// ── Helper: pick the right string based on current language ──────────────────

@Suppress("NOTHING_TO_INLINE")
inline fun str(en: String, tl: String, lang: AppLanguage): String =
    if (lang == AppLanguage.TAGALOG) tl else en

// ── All app strings ───────────────────────────────────────────────────────────

object S {

    // ── Bottom nav labels ─────────────────────────────────────────────────────
    fun navHome(l: AppLanguage)      = str("Home",        "Tahanan",        l)
    fun navFirstAid(l: AppLanguage)  = str("First Aid",   "Unang Lunas",    l)
    fun navHospitals(l: AppLanguage) = str("Hospitals",   "Ospital",        l)
    fun navDial(l: AppLanguage)      = str("Dial",        "Tumawag",        l)
    fun navLookup(l: AppLanguage)    = str("Look-up",     "Hanapin",        l)
    fun navProfile(l: AppLanguage)   = str("Profile",     "Profil",         l)

    // ── Home screen ───────────────────────────────────────────────────────────
    fun homeTitle(l: AppLanguage)         = str("MedKit",           "MedKit",             l)
    fun homeGreeting(l: AppLanguage, n: String) = str("Hello, $n",  "Kamusta, $n",        l)
    fun homeSubtitle(l: AppLanguage)      = str(
        "STI College Global City · stay ready, help is one tap away.",
        "STI College Global City · maging handa, ang tulong ay isang pindutin lamang.",  l)
    fun homeCheckSymptoms(l: AppLanguage) = str("Check for\nStroke",   "Suriin ang\nStroke", l)
    fun homeQuickAccess(l: AppLanguage)   = str("QUICK ACCESS",     "MABILIS NA ACCESS",   l)
    fun homeFirstAidTile(l: AppLanguage)  = str("First-Aid\nGuides","Gabay sa\nUnang Lunas", l)
    fun homeHospitalsTile(l: AppLanguage) = str("Hospitals",        "Ospital",             l)
    fun homeLookupTile(l: AppLanguage)    = str("Emergency\nLook-up","Emergency\nHanapin",  l)
    fun homeDialTile(l: AppLanguage)      = str("Speed-\nDial",     "Mabilis\nTumawag",    l)
    fun homeNearbyTitle(l: AppLanguage)   = str("Nearest health facilities", "Pinakamalapit na pasilidad ng kalusugan", l)
    fun homeViewAll(l: AppLanguage)       = str("View all facilities","Tingnan lahat ng pasilidad", l)
    fun homeSearchPlaceholder(l: AppLanguage) = str("Search guides, hospitals, settings…","Hanapin ang gabay, ospital, settings…", l)
    fun homeDisclaimer(l: AppLanguage)    = str(
        "MedKit guidance is preliminary first aid only. It does not replace professional medical care. Call 911 for a life-threatening emergency.",
        "Ang gabay ng MedKit ay paunang lunas lamang. Hindi ito pumapalit sa propesyonal na pag-aalaga ng kalusugan. Tumawag ng 911 para sa emergency.", l)

    // ── First Aid list ────────────────────────────────────────────────────────
    fun faTitle(l: AppLanguage)        = str("First-aid guide", "Gabay sa Unang Lunas", l)
    fun faSearchPlaceholder(l: AppLanguage) = str("Search guides…", "Hanapin ang gabay…", l)
    fun faFilterAll(l: AppLanguage)    = str("All",        "Lahat",   l)
    fun faFilterCritical(l: AppLanguage) = str("Critical", "Kritikal", l)
    fun faFilterUrgent(l: AppLanguage) = str("Urgent",     "Madalian", l)
    fun faFilterModerate(l: AppLanguage) = str("Moderate", "Katamtaman", l)
    fun faStepsLabel(l: AppLanguage, n: Int) = str("$n steps · read aloud", "$n hakbang · basahin nang malakas", l)
    fun faDisclaimer(l: AppLanguage)   = str(
        "All modules are preliminary first-aid guidance only and never replace professional medical care.",
        "Ang lahat ng modyul ay paunang gabay sa unang lunas lamang at hindi pumapalit sa propesyonal na pag-aalaga ng kalusugan.", l)

    // ── First Aid module screen ────────────────────────────────────────────────
    fun faModuleTitle(l: AppLanguage)  = str("First-aid module", "Modyul ng Unang Lunas", l)
    fun faStepOf(l: AppLanguage, cur: Int, total: Int) = str("STEP $cur OF $total", "HAKBANG $cur NG $total", l)
    fun faWhatToDo(l: AppLanguage)     = str("What to do",   "Ano ang gagawin", l)
    fun faAvoid(l: AppLanguage)        = str("Avoid these",  "Iwasan ito",      l)
    fun faPrev(l: AppLanguage)         = str("Prev",         "Nakaraan",        l)
    fun faNext(l: AppLanguage)         = str("Next",         "Susunod",         l)
    fun faAutoPlay(l: AppLanguage)     = str("Hands-Free Auto-Play", "Awtomatikong Paglalaro",  l)
    fun faAutoPlaySub(l: AppLanguage)  = str("TTS reads each step and auto-advances", "Binabasa ng TTS ang bawat hakbang at awtomatikong sumusulong", l)
    fun faPause(l: AppLanguage)        = str("Pause",        "I-pause",         l)
    fun faResume(l: AppLanguage)       = str("Resume",       "Ituloy",          l)
    fun faRestart(l: AppLanguage)      = str("Restart",      "Simulan Muli",    l)
    fun faSpeedDial(l: AppLanguage)    = str("Speed-dial",   "Mabilis Tumawag", l)
    fun faFindHospital(l: AppLanguage) = str("Find hospital","Hanapin ang Ospital", l)
    fun faModuleDisclaimer(l: AppLanguage) = str(
        "This guidance is preliminary first aid and does not replace professional medical care. Call 911 for a life-threatening emergency.",
        "Ang gabay na ito ay paunang lunas lamang at hindi pumapalit sa propesyonal na pag-aalaga ng kalusugan. Tumawag ng 911 para sa emergency.", l)

    // ── Hospitals ─────────────────────────────────────────────────────────────
    fun hospTitle(l: AppLanguage)          = str("Health facilities", "Mga Pasilidad ng Kalusugan", l)
    fun hospSubtitle(l: AppLanguage)       = str(
        "Tap any hospital card to view the step-by-step route from STI Global City.",
        "I-tap ang anumang card ng ospital para makita ang hakbang-hakbang na ruta mula sa STI Global City.", l)
    fun hospSearchPlaceholder(l: AppLanguage) = str("Search facilities…", "Hanapin ang pasilidad…", l)
    fun hospFilterAll(l: AppLanguage)      = str("All",          "Lahat",        l)
    fun hospRouteMap(l: AppLanguage)       = str("Route map",    "Mapa ng Ruta", l)
    fun hospCall(l: AppLanguage)           = str("Call",         "Tumawag",      l)
    fun hospOpenMaps(l: AppLanguage)       = str("Open in Google Maps", "Buksan sa Google Maps", l)
    fun hospStepByStep(l: AppLanguage)     = str("Step-by-step directions", "Hakbang-hakbang na direksyon", l)
    fun hospFromSTI(l: AppLanguage)        = str("Route from STI College Global City", "Ruta mula sa STI College Global City", l)
    fun hospDistance(l: AppLanguage)       = str("Distance",   "Distansya",     l)
    fun hospTime(l: AppLanguage)           = str("Est. Time",  "Tinatayang Oras", l)
    fun hospDisclaimer(l: AppLanguage)     = str(
        "Six curated facilities. Tap a card for route details. Always call 911 for life-threatening emergencies.",
        "Anim na piniling pasilidad. I-tap ang card para sa detalye ng ruta. Laging tumawag ng 911 para sa emergency.", l)

    // ── Speed Dial ────────────────────────────────────────────────────────────
    fun dialTitle(l: AppLanguage)        = str("Speed-dial",           "Mabilis Tumawag",             l)
    fun dialSubtitle(l: AppLanguage)     = str(
        "One-touch dial buttons. Each opens your phone dialer with the number filled in — you press Call yourself.",
        "Isang pindutin lamang. Binubuksan ng bawat isa ang iyong dayaler na may nakasulat na numero — ikaw ang mag-press ng Tumawag.",  l)
    fun dialEmergency(l: AppLanguage)    = str("Local emergency services", "Mga lokal na serbisyo sa emergency", l)
    fun dialCampus(l: AppLanguage)       = str("Campus lines",         "Mga linya ng kampus",         l)
    fun dialMyContacts(l: AppLanguage)   = str("My emergency contacts","Aking mga emergency contact", l)
    fun dialNoContacts(l: AppLanguage)   = str("No personal contacts added yet.\nAdd them in your Profile.", "Wala pang personal na contact.\nIdagdag ang mga ito sa iyong Profil.", l)

    // ── Profile ───────────────────────────────────────────────────────────────
    fun profTitle(l: AppLanguage)        = str("Account details",      "Mga Detalye ng Account",   l)
    fun profFullName(l: AppLanguage)     = str("Full name",            "Buong pangalan",            l)
    fun profEmail(l: AppLanguage)        = str("Email address",        "Email address",             l)
    fun profEmailNote(l: AppLanguage)    = str("Your email is your login and can't be changed here.", "Ang iyong email ang iyong login at hindi mababago dito.", l)
    fun profSaveAccount(l: AppLanguage)  = str("Save account details", "I-save ang mga detalye ng account", l)
    fun profMedInfo(l: AppLanguage)      = str("Medical information",  "Impormasyon sa Kalusugan", l)
    fun profMedSubtitle(l: AppLanguage)  = str("Your emergency medical profile is saved to your account.", "Ang iyong medikal na profile ay naka-save sa iyong account.", l)
    fun profBloodType(l: AppLanguage)    = str("Blood type",           "Uri ng dugo",              l)
    fun profAllergies(l: AppLanguage)    = str("Known allergies",      "Mga kilalang allergy",     l)
    fun profConditions(l: AppLanguage)   = str("Known illnesses / conditions", "Mga kilalang sakit / kondisyon", l)
    fun profSaveMedical(l: AppLanguage)  = str("Save medical profile", "I-save ang medikal na profil", l)
    fun profPreferences(l: AppLanguage)  = str("Preferences",          "Mga Kagustuhan",           l)
    fun profDarkMode(l: AppLanguage)     = str("Dark mode",            "Madilim na Mode",          l)
    fun profDarkSub(l: AppLanguage)      = str("Forest green dark theme", "Madilim na temang Forest Green", l)
    fun profReadAloud(l: AppLanguage)    = str("Read steps aloud",     "Basahin nang malakas ang mga hakbang", l)
    fun profReadSub(l: AppLanguage)      = str("Auto-advance TTS on first-aid steps", "Awtomatikong TTS sa mga hakbang ng unang lunas", l)
    fun profAccount(l: AppLanguage)      = str("Account",              "Account",                  l)
    fun profLogout(l: AppLanguage)       = str("Log out",              "Mag-log out",              l)
    fun profDeleteAccount(l: AppLanguage) = str("Delete account",      "Burahin ang account",      l)

    // ── Drawer ────────────────────────────────────────────────────────────────
    fun drawerMenu(l: AppLanguage)        = str("Menu",             "Menu",                   l)
    fun drawerLanguage(l: AppLanguage)    = str("Language",         "Wika",                   l)
    fun drawerDarkMode(l: AppLanguage)    = str("Dark mode",        "Madilim na Mode",        l)
    fun drawerDarkSub(l: AppLanguage)     = str("Forest green dark theme", "Madilim na Forest Green na tema", l)
    fun drawerReadAloud(l: AppLanguage)   = str("Read steps aloud", "Basahin nang malakas",   l)
    fun drawerReadSub(l: AppLanguage)     = str("Auto-advance TTS on first-aid steps", "Awtomatikong TTS sa mga hakbang", l)
    fun drawerSettings(l: AppLanguage)    = str("Settings",         "Mga Setting",            l)
    fun drawerAbout(l: AppLanguage)       = str("About MedKit",     "Tungkol sa MedKit",      l)
    fun drawerLogout(l: AppLanguage)      = str("Log out",          "Mag-log out",            l)
    fun drawerLogoutConfirmTitle(l: AppLanguage) = str("Log out",   "Mag-log out",            l)
    fun drawerLogoutConfirmBody(l: AppLanguage)  = str("Are you sure you want to log out?", "Sigurado ka bang gusto mong mag-log out?", l)
    fun drawerLogoutConfirmYes(l: AppLanguage)   = str("Log out",   "Mag-log out",            l)
    fun drawerCancel(l: AppLanguage)      = str("Cancel",           "Kanselahin",             l)

    // ── Settings sheet ────────────────────────────────────────────────────────
    fun settTitle(l: AppLanguage)        = str("Settings",          "Mga Setting",            l)
    fun settTtsRate(l: AppLanguage)      = str("TTS Speech Rate",   "Bilis ng Pagsasalita",   l)
    fun settTest(l: AppLanguage)         = str("Test",              "Subukan",                l)
    fun settDialConfirm(l: AppLanguage)  = str("Emergency Dial Confirmation", "Kumpirmasyon bago Tumawag", l)
    fun settDialConfirmSub(l: AppLanguage) = str("Show confirm dialog before dialling", "Ipakita ang dialog bago tumawag", l)
    fun settTextSize(l: AppLanguage)     = str("Text Size",         "Laki ng Teksto",         l)
    fun settStandard(l: AppLanguage)     = str("Standard",          "Karaniwan",              l)
    fun settLarge(l: AppLanguage)        = str("Large",             "Malaki",                 l)
    fun settCloudSync(l: AppLanguage)    = str("Cloud Sync",        "Cloud Sync",             l)
    fun settCloudStatus(l: AppLanguage)  = str("Firestore sync status: active", "Status ng Firestore sync: aktibo", l)
    fun settSyncNow(l: AppLanguage)      = str("Sync Now",          "I-sync Ngayon",          l)

    // ── About ─────────────────────────────────────────────────────────────────
    fun aboutVersion(l: AppLanguage)     = str("Version 1.0.0",    "Bersyon 1.0.0",          l)
    fun aboutBody(l: AppLanguage)        = str(
        "MedKit is a cloud-connected emergency and first-aid assistance app built for STI College Global City. It provides step-by-step first-aid guides with English/Tagalog text and voice playback, BE-FAST stroke screening, campus-to-hospital route guidance, emergency speed-dial, one-tap SOS siren alerts, and encrypted student medical ID lookup.",
        "Ang MedKit ay isang cloud-connected na app para sa emergency at unang lunas na ginawa para sa STI College Global City. Nagbibigay ito ng step-by-step na gabay sa unang lunas na may English/Tagalog na teksto at voice playback, BE-FAST stroke screening, ruta mula campus hanggang ospital, emergency speed-dial, one-tap SOS siren alerts, at naka-encrypt na student medical ID lookup.", l)
    fun aboutDisclaimer(l: AppLanguage)  = str(
        "⚠️ Medical Disclaimer: All guidance is preliminary first aid only and does not replace professional medical care. Always call 911 for life-threatening emergencies.",
        "⚠️ Disclaimer sa Medikal: Ang lahat ng gabay ay paunang lunas lamang at hindi pumapalit sa propesyonal na pag-aalaga ng kalusugan. Laging tumawag ng 911 para sa emergency.", l)

    // ── Auth screens ──────────────────────────────────────────────────────────
    fun loginTitle(l: AppLanguage)       = str("Welcome back",      "Maligayang pagbabalik", l)
    fun loginSubtitle(l: AppLanguage)    = str(
        "Sign in with your email to reach first aid guidance and campus health resources.",
        "Mag-sign in gamit ang iyong email para ma-access ang gabay sa unang lunas at mga mapagkukunan sa kalusugan ng kampus.", l)
    fun loginEmail(l: AppLanguage)       = str("Email Address",     "Email Address",          l)
    fun loginPassword(l: AppLanguage)    = str("Password",          "Password",               l)
    fun loginForgot(l: AppLanguage)      = str("Forgot password?",  "Nakalimutan ang password?", l)
    fun loginButton(l: AppLanguage)      = str("Log in",            "Mag-log in",             l)
    fun loginDemo(l: AppLanguage)        = str("Use demo student account", "Gamitin ang demo na account ng estudyante", l)
    fun loginNoAccount(l: AppLanguage)   = str("Don't have an account? ", "Wala pang account? ", l)
    fun loginRegisterNow(l: AppLanguage) = str("Register now",      "Mag-register na",        l)

    fun regTitle(l: AppLanguage)         = str("Create your account","Gumawa ng account",     l)
    fun regSubtitle(l: AppLanguage)      = str(
        "Set up a MedKit profile so responders and clinic staff know who they're helping.",
        "Mag-set up ng MedKit profile para malaman ng mga responder at staff ng klinika kung sino ang kanilang tinutulungan.", l)
    fun regFirstName(l: AppLanguage)     = str("First Name",        "Unang Pangalan",         l)
    fun regMiddleName(l: AppLanguage)    = str("Middle Name",       "Gitnang Pangalan",       l)
    fun regNoMiddle(l: AppLanguage)      = str("No middle name (N/A)", "Walang gitnang pangalan (N/A)", l)
    fun regLastName(l: AppLanguage)      = str("Last Name",         "Apelyido",               l)
    fun regStudentNo(l: AppLanguage)     = str("Student Number",    "Numero ng Estudyante",   l)
    fun regSendOtp(l: AppLanguage)       = str("Send Verification Code", "Magpadala ng Verification Code", l)
    fun regSending(l: AppLanguage)       = str("Sending code…",     "Nagpapadala ng code…",   l)

    fun otpTitle(l: AppLanguage)         = str("Verify your email", "I-verify ang iyong email", l)
    fun otpSentTo(l: AppLanguage)        = str("We sent a 6-digit code to", "Nagpadala kami ng 6-digit na code sa", l)
    fun otpVerify(l: AppLanguage)        = str("Verify & Complete Registration", "I-verify at Kumpletuhin ang Pagpaparehistro", l)
    fun otpVerifying(l: AppLanguage)     = str("Verifying…",        "Vine-verify…",           l)
    fun otpSpam(l: AppLanguage)          = str("Didn't receive the email? Check your spam folder or server logs during testing.", "Hindi natanggap ang email? Suriin ang iyong spam folder o server logs sa panahon ng pagsubok.", l)
    fun otpResend(l: AppLanguage)        = str("Didn't receive a code? ", "Hindi natanggap ang code? ", l)
    fun otpResendBtn(l: AppLanguage)     = str("Resend",            "Magpadala Muli",         l)

    // ── Symptom checker ───────────────────────────────────────────────────────
    fun sympTitle(l: AppLanguage)        = str("Symptom Checker",   "Tagasuri ng Sintomas",  l)
    fun sympPrompt(l: AppLanguage)       = str("What is the person experiencing?", "Ano ang nararamdaman ng tao?", l)
    fun sympNoResult(l: AppLanguage)     = str("No matching guide found.", "Walang nahanap na gabay.",   l)
}

// ── Tagalog first-aid module translations ──────────────────────────────────────

/**
 * Returns the Tagalog title for a first-aid module id.
 * Falls back to the English title for any id not listed.
 */
fun firstAidTitleTl(id: String): String = when (id) {
    "bleeding"     -> "Matinding Pagdurugo"
    "choking"      -> "Pagninigas ng Lalamunan"
    "burns"        -> "Maliit na Paso"
    "fracture"     -> "Bali / Sirang Buto"
    "fainting"     -> "Pagkahimatay"
    "seizure"      -> "Atake / Konbulsyon"
    "allergic"     -> "Matinding Reaksyong Alerhiya"
    "heatstroke"   -> "Heat Stroke"
    "sprains"      -> "Pilipit at Strain"
    "minorbleeding"-> "Maliit na Pagdurugo"
    "asthma"       -> "Atake ng Hika"
    else           -> id
}

fun firstAidSeverityTl(severity: String): String = when (severity) {
    "Critical" -> "Kritikal"
    "Urgent"   -> "Madalian"
    "Moderate" -> "Katamtaman"
    else       -> severity
}

/** Returns Tagalog doSteps for the given module id, or null to fall back to English. */
fun firstAidStepsTl(id: String): List<String>? = when (id) {
    "bleeding" -> listOf(
        "Mag-apply ng matibay at direktang presyon gamit ang malinis na tela o bendahe.",
        "Panatilihing malagkit ang presyon — huwag buhatin para suriin sa loob ng 5–10 minuto.",
        "Itaas ang sugatan na bahagi nang higit sa antas ng puso kung posible.",
        "Tumawag ng 911 kung hindi huminto ang pagdurugo pagkatapos ng 10 minuto."
    )
    "choking" -> listOf(
        "Itanong: 'Naninikip ba ang lalamunan mo?' Kung hindi makasalita, kumilos agad.",
        "Mag-perform ng 5 back blows sa pagitan ng mga balikat.",
        "Mag-perform ng 5 abdominal thrust (Heimlich manoeuvre).",
        "Pabaligtarin ang back blows at thrust hanggang sa malabasan ang bagay o dumating ang tulong."
    )
    "burns" -> listOf(
        "Palamigin ang paso sa ilalim ng malamig (hindi malamig na yelo) na tubig sa loob ng 10–20 minuto.",
        "Alisin ang alahas malapit sa paso.",
        "Takpan nang maluwag gamit ang sterile na benda o malinaw na plastic wrap.",
        "Humingi ng medikal na tulong para sa paso na mas malaki sa iyong palad o sa mukha, kamay, o ari."
    )
    "fracture" -> listOf(
        "I-immobilize ang nasugatan na bahagi sa posisyon na nakita.",
        "Gumawa ng splint gamit ang matibay na bagay (nakarolyo na papel, patpat) na nakabalot ng tela.",
        "Mag-apply ng yelo na nakabalot sa tela para bawasan ang pamamaga.",
        "Tumawag ng 911 kung ang buto ay nakikita sa labas ng balat o hindi makalakad ang tao."
    )
    "fainting" -> listOf(
        "Ibaba ang tao sa sahig na nakatalikod.",
        "Itaas ang mga binti ng 30 cm (12 pulgada) nang higit sa antas ng puso.",
        "Luwagan ang masikip na damit sa paligid ng leeg at dibdib.",
        "Kung hindi humihinga nang normal, magsimula ng CPR at tumawag ng 911."
    )
    "seizure" -> listOf(
        "Alisin ang mga matigas o matulis na bagay sa paligid.",
        "Unan ang kanilang ulo ng malambot na bagay.",
        "Itimer ang atake — tumawag ng 911 kung tumatagal nang higit sa 5 minuto.",
        "Pagkatapos ng atake, ilagay sa recovery position (sa kanilang tagiliran)."
    )
    "allergic" -> listOf(
        "Tumawag ng 911 agad kung mahirap huminga o namamaga ang lalamunan.",
        "Kung mayroon itong epinephrine auto-injector (EpiPen), tulungan silang gamitin ito.",
        "Paupuin nang tuwid kung mahirap huminga; pahigang kung nahihilo.",
        "Maging handa para sa CPR kung mawalan sila ng malay."
    )
    "heatstroke" -> listOf(
        "Ilipat ang tao sa malamig at may lilim na lugar agad.",
        "Alisin ang labis na damit at mag-apply ng malamig na basang tela sa balat.",
        "Pag-iangin ang tao o gumamit ng air conditioner.",
        "Tumawag ng 911 — ang heat stroke ay nagbabanta sa buhay."
    )
    "sprains" -> listOf(
        "Pahingahin ang nasugatan na bahagi at iwasang magbigay ng timbang dito.",
        "Mag-apply ng yelo na nakabalot sa tela ng 20 minuto tuwing 2 oras.",
        "I-compress gamit ang elastic na bendahe para bawasan ang pamamaga.",
        "Itaas ang braso o binti nang higit sa antas ng puso."
    )
    "minorbleeding" -> listOf(
        "Banlawan ang sugat ng malinis na tubig na tumatakbo sa loob ng 5 minuto.",
        "Mag-apply ng mahinahong presyon gamit ang malinis na tela.",
        "Takpan ng adhesive bandage o sterile na benda.",
        "Palitan ang benda araw-araw at bantayan ang mga tanda ng impeksyon."
    )
    "asthma" -> listOf(
        "Tulungan ang tao na umupo nang tuwid sa komportableng posisyon.",
        "Tulungan silang gamitin ang kanilang reliever inhaler (karaniwang asul).",
        "Mag-spray ng isang beses tuwing 30–60 segundo, hanggang 10 beses.",
        "Tumawag ng 911 kung walang epekto ang inhaler pagkatapos ng 10 spray o lumalala ang tao."
    )
    else -> null
}

fun firstAidAvoidTl(id: String): List<String>? = when (id) {
    "bleeding" -> listOf(
        "Huwag alisin ang nakabaon na bagay — i-stabilize ito sa lugar.",
        "Huwag mag-apply ng tourniquet maliban kung may training ka.",
        "Huwag gumamit ng maruming materyales sa sugat."
    )
    "choking" -> listOf(
        "Huwag mag-perform ng blind finger sweeps sa loob ng bibig.",
        "Huwag tapiktapikin ang likod kung kaya pa ring umubo nang malakas ng tao."
    )
    "burns" -> listOf(
        "Huwag gumamit ng yelo, mantikilya, o toothpaste.",
        "Huwag pumutok ng mga paltos.",
        "Huwag alisin ang damit na nakadikit sa nasunog na balat."
    )
    "fracture" -> listOf(
        "Huwag subukang i-tuwid ang baluktot na paa o braso.",
        "Huwag ilipat ang tao kung may hinala ng pinsala sa gulugod o leeg."
    )
    "fainting" -> listOf(
        "Huwag magbigay ng anumang inumin hanggang hindi buong mulat.",
        "Huwag iwan sila nang mag-isa hanggang hindi sila ganap na nakabawi."
    )
    "seizure" -> listOf(
        "Huwag hawakan o pigilan ang kilos ng tao.",
        "Huwag maglagay ng anuman sa kanilang bibig."
    )
    "allergic" -> listOf(
        "Huwag gumamit ng antihistamines bilang pangunahing lunas sa anaphylaxis.",
        "Huwag iwan ang tao nang mag-isa."
    )
    "heatstroke" -> listOf(
        "Huwag magbigay ng likido kung walang malay o nagsusuka ang tao.",
        "Huwag direktang mag-apply ng yelo sa balat."
    )
    "sprains" -> listOf(
        "Huwag mag-apply ng init sa unang 48 oras.",
        "Huwag masahe ang sugat agad — maaaring lumala ang pamamaga."
    )
    "minorbleeding" -> listOf(
        "Huwag gumamit ng hydrogen peroxide o iodine direkta sa sugat.",
        "Huwag humihip sa sugat — nagdadala ito ng bacteria."
    )
    "asthma" -> listOf(
        "Huwag iwan ang tao nang mag-isa.",
        "Huwag magbigay ng pagkain o inumin sa panahon ng atake."
    )
    else -> null
}

// ── SOS strings ───────────────────────────────────────────────────────────────

object SosS {

    // Home button
    fun sosSetUp(l: AppLanguage)  = str("Set up SOS",          "I-set up ang SOS",         l)
    fun sosButton(l: AppLanguage) = str("SOS",                 "SOS",                      l)
    fun sosTagline(l: AppLanguage) = str("Emergency alert system", "Sistema ng emergency alert", l)

    // Tutorial — slide 1
    fun slide1Title(l: AppLanguage) = str("Your Pocket Guardian", "Ang Iyong Tagapangalaga", l)
    fun slide1Body(l: AppLanguage)  = str(
        "Pressing SOS will alert people nearby if you are injured, dizzy, or unable to speak. It's your silent call for help.",
        "Ang pag-press ng SOS ay magbibigay-alam sa mga taong malapit sa iyo kung ikaw ay nasugatan, nahihilo, o hindi makasalita. Ito ang iyong tahimik na hiling ng tulong.", l)

    // Slide 2
    fun slide2Title(l: AppLanguage) = str("5 Seconds to Swipe Safe", "5 Segundo para Mag-swipe", l)
    fun slide2Body(l: AppLanguage)  = str(
        "Tapping SOS starts a 5-second countdown. Swipe the bar to cancel if it was an accident — no alarm triggers while you can still cancel.",
        "Ang pag-tap ng SOS ay nagsisimula ng 5-segundong countdown. I-swipe ang bar para kanselahin kung aksidente — walang alarma habang maaari kang mag-kansel.", l)

    // Slide 3
    fun slide3Title(l: AppLanguage) = str("Loud Siren Through Silent Mode", "Malakas na Sirena Kahit sa Silent Mode", l)
    fun slide3Body(l: AppLanguage)  = str(
        "Once the countdown finishes, MedKit overrides silent and vibrate mode and plays a loud emergency siren to attract immediate help.",
        "Kapag natapos ang countdown, ino-override ng MedKit ang silent at vibrate mode at nagpapatugtog ng malakas na emergency siren para makaakit ng tulong.", l)

    // Slide 4
    fun slide4Title(l: AppLanguage) = str("Instant Medical ID for Helpers", "Agarang Medical ID para sa mga Tumutulong", l)
    fun slide4Body(l: AppLanguage)  = str(
        "Your screen shows helpers your Name, Blood Type, Allergies, and one-tap call buttons. Set up your quick medical info below.",
        "Ipinapakita ng iyong screen sa mga tumutulong ang iyong Pangalan, Uri ng Dugo, Allergy, at mga one-tap na call button. I-set up ang iyong mabilis na medikal na impormasyon sa ibaba.", l)

    fun slideActivate(l: AppLanguage) = str("Got It, Activate SOS", "Naiintindihan, I-activate ang SOS", l)
    fun slideNext(l: AppLanguage)     = str("Next",                 "Susunod",                          l)
    fun slideBack(l: AppLanguage)     = str("Back",                 "Bumalik",                          l)
    fun slideSkip(l: AppLanguage)     = str("Skip",                 "Laktawan",                         l)

    // Countdown overlay
    fun countdownTitle(l: AppLanguage, s: Int) = str(
        "Triggering Loud SOS Siren in ${s}s…",
        "Mag-ti-trigger ng Malakas na SOS Siren sa ${s}s…", l)
    fun countdownCancel(l: AppLanguage) = str("Swipe to Cancel", "I-swipe para Kanselahin", l)
    fun countdownHint(l: AppLanguage)   = str("← slide to stop →", "← i-slide para itigil →", l)

    // Alert overlay
    fun alertHeader(l: AppLanguage) = str(
        "EMERGENCY SOS — NEEDS ASSISTANCE",
        "EMERGENCY SOS — KAILANGAN NG TULONG", l)
    fun alertMedicalId(l: AppLanguage) = str("Medical ID", "Medical ID", l)
    fun alertName(l: AppLanguage)      = str("Full Name",  "Buong Pangalan", l)
    fun alertCampus(l: AppLanguage)    = str("Campus",     "Kampus",         l)
    fun alertBlood(l: AppLanguage)     = str("Blood Type", "Uri ng Dugo",    l)
    fun alertAllergies(l: AppLanguage) = str("Allergies",  "Mga Allergy",    l)
    fun alertConditions(l: AppLanguage) = str("Conditions", "Mga Kondisyon", l)
    fun alertNone(l: AppLanguage)      = str("None listed", "Wala",          l)
    fun alertCallContact(l: AppLanguage) = str("Call Emergency Contact", "Tawagan ang Emergency Contact", l)
    fun alertCall911(l: AppLanguage)   = str("Call 911",   "Tumawag ng 911", l)
    fun alertStop(l: AppLanguage)      = str("STOP SOS ALARM", "ITIGIL ANG SOS ALARM", l)

    // Profile fields
    fun ecName(l: AppLanguage)  = str("Emergency Contact Name",  "Pangalan ng Emergency Contact",  l)
    fun ecPhone(l: AppLanguage) = str("Emergency Contact Phone", "Telepono ng Emergency Contact",  l)
    fun bloodType(l: AppLanguage) = str("Blood Type",            "Uri ng Dugo",                    l)
}

// ── Forgot password strings ───────────────────────────────────────────────────

object ForgotS {

    fun link(l: AppLanguage)         = str("Forgot password?",     "Nakalimutan ang password?",         l)
    fun dialogTitle(l: AppLanguage)  = str("Reset Password",       "I-reset ang Password",              l)
    fun dialogBody(l: AppLanguage)   = str(
        "Enter your account email and we'll send a reset link.",
        "Ilagay ang iyong email at magpapadala kami ng link para i-reset ang password.",                 l)
    fun emailLabel(l: AppLanguage)   = str("Email address",        "Email address",                     l)
    fun sendButton(l: AppLanguage)   = str("Send Reset Link",      "Magpadala ng Reset Link",           l)
    fun sending(l: AppLanguage)      = str("Sending…",             "Nagpapadala…",                      l)
    fun backToLogin(l: AppLanguage)  = str("Back to Login",        "Bumalik sa Login",                  l)
    fun cancel(l: AppLanguage)       = str("Cancel",               "Kanselahin",                        l)

    fun successMsg(l: AppLanguage, email: String) = str(
        "Password reset link sent! If an account exists for $email, check your inbox and spam folder to set a new password.",
        "Naipadala na ang reset link! Kung mayroon account para sa $email, suriin ang iyong inbox at spam folder para magtakda ng bagong password.", l)

    fun errEmptyEmail(l: AppLanguage) = str(
        "Please enter a valid email address.",
        "Mangyaring maglagay ng wastong email address.",                                                  l)
    fun errNetwork(l: AppLanguage)    = str(
        "Network error — check your connection.",
        "Error sa network — suriin ang iyong koneksyon.",                                                l)
    fun errTooMany(l: AppLanguage)    = str(
        "Too many requests. Please wait a moment and try again.",
        "Masyadong maraming kahilingan. Mangyaring maghintay at subukan muli.",                           l)
}

// ── New-device login OTP banner strings ──────────────────────────────────────

object NewDeviceS {

    fun banner(l: AppLanguage) = str(
        "New device detected",
        "Bagong device na natukoy",                                                                      l)
    fun subtitle(l: AppLanguage) = str(
        "A security code was sent to your email because you're signing in from a new or unrecognised device.",
        "Isang security code ang ipinadala sa iyong email dahil nag-sign in ka mula sa bagong o hindi kilalang device.", l)
    fun otpTitle(l: AppLanguage) = str(
        "Verify new device",
        "I-verify ang bagong device",                                                                    l)
}


