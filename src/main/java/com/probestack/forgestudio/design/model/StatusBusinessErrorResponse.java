package com.probestack.forgestudio.design.model;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.probestack.forgestudio.design.model.StatusAdditionalErrorDetails;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * StatusBusinessErrorResponse
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-02T09:57:05.471565779Z[GMT]")public class StatusBusinessErrorResponse {

  private BigDecimal efxErrorCode;

  private String description;

  private StatusAdditionalErrorDetails additionalErrorDetails;

  public StatusBusinessErrorResponse() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public StatusBusinessErrorResponse(BigDecimal efxErrorCode, String description) {
    this.efxErrorCode = efxErrorCode;
    this.description = description;
  }

  public StatusBusinessErrorResponse efxErrorCode(BigDecimal efxErrorCode) {
    this.efxErrorCode = efxErrorCode;
    return this;
  }

  /**
   * Code to indicate more specific cause of the error.
   * @return efxErrorCode
  */
  @NotNull @Valid   @Schema(name = "efxErrorCode", example = "500", description = "Code to indicate more specific cause of the error.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("efxErrorCode")
  public BigDecimal getEfxErrorCode() {
    return efxErrorCode;
  }

  public void setEfxErrorCode(BigDecimal efxErrorCode) {
    this.efxErrorCode = efxErrorCode;
  }

  public StatusBusinessErrorResponse description(String description) {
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

  public StatusBusinessErrorResponse additionalErrorDetails(StatusAdditionalErrorDetails additionalErrorDetails) {
    this.additionalErrorDetails = additionalErrorDetails;
    return this;
  }

  /**
   * Get additionalErrorDetails
   * @return additionalErrorDetails
  */
  @Valid   @Schema(name = "additionalErrorDetails", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("additionalErrorDetails")
  public StatusAdditionalErrorDetails getAdditionalErrorDetails() {
    return additionalErrorDetails;
  }

  public void setAdditionalErrorDetails(StatusAdditionalErrorDetails additionalErrorDetails) {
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
    StatusBusinessErrorResponse statusBusinessErrorResponse = (StatusBusinessErrorResponse) o;
    return Objects.equals(this.efxErrorCode, statusBusinessErrorResponse.efxErrorCode) &&
        Objects.equals(this.description, statusBusinessErrorResponse.description) &&
        Objects.equals(this.additionalErrorDetails, statusBusinessErrorResponse.additionalErrorDetails);
  }

  @Override
  public int hashCode() {
    return Objects.hash(efxErrorCode, description, additionalErrorDetails);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class StatusBusinessErrorResponse {\n");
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

