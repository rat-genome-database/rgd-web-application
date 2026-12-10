<%@ page import="edu.mcw.rgd.gviewer.GViewerBean" %>
<link rel="stylesheet" type="text/css" href="/rgdweb/css/ontology.css?v=2">
<script src="/rgdweb/js/sorttable.js?v=2"></script>
<style>
/* Sortable tables */
table.sortable thead {
    background-color:#eee;
    color:#666666;
    font-weight: bold;
    cursor: pointer;
}

/* Pin the header row inside #gviewerDiv (which scrolls vertically) so it
   stays visible while the rows below scroll past. Stickiness must be set
   on the cells because <thead>/<tr> sticky is not honored by every
   browser. The cells need an opaque background so rows scroll under them. */
table.sortable thead th {
    position: sticky;
    top: 0;
    background-color: #b0c4de;
    z-index: 5;
}

td.trm a {
    color: #0C1D2E;
    font-family: Arial, Helvetica, sans-serif;
    font-size: 12px;
    font-weight: normal;
}

/* Hovering a result row highlights the matching dot in the chromosome view */
table.sortable tbody tr[data-symbol]:hover {
    background-color: #fff3cd !important;
    cursor: default;
}
</style>

<br>
  <%
      GViewerBean bean = (GViewerBean) request.getAttribute("bean");
      String assemblyName = bean.getAssemblyName();
  %>
  <% if( assemblyName!=null && !assemblyName.isEmpty() ) { %>
  <div style="padding: 6px 10px; font-size:13px; color:#555;">
      <strong>Assembly:</strong> <%=assemblyName%>
  </div>
  <% } %>
  <table border='0' style='font-size:13px;' width='95%' class="sortable" cellpadding=3>
      <thead>
      <tr style="font-weight:bold;" class="srH1">
          <th>Type</th>
          <th>Object Symbol</th>
          <th>Chromosome</th>
          <th>Position</th>
          <%
          for( int t=0; t<bean.getTerms().length; t++ ) {
          %>
          <th>Annotated Term</th>
          <%
          }
          %>
      </tr>
      </thead>
      <tbody>
      <%
          int rowCount = 0;
          for( String[] line: bean.getLines() ) {
              //String rgdId = line[0];
              String objectType = line[1];
              String symbol = line[2];
              String link = line[3];
              String chromosome = line[4];
              String position = line[5];

              // Strip any HTML tags from the displayed symbol so that what
              // we send to gview().highlight matches the SVG annotation name
              // (which is set from the un-tagged label in the JSON feed).
              String hlSymbol = symbol == null ? "" : symbol.replaceAll("<.*?>", "");
              String hlChr = chromosome == null ? "" : chromosome;
              // Attribute values are HTML-quoted; double-quote and ampersand
              // are the only chars that need escaping inside the value.
              String hlSymbolAttr = hlSymbol.replace("&", "&amp;").replace("\"", "&quot;");
              String hlChrAttr = hlChr.replace("&", "&amp;").replace("\"", "&quot;");

              String hover = " data-chr=\"" + hlChrAttr + "\""
                  + " data-symbol=\"" + hlSymbolAttr + "\""
                  + " data-type=\"" + objectType + "\""
                  + " onmouseover=\"if(typeof gview==='function'&&gview())gview().highlight(this.getAttribute('data-chr'),this.getAttribute('data-symbol'),'#FFD700')\""
                  + " onmouseout=\"if(typeof gview==='function'&&gview())gview().lowlight(this.getAttribute('data-chr'),this.getAttribute('data-symbol'))\"";

              if( ++rowCount %2 == 0) { %>
       <tr class="oddRow"<%=hover%>>
       <% } else { %>
       <tr class="evenRow"<%=hover%>>
       <% } %>

          <td class="objtag_<%=objectType%>" style="color:white;" title="<%=objectType%>"><%=objectType.substring(0,1).toUpperCase() + objectType.substring(1)%></td>
          <td><a href="<%=link%>" target="_blank" rel="noopener"><%=symbol%></a></td>
          <%-- Chromosome and Position both sort by chromosome then start position --%>
          <% long posKey = GViewerBean.positionSortKey(chromosome, position); %>
          <td sorttable_customkey="<%=posKey%>"><%=chromosome==null?"":chromosome%></td>
          <td sorttable_customkey="<%=posKey%>"><%=position==null?"":position%></td>
          <%
            for( int termIndex=0; termIndex<bean.getTerms().length; termIndex++ ) {
          %>
          <td class="trm"><%=line[6+termIndex]==null?"-":line[6+termIndex]%></td>
          <%
              }
          %>
      </tr>
      <% } %>
      </tbody>
  </table>
