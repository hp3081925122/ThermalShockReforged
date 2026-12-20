package com.hp.thermalshockreforged.content.npc.concierge;

import java.util.List;

public enum ConciergePage {
    ERRAND_1("conc_errand_1_epl_1", "ConcErrand1Epl1", 276, 182, false,
            List.of(new Line("gui.thermal_shock_reforged.conc_errand_1_epl_1.label_kutty", 9, 112, -1, 10), new Line("gui.thermal_shock_reforged.conc_errand_1_epl_1.label_concierge", 67, 93, -1)),
            List.of(new Image("mainspeechbox", 0, 103, 276, 276, 276, 276, false), new Image("mainlabelbox", 62, -30, 134, 134, 134, 134, false), new Image("concem1portrait", -32, -20, 128, 128, 128, 1536, true)),
            List.of(new Button(0, 237, 161, 38, 20, "nextbuttona"))),
    ERRAND_2("conc_errand_1_epl_2", "ConcErrand1Epl2", 276, 182, false,
            List.of(new Line("gui.thermal_shock_reforged.conc_errand_1_epl_2.label_kutty", 9, 112, -1, 10), new Line("gui.thermal_shock_reforged.conc_errand_1_epl_2.label_concierge", 67, 93, -1)),
            List.of(new Image("mainspeechbox", 0, 103, 276, 276, 276, 276, false), new Image("mainlabelbox", 62, -30, 134, 134, 134, 134, false), new Image("concem2portrait", -32, -20, 128, 128, 128, 1536, true)),
            List.of(new Button(0, 237, 161, 38, 20, "nextbuttona"))),
    ERRAND_3("conc_errand_1_epl_3", "ConcErrand1Epl3", 276, 182, false,
            List.of(new Line("gui.thermal_shock_reforged.conc_errand_1_epl_3.label_kutty", 9, 112, -1, 10), new Line("gui.thermal_shock_reforged.conc_errand_1_epl_3.label_concierge", 67, 93, -1)),
            List.of(new Image("mainspeechbox", 0, 103, 276, 276, 276, 276, false), new Image("mainlabelbox", 62, -30, 134, 134, 134, 134, false), new Image("concem1portrait", -32, -20, 128, 128, 128, 1536, true)),
            List.of(new Button(0, 237, 161, 38, 20, "nextbuttona"), new Button(-1, 233, 29, 16, 16, "primordial_blood"))),
    FINISH("conc_errand_1_epl_f", "ConcErrand1EplF", 276, 182, false,
            List.of(new Line("gui.thermal_shock_reforged.conc_errand_1_epl_f.label_kutty", 9, 112, -1, 11), new Line("gui.thermal_shock_reforged.conc_errand_1_epl_f.label_concierge", 67, 93, -1)),
            List.of(new Image("mainspeechbox", 0, 103, 276, 276, 276, 276, false), new Image("mainlabelbox", 62, -30, 134, 134, 134, 134, false), new Image("concem2portrait", -32, -20, 128, 128, 128, 1536, true)),
            List.of(new Button(0, 237, 161, 38, 20, "nextbuttona"))),
    NONE("concierge_errand_none", "ConciergeErrandNone", 276, 182, false,
            List.of(new Line("gui.thermal_shock_reforged.concierge_errand_none.label_kutty", 9, 112, -1, 11), new Line("gui.thermal_shock_reforged.concierge_errand_none.label_concierge", 67, 93, -1)),
            List.of(new Image("mainspeechbox", 0, 103, 276, 276, 276, 276, false), new Image("mainlabelbox", 62, -30, 134, 134, 134, 134, false), new Image("concrubiconidleportrait", -32, -20, 128, 128, 128, 1536, true)),
            List.of(new Button(0, 237, 161, 38, 20, "nextbuttona"))),
    INFO("concierge_info", "ConciergeInfo", 212, 116, false,
            List.of(),
            List.of(new Image("conciergeinfobox", -1, 0, 212, 116, 212, 116, false)),
            List.of(new Button(0, 76, 32, 59, 20, "infoinfection"), new Button(1, 138, 32, 59, 20, "infoblizzard"), new Button(2, 14, 32, 59, 20, "infoconcierge"), new Button(3, 76, 55, 59, 20, "infovilebath"), new Button(4, 14, 55, 59, 20, "infoumabel"))),
    MAIN("concierge_main", "ConciergeMain", 276, 182, false,
            List.of(new Line("gui.thermal_shock_reforged.concierge_main.label_concierge", 67, 93, -1)),
            List.of(new Image("mainspeechbox", 0, 103, 276, 276, 276, 276, false), new Image("mainflavourboxes", 62, -110, 214, 214, 214, 214, false), new Image("concrubiconidleportrait", -32, -20, 128, 128, 128, 1536, true)),
            List.of(new Button(0, 203, -6, 65, 22, "maininfobuttona"), new Button(1, 203, 18, 65, 22, "maintradebuttona"), new Button(2, 203, 42, 65, 22, "mainerrandsbuttona"), new Button(3, 203, 74, 65, 22, "mainbonusbuttona"))),
    TRADE_INTRO("concierge_trade_epl", "ConciergeTradeEpl", 276, 182, false,
            List.of(new Line("gui.thermal_shock_reforged.concierge_trade_epl.label_kutty", 9, 112, -1, 11), new Line("gui.thermal_shock_reforged.concierge_trade_epl.label_concierge", 67, 93, -1)),
            List.of(new Image("mainspeechbox", 0, 103, 276, 276, 276, 276, false), new Image("mainlabelbox", 62, -30, 134, 134, 134, 134, false), new Image("concem2portrait", -32, -20, 128, 128, 128, 1536, true)),
            List.of(new Button(0, 237, 161, 38, 20, "nextbuttona"))),
    BLIZZARD("conc_info_blizzard", "ConcInfoBlizzard", 276, 182, false,
            List.of(new Line("gui.thermal_shock_reforged.conc_info_blizzard.label_kutty", 9, 112, -1, 11), new Line("gui.thermal_shock_reforged.conc_info_blizzard.label_concierge", 67, 93, -1)),
            List.of(new Image("mainspeechbox", 0, 103, 276, 276, 276, 276, false), new Image("mainlabelbox", 62, -30, 134, 134, 134, 134, false), new Image("concem3portrait", -32, -20, 128, 128, 128, 128, false)),
            List.of(new Button(0, 237, 161, 38, 20, "nextbuttona"))),
    FLORIST("conc_info_florist", "ConcInfoFlorist", 276, 182, false,
            List.of(new Line("gui.thermal_shock_reforged.conc_info_florist.label_kutty", 9, 112, -1, 11), new Line("gui.thermal_shock_reforged.conc_info_florist.label_concierge", 67, 93, -1)),
            List.of(new Image("mainspeechbox", 0, 103, 276, 276, 276, 276, false), new Image("mainlabelbox", 62, -30, 134, 134, 134, 134, false), new Image("concem2portrait", -32, -20, 128, 128, 128, 1536, true)),
            List.of(new Button(0, 237, 161, 38, 20, "nextbuttona"))),
    INFECTION("conc_info_infection", "ConcInfoInfection", 276, 182, false,
            List.of(new Line("gui.thermal_shock_reforged.conc_info_infection.label_kutty", 9, 112, -1, 11), new Line("gui.thermal_shock_reforged.conc_info_infection.label_concierge", 67, 93, -1)),
            List.of(new Image("mainspeechbox", 0, 103, 276, 276, 276, 276, false), new Image("mainlabelbox", 62, -30, 134, 134, 134, 134, false), new Image("concem1portrait", -32, -20, 128, 128, 128, 1536, true)),
            List.of(new Button(0, 237, 161, 38, 20, "nextbuttona"))),
    SELF("conc_info_self", "ConcInfoSelf", 276, 182, false,
            List.of(new Line("gui.thermal_shock_reforged.conc_info_self.label_kutty", 9, 112, -1, 11), new Line("gui.thermal_shock_reforged.conc_info_self.label_concierge", 67, 93, -1)),
            List.of(new Image("mainspeechbox", 0, 103, 276, 276, 276, 276, false), new Image("mainlabelbox", 62, -30, 134, 134, 134, 134, false), new Image("concrubiconidleportrait", -32, -20, 128, 128, 128, 1536, true)),
            List.of(new Button(0, 237, 161, 38, 20, "nextbuttona"))),
    VILEBATH("conc_info_vilebath", "ConcInfoVilebath", 276, 182, false,
            List.of(new Line("gui.thermal_shock_reforged.conc_info_vilebath.label_kutty", 9, 112, -1, 11), new Line("gui.thermal_shock_reforged.conc_info_vilebath.label_concierge", 67, 93, -1)),
            List.of(new Image("mainspeechbox", 0, 103, 276, 276, 276, 276, false), new Image("mainlabelbox", 62, -30, 134, 134, 134, 134, false), new Image("concrubiconidleportrait", -32, -20, 128, 128, 128, 1536, true)),
            List.of(new Button(0, 237, 161, 38, 20, "nextbuttona"))),
    HEAVY("conc_trade_heavy_round", "ConcTradeHeavyRound", 206, 196, true,
            List.of(new Line("gui.thermal_shock_reforged.conc_trade_heavy_round.label_xx", 49, 52, -4124383), new Line("gui.thermal_shock_reforged.conc_trade_heavy_round.label_xx1", 69, 52, -15427946), new Line("gui.thermal_shock_reforged.conc_trade_heavy_round.label_xx2", 89, 52, -6218527), new Line("gui.thermal_shock_reforged.conc_trade_heavy_round.label_xxx", 49, 72, -5577638), new Line("gui.thermal_shock_reforged.conc_trade_heavy_round.label_lorem_ipsum", 68, 29, -1)),
            List.of(new Image("conciergetrademenu", -20, 0, 246, 180, 246, 180, false), new Image("heavy_round", 46, 25, 16, 16, 16, 16, false)),
            List.of(new Button(0, 84, 73, 38, 20, "tradebuttona"), new Button(1, 167, 50, 14, 21, "adamantine_spice"), new Button(2, 25, 50, 14, 21, "tabcycleleft"))),
    LARGE_LILY("conc_trade_large_spider_lily", "ConcTradeLargeSpiderLily", 206, 196, true,
            List.of(new Line("gui.thermal_shock_reforged.conc_trade_large_spider_lily.label_xx", 49, 52, -4124383), new Line("gui.thermal_shock_reforged.conc_trade_large_spider_lily.label_xx1", 69, 52, -15427946), new Line("gui.thermal_shock_reforged.conc_trade_large_spider_lily.label_xx2", 89, 52, -6218527), new Line("gui.thermal_shock_reforged.conc_trade_large_spider_lily.label_xxx", 49, 72, -5577638), new Line("gui.thermal_shock_reforged.conc_trade_large_spider_lily.label_lorem_ipsum", 68, 29, -1)),
            List.of(new Image("conciergetrademenu", -20, 0, 246, 180, 246, 180, false), new Image("large_spider_lily_item", 45, 24, 20, 20, 20, 20, false)),
            List.of(new Button(0, 84, 73, 38, 20, "tradebuttona"), new Button(1, 167, 50, 14, 21, "adamantine_spice"), new Button(2, 25, 50, 14, 21, "tabcycleleft"))),
    LIGHT("conc_trade_light_round", "ConcTradeLightRound", 206, 196, true,
            List.of(new Line("gui.thermal_shock_reforged.conc_trade_light_round.label_xx", 49, 52, -4124383), new Line("gui.thermal_shock_reforged.conc_trade_light_round.label_xx1", 69, 52, -15427946), new Line("gui.thermal_shock_reforged.conc_trade_light_round.label_xx2", 89, 52, -6218527), new Line("gui.thermal_shock_reforged.conc_trade_light_round.label_xxx", 49, 72, -5577638), new Line("gui.thermal_shock_reforged.conc_trade_light_round.label_lorem_ipsum", 68, 29, -1)),
            List.of(new Image("conciergetrademenu", -20, 0, 246, 180, 246, 180, false), new Image("light_round", 46, 25, 16, 16, 16, 16, false)),
            List.of(new Button(0, 84, 73, 38, 20, "tradebuttona"), new Button(1, 167, 50, 14, 21, "adamantine_spice"), new Button(2, 25, 50, 14, 21, "tabcycleleft"))),
    PANACEA("conc_trade_panacea", "ConcTradePanacea", 206, 196, true,
            List.of(new Line("gui.thermal_shock_reforged.conc_trade_panacea.label_xx", 49, 52, -4124383), new Line("gui.thermal_shock_reforged.conc_trade_panacea.label_xx1", 69, 52, -15427946), new Line("gui.thermal_shock_reforged.conc_trade_panacea.label_xx2", 89, 52, -6218527), new Line("gui.thermal_shock_reforged.conc_trade_panacea.label_xxx", 49, 72, -5577638), new Line("gui.thermal_shock_reforged.conc_trade_panacea.label_lorem_ipsum", 68, 29, -1)),
            List.of(new Image("conciergetrademenu", -20, 0, 246, 180, 246, 180, false), new Image("panacea", 47, 26, 16, 16, 16, 16, false)),
            List.of(new Button(0, 84, 73, 38, 20, "tradebuttona"), new Button(1, 167, 50, 14, 21, "adamantine_spice"), new Button(2, 25, 50, 14, 21, "tabcycleleft"))),
    SPECIAL("conc_trade_spec_round", "ConcTradeSpecRound", 206, 196, true,
            List.of(new Line("gui.thermal_shock_reforged.conc_trade_spec_round.label_xx", 49, 52, -4124383), new Line("gui.thermal_shock_reforged.conc_trade_spec_round.label_xx1", 69, 52, -15427946), new Line("gui.thermal_shock_reforged.conc_trade_spec_round.label_xx2", 89, 52, -6218527), new Line("gui.thermal_shock_reforged.conc_trade_spec_round.label_xxx", 49, 72, -5577638), new Line("gui.thermal_shock_reforged.conc_trade_spec_round.label_lorem_ipsum", 68, 29, -1)),
            List.of(new Image("conciergetrademenuextend", -20, 0, 246, 180, 246, 180, false), new Image("magnetic_round", 46, 25, 16, 16, 16, 16, false)),
            List.of(new Button(0, 84, 73, 38, 20, "tradebuttona"), new Button(1, 167, 50, 14, 21, "adamantine_spice"), new Button(2, 25, 50, 14, 21, "tabcycleleft"))),
    LILIES("conc_trade_spider_lilies", "ConcTradeSpiderLilies", 206, 196, true,
            List.of(new Line("gui.thermal_shock_reforged.conc_trade_spider_lilies.label_xx", 49, 52, -4124383), new Line("gui.thermal_shock_reforged.conc_trade_spider_lilies.label_xx1", 69, 52, -15427946), new Line("gui.thermal_shock_reforged.conc_trade_spider_lilies.label_xx2", 89, 52, -6218527), new Line("gui.thermal_shock_reforged.conc_trade_spider_lilies.label_xxx", 49, 72, -5577638), new Line("gui.thermal_shock_reforged.conc_trade_spider_lilies.label_lorem_ipsum", 68, 29, -1)),
            List.of(new Image("conciergetrademenu", -20, 0, 246, 180, 246, 180, false), new Image("spider_lily_item", 45, 24, 20, 20, 20, 20, false)),
            List.of(new Button(0, 84, 73, 38, 20, "tradebuttona"), new Button(1, 167, 50, 14, 21, "adamantine_spice"), new Button(2, 25, 50, 14, 21, "tabcycleleft"))),
    BIOSAMPLER("conc_trade_biosampler", "ConcTradeBiosampler", 206, 196, true,
            List.of(new Line("gui.thermal_shock_reforged.conc_trade_biosampler.label_xx", 49, 52, -4124383), new Line("gui.thermal_shock_reforged.conc_trade_biosampler.label_xx1", 69, 52, -15427946), new Line("gui.thermal_shock_reforged.conc_trade_biosampler.label_xx2", 89, 52, -6218527), new Line("gui.thermal_shock_reforged.conc_trade_biosampler.label_xxx", 49, 72, -5577638), new Line("gui.thermal_shock_reforged.conc_trade_biosampler.label_lorem_ipsum", 68, 29, -1)),
            List.of(new Image("conciergetrademenu", -20, 0, 246, 180, 246, 180, false), new Image("biosampler", 47, 26, 16, 16, 16, 16, false)),
            List.of(new Button(0, 84, 73, 38, 20, "tradebuttona"), new Button(1, 167, 50, 14, 21, "adamantine_spice"), new Button(2, 25, 50, 14, 21, "tabcycleleft"))),
    BIOFUSER("conc_trade_biofuser", "ConcTradeBiofuser", 206, 196, true,
            List.of(new Line("gui.thermal_shock_reforged.conc_trade_biofuser.label_xx", 49, 52, -4124383), new Line("gui.thermal_shock_reforged.conc_trade_biofuser.label_xx1", 69, 52, -15427946), new Line("gui.thermal_shock_reforged.conc_trade_biofuser.label_xx2", 89, 52, -6218527), new Line("gui.thermal_shock_reforged.conc_trade_biofuser.label_xxx", 49, 72, -5577638), new Line("gui.thermal_shock_reforged.conc_trade_biofuser.label_lorem_ipsum", 68, 29, -1)),
            List.of(new Image("conciergetrademenu", -20, 0, 246, 180, 246, 180, false), new Image("biofuser", 47, 26, 16, 16, 16, 16, false)),
            List.of(new Button(0, 84, 73, 38, 20, "tradebuttona"), new Button(1, 167, 50, 14, 21, "adamantine_spice"), new Button(2, 25, 50, 14, 21, "tabcycleleft"))),
    BLOODYSUCKLE("conc_trade_bloodysuckle", "ConcTradeBloodysuckle", 206, 196, true,
            List.of(new Line("gui.thermal_shock_reforged.conc_trade_bloodysuckle.label_xx", 49, 52, -4124383), new Line("gui.thermal_shock_reforged.conc_trade_bloodysuckle.label_xx1", 69, 52, -15427946), new Line("gui.thermal_shock_reforged.conc_trade_bloodysuckle.label_xx2", 89, 52, -6218527), new Line("gui.thermal_shock_reforged.conc_trade_bloodysuckle.label_xxx", 49, 72, -5577638), new Line("gui.thermal_shock_reforged.conc_trade_bloodysuckle.label_lorem_ipsum", 68, 29, -1)),
            List.of(new Image("conciergetrademenu", -20, 0, 246, 180, 246, 180, false), new Image("bloodysuckle", 47, 26, 16, 16, 16, 16, false)),
            List.of(new Button(0, 84, 73, 38, 20, "tradebuttona"), new Button(1, 167, 50, 14, 21, "adamantine_spice"), new Button(2, 25, 50, 14, 21, "tabcycleleft"))),
    SPOOKY_LAMP("conc_trade_spooky_lamp", "ConcTradeSpookyLamp", 206, 196, true,
            List.of(new Line("gui.thermal_shock_reforged.conc_trade_spooky_lamp.label_xx", 49, 52, -4124383), new Line("gui.thermal_shock_reforged.conc_trade_spooky_lamp.label_xx1", 69, 52, -15427946), new Line("gui.thermal_shock_reforged.conc_trade_spooky_lamp.label_xx2", 89, 52, -6218527), new Line("gui.thermal_shock_reforged.conc_trade_spooky_lamp.label_xxx", 49, 72, -5577638), new Line("gui.thermal_shock_reforged.conc_trade_spooky_lamp.label_lorem_ipsum", 68, 29, -1)),
            List.of(new Image("conciergetrademenu", -20, 0, 246, 180, 246, 180, false), new Image("spooky_shale_lamp", 47, 26, 16, 16, 16, 16, false)),
            List.of(new Button(0, 84, 73, 38, 20, "tradebuttona"), new Button(1, 167, 50, 14, 21, "adamantine_spice"), new Button(2, 25, 50, 14, 21, "tabcycleleft"))),
    SPIREWOOD("conc_trade_spirewood", "ConcTradeSpirewood", 206, 196, true,
            List.of(new Line("gui.thermal_shock_reforged.conc_trade_spirewood.label_xx", 49, 52, -4124383), new Line("gui.thermal_shock_reforged.conc_trade_spirewood.label_xx1", 69, 52, -15427946), new Line("gui.thermal_shock_reforged.conc_trade_spirewood.label_xx2", 89, 52, -6218527), new Line("gui.thermal_shock_reforged.conc_trade_spirewood.label_xxx", 49, 72, -5577638), new Line("gui.thermal_shock_reforged.conc_trade_spirewood.label_lorem_ipsum", 68, 29, -1)),
            List.of(new Image("conciergetrademenu", -20, 0, 246, 180, 246, 180, false), new Image("spirewood_log", 47, 26, 16, 16, 16, 16, false)),
            List.of(new Button(0, 84, 73, 38, 20, "tradebuttona"), new Button(1, 167, 50, 14, 21, "adamantine_spice"), new Button(2, 25, 50, 14, 21, "tabcycleleft"))),
    SWEETSPICE("conc_trade_sweetspice", "ConcTradeSweetspice", 206, 196, true,
            List.of(new Line("gui.thermal_shock_reforged.conc_trade_sweetspice.label_xx", 49, 52, -4124383), new Line("gui.thermal_shock_reforged.conc_trade_sweetspice.label_xx1", 69, 52, -15427946), new Line("gui.thermal_shock_reforged.conc_trade_sweetspice.label_xx2", 89, 52, -6218527), new Line("gui.thermal_shock_reforged.conc_trade_sweetspice.label_xxx", 49, 72, -5577638), new Line("gui.thermal_shock_reforged.conc_trade_sweetspice.label_lorem_ipsum", 68, 29, -1)),
            List.of(new Image("conciergetrademenu", -20, 0, 246, 180, 246, 180, false), new Image("sweetspice", 47, 26, 16, 16, 16, 16, false)),
            List.of(new Button(0, 84, 73, 38, 20, "tradebuttona"), new Button(1, 167, 50, 14, 21, "adamantine_spice"), new Button(2, 25, 50, 14, 21, "tabcycleleft"))),
    WIDE("conc_trade_wide_angle", "ConcTradeWideAngle", 206, 196, true,
            List.of(new Line("gui.thermal_shock_reforged.conc_trade_wide_angle.label_xx", 49, 52, -4124383), new Line("gui.thermal_shock_reforged.conc_trade_wide_angle.label_xx1", 69, 52, -15427946), new Line("gui.thermal_shock_reforged.conc_trade_wide_angle.label_xx2", 89, 52, -6218527), new Line("gui.thermal_shock_reforged.conc_trade_wide_angle.label_xxx", 49, 72, -5577638), new Line("gui.thermal_shock_reforged.conc_trade_wide_angle.label_lorem_ipsum", 68, 29, -1)),
            List.of(new Image("conciergetrademenu", -20, 0, 246, 180, 246, 180, false), new Image("wide_angle", 47, 26, 16, 16, 16, 16, false)),
            List.of(new Button(0, 84, 73, 38, 20, "tradebuttona"), new Button(1, 167, 50, 14, 21, "adamantine_spice"), new Button(2, 25, 50, 14, 21, "tabcycleleft")));

    public boolean bonus() {
        return this == BLOODYSUCKLE || this == SPOOKY_LAMP || this == SPIREWOOD || this == SWEETSPICE;
    }

    public final String id;
    public final String title;
    public final int width;
    public final int height;
    public final String trade;
    public final List<Line> lines;
    public final List<Image> images;
    public final List<Button> buttons;
    ConciergePage(String id, String title, int width, int height, boolean trade, List<Line> lines, List<Image> images, List<Button> buttons) {
        this.id = id; this.title = title; this.width = width; this.height = height; if (trade) this.trade = id; else this.trade = null; this.lines = lines; this.images = images; this.buttons = buttons;
    }
    public record Line(String key, int x, int y, int color, int spacing) { public Line(String key, int x, int y, int color) { this(key, x, y, color, 0); } }
    public record Image(String texture, int x, int y, int width, int height, int textureWidth, int textureHeight, boolean animated) { }
    public record Button(int action, int x, int y, int width, int height, String texture) { }
}
