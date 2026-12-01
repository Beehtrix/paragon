/*
 * Copyright 2026 Isha Agrawal
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.paragon.cli.report;

import io.paragon.cli.runner.TestRunner;

import java.io.FileWriter;
import java.io.IOException;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * HTML reporter that renders test results as a self-contained, styled web page.
 * The output has no external dependencies (all CSS is inlined), so it can be
 * opened directly in any browser or published as a CI artifact.
 */
public class HtmlReporter {
    private final String outputPath;
    private String provider;
    private String model;
    private String sourceFile;

    public HtmlReporter(String outputPath) {
        this.outputPath = outputPath;
    }

    /** The path this reporter writes to. */
    public String getOutputPath() {
        return outputPath;
    }

    /** Optional metadata shown in the report header. */
    public HtmlReporter withMeta(String provider, String model) {
        this.provider = provider;
        this.model = model;
        return this;
    }

    /** Optional: the test file these results came from, shown in the header. */
    public HtmlReporter withSource(String sourceFile) {
        this.sourceFile = sourceFile;
        return this;
    }

    /**
     * Renders the results and writes them to {@link #outputPath}.
     *
     * @param result the test run results
     * @throws IOException if writing fails
     */
    public void report(TestRunner.TestRunResult result) throws IOException {
        try (FileWriter writer = new FileWriter(outputPath)) {
            writer.write(buildHtml(result));
        }
    }

    /** Builds the complete HTML document as a string. */
    String buildHtml(TestRunner.TestRunResult result) {
        int total = result.getTotalCount();
        int passed = result.getPassedCount();
        int failed = total - passed;
        int pct = total == 0 ? 0 : (int) Math.round((double) passed / total * 100);
        boolean allPassed = result.allPassed();
        String dateStr = ZonedDateTime.now()
                .format(DateTimeFormatter.ofPattern("d MMMM yyyy · h:mm a"));

        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>\n");
        html.append("<html lang=\"en\">\n<head>\n");
        html.append("<meta charset=\"UTF-8\">\n");
        html.append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n");
        html.append("<title>Paragon — Test Report</title>\n");
        html.append("<style>\n").append(css()).append("</style>\n");
        html.append("</head>\n<body>\n");

        // Hero header
        html.append("<header class=\"hero\">\n");
        html.append("  <div class=\"hero-inner\">\n");
        html.append("    <div class=\"brand\"><span class=\"logo\">&#10003;</span>Paragon</div>\n");
        html.append("    <div class=\"subtitle\">Automated quality checks for AI prompt outputs</div>\n");
        html.append("    <div class=\"meta-row\">\n");
        html.append("      <span class=\"chip\">&#128197; ").append(escapeHtml(dateStr)).append("</span>\n");
        if (provider != null && !provider.isEmpty()) {
            html.append("      <span class=\"chip\">&#129302; AI: ").append(escapeHtml(friendlyProvider(provider)));
            if (model != null && !model.isEmpty()) {
                html.append(" · ").append(escapeHtml(model));
            }
            html.append("</span>\n");
        }
        if (sourceFile != null && !sourceFile.isEmpty()) {
            html.append("      <span class=\"chip\">&#128196; Tests: ").append(escapeHtml(sourceFile)).append("</span>\n");
        }
        html.append("    </div>\n");
        html.append("  </div>\n");
        html.append("  <div class=\"hero-right\">\n");
        html.append("    <button id=\"runBtn\" class=\"run-btn\" type=\"button\">&#9654; Run tests</button>\n");
        html.append("    <div class=\"running-badge\">&#9203; Running&hellip;</div>\n");
        html.append("    <div class=\"verdict ").append(allPassed ? "ok" : "fail").append("\">")
                .append(allPassed ? "ALL TESTS PASSED" : "SOME TESTS FAILED").append("</div>\n");
        html.append("  </div>\n");
        html.append("</header>\n");

        html.append("<main>\n");

        // Summary: donut chart + stat cards
        html.append("<section class=\"summary\">\n");
        html.append(donut(pct, passed, total, allPassed));
        html.append("  <div class=\"stats\">\n");
        html.append(statCard("Total tests", total, "", "neutral"));
        html.append(statCard("Passed", passed, "", "pass"));
        html.append(statCard("Failed", failed, "", failed > 0 ? "fail" : "neutral"));
        html.append(statCard("Pass rate", pct, "%", allPassed ? "pass" : "warn"));
        html.append("  </div>\n");
        html.append("</section>\n");

        // Per-test results
        html.append("<section class=\"tests\">\n");
        html.append("  <div class=\"tests-head\">\n");
        html.append("    <h2>Test Cases</h2>\n");
        html.append("    <div class=\"legend\"><span class=\"lg pass\">&#10003; passed</span>"
                + "<span class=\"lg fail\">&#10007; failed</span></div>\n");
        html.append("  </div>\n");
        html.append("  <p class=\"section-intro\">Each card shows the prompt we sent, the AI&#39;s actual reply, "
                + "and whether the reply passed every rule.</p>\n");
        for (TestRunner.TestCaseResult caseResult : result.getTestCaseResults()) {
            html.append(testCard(caseResult));
        }
        html.append("</section>\n");

        html.append("</main>\n");

        // Footer
        html.append("<footer>\n");
        html.append("  Generated by <strong>Paragon</strong> · Regression testing for LLM prompts · ");
        html.append("<a href=\"https://github.com/agrawalisha1703-spec/paragon\">github.com/agrawalisha1703-spec/paragon</a>\n");
        html.append("</footer>\n");

        html.append(script());

        html.append("</body>\n</html>\n");
        return html.toString();
    }

