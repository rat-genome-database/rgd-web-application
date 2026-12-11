<%@ page import="edu.mcw.rgd.reporting.SearchReportStrategy" %>
<%@ page import="edu.mcw.rgd.datamodel.QTL" %>
<%--
  Created by IntelliJ IDEA.
  User: jdepons
  Date: May 30, 2008
  Time: 4:19:11 PM
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%@ include file="../dao.jsp"%>

<% boolean includeMapping = true; %>

<%
    QTL obj = (QTL) request.getAttribute("reportObject");
//    System.out.println(obj.getRgdId());
    String objectType="qtl";
    String displayName=obj.getSymbol();

    String title = "QTLs";
    String pageTitle = obj.getSymbol() + " QTL Report (" + SpeciesType.getTaxonomicName(obj.getSpeciesTypeKey()) + ") - Rat Genome Database";
    String headContent = "";
    String pageDescription = "RGD report page for " + obj.getName();


    edu.mcw.rgd.datamodel.Map refMap = mapDAO.getPrimaryRefAssembly(obj.getSpeciesTypeKey());
    List<MapData> mapDataList = new ArrayList<>();
    try {
        mapDataList = mapDAO.getMapData(obj.getRgdId(), refMap.getKey());
    }
    catch (Exception e){
//        System.out.println(e);
    }
    MapData md = null;
    if (mapDataList.size() > 0) {
        md = mapDataList.get(0);
    }
    boolean isGwas = obj.getSymbol().startsWith("GWAS");
    String rsId = obj.getPeakRsId();
%>

<div id="top" ></div>

<%@ include file="/common/headerarea.jsp"%>
<%@ include file="../reportHeader.jsp"%>

<script type="application/ld+json">
{
"@context": "http://schema.org",
"@type": "Dataset",
"name": "<%=obj.getSymbol()%>",
"description": "QTL Report",
"url": "https://rgd.mcw.edu/rgdweb/report/qtl/main.html?id=<%=obj.getRgdId()%>",
"keywords": "Rat Gene RGD Genome",
"includedInDataCatalog": "https://rgd.mcw.edu",
"creator": {
"@type": "Organization",
"name": "Rat Genome Database"
},
"version": "1",
"license": "Creative Commons CC BY 4.0"
}
</script>

<script>
    let reportTitle = "qtl";
</script>

<div id="page-container" class="<%=reportSkinClass%>">

    <div id="left-side-wrap">
        <div id="species-image">
            <img border="0" src="/rgdweb/common/images/species/<%=SpeciesType.getImageUrl(obj.getSpeciesTypeKey())%>"/>
        </div>

        <%@ include file="../reportSidebar.jsp"%>
    </div>


    <div id="content-wrap">

        <%
            heroEyebrow = "QTL Report";
            heroTitle = obj.getSymbol();
            heroSubtitle = Utils.NVL(obj.getName(), "");
            heroSpeciesKey = obj.getSpeciesTypeKey();
            heroRgdId = obj.getRgdId();
            if( md!=null && md.getChromosome()!=null ) {
                heroChips.add("fa-map-marker|chr" + md.getChromosome() + ":" + md.getStartPos() + "-" + md.getStopPos()
                        + "|" + refMap.getName());
            }
            if( obj.getLod()!=null ) {
                heroChips.add("|LOD " + obj.getLod());
            }
            if( !Utils.isStringEmpty(obj.getPeakRsId()) ) {
                heroChips.add("|peak " + obj.getPeakRsId());
            }
            // the registration call to action used to float on its own line above the tab strip
            heroExtraActions = "<a class=\"rgd-action\" href=\"/tools/qtls/qtlRegistrationIndex.cgi\">"
                    + "<i class=\"fa fa-plus-circle\"></i>QTL Registration</a>";
        %>
        <%@ include file="../reportHero.jsp"%>

