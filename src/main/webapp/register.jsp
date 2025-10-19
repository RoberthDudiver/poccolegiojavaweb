<%@ page contentType="text/html; charset=UTF-8" %>
<!doctype html><html><head><title>Registro</title>
<style>
body{font-family:Arial, sans-serif;max-width:420px;margin:40px auto;padding:0 12px}
form{border:1px solid #ddd;padding:16px;border-radius:8px}
input{width:100%;padding:8px;margin:6px 0}
button{padding:8px 12px}
.small{color:#666;font-size:12px}
a{color:#0a58ca;text-decoration:none}
</style>
</head><body>
<h2>Crear cuenta</h2>
<% String err = request.getParameter("err"); %>
<% if("datos".equals(err)){ %><div style="color:#b00020">Completá usuario y contraseña (mín. 4)</div><% } %>
<% if("existe".equals(err)){ %><div style="color:#b00020">Ese usuario ya existe</div><% } %>
<% if("server".equals(err)){ %><div style="color:#b00020">Error del servidor</div><% } %>

<form method="post" action="register">
  <label>Usuario</label>
  <input name="username" required />
  <label>Contraseña</label>
  <input type="password" name="password" required />
  <button type="submit">Registrarme</button>
</form>
<p class="small"><a href="login">Volver a Login</a></p>
</body></html>
