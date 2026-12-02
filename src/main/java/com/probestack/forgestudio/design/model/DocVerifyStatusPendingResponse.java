package com.probestack.forgestudio.design.model;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.probestack.forgestudio.design.model.Status;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * DocVerifyStatusPendingResponse
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-02T09:57:05.471565779Z[GMT]")public class DocVerifyStatusPendingResponse implements DocumentVerificationStatus200Response {

  private String consumerId;

  private String transactionId;

  private String referenceTransactionId;

  private Status status;

  public DocVerifyStatusPendingResponse() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public DocVerifyStatusPendingResponse(String consumerId, String transactionId, String referenceTransactionId, Status status) {
    this.consumerId = consumerId;
    this.transactionId = transactionId;
    this.referenceTransactionId = referenceTransactionId;
    this.status = status;
  }

  public DocVerifyStatusPendingResponse consumerId(String consumerId) {
    this.consumerId = consumerId;
    return this;
  }

  /**
   * Unique identifier for each consumer.
   * @return consumerId
  */
  @NotNull @Size(max = 80)   @Schema(name = "consumerId", example = "3e14c589921981bcaeb03e29a97a1023", description = "Unique identifier for each consumer.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("consumerId")
  public String getConsumerId() {
    return consumerId;
  }

  public void setConsumerId(String consumerId) {
    this.consumerId = consumerId;
  }

  public DocVerifyStatusPendingResponse transactionId(String transactionId) {
    this.transactionId = transactionId;
    return this;
  }

  /**
   * Unique identifier for each consumer.
   * @return transactionId
  */
  @NotNull @Size(max = 80)   @Schema(name = "transactionId", example = "3e14c589921981bcaeb03e29a97a1023", description = "Unique identifier for each consumer.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("transactionId")
  public String getTransactionId() {
    return transactionId;
  }

  public void setTransactionId(String transactionId) {
    this.transactionId = transactionId;
  }

  public DocVerifyStatusPendingResponse referenceTransactionId(String referenceTransactionId) {
    this.referenceTransactionId = referenceTransactionId;
    return this;
  }

  /**
   * Unique identifier for each transaction request.
   * @return referenceTransactionId
  */
  @NotNull @Size(max = 80)   @Schema(name = "referenceTransactionId", example = "fdkjs543-asdf23wdfs-asdf2", description = "Unique identifier for each transaction request.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("referenceTransactionId")
  public String getReferenceTransactionId() {
    return referenceTransactionId;
  }

  public void setReferenceTransactionId(String referenceTransactionId) {
    this.referenceTransactionId = referenceTransactionId;
  }

  public DocVerifyStatusPendingResponse status(Status status) {
    this.status = status;
    return this;
  }

  /**
   * Get status
   * @return status
  */
  @NotNull @Valid   @Schema(name = "status", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("status")
  public Status getStatus() {
    return status;
  }

  public void setStatus(Status status) {
    this.status = status;
  }
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    DocVerifyStatusPendingResponse docVerifyStatusPendingResponse = (DocVerifyStatusPendingResponse) o;
    return Objects.equals(this.consumerId, docVerifyStatusPendingResponse.consumerId) &&
        Objects.equals(this.transactionId, docVerifyStatusPendingResponse.transactionId) &&
        Objects.equals(this.referenceTransactionId, docVerifyStatusPendingResponse.referenceTransactionId) &&
        Objects.equals(this.status, docVerifyStatusPendingResponse.status);
  }

  @Override
  public int hashCode() {
    return Objects.hash(consumerId, transactionId, referenceTransactionId, status);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class DocVerifyStatusPendingResponse {\n");
    sb.append("    consumerId: ").append(toIndentedString(consumerId)).append("\n");
    sb.append("    transactionId: ").append(toIndentedString(transactionId)).append("\n");
    sb.append("    referenceTransactionId: ").append(toIndentedString(referenceTransactionId)).append("\n");
    sb.append("    status: ").append(toIndentedString(status)).append("\n");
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

