package com.probestack.forgestudio.design.model;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.probestack.forgestudio.design.model.StandaloneDocVerifyRequestDataDocumentVerification;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * StandaloneDocVerifyRequestData
 */
@JsonTypeName("StandaloneDocVerifyRequest_data")
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-02T09:57:05.471565779Z[GMT]")public class StandaloneDocVerifyRequestData {

  private StandaloneDocVerifyRequestDataDocumentVerification documentVerification;

  public StandaloneDocVerifyRequestData documentVerification(StandaloneDocVerifyRequestDataDocumentVerification documentVerification) {
    this.documentVerification = documentVerification;
    return this;
  }

  /**
   * Get documentVerification
   * @return documentVerification
  */
  @Valid   @Schema(name = "documentVerification", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("documentVerification")
  public StandaloneDocVerifyRequestDataDocumentVerification getDocumentVerification() {
    return documentVerification;
  }

  public void setDocumentVerification(StandaloneDocVerifyRequestDataDocumentVerification documentVerification) {
    this.documentVerification = documentVerification;
  }
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    StandaloneDocVerifyRequestData standaloneDocVerifyRequestData = (StandaloneDocVerifyRequestData) o;
    return Objects.equals(this.documentVerification, standaloneDocVerifyRequestData.documentVerification);
  }

  @Override
  public int hashCode() {
    return Objects.hash(documentVerification);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class StandaloneDocVerifyRequestData {\n");
    sb.append("    documentVerification: ").append(toIndentedString(documentVerification)).append("\n");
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

