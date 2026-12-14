package edu.mcw.rgd.report;

import edu.mcw.rgd.dao.impl.GeneDAO;
import edu.mcw.rgd.dao.impl.MapDAO;
import edu.mcw.rgd.dao.impl.QTLDAO;
import edu.mcw.rgd.dao.impl.StrainDAO;
import edu.mcw.rgd.dao.impl.variants.VariantDAO;
import edu.mcw.rgd.datamodel.*;
import edu.mcw.rgd.datamodel.variants.VariantMapData;
import edu.mcw.rgd.process.Utils;
import edu.mcw.rgd.process.mapping.MapManager;
import org.springframework.web.servlet.mvc.Controller;
import org.springframework.web.servlet.ModelAndView;
import edu.mcw.rgd.web.HttpRequestFacade;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.*;

public class CNVariantsRsIdController implements Controller {
    protected VariantDAO vdao = new VariantDAO();
    public ModelAndView handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
        ArrayList error = new ArrayList();
        ArrayList warning = new ArrayList();
        ArrayList status = new ArrayList();
        String path = "/WEB-INF/jsp/report/";

        HttpRequestFacade req = new HttpRequestFacade(request);

        List<VariantMapData> objects = null;
        String geneId = request.getParameter("geneId");
        String qtlId = request.getParameter("qtlId");
        String p = request.getParameter("p");
        String rsId = request.getParameter("id");
        String locType = Utils.isStringEmpty(request.getParameter("locType"))? "":request.getParameter("locType").toLowerCase();
        // true for the two requests scoped to an object's span (?geneId= and ?qtlId=), which
        // are the paged ones; false for a lookup by rs id
        boolean fromRegion = false;
        if (!Utils.stringsAreEqual(locType, "exon") && !Utils.stringsAreEqual(locType, "intron")) {
            locType = "all";
        }
        int page = 1;
        try {
            if (!Utils.isStringEmpty(p))
                page = Integer.parseInt(p);
        }catch (Exception e){
            page = 1;
        }
        if (page<=0)
            page=1;
//        int k = 0;
        try {

            if (Utils.isStringEmpty(geneId) && Utils.isStringEmpty(rsId) && Utils.isStringEmpty(qtlId))
                error.add("No ID is given!");
            else{
                if (rsId!=null) {
                    if (!Utils.isStringEmpty(rsId) && !rsId.equals(".")) {
                        objects = vdao.getAllActiveVariantsByRsId(rsId);
                        if (!objects.isEmpty()) {
                            request.setAttribute("mapKey", objects.get(0).getMapKey());
                            request.setAttribute("species", objects.get(0).getSpeciesTypeKey());
                            request.setAttribute("totalSize", objects.size());
                            request.setAttribute("maxPage", 1);
                            request.setAttribute("p", page);
                            request.setAttribute("locType", locType);
                        }
                    } else
                        error.add("Invalid rs ID!");
                }
                else if (geneId != null){
                    if (!Utils.isStringEmpty(geneId)) {
                        fromRegion = true;
                        int rgdId = Integer.parseInt(geneId);
                        Gene g = getGene(rgdId);
                        objects = loadRegionVariants(request, error, rgdId, g.getSymbol(), g.getSpeciesTypeKey(),
                                "geneId", "gene", locType, page);
                    } else
                        error.add("No proper ID given!");
                }
                else if (qtlId != null){
                    // Same listing as a gene's, over the QTL's span on the reference assembly.
                    // The QTL report's Variants card (report/cnVariants.jsp) links here.
                    if (!Utils.isStringEmpty(qtlId)) {
                        fromRegion = true;
                        int rgdId = Integer.parseInt(qtlId);
                        QTL q = getQtl(rgdId);
                        objects = loadRegionVariants(request, error, rgdId, q.getSymbol(), q.getSpeciesTypeKey(),
                                "qtlId", "qtl", locType, page);
                    } else
                        error.add("No proper ID given!");
                }

            }

            if (objects == null) {
                error.add("Invalid ID!");
            } else if (objects.isEmpty() && !fromRegion) {
                error.add("No variants with given ID!");
            }
        }
        catch( Exception e ) {
//            System.out.println(e);
            error.add(e.getMessage());
        }
// show distinct rgd ids, rs715 an example to go right to page

//        if (k>1){
//            error.add("Too many IDs given! Reduce down to 1 ID!");
//        }
//        ArrayList<VariantMapData> newList = new ArrayList<>();
//        Set<VariantMapData> set = new HashSet<>(objects);
//        newList.addAll(set);
        HashMap<Long, Boolean> duplicateRgdId = new HashMap<>();
        List<VariantMapData> objectsNonDupe = new ArrayList<>();
        if (objects != null) {
            for (VariantMapData obj : objects) {
                if (duplicateRgdId.get(obj.getId()) == null) {
                    duplicateRgdId.put(obj.getId(), true);
                    objectsNonDupe.add(obj);
                }
            }
        }

        // Newest assembly first, which is the order every other position table on the site is in:
        // the gene report gets it from MapDataFormatter.buildTableVar, which sorts on the rank the
        // database gives each assembly. The rsId page builds its own table in rsIds/info.jsp
        // straight off this list, and getAllActiveVariantsByRsId returns whatever order the query
        // happened to produce - rs105259040 came out mRatBN7.2, Rnor_6.0, GRCr8, newest last.
        //
        // Safe for the other branches above: both the gene- and qtl-scoped queries are for one
        // activeMapKey, so every row there carries the same rank, and Collections.sort is stable -
        // equal ranks keep the position order the query returned them in.
        final MapManager mapManager = MapManager.getInstance();
        Collections.sort(objectsNonDupe, new Comparator<VariantMapData>() {
            @Override
            public int compare(VariantMapData o1, VariantMapData o2) {
                return assemblyRank(mapManager, o1) - assemblyRank(mapManager, o2);
            }
        });

