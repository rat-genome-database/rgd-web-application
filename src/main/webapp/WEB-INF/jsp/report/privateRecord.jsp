<%--
    Shown in place of a report when the object's status is PRIVATE and this is not a curation
    server (RGDD-2888). Nothing about the object is written - no symbol, name, title or
    description - because for alleles and strains those alone say what gene was modified and
    by whom. The RGD ID is the one the visitor requested.
--%>
<%
    String pageTitle = "Private record - " + edu.mcw.rgd.services.RgdContext.getLongSiteName(request);
    String headContent = "<meta name=\"robots\" content=\"noindex\">";
    String pageDescription = "";
    Object privateRgdId = request.getAttribute("privateRgdId");
%>
<%@ include file="/common/headerarea.jsp"%>

<div style="margin:40px 20px; font-size:16px;">
    <b>This record is private.</b>
    <% if (privateRgdId != null) { %>RGD:<%=privateRgdId%> is not available on the public website.<% } %>
</div>

<%@ include file="/common/footerarea.jsp"%>
