package com.bqsqwad.howdoilook.data

import androidx.compose.ui.graphics.Color

/** All hand-written, always-kind copy used across the app. */
object Content {

    val vibes: Map<Mode, List<String>> = mapOf(
        Mode.SELFIE to listOf("Main Character Energy", "Golden Hour Glow", "Effortlessly Magnetic", "Cover Star Ready", "Radiant & Real"),
        Mode.OUTFIT to listOf("Runway Ready", "Curated & Confident", "Style Architect", "Head-Turner", "Quiet Luxury"),
        Mode.HAIR to listOf("Crown Moment", "Flawless Frame", "Salon Fresh", "Hair Goals", "Signature Shape"),
        Mode.MAKEUP to listOf("Soft Glam Icon", "Glow Getter", "Beat to Perfection", "Luminous Muse", "Camera Kissed"),
        Mode.GROOMING to listOf("Clean-Cut King", "Sharp & Fresh", "Gentleman Grade", "Crisp Edges", "Polished Pro"),
        Mode.CASUAL to listOf("Easy Cool", "Weekend Wonder", "Relaxed Royalty", "Comfort Chic", "Laid-Back Luxe"),
        Mode.FORMAL to listOf("Black-Tie Boss", "Tailored Titan", "Elegance Defined", "Red Carpet Calm", "Timeless Class"),
        Mode.INTERVIEW to listOf("Hire-Me Energy", "Boardroom Ready", "Trust at First Sight", "Future CEO", "Polished Professional"),
        Mode.DATE_NIGHT to listOf("Irresistible Charm", "Candlelight Classic", "Heart Stealer", "Romance Ready", "Butterflies Guaranteed"),
        Mode.PARTY to listOf("Life of the Party", "Spotlight Stealer", "Night-Out Legend", "Dancefloor Royalty", "Flash-Ready"),
        Mode.WEDDING to listOf("Guest of Honour", "Graceful Glamour", "Picture-Perfect Guest", "Champagne Chic", "Elegant Arrival"),
        Mode.TRADITIONAL to listOf("Owambe Royalty", "Heritage Icon", "Culture & Class", "Aso-Ebi Star", "Regal Roots"),
        Mode.STREET to listOf("Certified Drip", "Hype Approved", "Street Royalty", "Layer Legend", "Cool Unbothered"),
        Mode.GYM to listOf("Beast-Mode Fresh", "Athleisure Ace", "Fit & Focused", "Gym Hero", "Energy Unlocked"),
    )

    val compliments = listOf(
        "Your presence comes through the photo — that's something you can't fake.",
        "There's real confidence in this look. People notice that first.",
        "You chose a combination that works with you, not against you.",
        "Your look feels intentional, and that's the secret of great style.",
        "This photo has warmth — it makes people want to know you.",
        "You carry this look like it was made for you.",
        "The overall harmony here is genuinely impressive.",
        "Your expression adds so much life to the picture.",
        "You have a natural eye for what suits you.",
        "This is a look people would ask you about.",
        "There's elegance in the details here.",
        "You look comfortable — and comfort is the most attractive thing to wear.",
    )

    /** Tips for each area, picked when that area has the most room to grow. */
    val tips: Map<String, List<String>> = mapOf(
        Areas.LIGHT to listOf(
            "Face a window for soft, even daylight — it flatters every skin tone.",
            "Avoid strong overhead light; it creates shadows under the eyes.",
            "Golden hour (the hour after sunrise or before sunset) makes skin glow.",
            "If indoors at night, put a warm lamp in front of you, not behind.",
        ),
        Areas.SHARP to listOf(
            "Wipe your camera lens — it's the quickest way to a crisper photo.",
            "Hold the phone with both hands or rest it on something steady.",
            "Tap your face on screen to focus before you take the shot.",
            "Use the back camera with a timer for the sharpest results.",
        ),
        Areas.COLOR to listOf(
            "Try the 60-30-10 rule: one main colour, one supporting, one accent.",
            "Repeat one colour twice (e.g. shoes and bag) to tie the look together.",
            "Neutrals (white, navy, beige, black) make bold colours pop.",
            "Pick colours from your Colour Finder palette for an instant upgrade.",
        ),
        Areas.FRAME to listOf(
            "Leave a little space above your head and keep your eyes in the top third.",
            "Turn your body slightly (about 30°) — it's instantly more flattering.",
            "Hold the camera at eye level or slightly above for selfies.",
            "For outfits, step back so your full look, shoes included, is in frame.",
        ),
        Areas.CONFIDENCE to listOf(
            "Relax your shoulders and take one breath before the photo.",
            "A soft smile with your eyes (a 'smize') reads as warm and confident.",
            "Think of someone you love right before the shot — it shows.",
            "Stand tall: imagine a string gently lifting the top of your head.",
        ),
        Areas.STYLE to listOf(
            "Add one statement piece — a watch, earrings or a bold bag.",
            "Make sure the fit is right at the shoulders; it changes everything.",
            "A neat, wrinkle-free finish makes any outfit look more expensive.",
            "Match your look to the occasion — check the Dress Code guides in Studio.",
        ),
    )

