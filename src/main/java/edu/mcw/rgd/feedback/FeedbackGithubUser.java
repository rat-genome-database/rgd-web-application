package edu.mcw.rgd.feedback;

import edu.mcw.rgd.datamodel.FBPerson;
import org.json.JSONArray;
import org.json.JSONObject;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * The curator who is signed in to the user messages tool, as GitHub knows them: name and email addresses,
 * read from GitHub with the access token of the sign-in (parameter token or cookie accessToken).
 * <p>
 * The pages of the tool use it to select the curator in the Curator dropdown, or, for somebody who is not
 * a curator on file yet, to fill in the Add New Curator form.
 * GitHub is asked once per session and token; if it cannot be asked, the pages work as without it.
 */
public class FeedbackGithubUser implements Serializable {

    private static final String SESSION_ATTRIBUTE = "feedbackGithubUser";

    private String token;
    private String name = "";
    private final List<String> emails = new ArrayList<>(); // primary email first

    /**
     * Sets request attributes for the Curator dropdown and the Add New Curator form:
     * githubCuratorId - person id of the curator on file with one of the GitHub emails of the signed-in user; or, if there is none,
     * githubEmail, githubFirstName, githubLastName - what to fill the Add New Curator form with.
     * Nothing is set if GitHub does not tell the email of the user.
     */
    public static void suggestCurator(HttpServletRequest request, List<FBPerson> curators) {
        FeedbackGithubUser user = get(request);
        if( user == null || user.emails.isEmpty() ) {
            return;
        }

        for( String email: user.emails ) {
            for( FBPerson curator: curators ) {
                if( email.equalsIgnoreCase(curator.getEmail() == null ? "" : curator.getEmail().trim()) ) {
                    request.setAttribute("githubCuratorId", String.valueOf(curator.getPersonId()));
                    return;
                }
            }
        }

        // not a curator on file: the Add New Curator form is filled in with the primary email and the name
        String firstName = user.name;
        String lastName = "";
        int space = user.name.indexOf(' ');
        if( space > 0 ) {
            firstName = user.name.substring(0, space);
            lastName = user.name.substring(space + 1).trim();
        }
        request.setAttribute("githubEmail", user.emails.get(0));
        request.setAttribute("githubFirstName", truncate(firstName, FeedbackMessageReplyController.MAX_FIRST_NAME));
        request.setAttribute("githubLastName", truncate(lastName, FeedbackMessageReplyController.MAX_LAST_NAME));
    }

    private static String truncate(String s, int maxLength) {
        return s.length() > maxLength ? s.substring(0, maxLength) : s;
    }

    /** @return the signed-in user, or null if there is no access token or GitHub could not be asked */
    private static FeedbackGithubUser get(HttpServletRequest request) {
        String token = request.getParameter("token");
        if( token == null || token.isEmpty() ) {
            Cookie[] cookies = request.getCookies();
            if( cookies != null ) {
                for( Cookie cookie: cookies ) {
                    if( cookie.getName().equalsIgnoreCase("accessToken") ) {
                        token = cookie.getValue();
                    }
                }
            }
        }
        if( token == null || token.isEmpty() ) {
            return null;
        }

        HttpSession session = request.getSession();
        Object cached = session.getAttribute(SESSION_ATTRIBUTE);
        if( cached instanceof FeedbackGithubUser && token.equals(((FeedbackGithubUser) cached).token) ) {
            return (FeedbackGithubUser) cached;
        }

        try {
            FeedbackGithubUser user = new FeedbackGithubUser();
            user.token = token;

            JSONObject profile = new JSONObject(read("https://api.github.com/user", token));
            user.name = profile.optString("name", "").trim();
            String publicEmail = profile.optString("email", "").trim();

            // all email addresses of the account, also the ones that are not public; needs the scope of the sign-in
            try {
                JSONArray emails = new JSONArray(read("https://api.github.com/user/emails", token));
                for( int i=0; i<emails.length(); i++ ) {
                    JSONObject e = emails.getJSONObject(i);
                    String email = e.optString("email", "").trim();
                    // GitHub's own no-reply addresses cannot be written to
                    if( email.isEmpty() || email.toLowerCase().endsWith("@users.noreply.github.com") || !e.optBoolean("verified", true) ) {
                        continue;
                    }
                    if( e.optBoolean("primary", false) ) {
                        user.emails.add(0, email);
                    } else {
                        user.emails.add(email);
                    }
                }
            } catch( Exception e ) {
                e.printStackTrace();
            }
            if( !publicEmail.isEmpty() && !user.emails.contains(publicEmail) ) {
                user.emails.add(publicEmail);
            }

            session.setAttribute(SESSION_ATTRIBUTE, user);
            return user;
        } catch( Exception e ) {
            // GitHub not reachable or the token not accepted: the curator is picked by hand
            e.printStackTrace();
            return null;
        }
    }

    private static String read(String address, String token) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(address).openConnection();
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);
        conn.setRequestProperty("User-Agent", "Mozilla/5.0");
        conn.setRequestProperty("Authorization", "Token " + token);
        if( conn.getResponseCode() != 200 ) {
            throw new Exception("GitHub answered " + conn.getResponseCode() + " for " + address);
        }
        StringBuilder text = new StringBuilder();
        try( BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)) ) {
            String line;
            while( (line = in.readLine()) != null ) {
                text.append(line);
            }
        }
        return text.toString();
    }
}
