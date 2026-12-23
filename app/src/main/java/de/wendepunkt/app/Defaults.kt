package de.wendepunkt.app

/**
 * Mitgelieferte Lebensmittel. Alles davon lässt sich in den Einstellungen ändern;
 * „Werkseinstellungen“ stellt diese Liste wieder her.
 */
object Defaults {
    private val P = Method.PAN; private val G = Method.GRILL; private val O = Method.OVEN; private val T = Method.POT; private val A = Method.AIRFRYER

    private fun calc(vararg m: Method, temps: Map<Method, Int> = emptyMap()) =
        m.associateWith { MethodCfg(temp = temps[it] ?: 0) }

    private fun fixed(vararg e: Triple<Method, Double, Int>, flip: Boolean = true) =
        e.associate { (m, min, t) -> m to MethodCfg(temp = t, fixedMin = min, flip = flip && m != Method.POT && m != Method.OVEN) }

    /** Ninja-Programm für TK-Pommes: zweimal Air Fry mit Schütteln dazwischen, dann Max Crisp. */
    val pommesAirfryer = MethodCfg(
        temp = 200, fixedMin = 17.0,
        stages = listOf(Stage("Air Fry", 6.0, 200), Stage("Air Fry", 6.0, 200), Stage("Max Crisp", 5.0, 0)),
        tip = "Korb höchstens halb voll. Bei jedem Signal kräftig schütteln."
    )

    private val beef = listOf(Doneness("Rare", 50), Doneness("Medium rare", 54), Doneness("Medium", 57), Doneness("Well done", 65))
    private val durch = listOf(Doneness("Durch", 72))

    val cats = listOf(
        Category("rind", "Rind", "🥩"),
        Category("schwein", "Schwein", "🐖"),
        Category("gefluegel", "Geflügel", "🍗"),
        Category("hack", "Hack & Frikadellen", "🍔"),
        Category("wurst", "Wurst & Würstchen", "🌭"),
        Category("lamm", "Lamm", "🐑"),
        Category("fisch", "Fisch", "🐟"),
        Category("meer", "Meeresfrüchte", "🦐"),
        Category("beilage", "Beilagen & Snacks", "🍟")
    )

