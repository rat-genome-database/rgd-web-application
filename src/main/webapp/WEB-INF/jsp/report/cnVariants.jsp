<%@ include file="sectionHeader.jsp"%>
<link rel="stylesheet" href="/rgdweb/js/javascriptPopUpWindow/GAdhtmlwindow.css" type="text/css" />
<script type="text/javascript" src="/rgdweb/js/javascriptPopUpWindow/dhtmlwindow.js">
</script>
<%
    edu.mcw.rgd.dao.impl.variants.VariantDAO vdao = new edu.mcw.rgd.dao.impl.variants.VariantDAO();
    // Shared by the gene and QTL reports. Both types are written out in full: the QTL report
    // does not import MapManager, and a bare "Map" is ambiguous on any page that has both
    // edu.mcw.rgd.datamodel.* and java.util.* in scope.
    final edu.mcw.rgd.process.mapping.MapManager mm = edu.mcw.rgd.process.mapping.MapManager.getInstance();
    edu.mcw.rgd.datamodel.Map activeMap = mm.getReferenceAssembly(obj.getSpeciesTypeKey());
    // The list page is scoped by ?geneId= or ?qtlId= (see CNVariantsRsIdController); objectType
    // is the string each report's main.jsp declares for itself.
    boolean cnVariantsForQtl = "qtl".equals(objectType);
    String cnVariantsIdParam = cnVariantsForQtl ? "qtlId" : "geneId";
    MapData map = null;
    List<MapData> mapData = mapDAO.getMapData(obj.getRgdId());
    for (MapData m : mapData){
        if (m.getMapKey()==activeMap.getKey()) {
            map = m;
        }
    }
    int totalVars = 0;
    try {
        int mapKey = activeMap.getKey();
        if (obj.getSpeciesTypeKey()==3)
            mapKey=372;
        totalVars = vdao.getVariantsCountWithGeneLocation(mapKey, map.getChromosome(), map.getStartPos(), map.getStopPos());
    }catch (Exception e){
//        System.out.println(e);
    }
%>
<% if (totalVars>0){%>
<link rel='stylesheet' type='text/css' href='/rgdweb/css/treport.css'>
<div class="reportTable light-table-border" id="cnVariantsWrapper">
    <div class="sectionHeading" id="cnVariants">Variants</div>
    <br>
    <table>
        <tr>
            <td><div class="headerCard" style="width: 200px;text-align: center;">
                <div class="headerCardOverlay" onclick="location.href='/rgdweb/report/rsId/main.html?<%=cnVariantsIdParam%>=<%=obj.getRgdId()%>'">.</div>
                <div class="headerCardTitle">Variants in <%=obj.getSymbol()%><br><span class="headerSubTitle"><%=totalVars%> total Variants</span></div>
                <span style="text-align: center"><img class="headerCardImage" src="/rgdweb/common/images/variantPage.png" height="175" width="270" border="0" /></span>
            </div></td>
            <%--        <td><b><a style="font-size: 20px;" href="/rgdweb/report/rsIds/main.html?geneId=<%=rgdId.getRgdId()%>">View <%=totalVars%> variants for <%=obj.getSymbol()%></a></b></td>--%>
            <%--        <td><a  href="/rgdweb/report/rsIds/main.html?geneId=<%=rgdId.getRgdId()%>" ><input type="image" style="cursor: pointer;"  src="/rgdweb/common/images/variantPage.png"></a></td> &lt;%&ndash; title="View variants in Variant Visualizer" href="/rgdweb/front/select.html?start=&stop=&chr=&geneStart=&geneStop=&geneList=<%=obj.getSymbol()%>&mapKey=<%=activeMap.getKey()%>" &ndash;%&gt;--%>
        </tr>
    </table>
</div>
<%-- This second closing div has no opening tag in this file. It is left as it is for the gene
     report, so that page's markup stays exactly what production serves today; the QTL report
     does not get it, since there it would close #content-wrap ahead of the sections that
     follow this one. --%>
<% if (!cnVariantsForQtl) { %>
</div>
<% } %>
<% } %>
<style>
    .headerCardTitle {
        text-align:left;
        position:absolute;
        top:0; left:0;
        margin:0px;
        padding:5px;
        order-radius:10px;
        opacity:1;
        font-weight: bold;
        background-color:#eff3fc;
        color: #24609c;
        font-size: 16px;
        order-right:1px solid black;
        order:1px solid black;
        z-index:20;
    }
    .headerSubTitle {
        font-size:12px;
    }
    .headerCardOverlay {
        position:absolute;
        background-color:#2865a3;
        minWidth:263px;
        width:293px;
        height:195px;
        z-index:30;
        opacity:0;
    }
    .headerCardOverlay:hover {
        opacity:.5;
        cursor:pointer;
    }
    .headerCardImage {
        margin:10px;
        border:1px solid black;
        z-index:15;
    }
    .headerCard {
        position:relative;
        width:295px;
        min-width:295px;
        border: 1px solid black;
        border: 1px solid rgba(0,0,0,.125);
        margin:5px;
    }
</style>

<%@ include file="sectionFooter.jsp"%>