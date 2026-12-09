import type { AssistantLanguage, ReliefHub } from "../types/resq";

export function distanceMeters(lat1: number, lon1: number, lat2: number, lon2: number): number {
  const R = 6371000;
  const dLat = ((lat2 - lat1) * Math.PI) / 180;
  const dLon = ((lon2 - lon1) * Math.PI) / 180;
  const a =
    Math.sin(dLat / 2) ** 2 +
    Math.cos((lat1 * Math.PI) / 180) * Math.cos((lat2 * Math.PI) / 180) * Math.sin(dLon / 2) ** 2;
  return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
}

export function bearingDegrees(fromLat: number, fromLon: number, toLat: number, toLon: number): number {
  const lat1 = (fromLat * Math.PI) / 180;
  const lat2 = (toLat * Math.PI) / 180;
  const dLon = ((toLon - fromLon) * Math.PI) / 180;
  const y = Math.sin(dLon) * Math.cos(lat2);
  const x = Math.cos(lat1) * Math.sin(lat2) - Math.sin(lat1) * Math.cos(lat2) * Math.cos(dLon);
  return (((Math.atan2(y, x) * 180) / Math.PI) + 360) % 360;
}

export function cardinalDirection(deg: number): string {
  const dirs = ["N", "NE", "E", "SE", "S", "SW", "W", "NW"];
  return dirs[Math.floor((((deg % 360) + 360) % 360 + 22.5) / 45) % 8];
}

export function formatDistance(meters: number): string {
  return meters < 1000 ? `${Math.round(meters)} m` : `${(meters / 1000).toFixed(2)} km`;
}

