package com.otilm.api.model.common.error;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.http.ProblemDetail;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class ProblemDetailExtended extends ProblemDetail {

    @Schema(description = "RFC 9457 type URI identifying the problem type", requiredMode = Schema.RequiredMode.REQUIRED,
            format = "uri", example = "https://docs.otilm.com/problems/common/validation-failed")
    @Override
    @NonNull
    public URI getType() {
        return super.getType();
    }

    @Schema(description = "Short human-readable summary of the problem type",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "Validation failed", nullable = true)
    @Override
    @Nullable
    public String getTitle() {
        return super.getTitle();
    }

    @Schema(description = "HTTP status code (MUST match the actual response code)",
            requiredMode = Schema.RequiredMode.REQUIRED, example = "422", minimum = "100", maximum = "599")
    @Override
    public int getStatus() {
        return super.getStatus();
    }

    @Schema(description = "Human-readable explanation specific to this occurrence",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "One or more fields failed validation.",
            nullable = true)
    @Override
    @Nullable
    public String getDetail() {
        return super.getDetail();
    }

    @Schema(description = "URI reference identifying the occurrence (e.g., request path or operation ID).",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED, format = "uri",
            example = "https://api.example.org/foo/bar/123", nullable = true)
    @Override
    @Nullable
    public URI getInstance() {
        return super.getInstance();
    }

    @Schema(description = "Generic map of properties that are not known ahead of time",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true)
    @Override
    @Nullable
    @SuppressWarnings("java:S2638") // it is intended to be nullable as is in parent class
    public Map<String, Object> getProperties() {
        return super.getProperties();
    }

    @Schema(description = "Application specific error code", requiredMode = Schema.RequiredMode.REQUIRED)
    private ErrorCode errorCode;

    @Schema(description = "Timestamp of when the error occurred (RFC 3339 format)",
            requiredMode = Schema.RequiredMode.REQUIRED,
            examples = {"2026-01-22T15:10:20.123Z", "2026-01-22T15:10:20.123+02:00"})
    private OffsetDateTime timestamp;

    @Schema(description = "Correlation ID for tracking the request. Trace value from X-Request-Id or W3C Trace Context.",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String correlationId;

    @Schema(description = "Indicates if the operation that caused the error can be retried safely",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean retryable;

    @Schema(description = "Backoff hint, number of seconds after which the client can retry the operation. Aligns with Retry-After header.",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Integer retryAfterSeconds;

    @ArraySchema(schema = @Schema(implementation = ProblemCauseDto.class),
            arraySchema = @Schema(
                    description = "Problems behind the refusal, one cause per refused attribute or "
                            + "failing field. The connector must list them on `ATTRIBUTES_REJECTED`.",
                    requiredMode = Schema.RequiredMode.NOT_REQUIRED))
    private List<ProblemCauseDto> causes;

    public static ProblemDetailExtended fromErrorCode(ErrorCode errorCode, String detail, URI instance,
            String correlationId) {
        ProblemDetailExtended problemDetail = new ProblemDetailExtended();

        String path = (errorCode.getCategory() == ProblemTypeCategory.CONNECTOR && errorCode.getInterfaceCode() != null)
                ? "%s/%s/%s"
                        .formatted(errorCode.getCategory().getCode(), errorCode.getInterfaceCode().getCode(),
                                errorCode.name())
                : "%s/%s".formatted(errorCode.getCategory().getCode(), errorCode.name());
        problemDetail.setType(URI.create("https://docs.otilm.com/problems/" + path));

        problemDetail.setTitle(errorCode.getTitle());
        problemDetail.setStatus(errorCode.getStatus().value());
        problemDetail.setDetail(detail);
        if (instance != null) {
            problemDetail.setInstance(instance);
        }
        problemDetail.setErrorCode(errorCode);
        problemDetail.setTimestamp(OffsetDateTime.now());
        problemDetail.setCorrelationId(correlationId);
        problemDetail.setRetryable(errorCode.isRetryable());
        if (errorCode.isRetryable()) {
            problemDetail.retryAfterSeconds = 30;
        }
        return problemDetail;
    }

    /**
     * Builds the problem with its causes and leaves an empty list off it. A code that {@link ErrorCode#requiresCauses()
     * requires causes} is refused when the caller gives none.
     */
    public static ProblemDetailExtended withCauses(ErrorCode errorCode, String detail, URI instance,
            String correlationId, List<ProblemCauseDto> causes) {
        boolean noCauses = causes == null || causes.isEmpty();
        if (noCauses && errorCode.requiresCauses()) {
            throw new IllegalArgumentException(errorCode + " requires at least one cause");
        }
        ProblemDetailExtended problemDetail = fromErrorCode(errorCode, detail, instance, correlationId);
        if (!noCauses) {
            problemDetail.causes = List.copyOf(causes);
        }
        return problemDetail;
    }

}
