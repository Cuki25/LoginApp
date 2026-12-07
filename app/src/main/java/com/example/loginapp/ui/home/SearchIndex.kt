package com.example.loginapp.ui.home

import com.example.loginapp.ui.firstaid.firstAidModules
import com.example.loginapp.ui.firstaid.title
import com.example.loginapp.ui.firstaid.severity
import com.example.loginapp.ui.firstaid.doSteps
import com.example.loginapp.ui.firstaid.symptoms
import com.example.loginapp.ui.hospitals.HospitalInfo

/** A single searchable result. */
data class SearchResult(
    val title:    String,
    val subtitle: String,
    val route:    String,       // nav route to push on tap
    val icon:     String = "🔍" // emoji shown in result row
)

/** Keyword aliases so common alternate terms match. */
private val aliases = mapOf(
    "burn"       to listOf("scald", "fire", "heat"),
    "bleeding"   to listOf("cut", "wound", "blood", "minor cut"),
    "ambulance"  to listOf("911", "hotline", "emergency number"),
    "hospital"   to listOf("clinic", "er", "emergency room", "facility"),
    "asthma"     to listOf("wheezing", "inhaler", "shortness of breath"),
    "fracture"   to listOf("broken bone", "bone", "deformity"),
    "choking"    to listOf("airway", "can't breathe"),
    "fainting"   to listOf("passed out", "unconscious", "dizzy"),
    "seizure"    to listOf("convulsion", "fit", "shaking"),
    "heatstroke" to listOf("overheating", "heat", "hot"),
    "sprain"     to listOf("strain", "twisted ankle", "swollen joint"),
    "allergy"    to listOf("anaphylaxis", "hives", "rash"),
)

/** Canonical hospital data exposed for the search index. */
val indexedHospitals: List<HospitalInfo> get() = com.example.loginapp.ui.hospitals.allHospitals

/** Builds the full search index on first access. */
val globalSearchIndex: List<SearchResult> by lazy {
    buildList {
        // ── First-aid modules ──────────────────────────────────────────────
        firstAidModules.forEach { m ->
            add(SearchResult(m.title, "${m.severity} · ${m.doSteps.size} steps", "firstaid_module/${m.id}", m.icon))
            m.doSteps.forEachIndexed { i, step ->
                add(SearchResult("${m.title} — Step ${i + 1}", step.take(60), "firstaid_module/${m.id}", m.icon))
            }
            m.symptoms.forEach { sym ->
                add(SearchResult("${m.title} (symptom: $sym)", m.title, "firstaid_module/${m.id}", m.icon))
            }
        }

        // ── Hospitals ──────────────────────────────────────────────────────
        indexedHospitals.forEach { h ->
            add(SearchResult(h.name, "${h.city} · ${h.hours}", "hospitals", "🏥"))
        }

        // ── Hotlines ───────────────────────────────────────────────────────
        listOf(
            Triple("911 — National Emergency", "Emergency hotline", "🚨"),
            Triple("Red Cross PH — 143", "Emergency / ambulance", "🩸"),
            Triple("STI Campus Clinic", "Campus health line", "🏫"),
        ).forEach { (title, sub, icon) ->
            add(SearchResult(title, sub, "dial", icon))
        }

        // ── Screens ────────────────────────────────────────────────────────
        listOf(
            SearchResult("Symptom Checker", "Check your symptoms", "symptoms", "🩺"),
            SearchResult("Hospitals & Facilities", "Find a nearby hospital", "hospitals", "🏥"),
            SearchResult("Speed Dial", "One-touch emergency numbers", "dial", "📞"),
            SearchResult("Profile", "Your account & medical info", "profile", "👤"),
            SearchResult("First Aid Guides", "All first-aid modules", "firstaid", "📋"),
        ).forEach { add(it) }

        // ── Settings / preferences ─────────────────────────────────────────
        listOf(
            SearchResult("Dark Mode", "Toggle dark/light theme", "settings", "🌙"),
            SearchResult("Read Steps Aloud", "Text-to-speech toggle", "settings", "🔊"),
            SearchResult("Language / Filipino", "Switch to Filipino", "settings", "🇵🇭"),
            SearchResult("Text Size", "Standard or large text", "settings", "🔡"),
        ).forEach { add(it) }
    }
}

/**
 * Searches the global index for [query].
 * Returns up to 8 results, ranked by title match first then keyword/alias match.
 */
fun searchGlobal(query: String): List<SearchResult> {
    val q = query.trim().lowercase()
    if (q.length < 2) return emptyList()

    // Expand query through aliases
    val terms = mutableSetOf(q)
    aliases.forEach { (canonical, alts) ->
        if (q in alts || q == canonical) { terms.add(canonical); terms.addAll(alts) }
        alts.forEach { alt -> if (q in alt || alt in q) { terms.add(canonical); terms.addAll(alts) } }
    }

    return globalSearchIndex
        .filter { r -> terms.any { t ->
            r.title.lowercase().contains(t) || r.subtitle.lowercase().contains(t) || r.route.contains(t)
        }}
        .sortedWith(compareByDescending { r -> if (r.title.lowercase().startsWith(q)) 1 else 0 })
        .distinctBy { it.route + it.title }
        .take(8)
}
