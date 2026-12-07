package org.example.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Enumeration;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Filtro de logging padronizado para requisições e respostas HTTP do Gêmeo Digital.
 * Salva tanto no arquivo consolidado 'logs/http_requests.log' quanto em arquivos
 * individuais por requisição em 'logs/requests/'.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class HttpLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(HttpLoggingFilter.class);
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    private static final DateTimeFormatter FILE_NAME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");
    private static final AtomicLong SEQUENCE = new AtomicLong(1);
    private static final Object FILE_LOCK = new Object();

    @Value("${logging.http.enabled:true}")
    private boolean enabled;

    @Value("${logging.http.dir:logs}")
    private String logsDir;

    @Value("${logging.http.save-individual-files:true}")
    private boolean saveIndividualFiles;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        if (!enabled) {
            filterChain.doFilter(request, response);
            return;
        }

        ContentCachingRequestWrapper wrappedRequest = request instanceof ContentCachingRequestWrapper
                ? (ContentCachingRequestWrapper) request
                : new ContentCachingRequestWrapper(request, 1024 * 1024);

        ContentCachingResponseWrapper wrappedResponse = response instanceof ContentCachingResponseWrapper
                ? (ContentCachingResponseWrapper) response
                : new ContentCachingResponseWrapper(response);

        long startTime = System.currentTimeMillis();
        long seq = SEQUENCE.getAndIncrement();
        String requestId = String.format("REQ-%06d-%s", seq, UUID.randomUUID().toString().substring(0, 8));

        try {
            filterChain.doFilter(wrappedRequest, wrappedResponse);
        } finally {
            long durationMs = System.currentTimeMillis() - startTime;
            try {
                String logContent = buildLogEntry(wrappedRequest, wrappedResponse, requestId, durationMs);
                writeToLogFiles(wrappedRequest, requestId, logContent);
            } catch (Exception e) {
                log.warn("Erro ao gravar arquivo de log HTTP: {}", e.getMessage());
            } finally {
                // Copia obrigatoriamente o corpo da resposta em cache para o cliente
                wrappedResponse.copyBodyToResponse();
            }
        }
    }

    private String buildLogEntry(ContentCachingRequestWrapper request,
                                 ContentCachingResponseWrapper response,
                                 String requestId,
                                 long durationMs) {
        StringBuilder sb = new StringBuilder();
        String now = LocalDateTime.now().format(DATE_TIME_FORMATTER);

        int status = response.getStatus();
        HttpStatus httpStatus = HttpStatus.resolve(status);
        String statusDescription = httpStatus != null ? status + " (" + httpStatus.getReasonPhrase() + ")" : String.valueOf(status);

        sb.append("================================================================================\n");
        sb.append("GÊMEO DIGITAL PORTO DE SANTOS — LOG DE REQUISIÇÃO E RESPOSTA HTTP\n");
        sb.append("================================================================================\n");
        sb.append(String.format("ID Requisição    : %s\n", requestId));
        sb.append(String.format("Data / Hora      : %s\n", now));
        sb.append(String.format("IP Cliente       : %s\n", getClientIp(request)));
        sb.append(String.format("Duração Total    : %d ms\n", durationMs));
        sb.append(String.format("Status Resposta  : %s\n", statusDescription));
        sb.append("--------------------------------------------------------------------------------\n");
        sb.append("▶ DADOS DA REQUISIÇÃO (REQUEST)\n");
        sb.append("--------------------------------------------------------------------------------\n");
        sb.append(String.format("Método HTTP      : %s\n", request.getMethod()));
        sb.append(String.format("URI              : %s\n", request.getRequestURI()));
        sb.append(String.format("Query String     : %s\n", request.getQueryString() != null ? request.getQueryString() : "(Nenhum)"));
        sb.append(String.format("Content-Type     : %s\n", request.getContentType() != null ? request.getContentType() : "(Não informado)"));
        sb.append(String.format("Content-Length   : %d bytes\n", request.getContentLength()));

        sb.append("Headers da Requisição:\n");
        Enumeration<String> headerNames = request.getHeaderNames();
        if (headerNames != null && headerNames.hasMoreElements()) {
            while (headerNames.hasMoreElements()) {
                String hName = headerNames.nextElement();
                sb.append(String.format("  • %s: %s\n", hName, request.getHeader(hName)));
            }
        } else {
            sb.append("  (Nenhum header capturado)\n");
        }

        sb.append("Corpo da Requisição (Payload):\n");
        byte[] reqBodyBytes = request.getContentAsByteArray();
        if (reqBodyBytes.length > 0) {
            sb.append(new String(reqBodyBytes, StandardCharsets.UTF_8)).append("\n");
        } else {
            sb.append("  (Corpo vazio)\n");
        }

        sb.append("--------------------------------------------------------------------------------\n");
        sb.append("◀ DADOS DA RESPOSTA (RESPONSE)\n");
        sb.append("--------------------------------------------------------------------------------\n");
        sb.append(String.format("Código HTTP      : %s\n", statusDescription));
        sb.append(String.format("Content-Type     : %s\n", response.getContentType() != null ? response.getContentType() : "(Não informado)"));

        sb.append("Headers da Resposta:\n");
        Collection<String> respHeaders = response.getHeaderNames();
        if (respHeaders != null && !respHeaders.isEmpty()) {
            for (String hName : respHeaders) {
                sb.append(String.format("  • %s: %s\n", hName, response.getHeader(hName)));
            }
        } else {
            sb.append("  (Nenhum header capturado)\n");
        }

        sb.append("Corpo da Resposta (Payload):\n");
        byte[] respBodyBytes = response.getContentAsByteArray();
        if (respBodyBytes.length > 0) {
            sb.append(new String(respBodyBytes, StandardCharsets.UTF_8)).append("\n");
        } else {
            sb.append("  (Corpo vazio)\n");
        }

        sb.append("================================================================================\n");
        return sb.toString();
    }

    private void writeToLogFiles(ContentCachingRequestWrapper request, String requestId, String logContent) {
        try {
            Path baseDir = Paths.get(logsDir);
            if (!Files.exists(baseDir)) {
                Files.createDirectories(baseDir);
            }

            // 1. Grava no arquivo consolidado único (append seguro)
            Path consolidatedFile = baseDir.resolve("http_requests.log");
            synchronized (FILE_LOCK) {
                Files.writeString(
                    consolidatedFile,
                    logContent + "\n",
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE,
                    StandardOpenOption.APPEND
                );
            }

            // 2. Grava no arquivo individual exclusivo para esta requisição
            if (saveIndividualFiles) {
                Path requestsDir = baseDir.resolve("requests");
                if (!Files.exists(requestsDir)) {
                    Files.createDirectories(requestsDir);
                }

                String cleanUri = request.getRequestURI().replaceAll("[^a-zA-Z0-9_-]", "_");
                if (cleanUri.length() > 40) {
                    cleanUri = cleanUri.substring(0, 40);
                }

                String timestamp = LocalDateTime.now().format(FILE_NAME_FORMATTER);
                String filename = String.format("%s_%s_%s%s.log",
                    timestamp,
                    requestId,
                    request.getMethod(),
                    cleanUri
                );

                Path individualFile = requestsDir.resolve(filename);
                Files.writeString(
                    individualFile,
                    logContent,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE,
                    StandardOpenOption.TRUNCATE_EXISTING
                );
            }
        } catch (Exception ex) {
            log.error("Falha ao persistir log da requisição {}: {}", requestId, ex.getMessage(), ex);
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwarded = request.getHeader("X-Forwarded-For");
        if (xForwarded != null && !xForwarded.isBlank()) {
            return xForwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "127.0.0.1";
    }
}
