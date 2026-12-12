package gg.jte.generated.ondemand.jte;
@SuppressWarnings("unchecked")
public final class JteloginGenerated {
	public static final String JTE_NAME = "jte/login.jte";
	public static final int[] JTE_LINE_INFO = {0,0,0,0,0,0,3,3,22,22,22,23,23,23,23,23,23};
	public static void render(gg.jte.html.HtmlTemplateOutput jteOutput, gg.jte.html.HtmlInterceptor jteHtmlInterceptor) {
		gg.jte.generated.ondemand.jte.JtelayoutGenerated.render(jteOutput, jteHtmlInterceptor, "Login", new gg.jte.html.HtmlContent() {
			public void writeTo(gg.jte.html.HtmlTemplateOutput jteOutput) {
				jteOutput.writeContent("\r\n      <main class=\"row justify-content-center\">\r\n        <div class=\"col-md-6 col-lg-5\">\r\n          <h1>Online Orders</h1>\r\n          <h2>Login</h2>\r\n          <form action=\"/login\" method=\"post\">\r\n            <div class=\"mb-3\">\r\n              <label class=\"form-label\" for=\"username\">Username</label>\r\n              <input class=\"form-control\" id=\"username\" name=\"username\" required maxlength=\"50\">\r\n            </div>\r\n            <div class=\"mb-3\">\r\n              <label class=\"form-label\" for=\"password\">Password</label>\r\n              <input class=\"form-control\" id=\"password\" name=\"password\" type=\"password\" required>\r\n            </div>\r\n            <button class=\"btn btn-primary\" type=\"submit\">Login</button>\r\n          </form>\r\n          <p class=\"mt-3\"><a href=\"/register\">Create an account</a></p>\r\n        </div>\r\n      </main>\r\n    ");
			}
		}, false);
		jteOutput.writeContent("\r\n");
	}
	public static void renderMap(gg.jte.html.HtmlTemplateOutput jteOutput, gg.jte.html.HtmlInterceptor jteHtmlInterceptor, java.util.Map<String, Object> params) {
		render(jteOutput, jteHtmlInterceptor);
	}
}