    private String statCard(String label, int value, String suffix, String kind) {
        return "    <div class=\"stat " + kind + "\">\n"
                + "      <div class=\"stat-value\" data-count=\"" + value + "\" data-suffix=\"" + suffix + "\">"
                + value + suffix + "</div>\n"
                + "      <div class=\"stat-label\">" + escapeHtml(label) + "</div>\n"
                + "    </div>\n";
    }

    /** Human-friendly provider name for the report header. */
    private String friendlyProvider(String p) {
        switch (p.toLowerCase()) {
            case "mock": return "Mock (practice)";
            case "openai": return "OpenAI";
            case "anthropic": return "Anthropic";
            default: return p;
        }
    }

    /** A plain-English tip on how to fix a failing check of the given type. */
    private String suggestionFor(String type) {
        if (type == null) {
            return "Review the prompt wording so the reply meets this rule.";
        }
        switch (type.toLowerCase()) {
            case "isvalidjson":
                return "The reply was not valid JSON. Tell the AI to respond with ONLY raw JSON — no markdown, backticks or extra text.";
            case "contains":
                return "The reply is missing the required text. Make the prompt explicitly ask for it, or loosen the rule if it is not essential.";
            case "regex":
                return "The reply did not match the expected pattern. Check that the prompt requests that exact format, or adjust the pattern.";
            case "equals":
                return "Exact matching is strict for AI replies. Consider a 'contains' or 'regex' check instead, or pin the wording in the prompt.";
            case "jsonschema":
                return "The JSON did not fit the schema. Ensure the prompt names every required field and type the schema expects.";
            default:
                return "Review the prompt wording so the reply meets this rule.";
        }
    }

