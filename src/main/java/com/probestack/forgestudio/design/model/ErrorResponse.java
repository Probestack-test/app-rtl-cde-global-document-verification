package com.probestack.forgestudio.design.model;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * ErrorResponse
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-02T09:57:05.471565779Z[GMT]")public class ErrorResponse {

  private BigDecimal efxErrorCode;

  private String description;

  public ErrorResponse() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public ErrorResponse(BigDecimal efxErrorCode, String description) {
    this.efxErrorCode = efxErrorCode;
    this.description = description;
  }

  public ErrorResponse efxErrorCode(BigDecimal efxErrorCode) {
    this.efxErrorCode = efxErrorCode;
    return this;
  }

  /**
   * Code to indicate more specific cause of the error.
   * @return efxErrorCode
  */
  @NotNull @Valid   @Schema(name = "efxErrorCode", description = "Code to indicate more specific cause of the error.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("efxErrorCode")
  public BigDecimal getEfxErrorCode() {
    return efxErrorCode;
  }

  public void setEfxErrorCode(BigDecimal efxErrorCode) {
    this.efxErrorCode = efxErrorCode;
  }

  public ErrorResponse description(String description) {
    this.description = description;
    return this;
  }

  /**
   * Get description
   * @return description
  */
  @NotNull   @Schema(name = "description", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("description")
  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ErrorResponse errorResponse = (ErrorResponse) o;
    return Objects.equals(this.efxErrorCode, errorResponse.efxErrorCode) &&
        Objects.equals(this.description, errorResponse.description);
  }

  @Override
  public int hashCode() {
    return Objects.hash(efxErrorCode, description);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ErrorResponse {\n");
    sb.append("    efxErrorCode: ").append(toIndentedString(efxErrorCode)).append("\n");
    sb.append("    description: ").append(toIndentedString(description)).append("\n");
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