        // A region request already has its total from the count query in loadRegionVariants.
        // It is only replaced by the de-duplicated row count when everything fits in one batch;
        // this used to test "fewer than 1000 rows", which is also true of the last batch of a
        // long list and reset the total to the size of that batch.
        Object maxPageAttr = request.getAttribute("maxPage");
        boolean singleBatch = !(maxPageAttr instanceof Integer) || (Integer) maxPageAttr <= 1;
        if (!fromRegion || singleBatch)
            request.setAttribute("totalSize", objectsNonDupe.size());
        request.setAttribute("reportObjects", objectsNonDupe);
        request.setAttribute("requestFacade", req);

        request.setAttribute("error", error);
        request.setAttribute("status", status);
        request.setAttribute("warn", warning);


        if (error.size() > 0) {
            return new ModelAndView("/WEB-INF/jsp/search/searchByPosition.jsp");
        } else if (objectsNonDupe.size()==1){
            request.setAttribute("reportObject", objectsNonDupe.get(0));
            return new ModelAndView("/WEB-INF/jsp/report/cnVariants/main.jsp");
        } else{
            return new ModelAndView("/WEB-INF/jsp/report/rsIds/main.jsp");
        }
    }

    /** An assembly's display rank, 0 when the map key is not one MapManager knows - the same
     *  fallback MapDataFormatter.buildTableVar uses, so an unknown assembly sorts the same way
     *  in both tables. Map is fully qualified because this file imports both
     *  edu.mcw.rgd.datamodel.* and java.util.*, which makes a bare "Map" ambiguous. */
    private static int assemblyRank(MapManager mm, VariantMapData v) {
        edu.mcw.rgd.datamodel.Map map = mm.getMap(v.getMapKey());
        return map == null ? 0 : map.getRank();
    }

    /**
     * One 1000-row batch of the active variants inside an object's span on its species'
     * reference assembly, plus the request attributes rsIds/main.jsp and rsIds/info.jsp read.
     * Serves both ?geneId= and ?qtlId=: the queries are by position only, so nothing in them
     * is specific to genes.
     *
     * @param pageId the request parameter the list is scoped by ("geneId" or "qtlId"); the page
     *               uses it to build its paging and filter links
     * @param scope  "gene" or "qtl", for the page's labels
     * @return the batch, or null (with a message added to error) when the object has no
     *         position on the assembly
     */
    private List<VariantMapData> loadRegionVariants(HttpServletRequest request, List error, int rgdId, String symbol,
            int speciesTypeKey, String pageId, String scope, String locType, int page) throws Exception {

        int activeMapKey = MapManager.getInstance().getReferenceAssembly(speciesTypeKey).getKey();
        if (speciesTypeKey == 3) {
            activeMapKey = 380;
        }

        MapData mapData = getMapData(rgdId, activeMapKey);
        if (mapData == null) {
            error.add("We have no variants in given assembly for " + symbol + "!");
            return null;
        }
        String chr = mapData.getChromosome();
        int start = mapData.getStartPos();
        int stop = mapData.getStopPos();

        // "Exon" / "Intron" are the names VariantDAO's transcript-location queries take
        String locName = locType.equals("exon") ? "Exon" : locType.equals("intron") ? "Intron" : null;

        int size = locName != null
                ? vdao.getVariantsWithTranscriptLocationNameCount(activeMapKey, chr, start, stop, locName)
                : vdao.getVariantsCountWithGeneLocation(activeMapKey, chr, start, stop);
        int maxPage = size / 1000;
        if (size % 1000 != 0)
            maxPage++;
        if (page > maxPage)
            page = maxPage;
        // an empty result has maxPage 0, which would otherwise put the offset at -1000
        if (page < 1)
            page = 1;
        int offset = (page - 1) * 1000;

        List<VariantMapData> objects = locName != null
                ? vdao.getActiveVariantsWithTranscriptLocationNameLimited(activeMapKey, chr, start, stop, locName, offset)
                : vdao.getActiveVariantsWithGeneLocationLimited(activeMapKey, chr, start, stop, offset);

        request.setAttribute("p", page);
        request.setAttribute("maxPage", maxPage);
        request.setAttribute("pageId", pageId);
        request.setAttribute("scope", scope);
        request.setAttribute("symbol", symbol);
        request.setAttribute("rgdId", rgdId);
        request.setAttribute("start", start);
        request.setAttribute("stop", stop);
        request.setAttribute("chr", chr);
        request.setAttribute("locType", locType);
        request.setAttribute("totalSize", size);
        request.setAttribute("mapKey", activeMapKey);
        request.setAttribute("species", speciesTypeKey);
        return objects;
    }

    public Gene getGene(int rgdId) throws Exception{
        GeneDAO gdao = new GeneDAO();
        return gdao.getGene(rgdId);
    }
    public QTL getQtl(int rgdId) throws Exception{
        QTLDAO qdao = new QTLDAO();
        return qdao.getQTL(rgdId);
    }
    public Strain getStrain(int rgdId) throws Exception{
        StrainDAO sdao = new StrainDAO();
        return sdao.getStrain(rgdId);
    }
    public MapData getMapData(int rgdId, int mapKey) throws Exception{
        MapDAO mapDAO = new MapDAO();
        List<MapData> mapData = mapDAO.getMapData(rgdId);
        for (MapData m : mapData){
            if (m.getMapKey()==mapKey) {
                return m;
            }
        }
        return null;
    }

}