    val dailyTips = listOf(
        "Steam or iron your clothes — crisp fabric looks twice as expensive.",
        "Well-fitted clothes beat expensive clothes every time.",
        "Your shoes are the first thing many people notice. Keep them clean.",
        "Drink water: hydrated skin glows in every photo.",
        "Choose one focal point per outfit and let it shine.",
        "Monochrome outfits make you look taller and more put-together.",
        "Moisturise your lips and hands — small details, big difference.",
        "A good belt can upgrade a simple outfit instantly.",
        "Match your metals: gold with gold, silver with silver.",
        "Posture is free and it's the best accessory you'll ever own.",
        "Tailoring a cheap blazer can make it look luxury.",
        "Scent is part of style — a light fragrance makes you memorable.",
        "When in doubt, dress one level above the occasion.",
        "Rolled sleeves add instant effortless cool.",
        "Earth tones are flattering on almost everyone.",
        "Neat eyebrows frame the face beautifully.",
        "Keep a lint roller near your door.",
        "Navy is a softer, more flattering alternative to black.",
        "Smile with your eyes — people feel it in photos.",
        "Lay your outfit out the night before for calm, stylish mornings.",
        "Mix textures (denim, knit, leather) for depth.",
        "Your hairline and edges frame your face — keep them neat.",
        "White sneakers go with almost everything. Keep them white!",
        "Invest in basics: a white shirt, dark jeans, a great jacket.",
        "Don't forget your nails — tidy nails complete any look.",
        "Bright colours near your face light up your complexion.",
        "Rest is beauty: 7–8 hours of sleep shows on your face.",
        "Confidence comes from comfort. Wear what makes you feel like you.",
    )

    val challenges = listOf(
        "Wear one colour you've never tried before.",
        "Take a photo in natural window light and rate it.",
        "Compliment three people today on their style.",
        "Style one item three different ways.",
        "Try a new hairstyle or parting.",
        "Wear your favourite accessory with confidence.",
        "Do a full monochrome look today.",
        "Take a full-length outfit photo with a timer.",
        "Organise your wardrobe for 10 minutes.",
        "Rate your look before and after one small change.",
        "Walk tall for the whole day — notice how you feel.",
        "Dress up for no reason at all.",
        "Try a 30-second skincare reset before bed.",
        "Wear something that belonged to someone you love.",
    )

    val affirmations = listOf(
        "I am confident, capable and worthy of being seen.",
        "My style is a reflection of my unique story.",
        "I glow from the inside out.",
        "I don't need to be perfect to be beautiful.",
        "Every day, I am becoming my best self.",
        "I walk into every room with grace and confidence.",
        "I am proud of who I am becoming.",
        "My smile lights up the room.",
        "I deserve to feel good in my own skin.",
        "I choose to see the best in myself today.",
        "I am my own kind of amazing.",
        "Confidence looks good on me.",
    )

    data class Quiz(val q: String, val options: List<Pair<String, String>>)

    /** Style personality quiz: each option votes for a style id. */
    val styleQuiz = listOf(
        Quiz("Your perfect weekend outfit is…", listOf("Crisp shirt & chinos" to "classic", "Oversized hoodie & sneakers" to "street", "Flowy dress or linen set" to "boho", "All black, clean lines" to "minimal")),
        Quiz("Pick a colour mood", listOf("Navy, camel & white" to "classic", "Neon pops & graphics" to "street", "Earthy terracotta & olive" to "boho", "Bold red & gold" to "glam")),
        Quiz("Your favourite accessory", listOf("A timeless watch" to "classic", "A statement cap or chain" to "street", "Layered beads & rings" to "boho", "Sparkling earrings" to "glam")),
        Quiz("Your style icon would be…", listOf("A royal at a garden party" to "classic", "A rapper on tour" to "street", "A festival artist" to "boho", "A Hollywood star" to "glam")),
        Quiz("Getting ready takes you…", listOf("15 minutes, always neat" to "minimal", "As long as the drip needs" to "street", "Depends on my mood" to "boho", "An hour — it's an event" to "glam")),
        Quiz("At an Owambe you'd wear…", listOf("Classic agbada or iro & buba" to "heritage", "Modern native with sneakers" to "street", "Ankara with bold jewellery" to "heritage", "Sequinned aso-ebi" to "glam")),
        Quiz("Shoes you reach for most", listOf("Loafers or heels" to "classic", "Limited sneakers" to "street", "Sandals" to "boho", "Simple white trainers" to "minimal")),
        Quiz("Your wardrobe motto", listOf("Timeless never fails" to "classic", "Comfort with attitude" to "street", "Less is more" to "minimal", "Celebrate your roots" to "heritage")),
    )

