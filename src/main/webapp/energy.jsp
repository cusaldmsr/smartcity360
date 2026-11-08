<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<h2>Part A: Energy Meter Streams <span class="badge text-bg-secondary fs-6">Decorator</span></h2>
<p class="text-muted">Tick the layers to wrap around the core stream. The core class is never changed.</p>

<div class="card shadow-sm mb-4">
  <div class="card-body">
    <form method="post" action="${pageContext.request.contextPath}/energy" class="row g-3">
      <div class="col-md-4">
        <label class="form-label">Meter ID</label>
        <input type="text" name="meterId" class="form-control" value="<c:out value='${empty meterId ? "MTR-001" : meterId}'/>">
      </div>
      <div class="col-md-4">
        <label class="form-label">Reading (kWh)</label>
        <input type="text" name="reading" class="form-control" value="<c:out value='${empty reading ? "1523.75" : reading}'/>">
      </div>
      <div class="col-12">
        <div class="form-check form-check-inline">
          <input class="form-check-input" type="checkbox" name="compress" id="c1" ${compress ? 'checked' : ''}>
          <label class="form-check-label" for="c1">Compression</label>
        </div>
        <div class="form-check form-check-inline">
          <input class="form-check-input" type="checkbox" name="encrypt" id="c2" ${encrypt ? 'checked' : ''}>
          <label class="form-check-label" for="c2">Encryption</label>
        </div>
        <div class="form-check form-check-inline">
          <input class="form-check-input" type="checkbox" name="authenticate" id="c3" ${authenticate ? 'checked' : ''}>
          <label class="form-check-label" for="c3">Authentication</label>
        </div>
      </div>
      <div class="col-12">
        <button type="submit" class="btn btn-primary">Process stream</button>
      </div>
    </form>
  </div>
</div>

<c:if test="${not empty result}">
  <div class="card shadow-sm">
    <div class="card-header">Decorator chain: <code><c:out value="${result.chain}"/></code></div>
    <div class="table-responsive">
      <table class="table table-sm mb-0 align-middle">
        <thead><tr><th>#</th><th>Layer</th><th>Output after this layer</th><th>Length</th></tr></thead>
        <tbody>
          <c:forEach var="s" items="${result.steps}" varStatus="st">
            <tr>
              <td>${st.index}</td>
              <td><c:out value="${s.layer}"/></td>
              <td style="word-break:break-all"><code><c:out value="${s.output}"/></code></td>
              <td>${s.length}</td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </div>
  </div>
  <p class="small text-muted mt-2">
    Short readings may get longer after compression because of GZIP and Base64 overhead. Compression pays off on larger payloads.
  </p>
</c:if>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