    /** Builds an animated SVG donut chart showing the pass percentage. */
    private String donut(int pct, int passed, int total, boolean allPassed) {
        double radius = 60;
        double circumference = 2 * Math.PI * radius;
        double dash = circumference * pct / 100.0;
        double finalOffset = circumference - dash;
        String color = allPassed ? "var(--green)" : (passed == 0 ? "var(--red)" : "var(--amber)");

        StringBuilder sb = new StringBuilder();
        sb.append("  <div class=\"donut\">\n");
        sb.append("    <svg viewBox=\"0 0 160 160\" width=\"160\" height=\"160\">\n");
        sb.append("      <circle cx=\"80\" cy=\"80\" r=\"60\" fill=\"none\" stroke=\"var(--line)\" stroke-width=\"13\"/>\n");
        sb.append("      <circle class=\"donut-ring\" cx=\"80\" cy=\"80\" r=\"60\" fill=\"none\" stroke=\"").append(color).append("\" ")
                .append("stroke-width=\"13\" stroke-linecap=\"round\" ")
                .append("stroke-dasharray=\"").append(String.format("%.2f", circumference)).append("\" ")
                .append("stroke-dashoffset=\"").append(String.format("%.2f", finalOffset)).append("\" ")
                .append("data-circ=\"").append(String.format("%.2f", circumference)).append("\" ")
                .append("data-offset=\"").append(String.format("%.2f", finalOffset)).append("\" ")
                .append("transform=\"rotate(-90 80 80)\"/>\n");
        sb.append("      <text x=\"80\" y=\"78\" text-anchor=\"middle\" font-size=\"30\" font-weight=\"800\" fill=\"var(--ink)\">")
                .append(pct).append("%</text>\n");
        sb.append("      <text x=\"80\" y=\"98\" text-anchor=\"middle\" font-size=\"11\" letter-spacing=\"0.5\" fill=\"var(--muted)\">")
                .append(passed).append(" / ").append(total).append(" passed</text>\n");
        sb.append("    </svg>\n");
        sb.append("  </div>\n");
        return sb.toString();
    }

    /**
     * Progressive-enhancement animation: reveals test cards one-by-one, draws
     * the donut and counts the stats up. The page already contains the correct
     * final state, so if this script fails the report is still fully readable.
     */
    private String script() {
        return "<script>\n"
            + "(function(){\n"
            + "  try{\n"
            + "    var cards=[].slice.call(document.querySelectorAll('.test-card'));\n"
            + "    var ring=document.querySelector('.donut-ring');\n"
            + "    var counters=[].slice.call(document.querySelectorAll('[data-count]'));\n"
            + "    var finalOffset=ring?ring.getAttribute('data-offset'):null;\n"
            + "    var circ=ring?ring.getAttribute('data-circ'):null;\n"
            + "    function countUp(el){var t=parseInt(el.getAttribute('data-count'),10)||0;var s=el.getAttribute('data-suffix')||'';var st=null;\n"
            + "      function step(ts){if(!st)st=ts;var p=Math.min((ts-st)/700,1);el.textContent=Math.round(p*t)+s;if(p<1)requestAnimationFrame(step);}requestAnimationFrame(step);}\n"
            + "    function run(){\n"
            + "      document.body.classList.add('running');\n"
            + "      cards.forEach(function(c){c.classList.remove('shown');c.classList.add('pending');});\n"
            + "      if(ring&&circ){ring.style.strokeDashoffset=circ;}\n"
            + "      counters.forEach(function(el){el.textContent='0'+(el.getAttribute('data-suffix')||'');});\n"
            + "      var i=0;\n"
            + "      function next(){\n"
            + "        if(i<cards.length){cards[i].classList.remove('pending');cards[i].classList.add('shown');i++;setTimeout(next,420);}\n"
            + "        else{document.body.classList.remove('running');if(ring&&finalOffset!=null){ring.style.strokeDashoffset=finalOffset;}counters.forEach(countUp);}\n"
            + "      }\n"
            + "      setTimeout(next,450);\n"
            + "    }\n"
            + "    var btn=document.getElementById('runBtn');if(btn)btn.addEventListener('click',run);\n"
            + "    if(document.readyState!=='loading')run();else document.addEventListener('DOMContentLoaded',run);\n"
            + "  }catch(e){\n"
            + "    document.body.classList.remove('running');\n"
            + "    [].slice.call(document.querySelectorAll('.test-card')).forEach(function(c){c.classList.add('shown');c.classList.remove('pending');});\n"
            + "  }\n"
            + "})();\n"
            + "</script>\n";
    }

