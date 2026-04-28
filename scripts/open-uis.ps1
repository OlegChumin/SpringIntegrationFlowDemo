$urls = @(
    "http://localhost:8090/applications",
    "http://localhost:15672",
    "http://localhost:8081/swagger-ui.html",
    "http://localhost:8082/swagger-ui.html",
    "http://localhost:8083/swagger-ui.html",
    "http://localhost:8084/swagger-ui.html",
    "http://localhost:8085/swagger-ui.html",
    "http://localhost:8086/swagger-ui.html",
    "http://localhost:8087/swagger-ui.html"
)

foreach ($url in $urls) {
    Start-Process $url
}
