<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.*, com.colegio.model.Estudiante" %>
<!doctype html><html><head><title>Estudiantes</title>
<style>
body{font-family:Arial, sans-serif;max-width:800px;margin:30px auto;padding:0 12px}
table{width:100%;border-collapse:collapse}
td,th{border:1px solid #ddd;padding:8px}
a.button{display:inline-block;padding:6px 10px;border:1px solid #444;border-radius:4px;text-decoration:none}
</style>
</head><body>
<jsp:include page="_header.jsp" />
<h2>Listado de Estudiantes</h2>
<% String ok = request.getParameter("ok"); if("creado".equals(ok)){ %>
<div style="color:green">Estudiante cargado</div>
<% } %>
<p><a class="button" href="<%= request.getContextPath() %>/app/estudiantes/crear">Agregar estudiante</a></p>
<table>
  <thead><tr><th>ID</th><th>Nombre</th><th>Apellido</th><th>Grado</th></tr></thead>
  <tbody>
<%
  List<Estudiante> lista = (List<Estudiante>)request.getAttribute("lista");
  if (lista != null) {
    for (Estudiante e : lista) {
%>
  <tr>
    <td><%= e.getId() %></td>
    <td><%= e.getNombre() %></td>
    <td><%= e.getApellido() %></td>
    <td><%= e.getGrado() %></td>
  </tr>
<%
    }
  }
%>
  </tbody>
</table>
</body></html>
