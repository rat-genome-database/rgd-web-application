package edu.mcw.rgd.feedback;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Canned responses of the feedback curation tool: ready-made replies a curator can pick on the reply page
 * (messageReply.html). The chosen text is copied into the reply box, where it can be edited before it is sent.
 * <p>
 * To add a canned response, add one more add(...) line to the static block below:
 * the title is what the dropdown shows, the text is what goes into the reply box.
 */
public class FeedbackCannedResponses {

    public static class CannedResponse {
        private final String title;
        private final String text;

        public CannedResponse(String title, String text) {
            this.title = title;
            this.text = text;
        }

        /** @return short name shown in the dropdown */
        public String getTitle() {
            return fillIn(title);
        }

        /** @return the reply text */
        public String getText() {
            return fillIn(text);
        }
    }

    /** placeholder for the year after the current one: in 2027 it becomes 2028 */
    public static final String NEXT_YEAR = "{NEXT_YEAR}";

    // the placeholders are filled in when a response is shown, so the year follows the calendar without a code change
    private static String fillIn(String s) {
        return s.replace(NEXT_YEAR, String.valueOf(java.time.Year.now().getValue() + 1));
    }

    private static final List<CannedResponse> RESPONSES = new ArrayList<>();

    static {
        // canned responses, in the order they are listed in the dropdown, for example:
        // add("Title shown in the dropdown",
        //         "First line of the reply\n" +
        //         "\n" +
        //         "Second paragraph of the reply");
        // {NEXT_YEAR} in a title or a text becomes the year after the current one.

        add("RGD " + NEXT_YEAR + " Calendar Request",
                "Thank you for your interest in the Rat Genome Database " + NEXT_YEAR + " Calendar!\n" +
                "\n" +
                "We can only ship physical calendars to verified academic/research institutions, laboratory personnel, " +
                "and RGD photo contributors. (If you are a researcher who emailed from a personal account, " +
                "please reply from your institutional email address with your lab affiliation so we can fulfill your request.)\n" +
                "\n" +
                "However, you are welcome to download and print the full high-resolution PDF calendar from our website:\n" +
                "https://download.rgd.mcw.edu/data_release/Hi-res_Rat_Calendars/\n" +
                "\n" +
                "Thank you again for your interest in RGD!");

        add("Wanting to purchase rats",
                "Thank you for your request and for your interest in RGD.  RGD is a resource for rat data but not for the rats themselves. " +
                "We are not able to provide pricing or information about how to purchase rat strains. " +
                "Our strain pages provide the most up-to-date information we have on the availability of specific rat strains and, " +
                "where available, provide links to organizations that can give you the information you are looking for.");

        add("Wanting us to link to their patient-centered information site",
                "Thank you for your suggestion.  However, RGD is a research-oriented website.  " +
                "We do not present data, tools or other information geared toward patients or their families.  " +
                "The information you offer, while valuable, is outside the scope of our mission.  " +
                "Please remove this email address and any other RGD-associated email addresses you might have from your mailing list.");

        add("Looking for medical advice for self",
                "Thank you for your question and for your interest in the Rat Genome Database.  " +
                "We are sorry to hear about the problems you are experiencing but we at RGD are not qualified to make any kind of diagnosis " +
                "of your condition or to give you any medical advice.  We are not medical doctors, and we do not work in the field of clinical medicine.  " +
                "RGD is a database and website that integrates, stores and disseminates data from research in the areas of rat, mouse and human " +
                "genetics, genomics, diseases, phenotypes and pathways.  Our data and our tools are free for you (and your doctors) to use " +
                "but we cannot advise you on any medical condition.\n" +
                "\n" +
                "We think it is important that you consult with medical professionals in your area who would be able to review the results " +
                "of all the tests that have been done and make recommendations based on those specific results.  " +
                "If you have concerns that have not been addressed, you should bring these up with your current doctor(s) and geneticist(s), " +
                "and/or seek a second opinion from an expert in your particular condition.  We hope you are able to find the answers you are looking for.");

        // the curator may want to change "family member" to the specific relationship: that can be done on the reply page
        add("Looking for medical advice for a family member (consider changing \"family member\" to the specific relationship)",
                "Thank you for your question and for your interest in the Rat Genome Database.  " +
                "We are sorry to hear about the problems your family member is experiencing but we at RGD are not qualified to make any kind of diagnosis " +
                "of their condition or to give you any medical advice.  We are not medical doctors, and we do not work in the field of clinical medicine.  " +
                "RGD is a database and website that integrates, stores and disseminates data from research in the areas of rat, mouse and human " +
                "genetics, genomics, diseases, phenotypes and pathways.  Our data and our tools are free for you (and your family member's doctors) to use " +
                "but we cannot advise you on any medical condition.\n" +
                "\n" +
                "We think it is important that you consult with medical professionals in your area who would be able to review the results " +
                "of all the tests that have been done and make recommendations based on those specific results.  " +
                "If you have concerns that have not been addressed, you should bring these up with your family member's current doctor(s) and geneticist(s), " +
                "and/or seek a second opinion from an expert in that particular condition.  We hope you are able to find the answers you are looking for.");
    }

    private static void add(String title, String text) {
        RESPONSES.add(new CannedResponse(title, text));
    }

    /** @return all canned responses, in the order they are listed in the dropdown */
    public static List<CannedResponse> getResponses() {
        return Collections.unmodifiableList(RESPONSES);
    }
}