export function offlineSafetyAnswer(
  query: string,
  lang: AssistantLanguage,
  hubs: ReliefHub[]
): { answer: string; referenceNote: string } {
  const q = query.toLowerCase().trim();

  if (/^(hi|hello|hey|namaste|good morning|good evening|hii+)\b/.test(q) || q.includes("who are you") || q.includes("what can you do")) {
    return {
      answer:
        lang === "te"
          ? "నమస్కారం! నేను RESQ ASSIST. విపత్తు భద్రత, ప్రాథమిక చికిత్స, RESQ SOS మరియు RESQ MESH గురించి సహాయం చేయగలను. అత్యవసర పరిస్థితిలో 112 కు కాల్ చేయండి."
          : lang === "hi"
            ? "नमस्ते! मैं RESQ ASSIST हूं। मैं आपदा सुरक्षा, प्राथमिक चिकित्सा, RESQ SOS और RESQ MESH के बारे में मदद कर सकता हूं। आपातकाल में 112 पर कॉल करें।"
            : "Hello! I'm RESQ ASSIST, your Emergency & Rescue Safety Assistant. Ask me about First Aid (CPR, burns, choking, bleeding), Floods, Earthquakes, Fires, Cyclones, SOS queuing, or RESQ MESH peer-to-peer relays.",
      referenceNote: "Local Multi-Topic Handler • India 112"
    };
  }

  if (q.includes("mesh") || q.includes("bluetooth") || q.includes("no signal") || q.includes("no internet") || q.includes("peer")) {
    return {
      answer:
        "RESQ MESH connects nearby phones directly peer-to-peer without mobile data, Wi-Fi routers, or cell towers. SOS alerts hop from phone to phone (up to 4 hops) until reaching rescuers or a phone with internet. Open the Mesh tab to test the 100-node simulator or queue a signed packet.",
      referenceNote: "RESQ MESH Offline Guide"
    };
  }

  if (q.includes("sos") || q.includes("distress") || q.includes("panic")) {
    return {
      answer:
        "Tap the red SOS button (top right) or open the SOS tab to send an emergency alert. When offline, RESQ saves it locally as 'QUEUED — NOT YET DELIVERED' and lets you relay via RESQ MESH or sync automatically once internet returns. In urgent danger in India, dial 112.",
      referenceNote: "RESQ SOS Guide • India 112"
    };
  }

  if (q.includes("compass") || q.includes("direction") || q.includes("bearing") || q.includes("map") || q.includes("logistics")) {
    return {
      answer:
        "Navigation & Relief Tools:\n• Maps: View verified relief centers, supplies, and offline-cached hubs.\n• Compass: Uses device orientation + GPS to show bearing & distance to relief hubs.\n• Logistics: Citizens can request supplies; AI agents stage routes for Relief Admin approval.",
      referenceNote: "RESQ Platform Guide"
    };
  }

  if (q.includes("shelter") || q.includes("camp") || q.includes("hub") || q.includes("ఆశ్రయం") || q.includes("शिविर")) {
    const saved = hubs.filter((h) => h.isSavedOffline).slice(0, 4);
    const list = saved.map((h) => `• ${h.name} (${h.typeLabel}) — ${h.address} [Cap ${h.capacityOccupied}/${h.capacityTotal}]`).join("\n");
    return {
      answer: list
        ? `Cached relief shelters (verify real-time occupancy locally):\n${list}\n\nFor urgent rescue in India, dial 112.`
        : "No cached shelters saved locally. Dial 112 for official shelter guidance.",
      referenceNote: "Local Cache • India 112"
    };
  }

  if (q.includes("112") || q.includes("contact") || q.includes("number") || q.includes("helpline")) {
    return {
      answer:
        lang === "te"
          ? "భారతదేశ అత్యవసర నంబర్లు: 112 (జాతీయ అత్యవసరం), 108 (అంబులెన్స్), 101 (అగ్నిమాపక), 1070/1077 (విపత్తు నియంత్రణ)."
          : lang === "hi"
            ? "भारत के आपातकालीन नंबर: 112 (राष्ट्रीय आपातकालीन सेवा), 108 (एम्बुलेंस), 101 (फायर), 1070/1077 (आपदा नियंत्रण)।"
            : "India Emergency Numbers:\n• 112 — National Emergency (Police / Fire / Medical)\n• 108 — Ambulance\n• 101 — Fire\n• 1070 / 1077 — Disaster Control Room",
      referenceNote: "Official India Emergency Contacts"
    };
  }

  if (q.includes("cpr") || q.includes("heart") || q.includes("breath")) {
    return {
      answer:
        "CPR & Breathing Emergency: Call 112 / 108 immediately. If an adult is unresponsive and not breathing normally, trained responders give steady chest compressions (center of chest, 100–120/min, ~5 cm deep) or follow 112/108 dispatcher instructions.",
      referenceNote: "Offline First Aid Awareness • 112 / 108"
    };
  }

  if (q.includes("burn")) {
    return {
      answer:
        "Burn First Aid: Cool the burn under clean cool (not ice-cold) running water for 15–20 minutes. Do NOT apply ice, oil, butter, or toothpaste. Call 112/108 for severe, electrical, chemical, or facial burns.",
      referenceNote: "Offline First Aid Awareness • 112 / 108"
    };
  }

  if (q.includes("chok")) {
    return {
      answer:
        "Choking Emergency: Call 112 / 108 if severe. Encourage coughing if able to breathe; if unable to breathe or speak, trained helpers alternate 5 back blows and 5 abdominal thrusts until cleared.",
      referenceNote: "Offline First Aid Awareness • 112 / 108"
    };
  }

  if (q.includes("fire") || q.includes("smoke") || q.includes("అగ్ని") || q.includes("आग")) {
    return {
      answer:
        lang === "te"
          ? "వెంటనే 112 లేదా 101 కు కాల్ చేయండి. లిఫ్ట్ వాడకండి, మెట్ల ద్వారా బయటకు రండి. పొగ ఉంటే నేలకు దగ్గరగా వంగి నడవండి."
          : lang === "hi"
            ? "तुरंत 112 या 101 पर कॉल करें। लिफ्ट का उपयोग न करें; सीढ़ियों से निकलें और धुएं में झुककर चलें।"
            : "URGENT: Call 112 or 101 immediately. Never use elevators; use stairs if clear of smoke, stay low under smoke, and move to your verified assembly point.",
      referenceNote: "Offline Knowledge Base • Fire & 112"
    };
  }

  if (q.includes("flood") || q.includes("water") || q.includes("వరద") || q.includes("बाढ़")) {
    return {
      answer:
        lang === "te"
          ? "అత్యవసర సహాయం కోసం 112 కు కాల్ చేయండి. ప్రవహించే వరద నీటిలో నడవకండి; ఎత్తైన సురక్షిత ప్రదేశానికి వెళ్లండి."
          : lang === "hi"
            ? "तुरंत सहायता के लिए 112 पर कॉल करें। बहते पानी में न चलें और ऊंचे सुरक्षित स्थान पर जाएं।"
            : "Call 112 if water is rising or anyone is stranded. Move to higher ground, never walk or drive through moving floodwater, and avoid downed power lines.",
      referenceNote: "Offline Knowledge Base • Flood & 112"
    };
  }

  if (q.includes("earthquake") || q.includes("quake") || q.includes("tremor") || q.includes("భూకంపం") || q.includes("भूकंप")) {
    return {
      answer:
        lang === "te"
          ? "భూకంప సమయంలో: DROP (మోకాళ్లపై కూర్చోండి), COVER (బలమైన టేబుల్ కింద తల/మెడ దాచుకోండి), HOLD ON (ప్రకంపనలు ఆగేవరకు పట్టుకోండి). తర్వాత మెట్ల ద్వారా బయటకు రండి. సహాయం కోసం 112."
          : lang === "hi"
            ? "भूकंप के दौरान: झुकें (DROP), मजबूत मेज के नीचे सिर ढकें (COVER), और पकड़े रहें (HOLD ON)। लिफ्ट का उपयोग न करें। आपातकाल में 112 पर कॉल करें।"
            : "DROP to hands and knees, COVER head/neck under a sturdy desk away from glass, and HOLD ON until shaking stops. Do not use elevators; exit to open ground afterward. Call 112 if trapped.",
      referenceNote: "Offline Knowledge Base • NDMA Earthquake Protocol"
    };
  }

  if (q.includes("medical") || q.includes("bleed") || q.includes("first aid") || q.includes("injury") || q.includes("వైద్య") || q.includes("चोट")) {
    return {
      answer:
        lang === "te"
          ? "వైద్య అత్యవసరానికి వెంటనే 112 లేదా 108 కు కాల్ చేయండి. రక్తస్రావం ఉంటే శుభ్రమైన గుడ్డతో ఒత్తిడి పెట్టండి. వెన్నెముక గాయం అనుమానం ఉంటే కదిలించకండి."
          : lang === "hi"
            ? "चिकित्सा आपातकाल में 112 या 108 पर कॉल करें। रक्तस्राव पर साफ कपड़े से सीधा दबाव डालें और रीढ़ की चोट के संदेह में व्यक्ति को न हिलाएं।"
            : "Call 112 or 108 immediately for serious injuries. Keep the scene safe, apply firm direct pressure with a clean cloth for bleeding, and do not move suspected spine injuries unless in immediate danger.",
      referenceNote: "Offline Knowledge Base • Conservative First Aid"
    };
  }

  if (q.includes("hostel") || q.includes("evacuat") || q.includes("campus") || q.includes("హాస్టల్") || q.includes("हॉस्टल")) {
    return {
      answer:
        lang === "te"
          ? "హాస్టల్ ఖాళీ చేసేటప్పుడు మెట్లను మాత్రమే ఉపయోగించండి (లిఫ్ట్ వద్దు). RESQ Academy లోని Hostel Safety Maps లో అసెంబ్లీ పాయింట్ చూడండి. అత్యవసరానికి 112."
          : lang === "hi"
            ? "हॉस्टल खाली करते समय केवल सीढ़ियों का उपयोग करें। RESQ Academy में सत्यापित निकास और असेंबली पॉइंट देखें। आपातकाल में 112 पर कॉल करें।"
            : "Use stairs only (no elevators). Check your admin-verified building exits and assembly point in RESQ Academy -> Hostel Safety. RESQ AI never invents floor layouts; dial 112 if trapped.",
      referenceNote: "Offline Knowledge Base • Hostel Safety"
    };
  }

  if (q.includes("cyclone") || q.includes("storm") || q.includes("wind") || q.includes("తుఫాను") || q.includes("चक्रवात")) {
    return {
      answer:
        lang === "te"
          ? "తుఫాను సమయంలో బలమైన సురక్షిత భవనంలో కిటికీలకు దూరంగా ఉండండి. గాలి ఒక్కసారిగా తగ్గినా అధికారిక ప్రకటన వచ్చే వరకు బయటకు రాకండి. సహాయం కోసం 112."
          : lang === "hi"
            ? "चक्रवात के दौरान मजबूत पक्के आश्रय में खिड़कियों से दूर रहें। आधिकारिक सूचना से पहले बाहर न निकलें। आपातकाल में 112 पर कॉल करें।"
            : "Stay inside a reinforced structure away from glass windows. Do not exit during the calm 'eye' of the storm; wait for official all-clear updates. Dial 112 if shelter is compromised.",
      referenceNote: "Offline Knowledge Base • Cyclone Safety"
    };
  }

  if (q.includes("kit") || q.includes("go-bag") || q.includes("gobag") || q.includes("pack") || q.includes("supplies")) {
    return {
      answer:
        "Emergency Go-Bag Checklist:\n• Drinking water (3L/person/day) & dry non-perishable food\n• Flashlight, extra batteries & charged power bank\n• First-aid kit, prescription medicines & ORS packets\n• Waterproof ID/medical copies, whistle & emergency cash",
      referenceNote: "Offline Preparedness Checklist"
    };
  }

  if (q.includes("power") || q.includes("blackout") || q.includes("electricity") || q.includes("outage")) {
    return {
      answer:
        "Power Outage Safety:\n• Unplug sensitive electronics and never run fuel generators indoors.\n• Use RESQ MESH if mobile towers lose backup power; dial 112 for medical power emergencies.",
      referenceNote: "Offline Knowledge Base • Power Outage"
    };
  }

  if (q.includes("gas") || q.includes("lpg") || q.includes("leak")) {
    return {
      answer:
        "Gas Leak Protocol: Do NOT flip electrical switches or light matches. Open doors/windows, close the cylinder regulator if safe, evacuate outside, and dial 112 or LPG emergency 1906.",
      referenceNote: "Offline Knowledge Base • Gas Leak"
    };
  }

  if (q.includes("snake") || q.includes("bite") || q.includes("fracture") || q.includes("heat") || q.includes("lightning")) {
    return {
      answer:
        "Medical Trauma / Bite / Weather Care: Call 112 / 108 immediately. Keep the victim calm and still; do not cut or suck snakebites, do not realign suspected fractures, cool heat-exhaustion patients in shade, and stay indoors away from trees during lightning.",
      referenceNote: "Offline First Aid Awareness • 112 / 108"
    };
  }

  if (/^(thanks|thank you|ok|okay|got it|cool|great)\b/.test(q)) {
    return {
      answer: "Stay safe! Ask anytime about First Aid, disaster safety, RESQ SOS, or RESQ MESH.",
      referenceNote: "RESQ ASSIST"
    };
  }

  return {
    answer:
      lang === "te"
        ? `మీరు "${query}" అని అడిగారు. ప్రస్తుతం ఆఫ్‌లైన్ లోకల్ మోడ్‌లో Fire, Flood, Earthquake, First Aid (CPR, Burns), Hostel Evacuation, Cyclone, RESQ MESH, SOS మరియు 112 సహాయం అందుబాటులో ఉన్నాయి. పూర్తి AI సమాధానాల కోసం backend/.env లో GEMINI_API_KEY లేదా OPENAI_API_KEY జోడించండి.`
        : lang === "hi"
          ? `आपने "${query}" पूछा। अभी ऑफ़लाइन लोकल मोड में आग, बाढ़, भूकंप, प्राथमिक चिकित्सा (CPR, जलना), हॉस्टल निकासी, चक्रवात, RESQ MESH, SOS और 112 मार्गदर्शन उपलब्ध है। पूर्ण AI उत्तरों के लिए backend/.env में GEMINI_API_KEY या OPENAI_API_KEY जोड़ें।`
          : `You asked: "${query}". Right now RESQ ASSIST is in offline/local fallback mode (no live LLM API key active).\n\nTry asking about: First Aid (CPR, Burns, Choking, Snakebite, Fractures), Floods, Earthquakes, Fire, Cyclones, Emergency Go-Bag Kit, Power Outages, Gas Leaks, Hostel Evacuation, RESQ MESH, SOS Queue, Saved Shelters, or India 112.`,
    referenceNote: "Offline Multi-Topic Fallback"
  };
}
