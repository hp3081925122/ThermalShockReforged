package com.hp.thermalshockreforged.content.npc.larvae;

import java.util.List;

public enum LarvaePage {
    EPL_1("larvae_epl_1",
            new Line("label_kutty", 9, 112, -6697729),
            new Line("label_concierge", 5, 94, -1),
            new Line("label_especially_if_you_have_xp", 9, 123, -6697729),
            new Line("label_i_got_a_jawbreaker_but_i_cant", 9, 134, -13210),
            new Line("label_be_a_regular_rock", 9, 145, -13210),
            new Line("label_i_got_marshmallow_dont_ask", 9, 156, -39322),
            new Line("label_i_already_finished_them", 9, 167, -39322)),
    EPL_2("larvae_epl_2",
            new Line("label_concierge", 5, 94, -1),
            new Line("label_i_got_a_jawbreaker_but_i_cant", 9, 112, -13210),
            new Line("label_be_a_regular_rock", 9, 123, -13210),
            new Line("label_i_got_marshmallow_dont_ask", 9, 134, -39322)),
    EPL_3("larvae_epl_3",
            new Line("label_kutty", 9, 112, -6697729),
            new Line("label_concierge", 5, 94, -1),
            new Line("label_i_got_marshmallow_dont_ask", 9, 123, -39322),
            new Line("label_i_already_finished_them", 9, 134, -39322),
            new Line("label_and_the_guys_up_the_stairs_are_b", 9, 145, -39322)),
    EPL_4("larvae_epl_4",
            new Line("label_kutty", 9, 112, -6697729),
            new Line("label_concierge", 5, 94, -1),
            new Line("label_empty", 9, 123, -13210),
            new Line("label_yeah_were_not_leaving_until", 9, 134, -6697729),
            new Line("label_everyone_in_town", 9, 144, -6697729),
            new Line("label_come_on_i_know_you", 9, 155, -6697729)),
    EPL_5("larvae_epl_5",
            new Line("label_kutty", 9, 112, -6697729),
            new Line("label_concierge", 5, 94, -1),
            new Line("label_i_got_a_jawbreaker_but_i_cant", 9, 123, -13210),
            new Line("label_i_got_marshmallow_dont_ask", 9, 134, -39322)),
    EPL_6("larvae_epl_6",
            new Line("label_kutty", 9, 112, -6697729),
            new Line("label_concierge", 5, 94, -1),
            new Line("label_i_got_a_jawbreaker_but_i_cant", 9, 123, -13210),
            new Line("label_i_got_marshmallow_dont_ask", 9, 134, -39322)),
    EPL_7("larvae_epl_7",
            new Line("label_kutty", 9, 112, -6697729),
            new Line("label_concierge", 5, 94, -1),
            new Line("label_i_got_a_jawbreaker_but_i_cant", 9, 123, -13210),
            new Line("label_i_got_marshmallow_dont_ask", 9, 134, -39322)),
    EPL_8("larvae_epl_8",
            new Line("label_kutty", 9, 136, -6697729),
            new Line("label_concierge", 5, 94, -1),
            new Line("label_i_got_a_jawbreaker_but_i_cant", 9, 114, -13210),
            new Line("label_i_got_marshmallow_dont_ask", 9, 125, -39322)),
    EPL_9("larvae_epl_9",
            new Line("label_kutty", 9, 115, -6697729),
            new Line("label_concierge", 5, 94, -1),
            new Line("label_i_got_a_jawbreaker_but_i_cant", 9, 126, -13210),
            new Line("label_i_got_marshmallow_dont_ask", 9, 137, -39322)),
    EPL_10("larvae_epl_10",
            new Line("label_kutty", 9, 115, -6697729),
            new Line("label_concierge", 5, 94, -1),
            new Line("label_i_got_a_jawbreaker_but_i_cant", 9, 126, -6697729)),
    CONFIRM("larvae_errand_1",
            new Line("label_kutty", 82, 59, -1)),
    UHHH("larvae_uhhh",
            new Line("label_kutty", 9, 115, -1),
            new Line("label_concierge", 67, 94, -1),
            new Line("label_i_got_a_jawbreaker_but_i_cant", 9, 126, -1)),
    LAUT_PAIN("laut_pain_1",
            new Line("label_kutty", 9, 112, -1),
            new Line("label_concierge", 67, 93, -1));

    public record Line(String suffix, int x, int y, int color) { }
    public final String id;
    public final List<Line> lines;

    LarvaePage(String id, Line... lines) {
        this.id = id;
        this.lines = List.of(lines);
    }

    public String key(Line line) {
        return "gui.thermal_shock_reforged." + id + "." + line.suffix();
    }
}
