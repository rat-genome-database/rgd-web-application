<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<link rel="stylesheet" href="https://pro.fontawesome.com/releases/v5.10.0/css/all.css" integrity="sha384-AYmEC3Yw5cVb3ZcuHtOA93w35dYTsvhLPVnYs9eStHfGJvOvKxVfELGroGkvsg+p" crossorigin="anonymous"/>

<style>
    .legend-color-picker {
        width: 28px;
        height: 20px;
        padding: 0;
        border: 1px solid gray;
        background: none;
        cursor: pointer;
        vertical-align: middle;
    }
</style>
<script>
    var colorBy='${colorBy}';
    $(document).ready(function(){
        // Add down arrow icon for collapse element which is open by default
        $(".collapse.show").each(function(){
            $(this).prev(".card-header").find(".fas").addClass("fa-angle-down").removeClass("fa-angle-up");
        });

        // Toggle right and down arrow icon on show hide of collapse element
        $(".collapse").on('show.bs.collapse', function(){
            $(this).prev(".card-header").find(".fas").removeClass("fa-angle-up").addClass("fa-angle-down");
        }).on('hide.bs.collapse', function(){
            $(this).prev(".card-header").find(".fas").removeClass("fa-angle-down").addClass("fa-angle-up");
        });
       var options= document.getElementById("colorBy").getElementsByTagName("option");
        $.each(options, function (i, e) {
            if(colorBy!='undefined' && colorBy==e.value){
                document.getElementById("colorBy").value=colorBy
            }
        })
    });
</script>
<div class="row card-header">
    <div class="col">

            <label class="form-inline" style="color: black" >Colored By:&nbsp;
                <select class="form-control" id= "colorBy">

                    <option value="condition">Condition</option>
                    <option value="strain">Strain</option>
                    <option value="phenotype">Phenotype</option>
                    <option value="method">Method</option>
                    <option value="sex">Sex</option>
                </select>
            </label>

    </div>

    <div class="accordion-group col">
        <div class="pl-3  accordion-heading " >
            <button class="btn btn-sm btn-light"> <a class="accordion-toggle" data-toggle="collapse" href="#collapseTwo" style="text-decoration: none">
                Legend&nbsp;<span class="float-right"><i class="fas fa-angle-down"></i></span>
            </a></button>
        </div>
        <div id="collapseTwo" class="accordion-body collapse hidden">
            <div class="pl-3  accordion-inner">

                <div style="color:black">
                    Click a color box to change the color of that series.&nbsp;
                    <button type="button" class="btn btn-light btn-sm" id="resetLegendColors">Reset colors</button>
                </div>
                <ul>
                    <c:forEach items="${legend}" var="color">
                        <li class="list-group-item">
                            <div class="row" style="text-align: center">
                                <div class="col-xs-1">
                                    <input type="color" class="legend-color-picker"
                                           title="Change the color of ${fn:escapeXml(color.key)}"
                                           data-condition="${fn:escapeXml(color.key)}"
                                           data-color="${color.value}"
                                           data-default-color="${color.value}"/>
                                </div>
                                <div class="col-xs-1 legend-swatch" data-condition="${fn:escapeXml(color.key)}" style="width: 10px;height: 10px;background-color: ${color.value};border:1px solid gray"></div>
                                <div class="col-xs-1">&nbsp;${color.key}</div>&nbsp;
                            </div>
                        </li>
                    </c:forEach>


                </ul>


            </div>
        </div>
    </div>


</div>
<script>
    // Legend colors come from the server, but near neighbours in any palette can still be
    // hard to tell apart, so each series can be recolored here. The choice is kept in
    // sessionStorage and posted back in legendJson so it survives filtering and sorting.
    (function () {
        var STORAGE_KEY = 'phenominerLegendColors';

        function toHex(color) {
            var m = /rgba?\(\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)/.exec(color || '');
            if (!m) {
                return '#808080';
            }
            var hex = '#';
            for (var i = 1; i <= 3; i++) {
                var part = parseInt(m[i], 10).toString(16);
                hex += part.length < 2 ? '0' + part : part;
            }
            return hex;
        }

        function alphaOf(color) {
            var m = /rgba\(\s*\d+\s*,\s*\d+\s*,\s*\d+\s*,\s*([0-9.]+)\s*\)/.exec(color || '');
            return m ? m[1] : '0.85';
        }

        function toRgba(hex, alpha) {
            var h = hex.replace('#', '');
            return 'rgba(' + parseInt(h.substr(0, 2), 16) + ','
                + parseInt(h.substr(2, 2), 16) + ','
                + parseInt(h.substr(4, 2), 16) + ',' + alpha + ')';
        }

        function readOverrides() {
            try {
                return JSON.parse(sessionStorage.getItem(STORAGE_KEY)) || {};
            } catch (e) {
                return {};
            }
        }

        function writeOverrides(overrides) {
            try {
                sessionStorage.setItem(STORAGE_KEY, JSON.stringify(overrides));
            } catch (e) {
                // storage unavailable (private browsing): the color still applies to this page
            }
        }

        // The server reuses legendJson to color the next result set, so keep it in sync.
        function updateLegendJson(condition, color) {
            var input = document.querySelector('input[name="legendJson"]');
            if (!input) {
                return;
            }
            var legend = {};
            try {
                legend = JSON.parse(input.value) || {};
            } catch (e) {
                legend = {};
            }
            legend[condition] = color;
            input.value = JSON.stringify(legend);
        }

        function setColor($picker, color) {
            var condition = $picker.attr('data-condition');
            $picker.attr('data-color', color);
            $picker.val(toHex(color));
            $('.legend-swatch').filter(function () {
                return this.getAttribute('data-condition') === condition;
            }).css('background-color', color);
            if (typeof applyLegendColor === 'function') {
                applyLegendColor(condition, color);
            }
            updateLegendJson(condition, color);
        }

        $(document).ready(function () {
            var overrides = readOverrides();

            $('.legend-color-picker').each(function () {
                var $picker = $(this);
                var stored = overrides[$picker.attr('data-condition')];
                setColor($picker, stored || $picker.attr('data-color'));
            });

            $('.legend-color-picker').on('change', function () {
                var $picker = $(this);
                var color = toRgba(this.value, alphaOf($picker.attr('data-color')));
                setColor($picker, color);
                var all = readOverrides();
                all[$picker.attr('data-condition')] = color;
                writeOverrides(all);
            });

            $('#resetLegendColors').on('click', function () {
                writeOverrides({});
                $('.legend-color-picker').each(function () {
                    var $picker = $(this);
                    setColor($picker, $picker.attr('data-default-color'));
                });
            });
        });
    })();
</script>
