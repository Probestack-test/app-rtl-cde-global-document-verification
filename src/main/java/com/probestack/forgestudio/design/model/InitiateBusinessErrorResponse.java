package com.probestack.forgestudio.design.model;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.probestack.forgestudio.design.model.InitiateAdditionalErrorDetails;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * InitiateBusinessErrorResponse
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-02T09:57:05.471565779Z[GMT]")public class InitiateBusinessErrorResponse {

  private BigDecimal efxErrorCode;

  private String description;

  private InitiateAdditionalErrorDetails additionalErrorDetails;

  public InitiateBusinessErrorResponse() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public InitiateBusinessErrorResponse(BigDecimal efxErrorCode, String description) {
    this.efxErrorCode = efxErrorCode;
    this.description = description;
  }

  public InitiateBusinessErrorResponse efxErrorCode(BigDecimal efxErrorCode) {
    this.efxErrorCode = efxErrorCode;
    return this;
  }

  /**
   * Code to indicate more specific cause of the error.
   * @return efxErrorCode
  */
  @NotNull @Valid   @Schema(name = "efxErrorCode", example = "422", description = "Code to indicate more specific cause of the error.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("efxErrorCode")
  public BigDecimal getEfxErrorCode() {
    return efxErrorCode;
  }

  public void setEfxErrorCode(BigDecimal efxErrorCode) {
    this.efxErrorCode = efxErrorCode;
  }

  public InitiateBusinessErrorResponse description(String description) {
    this.description = description;
    return this;
  }

  /**
   * Get description
   * @return description
  */
  @NotNull   @Schema(name = "description", example = "Please refer to additionalErrorDetails", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("description")
  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public InitiateBusinessErrorResponse additionalErrorDetails(InitiateAdditionalErrorDetails additionalErrorDetails) {
    this.additionalErrorDetails = additionalErrorDetails;
    return this;
  }

  /**
   * Get additionalErrorDetails
   * @return additionalErrorDetails
  */
  @Valid   @Schema(name = "additionalErrorDetails", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("additionalErrorDetails")
  public InitiateAdditionalErrorDetails getAdditionalErrorDetails() {
    return additionalErrorDetails;
  }

  public void setAdditionalErrorDetails(InitiateAdditionalErrorDetails additionalErrorDetails) {
    this.additionalErrorDetails = additionalErrorDetails;
  }
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    InitiateBusinessErrorResponse initiateBusinessErrorResponse = (InitiateBusinessErrorResponse) o;
    return Objects.equals(this.efxErrorCode, initiateBusinessErrorResponse.efxErrorCode) &&
        Objects.equals(this.description, initiateBusinessErrorResponse.description) &&
        Objects.equals(this.additionalErrorDetails, initiateBusinessErrorResponse.additionalErrorDetails);
  }

  @Override
  public int hashCode() {
    return Objects.hash(efxErrorCode, description, additionalErrorDetails);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class InitiateBusinessErrorResponse {\n");
    sb.append("    efxErrorCode: ").append(toIndentedString(efxErrorCode)).append("\n");
    sb.append("    description: ").append(toIndentedString(description)).append("\n");
    sb.append("    additionalErrorDetails: ").append(toIndentedString(additionalErrorDetails)).append("\n");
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

