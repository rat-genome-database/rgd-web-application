package edu.mcw.rgd.feedback;

import edu.mcw.rgd.web.AuthenticationInterceptor;

/**
 * Access check for the user messages tool (curation/feedback/*): the same GitHub sign-in as for the other
 * curation tools, but required on every server, DEV included. The tool works on production messages
 * and emails the people who sent them, so it is never open to everybody.
 */
public class FeedbackAuthenticationInterceptor extends AuthenticationInterceptor {

    @Override
    protected boolean isCheckedOnDev() {
        return true;
    }
}
