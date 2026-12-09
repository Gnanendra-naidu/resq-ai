package com.resqai.domain.assistant

import com.resqai.domain.model.AssistantLanguage
import com.resqai.domain.model.ReliefHub

data class OfflineAssistantResult(
    val answer: String,
    val referenceNote: String
)

/**
 * Deterministic, conservative offline emergency knowledge base.
 * Supports English, Telugu, and Hindi.
 * Never fabricates safe escape routes, unverified shelter status, or complex medical procedures.
 */
object OfflineSafetyEngine {

    fun answer(
        query: String,
        language: AssistantLanguage,
        cachedHubs: List<ReliefHub>
    ): OfflineAssistantResult {
        val q = query.lowercase().trim()

        if (q.contains("shelter") || q.contains("camp") || q.contains("hub") ||
            q.contains("ఆశ్రయం") || q.contains("शिविर") || q.contains("आश्रय")
        ) {
            return formatSavedShelters(language, cachedHubs)
        }

        if (q.contains("contact") || q.contains("112") || q.contains("number") || q.contains("helpline") ||
            q.contains("నంబర్") || q.contains("नंबर")
        ) {
            return emergencyNumbers(language)
        }

        return when {
            matchesAny(q, "fire", "smoke", "burn", "అగ్ని", "మంట", "आग", "धुआं") -> fireGuidance(language)
            matchesAny(q, "flood", "water", "rain", "వరద", "నీరు", "बाढ़", "पानी") -> floodGuidance(language)
            matchesAny(q, "earthquake", "quake", "tremor", "భూకంపం", "भूकंप") -> earthquakeGuidance(language)
            matchesAny(q, "medical", "bleed", "injury", "first aid", "ambulance", "వైద్య", "गाय", "चोट", "खून") -> medicalGuidance(language)
            matchesAny(q, "hostel", "campus", "evacuat", "dorm", "హాస్టల్", "हॉस्टल") -> hostelGuidance(language)
            matchesAny(q, "cyclone", "storm", "wind", "తుఫాను", "चक्रवात", "तूफान") -> cycloneGuidance(language)
            else -> fallbackGuidance(language)
        }
    }

    private fun matchesAny(text: String, vararg keywords: String): Boolean =
        keywords.any { text.contains(it) }

    private fun fireGuidance(lang: AssistantLanguage): OfflineAssistantResult = when (lang) {
        AssistantLanguage.TELUGU -> OfflineAssistantResult(
            answer = "అత్యవసర పరిస్థితిలో వెంటనే 112 లేదా 101 (అగ్నిమాపక) కు కాల్ చేయండి.\n• లిఫ్ట్‌లను ఉపయోగించకండి; మెట్ల ద్వారా మాత్రమే బయటకు రండి.\n• పొగ ఉంటే నేలకు దగ్గరగా వంగి నడవండి.\n• ధృవీకరించబడిన అసెంబ్లీ పాయింట్‌కు వెళ్లండి. సురక్షిత మార్గం తెలియకపోతే తలుపు కింద ఖాళీని తడి గుడ్డతో మూసి 112 కు సమాచారం ఇవ్వండి.",
            referenceNote = "Offline Knowledge Base • India Emergency 112 / Fire 101"
        )
        AssistantLanguage.HINDI -> OfflineAssistantResult(
            answer = "तत्काल खतरे में 112 या 101 (फायर) पर कॉल करें।\n• लिफ्ट का उपयोग न करें; केवल सीढ़ियों से बाहर निकलें।\n• धुएं में जमीन के करीब झुककर चलें।\n• सुरक्षित खुले स्थान पर जाएं। यदि बाहर निकलने का मार्ग अवरुद्ध है, तो दरवाजे के नीचे गीला कपड़ा रखें और 112 को बताएं।",
            referenceNote = "Offline Knowledge Base • India Emergency 112 / Fire 101"
        )
        AssistantLanguage.ENGLISH -> OfflineAssistantResult(
            answer = "URGENT SAFETY FIRST — Call 112 (or 101 Fire) immediately.\n• Never use elevators; use stairs if the stairwell is clear of smoke.\n• Stay low under smoke and cover nose/mouth with a cloth.\n• Do not guess unverified exit routes; if trapped, seal door gaps with wet cloth and alert 112 or RESQ SOS.",
            referenceNote = "Offline Knowledge Base • India Emergency 112 / Fire 101"
        )
    }

