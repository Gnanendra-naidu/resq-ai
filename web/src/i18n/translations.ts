import type { AssistantLanguage } from "../types/resq";

export interface UiStrings {
  appTagline: string;
  online: string;
  offlineFirst: string;
  demoMode: string;
  sos: string;
  nav: {
    home: string;
    maps: string;
    assist: string;
    mesh: string;
    compass: string;
    logistics: string;
    academy: string;
    sos: string;
    profile: string;
  };
  auth: {
    heroTitlePrefix: string;
    heroTitleHighlight: string;
    heroTitleSuffix: string;
    heroSubtitle: string;
    instantDemo: string;
    welcomeBack: string;
    createAccount: string;
    signIn: string;
    connecting: string;
    emailLabel: string;
    passwordLabel: string;
    fullNameLabel: string;
    districtLabel: string;
    newToResq: string;
    alreadyHaveAccount: string;
  };
  dashboard: {
    supplyPulse: string;
    supplySub: string;
    food: string;
    water: string;
    medKits: string;
    hubs: string;
    pending: string;
    deliveries: string;
    weatherWatch: string;
    activeEmergencies: string;
    exploreMap: string;
    aiSwarmTitle: string;
    needsApproval: string;
    compassTitle: string;
    compassSub: string;
    logisticsTitle: string;
    academyTitle: string;
    academySub: string;
    sosTitle: string;
    sosSub: string;
  };
  maps: {
    searchPlaceholder: string;
    locate: string;
    compass: string;
    allCritical: string;
    shelters: string;
    hospitals: string;
    highGround: string;
    waterFood: string;
    policeFire: string;
    reset: string;
    directions: string;
    routing: string;
    liveRoute: string;
  };
  assist: {
    title: string;
    onlineAi: string;
    backendRules: string;
    offlineKb: string;
    indiaSos: string;
    placeholder: string;
    listening: string;
    thinking: string;
    welcomeMsg: string;
    quickTopics: string[];
  };
  mesh: {
    title: string;
    aboutMesh: string;
    hideGuide: string;
    simTab: string;
    radioTab: string;
    simulateFlood: string;
    resetTopology: string;
  };
  sosPage: {
    sendSos: string;
    confirmTitle: string;
    cancel: string;
    confirmSend: string;
    emergencyDetails: string;
    queueTitle: string;
    meshRelayCheck: string;
  };
  profile: {
    signOut: string;
    backendTitle: string;
    supabaseTitle: string;
    geoConsent: string;
    testBtn: string;
    saveSupabaseBtn: string;
  };
  academy: {
    title: string;
    hostelTitle: string;
    saveOffline: string;
    savedOffline: string;
    readGuide: string;
    hideGuide: string;
  };
  logistics: {
    createTitle: string;
    submitSwarm: string;
    requestsTab: string;
    inventoryTab: string;
    deliveriesTab: string;
    approveDispatch: string;
  };
  compass: {
    title: string;
    destinationLabel: string;
    bearingTitle: string;
    unavailableTitle: string;
  };
}

