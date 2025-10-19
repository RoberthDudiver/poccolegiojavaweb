<%@ page contentType="text/html; charset=UTF-8" %>
<!doctype html><html><head><title>Nuevo Estudiante</title>
<style>
body{font-family:Arial, sans-serif;max-width:600px;margin:30px auto;padding:0 12px}
form{border:1px solid #ddd;padding:16px;border-radius:8px}
input{width:100%;padding:8px;margin:6px 0}
button{padding:8px 12px}
</style>
</head><body>
<jsp:include page="_header.jsp" />
<h2>Nuevo Estudiante</h2>
<% String err = request.getParameter("err"); if("datos".equals(err)){ %>
<div style="color:#b00020">Completá todos los campos</div><% } %>
<% if("server".equals(err)){ %><div style="color:#b00020">Error al guardar</div><% } %>
<form method="post" action="<%= request.getContextPath() %>/app/estudiantes">
  <label>Nombre</label>
  <input name="nombre" required />
  <label>Apellido</label>
  <input name="apellido" required />
  <label>Grado</label>
  <input name="grado" required />
  <button type="submit">Guardar</button>
</form>
</body></html>