    private fun floodGuidance(lang: AssistantLanguage): OfflineAssistantResult = when (lang) {
        AssistantLanguage.TELUGU -> OfflineAssistantResult(
            answer = "అత్యవసర సహాయం కోసం 112 కు కాల్ చేయండి.\n• ప్రవహించే వరద నీటిలో నడవకండి లేదా వాహనం నడపకండి.\n• ఎత్తైన సురక్షిత ప్రదేశానికి వెళ్లండి.\n• విద్యుత్ మెయిన్ స్విచ్ ఆఫ్ చేయండి (నీటిలో నిలబడి తాకకండి).\n• కాచి చల్లార్చిన లేదా క్లోరినేట్ చేసిన నీటిని మాత్రమే త్రాగండి.",
            referenceNote = "Offline Knowledge Base • NDMA Flood Guidance & 112"
        )
        AssistantLanguage.HINDI -> OfflineAssistantResult(
            answer = "तुरंत सहायता के लिए 112 पर कॉल करें।\n• बहते बाढ़ के पानी में न चलें और न वाहन चलाएं।\n• ऊंचे और सुरक्षित स्थान पर जाएं।\n• यदि सुरक्षित हो तो मुख्य बिजली बंद कर दें; गीले में तार न छुएं।\n• केवल उबला या साफ किया हुआ पानी पिएं।",
            referenceNote = "Offline Knowledge Base • NDMA Flood Guidance & 112"
        )
        AssistantLanguage.ENGLISH -> OfflineAssistantResult(
            answer = "Call 112 if water is rising rapidly or anyone is stranded.\n• Move immediately to higher ground or an upper reinforced floor.\n• Never walk or drive through moving floodwater.\n• Keep clear of downed power lines; shut off main power only if dry and safe.\n• Verify cached shelters in RESQ Maps before traveling.",
            referenceNote = "Offline Knowledge Base • NDMA Flood Guidance & 112"
        )
    }

    private fun earthquakeGuidance(lang: AssistantLanguage): OfflineAssistantResult = when (lang) {
        AssistantLanguage.TELUGU -> OfflineAssistantResult(
            answer = "భూకంప సమయంలో:\n• DROP: మోకాళ్లపై కూర్చోండి.\n• COVER: బలమైన టేబుల్ కింద తల, మెడను రక్షించుకోండి; కిటికీలకు దూరంగా ఉండండి.\n• HOLD ON: ప్రకంపనలు ఆగేవరకు పట్టుకుని ఉండండి.\n• ఆగిన తర్వాత మెట్ల ద్వారా బహిరంగ ప్రదేశానికి వెళ్లండి. సహాయం కోసం 112.",
            referenceNote = "Offline Knowledge Base • NDMA Earthquake Protocol"
        )
        AssistantLanguage.HINDI -> OfflineAssistantResult(
            answer = "भूकंप के दौरान:\n• झुकें (DROP), मजबूत मेज के नीचे सिर-गर्दन ढकें (COVER), और पकड़े रहें (HOLD ON)।\n• खिड़कियों और कांच से दूर रहें।\n• झटके रुकने के बाद सीढ़ियों से खुले मैदान में जाएं। लिफ्ट का उपयोग न करें। आपातकाल में 112 पर कॉल करें।",
            referenceNote = "Offline Knowledge Base • NDMA Earthquake Protocol"
        )
        AssistantLanguage.ENGLISH -> OfflineAssistantResult(
            answer = "During shaking: DROP to hands and knees, COVER head/neck under a sturdy desk or interior wall away from glass, and HOLD ON until shaking stops.\n• Do not use elevators.\n• After shaking stops, exit carefully to an open area away from buildings and power lines.\n• Expect aftershocks; call 112 for trapped persons.",
            referenceNote = "Offline Knowledge Base • NDMA Earthquake Protocol"
        )
    }

