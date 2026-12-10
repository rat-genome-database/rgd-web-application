package edu.mcw.rgd.report;

import org.springframework.web.servlet.mvc.Controller;
import org.springframework.web.servlet.ModelAndView;
import edu.mcw.rgd.web.HttpRequestFacade;
import edu.mcw.rgd.dao.impl.RGDManagementDAO;
import edu.mcw.rgd.datamodel.RgdId;
import edu.mcw.rgd.services.RgdContext;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * Buffered ReportController to support Apache mod_cache by setting Content-Length
 */
public abstract class ReportController implements Controller {

    public abstract String getViewUrl() throws Exception;
    public abstract Object getObject(int rgdId) throws Exception;

    protected HttpServletRequest request = null;
    protected HttpServletResponse response = null;

    @Override
    public ModelAndView handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
        this.request = request;
        this.response = response;

        ArrayList<String> error = new ArrayList<>();
        ArrayList<String> warning = new ArrayList<>();
        ArrayList<String> status = new ArrayList<>();
        String path = "/WEB-INF/jsp/report/";

        HttpRequestFacade req = new HttpRequestFacade(request);

        String strRgdId = req.getParameter("id");
        strRgdId = strRgdId.replaceAll("RGD:", "");
        strRgdId = strRgdId.replaceAll("\\)", "");

        int rgdId = 0;
        Object object = null;

        try {
            rgdId = Integer.parseInt(strRgdId);

            try {
                object = isHiddenPrivate(rgdId) ? null : this.getObject(rgdId);
                if (object == null && !isHiddenPrivate(rgdId)) {
                    error.add("Invalid RGD ID for this type of object!");
                }
            } catch (Exception e) {
                error.add(e.getMessage());
            }
        } catch (Exception e) {
            error.add("RGD ID must be Numeric. Please Search Again.");
        }

        // PRIVATE objects (RGDD-2888) are not shown on the public site: the report is replaced by a
        // page that says the record is private and shows nothing about it. Curation servers show
        // the full report with a PRIVATE banner (reportHero.jsp).
        boolean showPrivatePage = false;
        if (rgdId != 0 && isPrivate(rgdId)) {
            if (isCuratorServer()) {
                request.setAttribute("privateRecord", Boolean.TRUE);
            } else {
                showPrivatePage = true;
                object = null;
                error.clear();
                request.setAttribute("privateRgdId", rgdId);
            }
        }

        request.setAttribute("reportObject", object);
        request.setAttribute("requestFacade", req);
        request.setAttribute("error", error);
        request.setAttribute("status", status);
        request.setAttribute("warn", warning);

        String jspPath = showPrivatePage
                ? path + "privateRecord.jsp"
                : (error.size() > 0)
                ? "/WEB-INF/jsp/search/searchByPosition.jsp"
                : path + getViewUrl();

        // === Begin buffering logic to set Content-Length ===
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(new OutputStreamWriter(buffer, response.getCharacterEncoding()), true);

        HttpServletResponseWrapper wrappedResponse = new HttpServletResponseWrapper(response) {
            @Override
            public PrintWriter getWriter() {
                return writer;
            }

            @Override
            public ServletOutputStream getOutputStream() {
                return new ServletOutputStream() {
                    @Override
                    public void write(int b) {
                        buffer.write(b);
                    }

                    @Override
                    public boolean isReady() {
                        return true;
                    }

                    @Override
                    public void setWriteListener(WriteListener listener) {
                        // Not needed for synchronous IO
                    }
                };
            }
        };

        // Render the JSP view into the buffer
        RequestDispatcher dispatcher = request.getRequestDispatcher(jspPath);
        dispatcher.include(request, wrappedResponse);

        writer.flush();
        byte[] content = buffer.toByteArray();


        // Set Content-Length and finalize response
        response.setContentLength(content.length);
        response.setContentType("text/html;charset=UTF-8");
        response.setHeader("Set-Cookie", null);  // removes the header

        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
        calendar.setTime(new Date());
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

// Move to next Monday
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
        int daysUntilMonday = (Calendar.MONDAY - dayOfWeek + 7) % 7;
        if (daysUntilMonday == 0) {
            daysUntilMonday = 7;  // Ensure it's the *next* Monday
        }
        calendar.add(Calendar.DAY_OF_MONTH, daysUntilMonday);

        SimpleDateFormat sdf = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z");
        sdf.setTimeZone(TimeZone.getTimeZone("GMT"));
        String expiresHeader = sdf.format(calendar.getTime());

        response.setHeader("Expires", expiresHeader);

        response.getOutputStream().write(content);

        // Return null: response already sent
        return null;
    }

    /**
     * @return true when the object's RGD ID has status PRIVATE
     */
    /**
     * @return true when the object is PRIVATE and this is not a curation server, i.e. nothing about it may be shown
     */
    public static boolean isHiddenPrivate(int rgdId) {
        return isPrivate(rgdId) && !isCuratorServer();
    }

    static boolean isCuratorServer() {
        try {
            return RgdContext.isCurator();
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isPrivate(int rgdId) {
        try {
            RgdId id = new RGDManagementDAO().getRgdId(rgdId);
            return id != null && "PRIVATE".equals(id.getObjectStatus());
        } catch (Exception e) {
            return false;
        }
    }
}
