package com.probestack.forgestudio.design.model;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.probestack.forgestudio.design.model.Result;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * DocVerifyInitiateResponse
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-02T09:57:05.471565779Z[GMT]")public class DocVerifyInitiateResponse {

  private String consumerId;

  private String referenceTransactionId;

  private Result result;

  public DocVerifyInitiateResponse() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public DocVerifyInitiateResponse(String consumerId, String referenceTransactionId) {
    this.consumerId = consumerId;
    this.referenceTransactionId = referenceTransactionId;
  }

  public DocVerifyInitiateResponse consumerId(String consumerId) {
    this.consumerId = consumerId;
    return this;
  }

  /**
   * Unique id used to identify each idvidual customer. Like email address
   * @return consumerId
  */
  @NotNull @Size(max = 80)   @Schema(name = "consumerId", example = "3e14c589921981bcaeb03e29a97a1023", description = "Unique id used to identify each idvidual customer. Like email address", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("consumerId")
  public String getConsumerId() {
    return consumerId;
  }

  public void setConsumerId(String consumerId) {
    this.consumerId = consumerId;
  }

  public DocVerifyInitiateResponse referenceTransactionId(String referenceTransactionId) {
    this.referenceTransactionId = referenceTransactionId;
    return this;
  }

  /**
   * Unique id used to identify request
   * @return referenceTransactionId
  */
  @NotNull @Size(max = 80)   @Schema(name = "referenceTransactionId", example = "fdkjs543-asdf23wdfs-asdf23", description = "Unique id used to identify request", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("referenceTransactionId")
  public String getReferenceTransactionId() {
    return referenceTransactionId;
  }

  public void setReferenceTransactionId(String referenceTransactionId) {
    this.referenceTransactionId = referenceTransactionId;
  }

  public DocVerifyInitiateResponse result(Result result) {
    this.result = result;
    return this;
  }

  /**
   * Get result
   * @return result
  */
  @Valid   @Schema(name = "result", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("result")
  public Result getResult() {
    return result;
  }

  public void setResult(Result result) {
    this.result = result;
  }
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    DocVerifyInitiateResponse docVerifyInitiateResponse = (DocVerifyInitiateResponse) o;
    return Objects.equals(this.consumerId, docVerifyInitiateResponse.consumerId) &&
        Objects.equals(this.referenceTransactionId, docVerifyInitiateResponse.referenceTransactionId) &&
        Objects.equals(this.result, docVerifyInitiateResponse.result);
  }

  @Override
  public int hashCode() {
    return Objects.hash(consumerId, referenceTransactionId, result);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class DocVerifyInitiateResponse {\n");
    sb.append("    consumerId: ").append(toIndentedString(consumerId)).append("\n");
    sb.append("    referenceTransactionId: ").append(toIndentedString(referenceTransactionId)).append("\n");
    sb.append("    result: ").append(toIndentedString(result)).append("\n");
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

