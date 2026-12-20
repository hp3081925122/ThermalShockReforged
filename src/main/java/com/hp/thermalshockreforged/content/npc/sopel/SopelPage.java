package com.hp.thermalshockreforged.content.npc.sopel;

import java.util.List;

public enum SopelPage {
    INTRO_1("sopel_intro_epl_1", "sopel_idle_portrait_27", "label_line_1", "label_line_2", "label_line_2_b", "label_line_3", "label_line_3_b", "label_line_4"),
    INTRO_2("sopel_intro_epl_2", "sopel_em_1_portrait", "label_line_1", "label_line_1_b", "label_line_1_c", "label_line_2"),
    INTRO_3("sopel_intro_epl_3", "sopel_em_2_portrait", "label_line_1", "label_line_1_b", "label_line_2", "label_line_2_b"),
    INTRO_4("sopel_intro_epl_4", "sopel_idle_portrait_27", "label_line_1", "label_line_2", "label_line_2_b"),
    CHOICE("sopel_intro_epl_choice_1", "", "label_kutty"),
    YES("sopel_intro_epl_5", "sopel_idle_portrait_27", "label_line_1"),
    NO("sopel_intro_epl_5b", "sopel_idle_portrait_27", "label_line_1"),
    ALT_1("sopel_alt_1", "sopel_em_1_portrait", "label_line_1", "label_line_1_b", "label_line_2"),
    ALT_2("sopel_alt_2", "sopel_idle_portrait_27", "label_line_1", "label_line_2"),
    ALT_3("sopel_alt_3", "sopel_idle_portrait_27", "label_line_1", "label_line_2", "label_line_3", "label_line_3_b"),
    SECRET("sopel_secret_1", "sopel_idle_portrait_27", "label_line_1"),
    REFIGHT("sopel_refight_1", "sopel_idle_portrait_27", "label_line_1", "label_line_2"),
    END("sopel_end_1", "sopel_em_3_portrait", "label_line_1", "label_line_1_b", "label_line_2", "label_line_2_b", "label_line_3");
    public final String id;
    public final String portrait;
    public final List<Line> lines;
    SopelPage(String id, String portrait, String... keys) {
        this.id = id;
        this.portrait = portrait;
        var labels = new java.util.ArrayList<Line>();
        for (int i = 0; i < keys.length; i++) {
            String key = "gui.thermal_shock_reforged." + id + "." + keys[i];
            labels.add(portrait.isEmpty() ? new Line(key, 90, 59, -1) : new Line(key, 9, 112 + i * 10, -240556));
        }
        lines = List.copyOf(labels);
    }
    public SopelPage next(int button) {
        return switch (this) {
            case INTRO_1 -> INTRO_2;
            case INTRO_2 -> INTRO_3;
            case INTRO_3 -> INTRO_4;
            case INTRO_4 -> CHOICE;
            case CHOICE -> button == 0 ? YES : NO;
            case ALT_1 -> ALT_2;
            case ALT_2 -> ALT_3;
            case ALT_3, YES, NO, SECRET, REFIGHT, END -> null;
        };
    }
    public record Line(String key, int x, int y, int color, int spacing) { public Line(String key, int x, int y, int color) { this(key, x, y, color, 0); } }
}
