<%@ page import="edu.mcw.rgd.reporting.SearchReportStrategy" %>
<%@ page import="edu.mcw.rgd.datamodel.Reference" %>

<%--
  Created by IntelliJ IDEA.
  User: jdepons
  Date: May 30, 2008
  Time: 4:19:11 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%@ include file="../dao.jsp"%>

  <% boolean includeMapping = true; %>
<%
    String title = "References";

    Reference obj = (Reference) request.getAttribute("reportObject");
    String pageTitle = "RGD Reference Report - " + obj.getTitle() + " - " + RgdContext.getLongSiteName(request);
    String headContent = "";
    String pageDescription = obj.getCitation()!=null ? obj.getCitation() : "";


    // handling of RETIRED/WITHDRAWN references: rgd id history is searched for an active rgd id that possibly
    // replaced this retired/withdrawn object
    RgdId refRgdId = managementDAO.getRgdId(obj.getRgdId());
    boolean isRefStatusNotActive = !refRgdId.getObjectStatus().equals("ACTIVE") && !refRgdId.getObjectStatus().equals("PRIVATE");
    Reference newRef = null; // gene that replaced the current one
    if( isRefStatusNotActive ) {
        int newRgdId = managementDAO.getActiveRgdIdFromHistory(obj.getRgdId());

        if( newRgdId>0 )
            newRef = referenceDAO.getReference(newRgdId);
    }
%>

<div id="top" ></div>

<%@ include file="/common/headerarea.jsp"%>
<%@ include file="../reportHeader.jsp"%>
<script>
    let reportTitle = "reference";
</script>




<div id="page-container" class="<%=reportSkinClass%>">

    <div id="left-side-wrap">
        <%@ include file="../reportSidebar.jsp"%>
    </div>



    <div id="content-wrap">

        <%
            heroEyebrow = "Reference Report";
            heroTitle = Utils.NVL(obj.getTitle(), Utils.NVL(obj.getCitation(), ""));
            heroTitleClass = "report-hero-title--long";
            heroSubtitle = Utils.NVL(obj.getCitation(), "");
            heroShortName = "RGD:" + obj.getRgdId();
            heroRgdId = obj.getRgdId();
            heroIcon = "fa-book";
            if( !Utils.isStringEmpty(obj.getReferenceType()) ) {
                heroChips.add("|" + obj.getReferenceType());
            }
        %>
        <%@ include file="../reportHero.jsp"%>


<%@ include file="menu.jsp"%>

<% if (view.equals("2")) { %>

<% } else if (isRefStatusNotActive) { %>
    <br><br>The reference with citation <%=obj.getCitation()%> (RGD ID: <%=obj.getRgdId()%>) has been <%=refRgdId.getObjectStatus()%>. <br><br>
    <% if(newRef!=null ) { %>
      This reference has been replaced by the reference <a href="<%=edu.mcw.rgd.reporting.Link.ref(newRef.getRgdId())%>" title="click to see the gene report"><%=newRef.getCitation()%> (RGD ID: <%=newRef.getRgdId()%>)</a>.
     <br><br>
    <%}%>
<% } else { %>



<table width="95%" border="0">
    <tr>
        <td>
            <%@ include file="info.jsp"%>


            <%
                //exclude from the  pipelines
                if ( !obj.getReferenceType().equals("DIRECT DATA TRANSFER") ) { %>

            <div class="subTitle" id="annotation">Annotation&nbsp;&nbsp;&nbsp;&nbsp;<a href="javascript:void(0);" class="associationsToggle" onclick="toggleAssociations('annotation', 'annotation');">Click to see Annotation Detail View</a></div>

            <div id="associationsCurator" style="display:block;">
                <%@ include file="../associationsCurator.jsp"%>
                <%@ include file="phenominerDetails.jsp"%>
            </div>
            <div id="associationsStandard" style="display:none;">
                <%@ include file="../associations.jsp"%>
                <%@ include file="phenominer.jsp"%>
            </div>

                <%@ include file="../objectsAnnotated.jsp"%>

                <div  class="subTitle" id="additionalInformation">Additional Information</div>

                <%@ include file="xdbs.jsp"%>
                <%@ include file="../nomen.jsp"%>
                <%@ include file="../curatorNotes.jsp"%>
            <% } %>
        </td>
        <td>&nbsp;</td>
        <td valign="top">
           <%-- <%@ include file="links.jsp" %>--%>
            <br>
<%--            <%@ include file="../idInfo.jsp" %>--%>
        </td>
    </tr>
 </table>
    </div>
</div>



<% }%>
    <%@ include file="../reportFooter.jsp"%>
    <%@ include file="/common/footerarea.jsp"%>
<%!
    private int checkAnnotInList1(Annotation annotation, List<Annotation> objListAnnot) {

        for(Annotation a : objListAnnot){
            if(a.getAnnotatedObjectRgdId().equals(annotation.getAnnotatedObjectRgdId())){
                return 1;
            }
        }
        return 0;
    }
%>

<script type="text/javascript">
    openAll();
    //alert("done expanding");
</script>
<script src="/rgdweb/js/reportPages/geneReport.js?v=23"> </script>
<script src="/rgdweb/js/reportPages/reportModernUx.js?v=10"> </script>
<script src="/rgdweb/js/reportPages/tablesorterReportCode.js?v=6"> </script>