    private String testCard(TestRunner.TestCaseResult caseResult) {
        boolean passed = caseResult.isPassed();
        StringBuilder sb = new StringBuilder();
        sb.append("  <article class=\"test-card ").append(passed ? "pass" : "fail").append("\">\n");
        sb.append("    <div class=\"test-head\">\n");
        sb.append("      <span class=\"test-icon\">").append(passed ? "✓" : "✗").append("</span>\n");
        sb.append("      <span class=\"test-name\">").append(escapeHtml(caseResult.getName())).append("</span>\n");
        sb.append("      <span class=\"test-count\">").append(caseResult.getPassedCount()).append(" / ")
                .append(caseResult.getTotalCount()).append(" assertions</span>\n");
        sb.append("    </div>\n");

        // The instruction sent to the AI
        if (caseResult.getPrompt() != null && !caseResult.getPrompt().isEmpty()) {
            sb.append("    <div class=\"field\"><span class=\"field-label\">What we asked</span>")
                    .append("<span class=\"field-value\">").append(escapeHtml(caseResult.getPrompt())).append("</span></div>\n");
        }

        // What the AI actually returned
        if (caseResult.getOutput() != null && !caseResult.getOutput().isEmpty()) {
            sb.append("    <div class=\"field\"><span class=\"field-label\">AI replied</span>")
                    .append("<pre class=\"output\">").append(escapeHtml(caseResult.getOutput())).append("</pre></div>\n");
        }

        if (caseResult.getError() != null) {
            sb.append("    <div class=\"assertion fail\"><span class=\"a-icon\">⚠</span>")
                    .append("<span class=\"a-type\">error</span>")
                    .append("<span class=\"a-msg\">").append(escapeHtml(caseResult.getError())).append("</span></div>\n");
            sb.append("    <div class=\"suggestion\">💡 This test could not run. Check the API key, the endpoint URL, "
                    + "the model name, and that the gateway/network is reachable.</div>\n");
        } else {
            boolean hasAiTip = caseResult.getSuggestion() != null && !caseResult.getSuggestion().isEmpty();
            sb.append("    <div class=\"rules-label\">Checks (rules the reply must pass)</div>\n");
            for (TestRunner.AssertionResult a : caseResult.getAssertionResults()) {
                sb.append("    <div class=\"assertion ").append(a.isPassed() ? "pass" : "fail").append("\">");
                sb.append("<span class=\"a-icon\">").append(a.isPassed() ? "✓" : "✗").append("</span>");
                sb.append("<span class=\"a-type\">").append(escapeHtml(a.getType())).append("</span>");
                if (a.getDescription() != null && !a.getDescription().isEmpty()) {
                    sb.append("<span class=\"a-desc\">").append(escapeHtml(a.getDescription())).append("</span>");
                }
                if (!a.isPassed() && a.getError() != null) {
                    sb.append("<span class=\"a-msg\">").append(escapeHtml(a.getError())).append("</span>");
                }
                sb.append("</div>\n");
                // Built-in tip per failed rule (only when there's no AI suggestion)
                if (!a.isPassed() && !hasAiTip) {
                    sb.append("    <div class=\"suggestion\">💡 ")
                            .append(escapeHtml(suggestionFor(a.getType()))).append("</div>\n");
                }
            }
            // One AI-generated suggestion for the whole failed test, when available
            if (hasAiTip) {
                sb.append("    <div class=\"suggestion ai\">💡 <strong>AI suggestion:</strong> ")
                        .append(escapeHtml(caseResult.getSuggestion())).append("</div>\n");
            }
        }

        sb.append("  </article>\n");
        return sb.toString();
    }