<%@ include file="menu.jsp"%>
<%  RgdId rgdId = managementDAO.getRgdId2(obj.getRgdId());
    if (view.equals("3")) { %>

<% } else if (!rgdId.getObjectStatus().equals("ACTIVE") && !rgdId.getObjectStatus().equals("PRIVATE")) {
    int newRgdId = managementDAO.getActiveRgdIdFromHistory(rgdId.getRgdId());
    QTL newQTL = null;
    try{
        newQTL = qtlDAO.getQTL(newRgdId);
    }
    catch (Exception ignore){}
%>
    <br><br>This object has been <%=rgdId.getObjectStatus()%> <br><br>
        <%if (newQTL != null){%>
        This QTL has been replaced by the QTL <a href="<%=edu.mcw.rgd.reporting.Link.qtl(newQTL.getRgdId())%>" title="click to see the QTL report"><b><%=newQTL.getName()%></b> (RGD:<%=newQTL.getRgdId()%>)</a>.
        <% } %>
<% } else {%>





<table width="95%" border="0">
    <tr>
        <td>

            <%@ include file="info.jsp"%>

            <%-- Candidate Gene Status stands on its own: it is the genes this QTL implicates, not
                 an annotation of it. It used to be included after the Annotation heading, which
                 put its section - and its sidebar entry, since the sidebar is built in DOM order -
                 inside Annotation. --%>
            <%@ include file="candidateGenes.jsp"%>

            <div  class="subTitle" id="annotation">Annotation&nbsp;&nbsp;&nbsp;&nbsp;<a href="javascript:void(0);" class="associationsToggle" onclick="toggleAssociations('annotation', 'annotation')">Click to see Annotation Detail View</a></div>

            <div id="associationsCurator" style="display:none;">
                <%@ include file="../associationsCurator.jsp"%>
            </div>
            <div id="associationsStandard" style="display:block;">
                <%@ include file="../associations.jsp"%>
            </div>


            <div class ="subTitle" id="references">References</div>
            <%@ include file="../references.jsp"%>
            <%@ include file="../pubMedReferences.jsp"%>
            <%@ include file="relatedQtls.jsp"%>


            <div class="subTitle" id="region">Region</div>

<%
    SearchBean sb = new SearchBean();
    sb.setTerm(obj.getSymbol() + "[qtl]");
    sb.setSpeciesType(obj.getSpeciesTypeKey());

%>
            <%@ include file="../genesInRegion.jsp"%>
            <%-- "Markers in Region" (../markersInRegion.jsp) used to be included here. It is
                 replaced by the same Variants card the gene report has: a count of the variants
                 inside the QTL's span on the reference assembly, linking to the variant list
                 scoped by ?qtlId=. --%>
            <%@ include file="../cnVariants.jsp"%>
            <%@ include file="markers.jsp"%>
            <%@ include file="../qtlsInRegion.jsp"%>
            <%@ include file="../relatedStrains.jsp"%>


            <div class="subTitle" id="additionalInformation" >Additional Information</div>
            <%@ include file="gwasQtlInfo.jsp"%>
            <%@ include file="../xdbs.jsp"%>
            <%@ include file="../nomen.jsp"%>
            <%@ include file="../curatorNotes.jsp"%>

        </td>
        <td>&nbsp;</td>
        <td align="right" valign="top">
<%--            <%@ include file="links.jsp" %>--%>
            <br>
<%--            <%@ include file="../idInfo.jsp" %>--%>
        </td>
    </tr>
 </table>
    </div>
</div>
<% } %>
    <%@ include file="../reportFooter.jsp"%>
    <%@ include file="/common/footerarea.jsp"%>
<script src="/rgdweb/js/reportPages/geneReport.js?v=23"> </script>
<script src="/rgdweb/js/reportPages/reportModernUx.js?v=10"> </script>
<script src="/rgdweb/js/reportPages/tablesorterReportCode.js?v=6"> </script>