    data class StyleType(val id: String, val name: String, val tagline: String, val about: String, val essentials: List<String>, val color: Color)

    val styleTypes = listOf(
        StyleType("classic", "The Timeless Classic", "Polished, elegant, always appropriate", "You love quality over trends. Clean tailoring and neutral colours make you look effortlessly put-together in any room.", listOf("Tailored blazer", "Crisp white shirt", "Leather loafers", "Classic watch", "Trench coat"), Color(0xFF9FD8FF)),
        StyleType("street", "The Street Icon", "Bold, current, confident", "You set trends rather than follow them. Layers, sneakers and statement pieces express your energy.", listOf("Premium sneakers", "Oversized hoodie", "Cargo pants", "Statement cap", "Bomber jacket"), Color(0xFF00E0FF)),
        StyleType("boho", "The Free Spirit", "Relaxed, artistic, warm", "You dress by feeling. Natural fabrics, earthy colours and layered jewellery tell your story.", listOf("Linen sets", "Layered jewellery", "Wide-leg trousers", "Leather sandals", "Woven bag"), Color(0xFFFFA63D)),
        StyleType("minimal", "The Modern Minimalist", "Clean, calm, intentional", "You believe less is more. A tight palette and perfect fit give you quiet confidence.", listOf("Neutral knitwear", "Straight-leg jeans", "White trainers", "Structured tote", "Simple gold studs"), Color(0xFFE6ECFF)),
        StyleType("glam", "The Glamour Star", "Radiant, bold, unforgettable", "You love a moment. Shine, colour and drama make you the brightest person in the room.", listOf("Statement dress or suit", "Sparkling jewellery", "Bold lip or pocket square", "Heels or shiny shoes", "Clutch"), Color(0xFFFF6FA8)),
        StyleType("heritage", "The Heritage Royal", "Cultural, regal, proud", "You celebrate your roots with pride. Rich fabrics, native styles and bold prints are your crown.", listOf("Ankara pieces", "Agbada or kaftan", "Gele or fila", "Coral or gold beads", "Embroidered details"), Color(0xFFFFC94D)),
    )

    /** Undertone finder questions. Each answer votes warm / cool / neutral. */
    val undertoneQuiz = listOf(
        Quiz("Look at the veins on your wrist. They look…", listOf("Green or olive" to "warm", "Blue or purple" to "cool", "A mix / hard to tell" to "neutral")),
        Quiz("Which jewellery flatters you more?", listOf("Gold" to "warm", "Silver" to "cool", "Both look great" to "neutral")),
        Quiz("In the sun, your skin…", listOf("Tans easily" to "warm", "Burns or goes pink first" to "cool", "Does a bit of both" to "neutral")),
        Quiz("Pure white or off-white near your face?", listOf("Cream / off-white looks better" to "warm", "Bright white looks better" to "cool", "Both are fine" to "neutral")),
        Quiz("People compliment you most in…", listOf("Orange, olive, mustard" to "warm", "Blue, emerald, purple" to "cool", "Pretty much everything" to "neutral")),
    )

    data class Palette(val id: String, val name: String, val about: String, val best: List<Long>, val avoid: List<Long>, val metals: String)

    val palettes = mapOf(
        "warm" to Palette("warm", "Warm Undertone", "Golden, earthy and rich shades bring out your natural glow.",
            listOf(0xFFD9822B, 0xFFB5651D, 0xFF6B8E23, 0xFFE3A857, 0xFFC0392B, 0xFF8B5A2B, 0xFFF4E1C1, 0xFF2E8B57),
            listOf(0xFFB0C4DE, 0xFFE6E6FA, 0xFF00BFFF), "Gold, bronze, copper"),
        "cool" to Palette("cool", "Cool Undertone", "Jewel tones and crisp shades make your complexion look radiant.",
            listOf(0xFF1E5BFF, 0xFF50C878, 0xFF6A0DAD, 0xFFDC143C, 0xFF0F52BA, 0xFFFF69B4, 0xFFFFFFFF, 0xFF2F4F4F),
            listOf(0xFFFF8C00, 0xFFDAA520, 0xFF808000), "Silver, white gold, platinum"),
        "neutral" to Palette("neutral", "Neutral Undertone", "Lucky you — most colours love you. Muted and balanced shades look especially chic.",
            listOf(0xFF2F6F73, 0xFFDDA0A0, 0xFF1C2E5A, 0xFFC8A2C8, 0xFF8FBC8F, 0xFFF5F5DC, 0xFFB22222, 0xFF708090),
            listOf(0xFFFFFF00, 0xFF39FF14), "Gold and silver both work"),
    )

