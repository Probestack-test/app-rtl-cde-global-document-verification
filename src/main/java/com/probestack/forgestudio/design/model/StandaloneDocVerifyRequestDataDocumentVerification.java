package com.probestack.forgestudio.design.model;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * StandaloneDocVerifyRequestDataDocumentVerification
 */
@JsonTypeName("StandaloneDocVerifyRequest_data_documentVerification")
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-02T09:57:05.471565779Z[GMT]")public class StandaloneDocVerifyRequestDataDocumentVerification {

  private String documentFront;

  private String documentBack;

  private String selfieImage;

  public StandaloneDocVerifyRequestDataDocumentVerification documentFront(String documentFront) {
    this.documentFront = documentFront;
    return this;
  }

  /**
   * Get documentFront
   * @return documentFront
  */
    @Schema(name = "documentFront", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("documentFront")
  public String getDocumentFront() {
    return documentFront;
  }

  public void setDocumentFront(String documentFront) {
    this.documentFront = documentFront;
  }

  public StandaloneDocVerifyRequestDataDocumentVerification documentBack(String documentBack) {
    this.documentBack = documentBack;
    return this;
  }

  /**
   * Get documentBack
   * @return documentBack
  */
    @Schema(name = "documentBack", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("documentBack")
  public String getDocumentBack() {
    return documentBack;
  }

  public void setDocumentBack(String documentBack) {
    this.documentBack = documentBack;
  }

  public StandaloneDocVerifyRequestDataDocumentVerification selfieImage(String selfieImage) {
    this.selfieImage = selfieImage;
    return this;
  }

  /**
   * Get selfieImage
   * @return selfieImage
  */
    @Schema(name = "selfieImage", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("selfieImage")
  public String getSelfieImage() {
    return selfieImage;
  }

  public void setSelfieImage(String selfieImage) {
    this.selfieImage = selfieImage;
  }
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    StandaloneDocVerifyRequestDataDocumentVerification standaloneDocVerifyRequestDataDocumentVerification = (StandaloneDocVerifyRequestDataDocumentVerification) o;
    return Objects.equals(this.documentFront, standaloneDocVerifyRequestDataDocumentVerification.documentFront) &&
        Objects.equals(this.documentBack, standaloneDocVerifyRequestDataDocumentVerification.documentBack) &&
        Objects.equals(this.selfieImage, standaloneDocVerifyRequestDataDocumentVerification.selfieImage);
  }

  @Override
  public int hashCode() {
    return Objects.hash(documentFront, documentBack, selfieImage);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class StandaloneDocVerifyRequestDataDocumentVerification {\n");
    sb.append("    documentFront: ").append(toIndentedString(documentFront)).append("\n");
    sb.append("    documentBack: ").append(toIndentedString(documentBack)).append("\n");
    sb.append("    selfieImage: ").append(toIndentedString(selfieImage)).append("\n");
    sb.append("}");
    return sb.toString();
  }

  /**
   * Convert the given object to string with each line indented by 4 spaces
   * (except the first line).
   */
  private String toIndentedString(Object o) {
    if (o == null) {
      return "null";
    }
    return o.toString().replace("\n", "\n    ");
  }
}

