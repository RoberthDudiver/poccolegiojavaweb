<%@ page contentType="text/html; charset=UTF-8" %>
<!doctype html><html><head><title>Login</title>
<style>
body{font-family:Arial, sans-serif;max-width:420px;margin:40px auto;padding:0 12px}
form{border:1px solid #ddd;padding:16px;border-radius:8px}
input{width:100%;padding:8px;margin:6px 0}
button{padding:8px 12px}
.small{color:#666;font-size:12px}
a{color:#0a58ca;text-decoration:none}
</style>
</head><body>
<h2>Ingreso al sistema</h2>
<% String err = request.getParameter("err"); String ok = request.getParameter("ok"); %>
<% if("credenciales".equals(err)){ %><div style="color:#b00020">Usuario o contraseña incorrectos</div><% } %>
<% if("server".equals(err)){ %><div style="color:#b00020">Error del servidor</div><% } %>
<% if("login".equals(err)){ %><div style="color:#b00020">Iniciá sesión para continuar</div><% } %>
<% if("saliste".equals(ok)){ %><div style="color:green">Sesión cerrada</div><% } %>
<% if("registrado".equals(ok)){ %><div style="color:green">Registro exitoso, ahora iniciá sesión</div><% } %>

<form method="post" action="login">
  <label>Usuario</label>
  <input name="username" required />
  <label>Contraseña</label>
  <input type="password" name="password" required />
  <button type="submit">Entrar</button>
</form>
<p class="small">¿No tenés cuenta? <a href="register">Crear cuenta</a></p>
</body></html>