export const TRANSLATIONS: Record<AssistantLanguage, UiStrings> = {
  en: {
    appTagline: "Rescue. Respond. Reconnect.",
    online: "Online",
    offlineFirst: "Offline-First",
    demoMode: "DEMO MODE",
    sos: "SOS",
    nav: {
      home: "Feed",
      maps: "Maps",
      assist: "Assist",
      mesh: "Mesh",
      compass: "Compass",
      logistics: "Logistics",
      academy: "Academy",
      sos: "SOS",
      profile: "Profile"
    },
    auth: {
      heroTitlePrefix: "Coordinate relief with ",
      heroTitleHighlight: "zero clutter",
      heroTitleSuffix: ", online or offline.",
      heroSubtitle:
        "Built for rapid crisis response—combining MapLibre emergency hubs, offline-first SOS queues, a 7-agent logistics swarm, and multilingual safety assistance.",
      instantDemo: "Instant Demo Access — Tap a Role",
      welcomeBack: "Welcome back",
      createAccount: "Create account",
      signIn: "Sign In",
      connecting: "Connecting...",
      emailLabel: "Email address",
      passwordLabel: "Password",
      fullNameLabel: "Full Name",
      districtLabel: "District",
      newToResq: "New to RESQ AI?",
      alreadyHaveAccount: "Already have an account?"
    },
    dashboard: {
      supplyPulse: "Relief Supply Pulse",
      supplySub: "Real-time cached stock across active centers",
      food: "Food",
      water: "Water",
      medKits: "Med Kits",
      hubs: "Hubs",
      pending: "Pending",
      deliveries: "Deliveries",
      weatherWatch: "Weather Watch",
      activeEmergencies: "Active Emergencies",
      exploreMap: "Explore Map →",
      aiSwarmTitle: "AI Multi-Agent Swarm (7 Agents)",
      needsApproval: "NEEDS HUMAN ADMIN APPROVAL",
      compassTitle: "RESQ Compass",
      compassSub: "Live bearing & sensors",
      logisticsTitle: "RESQ Logistics",
      academyTitle: "RESQ Academy",
      academySub: "Hostel & safety guides",
      sosTitle: "Emergency SOS",
      sosSub: "Confirm & queue alert"
    },
    maps: {
      searchPlaceholder: "Search hospitals, shelters, high-ground, water, rescue...",
      locate: "Locate",
      compass: "Compass",
      allCritical: "All Critical",
      shelters: "Shelters & Camps",
      hospitals: "Hospitals & Trauma",
      highGround: "High-Ground & Evac",
      waterFood: "Water & Food",
      policeFire: "Police, Fire & Rescue",
      reset: "Reset",
      directions: "Directions",
      routing: "Routing...",
      liveRoute: "Live Road Route"
    },
    assist: {
      title: "RESQ ASSIST",
      onlineAi: "Online Backend AI Connected",
      backendRules: "Backend Smart Safety Rules Active",
      offlineKb: "Offline Safety Knowledge Base",
      indiaSos: "INDIA SOS: 112",
      placeholder: "Message RESQ ASSIST (EN / TE / HI)...",
      listening: "Listening...",
      thinking: "Thinking...",
      welcomeMsg:
        "RESQ ASSIST ready. Works online and offline using verified safety rules (English, Telugu, Hindi). In any urgent emergency in India, call 112 immediately.",
      quickTopics: ["Hi / Help", "CPR & First Aid", "Fire", "Flood", "Earthquake", "RESQ MESH", "How SOS Works", "Emergency 112"]
    },
    mesh: {
      title: "RESQ MESH",
      aboutMesh: "About Mesh",
      hideGuide: "Hide Mesh Guide",
      simTab: "100-Node Topology Simulator",
      radioTab: "Peer Status & SOS Relay Queue",
      simulateFlood: "Simulate SOS Flood",
      resetTopology: "Reset Topology"
    },
    sosPage: {
      sendSos: "SEND SOS",
      confirmTitle: "Confirm Emergency SOS",
      cancel: "Cancel",
      confirmSend: "Confirm & Send SOS",
      emergencyDetails: "Emergency Details",
      queueTitle: "SOS Queue & History",
      meshRelayCheck: "Also queue packet in RESQ MESH"
    },
    profile: {
      signOut: "Switch Role / Sign Out",
      backendTitle: "Backend API Server (SQLite / Supabase Postgres)",
      supabaseTitle: "Direct Supabase Connection (Public Anon Key + RLS)",
      geoConsent: "Share Browser Geolocation on SOS",
      testBtn: "Test",
      saveSupabaseBtn: "Save & Test Supabase"
    },
    academy: {
      title: "RESQ Academy",
      hostelTitle: "Verified Hostel & Campus Safety Maps",
      saveOffline: "Save Offline",
      savedOffline: "Saved Offline",
      readGuide: "Read Guide",
      hideGuide: "Hide Guide"
    },
    logistics: {
      createTitle: "Create Relief Supply Request (AI Agent Staged)",
      submitSwarm: "Submit to AI Swarm",
      requestsTab: "Supply Requests",
      inventoryTab: "Inventory",
      deliveriesTab: "Deliveries",
      approveDispatch: "Admin Approve & Dispatch"
    },
    compass: {
      title: "RESQ Digital Compass",
      destinationLabel: "Destination Relief Center",
      bearingTitle: "GPS Destination Bearing",
      unavailableTitle: "Hardware Magnetometer Unavailable"
    }
  },
  te: {
    appTagline: "రక్షించండి. స్పందించండి. కలపండి.",
    online: "ఆన్‌లైన్",
    offlineFirst: "ఆఫ్‌లైన్ మోడ్",
    demoMode: "డెమో మోడ్",
    sos: "SOS",
    nav: {
      home: "హోమ్",
      maps: "మ్యాప్స్",
      assist: "అసిస్ట్",
      mesh: "మెష్",
      compass: "కంపాస్",
      logistics: "సరఫరా",
      academy: "అకాడమీ",
      sos: "SOS",
      profile: "ప్రొఫైల్"
    },
    auth: {
      heroTitlePrefix: "విపత్తు సహాయాన్ని ",
      heroTitleHighlight: "సులభంగా సమన్వయం",
      heroTitleSuffix: " చేయండి — ఆన్‌లైన్ లేదా ఆఫ్‌లైన్.",
      heroSubtitle:
        "అత్యవసర ప్రతిస్పందన కోసం MapLibre సహాయ కేంద్రాలు, ఆఫ్‌లైన్ SOS క్యూ, 7-ఏజెంట్ లాజిస్టిక్స్ మరియు తెలుగు/హిందీ/ఇంగ్లీష్ భద్రతా సహాయం.",
      instantDemo: "తక్షణ డెమో ప్రవేశం — ఒక పాత్రను ఎంచుకోండి",
      welcomeBack: "స్వాగతం",
      createAccount: "ఖాతా సృష్టించండి",
      signIn: "సైన్ ఇన్",
      connecting: "కనెక్ట్ అవుతోంది...",
      emailLabel: "ఇమెయిల్ చిరునామా",
      passwordLabel: "పాస్‌వర్డ్",
      fullNameLabel: "పూర్తి పేరు",
      districtLabel: "జిల్లా",
      newToResq: "RESQ AI కి కొత్తవారా?",
      alreadyHaveAccount: "ఇప్పటికే ఖాతా ఉందా?"
    },
    dashboard: {
      supplyPulse: "సహాయ సరఫరా స్థితి",
      supplySub: "కేంద్రాల వద్ద అందుబాటులో ఉన్న నిల్వలు",
      food: "ఆహారం",
      water: "నీరు",
      medKits: "మెడికల్ కిట్లు",
      hubs: "కేంద్రాలు",
      pending: "పెండింగ్",
      deliveries: "డెలివరీలు",
      weatherWatch: "వాతావరణ హెచ్చరిక",
      activeEmergencies: "ప్రస్తుత అత్యవసరాలు",
      exploreMap: "మ్యాప్ చూడండి →",
      aiSwarmTitle: "AI మల్టీ-ఏజెంట్ స్వార్మ్ (7 ఏజెంట్లు)",
      needsApproval: "అడ్మిన్ ఆమోదం అవసరం",
      compassTitle: "RESQ కంపాస్",
      compassSub: "దిశ & సెన్సార్లు",
      logisticsTitle: "RESQ సరఫరా",
      academyTitle: "RESQ అకాడమీ",
      academySub: "హాస్టల్ & భద్రతా గైడ్లు",
      sosTitle: "అత్యవసర SOS",
      sosSub: "హెచ్చరిక పంపండి"
    },
    maps: {
      searchPlaceholder: "ఆసుపత్రులు, ఆశ్రయాలు, ఎత్తైన ప్రదేశాలు, నీరు వెతకండి...",
      locate: "నా స్థానం",
      compass: "కంపాస్",
      allCritical: "అన్నీ",
      shelters: "ఆశ్రయాలు & శిబిరాలు",
      hospitals: "ఆసుపత్రులు",
      highGround: "ఎత్తైన ప్రదేశాలు",
      waterFood: "నీరు & ఆహారం",
      policeFire: "పోలీస్ & ఫైర్",
      reset: "రీసెట్",
      directions: "మార్గం చూపించు",
      routing: "లెక్కిస్తోంది...",
      liveRoute: "లైవ్ రోడ్ మార్గం"
    },
    assist: {
      title: "RESQ అసిస్ట్",
      onlineAi: "ఆన్‌లైన్ AI కనెక్ట్ అయింది",
      backendRules: "బ్యాకెండ్ భద్రతా నియమాలు సిద్ధం",
      offlineKb: "ఆఫ్‌లైన్ భద్రతా విజ్ఞానం",
      indiaSos: "భారత్ SOS: 112",
      placeholder: "ప్రశ్న అడగండి (తెలుగు / EN / HI)...",
      listening: "వింటోంది...",
      thinking: "ఆలోచిస్తోంది...",
      welcomeMsg:
        "RESQ ASSIST సిద్ధంగా ఉంది. తెలుగు, ఇంగ్లీష్, హిందీ భాషల్లో ఆన్‌లైన్ మరియు ఆఫ్‌లైన్ భద్రతా సూచనలు అందిస్తుంది. అత్యవసరమైతే 112 కు కాల్ చేయండి.",
      quickTopics: ["హలో / సహాయం", "CPR & ఫస్ట్ ఎయిడ్", "అగ్ని (Fire)", "వరద (Flood)", "భూకంపం", "RESQ MESH", "SOS ఎలా పనిచేస్తుంది", "అత్యవసర 112"]
    },
    mesh: {
      title: "RESQ మెష్",
      aboutMesh: "మెష్ గురించి",
      hideGuide: "గైడ్ దాచు",
      simTab: "100-నోడ్ సిమ్యులేటర్",
      radioTab: "పీర్ స్థితి & SOS క్యూ",
      simulateFlood: "SOS ఫ్లడ్ పరీక్ష",
      resetTopology: "రీసెట్ చేయండి"
    },
    sosPage: {
      sendSos: "SOS పంపండి",
      confirmTitle: "అత్యవసర SOS నిర్ధారించండి",
      cancel: "రద్దు",
      confirmSend: "నిర్ధారించి పంపండి",
      emergencyDetails: "అత్యవసర వివరాలు",
      queueTitle: "SOS క్యూ & చరిత్ర",
      meshRelayCheck: "RESQ MESH లో కూడా పంపండి"
    },
    profile: {
      signOut: "రోల్ మార్చు / సైన్ అవుట్",
      backendTitle: "బ్యాకెండ్ API సర్వర్ (SQLite / Supabase)",
      supabaseTitle: "డైరెక్ట్ Supabase కనెక్షన్",
      geoConsent: "SOS పై GPS స్థానాన్ని పంచుకోండి",
      testBtn: "పరీక్షించు",
      saveSupabaseBtn: "Supabase సేవ్ & పరీక్షించు"
    },
    academy: {
      title: "RESQ అకాడమీ",
      hostelTitle: "ధృవీకరించబడిన హాస్టల్ భద్రతా మ్యాప్లు",
      saveOffline: "ఆఫ్‌లైన్ సేవ్",
      savedOffline: "ఆఫ్‌లైన్ సేవ్ అయింది",
      readGuide: "గైడ్ చదవండి",
      hideGuide: "గైడ్ మూసివేయి"
    },
    logistics: {
      createTitle: "సరఫరా అభ్యర్థన సృష్టించండి",
      submitSwarm: "AI స్వార్మ్‌కు పంపండి",
      requestsTab: "అభ్యర్థనలు",
      inventoryTab: "నిల్వలు",
      deliveriesTab: "డెలివరీలు",
      approveDispatch: "అడ్మిన్ ఆమోదించు & పంపు"
    },
    compass: {
      title: "RESQ డిజిటల్ కంపాస్",
      destinationLabel: "గమ్యస్థాన సహాయ కేంద్రం",
      bearingTitle: "GPS గమ్యస్థాన దిశ",
      unavailableTitle: "కంపాస్ సెన్సార్ అందుబాటులో లేదు"
    }
  },
  hi: {
    appTagline: "बचाएं। प्रतिक्रिया दें। फिर से जोड़ें।",
    online: "ऑनलाइन",
    offlineFirst: "ऑफ़लाइन मोड",
    demoMode: "डेमो मोड",
    sos: "SOS",
    nav: {
      home: "फ़ीड",
      maps: "मैप्स",
      assist: "असिस्ट",
      mesh: "मेश",
      compass: "कंपास",
      logistics: "आपूर्ति",
      academy: "अकादमी",
      sos: "SOS",
      profile: "प्रोफ़ाइल"
    },
    auth: {
      heroTitlePrefix: "बिना किसी उलझन के ",
      heroTitleHighlight: "राहत समन्वय",
      heroTitleSuffix: " करें — ऑनलाइन या ऑफ़लाइन।",
      heroSubtitle:
        "त्वरित आपदा प्रतिक्रिया के लिए MapLibre राहत केंद्र, ऑफ़लाइन SOS कतार, 7-एजेंट लॉजिस्टिक्स और बहुभाषी सुरक्षा सहायता।",
      instantDemo: "त्वरित डेमो एक्सेस — एक भूमिका चुनें",
      welcomeBack: "वापसी पर स्वागत है",
      createAccount: "खाता बनाएं",
      signIn: "साइन इन",
      connecting: "कनेक्ट हो रहा है...",
      emailLabel: "ईमेल पता",
      passwordLabel: "पासवर्ड",
      fullNameLabel: "पूरा नाम",
      districtLabel: "ज़िला",
      newToResq: "RESQ AI पर नए हैं?",
      alreadyHaveAccount: "पहले से खाता है?"
    },
    dashboard: {
      supplyPulse: "राहत आपूर्ति स्थिति",
      supplySub: "सक्रिय केंद्रों पर उपलब्ध स्टॉक",
      food: "भोजन",
      water: "पानी",
      medKits: "मेडिकल किट",
      hubs: "केंद्र",
      pending: "लंबित",
      deliveries: "डिलीवरी",
      weatherWatch: "मौसम चेतावनी",
      activeEmergencies: "सक्रिय आपात स्थितियां",
      exploreMap: "मैप देखें →",
      aiSwarmTitle: "AI मल्टी-एजेंट स्वार्म (7 एजेंट)",
      needsApproval: "एडमिन अनुमोदन आवश्यक",
      compassTitle: "RESQ कंपास",
      compassSub: "दिशा और सेंसर",
      logisticsTitle: "RESQ लॉजिस्टिक्स",
      academyTitle: "RESQ अकादमी",
      academySub: "हॉस्टल और सुरक्षा गाइड",
      sosTitle: "आपातकालीन SOS",
      sosSub: "अलर्ट भेजें"
    },
    maps: {
      searchPlaceholder: "अस्पताल, आश्रय, ऊंचे स्थान, पानी, बचाव खोजें...",
      locate: "मेरा स्थान",
      compass: "कंपास",
      allCritical: "सभी प्रमुख",
      shelters: "आश्रय और शिविर",
      hospitals: "अस्पताल और ट्रॉमा",
      highGround: "ऊंचे सुरक्षित स्थान",
      waterFood: "पानी और भोजन",
      policeFire: "पुलिस, फायर और बचाव",
      reset: "रीसेट",
      directions: "रास्ता देखें",
      routing: "रूट बन रहा है...",
      liveRoute: "लाइव सड़क मार्ग"
    },
    assist: {
      title: "RESQ असिस्ट",
      onlineAi: "ऑनलाइन AI कनेक्टेड",
      backendRules: "बैकएंड स्मार्ट सुरक्षा नियम सक्रिय",
      offlineKb: "ऑफ़लाइन सुरक्षा ज्ञानकोष",
      indiaSos: "भारत SOS: 112",
      placeholder: "सवाल लिखें (हिन्दी / EN / TE)...",
      listening: "सुन रहा है...",
      thinking: "सोच रहा है...",
      welcomeMsg:
        "RESQ ASSIST तैयार है। हिंदी, अंग्रेजी और तेलुगु में ऑनलाइन और ऑफ़लाइन सुरक्षा मार्गदर्शन देता है। आपात स्थिति में तुरंत 112 पर कॉल करें।",
      quickTopics: ["नमस्ते / मदद", "CPR और प्राथमिक चिकित्सा", "आग (Fire)", "बाढ़ (Flood)", "भूकंप", "RESQ MESH", "SOS कैसे काम करता है", "आपातकालीन 112"]
    },
    mesh: {
      title: "RESQ मेश",
      aboutMesh: "मेश के बारे में",
      hideGuide: "गाइड छुपाएं",
      simTab: "100-नोड टोपोलॉजी सिम्युलेटर",
      radioTab: "पीयर स्थिति और SOS कतार",
      simulateFlood: "SOS फ्लड चलाएं",
      resetTopology: "रीसेट करें"
    },
    sosPage: {
      sendSos: "SOS भेजें",
      confirmTitle: "आपातकालीन SOS की पुष्टि करें",
      cancel: "रद्द करें",
      confirmSend: "पुष्टि करें और भेजें",
      emergencyDetails: "आपातकालीन विवरण",
      queueTitle: "SOS कतार और इतिहास",
      meshRelayCheck: "RESQ MESH में भी पैकेट कतार में जोड़ें"
    },
    profile: {
      signOut: "भूमिका बदलें / साइन आउट",
      backendTitle: "बैकएंड API सर्वर (SQLite / Supabase)",
      supabaseTitle: "डायरेक्ट Supabase कनेक्शन",
      geoConsent: "SOS के साथ GPS स्थान साझा करें",
      testBtn: "जांचें",
      saveSupabaseBtn: "Supabase सेव और जांचें"
    },
    academy: {
      title: "RESQ अकादमी",
      hostelTitle: "सत्यापित हॉस्टल और कैंपस सुरक्षा मैप्स",
      saveOffline: "ऑफ़लाइन सहेजें",
      savedOffline: "ऑफ़लाइन सहेजा गया",
      readGuide: "गाइड पढ़ें",
      hideGuide: "गाइड छुपाएं"
    },
    logistics: {
      createTitle: "राहत आपूर्ति अनुरोध बनाएं",
      submitSwarm: "AI स्वार्म को भेजें",
      requestsTab: "अनुरोध",
      inventoryTab: "इन्वेंटरी",
      deliveriesTab: "डिलीवरी",
      approveDispatch: "एडमिन स्वीकृति और डिस्पैच"
    },
    compass: {
      title: "RESQ डिजिटल कंपास",
      destinationLabel: "गंतव्य राहत केंद्र",
      bearingTitle: "GPS गंतव्य दिशा",
      unavailableTitle: "कंपास सेंसर उपलब्ध नहीं है"
    }
  }
};
