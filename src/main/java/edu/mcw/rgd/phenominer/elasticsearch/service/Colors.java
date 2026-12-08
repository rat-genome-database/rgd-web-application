package edu.mcw.rgd.phenominer.elasticsearch.service;

import java.awt.*;
import java.util.*;

public class Colors {

    /** Opacity used for the bar fills; high enough that hues stay distinguishable. */
    private static final double ALPHA = 0.85;

    /**
     * Hand picked, widely separated hues used for the first series. Charts almost always
     * need only a handful of colors, and these are the ones the user actually sees, so
     * they are curated instead of computed.
     */
    private static final int[][] PALETTE = {
            { 31, 119, 180},   // blue
            {214,  39,  40},   // red
            { 44, 160,  44},   // green
            {255, 127,  14},   // orange
            {148, 103, 189},   // purple
            { 23, 190, 207},   // cyan
            {227, 119, 194},   // pink
            {140,  86,  75},   // brown
            {188, 189,  34},   // olive
            {127, 127, 127},   // gray
            {  0,  38, 128},   // navy
            {255, 215,  64},   // yellow
            {  0, 128, 128},   // teal
            {230,  97,   1},   // burnt orange
            {106,  61, 154},   // violet
            {166, 206, 227},   // pale blue
            {251, 154, 153},   // salmon
            {153,   0, 153},   // magenta
            {177,  89,  40},   // sienna
            {  0,   0,   0}    // black
    };

    public static final Map<Integer, String> colors;

    static {
        int numColors = 300;
        colors = new LinkedHashMap<>();

        for (int i = 0; i < numColors; i++) {
            colors.put(i, i < PALETTE.length
                    ? rgba(PALETTE[i][0], PALETTE[i][1], PALETTE[i][2])
                    : rgba(generated(i - PALETTE.length)));
        }
    }

    /**
     * Colors past the curated palette: the hue advances by the golden angle so successive
     * entries never land close together, and saturation/brightness rotate through three
     * tiers so even a repeated hue differs in value.
     */
    private static Color generated(int n) {
        float hue = (float) ((n * 137.508) % 360.0) / 360f;
        switch (n % 3) {
            case 0:  return Color.getHSBColor(hue, 0.80f, 0.75f);
            case 1:  return Color.getHSBColor(hue, 0.95f, 0.45f);
            default: return Color.getHSBColor(hue, 0.45f, 0.95f);
        }
    }

    private static String rgba(Color c) {
        return rgba(c.getRed(), c.getGreen(), c.getBlue());
    }

    private static String rgba(int r, int g, int b) {
        return "rgba(" + r + "," + g + "," + b + "," + ALPHA + ")";
    }
}
