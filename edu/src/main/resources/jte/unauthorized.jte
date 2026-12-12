@template.jte.layout(
    title = "Access denied",
    content = @`
      <main class="row justify-content-center">
        <div class="col-md-8">
          <h1>Access denied</h1>
          <p>You are not authorized to view that page. Please log in with an authorized account.</p>
          <a class="btn btn-primary" href="/login">Login</a>
        </div>
      </main>
    `
)