    val foods = listOf(
        // Rind
        Food("steak", "rind", "Steak (Rumpsteak, Rib-Eye, Hüfte)", 25, calc(P, G, O, A, temps = mapOf(O to 160)), beef, 1, rest = 240, minSide = 90,
            heat = "Hohe Hitze, hoch erhitzbares Öl", tip = "Trocken tupfen und die Pfanne richtig heiß werden lassen."),
        Food("filet", "rind", "Rinderfilet / Medaillons", 40, calc(P, G, O, A, temps = mapOf(O to 160)), beef, 1, rest = 300, minSide = 90,
            heat = "Hohe Hitze, rundum anbraten", tip = "Bei dicken Medaillons auch die Ränder kurz anbraten."),
        Food("roulade", "rind", "Minutensteak", 8, calc(P, G), beef.drop(1), 1, rest = 60, minSide = 45, heat = "Sehr hohe Hitze", tip = "Nur kurz, sonst wird es zäh."),
        // Schwein
        Food("kotelett", "schwein", "Kotelett / Nackensteak", 20, calc(P, G, O, A), listOf(Doneness("Rosa", 62), Doneness("Durch", 68)), 1, rest = 180, minSide = 90,
            tip = "Fettrand einschneiden, damit sich das Fleisch nicht wölbt."),
        Food("sfilet", "schwein", "Schweinefilet-Medaillons", 30, calc(P, G, O, A), listOf(Doneness("Rosa", 60), Doneness("Zartrosa", 63), Doneness("Durch", 68)), 1, rest = 180, minSide = 90),
        Food("schnitzel", "schwein", "Schnitzel, paniert", 8, calc(P, O, A, temps = mapOf(O to 200, A to 200)), durch, rest = 0, minSide = 150, safe = true,
            heat = "Mittlere Hitze, reichlich Fett", tip = "Im Airfryer vorher von beiden Seiten dünn mit Öl einsprühen."),
        Food("cordon", "schwein", "Cordon bleu", 20, calc(P, O, A, temps = mapOf(A to 180)), durch, rest = 60, minSide = 180, safe = true, heat = "Mittlere Hitze, reichlich Fett"),
        Food("bauch", "schwein", "Bauchscheiben", 15, calc(P, G, A, temps = mapOf(A to 200)), listOf(Doneness("Durch & knusprig", 75)), rest = 0, minSide = 240, safe = true,
            heat = "Mittlere Hitze, ohne Fett", tip = "Langsam braten, damit das Fett ausläuft und die Schwarte knusprig wird."),
        // Geflügel
        Food("hbrust", "gefluegel", "Hähnchenbrust", 25, calc(P, G, O, T, A, temps = mapOf(A to 190)), listOf(Doneness("Saftig durch", 72), Doneness("Ganz durch", 76)), rest = 180, minSide = 120, safe = true,
            heat = "Mittlere Hitze", tip = "Dicke Brüste flach klopfen oder waagerecht halbieren."),
        Food("schenkel", "gefluegel", "Hähnchenschenkel mit Knochen", 40, calc(G, O, T, A, temps = mapOf(O to 200, T to 95)), listOf(Doneness("Durch", 82)), rest = 300, bone = 1.25, safe = true,
            tip = "Am Grill indirekt bei geschlossenem Deckel garen."),
        Food("fluegel", "gefluegel", "Hähnchenflügel", 0, fixed(Triple(A, 22.0, 200), Triple(O, 35.0, 200), Triple(G, 20.0, 0)), listOf(Doneness("Durch & knusprig", 80)), safe = true,
            tip = "Trocken tupfen, im Airfryer zwischendurch schütteln."),
        Food("pute", "gefluegel", "Putenbrust / -schnitzel", 20, calc(P, G, O, T, A, temps = mapOf(A to 190)), durch, rest = 120, minSide = 120, safe = true, heat = "Mittlere Hitze (Stufe 7 von 9)"),
        // Hack
        Food("frikadelle", "hack", "Frikadellen", 20, calc(P, G, O, A, temps = mapOf(A to 190)), durch, rest = 0, minSide = 180, safe = true,
            heat = "Mittlere Hitze", tip = "Hackfleisch immer durchgaren (mindestens 70 °C im Kern)."),
        Food("burger", "hack", "Burger-Patty (Rind)", 15, calc(P, G, A), listOf(Doneness("Medium", 60), Doneness("Durch", 70)), 1, rest = 60, minSide = 90,
            heat = "Hohe Hitze", tip = "Mulde in die Mitte drücken, dann bleibt das Patty flach. Für Kinder, Schwangere und Ältere durchgaren."),
        Food("cevap", "hack", "Cevapcici", 18, calc(P, G, A), durch, rest = 0, turns = 4, minSide = 90, safe = true, heat = "Mittlere bis hohe Hitze"),
        // Wurst
        Food("bratwurst", "wurst", "Bratwurst, roh", 25, calc(P, G, T, A, temps = mapOf(A to 180, T to 80)), durch, turns = 4, minSide = 120, safe = true,
            heat = "Mittlere Hitze, damit sie nicht platzt", tip = "Als Dicke den Durchmesser messen."),
        Food("nuernberger", "wurst", "Nürnberger / Rostbratwürstchen", 0, fixed(Triple(P, 8.0, 0), Triple(G, 7.0, 0), Triple(A, 8.0, 180)), durch, safe = true, heat = "Mittlere Hitze"),
        Food("bruehwurst", "wurst", "Grill-/Brühwurst (vorgegart)", 0, fixed(Triple(P, 8.0, 0), Triple(G, 8.0, 0), Triple(A, 8.0, 190)), listOf(Doneness("Heiß", 65)), safe = true,
            tip = "Ist schon gegart, muss nur heiß und gebräunt werden."),
        Food("wiener", "wurst", "Wiener / Frankfurter", 0, fixed(Triple(T, 8.0, 80), Triple(A, 6.0, 180), flip = false), listOf(Doneness("Heiß", 65)),
            tip = "Im Topf nur ziehen lassen, nicht kochen, sonst platzen sie."),
        Food("leberkaese", "wurst", "Leberkäse, Scheibe", 15, calc(P, A), listOf(Doneness("Heiß", 70)), minSide = 120, safe = true, heat = "Mittlere Hitze"),
        // Lamm
        Food("lkotelett", "lamm", "Lammkotelett", 25, calc(P, G, O, A), listOf(Doneness("Rosa", 58), Doneness("Medium", 62), Doneness("Durch", 70)), rest = 180, minSide = 60,
            tip = "Fettrand zuerst kurz senkrecht anbraten."),
        Food("lruecken", "lamm", "Lammrücken / -filet", 35, calc(P, G, O, A), listOf(Doneness("Rosa", 58), Doneness("Medium", 62), Doneness("Durch", 70)), rest = 240, minSide = 60),
        // Fisch
        Food("lachs", "fisch", "Lachsfilet", 25, calc(P, G, O, T, A, temps = mapOf(A to 190, T to 80)), listOf(Doneness("Glasig", 45), Doneness("Saftig", 50), Doneness("Durch", 55)), 1, rest = 60,
            fish = true, skin = 0.62, minSide = 60, heat = "Mittlere bis hohe Hitze, Hautseite zuerst", tip = "Hautseite länger braten, dann wird sie knusprig."),
        Food("kabeljau", "fisch", "Kabeljau / Seelachs", 25, calc(P, O, T, A, temps = mapOf(A to 190, T to 80)), listOf(Doneness("Saftig", 52), Doneness("Durch", 58)), rest = 60,
            fish = true, skin = 0.6, minSide = 60, heat = "Mittlere Hitze, etwas Butter", tip = "Nur einmal vorsichtig mit breitem Wender drehen."),
        Food("thun", "fisch", "Thunfischsteak", 25, calc(P, G), listOf(Doneness("Innen roh", 40), Doneness("Rosa", 48), Doneness("Durch", 55)), 1, rest = 60, fish = true, minSide = 45, heat = "Sehr hohe Hitze"),
        Food("forelle", "fisch", "Forelle / Dorade, ganz", 35, calc(G, O, A, temps = mapOf(A to 180)), listOf(Doneness("Durch", 58)), rest = 120, fish = true,
            tip = "Dickste Stelle am Rücken messen. Fertig, wenn sich die Rückenflosse leicht lösen lässt."),
        Food("fischstaebchen", "fisch", "Fischstäbchen (TK)", 0, fixed(Triple(P, 8.0, 0), Triple(O, 18.0, 220), Triple(A, 10.0, 200)), listOf(Doneness("Knusprig", 70)), safe = true, heat = "Mittlere Hitze, etwas Öl"),
        // Meeresfrüchte
        Food("garnelen", "meer", "Garnelen, groß", 15, calc(P, G, T, A, temps = mapOf(T to 85)), listOf(Doneness("Durch", 60)), fish = true, minSide = 45, heat = "Hohe Hitze",
            tip = "Fertig, wenn sie rundum rosa sind und eine C-Form haben."),
        Food("jakobsmuscheln", "meer", "Jakobsmuscheln", 20, calc(P), listOf(Doneness("Glasig", 48), Doneness("Durch", 55)), fish = true, minSide = 75, heat = "Sehr hohe Hitze, wenig Öl"),
        Food("calamari", "meer", "Tintenfischringe, paniert (TK)", 0, fixed(Triple(A, 9.0, 200), Triple(O, 15.0, 220)), listOf(Doneness("Knusprig", 70)), safe = true),
        // Beilagen & Snacks
        Food("pommes", "beilage", "Pommes (TK)", 0, fixed(Triple(O, 22.0, 220)) + (A to pommesAirfryer), listOf(Doneness("Goldbraun", 0))),
        Food("wedges", "beilage", "Kartoffelspalten", 0, fixed(Triple(A, 20.0, 200), Triple(O, 28.0, 220)), listOf(Doneness("Goldbraun", 0)), tip = "Frische Spalten vorher mit 1 EL Öl mischen."),
        Food("kroketten", "beilage", "Kroketten (TK)", 0, fixed(Triple(A, 12.0, 190), Triple(O, 20.0, 220)), listOf(Doneness("Goldbraun", 0))),
        Food("nuggets", "beilage", "Chicken Nuggets (TK)", 0, fixed(Triple(A, 10.0, 200), Triple(O, 16.0, 220)), listOf(Doneness("Knusprig", 75)), safe = true),
        Food("halloumi", "beilage", "Halloumi / Grillkäse", 10, fixed(Triple(P, 4.0, 0), Triple(G, 4.0, 0), Triple(A, 8.0, 200)), listOf(Doneness("Goldbraun", 0)), heat = "Mittlere bis hohe Hitze, ohne Fett"),
        Food("gemuese", "beilage", "Gemüse (Paprika, Zucchini …)", 0, fixed(Triple(A, 12.0, 190), Triple(O, 20.0, 200), Triple(G, 8.0, 0), Triple(P, 8.0, 0)), listOf(Doneness("Bissfest", 0)))
    )

    fun catalog() = Catalog(cats, foods, updatedAt = 0L)
}
