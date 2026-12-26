package com.otilm.api.model.client.signing.profile.workflow;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.InvalidTypeIdException;
import com.otilm.api.testsupport.OpenApiSchemaTestSupport;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.media.Schema;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SigningWorkflowUnionTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @ParameterizedTest
    @CsvSource({
            "document_signing, DocumentSigningWorkflowRequestDto, DocumentSigningWorkflowDto",
            "code_signing, CodeSigningWorkflowRequestDto, CodeSigningWorkflowDto",
            "custom_signing, CustomSigningWorkflowRequestDto, CustomSigningWorkflowDto",
            "raw_signing, RawSigningWorkflowRequestDto, RawSigningWorkflowDto",
            "timestamping, TimestampingWorkflowRequestDto, TimestampingWorkflowDto"})
    void readsEachTypeIntoItsOwnDto(String code, String requestDto, String responseDto) throws Exception {
        // given
        String workflow = "{\"type\":\"%s\"}".formatted(code);

        // when
        WorkflowRequestDto request = mapper.readValue(workflow, WorkflowRequestDto.class);
        WorkflowDto response = mapper.readValue(workflow, WorkflowDto.class);

        // then
        assertEquals(requestDto, request.getClass().getSimpleName());
        assertEquals(responseDto, response.getClass().getSimpleName());
        assertEquals(code, mapper.valueToTree(request).path("type").asText());
        assertEquals(code, mapper.valueToTree(response).path("type").asText());
    }

    @ParameterizedTest
    @ValueSource(classes = {WorkflowRequestDto.class, WorkflowDto.class})
    void refusesTheFormerContentSigningType(Class<?> union) {
        // given
        String retired = "{\"type\":\"content_signing\"}";

        // when / then
        assertThrows(InvalidTypeIdException.class, () -> mapper.readValue(retired, union));
    }

    @ParameterizedTest
    @EnumSource(SigningWorkflowType.class)
    void onlyDocumentCodeAndCustomSigningAreContentSigning(SigningWorkflowType type) {
        // given
        Set<SigningWorkflowType> contentSigning = Set
                .of(SigningWorkflowType.DOCUMENT_SIGNING, SigningWorkflowType.CODE_SIGNING,
                        SigningWorkflowType.CUSTOM_SIGNING);

        // then
        assertEquals(contentSigning.contains(type), type.isContentSigning());
    }

    @Test
    void theThreeContentSigningTypesPublishTheSameRequestFields() {
        // when
        Set<String> document = publishedFields(DocumentSigningWorkflowRequestDto.class);

        // then
        assertEquals(document, publishedFields(CodeSigningWorkflowRequestDto.class));
        assertEquals(document, publishedFields(CustomSigningWorkflowRequestDto.class));
    }

    @ParameterizedTest
    @CsvSource({
            "DocumentSigningWorkflowRequestDto, document_signing",
            "DocumentSigningWorkflowDto, document_signing",
            "CodeSigningWorkflowRequestDto, code_signing",
            "CodeSigningWorkflowDto, code_signing",
            "CustomSigningWorkflowRequestDto, custom_signing",
            "CustomSigningWorkflowDto, custom_signing",
            "RawSigningWorkflowRequestDto, raw_signing",
            "RawSigningWorkflowDto, raw_signing",
            "TimestampingWorkflowRequestDto, timestamping",
            "TimestampingWorkflowDto, timestamping"})
    void publishesOnlyItsOwnTypeCode(String dto, String code) throws Exception {
        // when
        Schema<?> type = publishedType(Class.forName(SigningWorkflowType.class.getPackageName() + "." + dto));

        // then
        assertEquals(code, type.getConst());
        assertEquals("#/components/schemas/SigningWorkflowType", type.get$ref());
        assertNull(type.getEnum(), "an enum beside the reference makes client generators split the shared type");
    }

    @ParameterizedTest
    @CsvSource({
            "DocumentSigningWorkflowRequestDto, document_signing",
            "DocumentSigningWorkflowDto, document_signing",
            "CodeSigningWorkflowRequestDto, code_signing",
            "CodeSigningWorkflowDto, code_signing",
            "CustomSigningWorkflowRequestDto, custom_signing",
            "CustomSigningWorkflowDto, custom_signing"})
    void aNewWorkflowIsWrittenWithItsOwnTypeCode(String dto, String code) throws Exception {
        // given
        Object workflow = Class
                .forName(SigningWorkflowType.class.getPackageName() + "." + dto)
                .getDeclaredConstructor()
                .newInstance();

        // when
        String written = mapper.valueToTree(workflow).path("type").asText();

        // then
        assertEquals(code, written);
    }

    private static Schema<?> publishedType(Class<?> dto) {
        Schema<?> workflow = OpenApiSchemaTestSupport.openApi31Schemas(dto).get(dto.getSimpleName());
        return (Schema<?>) workflow.getProperties().get("type");
    }

    private static Set<String> publishedFields(Class<?> dto) {
        Map<?, ?> schemas = ModelConverters.getInstance().readAll(dto);
        Schema<?> schema = (Schema<?>) schemas.get(dto.getSimpleName());
        return Set.copyOf(schema.getProperties().keySet());
    }
}
