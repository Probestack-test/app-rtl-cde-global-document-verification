package com.probestack.forgestudio.design.model;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * InitiateAdditionalErrorDetails
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-02T09:57:05.471565779Z[GMT]")public class InitiateAdditionalErrorDetails {

  private String erroCode;

  private String developerMessage;

  private String errorType;

  public InitiateAdditionalErrorDetails erroCode(String erroCode) {
    this.erroCode = erroCode;
    return this;
  }

  /**
   * Error code.
   * @return erroCode
  */
  @Size(max = 10)   @Schema(name = "erroCode", example = "TFA_VALIDATION_ERROR", description = "Error code.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("erroCode")
  public String getErroCode() {
    return erroCode;
  }

  public void setErroCode(String erroCode) {
    this.erroCode = erroCode;
  }

  public InitiateAdditionalErrorDetails developerMessage(String developerMessage) {
    this.developerMessage = developerMessage;
    return this;
  }

  /**
   * Error code.
   * @return developerMessage
  */
  @Size(max = 50)   @Schema(name = "developerMessage", example = "BAD Request", description = "Error code.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("developerMessage")
  public String getDeveloperMessage() {
    return developerMessage;
  }

  public void setDeveloperMessage(String developerMessage) {
    this.developerMessage = developerMessage;
  }

  public InitiateAdditionalErrorDetails errorType(String errorType) {
    this.errorType = errorType;
    return this;
  }

  /**
   * Error code.
   * @return errorType
  */
  @Size(max = 100)   @Schema(name = "errorType", example = "The field 'consumerID' should satisfy the condition: must not be null", description = "Error code.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("errorType")
  public String getErrorType() {
    return errorType;
  }

  public void setErrorType(String errorType) {
    this.errorType = errorType;
  }
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    InitiateAdditionalErrorDetails initiateAdditionalErrorDetails = (InitiateAdditionalErrorDetails) o;
    return Objects.equals(this.erroCode, initiateAdditionalErrorDetails.erroCode) &&
        Objects.equals(this.developerMessage, initiateAdditionalErrorDetails.developerMessage) &&
        Objects.equals(this.errorType, initiateAdditionalErrorDetails.errorType);
  }

  @Override
  public int hashCode() {
    return Objects.hash(erroCode, developerMessage, errorType);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class InitiateAdditionalErrorDetails {\n");
    sb.append("    erroCode: ").append(toIndentedString(erroCode)).append("\n");
    sb.append("    developerMessage: ").append(toIndentedString(developerMessage)).append("\n");
    sb.append("    errorType: ").append(toIndentedString(errorType)).append("\n");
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