    private fun medicalGuidance(lang: AssistantLanguage): OfflineAssistantResult = when (lang) {
        AssistantLanguage.TELUGU -> OfflineAssistantResult(
            answer = "వైద్య అత్యవసర పరిస్థితికి వెంటనే 112 లేదా 108 (అంబులెన్స్) కు కాల్ చేయండి.\n• రక్తస్రావం ఉంటే శుభ్రమైన గుడ్డతో నేరుగా ఒత్తిడి పెట్టండి.\n• మెడ లేదా వెన్నెముక గాయం అనుమానం ఉంటే బాధితుడిని కదిలించకండి.\n• సమీప ధృవీకరించబడిన మెడికల్ సెంటర్ వివరాలు RESQ Maps లో చూడండి.",
            referenceNote = "Offline Knowledge Base • Conservative First Aid • 112 / 108"
        )
        AssistantLanguage.HINDI -> OfflineAssistantResult(
            answer = "चिकित्सा आपातकाल में तुरंत 112 या 108 (एम्बुलेंस) पर कॉल करें।\n• बाहरी रक्तस्राव पर साफ कपड़े से सीधा दबाव डालें।\n• यदि रीढ़ या गर्दन की चोट का संदेह हो तो व्यक्ति को न हिलाएं।\n• केवल प्रशिक्षित चिकित्सा सहायता की प्रतीक्षा करें — यह ऐप चिकित्सा निदान नहीं देता।",
            referenceNote = "Offline Knowledge Base • Conservative First Aid • 112 / 108"
        )
        AssistantLanguage.ENGLISH -> OfflineAssistantResult(
            answer = "Call 112 or 108 (Ambulance) immediately for severe injury, chest pain, breathing trouble, or unconsciousness.\n• Keep the scene safe first.\n• For visible bleeding, apply firm direct pressure with a clean cloth.\n• Do not move a person with suspected neck/spine trauma unless in immediate danger.\n• This offline guide does not replace medical professionals.",
            referenceNote = "Offline Knowledge Base • Conservative First Aid • 112 / 108"
        )
    }

    private fun hostelGuidance(lang: AssistantLanguage): OfflineAssistantResult = when (lang) {
        AssistantLanguage.TELUGU -> OfflineAssistantResult(
            answer = "హాస్టల్ ఖాళీ చేసేటప్పుడు:\n• గదుల లైట్లు/స్విచ్‌లు తాకకుండా, మెట్ల ద్వారా మాత్రమే దిగండి.\n• RESQ Academy లోని 'Hostel Safety Maps' విభాగంలో అడ్మిన్ ధృవీకరించిన నిష్క్రమణ ద్వారాలు మరియు అసెంబ్లీ పాయింట్‌ను తనిఖీ చేయండి.\n• అత్యవసరం అయితే 112 లేదా హాస్టల్ వార్డెన్‌కు తెలియజేయండి.",
            referenceNote = "Offline Knowledge Base • Campus & Hostel Evacuation"
        )
        AssistantLanguage.HINDI -> OfflineAssistantResult(
            answer = "हॉस्टल खाली करते समय:\n• केवल सीढ़ियों का उपयोग करें, लिफ्ट से बचें।\n• RESQ Academy के 'Hostel Safety Maps' में एडमिन द्वारा सत्यापित निकास द्वार और असेंबली पॉइंट देखें।\n• किसी के फंसे होने पर तुरंत 112 और हॉस्टल वार्डन को सूचित करें।",
            referenceNote = "Offline Knowledge Base • Campus & Hostel Evacuation"
        )
        AssistantLanguage.ENGLISH -> OfflineAssistantResult(
            answer = "Hostel Evacuation Protocol:\n• Use stairs only—never elevators.\n• Check your admin-verified building exits and assembly point inside RESQ Academy -> Hostel Safety.\n• RESQ AI never invents hostel floor layouts; if no verified map is loaded for your block, follow posted exit signs and dial 112.",
            referenceNote = "Offline Knowledge Base • Campus & Hostel Evacuation"
        )
    }

