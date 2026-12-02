package com.probestack.forgestudio.design.model;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * StatusAdditionalErrorDetails
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-02T09:57:05.471565779Z[GMT]")public class StatusAdditionalErrorDetails {

  private String erroCode;

  private String developerMessage;

  private String detailedMessage;

  public StatusAdditionalErrorDetails erroCode(String erroCode) {
    this.erroCode = erroCode;
    return this;
  }

  /**
   * Error code.
   * @return erroCode
  */
  @Size(max = 10)   @Schema(name = "erroCode", example = "CONSUMER NOT FOUND", description = "Error code.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("erroCode")
  public String getErroCode() {
    return erroCode;
  }

  public void setErroCode(String erroCode) {
    this.erroCode = erroCode;
  }

  public StatusAdditionalErrorDetails developerMessage(String developerMessage) {
    this.developerMessage = developerMessage;
    return this;
  }

  /**
   * Error code.
   * @return developerMessage
  */
  @Size(max = 50)   @Schema(name = "developerMessage", example = "Consumer results not available yet", description = "Error code.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("developerMessage")
  public String getDeveloperMessage() {
    return developerMessage;
  }

  public void setDeveloperMessage(String developerMessage) {
    this.developerMessage = developerMessage;
  }

  public StatusAdditionalErrorDetails detailedMessage(String detailedMessage) {
    this.detailedMessage = detailedMessage;
    return this;
  }

  /**
   * Error code.
   * @return detailedMessage
  */
  @Size(max = 100)   @Schema(name = "detailedMessage", example = "Consumer Id Not Found", description = "Error code.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("detailedMessage")
  public String getDetailedMessage() {
    return detailedMessage;
  }

  public void setDetailedMessage(String detailedMessage) {
    this.detailedMessage = detailedMessage;
  }
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    StatusAdditionalErrorDetails statusAdditionalErrorDetails = (StatusAdditionalErrorDetails) o;
    return Objects.equals(this.erroCode, statusAdditionalErrorDetails.erroCode) &&
        Objects.equals(this.developerMessage, statusAdditionalErrorDetails.developerMessage) &&
        Objects.equals(this.detailedMessage, statusAdditionalErrorDetails.detailedMessage);
  }

  @Override
  public int hashCode() {
    return Objects.hash(erroCode, developerMessage, detailedMessage);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class StatusAdditionalErrorDetails {\n");
    sb.append("    erroCode: ").append(toIndentedString(erroCode)).append("\n");
    sb.append("    developerMessage: ").append(toIndentedString(developerMessage)).append("\n");
    sb.append("    detailedMessage: ").append(toIndentedString(detailedMessage)).append("\n");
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