    private String css() {
        return ""
            + ":root{--navy:#1e1b4b;--navy2:#312e81;--indigo:#4f46e5;--ink:#1f2937;--muted:#6b7280;"
            + "--line:#e5e7eb;--bg:#f3f4f6;--green:#16a34a;--green-bg:#dcfce7;--red:#dc2626;--red-bg:#fee2e2;"
            + "--amber:#d97706;--amber-bg:#fef3c7;}\n"
            + "*{box-sizing:border-box;}\n"
            + "body{margin:0;font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,Helvetica,Arial,sans-serif;"
            + "background:linear-gradient(180deg,#f7f8fc 0%,#eef1f7 100%);color:var(--ink);line-height:1.5;min-height:100vh;}\n"
            + ".hero{position:relative;overflow:hidden;background:linear-gradient(135deg,var(--navy),var(--navy2));color:#fff;"
            + "padding:44px 40px;display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:16px;"
            + "box-shadow:0 8px 24px rgba(30,27,75,.25);}\n"
            + ".hero::after{content:'';position:absolute;top:-60px;right:-40px;width:260px;height:260px;border-radius:50%;"
            + "background:radial-gradient(circle,rgba(129,140,248,.35),transparent 70%);pointer-events:none;}\n"
            + ".hero-inner{display:flex;flex-direction:column;gap:6px;position:relative;z-index:1;}\n"
            + ".hero-right{display:flex;align-items:center;gap:12px;position:relative;z-index:1;}\n"
            + ".brand{font-size:42px;font-weight:800;letter-spacing:-1px;display:flex;align-items:center;gap:12px;}\n"
            + ".logo{display:inline-flex;align-items:center;justify-content:center;width:40px;height:40px;border-radius:12px;"
            + "background:rgba(255,255,255,.15);color:#fff;font-size:22px;font-weight:800;}\n"
            + ".subtitle{font-size:16px;color:#c7d2fe;}\n"
            + ".explainer{font-size:13.5px;color:#a5b4fc;max-width:620px;margin-top:2px;}\n"
            + ".meta-row{display:flex;flex-wrap:wrap;gap:8px;margin-top:10px;}\n"
            + ".chip{display:inline-block;font-size:12.5px;color:#e0e7ff;background:rgba(255,255,255,.12);"
            + "padding:5px 12px;border-radius:999px;font-weight:600;}\n"
            + ".run-btn{background:#fff;color:var(--navy);border:none;border-radius:999px;padding:11px 20px;"
            + "font-size:14px;font-weight:700;cursor:pointer;box-shadow:0 4px 12px rgba(0,0,0,.22);transition:transform .15s,background .15s;}\n"
            + ".run-btn:hover{background:#eef2ff;transform:translateY(-1px);}\n"
            + ".run-btn:active{transform:translateY(0);}\n"
            + ".verdict{padding:10px 20px;border-radius:999px;font-weight:700;font-size:14px;letter-spacing:.5px;}\n"
            + ".verdict.ok{background:var(--green-bg);color:var(--green);}\n"
            + ".verdict.fail{background:var(--red-bg);color:var(--red);}\n"
            + ".running-badge{display:none;padding:10px 20px;border-radius:999px;font-weight:700;font-size:14px;"
            + "background:#e0e7ff;color:var(--indigo);}\n"
            + "body.running .running-badge{display:inline-block;}\n"
            + "body.running .verdict{display:none;}\n"
            + "main{max-width:960px;margin:0 auto;padding:32px;}\n"
            + ".summary{display:flex;align-items:center;gap:28px;margin-bottom:32px;flex-wrap:wrap;}\n"
            + ".donut{flex:0 0 auto;background:#fff;border:1px solid var(--line);border-radius:20px;padding:14px;"
            + "box-shadow:0 6px 20px rgba(30,27,75,.08);}\n"
            + ".donut-ring{transition:stroke-dashoffset 1.1s ease;}\n"
            + ".stats{display:grid;grid-template-columns:repeat(2,1fr);gap:16px;flex:1;min-width:280px;}\n"
            + "@media(max-width:640px){.summary{justify-content:center;}.stats{grid-template-columns:repeat(2,1fr);}}\n"
            + ".stat{background:#fff;border:1px solid var(--line);border-radius:16px;padding:18px;text-align:center;"
            + "box-shadow:0 2px 10px rgba(30,27,75,.05);transition:transform .15s,box-shadow .15s;}\n"
            + ".stat:hover{transform:translateY(-2px);box-shadow:0 8px 20px rgba(30,27,75,.10);}\n"
            + ".stat-value{font-size:34px;font-weight:800;}\n"
            + ".stat-label{font-size:12px;color:var(--muted);margin-top:4px;text-transform:uppercase;letter-spacing:.5px;}\n"
            + ".stat.pass .stat-value{color:var(--green);}\n"
            + ".stat.fail .stat-value{color:var(--red);}\n"
            + ".stat.warn .stat-value{color:var(--amber);}\n"
            + ".stat.neutral .stat-value{color:var(--indigo);}\n"
            + ".tests h2{font-size:18px;margin:0 0 16px;}\n"
            + ".tests-head{display:flex;align-items:center;justify-content:space-between;gap:12px;flex-wrap:wrap;}\n"
            + ".tests-head h2{margin:0;}\n"
            + ".legend{display:flex;gap:8px;}\n"
            + ".legend .lg{font-size:12px;font-weight:700;padding:4px 10px;border-radius:999px;}\n"
            + ".legend .lg.pass{color:var(--green);background:var(--green-bg);}\n"
            + ".legend .lg.fail{color:var(--red);background:var(--red-bg);}\n"
            + ".section-intro{font-size:13.5px;color:var(--muted);margin:4px 0 18px;}\n"
            + ".test-card{background:#fff;border:1px solid var(--line);border-left-width:5px;border-radius:14px;"
            + "padding:16px 20px;margin-bottom:14px;box-shadow:0 2px 10px rgba(30,27,75,.05);}\n"
            + ".test-card.shown:hover{box-shadow:0 8px 22px rgba(30,27,75,.10);}\n"
            + ".test-card.pending{opacity:0;transform:translateY(14px);}\n"
            + ".test-card.shown{opacity:1;transform:none;transition:opacity .45s ease,transform .45s ease,box-shadow .15s ease;}\n"
            + ".test-card.pass{border-left-color:var(--green);}\n"
            + ".test-card.fail{border-left-color:var(--red);}\n"
            + ".test-head{display:flex;align-items:center;gap:10px;margin-bottom:10px;}\n"
            + ".test-icon{font-weight:800;font-size:18px;}\n"
            + ".test-card.pass .test-icon{color:var(--green);}\n"
            + ".test-card.fail .test-icon{color:var(--red);}\n"
            + ".test-name{font-weight:600;flex:1;}\n"
            + ".test-count{font-size:12px;color:var(--muted);background:var(--bg);padding:3px 10px;border-radius:999px;}\n"
            + ".field{margin:12px 0;font-size:14px;}\n"
            + ".field-label{display:block;font-size:11px;text-transform:uppercase;letter-spacing:.5px;"
            + "color:var(--muted);margin-bottom:4px;font-weight:600;}\n"
            + ".field-value{display:block;color:var(--ink);}\n"
            + ".output{display:block;margin:0;padding:10px 12px;background:#0f172a;color:#e2e8f0;border-radius:8px;"
            + "font-family:ui-monospace,SFMono-Regular,Menlo,monospace;font-size:12.5px;white-space:pre-wrap;word-break:break-word;"
            + "max-width:100%;}\n"
            + ".rules-label{font-size:11px;text-transform:uppercase;letter-spacing:.5px;color:var(--muted);margin:12px 0 2px;}\n"
            + ".assertion{display:flex;align-items:center;gap:8px;font-size:14px;padding:5px 0 5px 4px;flex-wrap:wrap;}\n"
            + ".assertion .a-icon{font-weight:700;}\n"
            + ".assertion.pass .a-icon{color:var(--green);}\n"
            + ".assertion.fail .a-icon{color:var(--red);}\n"
            + ".assertion .a-type{font-family:ui-monospace,SFMono-Regular,Menlo,monospace;font-size:13px;color:var(--indigo);"
            + "background:#eef2ff;padding:2px 8px;border-radius:6px;}\n"
            + ".assertion .a-desc{color:var(--muted);font-size:13px;}\n"
            + ".assertion .a-msg{color:var(--red);font-size:13px;}\n"
            + ".suggestion{margin:2px 0 10px 26px;font-size:13px;color:#92400e;background:#fffbeb;"
            + "border:1px solid #fde68a;border-radius:8px;padding:8px 12px;}\n"
            + ".suggestion.ai{color:#3730a3;background:#eef2ff;border-color:#c7d2fe;margin-top:10px;}\n"
            + "footer{text-align:center;padding:24px;color:var(--muted);font-size:13px;border-top:1px solid var(--line);}\n"
            + "footer a{color:var(--indigo);text-decoration:none;}\n";
    }

    /** Escapes HTML special characters to prevent markup injection from test data. */
    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