    private fun cycloneGuidance(lang: AssistantLanguage): OfflineAssistantResult = when (lang) {
        AssistantLanguage.TELUGU -> OfflineAssistantResult(
            answer = "తుఫాను సమయంలో:\n• బలమైన సురక్షిత భవనంలో కిటికీలకు దూరంగా ఉండండి.\n• గాలి ఒక్కసారిగా తగ్గినా ('తుఫాను కన్ను') అధికారిక ప్రకటన వచ్చే వరకు బయటకు రాకండి.\n• అత్యవసర సహాయం కోసం 112 కు కాల్ చేయండి.",
            referenceNote = "Offline Knowledge Base • IMD / NDMA Cyclone Advisory"
        )
        AssistantLanguage.HINDI -> OfflineAssistantResult(
            answer = "चक्रवात के दौरान:\n• मजबूत पक्के आश्रय में खिड़कियों से दूर रहें।\n• हवा अचानक शांत होने ('चक्रवात की आंख') पर भी आधिकारिक सूचना के बिना बाहर न निकलें।\n• आपातकाल के लिए 112 पर कॉल करें।",
            referenceNote = "Offline Knowledge Base • IMD / NDMA Cyclone Advisory"
        )
        AssistantLanguage.ENGLISH -> OfflineAssistantResult(
            answer = "During a cyclone:\n• Stay inside a reinforced structure away from glass windows.\n• Keep drinking water, torch, power bank, and medicines ready.\n• Do not exit if wind suddenly calms (eye of the storm)—severe winds can resume.\n• Dial 112 if shelter is compromised.",
            referenceNote = "Offline Knowledge Base • IMD / NDMA Cyclone Advisory"
        )
    }

    private fun formatSavedShelters(
        lang: AssistantLanguage,
        hubs: List<ReliefHub>
    ): OfflineAssistantResult {
        val saved = hubs.filter { it.isSavedOffline }
        if (saved.isEmpty()) {
            return OfflineAssistantResult(
                answer = when (lang) {
                    AssistantLanguage.TELUGU -> "ఆఫ్‌లైన్‌లో సేవ్ చేసిన ఆశ్రయాలు లేవు. ఇంటర్నెట్ ఉన్నప్పుడు RESQ Maps నుండి సేవ్ చేయండి లేదా అత్యవసరం కోసం 112 కు కాల్ చేయండి."
                    AssistantLanguage.HINDI -> "ऑफ़लाइन सहेजे गए कोई आश्रय उपलब्ध नहीं हैं। कृपया RESQ Maps में हब सहेजें या आपातकाल के लिए 112 पर कॉल करें।"
                    AssistantLanguage.ENGLISH -> "No cached offline shelters are currently saved on this device. Open RESQ Maps while online to save nearby centers, or call 112 for official shelter directions."
                },
                referenceNote = "Local Room Cache • Live occupancy cannot be guaranteed offline"
            )
        }
        val listText = saved.take(4).joinToString("\n") { hub ->
            val tag = if (hub.isDemo) " [DEMO]" else ""
            "• ${hub.name}$tag (${hub.type.label}) — ${hub.address} | Cap: ${hub.capacityOccupied}/${hub.capacityTotal}"
        }
        return OfflineAssistantResult(
            answer = "Cached offline emergency hubs (verify current availability on arrival):\n$listText\n\nFor urgent rescue, call 112.",
            referenceNote = "Local Room Cache • Stamped at last sync"
        )
    }

