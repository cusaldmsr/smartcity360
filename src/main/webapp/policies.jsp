<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<h2>Part E: City Policies <span class="badge text-bg-secondary fs-6">Interpreter</span></h2>
<p class="text-muted">
    City rules are written in a small language, parsed into an expression tree and evaluated against live values.
    A rule that evaluates to <strong>TRUE means a violation</strong>.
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
            <div class="card-header">Policy playground</div>
            <div class="card-body">
                <form method="post" action="${pageContext.request.contextPath}/policies" class="row g-3">
                    <div class="col-12">
                        <label class="form-label">Rule</label>
                        <textarea name="rule" class="form-control font-monospace" rows="2"><c:out value="${rule}"/></textarea>
                    </div>
                    <div class="col-12">
                        <label class="form-label">Context values <small class="text-muted">(name=value, separated by commas)</small></label>
                        <textarea name="context" class="form-control font-monospace" rows="2"><c:out value="${context}"/></textarea>
                    </div>
                    <div class="col-12">
                        <button name="action" value="evaluate" class="btn btn-primary">Evaluate this rule</button>
                        <button name="action" value="checkall" class="btn btn-outline-primary">Check all saved policies</button>
                    </div>
                </form>
            </div>
        </div>
    </div>
    <div class="col-lg-5">
        <div class="card shadow-sm h-100">
            <div class="card-header">The policy language</div>
            <div class="card-body small">
        <pre class="mb-2">rule       := orExpr
orExpr     := andExpr ( OR andExpr )*
andExpr    := notExpr ( AND notExpr )*
notExpr    := NOT notExpr | primary
primary    := ( orExpr ) | comparison
comparison := variable op value
op         := &gt;  &gt;=  &lt;  &lt;=  ==  !=
value      := number | WORD | "text"</pre>
                Precedence: <code>NOT</code>, then <code>AND</code>, then <code>OR</code>. Use brackets to override.
                Text comparison ignores case. Keywords are not case sensitive.
            </div>
        </div>
    </div>
</div>

<c:if test="${not empty eval}">
    <div class="card shadow-sm mb-4">
        <div class="card-header">Result</div>
        <div class="card-body">
            <c:if test="${not empty eval.error}">
                <div class="alert alert-danger mb-3"><c:out value="${eval.error}"/></div>
                <c:if test="${not empty eval.caret}">
          <pre class="mb-0 text-danger"><c:out value="${eval.ruleText}"/>
<c:out value="${eval.caret}"/></pre>
                </c:if>
            </c:if>
            <c:if test="${not empty eval.normalized}">
                <c:if test="${not empty eval.result}">
                    <p class="mb-3">
                        <span class="badge fs-5 text-bg-${eval.result ? 'danger' : 'success'}">${eval.result ? 'TRUE: violation' : 'FALSE: compliant'}</span>
                    </p>
                </c:if>
                <div class="row g-3">
                    <div class="col-md-6">
                        <h6>Parse tree <small class="text-muted">(Interpreter expression objects)</small></h6>
                        <pre class="bg-light border rounded p-2"><c:out value="${eval.tree}"/></pre>
                    </div>
                    <div class="col-md-6">
                        <h6>Fully bracketed form</h6>
                        <pre class="bg-light border rounded p-2" style="white-space:pre-wrap"><c:out value="${eval.normalized}"/></pre>
                        <h6>Variables used</h6>
                        <c:forEach var="v" items="${eval.variables}">
                            <span class="badge text-bg-secondary me-1"><c:out value="${v.key}"/></span>
                        </c:forEach>
                    </div>
                </div>
            </c:if>
        </div>
    </div>
</c:if>

<c:if test="${not empty checkRows}">
    <div class="card shadow-sm mb-4">
        <div class="card-header">All saved policies checked against the context</div>
        <table class="table table-sm align-middle mb-0">
            <thead><tr><th>Policy</th><th>Outcome</th><th>Detail</th></tr></thead>
            <tbody>
            <c:forEach var="r" items="${checkRows}">
                <tr>
                    <td><c:out value="${r.name}"/></td>
                    <td><span class="badge text-bg-${r.badge}">${r.status}</span></td>
                    <td><c:out value="${r.detail}"/></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</c:if>

<div class="row g-4">
    <div class="col-lg-8">
        <div class="card shadow-sm">
            <div class="card-header">Saved city policies</div>
            <div class="table-responsive">
                <table class="table table-sm align-middle mb-0">
                    <thead><tr><th>Policy</th><th>Rule</th><th class="text-end"></th></tr></thead>
                    <tbody>
                    <c:forEach var="p" items="${policies}">
                        <tr>
                            <td><strong><c:out value="${p.name}"/></strong><br><small class="text-muted"><c:out value="${p.description}"/></small></td>
                            <td><code><c:out value="${p.ruleText}"/></code></td>
                            <td class="text-end text-nowrap">
                                <c:url var="loadUrl" value="/policies"><c:param name="load" value="${p.name}"/></c:url>
                                <a href="${loadUrl}" class="btn btn-sm btn-outline-primary">Load</a>
                                <form method="post" action="${pageContext.request.contextPath}/policies" class="d-inline">
                                    <input type="hidden" name="name" value="<c:out value='${p.name}'/>">
                                    <button name="action" value="delete" class="btn btn-sm btn-outline-secondary"
                                            onclick="return confirm('Delete this policy?')">Delete</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
    <div class="col-lg-4">
        <div class="card shadow-sm">
            <div class="card-header">Add or update a policy</div>
            <div class="card-body">
                <form method="post" action="${pageContext.request.contextPath}/policies" class="row g-2">
                    <input type="hidden" name="action" value="save">
                    <div class="col-12"><input name="name" class="form-control" placeholder="Policy name" required></div>
                    <div class="col-12"><textarea name="ruleText" class="form-control font-monospace" rows="2" placeholder="e.g. noise > 60 AND zone == HOSPITAL" required></textarea></div>
                    <div class="col-12"><input name="description" class="form-control" placeholder="Description (optional)"></div>
                    <div class="col-12"><button class="btn btn-primary">Save</button></div>
                    <div class="col-12 small text-muted">The rule is parsed on save. Using an existing name replaces that policy with no restart.</div>
                </form>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
