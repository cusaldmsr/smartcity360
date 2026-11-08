<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<h2>Part B: Smart Zones <span class="badge text-bg-secondary fs-6">Composite</span></h2>
<p class="text-muted">
    The same command works on a building, a street, a district or the whole city.
    Try <em>Shutdown</em> on one street, then on a district, and watch the usage and status change up the tree.
</p>

<c:if test="${not empty flash}">
    <div class="alert alert-${flashType} alert-dismissible fade show" role="alert">
        <c:out value="${flash}"/>
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
</c:if>

<div class="card shadow-sm mb-4">
    <div class="card-header">City tree</div>
    <div class="table-responsive">
        <table class="table table-sm table-hover align-middle mb-0">
            <thead>
            <tr><th>Name</th><th>Level</th><th class="text-end">Usage (kWh)</th><th>Power</th><th class="text-end">Commands</th></tr>
            </thead>
            <tbody>
            <c:forEach var="r" items="${rows}">
                <tr>
                    <td style="padding-left:${r.indent + 8}px">
                        <c:choose>
                            <c:when test="${r.leaf}">&#127970;</c:when>
                            <c:otherwise>&#128193;</c:otherwise>
                        </c:choose>
                        <c:out value="${r.name}"/> <small class="text-muted">${r.id}</small>
                    </td>
                    <td>${r.typeLabel}</td>
                    <td class="text-end">${r.usage}</td>
                    <td><span class="badge text-bg-${r.badge}">${r.status}</span></td>
                    <td class="text-end">
                        <form method="post" action="${pageContext.request.contextPath}/zones" class="d-inline">
                            <input type="hidden" name="id" value="${r.id}">
                            <button name="action" value="report"   class="btn btn-sm btn-outline-info">Report</button>
                            <button name="action" value="shutdown" class="btn btn-sm btn-outline-danger">Shutdown</button>
                            <button name="action" value="restore"  class="btn btn-sm btn-outline-success">Restore</button>
                            <c:if test="${not r.root}">
                                <button name="action" value="remove" class="btn btn-sm btn-outline-secondary"
                                        onclick="return confirm('Remove ${r.name} and everything inside it?')">Remove</button>
                            </c:if>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<div class="card shadow-sm">
    <div class="card-header">Grow the city</div>
    <div class="card-body">
        <form method="post" action="${pageContext.request.contextPath}/zones" class="row g-3">
            <input type="hidden" name="action" value="add">
            <div class="col-md-5">
                <label class="form-label">Add under</label>
                <select name="parentId" class="form-select">
                    <c:forEach var="p" items="${parents}">
                        <option value="${p.id}"><c:out value="${p.label}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-4">
                <label class="form-label">Name</label>
                <input type="text" name="name" class="form-control" required>
            </div>
            <div class="col-md-3">
                <label class="form-label">Usage kWh <small class="text-muted">(buildings only)</small></label>
                <input type="text" name="usage" class="form-control" value="100">
            </div>
            <div class="col-12"><button class="btn btn-primary">Add</button></div>
        </form>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
