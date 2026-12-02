package com.probestack.forgestudio.design.service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.probestack.forgestudio.design.model.DocVerifyImageRequest;
import com.probestack.forgestudio.design.model.DocVerifyInitiateRequest;
import com.probestack.forgestudio.design.model.DocVerifyStatusRequest;
import com.probestack.forgestudio.design.model.DocVerifyTokenRequest;
import com.probestack.forgestudio.design.model.StandaloneDocVerifyRequest;
import com.probestack.forgestudio.design.upstream.EquifaxProxy;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

/** Each operation goes to the provider path of the same name, with the caller's correlation id. */
class DocumentVerificationServicesTest {

    private final EquifaxProxy proxy = mock(EquifaxProxy.class);

    @Test
    void status_goesToStatus() {
        DocVerifyStatusRequest request = new DocVerifyStatusRequest();
        ResponseEntity<Object> answer = ResponseEntity.ok().build();
        when(proxy.forwardJson(eq("documentVerificationStatus"), eq("/status"), eq("corr-1"), any())).thenReturn(answer);

        assertSame(answer, new DocumentVerificationStatusService(proxy).documentVerificationStatus("corr-1", request));
        verify(proxy).forwardJson("documentVerificationStatus", "/status", "corr-1", request);
    }

    @Test
    void initiate_goesToInitiate() {
        DocVerifyInitiateRequest request = new DocVerifyInitiateRequest();
        ResponseEntity<Object> answer = ResponseEntity.ok().build();
        when(proxy.forwardJson(eq("documentVerificationInitiate"), eq("/initiate"), eq("corr-2"), any())).thenReturn(answer);

        assertSame(answer, new DocumentVerificationInitiateService(proxy).documentVerificationInitiate("corr-2", request));
    }

    @Test
    void initiateToken_goesToInitiateToken() {
        DocVerifyTokenRequest request = new DocVerifyTokenRequest();
        ResponseEntity<Object> answer = ResponseEntity.ok().build();
        when(proxy.forwardJson(eq("documentVerificationInitiateToken"), eq("/initiate-token"), eq("corr-3"), any())).thenReturn(answer);

        assertSame(answer, new DocumentVerificationInitiateTokenService(proxy).documentVerificationInitiateToken("corr-3", request));
    }

    @Test
    void images_goesToImageRequestsAsBinary() {
        DocVerifyImageRequest request = new DocVerifyImageRequest();
        ResponseEntity<Resource> answer = ResponseEntity.ok(new ByteArrayResource(new byte[] {1}));
        when(proxy.forwardBinary(eq("documentVerificationImages"), eq("/image-requests"), eq("corr-4"), any())).thenReturn(answer);

        assertSame(answer, new DocumentVerificationImagesService(proxy).documentVerificationImages("corr-4", request));
    }

    @Test
    void standalone_goesToImageVerification() {
        StandaloneDocVerifyRequest request = new StandaloneDocVerifyRequest();
        ResponseEntity<Object> answer = ResponseEntity.ok().build();
        when(proxy.forwardJson(eq("standaloneDocumentVerificationAPI"), eq("/image-verification"), eq("corr-5"), any())).thenReturn(answer);

        assertSame(answer, new StandaloneDocumentVerificationApiService(proxy).standaloneDocumentVerificationAPI("corr-5", request));
    }
}
