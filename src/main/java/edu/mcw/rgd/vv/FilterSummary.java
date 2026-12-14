package edu.mcw.rgd.vv;

import edu.mcw.rgd.web.HttpRequestFacade;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The variant filters a Variant Visualizer request actually applies, written out for the
 * result pages -- they are reached by URL and show no sign of the options form that
 * produced them, so there is otherwise no way to tell a filtered count from a raw one.
 *
 * Labels match the ones on the options page (vv/options.jsp) so that a filter reads the
 * same wherever it appears. Every parameter the search honours is listed here: a filter
 * that quietly fails to show up would be worse than no summary at all.
 *
 * Only filters that differ from the defaults on the options page are reported, so the
 * summary says what was narrowed rather than restating an untouched form. Those defaults,
 * as vv/options.jsp renders them for a search arriving from the region step:
 *
 *   - every checkbox unticked (none is given an unconditional "checked")
 *   - Conservation "Any" (no option carries "selected")
 *   - Min Reads 1, the value the field is pre-filled with
 *   - Max Reads empty
 *
 * Parameters the options page does not offer at all -- the score bounds, dbSNP, allele
 * count and the hemizygous variations -- default to off, so they show up only when a
 * hand-built URL sets them. Keep this in step with options.jsp: a default that drifts
 * apart from the form would make the summary either noisy or quietly incomplete.
 */
public class FilterSummary {

    /**
     * Min Reads as the options page presents it. The field arrives pre-filled with 1
     * (options.jsp: {@code String defaultDepth = "1"}), so 1 is an untouched form rather
     * than a choice. Empty and 0 stay quiet as well: they are below that default and
     * VVService adds no depth filter for them, so there is no narrowing to report.
     */
    private static final List<String> DEPTH_LOW_DEFAULTS = Arrays.asList("", "0", "1");

    /** Max Reads starts empty on the options page, and an empty or 0 bound filters nothing. */
    private static final List<String> NO_BOUND = Arrays.asList("", "0");

    /** "Label: value" lines, one per filter group in use; empty when nothing is filtered. */
    public static List<String> of(HttpRequestFacade req) {
        List<String> filters = new ArrayList<>();

        addGroup(filters, req, "Location",
                "intergenic", "Intergenic",
                "genic", "Genic",
                "nearSpliceSite", "Near Splice Site",
                "intron", "Intron",
                "3prime", "3' UTR",
                "5prime", "5' UTR");

        addGroup(filters, req, "Variant Type",
                "snv", "SNV",
                "ins", "Insertion",
                "del", "Deletion");

        addGroup(filters, req, "Limit to",
                "proteinCoding", "Coding Exon",
                "frameshift", "Frameshift",
                "prematureStopCodon", "Premature Stop",
                "readthroughMutation", "Readthrough");

        addConservation(filters, req);

        addGroup(filters, req, "Amino Acid Change",
                "synonymous", "Synonymous",
                "nonSynonymous", "Non-Synonymous");

        addGroup(filters, req, "Polyphen Prediction",
                "probably", "Probably Damaging",
                "possibly", "Possibly Damaging",
                "benign", "Benign");

        addGroup(filters, req, "Clinical Significance",
                "cs_pathogenic", "Pathogenic / Likely Pathogenic",
                "cs_benign", "Benign",
                "cs_other", "Uncertain Significance");

        addRange(filters, req, "Depth of Coverage (reads)", "depthLowBound", DEPTH_LOW_DEFAULTS, "depthHighBound", NO_BOUND);

        addGroup(filters, req, "Zygosity",
                "het", "Heterozygous",
                "hom", "Homozygous",
                "possiblyHom", "Possibly Homozygous",
                "hemi", "Hemizygous",
                "probablyHemi", "Probably Hemizygous",
                "possiblyHemi", "Possibly Hemizygous",
                "hetDiffFromRef", "Heterozygous, differs from reference",
                "excludePossibleError", "Exclude Low Read %");

        addRange(filters, req, "Variant Score", "scoreLowBound", NO_BOUND, "scoreHighBound", NO_BOUND);

        addGroup(filters, req, "dbSNP",
                "notDBSNP", "Not in dbSNP",
                "foundDBSNP", "Found in dbSNP");

        addGroup(filters, req, "Allele Count",
                "alleleCount1", "1",
                "alleleCount2", "2",
                "alleleCount3", "3",
                "alleleCount4", "4");

        if (isChecked(req, "showDifferences")) {
            filters.add("Show Differences: common variants between strains excluded");
        }

        return filters;
    }

    /** One line per checkbox group, naming the boxes that are ticked. */
    private static void addGroup(List<String> filters, HttpRequestFacade req, String label, String... paramsAndLabels) {
        List<String> ticked = new ArrayList<>();
        for (int i = 0; i + 1 < paramsAndLabels.length; i += 2) {
            if (isChecked(req, paramsAndLabels[i])) {
                ticked.add(paramsAndLabels[i + 1]);
            }
        }
        if (!ticked.isEmpty()) {
            filters.add(label + ": " + String.join(", ", ticked));
        }
    }

    /** Either bound on its own is a filter, so report whichever bounds narrow the search. */
    private static void addRange(List<String> filters, HttpRequestFacade req, String label,
                                 String lowParam, List<String> lowDefaults,
                                 String highParam, List<String> highDefaults) {
        String low = bound(req, lowParam, lowDefaults);
        String high = bound(req, highParam, highDefaults);
        if (low.isEmpty() && high.isEmpty()) {
            return;
        }
        String range;
        if (high.isEmpty()) {
            range = "min " + low;
        } else if (low.isEmpty()) {
            range = "max " + high;
        } else {
            range = low + " to " + high;
        }
        filters.add(label + ": " + range);
    }

    private static void addConservation(List<String> filters, HttpRequestFacade req) {
        String conservation;
        switch (value(req, "con")) {
            case "n":  conservation = "None (0)";            break;
            case "l":  conservation = "Low (.01-.49)";       break;
            case "m":  conservation = "Moderate (.5-.749)";  break;
            case "h":  conservation = "High (.75-1.0)";      break;
            default:   return;   // "Any" filters nothing
        }
        filters.add("Conservation: " + conservation);
    }

    private static boolean isChecked(HttpRequestFacade req, String param) {
        return value(req, param).equalsIgnoreCase("true");
    }

    /** A bound, unless it is left at a value that narrows nothing. */
    private static String bound(HttpRequestFacade req, String param, List<String> defaults) {
        String value = number(req, param);
        return defaults.contains(value) ? "" : value;
    }

    /**
     * A bound, only if it really is a number. Bounds are the one part of this summary that
     * echoes the URL back to the page, and the search itself only honours numbers, so
     * anything else is dropped rather than printed.
     */
    private static String number(HttpRequestFacade req, String param) {
        String value = value(req, param);
        return value.matches("-?\\d+(\\.\\d+)?") ? value : "";
    }

    private static String value(HttpRequestFacade req, String param) {
        String value = req.getParameter(param);
        return value == null ? "" : value.trim();
    }
}
