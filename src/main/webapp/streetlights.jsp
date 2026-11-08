<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<h2>Part D: Smart Streetlights <span class="badge text-bg-secondary fs-6">Flyweight</span></h2>
<p class="text-muted">
    Thousands of lights share the same model, wattage and schedule. Generate a fleet and compare the memory used
    with Flyweight against a version where every light keeps its own copy.
</p>

<c:if test="${not empty flash}">
    <div class="alert alert-${flashType} alert-dismissible fade show" role="alert">
        <c:out value="${flash}"/>
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
</c:if>

<div class="card shadow-sm mb-4">
    <div class="card-header">Generate fleet</div>
    <div class="card-body">
        <form method="post" action="${pageContext.request.contextPath}/streetlights" class="row g-3 align-items-end">
            <input type="hidden" name="action" value="generate">
            <div class="col-md-3">
                <label class="form-label">Number of lights (1 - ${maxLights})</label>
                <input type="number" id="count" name="count" class="form-control" min="1" max="${maxLights}" value="10000">
            </div>
            <div class="col-md-5">
                <div class="btn-group" role="group">
                    <button type="button" class="btn btn-outline-secondary" onclick="count.value=1000">1k</button>
                    <button type="button" class="btn btn-outline-secondary" onclick="count.value=10000">10k</button>
                    <button type="button" class="btn btn-outline-secondary" onclick="count.value=50000">50k</button>
                    <button type="button" class="btn btn-outline-secondary" onclick="count.value=100000">100k</button>
                </div>
            </div>
            <div class="col-md-2">
                <div class="form-check">
                    <input class="form-check-input" type="checkbox" name="compare" id="cmp1" checked>
                    <label class="form-check-label" for="cmp1">Compare without Flyweight</label>
                </div>
            </div>
            <div class="col-md-2 text-end"><button class="btn btn-primary">Generate</button></div>
        </form>
    </div>
</div>

<c:if test="${not empty cmp}">
    <div class="row g-3 mb-4">
        <div class="col-md-3"><div class="card shadow-sm text-center"><div class="card-body">
            <div class="display-6">${cmp.lights}</div><div class="text-muted">StreetLight objects</div></div></div></div>
        <div class="col-md-3"><div class="card shadow-sm text-center"><div class="card-body">
            <div class="display-6">${cmp.types}</div><div class="text-muted">shared type objects</div></div></div></div>
        <div class="col-md-3"><div class="card shadow-sm text-center"><div class="card-body">
            <div class="display-6">${cmp.hitRatio}%</div><div class="text-muted">factory cache hits (${cmp.hits} / ${cmp.lookups})</div></div></div></div>
        <div class="col-md-3"><div class="card shadow-sm text-center"><div class="card-body">
            <div class="display-6">${cmp.savingPct}<small>%</small></div><div class="text-muted">memory saved</div></div></div></div>
    </div>

    <div class="card shadow-sm mb-4">
        <div class="card-header">Memory and time comparison</div>
        <div class="card-body">
            <p class="mb-1"><strong>With Flyweight</strong>: ${cmp.flyMb} MB (about ${cmp.flyBytesPerLight} bytes per light), created in ${cmp.flyMs} ms</p>
            <div class="progress mb-3" style="height:22px">
                <div class="progress-bar bg-success" style="width:${cmp.flyBar}%">${cmp.flyMb} MB</div>
            </div>
            <c:choose>
                <c:when test="${cmp.naiveSkipped}">
                    <p class="text-muted mb-0">Baseline was skipped (not requested or not enough heap). Tick the compare box or try fewer lights.</p>
                </c:when>
                <c:otherwise>
                    <p class="mb-1"><strong>Without Flyweight</strong>: ${cmp.naiveMb} MB (about ${cmp.naiveBytesPerLight} bytes per light), created in ${cmp.naiveMs} ms</p>
                    <div class="progress" style="height:22px">
                        <div class="progress-bar bg-danger" style="width:100%">${cmp.naiveMb} MB</div>
                    </div>
                </c:otherwise>
            </c:choose>
            <p class="small text-muted mt-3 mb-0">
                Measured with <code>Runtime.totalMemory() - freeMemory()</code> after <code>System.gc()</code>. The values are
                approximate and vary a little between runs, so run it a few times and use typical figures in your report.
            </p>
        </div>
    </div>
</c:if>

<c:if test="${fleetSize > 0}">
    <div class="row g-4">
        <div class="col-lg-6">
            <div class="card shadow-sm h-100">
                <div class="card-header">Shared flyweights (intrinsic state)</div>
                <div class="table-responsive">
                    <table class="table table-sm mb-0">
                        <thead><tr><th>Model</th><th>Watts</th><th>Bulb</th><th>Schedule</th><th class="text-end">Lights sharing it</th></tr></thead>
                        <tbody>
                        <c:forEach var="t" items="${types}">
                            <tr><td>${t.model}</td><td>${t.wattage}</td><td>${t.bulbType}</td><td>${t.schedule}</td><td class="text-end">${t.count}</td></tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
        <div class="col-lg-6">
            <div class="card shadow-sm h-100">
                <div class="card-header d-flex justify-content-between align-items-center">
                    <span>First 10 lights (extrinsic state)</span>
                    <form method="post" action="${pageContext.request.contextPath}/streetlights" class="d-inline">
                        <span class="badge text-bg-dark me-2">${lit} / ${fleetSize} lit</span>
                        <button name="action" value="allOn"  class="btn btn-sm btn-outline-success">All ON</button>
                        <button name="action" value="allOff" class="btn btn-sm btn-outline-secondary">All OFF</button>
                    </form>
                </div>
                <div class="table-responsive">
                    <table class="table table-sm mb-0">
                        <thead><tr><th>ID</th><th>Latitude</th><th>Longitude</th><th>State</th><th>Type</th></tr></thead>
                        <tbody>
                        <c:forEach var="l" items="${sample}">
                            <tr>
                                <td>${l.id}</td>
                                <td>${l.latitude}</td>
                                <td>${l.longitude}</td>
                                <td><span class="badge text-bg-${l.on ? 'success' : 'secondary'}">${l.on ? 'ON' : 'OFF'}</span></td>
                                <td>${l.type.model}</td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</c:if>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
