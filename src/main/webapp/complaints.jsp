<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<h2>Part C: Citizen Complaints <span class="badge text-bg-secondary fs-6">Chain of Responsibility</span></h2>
<p class="text-muted">
    A complaint enters at the first handler and is escalated until someone with enough authority resolves it.
    The form never says who should handle it.
</p>

<c:if test="${not empty flash}">
    <div class="alert alert-${flashType} alert-dismissible fade show" role="alert">
        <c:out value="${flash}"/>
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
</c:if>

<div class="row g-4 mb-4">
    <div class="col-lg-7">
        <div class="card shadow-sm h-100">
            <div class="card-header">Submit a complaint</div>
            <div class="card-body">
                <form method="post" action="${pageContext.request.contextPath}/complaints" class="row g-3">
                    <input type="hidden" name="action" value="submit">
                    <div class="col-md-6">
                        <label class="form-label">Resident name</label>
                        <input type="text" name="resident" class="form-control" required>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label">Category</label>
                        <select name="category" class="form-select">
                            <option>Noise</option><option>Waste collection</option><option>Street lighting</option>
                            <option>Water leak</option><option>Road damage</option><option>Power outage</option>
                        </select>
                    </div>
                    <div class="col-12">
                        <label class="form-label">Description</label>
                        <textarea name="description" class="form-control" rows="2" required></textarea>
                    </div>
                    <div class="col-12">
                        <label class="form-label">Severity: <strong id="sevValue">5</strong> / 10</label>
                        <input type="range" name="severity" class="form-range" min="1" max="10" value="5"
                               oninput="document.getElementById('sevValue').textContent=this.value">
                        <div class="small text-muted">1-3 routine, 4-7 serious, 8-10 critical</div>
                    </div>
                    <div class="col-12"><button class="btn btn-primary">Submit</button></div>
                </form>
            </div>
        </div>
    </div>

    <div class="col-lg-5">
        <div class="card shadow-sm mb-3">
            <div class="card-header">Escalation path (changes the chain at runtime)</div>
            <div class="card-body">
                <p class="mb-2"><code><c:out value="${chain}"/></code></p>
                <form method="post" action="${pageContext.request.contextPath}/complaints">
                    <input type="hidden" name="action" value="config">
                    <div class="form-check form-check-inline">
                        <input class="form-check-input" type="checkbox" name="local" id="h1" ${localEnabled ? 'checked' : ''}>
                        <label class="form-check-label" for="h1">Local Staff</label>
                    </div>
                    <div class="form-check form-check-inline">
                        <input class="form-check-input" type="checkbox" name="supervisor" id="h2" ${supervisorEnabled ? 'checked' : ''}>
                        <label class="form-check-label" for="h2">Supervisor</label>
                    </div>
                    <div class="form-check form-check-inline">
                        <input class="form-check-input" type="checkbox" name="manager" id="h3" ${managerEnabled ? 'checked' : ''}>
                        <label class="form-check-label" for="h3">City Manager</label>
                    </div>
                    <div class="mt-2"><button class="btn btn-sm btn-outline-primary">Apply</button></div>
                </form>
<%--                <div class="small text-muted mt-2">Untick City Manager and submit severity 9 to see an unhandled request.</div>--%>
            </div>
        </div>
        <div class="card shadow-sm">
            <div class="card-header">Statistics</div>
            <ul class="list-group list-group-flush">
                <c:forEach var="s" items="${stats}">
                    <li class="list-group-item d-flex justify-content-between">
                        <span>${s.key}</span><span class="badge text-bg-dark">${s.value}</span>
                    </li>
                </c:forEach>
            </ul>
        </div>
    </div>
</div>

<div class="card shadow-sm">
    <div class="card-header">Complaints (newest first)</div>
    <div class="table-responsive">
        <table class="table align-middle mb-0">
            <thead><tr><th>#</th><th>Resident</th><th>Category</th><th>Severity</th><th>Status</th><th>Resolved by</th><th>Escalation trail</th></tr></thead>
            <tbody>
            <c:if test="${empty complaints}">
                <tr><td colspan="7" class="text-center text-muted py-3">No complaints yet.</td></tr>
            </c:if>
            <c:forEach var="c" items="${complaints}">
                <tr>
                    <td>${c.id}</td>
                    <td><c:out value="${c.resident}"/><br><small class="text-muted">${c.submittedAt}</small></td>
                    <td><c:out value="${c.category}"/><br><small class="text-muted"><c:out value="${c.description}"/></small></td>
                    <td><span class="badge text-bg-dark">${c.severity}</span></td>
                    <td><span class="badge text-bg-${c.badge}">${c.status}</span></td>
                    <td><c:out value="${c.resolvedBy}"/></td>
                    <td>
                        <details>
                            <summary>${c.trail.size()} step(s)</summary>
                            <ol class="mb-0 ps-3 small">
                                <c:forEach var="t" items="${c.trail}">
                                    <li>
                                        <span class="badge text-bg-${t.badge}">${t.action}</span>
                                        <strong><c:out value="${t.handler}"/></strong> at ${t.time}<br>
                                        <span class="text-muted"><c:out value="${t.note}"/></span>
                                    </li>
                                </c:forEach>
                            </ol>
                        </details>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