    data class Guide(val title: String, val subtitle: String, val dos: List<String>, val donts: List<String>, val color: Color)

    val guides = listOf(
        Guide("Job Interview", "Look trustworthy and capable", listOf("Wear well-fitted, ironed clothes", "Choose navy, grey, white or soft colours", "Keep accessories minimal", "Clean, polished shoes", "Neat hair and nails"), listOf("Loud prints or logos", "Strong perfume", "Very casual sneakers (unless it's a creative role)"), Color(0xFF5CC8FF)),
        Guide("Owambe & Traditional", "Celebrate in full colour", listOf("Coordinate with the aso-ebi if there is one", "Tie your gele or fila with care", "Add coral beads or gold jewellery", "Choose comfortable shoes for dancing", "Bring a matching fan or clutch"), listOf("Wrinkled fabric", "Outfit clashing with the celebrants' colours", "Forgetting to tailor the fit"), Color(0xFFFFA63D)),
        Guide("Wedding Guest", "Elegant without stealing the show", listOf("Follow the dress code on the invite", "Pastels, jewel tones or rich prints", "Dressy shoes you can stand in", "Light, elegant accessories"), listOf("White or ivory (unless asked)", "Anything too revealing for church", "Overly casual denim"), Color(0xFFFFE6A0)),
        Guide("Date Night", "Be your most charming self", listOf("Wear something you feel amazing in", "A touch of fragrance", "One statement detail", "Fresh breath, neat nails"), listOf("Uncomfortable shoes", "Trying too hard to be someone else", "Overpowering cologne"), Color(0xFFFF5D7A)),
        Guide("Business Formal", "Sharp, tailored, powerful", listOf("Dark suit or tailored dress", "Crisp shirt, pressed trousers", "Leather belt matching shoes", "Subtle tie or jewellery"), listOf("Short socks showing skin", "Scuffed shoes", "Overly tight fit"), Color(0xFF9FD8FF)),
        Guide("Smart Casual", "Relaxed but intentional", listOf("Chinos or dark jeans", "Polo, knit or neat shirt", "Clean sneakers or loafers", "An unstructured blazer"), listOf("Gym wear", "Faded or ripped items", "Flip-flops"), Color(0xFF7C8CFF)),
        Guide("Party & Night Out", "Shine bright, have fun", listOf("Try shine, sequins or a bold colour", "Statement jewellery", "Comfortable shoes for dancing", "Set your makeup for long wear"), listOf("Outfits you can't move in", "Too many competing statement pieces"), Color(0xFFB18CFF)),
        Guide("Perfect Photo", "Get your best rating", listOf("Face soft natural light", "Clean your lens", "Camera at eye level", "Relax shoulders, soft smile", "Simple, uncluttered background"), listOf("Backlight from a window behind you", "Zoom (move closer instead)", "Harsh overhead bulbs"), Color(0xFF2EE6A6)),
    )

    data class Badge(val id: String, val title: String, val desc: String)

    val badges = listOf(
        Badge("first", "First Look", "Rated your very first look"),
        Badge("five", "Style Starter", "Rated 5 looks"),
        Badge("twenty", "Style Pro", "Rated 20 looks"),
        Badge("nine", "Nine Club", "Scored 9.0 or higher"),
        Badge("streak3", "On a Roll", "3-day streak"),
        Badge("streak7", "Week of Wow", "7-day streak"),
        Badge("modes5", "Versatile", "Tried 5 different modes"),
        Badge("quiz", "Know Thyself", "Found your style personality"),
        Badge("palette", "Colour Expert", "Found your colour palette"),
        Badge("compare", "Decision Maker", "Compared two looks"),
    )

    fun dayIndex(now: Long = System.currentTimeMillis()) = (now / 86_400_000L).toInt()
    fun tipOfDay() = dailyTips[dayIndex() % dailyTips.size]
    fun challengeOfDay() = challenges[dayIndex() % challenges.size]
    fun affirmationOfDay() = affirmations[dayIndex() % affirmations.size]
}
