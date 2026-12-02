package com.probestack.forgestudio.design.model;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.probestack.forgestudio.design.model.DetailsInner;
import java.util.ArrayList;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * StandaloneDocVerifyResponse
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-02T09:57:05.471565779Z[GMT]")public class StandaloneDocVerifyResponse {

  private String consumerId;

  private String referenceTransactionId;

  private String timestamp;

  @Valid
  private List<@Valid DetailsInner> details;

  public StandaloneDocVerifyResponse() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public StandaloneDocVerifyResponse(String consumerId, String referenceTransactionId) {
    this.consumerId = consumerId;
    this.referenceTransactionId = referenceTransactionId;
  }

  public StandaloneDocVerifyResponse consumerId(String consumerId) {
    this.consumerId = consumerId;
    return this;
  }

  /**
   * Unique identifier for each consumer.
   * @return consumerId
  */
  @NotNull @Size(max = 80)   @Schema(name = "consumerId", description = "Unique identifier for each consumer.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("consumerId")
  public String getConsumerId() {
    return consumerId;
  }

  public void setConsumerId(String consumerId) {
    this.consumerId = consumerId;
  }

  public StandaloneDocVerifyResponse referenceTransactionId(String referenceTransactionId) {
    this.referenceTransactionId = referenceTransactionId;
    return this;
  }

  /**
   * Unique identifier for each transaction request.
   * @return referenceTransactionId
  */
  @NotNull @Size(max = 80)   @Schema(name = "referenceTransactionId", description = "Unique identifier for each transaction request.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("referenceTransactionId")
  public String getReferenceTransactionId() {
    return referenceTransactionId;
  }

  public void setReferenceTransactionId(String referenceTransactionId) {
    this.referenceTransactionId = referenceTransactionId;
  }

  public StandaloneDocVerifyResponse timestamp(String timestamp) {
    this.timestamp = timestamp;
    return this;
  }

  /**
   * Timestamp of when request was successfully processed.
   * @return timestamp
  */
  @Size(max = 80)   @Schema(name = "timestamp", description = "Timestamp of when request was successfully processed.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("timestamp")
  public String getTimestamp() {
    return timestamp;
  }

  public void setTimestamp(String timestamp) {
    this.timestamp = timestamp;
  }

  public StandaloneDocVerifyResponse details(List<@Valid DetailsInner> details) {
    this.details = details;
    return this;
  }

  public StandaloneDocVerifyResponse addDetailsItem(DetailsInner detailsItem) {
    if (this.details == null) {
      this.details = new ArrayList<>();
    }
    this.details.add(detailsItem);
    return this;
  }

  /**
   * Get details
   * @return details
  */
  @Valid   @Schema(name = "details", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("details")
  public List<@Valid DetailsInner> getDetails() {
    return details;
  }

  public void setDetails(List<@Valid DetailsInner> details) {
    this.details = details;
  }
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    StandaloneDocVerifyResponse standaloneDocVerifyResponse = (StandaloneDocVerifyResponse) o;
    return Objects.equals(this.consumerId, standaloneDocVerifyResponse.consumerId) &&
        Objects.equals(this.referenceTransactionId, standaloneDocVerifyResponse.referenceTransactionId) &&
        Objects.equals(this.timestamp, standaloneDocVerifyResponse.timestamp) &&
        Objects.equals(this.details, standaloneDocVerifyResponse.details);
  }

  @Override
  public int hashCode() {
    return Objects.hash(consumerId, referenceTransactionId, timestamp, details);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class StandaloneDocVerifyResponse {\n");
    sb.append("    consumerId: ").append(toIndentedString(consumerId)).append("\n");
    sb.append("    referenceTransactionId: ").append(toIndentedString(referenceTransactionId)).append("\n");
    sb.append("    timestamp: ").append(toIndentedString(timestamp)).append("\n");
    sb.append("    details: ").append(toIndentedString(details)).append("\n");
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

