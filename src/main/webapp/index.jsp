<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<h2 class="mb-4">City Dashboard</h2>
<div class="row g-4">
  <div class="col-md-4">
    <div class="card h-100 shadow-sm">
      <div class="card-body">
        <h5 class="card-title">A. Energy Data Streams</h5>
        <p class="card-text">Layer encryption, authentication and compression on meter data.</p>
        <span class="badge text-bg-secondary mb-3">Decorator</span><br>
        <a href="${pageContext.request.contextPath}/energy" class="btn btn-primary">Open</a>
      </div>
    </div>
  </div>
  <div class="col-md-4">
    <div class="card h-100 shadow-sm"><div class="card-body">
      <h5 class="card-title">B. Smart Zones</h5>
      <p class="card-text">City, district, street and building hierarchy.</p>
      <span class="badge text-bg-secondary mb-3">Composite</span><br>
      <a href="${pageContext.request.contextPath}/zones" class="btn btn-primary">Open</a>
    </div></div>
  </div>
  <div class="col-md-4">
    <div class="card h-100 shadow-sm"><div class="card-body">
      <h5 class="card-title">C. Complaints</h5>
      <p class="card-text">Escalate by severity from staff to city manager.</p>
      <span class="badge text-bg-secondary mb-3">Chain of Responsibility</span><br>
      <a href="${pageContext.request.contextPath}/complaints" class="btn btn-primary">Open</a>
    </div></div>
  </div>
  <div class="col-md-4">
    <div class="card h-100 shadow-sm"><div class="card-body">
      <h5 class="card-title">D. Streetlights</h5>
      <p class="card-text">Thousands of lights with shared configuration.</p>
      <span class="badge text-bg-secondary mb-3">Flyweight</span><br>
      <a href="${pageContext.request.contextPath}/streetlights" class="btn btn-primary">Open</a>
    </div></div>
  </div>
  <div class="col-md-4">
    <div class="card h-100 shadow-sm"><div class="card-body">
      <h5 class="card-title">E. City Policies</h5>
      <p class="card-text">Evaluate rules written in a mini-language.</p>
      <span class="badge text-bg-secondary mb-3">Interpreter</span><br>
      <a href="${pageContext.request.contextPath}/policies" class="btn btn-primary">Open</a>
    </div></div>
  </div>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
