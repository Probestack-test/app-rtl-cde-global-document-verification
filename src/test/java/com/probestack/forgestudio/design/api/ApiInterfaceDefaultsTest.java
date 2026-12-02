package com.probestack.forgestudio.design.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.probestack.forgestudio.design.model.DocVerifyImageRequest;
import com.probestack.forgestudio.design.model.DocVerifyInitiateRequest;
import com.probestack.forgestudio.design.model.DocVerifyStatusRequest;
import com.probestack.forgestudio.design.model.DocVerifyTokenRequest;
import com.probestack.forgestudio.design.model.StandaloneDocVerifyRequest;
import org.junit.jupiter.api.Test;

/**
 * The generated interfaces answer 501 for an operation nobody implemented. The controllers of this service override
 * every one of them; these tests keep the default honest.
 */
class ApiInterfaceDefaultsTest {

    @Test
    void anUnimplementedOperationAnswers501() {
        assertEquals(501, new DocumentVerificationStatusApi() {
        }.documentVerificationStatus("c", new DocVerifyStatusRequest()).getStatusCode().value());
        assertEquals(501, new DocumentVerificationInitiateApi() {
        }.documentVerificationInitiate("c", new DocVerifyInitiateRequest()).getStatusCode().value());
        assertEquals(501, new DocumentVerificationInitiateTokenApi() {
        }.documentVerificationInitiateToken("c", new DocVerifyTokenRequest()).getStatusCode().value());
        assertEquals(501, new DocumentVerificationImagesApi() {
        }.documentVerificationImages("c", new DocVerifyImageRequest()).getStatusCode().value());
        assertEquals(501, new StandaloneDocumentVerificationApiApi() {
        }.standaloneDocumentVerificationAPI("c", new StandaloneDocVerifyRequest()).getStatusCode().value());
    }
}
