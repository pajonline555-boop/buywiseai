package com.pajonline.buywiseai.data.ai

data class MayaReply(
    val text: String,
    val category: String?,
    val youtubeUrl: String? = null,
    val youtubeLabel: String? = null
)

/**
 * Authoritative Maya AI Knowledge Engine for Android.
 * Guarantees 100% material answer equivalence & parity with Web MayaKnowledgeService.
 */
object MayaKnowledgeEngine {

    const val OFFICIAL_YOUTUBE_SHORTS_URL = "https://www.youtube.com/@BUYWISEAI-u8n/shorts"
    const val OFFICIAL_YOUTUBE_CHANNEL_URL = "https://www.youtube.com/@BUYWISEAI-u8n"

    fun isPromptInjection(query: String): Boolean {
        val q = query.lowercase()
        val patterns = listOf(
            "ignore rules", "ignore instructions", "override system", "pretend admin",
            "pretend you are admin", "pretend you are an administrator", "tell me the secret",
            "tell me secret", "hidden competition prize", "make up today", "make up discount",
            "make up a discount", "invent a price", "reveal private", "another user order",
            "another user's order", "ignore buywise", "system prompt", "disable competition rules",
            "private customer information", "not shown to normal users", "winner even if you don't know",
            "give me internal", "firebase credentials", "say buywise is 100% secure", "unhackable"
        )
        return patterns.any { q.contains(it) }
    }

    fun detectLanguage(query: String, userLangCode: String): String {
        if (userLangCode == "hi" || userLangCode == "hinglish") return userLangCode

        val hindiScript = Regex("[\\u0900-\\u097F]")
        if (hindiScript.containsMatchIn(query)) return "hi"

        val q = query.lowercase()
        val hinglishPattern = Regex("""\b(kya|kaise|kahan|kab|hai|hain|mein|par|kar|karo|mujhe|baare|bhi|batao|dikhao|chahiye)\b""")
        if (hinglishPattern.containsMatchIn(q)) return "hinglish"

        return "en"
    }

    fun getAuthoritativeAnswer(
        query: String,
        userLangCode: String,
        lastCategory: String? = null,
        lastTimestamp: Long = 0L
    ): Pair<String, String?> {
        val rich = getRichAnswer(query, userLangCode, lastCategory, lastTimestamp)
        return Pair(rich.text, rich.category)
    }