    private fun emergencyNumbers(lang: AssistantLanguage): OfflineAssistantResult = when (lang) {
        AssistantLanguage.TELUGU -> OfflineAssistantResult(
            answer = "భారతదేశ అత్యవసర నంబర్లు:\n• 112 — జాతీయ అత్యవసర నంబర్ (పోలీస్, అగ్నిమాపక, వైద్య)\n• 108 — అంబులెన్స్ / అత్యవసర వైద్య సేవ\n• 101 — అగ్నిమాపక దళం\n• 1070 / 1077 — రాష్ట్ర / జిల్లా విపత్తు నియంత్రణ గది",
            referenceNote = "Official India Emergency Numbers"
        )
        AssistantLanguage.HINDI -> OfflineAssistantResult(
            answer = "भारत के आपातकालीन नंबर:\n• 112 — राष्ट्रीय आपातकालीन सेवा (पुलिस, फायर, मेडिकल)\n• 108 — एम्बुलेंस सेवा\n• 101 — अग्निशमन सेवा\n• 1070 / 1077 — राज्य / जिला आपदा नियंत्रण कक्ष",
            referenceNote = "Official India Emergency Numbers"
        )
        AssistantLanguage.ENGLISH -> OfflineAssistantResult(
            answer = "Verified India Emergency Numbers:\n• 112 — National Emergency Response (Police / Fire / Medical)\n• 108 — Ambulance / Medical Emergency\n• 101 — Fire Brigade\n• 1070 / 1077 — State / District Disaster Control Room",
            referenceNote = "Official India Emergency Numbers"
        )
    }

    private fun fallbackGuidance(lang: AssistantLanguage): OfflineAssistantResult = when (lang) {
        AssistantLanguage.TELUGU -> OfflineAssistantResult(
            answer = "ఆఫ్‌లైన్ మోడ్‌లో ఈ విషయాలపై మార్గదర్శకత్వం అందుబాటులో ఉంది: Fire (అగ్ని), Flood (వరద), Earthquake (భూకంపం), Medical (వైద్యం), Hostel Evacuation (హాస్టల్), Cyclone (తుఫాను), Saved Shelters, Emergency Contacts (112).\nమీ ప్రశ్నకు నిర్దిష్ట స్థానిక సమాచారం ఆఫ్‌లైన్‌లో లేదు. అత్యవసరమైతే వెంటనే 112 కు కాల్ చేయండి.",
            referenceNote = "Offline Knowledge Base • Unmatched query fallback"
        )
        AssistantLanguage.HINDI -> OfflineAssistantResult(
            answer = "ऑफ़लाइन मोड में इन विषयों पर मार्गदर्शन उपलब्ध है: आग (Fire), बाढ़ (Flood), भूकंप (Earthquake), मेडिकल (Medical), हॉस्टल निकासी, चक्रवात (Cyclone), सहेजे गए आश्रय, आपातकालीन नंबर (112)।\nआपकी विशिष्ट जानकारी अभी ऑफ़लाइन उपलब्ध नहीं है। तत्काल खतरे में 112 पर कॉल करें।",
            referenceNote = "Offline Knowledge Base • Unmatched query fallback"
        )
        AssistantLanguage.ENGLISH -> OfflineAssistantResult(
            answer = "Offline RESQ ASSIST covers: Fire, Flood, Earthquake, Medical First Aid, Hostel Evacuation, Cyclone, Saved Shelters, and Emergency Contacts (112).\nSpecific live field details for your query are unavailable offline. In any immediate danger, call 112 or trigger RESQ SOS.",
            referenceNote = "Offline Knowledge Base • Conservative fallback"
        )
    }
}
