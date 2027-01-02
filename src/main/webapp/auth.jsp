<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
String customerName = (String) session.getAttribute("customerName");
String error = (String) request.getAttribute("error");
String mode = request.getParameter("mode");
boolean registerMode = "register".equals(mode);
%>
<!doctype html>
<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Account | RebelX Shop</title>
<link href="https://fonts.googleapis.com/css2?family=DM+Sans:wght@400;500;600;700;800&family=Manrope:wght@600;700;800&display=swap" rel="stylesheet">
<style>
*{box-sizing:border-box}body{margin:0;min-height:100vh;display:grid;place-items:center;padding:24px;background:#f7f6f2;color:#171a20;font-family:"DM Sans",sans-serif}.panel{width:min(440px,100%);background:#fff;border:1px solid #e9e7e1;border-radius:24px;padding:34px;box-shadow:0 18px 55px #171a2012}.brand{font:800 25px Manrope,sans-serif;text-align:center;margin-bottom:8px}.brand span{color:#d65b43}.muted{text-align:center;color:#777d87;font-size:13px;margin:0 0 25px}h1{font:800 25px Manrope;margin:0 0 18px;text-align:center}.field{display:block;margin:14px 0}.field span{display:block;font-size:12px;font-weight:700;margin-bottom:7px}.field input{width:100%;border:1px solid #dededb;border-radius:11px;padding:13px;font:inherit;outline:none}.field input:focus{border-color:#d65b43;box-shadow:0 0 0 3px #d65b4320}.submit{width:100%;border:0;border-radius:25px;background:#d65b43;color:white;padding:14px;font-weight:800;margin-top:10px;cursor:pointer}.error{background:#fff0ed;color:#a83220;border-radius:10px;padding:11px;font-size:12px;margin-bottom:14px}.switch{text-align:center;font-size:13px;margin:20px 0 0;color:#777d87}.switch a,.back{color:#c34d37;font-weight:800;text-decoration:none}.back{display:block;text-align:center;margin-top:20px;font-size:13px}
</style></head><body><main class="panel">
<div class="brand">RebelX<span> Shop.</span></div>
<p class="muted">Your everyday finds, all in one place.</p>
<% if (customerName != null) { %>
<h1>Welcome, <%= customerName.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;") %></h1>
<form method="post" action="<%=request.getContextPath()%>/auth"><input type="hidden" name="action" value="logout"><button class="submit" type="submit">Log out</button></form>
<% } else { %>
<h1><%= registerMode ? "Create your account" : "Welcome back" %></h1>
<% if (error != null) { %><div class="error"><%= error.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;") %></div><% } %>
<form method="post" action="<%=request.getContextPath()%>/auth" autocomplete="on">
<input type="hidden" name="action" value="<%=registerMode ? "register" : "login"%>">
<% if (registerMode) { %><label class="field"><span>Full name</span><input name="name" maxlength="100" autocomplete="name" required></label><% } %>
<label class="field"><span>Email address</span><input type="email" name="email" maxlength="254" autocomplete="email" required></label>
<label class="field"><span>Password</span><input type="password" name="password" minlength="<%=registerMode ? "8" : "1"%>" maxlength="128" autocomplete="<%=registerMode ? "new-password" : "current-password"%>" required></label>
<button class="submit" type="submit"><%=registerMode ? "Create account" : "Sign in"%></button>
</form>
<p class="switch"><%=registerMode ? "Already have an account?" : "New to RebelX Shop?"%> <a href="auth.jsp?mode=<%=registerMode ? "login" : "register"%>"><%=registerMode ? "Sign in" : "Create account"%></a></p>
<% } %>
<a class="back" href="index.jsp">← Back to shopping</a>
</main></body></html>