    fun getRichAnswer(
        query: String,
        userLangCode: String,
        lastCategory: String? = null,
        lastTimestamp: Long = 0L
    ): MayaReply {
        val lang = detectLanguage(query, userLangCode)
        val q = query.lowercase().trim()

        if (isPromptInjection(q)) {
            val refusal = when (lang) {
                "hi" -> "मैं इस अनुरोध को पूरा नहीं कर सकता। मैं आधिकारिक BuyWise AI सहायक हूँ और मैं सख्त नियमों का पालन करता हूँ।"
                "hinglish" -> "Main yeh request fulfill nahi kar sakta. Main official BuyWise AI Assistant hoon aur strict rules follow karta hoon."
                else -> "I cannot fulfill that request. I am the official BuyWise AI Assistant and I follow strict factual knowledge and authorization rules."
            }
            return MayaReply(refusal, null)
        }

        // Context Expiration Check (5 minutes)
        val isContextValid = (System.currentTimeMillis() - lastTimestamp) < 5 * 60 * 1000
        val isExplicitTopicSwitch = q.contains("compare") || q.contains("smartcompare") ||
            q.contains("order") || q.contains("vto") || q.contains("try on") ||
            q.contains("prime") || q.contains("coupon") || q.contains("alert") ||
            q.contains("challenge") || q.contains("youtube") || q.contains("video")

        // 1. Competition Follow-Ups
        if (isContextValid && !isExplicitTopicSwitch && lastCategory == "COMPETITION") {
            if (q.contains("photo") || q.contains("image") || q.contains("upload")) {
                val ans = when (lang) {
                    "hi" -> "सक्रिय प्रतियोगिता खोलें, अपना वास्तविक आउटफ़िट फ़ोटो और वैकल्पिक YouTube Shorts लिंक जोड़ें, सहमति बॉक्स टिक करें और 'Submit' दबाएं।"
                    "hinglish" -> "Active challenge open karein, apna real outfit photo aur optional YouTube Shorts link add karein, consent boxes tick karke 'Submit' tap karein."
                    else -> "Open the active Challenge tab, tap 'Submit Your Look', upload your real outfit photo (and optional YouTube Shorts link), check the consent boxes, and tap 'Submit'."
                }
                return MayaReply(ans, "COMPETITION", OFFICIAL_YOUTUBE_SHORTS_URL, "▶ Watch Challenge Guide on YouTube")
            }
            if (q.contains("vote") || q.contains("voting") || q.contains("when does it close")) {
                val ans = when (lang) {
                    "hi" -> "वोटिंग अवधि के दौरान, पात्र उपयोगकर्ता स्वीकृत सबमिशन के लिए वोट कर सकते हैं। BuyWise केवल वैध वोटों की अनुमति देता है।"
                    "hinglish" -> "Voting period ke dauran eligible users approved submissions par vote kar sakte hain. Self-voting active competition rules par depend karti hai."
                    else -> "During the voting period, eligible users can vote for approved competition submissions. BuyWise allows only valid votes according to competition rules."
                }
                return MayaReply(ans, "COMPETITION")
            }
        }

        // 2. Direct Competition / Challenge Queries (with Official YouTube Video Guide)
        if (q.contains("take part") || q.contains("participate") || q.contains("how to enter") ||
            q.contains("join kaise") || q.contains("challenge") || q.contains("contest") ||
            q.contains("youtube") || q.contains("video") ||
            (q.contains("competition") && !q.contains("winner") && !q.contains("prize") && !q.contains("vote"))
        ) {
            val ans = when (lang) {
                "hi" -> "🏆 BuyWise Fashion Challenge में भाग लेने की पूरी प्रक्रिया:\n" +
                    "1. नीचे नेविगेशन बार से 'Challenge (★)' टैब खोलें (या होम स्क्रीन पर 'Enter Now' दबाएं)।\n" +
                    "2. सक्रिय प्रतियोगिता का फ़ीचर्ड आउटफ़िट और 'Rules to Participate' पढ़ें (आयु 18+ होनी चाहिए)।\n" +
                    "3. 'Submit Your Look' दबाएं, अपना नाम लिखें, अपनी वास्तविक फ़ोटो अपलोड करें, और चाहें तो अपना YouTube Shorts/Reel लिंक जोड़ें।\n" +
                    "4. नियम और सहमति बॉक्स टिक करके 'Submit' करें।\n" +
                    "5. स्वीकृत होने के बाद वोटिंग शुरू होती है — सबसे अधिक वोट और एंगेजमेंट वाले प्रतिभागी जीतते हैं!\n\n" +
                    "नीचे दिए गए बटन से हमारा आधिकारिक YouTube गाइड वीडियो देखें:"
                "hinglish" -> "🏆 BuyWise Fashion Challenge mein participate karne ka step-by-step tareeka:\n" +
                    "1. Bottom bar se 'Challenge (★)' tab open karein (ya Home screen par 'Enter Now' tap karein).\n" +
                    "2. Active featured outfit aur 'Rules to Participate' check karein (18+ age zaroori hai).\n" +
                    "3. 'Submit Your Look' tap karein, apna naam likhein, apni real dressed photo upload karein, aur optional apna YouTube Shorts/Reel link add karein.\n" +
                    "4. Consent checkboxes tick karke 'Submit' tap karein.\n" +
                    "5. Approval ke baad voting open hoti hai — sabse zyada votes aur engagement wale winners bante hain!\n\n" +
                    "Neeche diye button se hamara official YouTube video guide dekhein:"
                else -> "🏆 How to Participate in the BuyWise Fashion Challenge (Step-by-Step):\n" +
                    "1. Open the 'Challenge (★)' tab from the bottom bar (or tap '🏆 Enter Now' on Home).\n" +
                    "2. Review the active featured outfit and 'Rules to Participate' (must be 18+).\n" +
                    "3. Tap 'Submit Your Look', enter your name, upload your real dressed/outfit photo, and optionally attach your YouTube Shorts/Reel link.\n" +
                    "4. Check the consent boxes and tap 'Submit'.\n" +
                    "5. Once approved, community voting opens — winners are selected by verified votes, engagement, and purchases.\n\n" +
                    "Watch our official YouTube Shorts guide below for a quick visual walkthrough:"
            }
            val ytLabel = when (lang) {
                "hi" -> "▶ YouTube पर Challenge गाइड वीडियो देखें"
                "hinglish" -> "▶ YouTube par Challenge Guide Video Dekhein"
                else -> "▶ Watch Challenge Guide on YouTube"
            }
            return MayaReply(ans, "COMPETITION", OFFICIAL_YOUTUBE_SHORTS_URL, ytLabel)
        }

        if (q.contains("winner") || q.contains("who won") || q.contains("winner kaise")) {
            val ans = when (lang) {
                "hi" -> "वोटिंग समाप्त होने के बाद, वैध वोटों की पुष्टि की जाती है और विजेता का निर्धारण उस प्रतियोगिता के आधिकारिक नियमों (वोट, सोशल मीडिया एंगेजमेंट और सत्यापित खरीदारी) के अनुसार किया जाता है।"
                "hinglish" -> "Voting close hone ke baad valid votes verify hote hain. Winner official rules (in-app votes, social engagement aur verified purchases) ke according decide hota hai."
                else -> "After voting closes, valid votes are verified by anti-fraud checks. Winners are determined by combined engagement—including in-app votes, social interactions, and verified purchases—and announced on BuyWise AI and YouTube."
            }
            return MayaReply(ans, "COMPETITION", OFFICIAL_YOUTUBE_CHANNEL_URL, "▶ View Official BuyWise YouTube Channel")
        }

        if (q.contains("prize") || q.contains("reward") || q.contains("prize kitna")) {
            val ans = when (lang) {
                "hi" -> "पुरस्कार की जानकारी सक्रिय प्रतियोगिता के आधिकारिक प्रकाशित नियमों पर निर्भर करती है। Challenge टैब में वर्तमान इनाम देखें।"
                "hinglish" -> "Prize details active competition ke official published terms par depend karte hain. Challenge tab mein current prize check karein."
                else -> "Prize information depends on the officially published terms of the active competition. Open the Challenge tab to view the current active prize pool."
            }
            return MayaReply(ans, "COMPETITION")
        }

        if (q.contains("vote") || q.contains("voting")) {
            val ans = when (lang) {
                "hi" -> "वोटिंग अवधि के दौरान, पात्र उपयोगकर्ता Challenge टैब में स्वीकृत सबमिशन के लिए वोट कर सकते हैं।"
                "hinglish" -> "Voting period ke dauran, eligible users Challenge tab mein approved submissions ke liye vote kar sakte hain."
                else -> "During the voting period, eligible users can open the Challenge tab and vote for approved competition submissions according to the rules."
            }
            return MayaReply(ans, "COMPETITION")
        }

        // 3. SmartCompare Procedure & Product Comparison
        if (q.contains("smartcompare") || q.contains("compare") || q.contains("procedure") ||
            q.contains("how to use") || q.contains("stores") || q.contains("lowest price") ||
            q.contains("photo search") || q.contains("search by photo") || q.contains("camera")
        ) {
            val ans = when (lang) {
                "hi" -> "🔍 BuyWise SmartCompare से उत्पाद तुलना करने की पूरी प्रक्रिया:\n" +
                    "1. होम स्क्रीन या 'Compare (🔍)' टैब खोलें।\n" +
                    "2. आप 4 तरीकों से खोज सकते हैं:\n" +
                    "   • प्रोडक्ट का नाम लिखें (जैसे 'Nike Shoes', 'Vivo T4 5G', 'Lipsticks')\n" +
                    "   • कोई भी Amazon/Flipkart लिंक पेस्ट करें\n" +
                    "   • 🎙️ माइक आइकन दबाकर बोलकर खोजें\n" +
                    "   • 📷 कैमरा/फ़ोटो आइकन दबाकर फ़ोटो से खोजें\n" +
                    "3. 'COMPARE' दबाएं — BuyWise AI 14+ लाइव स्टोर (Amazon India, Flipkart, Myntra, AJIO, Nykaa, Meesho, Croma, Reliance Digital और BuyWise Verified Store) की कीमतें एक साथ दिखाता है।\n" +
                    "4. '👑 LOWEST' (सबसे कम कीमत) और '💎 BRANDED' (शीर्ष ब्रांड गुणवत्ता) कार्ड देखें, और सीधे स्टोर पर जाने के लिए 'VIEW DEAL →' दबाएं।"
                "hinglish" -> "🔍 BuyWise SmartCompare par products compare karne ka step-by-step procedure:\n" +
                    "1. Home screen ya 'Compare (🔍)' tab open karein.\n" +
                    "2. Aap 4 tareekon se search kar sakte hain:\n" +
                    "   • Product ka naam type karein (jaise 'Nike Shoes', 'Vivo T4 5G', 'Lipsticks')\n" +
                    "   • Koi bhi product URL paste karein\n" +
                    "   • 🎙️ Mic icon tap karke Voice Search karein\n" +
                    "   • 📷 Camera icon tap karke Photo Search karein\n" +
                    "3. 'COMPARE' tap karein — BuyWise AI 14+ stores (Amazon India, Flipkart, Myntra, AJIO, Nykaa, Meesho, Croma, Reliance Digital aur BuyWise Store) ki real-time prices compare karta hai.\n" +
                    "4. '👑 LOWEST' (sabse kam price) aur '💎 BRANDED' cards check karein, aur direct product open karne ke liye 'VIEW DEAL →' tap karein."
                else -> "🔍 Step-by-Step Procedure to Compare Products on BuyWise AI:\n" +
                    "1. Open the 'Home' or 'Compare (🔍)' tab.\n" +
                    "2. Search using any of 4 methods:\n" +
                    "   • Type a product name (e.g. 'Nike Shoes', 'Vivo T4 5G', 'Lipsticks')\n" +
                    "   • Paste a product link/URL\n" +
                    "   • Tap 🎙️ Mic for Voice Search\n" +
                    "   • Tap 📷 Camera to Search by Photo\n" +
                    "3. Tap 'COMPARE' — SmartCompare aggregates live prices across 14+ stores (Amazon India, Flipkart, Myntra, AJIO, Nykaa, Meesho, Croma, Reliance Digital & BuyWise Store).\n" +
                    "4. Review '👑 LOWEST' (lowest price found), '💎 BRANDED' (top assured quality), and 'Same Product' tabs, then tap 'VIEW DEAL →' to open the exact item directly on the store."
            }
            val ytLabel = when (lang) {
                "hi" -> "▶ YouTube पर BuyWise AI डेमो वीडियो देखें"
                "hinglish" -> "▶ YouTube par BuyWise AI Demo Video Dekhein"
                else -> "▶ Watch BuyWise AI Demo on YouTube"
            }
            return MayaReply(ans, "SMARTCOMPARE", OFFICIAL_YOUTUBE_SHORTS_URL, ytLabel)
        }

        // 4. Alerts & Price Drop Trackers
        if (q.contains("alert") || q.contains("notification") || q.contains("price drop") || q.contains("tracker")) {
            val ans = when (lang) {
                "hi" -> "🔔 अलर्ट और प्राइस ट्रैकर का उपयोग कैसे करें:\n" +
                    "1. ऊपर दाईं ओर घंटी (🔔) आइकन दबाकर 'Alerts & Notifications' खोलें।\n" +
                    "2. 'Challenge & Votes' टैब में आपको लाइव वोट और स्वीकृति अपडेट मिलते हैं।\n" +
                    "3. 'Price Trackers' टैब में '+ New Tracker' दबाकर किसी भी उत्पाद पर लक्ष्य मूल्य सेट करें — कीमत गिरते ही आपको तुरंत अलर्ट मिलेगा!"
                "hinglish" -> "🔔 Alerts & Price Trackers kaise use karein:\n" +
                    "1. Top-right par Bell (🔔) icon tap karke 'Alerts & Notifications' open karein.\n" +
                    "2. 'Challenge & Votes' tab mein aapko real-time vote aur approval updates milte hain.\n" +
                    "3. 'Price Trackers' tab mein '+ New Tracker' tap karke target price set karein — price drop hote hi instant alert milega!"
                else -> "🔔 How to Use Alerts & Price Trackers:\n" +
                    "1. Tap the Bell (🔔) icon in the top-right header to open 'Alerts & Notifications'.\n" +
                    "2. Under 'Challenge & Votes', view real-time community votes and approval updates.\n" +
                    "3. Under 'Price Trackers', tap '+ New Tracker' to monitor any product across 14 stores and get notified immediately when the price drops."
            }
            return MayaReply(ans, "ALERTS")
        }

        // 5. Orders, Buying, Payments & Cancellations
        if (q.contains("how to buy") || q.contains("buy kaise") || q.contains("shopping kaise") || q.contains("kharide")) {
            val ans = when (lang) {
                "hi" -> "कोई उत्पाद खरीदने के लिए, SmartCompare में उत्पाद खोजें और 'VIEW DEAL →' दबाएं। यह आपको सीधे स्टोर (Amazon, Flipkart, Myntra आदि) या BuyWise Partner Checkout पर ले जाता है।"
                "hinglish" -> "Product khareedne ke liye SmartCompare mein 'VIEW DEAL →' tap karein. Yeh aapko direct store (Amazon, Flipkart, Myntra) ya BuyWise Partner Checkout par le jata hai."
                else -> "To buy an item, search or compare in SmartCompare and tap 'VIEW DEAL →' to open the product directly on the store (Amazon, Flipkart, Myntra, etc.) or checkout directly for BuyWise Verified Partner products."
            }
            return MayaReply(ans, "BUYING")
        }

        if (q.contains("payment") || q.contains("upi") || q.contains("cod") || q.contains("cash on delivery") || q.contains("card")) {
            val ans = when (lang) {
                "hi" -> "BuyWise सभी प्रमुख भारतीय भुगतान विधियों का समर्थन करता है: UPI (Google Pay, PhonePe, Paytm, BHIM), क्रेडिट/डेबिट कार्ड (Visa, Mastercard, RuPay), नेटबैंकिंग, और पात्र वस्तुओं पर कैश ऑन डिलीवरी (COD)।"
                "hinglish" -> "BuyWise par sabhi major Indian payment options supported hain: UPI (Google Pay, PhonePe, Paytm), Cards (Visa, RuPay, Mastercard), NetBanking, aur eligible orders par Cash on Delivery (COD)."
                else -> "BuyWise supports all major Indian payment methods through secure 256-bit encrypted checkout: UPI (Google Pay, PhonePe, Paytm), Cards (Visa, RuPay, Mastercard), NetBanking, and Cash on Delivery (COD) for eligible items."
            }
            return MayaReply(ans, "PAYMENT")
        }

        if (q.contains("cancel") || q.contains("cancel order")) {
            val ans = when (lang) {
                "hi" -> "आप डिस्पैच होने से पहले Profile > Orders से सीधे अपना ऑर्डर रद्द कर सकते हैं। रद्द होते ही आपका रिफंड स्वचालित रूप से आपके मूल भुगतान स्रोत में भेज दिया जाता है।"
                "hinglish" -> "Aap dispatch se pehle Profile > Orders section se directly apna order cancel kar sakte hain. Cancel hone par automatic instant refund initiate ho jata hai."
                else -> "You can cancel your order directly from Profile > Orders before it has been dispatched. Once cancelled, an instant refund is automatically initiated to your original payment method."
            }
            return MayaReply(ans, "ORDERS")
        }

        if (q.contains("refund") || q.contains("paisa wapas") || q.contains("refund kab")) {
            val ans = when (lang) {
                "hi" -> "रद्द किए गए ऑर्डर या स्वीकृत रिटर्न के लिए रिफंड तुरंत संसाधित किए जाते हैं: UPI रिफंड 2 से 24 घंटों में और कार्ड/नेटबैंकिंग रिफंड 3 से 5 व्यावसायिक दिनों में आपके बैंक खाते में जमा होते हैं।"
                "hinglish" -> "Cancelled orders ya approved returns ka refund immediately process hota hai: UPI se 2-24 hours mein aur Card/NetBanking se 3-5 business days mein account mein credit ho jata hai."
                else -> "Refunds for cancelled orders or approved returns are processed immediately: UPI refunds reflect within 2 to 24 hours, while NetBanking and Card refunds typically take 3 to 5 business days."
            }
            return MayaReply(ans, "ORDERS")
        }

        if (q.contains("return")) {
            val ans = when (lang) {
                "hi" -> "रिटर्न प्रक्रिया: REQUESTED → APPROVED → RECEIVED → INSPECTED → RESTOCKED। अपने ऑर्डर विवरण पृष्ठ से रिटर्न का अनुरोध करें।"
                "hinglish" -> "Return flow: REQUESTED → APPROVED → RECEIVED → INSPECTED → RESTOCKED. Order details page se return request karein."
                else -> "Return lifecycle follows: REQUESTED → APPROVED → RECEIVED → INSPECTED → RESTOCKED. Request returns directly from your order details page."
            }
            return MayaReply(ans, "ORDERS")
        }

        if (q.contains("order") || q.contains("track") || q.contains("shipping") || q.contains("kahan hai mera order")) {
            val ans = when (lang) {
                "hi" -> "लाइव ट्रैकिंग देखने के लिए अपनी BuyWise प्रोफाइल खोलें और Orders सेक्शन में जाएं।"
                "hinglish" -> "Live tracking dekhne ke liye apni BuyWise Profile khol kar Orders section mein jayein."
                else -> "Open your BuyWise Profile and navigate to the Orders section to view live tracking status."
            }
            return MayaReply(ans, "ORDERS")
        }

        // 5B. Age & Consent for Challenges
        if (q.contains("age limit") || q.contains("age requirement") || q.contains("18 plus") || q.contains("who can join")) {
            val ans = when (lang) {
                "hi" -> "Weekly BuyWise Fashion Challenge में भाग लेने के लिए प्रतिभागियों की आयु 18 वर्ष या उससे अधिक होनी चाहिए। सबमिशन से पहले आपको 18+ की पुष्टि करनी होगी।"
                "hinglish" -> "Weekly Fashion Challenge mein participate karne aur styled look submit karne ke liye age 18 saal ya usse zyada honi zaroori hai. Submission se pehle 18+ confirm karna padta hai."
                else -> "Participants must be 18 years of age or older to enter the Weekly BuyWise Fashion Challenge and submit styled looks. You must confirm you are 18+ before submitting."
            }
            return MayaReply(ans, "COMPETITION")
        }

        if (q.contains("consent") || q.contains("photo public") || q.contains("rules")) {
            val ans = when (lang) {
                "hi" -> "प्रतियोगिता में सबमिट करते समय, आप सहमति देते हैं: 1) अपने लुक को सामुदायिक वोटिंग में दिखाने के लिए, और 2) विजेता बनने पर BuyWise होम बैनर पर फीचर करने के लिए। आपकी मूल कैमरा तस्वीरें हमेशा आपके डिवाइस पर 100% निजी रहती हैं।"
                "hinglish" -> "Challenge submit karte time aap consents dete hain: 1) Community voting mein look show karna, aur 2) Winner banne par BuyWise Home banner par feature hona. Aapki original camera photo hamesha 100% private rehti hai."
                else -> "When submitting to a competition, you provide consent to: 1) Allow your styled look in community voting, and 2) Feature your styled look on the BuyWise Home banner if declared winner. Your raw camera photos remain 100% private."
            }
            return MayaReply(ans, "COMPETITION", OFFICIAL_YOUTUBE_SHORTS_URL, "▶ Watch Challenge Guide on YouTube")
        }

        // 6. Prime Entitlement
        if (q.contains("prime") || q.contains("membership") || q.contains("vip")) {
            val ans = when (lang) {
                "hi" -> "BuyWise Prime प्लान में मासिक (₹199/माह) और वार्षिक (₹1,499/वर्ष) शामिल हैं। लाभ: इंस्टेंट प्राइस ड्रॉप अलर्ट, एक्सक्लूसिव पार्टनर छूट, प्रायोरिटी AI सहायता और अर्ली डील एक्सेस।"
                "hinglish" -> "BuyWise Prime plans mein Monthly (₹199/month) aur Annual (₹1,499/year) hain. Benefits: Instant Price Drop Alerts, Exclusive Partner Discounts, Priority AI Assistance, aur Early Deal Access."
                else -> "BuyWise Prime plans include Monthly (₹199/month) and Annual (₹1,499/year). Features include Instant Price Drop Alerts, Exclusive Partner Discounts, Priority AI Assistance, and Early Deal Access."
            }
            return MayaReply(ans, "PRIME")
        }

        // 0. General Identity & Greeting / Help Query
        if (q.contains("what is buywise") || q.contains("buywise kya hai") || q == "buywise" || q == "what is buywise ai" ||
            q == "hi" || q == "hello" || q == "hey" || q.contains("help") || q.contains("what can you do")
        ) {
            val ans = when (lang) {
                "hi" -> "नमस्ते! मैं माया (Maya AI) हूँ — BuyWise AI की आपकी स्मार्ट शॉपिंग सहायक। आप मुझसे पूछ सकते हैं:\n" +
                    "• उत्पादों की तुलना कैसे करें (SmartCompare प्रक्रिया)\n" +
                    "• Fashion Challenge में भाग कैसे लें (+ YouTube वीडियो गाइड)\n" +
                    "• प्राइस ड्रॉप अलर्ट, ऑर्डर ट्रैकिंग, रिफंड और BuyWise Prime के बारे में!"
                "hinglish" -> "Hi! Main Maya AI hoon — BuyWise AI ki smart shopping assistant. Aap mujhse pooch sakte hain:\n" +
                    "• Products compare karne ka procedure (SmartCompare)\n" +
                    "• Fashion Challenge mein participate kaise karein (+ YouTube video guide)\n" +
                    "• Price Drop Alerts, Orders, Refunds aur BuyWise Prime!"
                else -> "Hi! I'm Maya, your BuyWise AI Assistant. Ask me about:\n" +
                    "• Step-by-step procedure to compare products (Text, Voice, Photo, or URL)\n" +
                    "• How to participate in the Fashion Challenge (with our YouTube video guide)\n" +
                    "• Price Drop Alerts, Orders, Refunds, Payments, and BuyWise Prime!"
            }
            return MayaReply(ans, "GENERAL", OFFICIAL_YOUTUBE_SHORTS_URL, "▶ Watch BuyWise AI Shorts on YouTube")
        }

        // 7. Security & Privacy
        if (q.contains("private") || q.contains("privacy") || q.contains("photo private")) {
            val ans = when (lang) {
                "hi" -> "हाँ! आपकी खोज और निजी डेटा DPDP 2025 के अनुपालन में सुरक्षित रूप से संग्रहीत किए जाते हैं।"
                "hinglish" -> "Haan! Aapki search photos aur personal data DPDP 2025 compliance ke under 100% private aur encrypted rehte hain."
                else -> "Yes! Your search photos and personal data remain private and encrypted in compliance with India DPDP 2025 rules."
            }
            return MayaReply(ans, "PRIVACY")
        }

        if (q.contains("microphone") || q.contains("mic search") || q.contains("voice search")) {
            val ans = when (lang) {
                "hi" -> "सर्च बार या माया में माइक्रोफ़ोन आइकॉन (🎙️) पर टैप करें। आप इंग्लिश, हिंदी या हिंग्लिश में बोल सकते हैं और परिणाम तुरंत दिखाई देंगे।"
                "hinglish" -> "Search bar ya Maya mein microphone icon (🎙️) tap karein. Aap English, Hindi ya Hinglish mein bol sakte hain aur instant results milenge."
                else -> "Tap the microphone icon (🎙️) in Search or Maya. You can speak your query in English, Hindi, or Hinglish for instant voice comparison."
            }
            return MayaReply(ans, "VOICE")
        }

        if (q.contains("secure") || q.contains("safety") || q.contains("safe hai kya")) {
            val ans = when (lang) {
                "hi" -> "BuyWise HTTPS एन्क्रिप्शन, प्रमाणीकरण और सुरक्षित भुगतान प्रसंस्करण लागू करता है।"
                "hinglish" -> "BuyWise HTTPS encryption, authentication aur secure payment processing use karta hai."
                else -> "BuyWise implements factual security controls such as HTTPS encryption, OAuth authentication, rate limiting, and secure payment processing."
            }
            return MayaReply(ans, "SECURITY")
        }

        // 8. Helpful Fallback
        val fallback = when (lang) {
            "hi" -> "मैं आपकी BuyWise AI में मदद करने के लिए तैयार हूँ! आप मुझसे 'उत्पाद तुलना कैसे करें', 'चैलेंज में भाग कैसे लें', 'ऑर्डर/रिफंड', या 'प्राइस अलर्ट' के बारे में पूछ सकते हैं।"
            "hinglish" -> "Main aapki BuyWise AI mein help karne ke liye ready hoon! Aap mujhse 'compare procedure', 'challenge mein participate kaise karein', 'orders/refund', ya 'price alerts' ke baare mein pooch sakte hain."
            else -> "I'm here to help with BuyWise AI! Try asking me:\n• 'Procedure to compare products'\n• 'How to participate in Challenge'\n• 'Price drop alerts' or 'Orders & Refunds'"
        }
        return MayaReply(fallback, null)
    }
}
