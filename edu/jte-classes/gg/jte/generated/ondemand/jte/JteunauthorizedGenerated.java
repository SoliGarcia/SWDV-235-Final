package gg.jte.generated.ondemand.jte;
@SuppressWarnings("unchecked")
public final class JteunauthorizedGenerated {
	public static final String JTE_NAME = "jte/unauthorized.jte";
	public static final int[] JTE_LINE_INFO = {0,0,0,0,0,0,3,3,11,11,11,12,12,12,12,12,12};
	public static void render(gg.jte.html.HtmlTemplateOutput jteOutput, gg.jte.html.HtmlInterceptor jteHtmlInterceptor) {
		gg.jte.generated.ondemand.jte.JtelayoutGenerated.render(jteOutput, jteHtmlInterceptor, "Access denied", new gg.jte.html.HtmlContent() {
			public void writeTo(gg.jte.html.HtmlTemplateOutput jteOutput) {
				jteOutput.writeContent("\r\n      <main class=\"row justify-content-center\">\r\n        <div class=\"col-md-8\">\r\n          <h1>Access denied</h1>\r\n          <p>You are not authorized to view that page. Please log in with an authorized account.</p>\r\n          <a class=\"btn btn-primary\" href=\"/login\">Login</a>\r\n        </div>\r\n      </main>\r\n    ");
			}
		}, false);
		jteOutput.writeContent("\r\n");
	}
	public static void renderMap(gg.jte.html.HtmlTemplateOutput jteOutput, gg.jte.html.HtmlInterceptor jteHtmlInterceptor, java.util.Map<String, Object> params) {
		render(jteOutput, jteHtmlInterceptor);
	}
}
